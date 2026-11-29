package com.example.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected as semanticSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.preferences.AppAppearanceState
import com.example.core.preferences.AppLanguage
import com.example.core.preferences.AppThemeMode
import com.example.feature.tasks.components.yawmi24kGoldFoilSurface
import com.example.ui.components.YawmiMetallicIconBadge
import com.example.ui.components.YawmiOpaqueCardTier
import com.example.ui.components.yawmiOpaqueMetallicCardSurface
import com.example.ui.components.yawmiScreenBackground
import com.example.ui.theme.GOLD_ANTIQUE
import com.example.ui.theme.GOLD_BASE
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.GOLD_INK
import com.example.ui.theme.LIGHT_GOLD_TEXT
import com.example.ui.theme.LocalYawmiMetallicPalette

@Composable
fun StatsSettingsScreen(
  appearanceState: AppAppearanceState,
  onSelectThemeMode: (AppThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT

  LazyColumn(
    modifier = modifier.fillMaxSize().yawmiScreenBackground().testTag("screen_stats_settings"),
    contentPadding = PaddingValues(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        YawmiMetallicIconBadge(highlighted = true, size = 40.dp) {
          Icon(
            imageVector = Icons.Outlined.Insights,
            contentDescription = null,
            tint = goldAccent,
            modifier = Modifier.size(21.dp),
          )
        }
        Text(
          text = stringResource(R.string.stats_settings_title),
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    item {
      MetallicSettingsSectionCard(
        title = stringResource(R.string.section_appearance),
        icon = Icons.Outlined.Palette,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ThemeOptionChip(
            label = stringResource(R.string.theme_dark_charcoal),
            selected = appearanceState.themeMode == AppThemeMode.DARK,
            onClick = { onSelectThemeMode(AppThemeMode.DARK) },
            modifier = Modifier.weight(1f).testTag("theme_chip_dark"),
          )
          ThemeOptionChip(
            label = stringResource(R.string.theme_warm_light),
            selected = appearanceState.themeMode == AppThemeMode.LIGHT,
            onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
            modifier = Modifier.weight(1f).testTag("theme_chip_light"),
          )
          ThemeOptionChip(
            label = stringResource(R.string.theme_system),
            selected = appearanceState.themeMode == AppThemeMode.SYSTEM,
            onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
            modifier = Modifier.weight(1f).testTag("theme_chip_system"),
          )
        }
      }
    }

    item {
      MetallicSettingsSectionCard(
        title = stringResource(R.string.section_language),
        icon = Icons.Outlined.Language,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ThemeOptionChip(
            label = stringResource(R.string.language_arabic_rtl),
            selected = appearanceState.language == AppLanguage.ARABIC,
            onClick = { onSelectLanguage(AppLanguage.ARABIC) },
            modifier = Modifier.weight(1f).testTag("lang_chip_ar"),
          )
          ThemeOptionChip(
            label = stringResource(R.string.language_english_ltr),
            selected = appearanceState.language == AppLanguage.ENGLISH,
            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
            modifier = Modifier.weight(1f).testTag("lang_chip_en"),
          )
        }
      }
    }

    item {
      MetallicSettingsSectionCard(
        title = stringResource(R.string.section_analytics_preview),
        icon = Icons.Outlined.Insights,
      ) {
        Text(
          text = stringResource(R.string.analytics_foundation_desc),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        val badgeShape = RoundedCornerShape(12.dp)
        Box(
          modifier =
            Modifier.clip(badgeShape)
              .yawmi24kGoldFoilSurface(
                cornerRadius = 12.dp,
                isDark = palette.isDark,
                layoutDirection = layoutDirection,
                compactTextFriendly = true,
                showSecondaryGlint = true,
              )
        ) {
          Text(
            text = stringResource(R.string.foundation_badge),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = GOLD_INK,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun MetallicSettingsSectionCard(
  title: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val cardShape = RoundedCornerShape(20.dp)
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val dividerColor =
    if (palette.isDark) GOLD_BASE.copy(alpha = 0.24f) else GOLD_ANTIQUE.copy(alpha = 0.22f)

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .widthIn(max = 680.dp)
        .shadow(elevation = if (palette.isDark) 6.dp else 4.dp, shape = cardShape, clip = false)
        .clip(cardShape)
        .yawmiOpaqueMetallicCardSurface(
          cornerRadius = 20.dp,
          isDark = palette.isDark,
          layoutDirection = layoutDirection,
          tier = YawmiOpaqueCardTier.PROMINENT,
          showWave = true,
          showGlint = true,
          showSecondaryGlint = true,
        ),
    color = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = null,
    shape = cardShape,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        YawmiMetallicIconBadge(highlighted = true, size = 34.dp) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = goldAccent,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      HorizontalDivider(color = dividerColor)

      content()
    }
  }
}

@Composable
private fun ThemeOptionChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val chipShape = RoundedCornerShape(12.dp)

  val unselectedBg = if (palette.isDark) Color(0xFF1A150E) else Color(0xFFFCF8EE)
  val unselectedBorder =
    if (palette.isDark) Color(0xFF6B5322) else GOLD_ANTIQUE.copy(alpha = 0.35f)
  val textColor = if (selected) GOLD_INK else MaterialTheme.colorScheme.onSurfaceVariant

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .minimumInteractiveComponentSize()
        .clip(chipShape)
        .then(
          if (selected) {
            Modifier.yawmi24kGoldFoilSurface(
              cornerRadius = 12.dp,
              isDark = palette.isDark,
              layoutDirection = layoutDirection,
              isPressed = isPressed,
              compactTextFriendly = true,
              showSecondaryGlint = false,
            )
          } else {
            Modifier.background(unselectedBg, chipShape)
              .border(width = 1.dp, color = unselectedBorder, shape = chipShape)
          }
        )
        .semantics { semanticSelected = selected }
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = textColor),
          role = Role.Checkbox,
          onClick = onClick,
        )
        .padding(horizontal = 8.dp, vertical = 10.dp),
  ) {
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        ),
      color = textColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}
