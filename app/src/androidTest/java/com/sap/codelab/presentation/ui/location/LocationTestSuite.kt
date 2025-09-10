package com.sap.codelab.presentation.ui.location

import org.junit.runner.RunWith
import org.junit.runners.Suite

/**
 * Test suite for all Location-related UI tests.
 * This allows running all location tests together.
 */
@RunWith(Suite::class)
@Suite.SuiteClasses(
    LocationSelectionScreenUITest::class,
    LocationSelectionActivityTest::class,
    GoogleMapComposeTest::class
)
class LocationTestSuite
