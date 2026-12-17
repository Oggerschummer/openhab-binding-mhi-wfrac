/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.openhab.binding.mhiwfrac.internal.handler.MhiWfracHandler;
import org.openhab.core.i18n.TimeZoneProvider;
import org.openhab.core.storage.Storage;
import org.openhab.core.storage.StorageService;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingTypeUID;
import org.openhab.core.thing.binding.BaseThingHandlerFactory;
import org.openhab.core.thing.binding.ThingHandler;
import org.openhab.core.thing.binding.ThingHandlerFactory;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * Creates the handlers of the aircon things, and the storage and virtual threads they share.
 *
 * @author Thomas May - Initial contribution
 */
@Component(service = ThingHandlerFactory.class)
@NonNullByDefault
public class MhiWfracHandlerFactory extends BaseThingHandlerFactory {
    private final TimeZoneProvider timeZoneProvider;
    private final Storage<String> storage;
    /** Virtual threads for the blocking module I/O, so it holds none of openHAB's shared threads. */
    private final ExecutorService io = Executors.newThreadPerTaskExecutor(
            Thread.ofVirtual().name("OH-binding-" + MhiWfracBindingConstants.BINDING_ID + "-", 0).factory());

    @Activate
    public MhiWfracHandlerFactory(@Reference TimeZoneProvider timeZoneProvider,
            @Reference StorageService storageService) {
        this.timeZoneProvider = timeZoneProvider;
        this.storage = storageService.getStorage(MhiWfracBindingConstants.BINDING_ID, String.class.getClassLoader());
    }

    @Override
    @Deactivate
    protected void deactivate(ComponentContext componentContext) {
        super.deactivate(componentContext);
        io.shutdownNow();
    }

    @Override
    public boolean supportsThingType(ThingTypeUID thingTypeUID) {
        return MhiWfracBindingConstants.SUPPORTED_THING_TYPES.contains(thingTypeUID);
    }

    @Override
    protected @Nullable ThingHandler createHandler(Thing thing) {
        if (MhiWfracBindingConstants.THING_TYPE_AIRCON.equals(thing.getThingTypeUID())) {
            return new MhiWfracHandler(thing, timeZoneProvider, storage, io);
        }
        return null;
    }
}
