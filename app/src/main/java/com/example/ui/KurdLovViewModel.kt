package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.PreferencesRepository
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class KurdLovTab(val route: String) {
  CHAT("chat"),
  RULES("rules"),
  SETTINGS("settings"),
}

sealed interface WebCommand {
  data object Reload : WebCommand

  data object GoHome : WebCommand

  data object GoBack : WebCommand

  data object ClearCacheAndReset : WebCommand
}

data class WebUiState(
  val currentUrl: String = KurdLovViewModel.KURDLOV_HOME_URL,
  val pageTitle: String = "KurdLov",
  val loadingProgress: Int = 0,
  val isLoading: Boolean = true,
  val isRefreshing: Boolean = false,
  val hasError: Boolean = false,
  val errorMessage: String? = null,
  val canGoBack: Boolean = false,
)

class KurdLovViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = PreferencesRepository(application.applicationContext)

  val preferences: StateFlow<UserPreferences> =
    repository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserPreferences(),
    )

  private val _selectedTab = MutableStateFlow(KurdLovTab.CHAT)
  val selectedTab: StateFlow<KurdLovTab> = _selectedTab.asStateFlow()

  private val _webState = MutableStateFlow(WebUiState())
  val webState: StateFlow<WebUiState> = _webState.asStateFlow()

  private val _webCommands = MutableSharedFlow<WebCommand>(extraBufferCapacity = 8)
  val webCommands = _webCommands.asSharedFlow()

  fun selectTab(tab: KurdLovTab) {
    _selectedTab.value = tab
  }

  fun toggleLanguage() {
    val next =
      if (preferences.value.language == AppLanguage.ENGLISH) AppLanguage.KURDISH
      else AppLanguage.ENGLISH
    viewModelScope.launch { repository.setLanguage(next) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { repository.setLanguage(language) }
  }

  fun setThemeMode(themeMode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(themeMode) }
  }

  fun setImmersiveChat(enabled: Boolean) {
    viewModelScope.launch { repository.setImmersiveChat(enabled) }
  }

  fun setKeepScreenAwake(enabled: Boolean) {
    viewModelScope.launch { repository.setKeepScreenAwake(enabled) }
  }

  fun onProgressChanged(progress: Int) {
    _webState.update {
      it.copy(
        loadingProgress = progress,
        isLoading = progress in 1..99,
        isRefreshing = if (progress >= 100) false else it.isRefreshing,
      )
    }
  }

  fun onPageStarted(url: String?, canGoBack: Boolean) {
    _webState.update {
      it.copy(
        currentUrl = url ?: it.currentUrl,
        isLoading = true,
        hasError = false,
        errorMessage = null,
        canGoBack = canGoBack,
      )
    }
  }

  fun onPageFinished(url: String?, title: String?, canGoBack: Boolean) {
    _webState.update {
      it.copy(
        currentUrl = url ?: it.currentUrl,
        pageTitle = title?.takeIf { t -> t.isNotBlank() } ?: "KurdLov",
        isLoading = false,
        isRefreshing = false,
        canGoBack = canGoBack,
      )
    }
  }

  fun onWebError(description: String?) {
    _webState.update {
      it.copy(
        isLoading = false,
        isRefreshing = false,
        hasError = true,
        errorMessage = description,
      )
    }
  }

  fun onPullToRefresh() {
    _webState.update { it.copy(isRefreshing = true, hasError = false) }
    _webCommands.tryEmit(WebCommand.Reload)
  }

  fun reloadPage() {
    _webState.update { it.copy(hasError = false, isLoading = true) }
    _webCommands.tryEmit(WebCommand.Reload)
  }

  fun goHome() {
    _webState.update { it.copy(hasError = false, isLoading = true) }
    _webCommands.tryEmit(WebCommand.GoHome)
  }

  fun goBackInWebView() {
    _webCommands.tryEmit(WebCommand.GoBack)
  }

  fun clearWebCache() {
    _webCommands.tryEmit(WebCommand.ClearCacheAndReset)
    _selectedTab.value = KurdLovTab.CHAT
  }

  companion object {
    const val KURDLOV_HOME_URL = "https://kurdlov.com/"
  }
}
