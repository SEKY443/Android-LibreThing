package io.github.seky443.librething.ui.dashboard

import io.github.seky443.librething.data.PanelSection
import io.github.seky443.librething.service.model.ConnectDevice
import io.github.seky443.librething.service.model.ConnectDevices
import io.github.seky443.librething.service.model.ConnectNowPlaying
import io.github.seky443.librething.service.model.ConnectionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemotePlaybackTest {

    private val speaker = ConnectDevice(
        id = "s", name = "Speaker", type = "speaker", volume = 300,
        isSelf = false, isActive = true, isOffline = false, canTransfer = true,
    )
    private val song = ConnectNowPlaying("spotify:track:t", "Song", "", "LP", positionMs = 1, durationMs = 2)
    private val cluster = ConnectDevices("s", listOf(speaker), isPlaying = true, nowPlaying = song)

    @Test
    fun `another device's track is shown under that device's name`() {
        val remote = remotePlaybackOf(cluster, ConnectionState.Discoverable)!!

        assertEquals("s", remote.deviceId)
        assertEquals(listOf("Speaker"), remote.track.artistNames)
        assertEquals(300, remote.volume)
    }

    @Test
    fun `this device's own playback is never replaced`() {
        assertNull(remotePlaybackOf(cluster, ConnectionState.Playing))
        assertNull(remotePlaybackOf(cluster.copy(devices = listOf(speaker.copy(isSelf = true))), ConnectionState.Paused))
    }

    @Test
    fun `nothing is shown without an online active device and a track`() {
        assertNull(remotePlaybackOf(null, ConnectionState.Discoverable))
        assertNull(remotePlaybackOf(cluster.copy(activeDeviceId = ""), ConnectionState.Discoverable))
        assertNull(remotePlaybackOf(cluster.copy(devices = listOf(speaker.copy(isOffline = true))), ConnectionState.Discoverable))
        assertNull(remotePlaybackOf(cluster.copy(nowPlaying = null), ConnectionState.Discoverable))
    }

    @Test
    fun `the screensaver swaps search for the playlists`() {
        assertEquals(
            listOf(PanelSection.PLAYLISTS, PanelSection.DEVICES),
            screensaverSections(listOf(PanelSection.SEARCH, PanelSection.PLAYLISTS, PanelSection.DEVICES)),
        )
    }
}
