package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.i18n.ProvideYawmiLocale
import com.example.core.preferences.AppLanguage
import com.example.feature.tasks.components.drawGoldPinpointGlint
import com.example.feature.tasks.components.yawmi24kGoldFoilSurface
import com.example.ui.theme.GOLD_ANTIQUE
import com.example.ui.theme.GOLD_BASE
import com.example.ui.theme.GOLD_BRIGHT
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.GOLD_DEEP
import com.example.ui.theme.GOLD_INK
import com.example.ui.theme.LIGHT_GOLD_TEXT
import com.example.ui.theme.LocalYawmiMetallicPalette

enum class YawmiOpaqueCardTier {
  STANDARD,
  PROMINENT,
}

/**
 * Calibrated opaque Metallic Gold surface modifier matching the visual clarity and richness of
 * [ImportantPrioritiesSectionCard] in both Dark Obsidian and Light Warm Ivory themes.
 */
fun Modifier.yawmiOpaqueMetallicCardSurface(
  cornerRadius: Dp,
  isDark: Boolean,
  layoutDirection: LayoutDirection,
  tier: YawmiOpaqueCardTier = YawmiOpaqueCardTier.PROMINENT,
  isError: Boolean = false,
  errorColor: Color = Color(0xFFE5735C),
  showWave: Boolean = true,
  showGlint: Boolean = true,
  showSecondaryGlint: Boolean = false,
): Modifier =
  this.drawWithCache {
    val width = size.width.coerceAtLeast(1f)
    val height = size.height.coerceAtLeast(1f)
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val startX = if (isRtl) width else 0f
    val endX = if (isRtl) 0f else width
    val cornerRadiusPx = cornerRadius.toPx().coerceAtMost(minOf(width, height) / 2f)
    val isProminent = tier == YawmiOpaqueCardTier.PROMINENT

    val cardClipPath =
      Path().apply {
        addRoundRect(
          RoundRect(
            left = 0f,
            top = 0f,
            right = width,
            bottom = height,
            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
          )
        )
      }

    // 1. 100% opaque base gradient (alpha = 1.0f on every stop)
    val baseBrush =
      if (isDark) {
        if (isProminent) {
          Brush.linearGradient(
            0.00f to Color(0xFF231B0F),
            0.35f to Color(0xFF18130B),
            0.72f to Color(0xFF110D08),
            1.00f to Color(0xFF1C160B),
            start = Offset(startX, 0f),
            end = Offset(endX, height),
          )
        } else {
          Brush.linearGradient(
            0.00f to Color(0xFF1C160E),
            0.42f to Color(0xFF14100A),
            0.80f to Color(0xFF0E0C08),
            1.00f to Color(0xFF17130B),
            start = Offset(startX, 0f),
            end = Offset(endX, height),
          )
        }
      } else {
        if (isProminent) {
          Brush.linearGradient(
            0.00f to Color(0xFFFCF7EB),
            0.42f to Color(0xFFF5ECD7),
            0.78f to Color(0xFFEDE2C7),
            1.00f to Color(0xFFF7F0DF),
            start = Offset(startX, 0f),
            end = Offset(endX, height),
          )
        } else {
          Brush.linearGradient(
            0.00f to Color(0xFFFFFFFF),
            0.46f to Color(0xFFFAF5E9),
            0.82f to Color(0xFFF3EBDA),
            1.00f to Color(0xFFFCF8EE),
            start = Offset(startX, 0f),
            end = Offset(endX, height),
          )
        }
      }

    // 2. Soft corner radial sheen + diagonal metallic streak
    val cornerGlowCenter =
      Offset(if (isRtl) width * 0.14f else width * 0.86f, height * 0.16f)
    val cornerGlowAlpha =
      when {
        isDark && isProminent -> 0.14f
        isDark -> 0.08f
        isProminent -> 0.16f
        else -> 0.09f
      }
    val cornerGlowBrush =
      Brush.radialGradient(
        0.00f to GOLD_BRIGHT.copy(alpha = cornerGlowAlpha),
        0.48f to GOLD_BASE.copy(alpha = cornerGlowAlpha * 0.45f),
        1.00f to Color.Transparent,
        center = cornerGlowCenter,
        radius = maxOf(width, height) * 0.56f,
      )

    val streakStart = Offset(lerpCoord(startX, endX, 0.40f), height * 0.04f)
    val streakEnd = Offset(endX, height * 0.36f)
    val streakAlpha =
      when {
        isDark && isProminent -> 0.18f
        isDark -> 0.10f
        isProminent -> 0.18f
        else -> 0.10f
      }
    val streakBrush =
      Brush.linearGradient(
        0.00f to Color.Transparent,
        0.45f to Color(0xFFFFF5CC).copy(alpha = streakAlpha),
        0.78f to GOLD_CHAMPAGNE.copy(alpha = streakAlpha * 0.75f),
        1.00f to Color.Transparent,
        start = streakStart,
        end = streakEnd,
      )

    // 3. Optional calm sculptural lower wave + metallic crest hairline
    val wavePath =
      Path().apply {
        moveTo(startX, height * 0.82f)
        cubicTo(
          lerpCoord(startX, endX, 0.34f),
          height * 0.66f,
          lerpCoord(startX, endX, 0.68f),
          height * 0.96f,
          endX,
          height * 0.64f,
        )
        lineTo(endX, height)
        lineTo(startX, height)
        close()
      }
    val curveStrokePath =
      Path().apply {
        moveTo(startX, height * 0.84f)
        cubicTo(
          lerpCoord(startX, endX, 0.36f),
          height * 0.65f,
          lerpCoord(startX, endX, 0.72f),
          height * 0.92f,
          endX,
          height * 0.60f,
        )
      }
    val waveFillColor =
      GOLD_BASE.copy(
        alpha =
          if (isDark) {
            if (isProminent) 0.065f else 0.035f
          } else {
            if (isProminent) 0.06f else 0.03f
          }
      )
    val curveStrokeBrush =
      Brush.linearGradient(
        0.00f to GOLD_DEEP.copy(alpha = if (isProminent) 0.18f else 0.10f),
        0.45f to GOLD_BASE.copy(alpha = if (isProminent) 0.30f else 0.16f),
        0.82f to GOLD_CHAMPAGNE.copy(alpha = if (isProminent) 0.44f else 0.24f),
        1.00f to GOLD_BRIGHT.copy(alpha = if (isProminent) 0.34f else 0.18f),
        start = Offset(startX, height * 0.84f),
        end = Offset(endX, height * 0.60f),
      )

    // 4. Multi-layered shiny metallic gold border + inner specular bevel
    val outerChamferBrush =
      Brush.verticalGradient(
        colors =
          if (isDark) {
            listOf(Color(0xFF8C6218), Color(0xFF47300A))
          } else {
            listOf(Color(0xFFB58628), Color(0xFF704D12))
          },
        startY = 0f,
        endY = height,
      )
    val primaryRimBrush =
      if (isProminent) {
        Brush.linearGradient(
          0.00f to Color(0xFFFFF6CC),
          0.22f to Color(0xFFF0C64C),
          0.50f to Color(0xFF9E6F1A),
          0.76f to Color(0xFFD4AF37),
          1.00f to Color(0xFFFFF2B8),
          start = Offset(startX, 0f),
          end = Offset(endX, height),
        )
      } else {
        Brush.linearGradient(
          0.00f to Color(0xFFF8E69E),
          0.26f to Color(0xFFD8AE42),
          0.54f to Color(0xFF875E18),
          0.80f to Color(0xFFC2952C),
          1.00f to Color(0xFFEDD178),
          start = Offset(startX, 0f),
          end = Offset(endX, height),
        )
      }

    val insetPx = (if (isProminent) 1.2.dp else 1.0.dp).toPx()
    val innerCornerPx = (cornerRadiusPx - insetPx).coerceAtLeast(1f)
    val innerBevelPath =
      Path().apply {
        addRoundRect(
          RoundRect(
            left = insetPx,
            top = insetPx,
            right = (width - insetPx).coerceAtLeast(insetPx + 1f),
            bottom = (height - insetPx).coerceAtLeast(insetPx + 1f),
            cornerRadius = CornerRadius(innerCornerPx, innerCornerPx),
          )
        )
      }
    val innerHighlightBrush =
      Brush.verticalGradient(
        colors =
          listOf(
            Color(0xFFFFF7D4).copy(
              alpha =
                if (isDark) {
                  if (isProminent) 0.36f else 0.22f
                } else {
                  if (isProminent) 0.42f else 0.28f
                }
            ),
            GOLD_CHAMPAGNE.copy(alpha = if (isProminent) 0.10f else 0.05f),
            Color.Transparent,
          ),
        startY = 0f,
        endY = height * 0.48f,
      )

    val outerLipStroke = Stroke(width = (if (isProminent) 2.0.dp else 1.55.dp).toPx())
    val primaryRimStroke =
      Stroke(
        width =
          (if (isDark) {
            if (isProminent) 1.35.dp else 1.05.dp
          } else {
            if (isProminent) 1.25.dp else 1.0.dp
          })
            .toPx()
      )
    val innerBevelStroke = Stroke(width = 0.75.dp.toPx())
    val waveStroke = Stroke(width = (if (isProminent) 1.0.dp else 0.85.dp).toPx())

    val primaryGlintCenter =
      Offset(if (isRtl) 10.dp.toPx() else width - 10.dp.toPx(), 4.dp.toPx())
    val secondaryGlintCenter =
      Offset(if (isRtl) width - 12.dp.toPx() else 12.dp.toPx(), height - 4.dp.toPx())
    val glintColorCore = Color(0xFFFFFDF0)

    onDrawBehind {
      clipPath(cardClipPath) {
        drawRect(brush = baseBrush)
        drawRect(brush = cornerGlowBrush)
        drawLine(
          brush = streakBrush,
          start = streakStart,
          end = streakEnd,
          strokeWidth = 1.dp.toPx(),
          cap = StrokeCap.Round,
        )
        if (showWave) {
          drawPath(path = wavePath, color = waveFillColor)
          drawPath(path = curveStrokePath, brush = curveStrokeBrush, style = waveStroke)
        }
        drawPath(path = innerBevelPath, brush = innerHighlightBrush, style = innerBevelStroke)
      }

      if (isError) {
        drawPath(path = cardClipPath, color = errorColor, style = Stroke(width = 1.4.dp.toPx()))
      } else {
        drawPath(path = cardClipPath, brush = outerChamferBrush, style = outerLipStroke)
        drawPath(path = cardClipPath, brush = primaryRimBrush, style = primaryRimStroke)
        if (showGlint) {
          drawGoldPinpointGlint(
            center = primaryGlintCenter,
            radius = (if (isProminent) 11.dp else 8.5.dp).toPx(),
            coreColor = glintColorCore,
            intensity =
              if (isDark) {
                if (isProminent) 0.66f else 0.42f
              } else {
                if (isProminent) 0.50f else 0.32f
              },
            crossArmPx = (if (isProminent) 3.8.dp else 2.8.dp).toPx(),
          )
          if (showSecondaryGlint && isProminent) {
            drawGoldPinpointGlint(
              center = secondaryGlintCenter,
              radius = 8.5.dp.toPx(),
              coreColor = glintColorCore,
              intensity = if (isDark) 0.46f else 0.34f,
              crossArmPx = 2.8.dp.toPx(),
            )
          }
        }
      }
    }
  }

/** Shared 24k polished gold pill handle for bottom sheets. */
@Composable
fun YawmiMetallicSheetDragHandle(modifier: Modifier = Modifier) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  Box(
    modifier = modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(width = 44.dp, height = 4.5.dp)
          .clip(CircleShape)
          .yawmi24kGoldFoilSurface(
            cornerRadius = 2.5.dp,
            isDark = palette.isDark,
            layoutDirection = layoutDirection,
            compactTextFriendly = true,
            showSecondaryGlint = false,
          )
    )
  }
}

/** Shared circular metallic-tinted badge for card and dialog headers. */
@Composable
fun YawmiMetallicIconBadge(
  modifier: Modifier = Modifier,
  highlighted: Boolean = true,
  size: Dp = 32.dp,
  content: @Composable () -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val bgColor =
    when {
      palette.isDark && highlighted -> Color(0xFF2D2311)
      palette.isDark -> Color(0xFF201B12)
      highlighted -> Color(0xFFF6E7BE)
      else -> Color(0xFFF3ECE0)
    }
  val borderColor =
    when {
      highlighted && palette.isDark -> GOLD_BASE.copy(alpha = 0.58f)
      highlighted -> LIGHT_GOLD_TEXT.copy(alpha = 0.42f)
      palette.isDark -> GOLD_BASE.copy(alpha = 0.28f)
      else -> GOLD_ANTIQUE.copy(alpha = 0.25f)
    }

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(bgColor)
        .border(width = 0.9.dp, color = borderColor, shape = CircleShape),
  ) {
    content()
  }
}

/**
 * Shared Metallic Gold Dialog container that preserves the active Arabic/English locale inside
 * Android Dialog windows and applies the opaque beveled Metallic Gold popup surface.
 */
@Composable
fun YawmiMetallicDialogSurface(
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 24.dp,
  shape: Shape = RoundedCornerShape(cornerRadius),
  content: @Composable ColumnScope.() -> Unit,
) {
  val currentLanguage =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) AppLanguage.ARABIC
    else AppLanguage.ENGLISH

  Dialog(
    onDismissRequest = onDismissRequest,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    ProvideYawmiLocale(language = currentLanguage) {
      val palette = LocalYawmiMetallicPalette.current
      val layoutDirection = LocalLayoutDirection.current
      Surface(
        shape = shape,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier =
          modifier
            .widthIn(min = 280.dp, max = 420.dp)
            .padding(horizontal = 16.dp)
            .shadow(elevation = if (palette.isDark) 12.dp else 8.dp, shape = shape, clip = false)
            .clip(shape)
            .yawmiOpaqueMetallicCardSurface(
              cornerRadius = cornerRadius,
              isDark = palette.isDark,
              layoutDirection = layoutDirection,
              tier = YawmiOpaqueCardTier.PROMINENT,
              showWave = true,
              showGlint = true,
              showSecondaryGlint = true,
            ),
      ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
      }
    }
  }
}

/**
 * Unified Metallic Gold replacement for Material 3 [AlertDialog], used across confirmations and
 * structured popup editors (recurrence, reminders, snooze, delete/cancel dialogs).
 */
@Composable
fun YawmiMetallicAlertDialog(
  onDismissRequest: () -> Unit,
  title: (@Composable () -> Unit)? = null,
  icon: (@Composable () -> Unit)? = null,
  text: (@Composable () -> Unit)? = null,
  confirmButton: (@Composable () -> Unit)? = null,
  dismissButton: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  YawmiMetallicDialogSurface(
    onDismissRequest = onDismissRequest,
    modifier = modifier.heightIn(max = 640.dp),
  ) {
    val palette = LocalYawmiMetallicPalette.current
    val dividerColor =
      if (palette.isDark) GOLD_BASE.copy(alpha = 0.24f) else GOLD_ANTIQUE.copy(alpha = 0.22f)
    val accentColor = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT

    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (title != null || icon != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (icon != null) {
            YawmiMetallicIconBadge(highlighted = true, size = 34.dp) {
              CompositionLocalProvider(LocalContentColor provides accentColor) {
                icon()
              }
            }
          }
          if (title != null) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
              ProvideTextStyle(
                value = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
              ) {
                Box(modifier = Modifier.weight(1f)) { title() }
              }
            }
          }
        }
        HorizontalDivider(color = dividerColor)
      }

      if (text != null) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
          ProvideTextStyle(value = MaterialTheme.typography.bodyMedium) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
              text()
            }
          }
        }
      }

      if (confirmButton != null || dismissButton != null) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          dismissButton?.invoke()
          confirmButton?.invoke()
        }
      }
    }
  }
}

/** Metallic Gold calibrated DatePicker colors for Dark Obsidian and Light Warm Ivory themes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun yawmiMetallicDatePickerColors(): DatePickerColors {
  val palette = LocalYawmiMetallicPalette.current
  val containerColor = if (palette.isDark) Color(0xFF18130B) else Color(0xFFFCF7EB)
  val accentColor = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val dividerColor =
    if (palette.isDark) GOLD_BASE.copy(alpha = 0.24f) else GOLD_ANTIQUE.copy(alpha = 0.22f)

  return DatePickerDefaults.colors(
    containerColor = containerColor,
    titleContentColor = accentColor,
    headlineContentColor = MaterialTheme.colorScheme.onSurface,
    weekdayContentColor = accentColor.copy(alpha = 0.88f),
    subheadContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    navigationContentColor = MaterialTheme.colorScheme.onSurface,
    yearContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    currentYearContentColor = accentColor,
    selectedYearContentColor = GOLD_INK,
    selectedYearContainerColor = GOLD_BASE,
    dayContentColor = MaterialTheme.colorScheme.onSurface,
    selectedDayContentColor = GOLD_INK,
    selectedDayContainerColor = GOLD_BASE,
    todayContentColor = accentColor,
    todayDateBorderColor = if (palette.isDark) GOLD_BASE else LIGHT_GOLD_TEXT,
    dividerColor = dividerColor,
  )
}

/**
 * Unified Metallic Gold [DatePickerDialog] wrapper preserving locale, metallic rim, calibrated
 * calendar colors, and metallic gold CTA buttons.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YawmiMetallicDatePickerDialog(
  onDismissRequest: () -> Unit,
  confirmButton: @Composable () -> Unit,
  dismissButton: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val currentLanguage =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) AppLanguage.ARABIC
    else AppLanguage.ENGLISH
  val shape = RoundedCornerShape(24.dp)
  val colors = yawmiMetallicDatePickerColors()

  DatePickerDialog(
    onDismissRequest = onDismissRequest,
    confirmButton = {
      ProvideYawmiLocale(language = currentLanguage) {
        confirmButton()
      }
    },
    dismissButton = {
      ProvideYawmiLocale(language = currentLanguage) {
        dismissButton()
      }
    },
    shape = shape,
    tonalElevation = 0.dp,
    colors = colors,
    modifier = modifier.metallicRimBorder(shape = shape, width = 1.4.dp),
  ) {
    ProvideYawmiLocale(language = currentLanguage) {
      content()
    }
  }
}

/**
 * Compact, crisp Metallic Gold primary action button suitable for dialogs and popups.
 */
@Composable
fun YawmiMetallicDialogConfirmButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isDestructive: Boolean = false,
  content: @Composable RowScope.() -> Unit,
) {
  if (isDestructive) {
    Button(
      onClick = onClick,
      enabled = enabled,
      shape = MaterialTheme.shapes.medium,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.error,
          contentColor = MaterialTheme.colorScheme.onError,
        ),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.75f)),
      modifier = modifier.minimumInteractiveComponentSize(),
      content = content,
    )
  } else {
    YawmiMetallicButton(
      onClick = onClick,
      enabled = enabled,
      modifier = modifier,
      content = content,
    )
  }
}

private fun lerpCoord(start: Float, stop: Float, fraction: Float): Float =
  start + (stop - start) * fraction
