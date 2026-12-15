/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.openhab.binding.mhiwfrac.internal.MhiWfracBindingConstants.*;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ScheduledFuture;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openhab.core.config.core.Configuration;
import org.openhab.core.i18n.TimeZoneProvider;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingUID;
import org.openhab.core.thing.binding.ThingHandlerCallback;
import org.openhab.core.thing.binding.builder.ThingBuilder;
import org.openhab.core.types.RefreshType;

/**
 * One poll job per handler at most, and none after dispose().
 *
 * @author Thomas May - Initial contribution
 */
class MhiWfracHandlerLifecycleTest {
    private MhiWfracHandler handler;
    private final MapStorage storage = new MapStorage();

    /** Tasks handed to the I/O executor; run on the calling thread unless {@link #holdIo} is set. */
    private final List<Runnable> ioTasks = new CopyOnWriteArrayList<>();
    private volatile boolean holdIo;

    @BeforeEach
    void setUp() {
        // nothing listens on the discard port: polls fail at once without touching the network
        Thing thing = ThingBuilder.create(THING_TYPE_AIRCON, new ThingUID(THING_TYPE_AIRCON, "a1"))
                .withConfiguration(
                        new Configuration(Map.of(CONFIG_HOST, "127.0.0.1", CONFIG_PORT, BigDecimal.valueOf(9))))
                .build();
        TimeZoneProvider tz = mock(TimeZoneProvider.class);
        when(tz.getTimeZone()).thenReturn(ZoneId.of("UTC"));
        handler = new MhiWfracHandler(thing, tz, storage, task -> {
            ioTasks.add(task);
            if (!holdIo) {
                task.run();
            }
        });
        handler.setCallback(mock(ThingHandlerCallback.class));
    }

    @AfterEach
    void tearDown() {
        handler.dispose();
    }

    private ScheduledFuture<?> pollJob() throws ReflectiveOperationException {
        Field f = MhiWfracHandler.class.getDeclaredField("pollJob");
        f.setAccessible(true);
        return (ScheduledFuture<?>) f.get(handler);
    }

    @Test
    void initializeTwiceLeavesOneJob() throws ReflectiveOperationException {
        handler.initialize();
        ScheduledFuture<?> first = pollJob();
        assertNotNull(first);

        handler.initialize();
        ScheduledFuture<?> second = pollJob();
        assertNotSame(first, second);
        assertTrue(first.isCancelled(), "the earlier poll job must be cancelled");

        handler.dispose();
        assertTrue(second.isCancelled());
        assertNull(pollJob());
    }

    @Test
    void initializeAfterDisposeStartsAgain() throws ReflectiveOperationException {
        // openHAB's default configuration update: dispose() and initialize() on the same handler
        handler.initialize();
        handler.dispose();
        handler.initialize();
        assertNotNull(pollJob());
    }

    @Test
    void operatorIdIsKeptInTheStorage() {
        handler.initialize();
        String op = storage.get("mhi-wfrac:aircon:a1.operatorId");
        assertNotNull(op);
        assertFalse(handler.getThing().getProperties().containsKey("operatorId"));
    }

    @Test
    void removalClearsTheStorage() throws InterruptedException {
        storage.put("mhi-wfrac:aircon:other.operatorId", "keep");
        handler.initialize();
        handler.dispose();
        handler.handleRemoval();
        for (int i = 0; i < 50 && storage.containsKey("mhi-wfrac:aircon:a1.operatorId"); i++) {
            Thread.sleep(20);
        }
        assertFalse(storage.containsKey("mhi-wfrac:aircon:a1.operatorId"));
        assertEquals("keep", storage.get("mhi-wfrac:aircon:other.operatorId"));
    }

    @Test
    void networkWorkIsHandedToTheIoExecutor() throws InterruptedException {
        holdIo = true;
        handler.initialize(); // the first poll is due at once
        for (int i = 0; i < 100 && ioTasks.isEmpty(); i++) {
            Thread.sleep(20);
        }
        assertEquals(1, ioTasks.size(), "the scheduler hands the poll over instead of running it");

        handler.handleCommand(new ChannelUID(handler.getThing().getUID(), CH_POWER), RefreshType.REFRESH);
        assertEquals(2, ioTasks.size(), "REFRESH is handed over too");
    }
}
