package com.carlauncher.minimal

import com.carlauncher.minimal.data.model.PrimaryCardSlot
import com.carlauncher.minimal.data.model.ReadingScale
import com.carlauncher.minimal.ui.components.OemIconType
import com.carlauncher.minimal.ui.components.resolveOemIconType
import com.carlauncher.minimal.ui.welcome.greetingForHour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OemFeaturesTest {

    @Test
    fun greetingForHour_coversAllPeriods() {
        assertEquals("Bom dia", greetingForHour(6))
        assertEquals("Bom dia", greetingForHour(11))
        assertEquals("Boa tarde", greetingForHour(12))
        assertEquals("Boa tarde", greetingForHour(17))
        assertEquals("Boa noite", greetingForHour(18))
        assertEquals("Boa noite", greetingForHour(2))
    }

    @Test
    fun resolveOemIconType_mapsKnownAppsAndReturnsNullForUnknown() {
        assertEquals(OemIconType.MAPS, resolveOemIconType("com.google.android.apps.maps", "Maps"))
        assertEquals(OemIconType.WAZE, resolveOemIconType("com.waze", "Waze"))
        assertEquals(OemIconType.SPOTIFY, resolveOemIconType("com.spotify.music", "Spotify"))
        assertEquals(OemIconType.CHAT, resolveOemIconType("com.whatsapp", "WhatsApp"))
        assertNull(resolveOemIconType("com.example.randomgame", "Super Game"))
    }

    @Test
    fun readingScaleAndPrimaryCardSlot_resolveProperly() {
        assertEquals(ReadingScale.HUGE, ReadingScale.fromId("huge"))
        assertEquals(1.30f, ReadingScale.HUGE.factor, 0.001f)
        assertEquals(PrimaryCardSlot.PLAYER, PrimaryCardSlot.fromId("player"))
        assertEquals(PrimaryCardSlot.CLOCK, PrimaryCardSlot.fromId("clock"))
        assertEquals(PrimaryCardSlot.GPS_VEHICLE, PrimaryCardSlot.fromId("unknown"))
    }
}
