package com.example.feature.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.feature.tasks.components.yawmi24kGoldFoilSurface
import com.example.ui.components.YawmiOpaqueCardTier
import com.example.ui.components.yawmiOpaqueMetallicCardSurface
import com.example.ui.components.yawmiScreenBackground
import com.example.ui.theme.GOLD_ANTIQUE
import com.example.ui.theme.GOLD_BASE
import com.example.ui.theme.GOLD_BRIGHT
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.GOLD_INK
import com.example.ui.theme.LIGHT_GOLD_TEXT
import com.example.ui.theme.LocalYawmiMetallicPalette

@Composable
fun FoundationDestinationPlaceholder(
  title: String,
  description: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val cardShape = RoundedCornerShape(22.dp)
  val badgeShape = RoundedCornerShape(12.dp)
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val dividerColor =
    if (palette.isDark) GOLD_BASE.copy(alpha = 0.24f) else GOLD_ANTIQUE.copy(alpha = 0.22f)

  Box(
    modifier = modifier.fillMaxSize().yawmiScreenBackground().padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 520.dp)
          .shadow(elevation = if (palette.isDark) 6.dp else 4.dp, shape = cardShape, clip = false)
          .clip(cardShape)
          .yawmiOpaqueMetallicCardSurface(
            cornerRadius = 22.dp,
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        PlaceholderGoldHaloBadge(isDark = palette.isDark) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = goldAccent,
            modifier = Modifier.size(30.dp),
          )
        }

        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )

        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        HorizontalDivider(
          color = dividerColor,
          modifier = Modifier.padding(horizontal = 16.dp),
        )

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
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun PlaceholderGoldHaloBadge(
  isDark: Boolean,
  iconContent: @Composable () -> Unit,
) {
  val medallionBg = if (isDark) Color(0xFF282011) else Color(0xFFF6E7BE)
  val medallionBorder =
    if (isDark) GOLD_BASE.copy(alpha = 0.62f) else LIGHT_GOLD_TEXT.copy(alpha = 0.45f)

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.size(74.dp).drawWithCache {
        val glowColor =
          if (isDark) GOLD_BRIGHT.copy(alpha = 0.20f) else GOLD_BASE.copy(alpha = 0.14f)
        val sparkleColor =
          if (isDark) GOLD_CHAMPAGNE.copy(alpha = 0.65f) else GOLD_BASE.copy(alpha = 0.48f)
        val sparkleSoft = sparkleColor.copy(alpha = 0.35f)
        onDrawBehind {
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(glowColor, Color.Transparent),
                center = center,
                radius = size.minDimension * 0.52f,
              ),
            radius = size.minDimension * 0.52f,
            center = center,
          )
          drawCircle(
            color = sparkleColor,
            radius = 2.dp.toPx(),
            center = Offset(size.width * 0.14f, size.height * 0.28f),
          )
          drawCircle(
            color = sparkleSoft,
            radius = 1.5.dp.toPx(),
            center = Offset(size.width * 0.86f, size.height * 0.24f),
          )
          drawCircle(
            color = sparkleSoft,
            radius = 1.3.dp.toPx(),
            center = Offset(size.width * 0.80f, size.height * 0.78f),
          )
        }
      },
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(56.dp)
          .clip(CircleShape)
          .background(medallionBg)
          .border(width = 1.2.dp, color = medallionBorder, shape = CircleShape),
    ) {
      iconContent()
    }
  }
}
