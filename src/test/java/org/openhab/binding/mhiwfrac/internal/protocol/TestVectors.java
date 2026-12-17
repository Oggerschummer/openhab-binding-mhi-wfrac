/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal.protocol;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.jdt.annotation.NonNullByDefault;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Reference vectors from {@code vectors.json} (state blob decoding and encoding, setpoint rounding, CRC, account
 * management by firmware).
 * <p>
 * The vectors were generated with an independent Python implementation of the same protocol. They are a fixed
 * reference: the Java codec must reproduce them exactly.
 *
 * @author Thomas May - Initial contribution
 */
@NonNullByDefault
final class TestVectors {
    private static final JsonObject ALL = load();

    private TestVectors() {
    }

    /** The vectors of one section, e.g. {@code decode}. */
    static Stream<JsonObject> section(String name) {
        return StreamSupport.stream(ALL.getAsJsonArray(name).spliterator(), false).map(JsonElement::getAsJsonObject);
    }

    private static JsonObject load() {
        try (InputStream in = TestVectors.class.getResourceAsStream("/vectors.json")) {
            if (in == null) {
                throw new IllegalStateException("vectors.json not found on the test classpath");
            }
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
