package com.abdul.tokentrack

import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectConfigurationTest {
    @Test
    fun applicationId_isConfiguredForTokenTrack() {
        assertEquals("com.abdul.tokentrack", BuildConfig.APPLICATION_ID)
    }
}
