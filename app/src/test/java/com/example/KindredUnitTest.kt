package com.example

import com.example.data.location.LocationHelper
import com.example.data.moderation.ModerationEngine
import com.example.data.moderation.ModerationSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KindredUnitTest {

    @Test
    fun moderation_allowsFriendlyMessages() {
        val res = ModerationEngine.screenText("Hey! Would you like to join the Tokyo voice room tonight?")
        assertTrue(res.allowed)
        assertEquals(ModerationSeverity.CLEAN, res.severity)
    }

    @Test
    fun moderation_blocksProfanityWithStrike() {
        val res = ModerationEngine.screenText("You are an idiot and ugly")
        assertFalse(res.allowed)
        assertEquals(ModerationSeverity.STRIKE_WARNING, res.severity)
    }

    @Test
    fun moderation_bansSevereAbuseImmediately() {
        val res = ModerationEngine.screenText("Go kill yourself")
        assertFalse(res.allowed)
        assertEquals(ModerationSeverity.INSTANT_BAN, res.severity)
    }

    @Test
    fun distanceKm_calculatesGlobalCityDistanceAccurately() {
        // San Francisco to Tokyo ~ 8,270 km
        val dist = LocationHelper.distanceKm(37.7749, -122.4194, 35.6762, 139.6503)
        assertTrue("Expected ~8270km, got $dist", dist in 8100..8450)
    }
}
