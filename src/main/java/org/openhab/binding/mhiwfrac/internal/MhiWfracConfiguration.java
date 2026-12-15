/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal;

import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * Configuration of an aircon thing.
 *
 * @author Thomas May - Initial contribution
 */
@NonNullByDefault
public class MhiWfracConfiguration {
    public String host = "";
    public int port = MhiWfracBindingConstants.DEFAULT_PORT;
    /** Poll interval in seconds. */
    public int refreshInterval = 30;
    /** Request timeout in seconds. */
    public int timeout = 10;
    /** Optional fixed operator ID. */
    public String operatorId = "";
}
