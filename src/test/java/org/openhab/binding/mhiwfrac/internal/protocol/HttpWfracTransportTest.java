/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal.protocol;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * The transport against a local plain-HTTP server: request format, fallback from HTTPS to HTTP and error
 * handling.
 *
 * @author Thomas May - Initial contribution
 */
@NonNullByDefault
class HttpWfracTransportTest {
    private final List<String> requests = new CopyOnWriteArrayList<>();
    private @Nullable HttpServer server;
    private volatile int status = 200;
    private volatile long delayMs;
    private volatile String answer = "{\"result\":0,\"contents\":{\"airconId\":\"abc\"}}";

    @BeforeEach
    void setUp() throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        s.createContext("/beaver/command/", this::handle);
        s.start();
        server = s;
    }

    @AfterEach
    void tearDown() {
        HttpServer s = server;
        if (s != null) {
            s.stop(0);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        requests.add(exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath() + " "
                + exchange.getRequestHeaders().getFirst("Content-Type") + " " + body);
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        byte[] out = answer.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, out.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(out);
        }
    }

    private HttpWfracTransport transport() {
        HttpServer s = server;
        assertNotNull(s);
        return new HttpWfracTransport("127.0.0.1", s.getAddress().getPort());
    }

    private static JsonObject body() {
        JsonObject body = new JsonObject();
        body.addProperty("apiVer", "1.0");
        return body;
    }

    @Test
    void postsJsonAndFallsBackToHttp() throws IOException {
        HttpWfracTransport transport = transport();
        JsonObject result = transport.post("getDeviceInfo", body(), 3000);

        assertEquals("abc", result.getAsJsonObject("contents").get("airconId").getAsString());
        assertEquals(List.of("POST /beaver/command/getDeviceInfo application/json {\"apiVer\":\"1.0\"}"), requests);

        // HTTP is remembered: the second request goes straight to it
        transport.post("getAirconStat", body(), 3000);
        assertEquals(2, requests.size());
        assertTrue(requests.get(1).startsWith("POST /beaver/command/getAirconStat "));
    }

    @Test
    void failureTriesBothProtocolsAgain() throws IOException {
        HttpWfracTransport transport = transport();
        transport.post("getDeviceInfo", body(), 3000);
        assertEquals("http", transport.protocol());

        status = 500;
        assertThrows(IOException.class, () -> transport.post("getAirconStat", body(), 3000));
        assertNull(transport.protocol(), "a failed request forgets the protocol");

        status = 200;
        transport.post("getAirconStat", body(), 3000);
        assertEquals("http", transport.protocol());
    }

    @Test
    void timeoutIsAPlainFailure() {
        delayMs = 1500;
        IOException e = assertThrows(IOException.class, () -> transport().post("getDeviceInfo", body(), 500));
        // InterruptedIOException means "binding stopping" to the callers; a timeout must not look like one
        assertFalse(e instanceof InterruptedIOException, e.toString());
    }

    @Test
    void httpErrorStatusFails() {
        status = 500;
        IOException e = assertThrows(IOException.class, () -> transport().post("getDeviceInfo", body(), 3000));
        assertEquals("HTTP 500", e.getMessage());
    }

    @Test
    void invalidJsonFails() {
        answer = "not json";
        assertThrows(IOException.class, () -> transport().post("getDeviceInfo", body(), 3000));
    }

    @Test
    void oversizedResponseFails() {
        answer = "{\"x\":\"" + "a".repeat(300 * 1024) + "\"}";
        assertThrows(IOException.class, () -> transport().post("getDeviceInfo", body(), 3000));
    }
}
