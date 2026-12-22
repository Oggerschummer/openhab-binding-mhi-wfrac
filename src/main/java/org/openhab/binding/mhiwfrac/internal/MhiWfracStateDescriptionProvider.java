/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal;

import java.math.BigDecimal;
import java.util.Locale;

import javax.measure.Unit;
import javax.measure.quantity.Temperature;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.openhab.core.events.EventPublisher;
import org.openhab.core.i18n.UnitProvider;
import org.openhab.core.library.unit.ImperialUnits;
import org.openhab.core.thing.Channel;
import org.openhab.core.thing.binding.BaseDynamicStateDescriptionProvider;
import org.openhab.core.thing.i18n.ChannelTypeI18nLocalizationService;
import org.openhab.core.thing.link.ItemChannelLinkRegistry;
import org.openhab.core.thing.type.ChannelTypeUID;
import org.openhab.core.thing.type.DynamicStateDescriptionProvider;
import org.openhab.core.types.StateDescription;
import org.openhab.core.types.StateDescriptionFragmentBuilder;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * Gives the setpoint channel limits in °F when the system shows temperatures in °F. The unit
 * works in °C (18 to 30 °C in 0.5 °C steps); openHAB converts states and commands, but not the
 * limits of a state description.
 *
 * @author Thomas May - Initial contribution
 */
@Component(service = { DynamicStateDescriptionProvider.class, MhiWfracStateDescriptionProvider.class })
@NonNullByDefault
public class MhiWfracStateDescriptionProvider extends BaseDynamicStateDescriptionProvider {

    static final ChannelTypeUID SETPOINT_TYPE = new ChannelTypeUID(MhiWfracBindingConstants.BINDING_ID,
            MhiWfracBindingConstants.CH_TARGET_TEMPERATURE);

    private final UnitProvider unitProvider;

    @Activate
    public MhiWfracStateDescriptionProvider(final @Reference EventPublisher eventPublisher,
            final @Reference ItemChannelLinkRegistry itemChannelLinkRegistry,
            final @Reference ChannelTypeI18nLocalizationService channelTypeI18nLocalizationService,
            final @Reference UnitProvider unitProvider) {
        this.eventPublisher = eventPublisher;
        this.itemChannelLinkRegistry = itemChannelLinkRegistry;
        this.channelTypeI18nLocalizationService = channelTypeI18nLocalizationService;
        this.unitProvider = unitProvider;
    }

    @Override
    public @Nullable StateDescription getStateDescription(Channel channel, @Nullable StateDescription original,
            @Nullable Locale locale) {
        if (original != null && SETPOINT_TYPE.equals(channel.getChannelTypeUID())) {
            StateDescription limits = setpointLimits(unitProvider.getUnit(Temperature.class), original);
            if (limits != null) {
                return limits;
            }
        }
        return super.getStateDescription(channel, original, locale);
    }

    /**
     * Returns the setpoint limits in °F (64 to 86 °F, step 1) for a °F system, otherwise {@code null}
     * (the channel's °C limits apply).
     */
    static @Nullable StateDescription setpointLimits(Unit<Temperature> systemUnit, StateDescription original) {
        if (!ImperialUnits.FAHRENHEIT.equals(systemUnit)) {
            return null;
        }
        return StateDescriptionFragmentBuilder.create(original).withMinimum(BigDecimal.valueOf(64))
                .withMaximum(BigDecimal.valueOf(86)).withStep(BigDecimal.ONE).build().toStateDescription();
    }
}
