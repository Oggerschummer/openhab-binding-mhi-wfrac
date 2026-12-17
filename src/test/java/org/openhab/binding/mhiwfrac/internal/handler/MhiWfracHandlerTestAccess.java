/*
 * mhi-wfrac openHAB binding.
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal.handler;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;

/**
 * Gives tests in other packages access to package-private helpers of the handler.
 *
 * @author Thomas May - Initial contribution
 */
@NonNullByDefault
public final class MhiWfracHandlerTestAccess {
    private MhiWfracHandlerTestAccess() {
    }

    public static String statusText(String key, @Nullable String arg) {
        return MhiWfracHandler.statusText(key, arg);
    }
}
