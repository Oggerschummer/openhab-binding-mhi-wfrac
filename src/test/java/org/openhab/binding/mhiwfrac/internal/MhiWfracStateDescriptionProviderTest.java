/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.junit.jupiter.api.Test;
import org.openhab.core.library.unit.ImperialUnits;
import org.openhab.core.library.unit.SIUnits;
import org.openhab.core.types.StateDescription;
import org.openhab.core.types.StateDescriptionFragmentBuilder;

/**
 * Tests the setpoint limits for °C and °F systems.
 *
 * @author Thomas May - Initial contribution
 */
@NonNullByDefault
class MhiWfracStateDescriptionProviderTest {

    private static StateDescription channelLimits() {
        StateDescription d = StateDescriptionFragmentBuilder.create().withMinimum(BigDecimal.valueOf(18))
                .withMaximum(BigDecimal.valueOf(30)).withStep(new BigDecimal("0.5")).withPattern("%.1f %unit%").build()
                .toStateDescription();
        assertNotNull(d);
        return d;
    }

    private static double value(@Nullable BigDecimal v) {
        assertNotNull(v);
        return v == null ? Double.NaN : v.doubleValue();
    }

    @Test
    void celsiusKeepsChannelLimits() {
        assertNull(MhiWfracStateDescriptionProvider.setpointLimits(SIUnits.CELSIUS, channelLimits()));
    }

    @Test
    void fahrenheitGivesConvertedLimits() {
        StateDescription d = MhiWfracStateDescriptionProvider.setpointLimits(ImperialUnits.FAHRENHEIT, channelLimits());
        assertNotNull(d);
        assertEquals(64, value(d.getMinimum()));
        assertEquals(86, value(d.getMaximum()));
        assertEquals(1, value(d.getStep()));
        assertEquals("%.1f %unit%", d.getPattern());
        assertFalse(d.isReadOnly());
    }
}
