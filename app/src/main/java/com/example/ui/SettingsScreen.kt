package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ThemeMode
import com.example.data.UserPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  onLanguageSelected: (AppLanguage) -> Unit,
  onThemeModeSelected: (ThemeMode) -> Unit,
  onImmersiveChanged: (Boolean) -> Unit,
  onKeepScreenAwakeChanged: (Boolean) -> Unit,
  onClearCacheConfirmed: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val language = preferences.language
  var showClearDialog by remember { mutableStateOf(false) }

  val shareMessage = localizedString(language, R.string.share_message_en, R.string.share_message_ku)
  val clearedToast =
    localizedString(language, R.string.cache_cleared_toast_en, R.string.cache_cleared_toast_ku)

  Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
    Column(modifier = Modifier.fillMaxSize()) {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
        title = {
          Text(
            text =
              localizedString(
                language,
                R.string.settings_title_en,
                R.string.settings_title_ku,
              ),
            style = MaterialTheme.typography.titleLarge,
          )
        },
      )

      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
          modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            AboutCard(
              language = language,
              onShare = {
                val shareIntent =
                  Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                  }
                runCatching { context.startActivity(Intent.createChooser(shareIntent, "KurdLov")) }
              },
              onOpenBrowser = {
                val browserIntent =
                  Intent(Intent.ACTION_VIEW, Uri.parse(KurdLovViewModel.KURDLOV_HOME_URL))
                runCatching { context.startActivity(browserIntent) }
              },
            )
          }

          item {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                SectionLabel(
                  icon = Icons.Filled.Translate,
                  title =
                    localizedString(
                      language,
                      R.string.settings_language_label_en,
                      R.string.settings_language_label_ku,
                    ),
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                  SegmentedButton(
                    selected = language == AppLanguage.ENGLISH,
                    onClick = { onLanguageSelected(AppLanguage.ENGLISH) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("lang_english_button"),
                  ) {
                    Text(stringResource(id = R.string.settings_language_en))
                  }
                  SegmentedButton(
                    selected = language == AppLanguage.KURDISH,
                    onClick = { onLanguageSelected(AppLanguage.KURDISH) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("lang_kurdish_button"),
                  ) {
                    Text(stringResource(id = R.string.settings_language_ku))
                  }
                }
              }
            }
          }

          item {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                SectionLabel(
                  icon = Icons.Filled.Brightness6,
                  title =
                    localizedString(
                      language,
                      R.string.settings_theme_label_en,
                      R.string.settings_theme_label_ku,
                    ),
                )
                val modes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                  modes.forEachIndexed { index, mode ->
                    val label =
                      when (mode) {
                        ThemeMode.SYSTEM ->
                          localizedString(
                            language,
                            R.string.settings_theme_system_en,
                            R.string.settings_theme_system_ku,
                          )
                        ThemeMode.LIGHT ->
                          localizedString(
                            language,
                            R.string.settings_theme_light_en,
                            R.string.settings_theme_light_ku,
                          )
                        ThemeMode.DARK ->
                          localizedString(
                            language,
                            R.string.settings_theme_dark_en,
                            R.string.settings_theme_dark_ku,
                          )
                      }
                    SegmentedButton(
                      selected = preferences.themeMode == mode,
                      onClick = { onThemeModeSelected(mode) },
                      shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                      modifier = Modifier.testTag("theme_${mode.name.lowercase()}_button"),
                    ) {
                      Text(label, maxLines = 1)
                    }
                  }
                }
              }
            }
          }

          item {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(vertical = 6.dp)) {
                SwitchSettingRow(
                  icon = Icons.Filled.Fullscreen,
                  title =
                    localizedString(
                      language,
                      R.string.settings_immersive_title_en,
                      R.string.settings_immersive_title_ku,
                    ),
                  subtitle =
                    localizedString(
                      language,
                      R.string.settings_immersive_desc_en,
                      R.string.settings_immersive_desc_ku,
                    ),
                  checked = preferences.immersiveChat,
                  onCheckedChange = onImmersiveChanged,
                  testTag = "switch_immersive_chat",
                )
                SwitchSettingRow(
                  icon = Icons.Filled.Visibility,
                  title =
                    localizedString(
                      language,
                      R.string.settings_keep_screen_title_en,
                      R.string.settings_keep_screen_title_ku,
                    ),
                  subtitle =
                    localizedString(
                      language,
                      R.string.settings_keep_screen_desc_en,
                      R.string.settings_keep_screen_desc_ku,
                    ),
                  checked = preferences.keepScreenAwake,
                  onCheckedChange = onKeepScreenAwakeChanged,
                  testTag = "switch_keep_screen_awake",
                )
              }
            }
          }

          item {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .clickable { showClearDialog = true }
                  .testTag("clear_cache_card"),
            ) {
              Row(
                modifier = Modifier.padding(16.dp).minimumInteractiveComponentSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.DeleteSweep,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text =
                      localizedString(
                        language,
                        R.string.settings_clear_cache_en,
                        R.string.settings_clear_cache_ku,
                      ),
                    style = MaterialTheme.typography.titleMedium,
                  )
                  Text(
                    text =
                      localizedString(
                        language,
                        R.string.settings_clear_cache_desc_en,
                        R.string.settings_clear_cache_desc_ku,
                      ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = {
        Text(
          localizedString(
            language,
            R.string.dialog_clear_title_en,
            R.string.dialog_clear_title_ku,
          )
        )
      },
      text = {
        Text(
          localizedString(
            language,
            R.string.dialog_clear_body_en,
            R.string.dialog_clear_body_ku,
          )
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showClearDialog = false
            onClearCacheConfirmed()
            Toast.makeText(context, clearedToast, Toast.LENGTH_SHORT).show()
          },
          modifier = Modifier.testTag("confirm_clear_cache_button"),
        ) {
          Text(localizedString(language, R.string.dialog_confirm_en, R.string.dialog_confirm_ku))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showClearDialog = false },
          modifier = Modifier.testTag("cancel_clear_cache_button"),
        ) {
          Text(localizedString(language, R.string.dialog_cancel_en, R.string.dialog_cancel_ku))
        }
      },
    )
  }
}

@Composable
private fun AboutCard(
  language: AppLanguage,
  onShare: () -> Unit,
  onOpenBrowser: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.kurdlov_icon_1796485772382),
          contentDescription = stringResource(id = R.string.app_name),
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(56.dp).clip(CircleShape),
        )
        Column {
          Text(
            text = localizedString(language, R.string.about_title_en, R.string.about_title_ku),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "https://kurdlov.com/",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
      Text(
        text = localizedString(language, R.string.about_desc_en, R.string.about_desc_ku),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = onShare,
          modifier = Modifier.weight(1f).height(48.dp).testTag("settings_share_button"),
        ) {
          Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(localizedString(language, R.string.action_share_en, R.string.action_share_ku))
        }
        OutlinedButton(
          onClick = onOpenBrowser,
          modifier = Modifier.weight(1f).height(48.dp).testTag("settings_browser_button"),
        ) {
          Icon(
            Icons.Filled.OpenInBrowser,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            localizedString(
              language,
              R.string.action_open_browser_en,
              R.string.action_open_browser_ku,
            ),
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun SectionLabel(icon: ImageVector, title: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    Text(text = title, style = MaterialTheme.typography.titleMedium)
  }
}

@Composable
private fun SwitchSettingRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
