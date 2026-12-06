package com.example.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage

private data class CommunityRule(
  val icon: ImageVector,
  val titleEn: Int,
  val titleKu: Int,
  val descEn: Int,
  val descKu: Int,
)

private val communityRules =
  listOf(
    CommunityRule(
      icon = Icons.Filled.Favorite,
      titleEn = R.string.rule_1_title_en,
      titleKu = R.string.rule_1_title_ku,
      descEn = R.string.rule_1_desc_en,
      descKu = R.string.rule_1_desc_ku,
    ),
    CommunityRule(
      icon = Icons.Filled.Block,
      titleEn = R.string.rule_2_title_en,
      titleKu = R.string.rule_2_title_ku,
      descEn = R.string.rule_2_desc_en,
      descKu = R.string.rule_2_desc_ku,
    ),
    CommunityRule(
      icon = Icons.Filled.Lock,
      titleEn = R.string.rule_3_title_en,
      titleKu = R.string.rule_3_title_ku,
      descEn = R.string.rule_3_desc_en,
      descKu = R.string.rule_3_desc_ku,
    ),
    CommunityRule(
      icon = Icons.Filled.VerifiedUser,
      titleEn = R.string.rule_4_title_en,
      titleKu = R.string.rule_4_title_ku,
      descEn = R.string.rule_4_desc_en,
      descKu = R.string.rule_4_desc_ku,
    ),
    CommunityRule(
      icon = Icons.Filled.Gavel,
      titleEn = R.string.rule_5_title_en,
      titleKu = R.string.rule_5_title_ku,
      descEn = R.string.rule_5_desc_en,
      descKu = R.string.rule_5_desc_ku,
    ),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(
  language: AppLanguage,
  onToggleLanguage: () -> Unit,
  onEnterChat: () -> Unit,
  modifier: Modifier = Modifier,
) {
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
            text = localizedString(language, R.string.tab_rules_en, R.string.tab_rules_ku),
            style = MaterialTheme.typography.titleLarge,
          )
        },
        actions = {
          FilledTonalIconButton(
            onClick = onToggleLanguage,
            modifier = Modifier.padding(end = 8.dp).testTag("rules_language_button"),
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
        },
      )

      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
          modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            RulesHeroBanner(language = language)
          }

          itemsIndexed(communityRules) { index, rule ->
            RuleCard(index = index + 1, rule = rule, language = language)
          }

          item {
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Shield,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text =
                    localizedString(
                      language,
                      R.string.rules_footer_note_en,
                      R.string.rules_footer_note_ku,
                    ),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }

          item {
            Button(
              onClick = onEnterChat,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("rules_enter_chat_button"),
            ) {
              Icon(imageVector = Icons.AutoMirrored.Filled.Chat, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  localizedString(
                    language,
                    R.string.rules_cta_join_en,
                    R.string.rules_cta_join_ku,
                  ),
                style = MaterialTheme.typography.titleMedium,
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun RulesHeroBanner(language: AppLanguage) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(190.dp)
        .clip(MaterialTheme.shapes.large)
  ) {
    Image(
      painter = painterResource(id = R.drawable.kurdlov_banner_1796485772974),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color(0x33130B12), Color(0xD91A0D18))
            )
          )
    )
    Column(
      modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text =
          localizedString(
            language,
            R.string.rules_hero_title_en,
            R.string.rules_hero_title_ku,
          ),
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text =
          localizedString(
            language,
            R.string.rules_hero_subtitle_en,
            R.string.rules_hero_subtitle_ku,
          ),
        style = MaterialTheme.typography.bodyMedium,
        color = Color(0xFFF7EAEF),
      )
    }
  }
}

@Composable
private fun RuleCard(index: Int, rule: CommunityRule, language: AppLanguage) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
      ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = rule.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text =
            "$index. " +
              localizedString(
                language,
                rule.titleEn,
                rule.titleKu,
              ),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = localizedString(language, rule.descEn, rule.descKu),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
