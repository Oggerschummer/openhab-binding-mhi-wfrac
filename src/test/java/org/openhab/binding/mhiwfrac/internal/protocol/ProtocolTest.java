/*
 * mhi-wfrac openHAB binding – runs the tests of {@link AllTests} under JUnit 5 (Maven surefire),
 * SPDX-License-Identifier: MIT (see LICENSE in the repository root)
 */
package org.openhab.binding.mhiwfrac.internal.protocol;

import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Runs each protocol test from {@link AllTests} as its own JUnit 5 dynamic test.
 *
 * @author Thomas May - Initial contribution
 */
class ProtocolTest {

    @TestFactory
    Stream<DynamicTest> protocol() {
        return AllTests.tests(Path.of("src/test/resources/vectors.json")).entrySet().stream()
                .map(e -> DynamicTest.dynamicTest(e.getKey(), () -> e.getValue().run()));
    }
}
