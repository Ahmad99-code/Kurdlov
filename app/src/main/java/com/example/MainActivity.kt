package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.data.ThemeMode
import com.example.ui.ChatWebScreen
import com.example.ui.KurdLovTab
import com.example.ui.KurdLovViewModel
import com.example.ui.RulesScreen
import com.example.ui.SettingsScreen
import com.example.ui.localizedString
import com.example.ui.theme.KurdLovTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: KurdLovViewModel = viewModel()
      KurdLovApp(viewModel = viewModel)
    }
  }
}

private data class NavDestination(
  val tab: KurdLovTab,
  val titleEn: Int,
  val titleKu: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val navDestinations =
  listOf(
    NavDestination(
      tab = KurdLovTab.CHAT,
      titleEn = R.string.tab_chat_en,
      titleKu = R.string.tab_chat_ku,
      selectedIcon = Icons.AutoMirrored.Filled.Chat,
      unselectedIcon = Icons.AutoMirrored.Outlined.Chat,
      testTag = "nav_tab_chat",
    ),
    NavDestination(
      tab = KurdLovTab.RULES,
      titleEn = R.string.tab_rules_en,
      titleKu = R.string.tab_rules_ku,
      selectedIcon = Icons.Filled.Gavel,
      unselectedIcon = Icons.Outlined.Gavel,
      testTag = "nav_tab_rules",
    ),
    NavDestination(
      tab = KurdLovTab.SETTINGS,
      titleEn = R.string.tab_settings_en,
      titleKu = R.string.tab_settings_ku,
      selectedIcon = Icons.Filled.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      testTag = "nav_tab_settings",
    ),
  )

@Composable
fun KurdLovApp(viewModel: KurdLovViewModel) {
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val webState by viewModel.webState.collectAsStateWithLifecycle()

  val isDark =
    when (preferences.themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val layoutDirection =
    if (preferences.language == AppLanguage.KURDISH) LayoutDirection.Rtl else LayoutDirection.Ltr

  val rootView = LocalView.current
  DisposableEffect(preferences.keepScreenAwake) {
    rootView.keepScreenOn = preferences.keepScreenAwake
    onDispose { rootView.keepScreenOn = false }
  }

  BackHandler(enabled = selectedTab != KurdLovTab.CHAT) {
    viewModel.selectTab(KurdLovTab.CHAT)
  }

  BackHandler(enabled = selectedTab == KurdLovTab.CHAT && webState.canGoBack) {
    viewModel.goBackInWebView()
  }

  CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    KurdLovTheme(darkTheme = isDark) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          contentWindowInsets = WindowInsets.safeDrawing,
          bottomBar = {
            if (!useNavigationRail) {
              NavigationBar(windowInsets = WindowInsets.navigationBars) {
                navDestinations.forEach { dest ->
                  val selected = selectedTab == dest.tab
                  val label = localizedString(preferences.language, dest.titleEn, dest.titleKu)
                  NavigationBarItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(dest.tab) },
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = label,
                      )
                    },
                    label = { Text(label) },
                    modifier = Modifier.testTag(dest.testTag),
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Row(
            modifier =
              Modifier.fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
          ) {
            if (useNavigationRail) {
              NavigationRail {
                navDestinations.forEach { dest ->
                  val selected = selectedTab == dest.tab
                  val label = localizedString(preferences.language, dest.titleEn, dest.titleKu)
                  NavigationRailItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(dest.tab) },
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = label,
                      )
                    },
                    label = { Text(label) },
                    modifier = Modifier.testTag(dest.testTag),
                  )
                }
              }
            }

            KurdLovContentPane(
              selectedTab = selectedTab,
              preferences = preferences,
              webState = webState,
              viewModel = viewModel,
              modifier = Modifier.weight(1f).fillMaxSize(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun KurdLovContentPane(
  selectedTab: KurdLovTab,
  preferences: com.example.data.UserPreferences,
  webState: com.example.ui.WebUiState,
  viewModel: KurdLovViewModel,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier) {
    // Keep ChatWebScreen mounted so switching to Rules/Settings preserves live chat session
    ChatWebScreen(
      webState = webState,
      language = preferences.language,
      immersiveChat = preferences.immersiveChat,
      webCommands = viewModel.webCommands,
      onProgressChanged = viewModel::onProgressChanged,
      onPageStarted = viewModel::onPageStarted,
      onPageFinished = viewModel::onPageFinished,
      onWebError = viewModel::onWebError,
      onReload = viewModel::reloadPage,
      onGoHome = viewModel::goHome,
      onGoBack = viewModel::goBackInWebView,
      onToggleLanguage = viewModel::toggleLanguage,
      onToggleImmersive = { viewModel.setImmersiveChat(!preferences.immersiveChat) },
      modifier = Modifier.fillMaxSize(),
    )

    AnimatedVisibility(
      visible = selectedTab == KurdLovTab.RULES,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      RulesScreen(
        language = preferences.language,
        onToggleLanguage = viewModel::toggleLanguage,
        onEnterChat = { viewModel.selectTab(KurdLovTab.CHAT) },
        modifier = Modifier.fillMaxSize(),
      )
    }

    AnimatedVisibility(
      visible = selectedTab == KurdLovTab.SETTINGS,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      SettingsScreen(
        preferences = preferences,
        onLanguageSelected = viewModel::setLanguage,
        onThemeModeSelected = viewModel::setThemeMode,
        onImmersiveChanged = viewModel::setImmersiveChat,
        onKeepScreenAwakeChanged = viewModel::setKeepScreenAwake,
        onClearCacheConfirmed = viewModel::clearWebCache,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}
