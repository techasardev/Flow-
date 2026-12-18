package io.github.aedev.flow.ui.screens.settings.index

import io.github.aedev.flow.ui.components.settings.SettingsDestination
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class NewSettingsPolicyTest {
    private val now = Instant.parse("2026-12-18T06:00:00Z")
    private val zone = ZoneId.of("UTC")
    private val entry = QualityIndex.videoWifi

    @Test
    fun `missing first seen data does not mark settings as new`() {
        assertEquals(emptySet<String>(), NewSettingsPolicy.newKeys(null, listOf(entry), now, zone, hours = 24))
    }

    @Test
    fun `recently seen setting marks itself and its page`() {
        val firstSeen = mapOf(entry.key to now.minusSeconds(60).toEpochMilli())
        val expected =
            setOf(entry.key) +
                entry.destination.path
                    .filter { it != SettingsDestination.HOME }
                    .map { DestinationIndex.entry(it).key }

        assertEquals(expected, NewSettingsPolicy.newKeys(firstSeen, listOf(entry), now, zone, hours = 24))
    }

    @Test
    fun `setting older than the configured window is not marked new`() {
        val firstSeen = mapOf(entry.key to now.minusSeconds(25 * 60 * 60L).toEpochMilli())

        assertEquals(emptySet<String>(), NewSettingsPolicy.newKeys(firstSeen, listOf(entry), now, zone, hours = 24))
    }
}
