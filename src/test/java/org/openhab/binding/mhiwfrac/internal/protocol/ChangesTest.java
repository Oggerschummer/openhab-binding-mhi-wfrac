/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal.protocol;

import static org.junit.jupiter.api.Assertions.*;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;

/**
 * Tests of {@link Changes}.
 *
 * @author Thomas May - Initial contribution
 */
@NonNullByDefault
class ChangesTest {

    @Test
    void hvacModeOffSwitchesOff() {
        Changes c = new Changes();
        c.hvacMode("off");
        assertEquals(Boolean.FALSE, c.power);
    }

    @Test
    void hvacModeSetsPowerAndMode() {
        Changes c = new Changes();
        c.hvacMode("cool");
        assertEquals(Boolean.TRUE, c.power);
        assertEquals("cool", c.mode);
    }

    @Test
    void hvacModeRejectsUnknownMode() {
        assertThrows(IllegalArgumentException.class, () -> new Changes().hvacMode("boost"));
    }
}
