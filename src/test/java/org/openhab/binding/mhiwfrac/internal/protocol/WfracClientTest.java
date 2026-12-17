/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal.protocol;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;

/**
 * Tests of the request envelope and registration of {@link WfracClient}.
 *
 * @author Thomas May - Initial contribution
 */
@NonNullByDefault
class WfracClientTest {
    private static final String MAC = FakeUnit.MAC;

    @Test
    void v2EnvelopeOnlyForWriteCommands() throws Exception {
        FakeUnit u = new FakeUnit();
        u.mcu = "142";
        WfracClient c = new WfracClient(u, MAC, "own-uuid", 1000);
        c.accountMode = AccountMode.V2;
        c.mac = MAC;
        c.getStatus();
        c.setStatus(MAC, AirconStatCodec.encode(new AirconState()));

        JsonObject read = WfracDeviceTest.last(u, "getAirconStat");
        assertEquals("1.0", read.get("apiVer").getAsString());
        assertEquals("own-uuid", read.get("operatorId").getAsString());
        assertFalse(read.has("opemode"), "no opemode on a read");
        WfracDeviceTest.assertV2Write(u);
    }

    @Test
    void registrationFallsBackToOtherFormat() throws Exception {
        FakeUnit u = new FakeUnit();
        u.mcu = "142"; // V2 unit
        WfracClient c = new WfracClient(u, MAC, "own-uuid", 1000);
        c.mac = MAC;
        c.accountMode = AccountMode.V1;

        WfracClient.Registration r = c.register(MAC, "Europe/Berlin");

        assertEquals(0, r.code);
        assertEquals(AccountMode.V2, r.mode);
        assertTrue(r.fallback);
        assertEquals(AccountMode.V2, c.accountMode, "client stays on V2");
    }
}
