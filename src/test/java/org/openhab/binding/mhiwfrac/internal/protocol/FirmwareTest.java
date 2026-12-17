/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.gson.JsonObject;

/**
 * Tests the account management rule of {@link Firmware} against the {@link TestVectors}.
 *
 * @author Thomas May - Initial contribution
 */
@NonNullByDefault
class FirmwareTest {

    static Stream<JsonObject> firmwareVectors() {
        return TestVectors.section("firmware");
    }

    @ParameterizedTest(name = "firmware vector {index}")
    @MethodSource("firmwareVectors")
    void accountModeMatchesReference(JsonObject vector) {
        Integer model = vector.get("model").isJsonNull() ? null : vector.get("model").getAsInt();
        Firmware fw = new Firmware("WF-RAC", vector.get("wireless").getAsString(), vector.get("mcu").getAsString());
        assertEquals(vector.get("expected").getAsString(), fw.accountMode(model).id(), "rule for " + vector);
    }
}
