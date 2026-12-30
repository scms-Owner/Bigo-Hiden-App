package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.NetworkStatus
import com.example.data.model.PublicRoomSnapshot
import com.example.data.parser.BigoInputParser
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NetworkStatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.GlassCardBase
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.StatusErrorRose

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

/**
 * In-app Read-Only Public Room Viewer.
 *
 * This embeds BIGO's own public HTTPS page; playback is controlled by BIGO's web player and
 * may be unavailable if BIGO requires a login or blocks this WebView. No private API, HLS
 * extraction, token/fingerprint reproduction, or access-control bypass is used.
 * Defaults to a mobile browser profile so BIGO can present its mobile guest experience when BIGO permits.
 *
 * Memory & Renderer Stability:
 * - Lifecycle-aware onPause() / onResume() forwarding
 * - Protects active renderer via RENDERER_PRIORITY_IMPORTANT (waivedWhenNotVisible = false)
 * - Disables unused offscreen pre-raster, geolocation, zoom tile layers, and WebSQL database
 * - Catches onRenderProcessGone() cleanly (returns true, detaches + destroys safely) and shows
 *   a manual recovery card instead of silently respawning a second crashing renderer
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppRoomScreen(
    snapshot: PublicRoomSnapshot,
    networkStatus: NetworkStatus,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    val strings = LocalAppStrings.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val targetUrl = remember(snapshot) {
        val candidate = snapshot.resolvedUrl ?: snapshot.displayShareUrl
        if (BigoInputParser.isAllowedHttpsUrl(candidate)) candidate
        else BigoInputParser.buildPublicProfileUrl(snapshot.bigoId ?: snapshot.roomId ?: "")
    }

    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isDesktopMode by remember { mutableStateOf(false) }

    var webViewInstanceKey by remember { mutableIntStateOf(0) }
    var useSoftwareLayer by remember { mutableStateOf(false) }

    val webViewRef = remember { mutableStateOf<WebView?>(null) }

    fun clearSessionPrivacyData() {
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
        }
    }

    fun safelyDestroyWebView(wv: WebView?) {
        if (wv == null) return
        runCatching {
            wv.stopLoading()
            wv.clearHistory()
            wv.clearCache(true)
            wv.onPause()
            wv.webChromeClient = null
            wv.webViewClient = WebViewClient()
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.removeAllViews()
            wv.destroy()
        }
        clearSessionPrivacyData()
    }

    BackHandler(enabled = true) {
        val wv = webViewRef.value
        when {
            isFullscreen -> isFullscreen = false
            !rendererCrashed && wv != null && wv.canGoBack() -> wv.goBack()
            else -> onBack()
        }
    }

    // Properly pause/resume the WebView with the Activity lifecycle to prevent OOM kills
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val wv = webViewRef.value ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching { wv.onResume() }
                Lifecycle.Event.ON_PAUSE -> runCatching { wv.onPause() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(webViewInstanceKey) {
        onDispose {
            val wv = webViewRef.value
            webViewRef.value = null
            safelyDestroyWebView(wv)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(contentPadding),
    ) {
        // Native Read-Only Toolbar
        AnimatedVisibility(visible = !isFullscreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassCardBase.copy(alpha = 0.96f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("in_app_room_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = PureWhite,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = snapshot.displayTitle ?: snapshot.displayIdentifier,
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = snapshot.displayIdentifier,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                ),
                                color = BrightViolet,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = {
                                isDesktopMode = !isDesktopMode
                                hasError = false
                                rendererCrashed = false
                                useSoftwareLayer = false
                                isLoading = true
                                webViewInstanceKey++
                            },
                            color = RoyalPurple.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("desktop_mode_toggle_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isDesktopMode) Icons.Rounded.Computer else Icons.Rounded.Smartphone,
                                    contentDescription = if (isDesktopMode) strings.desktopModeLabel else strings.mobileModeLabel,
                                    tint = ElectricOrchid,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (isDesktopMode) strings.desktopModeLabel else strings.mobileModeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    maxLines = 1,
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                hasError = false
                                errorMessage = null
                                if (rendererCrashed) {
                                    rendererCrashed = false
                                    isLoading = true
                                    webViewInstanceKey++
                                } else {
                                    webViewRef.value?.reload()
                                }
                            },
                            modifier = Modifier.testTag("in_app_room_reload_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = strings.refreshLabel,
                                tint = ElectricOrchid,
                            )
                        }
                        IconButton(
                            onClick = { isFullscreen = true },
                            modifier = Modifier.testTag("in_app_room_fullscreen_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = strings.fullscreenLabel,
                                tint = ElectricOrchid,
                            )
                        }
                    }
                }

                // Read-Only Shield Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        color = RoyalPurple.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = ElectricOrchid,
                                modifier = Modifier.size(11.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.MicOff,
                                contentDescription = null,
                                tint = SoftLavender,
                                modifier = Modifier.size(11.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.VideocamOff,
                                contentDescription = null,
                                tint = SoftLavender,
                                modifier = Modifier.size(11.dp),
                            )
                            Text(
                                text = strings.inAppReadOnlyBanner,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricOrchid,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    NetworkStatusPill(status = networkStatus)
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // Loading Progress Bar
        AnimatedVisibility(visible = isLoading && !hasError && !rendererCrashed) {
            LinearProgressIndicator(
                progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = NeonViolet,
                trackColor = RoyalPurple.copy(alpha = 0.25f),
            )
        }

        // Main Room Viewport
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (!rendererCrashed) {
                key(webViewInstanceKey) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                                setBackgroundColor(android.graphics.Color.parseColor("#07060D"))
                                if (useSoftwareLayer) {
                                    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                }
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    setRendererPriorityPolicy(
                                        WebView.RENDERER_PRIORITY_IMPORTANT,
                                        /* waivedWhenNotVisible = */ false,
                                    )
                                }
                                // Allow first-party session cookies so BIGO can establish its normal public/guest
                                // web session. Third-party cookies remain blocked; no account is signed in.
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)

                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    databaseEnabled = false
                                    setGeolocationEnabled(false)
                                    offscreenPreRaster = false
                                    mediaPlaybackRequiresUserGesture = useSoftwareLayer
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                    setSupportZoom(false)
                                    builtInZoomControls = false
                                    displayZoomControls = false
                                    setSupportMultipleWindows(false)
                                    javaScriptCanOpenWindowsAutomatically = false
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    cacheMode = WebSettings.LOAD_NO_CACHE
                                    if (isDesktopMode) {
                                        userAgentString = DESKTOP_USER_AGENT
                                    }
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        progress = newProgress
                                        isLoading = newProgress < 100
                                    }

                                    override fun onCreateWindow(
                                        view: WebView?,
                                        isDialog: Boolean,
                                        isUserGesture: Boolean,
                                        resultMsg: Message?,
                                    ): Boolean = false

                                    override fun onPermissionRequest(request: PermissionRequest?) {
                                        request?.deny()
                                    }
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean = shouldBlockNavigation(request?.url)

                                    @Deprecated("Fallback for older WebView engines")
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        url: String?,
                                    ): Boolean = shouldBlockNavigation(url?.let { Uri.parse(it) })

                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        isLoading = true
                                        hasError = false
                                        errorMessage = null
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                        progress = 100
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?,
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            hasError = true
                                            isLoading = false
                                            errorMessage = error?.description?.toString()
                                        }
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?,
                                    ): Boolean {
                                        // Prevent app crash when Chromium's sandboxed renderer exits
                                        // (code -1 / emulator OOM / GPU compositor kill). Do not silently
                                        // respawn immediately so we avoid chained renderer crashes.
                                        webViewRef.value = null
                                        safelyDestroyWebView(view)
                                        isLoading = false
                                        rendererCrashed = true
                                        hasError = true
                                        errorMessage = strings.inAppRendererErrorNote
                                        return true
                                    }
                                }

                                webViewRef.value = this
                                if (BigoInputParser.isAllowedHttpsUrl(targetUrl)) {
                                    loadUrl(targetUrl, mapOf("DNT" to "1"))
                                } else {
                                    hasError = true
                                    isLoading = false
                                }
                            }
                        },
                    )
                }
            }

            if (isFullscreen) {
                Surface(
                    onClick = { isFullscreen = false },
                    color = GlassCardBase.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .testTag("in_app_room_exit_fullscreen_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FullscreenExit,
                        contentDescription = strings.exitFullscreenLabel,
                        tint = PureWhite,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp),
                    )
                }
            }

            if (hasError || rendererCrashed || !networkStatus.isConnected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBlack.copy(alpha = 0.94f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    GlassCard(accentBorder = true) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = StatusErrorRose,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = when {
                                    !networkStatus.isConnected -> strings.offlineErrorTitle
                                    else -> strings.inAppRoomLoadError
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = errorMessage ?: strings.offlineErrorBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftLavender,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            NeonPrimaryButton(
                                text = strings.refreshLabel,
                                icon = Icons.Rounded.Refresh,
                                onClick = {
                                    hasError = false
                                    errorMessage = null
                                    if (rendererCrashed) {
                                        rendererCrashed = false
                                        useSoftwareLayer = true
                                        isLoading = true
                                        webViewInstanceKey++
                                    } else {
                                        webViewRef.value?.loadUrl(targetUrl)
                                    }
                                },
                                testTag = "in_app_room_retry_button",
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun shouldBlockNavigation(uri: Uri?): Boolean {
    if (uri == null) return true
    val scheme = uri.scheme?.lowercase().orEmpty()
    if (scheme != "https") return true
    return !BigoInputParser.isAllowedHost(uri.host)
}
