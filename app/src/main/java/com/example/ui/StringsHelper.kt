package com.example.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.data.AppLanguage

@Composable
fun localizedString(
  language: AppLanguage,
  @StringRes englishRes: Int,
  @StringRes kurdishRes: Int,
): String {
  val targetRes = if (language == AppLanguage.KURDISH) kurdishRes else englishRes
  return stringResource(id = targetRes)
}
