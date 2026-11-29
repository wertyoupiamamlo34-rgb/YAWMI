package com.example.feature.tasks.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected as semanticSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.YawmiOpaqueCardTier
import com.example.ui.components.yawmiOpaqueMetallicCardSurface
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.GOLD_ANTIQUE
import com.example.ui.theme.GOLD_BASE
import com.example.ui.theme.GOLD_BRIGHT
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.GOLD_INK
import com.example.ui.theme.LIGHT_GOLD_TEXT
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LocalYawmiMetallicPalette
import com.example.ui.theme.LocalYawmiSemanticColors

@Composable
internal fun taskEditorGoldAccentColor(): Color {
  val palette = LocalYawmiMetallicPalette.current
  return if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
}

@Composable
internal fun taskEditorGoldDividerColor(): Color {
  val palette = LocalYawmiMetallicPalette.current
  return if (palette.isDark) GOLD_BASE.copy(alpha = 0.24f) else GOLD_ANTIQUE.copy(alpha = 0.22f)
}

@Composable
internal fun taskEditorSecondaryLabelColor(): Color {
  val palette = LocalYawmiMetallicPalette.current
  return if (palette.isDark) Color(0xFFE3DDD0) else Color(0xFF4F493F)
}

@Composable
internal fun taskEditorGoldTextFieldColors(): TextFieldColors {
  val palette = LocalYawmiMetallicPalette.current
  val focusedGold = if (palette.isDark) GOLD_BRIGHT else LIGHT_GOLD_TEXT
  val unfocusedGold =
    if (palette.isDark) Color(0xFFA67F2E) else Color(0xFFB38E3E)
  val focusedLabel = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val unfocusedLabel = taskEditorSecondaryLabelColor()
  val focusedContainer = if (palette.isDark) Color(0xFF1F180E) else Color(0xFFFFFFFF)
  val unfocusedContainer = if (palette.isDark) Color(0xFF17130C) else Color(0xFFFCF8EE)
  val errorContainer = if (palette.isDark) Color(0xFF241310) else Color(0xFFFFF5F3)
  val textColor = if (palette.isDark) DarkTextPrimary else LightTextPrimary
  val placeholderColor =
    if (palette.isDark) Color(0xFFAFA695) else Color(0xFF6B6356)

  return OutlinedTextFieldDefaults.colors(
    focusedTextColor = textColor,
    unfocusedTextColor = textColor,
    focusedContainerColor = focusedContainer,
    unfocusedContainerColor = unfocusedContainer,
    errorContainerColor = errorContainer,
    focusedBorderColor = focusedGold,
    unfocusedBorderColor = unfocusedGold,
    errorBorderColor = MaterialTheme.colorScheme.error,
    focusedLabelColor = focusedLabel,
    unfocusedLabelColor = unfocusedLabel,
    errorLabelColor = MaterialTheme.colorScheme.error,
    focusedPlaceholderColor = placeholderColor,
    unfocusedPlaceholderColor = placeholderColor,
    cursorColor = focusedGold,
    errorCursorColor = MaterialTheme.colorScheme.error,
    errorSupportingTextColor = MaterialTheme.colorScheme.error,
  )
}

@Composable
internal fun taskEditorGoldSwitchColors(): SwitchColors {
  val palette = LocalYawmiMetallicPalette.current
  return SwitchDefaults.colors(
    checkedThumbColor = GOLD_INK,
    checkedTrackColor = GOLD_BASE,
    checkedBorderColor = GOLD_CHAMPAGNE.copy(alpha = 0.72f),
    uncheckedThumbColor = if (palette.isDark) Color(0xFFCEC5B3) else Color(0xFF706553),
    uncheckedTrackColor = if (palette.isDark) Color(0xFF1F1A12) else Color(0xFFECE4D2),
    uncheckedBorderColor = if (palette.isDark) Color(0xFF6B5322) else Color(0xFFBFA66B),
    disabledCheckedThumbColor = GOLD_INK.copy(alpha = 0.55f),
    disabledCheckedTrackColor = GOLD_BASE.copy(alpha = 0.35f),
    disabledUncheckedThumbColor = if (palette.isDark) Color(0xFF777063) else Color(0xFFA59C8C),
    disabledUncheckedTrackColor = if (palette.isDark) Color(0xFF17140F) else Color(0xFFF3EEE3),
    disabledUncheckedBorderColor = if (palette.isDark) Color(0xFF3A301C) else Color(0xFFD9CDB2),
  )
}

internal fun Modifier.taskEditorGoldFrame(
  cornerRadius: Dp,
  shape: Shape,
  isError: Boolean = false,
  showCornerGlint: Boolean = true,
  prominent: Boolean = false,
  useOpaqueSurface: Boolean = false,
  tier: YawmiOpaqueCardTier =
    if (prominent) YawmiOpaqueCardTier.PROMINENT else YawmiOpaqueCardTier.STANDARD,
  showWave: Boolean = false,
  showSecondaryGlint: Boolean = false,
): Modifier = composed {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val errorColor = MaterialTheme.colorScheme.error
  if (useOpaqueSurface) {
    val elevation =
      if (isError) 0.dp
      else if (tier == YawmiOpaqueCardTier.PROMINENT) (if (palette.isDark) 5.dp else 3.dp)
      else (if (palette.isDark) 2.dp else 1.5.dp)
    this
      .shadow(elevation = elevation, shape = shape, clip = false)
      .clip(shape)
      .yawmiOpaqueMetallicCardSurface(
        cornerRadius = cornerRadius,
        isDark = palette.isDark,
        layoutDirection = layoutDirection,
        tier = tier,
        isError = isError,
        errorColor = errorColor,
        showWave = showWave,
        showGlint = showCornerGlint,
        showSecondaryGlint = showSecondaryGlint,
      )
  } else if (isError) {
    this.clip(shape).border(width = 1.25.dp, color = errorColor, shape = shape)
  } else {
    this.clip(shape).yawmiGoldBevelFrame(
      cornerRadius = cornerRadius,
      isDark = palette.isDark,
      layoutDirection = layoutDirection,
      showCornerGlint = showCornerGlint,
      prominent = prominent,
    )
  }
}

@Composable
internal fun TaskEditorGoldButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val shape = MaterialTheme.shapes.medium
  val elevation =
    when {
      !enabled -> 0.dp
      isPressed -> 2.dp
      else -> 6.dp
    }
  val contentColor = if (enabled) GOLD_INK else MaterialTheme.colorScheme.onSurfaceVariant

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .defaultMinSize(minWidth = ButtonDefaults.MinWidth, minHeight = 48.dp)
        .minimumInteractiveComponentSize()
        .shadow(elevation = elevation, shape = shape, clip = false)
        .clip(shape)
        .then(
          if (enabled) {
            Modifier.yawmi24kGoldFoilSurface(
              cornerRadius = 14.dp,
              isDark = palette.isDark,
              layoutDirection = layoutDirection,
              isPressed = isPressed,
              compactTextFriendly = true,
              showSecondaryGlint = true,
            )
          } else {
            Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh, shape)
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
              )
          }
        )
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
          enabled = enabled,
          role = Role.Button,
          onClick = onClick,
        )
        .padding(ButtonDefaults.ContentPadding),
  ) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
      ProvideTextStyle(
        value = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
      ) {
        Row(
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
          content = content,
        )
      }
    }
  }
}

@Composable
internal fun TaskEditorGoldFramedButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val shape = MaterialTheme.shapes.medium
  val activeContentColor = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val contentColor =
    if (enabled) activeContentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .defaultMinSize(minWidth = ButtonDefaults.MinWidth, minHeight = 48.dp)
        .minimumInteractiveComponentSize()
        .clip(shape)
        .then(
          if (enabled) {
            Modifier.yawmiGoldBevelFrame(
              cornerRadius = 14.dp,
              isDark = palette.isDark,
              layoutDirection = layoutDirection,
              showCornerGlint = true,
              prominent = false,
              pressedOverlayAlpha = if (isPressed) 0.12f else 0f,
            )
          } else {
            Modifier.border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
              shape = shape,
            )
          }
        )
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
          enabled = enabled,
          role = Role.Button,
          onClick = onClick,
        )
        .padding(ButtonDefaults.ContentPadding),
  ) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
      ProvideTextStyle(
        value = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
      ) {
        Row(
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
          content = content,
        )
      }
    }
  }
}

@Composable
internal fun TaskEditorGoldFilterChip(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: (@Composable () -> Unit)? = null,
  label: @Composable () -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val semantic = LocalYawmiSemanticColors.current
  val layoutDirection = LocalLayoutDirection.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val isGoldActive = enabled && (selected || isPressed)
  val shape = MaterialTheme.shapes.small

  val inactiveSurface = if (palette.isDark) Color(0xFF1A150E) else Color(0xFFFCF8EE)
  val inactiveBorder = if (palette.isDark) Color(0xFF6B5322) else semantic.borderSubtle
  val inactiveContent = taskEditorSecondaryLabelColor()
  val contentColor =
    when {
      !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
      isGoldActive -> GOLD_INK
      else -> inactiveContent
    }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
    modifier =
      modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .minimumInteractiveComponentSize()
        .clip(shape)
        .then(
          when {
            isGoldActive ->
              Modifier.yawmi24kGoldFoilSurface(
                cornerRadius = 10.dp,
                isDark = palette.isDark,
                layoutDirection = layoutDirection,
                isPressed = isPressed && !selected,
                compactTextFriendly = true,
                showSecondaryGlint = true,
              )
            !enabled ->
              Modifier
                .background(
                  if (selected) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
                  else if (palette.isDark) Color(0xFF15120D)
                  else Color(0xFFF3EEE3),
                  shape,
                )
                .border(
                  width = 1.dp,
                  color = inactiveBorder.copy(alpha = 0.45f),
                  shape = shape,
                )
            else ->
              Modifier
                .background(inactiveSurface, shape)
                .border(width = 1.dp, color = inactiveBorder, shape = shape)
          }
        )
        .semantics { semanticSelected = selected }
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
          enabled = enabled,
          role = Role.Checkbox,
          onClick = onClick,
        )
        .padding(horizontal = 14.dp, vertical = 10.dp),
  ) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
      ProvideTextStyle(
        value =
          MaterialTheme.typography.labelLarge.copy(
            fontWeight = if (isGoldActive) FontWeight.Bold else FontWeight.Medium
          )
      ) {
        if (leadingIcon != null) {
          leadingIcon()
          Spacer(modifier = Modifier.width(6.dp))
        } else if (selected) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
        }
        label()
      }
    }
  }
}
