package com.example.media

import android.content.Context
import android.media.MediaRouter as PlatformMediaRouter
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import com.example.data.model.PlaybackRequest
import com.example.data.model.StreamFormat
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CastDeviceInfo(
    val id: String,
    val name: String,
    val description: String,
    val isConnected: Boolean,
)

data class CastUiState(
    val isCastFrameworkAvailable: Boolean = false,
    val isScanning: Boolean = false,
    val connectedDeviceName: String? = null,
    val activeCastTitle: String? = null,
    val isRemotePlaying: Boolean = false,
    val availableDevices: List<CastDeviceInfo> = emptyList(),
    val statusNote: String? = null,
)

/**
 * Manages Google Cast sessions and real MediaRouter route discovery.
 * Safely degrades on devices or emulators without Play Services Cast runtime.
 */
class CastController(context: Context) {

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CastUiState())
    val state: StateFlow<CastUiState> = _state.asStateFlow()

    private var castContext: CastContext? = null
    private var platformRouter: PlatformMediaRouter? = null
    private val routeMap = mutableMapOf<String, PlatformMediaRouter.RouteInfo>()

    private val sessionListener = object : SessionManagerListener<CastSession> {
        override fun onSessionStarting(session: CastSession) {
            _state.update { it.copy(statusNote = "Connecting to Cast receiver...") }
        }

        override fun onSessionStarted(session: CastSession, sessionId: String) {
            val deviceName = session.castDevice?.friendlyName ?: "Cast Device"
            _state.update {
                it.copy(
                    connectedDeviceName = deviceName,
                    statusNote = "Connected to $deviceName",
                )
            }
        }

        override fun onSessionStartFailed(session: CastSession, error: Int) {
            _state.update {
                it.copy(
                    connectedDeviceName = null,
                    activeCastTitle = null,
                    isRemotePlaying = false,
                    statusNote = "Unable to start Cast session (code $error)",
                )
            }
        }

        override fun onSessionEnding(session: CastSession) = Unit

        override fun onSessionEnded(session: CastSession, error: Int) {
            _state.update {
                it.copy(
                    connectedDeviceName = null,
                    activeCastTitle = null,
                    isRemotePlaying = false,
                    statusNote = "Disconnected from Cast device",
                )
            }
        }

        override fun onSessionResuming(session: CastSession, sessionId: String) = Unit

        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
            val deviceName = session.castDevice?.friendlyName ?: "Cast Device"
            _state.update { it.copy(connectedDeviceName = deviceName) }
        }

        override fun onSessionResumeFailed(session: CastSession, error: Int) = Unit

        override fun onSessionSuspended(session: CastSession, reason: Int) = Unit
    }

    init {
        initializeCast()
        refreshRoutes()
    }

    private fun initializeCast() {
        runCatching {
            val ctx = CastContext.getSharedInstance(appContext)
            castContext = ctx
            ctx.sessionManager.addSessionManagerListener(sessionListener, CastSession::class.java)
            val currentSession = ctx.sessionManager.currentCastSession
            _state.update {
                it.copy(
                    isCastFrameworkAvailable = true,
                    connectedDeviceName = currentSession?.castDevice?.friendlyName,
                )
            }
        }.onFailure { throwable ->
            Log.w(TAG, "CastContext unavailable on this device: ${throwable.message}")
            _state.update {
                it.copy(
                    isCastFrameworkAvailable = false,
                    statusNote = "Cast runtime not available on this device/emulator.",
                )
            }
        }

        runCatching {
            platformRouter = appContext.getSystemService(Context.MEDIA_ROUTER_SERVICE) as? PlatformMediaRouter
        }
    }

    fun refreshRoutes() {
        _state.update { it.copy(isScanning = true) }
        routeMap.clear()
        val discovered = mutableListOf<CastDeviceInfo>()

        runCatching {
            val router = platformRouter
            if (router != null) {
                val count = router.routeCount
                for (i in 0 until count) {
                    val route = router.getRouteAt(i)
                    val routeName = route.name?.toString().orEmpty()
                    // Exclude the built-in phone speaker default route from remote Cast targets
                    val isRemoteDisplay = (route.supportedTypes and PlatformMediaRouter.ROUTE_TYPE_LIVE_VIDEO) != 0 &&
                        !routeName.equals("Phone", ignoreCase = true) &&
                        !routeName.equals("Tablet", ignoreCase = true) &&
                        route != router.defaultRoute
                    if (isRemoteDisplay && routeName.isNotBlank()) {
                        val id = "${route.name}_$i"
                        routeMap[id] = route
                        discovered += CastDeviceInfo(
                            id = id,
                            name = routeName,
                            description = route.description?.toString() ?: "Wireless display / Cast",
                            isConnected = route == router.getSelectedRoute(PlatformMediaRouter.ROUTE_TYPE_LIVE_VIDEO),
                        )
                    }
                }
            }
        }.onFailure {
            Log.w(TAG, "MediaRouter discovery failed: ${it.message}")
        }

        _state.update {
            it.copy(
                isScanning = false,
                availableDevices = discovered,
            )
        }
    }

    fun selectRoute(deviceId: String) {
        val route = routeMap[deviceId] ?: return
        runCatching {
            platformRouter?.selectRoute(PlatformMediaRouter.ROUTE_TYPE_LIVE_VIDEO, route)
            _state.update {
                it.copy(
                    connectedDeviceName = route.name?.toString() ?: "Wireless Display",
                    statusNote = "Routing video to ${route.name}",
                )
            }
            refreshRoutes()
        }.onFailure {
            _state.update { state -> state.copy(statusNote = "Could not connect to selected display.") }
        }
    }

    fun castMedia(request: PlaybackRequest): Boolean {
        val session = runCatching { castContext?.sessionManager?.currentCastSession }.getOrNull()
        val remoteClient = session?.remoteMediaClient ?: return false

        val metadata = MediaMetadata(
            if (request.isLive) MediaMetadata.MEDIA_TYPE_GENERIC else MediaMetadata.MEDIA_TYPE_MOVIE
        ).apply {
            putString(MediaMetadata.KEY_TITLE, request.title)
            putString(MediaMetadata.KEY_SUBTITLE, request.subtitle)
        }

        val contentType = when (request.streamFormat) {
            StreamFormat.HLS -> "application/x-mpegURL"
            StreamFormat.MP4 -> "video/mp4"
        }
        val streamType = if (request.isLive) MediaInfo.STREAM_TYPE_LIVE else MediaInfo.STREAM_TYPE_BUFFERED

        val mediaInfo = MediaInfo.Builder(request.streamUrl.toUri().toString())
            .setStreamType(streamType)
            .setContentType(contentType)
            .setMetadata(metadata)
            .build()

        val loadRequest = MediaLoadRequestData.Builder()
            .setMediaInfo(mediaInfo)
            .setAutoplay(true)
            .setCurrentTime(if (request.isLive) 0L else request.startPositionMs)
            .build()

        remoteClient.load(loadRequest)
        _state.update {
            it.copy(
                activeCastTitle = request.title,
                isRemotePlaying = true,
                statusNote = "Streaming to ${it.connectedDeviceName ?: "TV"}",
            )
        }
        return true
    }

    fun toggleRemotePlayPause() {
        val remoteClient = runCatching { castContext?.sessionManager?.currentCastSession?.remoteMediaClient }.getOrNull()
            ?: return
        if (remoteClient.isPlaying) {
            remoteClient.pause()
            _state.update { it.copy(isRemotePlaying = false) }
        } else {
            remoteClient.play()
            _state.update { it.copy(isRemotePlaying = true) }
        }
    }

    fun disconnect() {
        runCatching {
            castContext?.sessionManager?.endCurrentSession(true)
        }
        runCatching {
            platformRouter?.let { router ->
                router.selectRoute(PlatformMediaRouter.ROUTE_TYPE_LIVE_VIDEO, router.defaultRoute)
            }
        }
        _state.update {
            it.copy(
                connectedDeviceName = null,
                activeCastTitle = null,
                isRemotePlaying = false,
                statusNote = "Switched back to this device",
            )
        }
        refreshRoutes()
    }

    fun release() {
        runCatching {
            castContext?.sessionManager?.removeSessionManagerListener(
                sessionListener,
                CastSession::class.java,
            )
        }
    }

    companion object {
        private const val TAG = "CastController"
    }
}
