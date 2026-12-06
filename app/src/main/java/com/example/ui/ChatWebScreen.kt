package com.example.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.AppLanguage
import kotlinx.coroutines.flow.SharedFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatWebScreen(
  webState: WebUiState,
  language: AppLanguage,
  immersiveChat: Boolean,
  webCommands: SharedFlow<WebCommand>,
  onProgressChanged: (Int) -> Unit,
  onPageStarted: (String?, Boolean) -> Unit,
  onPageFinished: (String?, String?, Boolean) -> Unit,
  onWebError: (String?) -> Unit,
  onReload: () -> Unit,
  onGoHome: () -> Unit,
  onGoBack: () -> Unit,
  onToggleLanguage: () -> Unit,
  onToggleImmersive: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var menuExpanded by remember { mutableStateOf(false) }
  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }

  val shareMessage = localizedString(language, R.string.share_message_en, R.string.share_message_ku)

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
      pendingFileCallback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
      pendingFileCallback = null
    }

  LaunchedEffect(webCommands) {
    webCommands.collect { command ->
      val wv = webViewRef ?: return@collect
      when (command) {
        WebCommand.Reload -> wv.reload()
        WebCommand.GoHome -> wv.loadUrl(KurdLovViewModel.KURDLOV_HOME_URL)
        WebCommand.GoBack -> if (wv.canGoBack()) wv.goBack()
        WebCommand.ClearCacheAndReset -> {
          wv.clearCache(true)
          wv.clearHistory()
          CookieManager.getInstance().removeAllCookies(null)
          CookieManager.getInstance().flush()
          wv.loadUrl(KurdLovViewModel.KURDLOV_HOME_URL)
        }
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      pendingFileCallback?.onReceiveValue(null)
      pendingFileCallback = null
    }
  }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    AnimatedVisibility(
      visible = !immersiveChat,
      enter = slideInVertically { -it } + fadeIn(),
      exit = slideOutVertically { -it } + fadeOut(),
    ) {
      Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
        Column {
          TopAppBar(
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
              ),
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.kurdlov_icon_1796485772382),
                  contentDescription = stringResource(id = R.string.app_name),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(34.dp).clip(CircleShape),
                )
                Column {
                  Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text =
                      localizedString(
                        language,
                        R.string.chat_brand_subtitle_en,
                        R.string.chat_brand_subtitle_ku,
                      ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            },
            actions = {
              if (webState.canGoBack) {
                IconButton(
                  onClick = onGoBack,
                  modifier = Modifier.testTag("chat_back_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription =
                      localizedString(language, R.string.action_back_en, R.string.action_back_ku),
                  )
                }
              }
              IconButton(
                onClick = onReload,
                modifier = Modifier.testTag("chat_reload_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription =
                    localizedString(language, R.string.action_reload_en, R.string.action_reload_ku),
                )
              }
              IconButton(
                onClick = onToggleLanguage,
                modifier = Modifier.testTag("chat_language_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Translate,
                  contentDescription =
                    localizedString(
                      language,
                      R.string.settings_language_label_en,
                      R.string.settings_language_label_ku,
                    ),
                )
              }
              Box {
                IconButton(
                  onClick = { menuExpanded = true },
                  modifier = Modifier.testTag("chat_more_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More options",
                  )
                }
                DropdownMenu(
                  expanded = menuExpanded,
                  onDismissRequest = { menuExpanded = false },
                ) {
                  DropdownMenuItem(
                    text = {
                      Text(
                        localizedString(
                          language,
                          R.string.action_home_en,
                          R.string.action_home_ku,
                        )
                      )
                    },
                    leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    onClick = {
                      menuExpanded = false
                      onGoHome()
                    },
                    modifier = Modifier.testTag("menu_home_item"),
                  )
                  DropdownMenuItem(
                    text = {
                      Text(
                        localizedString(
                          language,
                          R.string.action_fullscreen_en,
                          R.string.action_fullscreen_ku,
                        )
                      )
                    },
                    leadingIcon = { Icon(Icons.Filled.Fullscreen, contentDescription = null) },
                    onClick = {
                      menuExpanded = false
                      onToggleImmersive()
                    },
                    modifier = Modifier.testTag("menu_immersive_item"),
                  )
                  DropdownMenuItem(
                    text = {
                      Text(
                        localizedString(
                          language,
                          R.string.action_share_en,
                          R.string.action_share_ku,
                        )
                      )
                    },
                    leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                    onClick = {
                      menuExpanded = false
                      val shareIntent =
                        Intent(Intent.ACTION_SEND).apply {
                          type = "text/plain"
                          putExtra(Intent.EXTRA_TEXT, shareMessage)
                        }
                      runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, "KurdLov"))
                      }
                    },
                    modifier = Modifier.testTag("menu_share_item"),
                  )
                  DropdownMenuItem(
                    text = {
                      Text(
                        localizedString(
                          language,
                          R.string.action_open_browser_en,
                          R.string.action_open_browser_ku,
                        )
                      )
                    },
                    leadingIcon = { Icon(Icons.Filled.OpenInBrowser, contentDescription = null) },
                    onClick = {
                      menuExpanded = false
                      val browserIntent =
                        Intent(Intent.ACTION_VIEW, Uri.parse(webState.currentUrl))
                      runCatching { context.startActivity(browserIntent) }
                    },
                    modifier = Modifier.testTag("menu_browser_item"),
                  )
                }
              }
            },
          )
          if (webState.isLoading) {
            LinearProgressIndicator(
              progress = { (webState.loadingProgress.coerceIn(5, 100)) / 100f },
              modifier = Modifier.fillMaxWidth().height(3.dp),
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
          }
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      KurdLovWebView(
        onWebViewCreated = { webViewRef = it },
        onProgressChanged = onProgressChanged,
        onPageStarted = onPageStarted,
        onPageFinished = onPageFinished,
        onWebError = onWebError,
        onOpenFileChooser = { callback ->
          pendingFileCallback?.onReceiveValue(null)
          pendingFileCallback = callback
          photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        modifier = Modifier.fillMaxSize().testTag("kurdlov_webview"),
      )

      if (immersiveChat && !webState.hasError) {
        FilledTonalIconButton(
          onClick = onToggleImmersive,
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(12.dp)
              .size(48.dp)
              .testTag("exit_immersive_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.FullscreenExit,
            contentDescription =
              localizedString(
                language,
                R.string.action_exit_fullscreen_en,
                R.string.action_exit_fullscreen_ku,
              ),
          )
        }
      }

      if (webState.hasError) {
        OfflineErrorOverlay(
          language = language,
          onRetry = onReload,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun KurdLovWebView(
  onWebViewCreated: (WebView) -> Unit,
  onProgressChanged: (Int) -> Unit,
  onPageStarted: (String?, Boolean) -> Unit,
  onPageFinished: (String?, String?, Boolean) -> Unit,
  onWebError: (String?) -> Unit,
  onOpenFileChooser: (ValueCallback<Array<Uri>>) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  AndroidView(
    modifier = modifier,
    factory = { ctx ->
      WebView(ctx).apply {
        layoutParams =
          ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )
        settings.apply {
          javaScriptEnabled = true
          domStorageEnabled = true
          databaseEnabled = true
          allowFileAccess = false
          allowContentAccess = true
          loadWithOverviewMode = true
          useWideViewPort = true
          builtInZoomControls = false
          displayZoomControls = false
          mediaPlaybackRequiresUserGesture = false
          mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
          cacheMode = WebSettings.LOAD_DEFAULT
          userAgentString = "$userAgentString KurdLovAndroidApp/1.0"
        }

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(this, true)

        webViewClient =
          object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
              view: WebView?,
              request: WebResourceRequest?,
            ): Boolean {
              val uri = request?.url ?: return false
              val host = uri.host?.lowercase().orEmpty()
              val scheme = uri.scheme?.lowercase().orEmpty()

              if ((scheme == "https" || scheme == "http") &&
                (host == "kurdlov.com" || host.endsWith(".kurdlov.com"))
              ) {
                return false
              }

              runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
              }
              return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
              onPageStarted(url, view?.canGoBack() ?: false)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
              CookieManager.getInstance().flush()
              onPageFinished(url, view?.title, view?.canGoBack() ?: false)
            }

            override fun onReceivedError(
              view: WebView?,
              request: WebResourceRequest?,
              error: WebResourceError?,
            ) {
              if (request?.isForMainFrame == true) {
                onWebError(error?.description?.toString())
              }
            }
          }

        webChromeClient =
          object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
              onProgressChanged(newProgress)
            }

            override fun onShowFileChooser(
              webView: WebView?,
              filePathCallback: ValueCallback<Array<Uri>>?,
              fileChooserParams: FileChooserParams?,
            ): Boolean {
              if (filePathCallback == null) return false
              onOpenFileChooser(filePathCallback)
              return true
            }
          }

        onWebViewCreated(this)
        loadUrl(KurdLovViewModel.KURDLOV_HOME_URL)
      }
    },
  )
}

@Composable
private fun OfflineErrorOverlay(
  language: AppLanguage,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(modifier = modifier, color = MaterialTheme.colorScheme.background) {
    Column(
      modifier = Modifier.fillMaxSize().padding(28.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(84.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.WifiOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(20.dp))
      Text(
        text =
          localizedString(
            language,
            R.string.offline_title_en,
            R.string.offline_title_ku,
          ),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text =
          localizedString(
            language,
            R.string.offline_body_en,
            R.string.offline_body_ku,
          ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(24.dp))
      Button(
        onClick = onRetry,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.height(50.dp).testTag("retry_connection_button"),
      ) {
        Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            localizedString(
              language,
              R.string.action_retry_en,
              R.string.action_retry_ku,
            )
        )
      }
    }
  }
}
