package com.example.feature.tasks.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TaskPriority
import com.example.data.local.entity.TaskStatus
import com.example.feature.tasks.TaskListItemUi
import com.example.ui.theme.GOLD_BRIGHT
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.GOLD_DEEP
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalYawmiMetallicPalette
import com.example.ui.theme.LocalYawmiSemanticColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskListItemCard(
  item: TaskListItemUi,
  todayDate: LocalDate,
  onToggleComplete: (TaskEntity) -> Unit,
  onPostponeToDate: (TaskEntity, LocalDate) -> Unit,
  onPostponePickDate: (TaskEntity) -> Unit,
  onEditClick: (TaskEntity) -> Unit,
  onDeleteClick: (TaskEntity) -> Unit,
  modifier: Modifier = Modifier,
  onTaskClick: (TaskEntity) -> Unit = onEditClick,
  useMetallicBorder: Boolean = false,
) {
  val task = item.task
  val semantic = LocalYawmiSemanticColors.current
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val isCompleted = task.status == TaskStatus.COMPLETED
  val isCancelled = task.status == TaskStatus.CANCELLED
  val isTerminal = isCompleted || isCancelled
  var showPostponeMenu by remember(task.id) { mutableStateOf(false) }

  val todayStr = remember(todayDate) { todayDate.format(DateTimeFormatter.ISO_LOCAL_DATE) }
  val tomorrowDate = remember(todayDate) { todayDate.plusDays(1) }
  val tomorrowStr = remember(tomorrowDate) { tomorrowDate.format(DateTimeFormatter.ISO_LOCAL_DATE) }
  val nextWeekDate = remember(todayDate) { todayDate.plusDays(7) }

  val cardShape = MaterialTheme.shapes.large
  val cardContainerColor =
    if (useMetallicBorder) Color.Transparent else MaterialTheme.colorScheme.surface
  val cardBorder =
    when {
      item.isOverdue ->
        BorderStroke(
          width = if (useMetallicBorder) 1.25.dp else 1.dp,
          color = semantic.overdue.copy(alpha = if (useMetallicBorder) 0.75f else 0.65f),
        )
      useMetallicBorder -> null
      else -> BorderStroke(1.dp, semantic.borderSubtle)
    }

  Card(
    colors =
      CardDefaults.cardColors(
        containerColor = cardContainerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
    border = cardBorder,
    shape = cardShape,
    modifier =
      modifier
        .fillMaxWidth()
        .then(
          if (useMetallicBorder && !item.isOverdue) {
            Modifier.clip(cardShape)
              .yawmiGoldBevelFrame(
                cornerRadius = 18.dp,
                isDark = palette.isDark,
                layoutDirection = layoutDirection,
                showCornerGlint = true,
                prominent = false,
              )
          } else {
            Modifier
          }
        )
        .testTag("task_item_${task.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = { onToggleComplete(task) },
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("task_complete_btn_${task.id}"),
        ) {
          val (statusIcon, statusTint, actionDescRes) =
            when (task.status) {
              TaskStatus.COMPLETED ->
                Triple(Icons.Filled.CheckCircle, semantic.success, R.string.task_action_reopen)
              TaskStatus.IN_PROGRESS ->
                Triple(
                  Icons.Outlined.PlayCircle,
                  MaterialTheme.colorScheme.primary,
                  R.string.task_action_complete,
                )
              TaskStatus.CANCELLED ->
                Triple(
                  Icons.Outlined.Cancel,
                  MaterialTheme.colorScheme.onSurfaceVariant,
                  R.string.task_action_reopen,
                )
              TaskStatus.PENDING ->
                Triple(
                  Icons.Outlined.RadioButtonUnchecked,
                  MaterialTheme.colorScheme.onSurfaceVariant,
                  R.string.task_action_complete,
                )
            }
          Icon(
            imageVector = statusIcon,
            contentDescription = stringResource(actionDescRes),
            tint = statusTint,
          )
        }

        Column(
          modifier =
            Modifier.weight(1f)
              .clip(MaterialTheme.shapes.small)
              .clickable { onTaskClick(task) }
              .padding(vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = task.title,
            style = MaterialTheme.typography.titleMedium,
            color =
              if (isTerminal) MaterialTheme.colorScheme.onSurfaceVariant
              else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (isTerminal) TextDecoration.LineThrough else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("task_title_${task.id}"),
          )

          task.description?.let { desc ->
            Text(
              text = desc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (!isTerminal) {
            Box {
              IconButton(
                onClick = { showPostponeMenu = true },
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .testTag("task_postpone_btn_${task.id}"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Update,
                  contentDescription = stringResource(R.string.task_action_postpone),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              DropdownMenu(
                expanded = showPostponeMenu,
                onDismissRequest = { showPostponeMenu = false },
              ) {
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.task_postpone_tomorrow)) },
                  onClick = {
                    showPostponeMenu = false
                    onPostponeToDate(task, tomorrowDate)
                  },
                  modifier = Modifier.testTag("task_postpone_tomorrow_${task.id}"),
                )
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.task_postpone_next_week)) },
                  onClick = {
                    showPostponeMenu = false
                    onPostponeToDate(task, nextWeekDate)
                  },
                  modifier = Modifier.testTag("task_postpone_next_week_${task.id}"),
                )
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.task_postpone_pick_date)) },
                  onClick = {
                    showPostponeMenu = false
                    onPostponePickDate(task)
                  },
                  modifier = Modifier.testTag("task_postpone_pick_${task.id}"),
                )
              }
            }
          }

          IconButton(
            onClick = { onEditClick(task) },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("task_edit_btn_${task.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = stringResource(R.string.action_edit),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          IconButton(
            onClick = { onDeleteClick(task) },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("task_delete_btn_${task.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Delete,
              contentDescription = stringResource(R.string.action_delete),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val statusColor =
          when (task.status) {
            TaskStatus.COMPLETED -> semantic.success
            TaskStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primary
            TaskStatus.PENDING -> MaterialTheme.colorScheme.secondary
            TaskStatus.CANCELLED -> MaterialTheme.colorScheme.onSurfaceVariant
          }
        MetadataBadge(
          text = stringResource(task.status.labelRes()),
          contentColor = statusColor,
          containerColor = statusColor.copy(alpha = 0.14f),
          modifier = Modifier.testTag("task_status_badge_${task.id}"),
        )

        val priorityColor =
          when (task.priority) {
            TaskPriority.HIGH -> semantic.overdue
            TaskPriority.MEDIUM -> MaterialTheme.colorScheme.primary
            TaskPriority.LOW -> MaterialTheme.colorScheme.onSurfaceVariant
          }
        MetadataBadge(
          text = stringResource(task.priority.labelRes()),
          contentColor = priorityColor,
          containerColor = priorityColor.copy(alpha = 0.14f),
          leadingIcon = {
            Icon(
              imageVector = Icons.Outlined.Flag,
              contentDescription = null,
              tint = priorityColor,
              modifier = Modifier.size(13.dp),
            )
          },
          modifier = Modifier.testTag("task_priority_badge_${task.id}"),
        )

        val dateText =
          when (task.scheduledDate) {
            null -> stringResource(R.string.task_schedule_unscheduled)
            todayStr -> stringResource(R.string.task_schedule_today)
            tomorrowStr -> stringResource(R.string.task_schedule_tomorrow)
            else -> task.scheduledDate
          }
        val dateColor =
          when {
            item.isOverdue -> semantic.overdue
            task.scheduledDate == null -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.onSurface
          }
        MetadataBadge(
          text = dateText,
          contentColor = dateColor,
          containerColor =
            if (item.isOverdue) semantic.overdue.copy(alpha = 0.14f)
            else MaterialTheme.colorScheme.surfaceVariant,
          leadingIcon = {
            Icon(
              imageVector = Icons.Outlined.CalendarToday,
              contentDescription = null,
              tint = dateColor,
              modifier = Modifier.size(13.dp),
            )
          },
          useMonoFont = task.scheduledDate != null && task.scheduledDate != todayStr && task.scheduledDate != tomorrowStr,
          modifier =
            Modifier.testTag(
              if (task.scheduledDate == null) "task_unscheduled_badge_${task.id}"
              else "task_date_badge_${task.id}"
            ),
        )

        if (item.isOverdue) {
          MetadataBadge(
            text = stringResource(R.string.task_badge_overdue),
            contentColor = semantic.overdue,
            containerColor = semantic.overdue.copy(alpha = 0.16f),
            modifier = Modifier.testTag("task_overdue_badge_${task.id}"),
          )
        }

        if (task.startTime != null) {
          val timeText =
            if (task.endTime != null) "${task.startTime} – ${task.endTime}" else task.startTime
          MetadataBadge(
            text = timeText,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            leadingIcon = {
              Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
              )
            },
            useMonoFont = true,
            modifier = Modifier.testTag("task_time_badge_${task.id}"),
          )
        }

        item.category?.let { category ->
          val catColor = CategoryTokens.resolveColor(category.colorToken)
          MetadataBadge(
            text = category.name,
            contentColor = MaterialTheme.colorScheme.onSurface,
            containerColor = catColor.copy(alpha = 0.14f),
            leadingIcon = {
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(catColor))
            },
            modifier = Modifier.testTag("task_category_badge_${task.id}"),
          )
        }
      }
    }
  }
}

@Composable
private fun MetadataBadge(
  text: String,
  contentColor: Color,
  containerColor: Color,
  modifier: Modifier = Modifier,
  useMonoFont: Boolean = false,
  leadingIcon: (@Composable () -> Unit)? = null,
) {
  Surface(
    color = containerColor,
    shape = MaterialTheme.shapes.small,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      leadingIcon?.invoke()
      Text(
        text = text,
        style =
          if (useMonoFont) {
            MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
          } else {
            MaterialTheme.typography.labelSmall
          },
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}

/**
 * Calibrated multi-layered beveled 24k metallic gold frame matching [TodayScreen]'s card rims
 * (`outerChamfer` + `primaryRim` + `innerHighlight` + pinpoint corner glints) over a transparent
 * interior.
 */
internal fun Modifier.yawmiGoldBevelFrame(
  cornerRadius: Dp,
  isDark: Boolean,
  layoutDirection: LayoutDirection,
  showCornerGlint: Boolean = true,
  prominent: Boolean = false,
  pressedOverlayAlpha: Float = 0f,
): Modifier =
  this.drawWithCache {
    val width = size.width.coerceAtLeast(1f)
    val height = size.height.coerceAtLeast(1f)
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val startX = if (isRtl) width else 0f
    val endX = if (isRtl) 0f else width
    val cornerRadiusPx = cornerRadius.toPx().coerceAtMost(minOf(width, height) / 2f)

    val frameClipPath =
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
      if (prominent) {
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
          0.00f to Color(0xFFFFF5C4),
          0.24f to Color(0xFFEBC14A),
          0.52f to Color(0xFF936617),
          0.78f to Color(0xFFCE9E30),
          1.00f to Color(0xFFF4DC86),
          start = Offset(startX, 0f),
          end = Offset(endX, height),
        )
      }

    val insetPx = (if (prominent) 1.2.dp else 1.0.dp).toPx()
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
                  if (prominent) 0.42f else 0.32f
                } else {
                  if (prominent) 0.45f else 0.36f
                }
            ),
            GOLD_CHAMPAGNE.copy(alpha = if (prominent) 0.12f else 0.08f),
            Color.Transparent,
          ),
        startY = 0f,
        endY = height * 0.50f,
      )

    val outerLipStroke = Stroke(width = (if (prominent) 2.1.dp else 1.7.dp).toPx())
    val primaryRimStroke =
      Stroke(
        width =
          (if (isDark) {
            if (prominent) 1.45.dp else 1.25.dp
          } else {
            if (prominent) 1.35.dp else 1.15.dp
          })
            .toPx()
      )
    val innerBevelStroke = Stroke(width = 0.75.dp.toPx())

    val primaryGlintCenter =
      Offset(if (isRtl) 10.dp.toPx() else width - 10.dp.toPx(), 4.dp.toPx())
    val secondaryGlintCenter =
      Offset(if (isRtl) width - 12.dp.toPx() else 12.dp.toPx(), height - 4.dp.toPx())

    onDrawWithContent {
      if (pressedOverlayAlpha > 0f) {
        drawRect(color = Color(0xFFD4AF37).copy(alpha = pressedOverlayAlpha))
      }
      drawContent()
      clipPath(frameClipPath) {
        drawPath(path = innerBevelPath, brush = innerHighlightBrush, style = innerBevelStroke)
      }
      drawPath(path = frameClipPath, brush = outerChamferBrush, style = outerLipStroke)
      drawPath(path = frameClipPath, brush = primaryRimBrush, style = primaryRimStroke)
      if (showCornerGlint) {
        drawGoldPinpointGlint(
          center = primaryGlintCenter,
          radius = (if (prominent) 11.dp else 8.5.dp).toPx(),
          coreColor = Color(0xFFFFFDF0),
          intensity =
            if (isDark) {
              if (prominent) 0.70f else 0.52f
            } else {
              if (prominent) 0.54f else 0.38f
            },
          crossArmPx = (if (prominent) 3.8.dp else 2.6.dp).toPx(),
        )
        if (prominent) {
          drawGoldPinpointGlint(
            center = secondaryGlintCenter,
            radius = 8.5.dp.toPx(),
            coreColor = Color(0xFFFFFDF0),
            intensity = if (isDark) 0.48f else 0.36f,
            crossArmPx = 2.8.dp.toPx(),
          )
        }
      }
    }
  }

/**
 * Calibrated 24k polished metallic gold foil finish matching [DailyProgressCard], [YawmiMetallicFab],
 * and the active bottom-bar tab in [YawmiShell]: opaque multi-stop 24k gold base, radial sweep
 * glow, sculpted top sheen ribbon, lower fold crest, sharp diagonal reflective streak, opaque
 * beveled metallic rims, and pinpoint corner glints.
 */
internal fun Modifier.yawmi24kGoldFoilSurface(
  cornerRadius: Dp,
  isDark: Boolean,
  layoutDirection: LayoutDirection,
  isPressed: Boolean = false,
  compactTextFriendly: Boolean = false,
  showSecondaryGlint: Boolean = true,
): Modifier =
  this.drawWithCache {
    val width = size.width.coerceAtLeast(1f)
    val height = size.height.coerceAtLeast(1f)
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val startX = if (isRtl) width else 0f
    val endX = if (isRtl) 0f else width
    val cornerRadiusPx = cornerRadius.toPx().coerceAtMost(minOf(width, height) / 2f)

    val tileClipPath =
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

    val glowFactor = if (isPressed) 0.78f else 1.0f

    val foilBaseBrush =
      when {
        isPressed ->
          Brush.linearGradient(
            0.00f to Color(0xFF966818),
            0.18f to Color(0xFFB38221),
            0.42f to Color(0xFFC9982C),
            0.68f to Color(0xFFDFB23B),
            0.88f to Color(0xFFEBC14A),
            1.00f to Color(0xFF966818),
            start = Offset(startX, height * 0.90f),
            end = Offset(endX, height * 0.06f),
          )
        compactTextFriendly ->
          Brush.linearGradient(
            0.00f to Color(0xFFA8771D),
            0.16f to Color(0xFFC49229),
            0.36f to Color(0xFFDFB23B),
            0.58f to Color(0xFFF3CE5C),
            0.80f to Color(0xFFF7E292),
            1.00f to Color(0xFFB68422),
            start = Offset(startX, height * 0.90f),
            end = Offset(endX, height * 0.06f),
          )
        else ->
          Brush.linearGradient(
            0.00f to Color(0xFF8B5F14),
            0.15f to GOLD_DEEP,
            0.34f to Color(0xFFC9982C),
            0.56f to Color(0xFFF0C64C),
            0.78f to Color(0xFFF7E292),
            1.00f to Color(0xFF9E6F1A),
            start = Offset(startX, height * 0.90f),
            end = Offset(endX, height * 0.06f),
          )
      }

    val sweepGlowBrush =
      Brush.radialGradient(
        0.00f to Color(0xFFFFF4C8).copy(alpha = (if (isDark) 0.28f else 0.20f) * glowFactor),
        0.45f to Color(0xFFF0C64C).copy(alpha = (if (isDark) 0.18f else 0.12f) * glowFactor),
        1.00f to Color.Transparent,
        center = Offset(if (isRtl) width * 0.22f else width * 0.78f, height * 0.22f),
        radius = maxOf(width, height) * 0.65f,
      )

    val topRibbonPath =
      Path().apply {
        if (isRtl) {
          moveTo(0f, 0f)
          lineTo(width * 0.80f, 0f)
          cubicTo(width * 0.54f, height * 0.16f, width * 0.36f, height * 0.44f, 0f, height * 0.48f)
          close()
        } else {
          moveTo(width, 0f)
          lineTo(width * 0.20f, 0f)
          cubicTo(width * 0.46f, height * 0.16f, width * 0.64f, height * 0.44f, width, height * 0.48f)
          close()
        }
      }
    val topRibbonBrush =
      Brush.linearGradient(
        0.00f to Color(0xFFFFF4C4).copy(alpha = (if (isDark) 0.22f else 0.16f) * glowFactor),
        0.60f to GOLD_BRIGHT.copy(alpha = 0.10f * glowFactor),
        1.00f to Color.Transparent,
        start = Offset(if (isRtl) width * 0.2f else width * 0.8f, 0f),
        end = Offset(width * 0.5f, height * 0.50f),
      )

    val foldCrestPath =
      Path().apply {
        if (isRtl) {
          moveTo(width * 0.22f, height)
          cubicTo(width * 0.52f, height * 0.74f, width * 0.78f, height * 0.76f, width, height * 0.62f)
          lineTo(width, height)
          close()
        } else {
          moveTo(width * 0.78f, height)
          cubicTo(width * 0.48f, height * 0.74f, width * 0.22f, height * 0.76f, 0f, height * 0.62f)
          lineTo(0f, height)
          close()
        }
      }
    val foldCrestBrush =
      Brush.linearGradient(
        0.00f to Color.Transparent,
        0.48f to Color(0xFFF0C64C).copy(alpha = 0.24f * glowFactor),
        1.00f to Color(0xFFFFF3BE).copy(alpha = 0.32f * glowFactor),
        start = Offset(width * 0.40f, height),
        end = Offset(startX, height * 0.62f),
      )

    val streakStart = Offset(if (isRtl) width * 0.12f else width * 0.88f, height * 0.22f)
    val streakEnd = Offset(if (isRtl) width * 0.56f else width * 0.44f, height * 0.04f)
    val streakBrush =
      Brush.linearGradient(
        0.00f to Color.Transparent,
        0.35f to Color(0xFFFFF5CC).copy(alpha = 0.36f * glowFactor),
        0.72f to Color(0xFFFFF5CC).copy(alpha = 0.56f * glowFactor),
        1.00f to Color.Transparent,
        start = streakStart,
        end = streakEnd,
      )

    val outerChamferBrush =
      Brush.verticalGradient(
        colors = listOf(Color(0xFF9E6F1A), Color(0xFF63410B)),
        startY = 0f,
        endY = height,
      )
    val primaryRimBrush =
      Brush.linearGradient(
        0.00f to Color(0xFFFFF4C2),
        0.24f to Color(0xFFF0C64C),
        0.52f to Color(0xFF8F6216),
        0.78f to Color(0xFFC9982C),
        1.00f to Color(0xFFF7E292),
        start = Offset(startX, 0f),
        end = Offset(endX, height),
      )

    val insetPx = 1.1.dp.toPx()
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
            Color(0xFFFFF7D4).copy(alpha = 0.46f * glowFactor),
            GOLD_CHAMPAGNE.copy(alpha = 0.14f * glowFactor),
            Color.Transparent,
          ),
        startY = 0f,
        endY = height * 0.54f,
      )
    val innerShadowBrush =
      Brush.verticalGradient(
        colors =
          listOf(
            Color.Transparent,
            Color(0xFF7B5412).copy(alpha = 0.44f),
          ),
        startY = height * 0.55f,
        endY = height,
      )

    val outerLipStroke = Stroke(width = 1.8.dp.toPx())
    val primaryRimStroke = Stroke(width = 1.25.dp.toPx())
    val innerBevelStroke = Stroke(width = 0.75.dp.toPx())

    val topCornerGlintCenter =
      Offset(if (isRtl) 7.dp.toPx() else width - 7.dp.toPx(), 4.dp.toPx())
    val bottomCornerGlintCenter =
      Offset(if (isRtl) width - 8.dp.toPx() else 8.dp.toPx(), height - 4.dp.toPx())

    onDrawBehind {
      clipPath(tileClipPath) {
        drawRect(brush = foilBaseBrush)
        drawRect(brush = sweepGlowBrush)
        drawPath(path = topRibbonPath, brush = topRibbonBrush)
        drawPath(path = foldCrestPath, brush = foldCrestBrush)
        drawLine(
          color = Color(0xFF7B5412).copy(alpha = 0.22f),
          start = streakStart + Offset(0f, 1.3.dp.toPx()),
          end = streakEnd + Offset(0f, 1.3.dp.toPx()),
          strokeWidth = 0.9.dp.toPx(),
        )
        drawLine(
          brush = streakBrush,
          start = streakStart,
          end = streakEnd,
          strokeWidth = 1.1.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawPath(path = innerBevelPath, brush = innerShadowBrush, style = innerBevelStroke)
        drawPath(path = innerBevelPath, brush = innerHighlightBrush, style = innerBevelStroke)
      }
      drawPath(path = tileClipPath, brush = outerChamferBrush, style = outerLipStroke)
      drawPath(path = tileClipPath, brush = primaryRimBrush, style = primaryRimStroke)

      drawGoldPinpointGlint(
        center = topCornerGlintCenter,
        radius = 9.dp.toPx(),
        coreColor = Color(0xFFFFFDF0),
        intensity = (if (isDark) 0.78f else 0.62f) * glowFactor,
        crossArmPx = 3.2.dp.toPx(),
      )
      if (showSecondaryGlint) {
        drawGoldPinpointGlint(
          center = bottomCornerGlintCenter,
          radius = 7.dp.toPx(),
          coreColor = Color(0xFFFFFDF0),
          intensity = (if (isDark) 0.54f else 0.42f) * glowFactor,
          crossArmPx = 2.4.dp.toPx(),
        )
      }
    }
  }

internal fun DrawScope.drawGoldPinpointGlint(
  center: Offset,
  radius: Float,
  coreColor: Color,
  intensity: Float,
  crossArmPx: Float,
) {
  val clamped = intensity.coerceIn(0f, 1f)
  drawCircle(
    brush =
      Brush.radialGradient(
        0.00f to coreColor.copy(alpha = clamped),
        0.24f to GOLD_CHAMPAGNE.copy(alpha = 0.72f * clamped),
        0.58f to GOLD_BRIGHT.copy(alpha = 0.24f * clamped),
        1.00f to Color.Transparent,
        center = center,
        radius = radius,
      ),
    radius = radius,
    center = center,
  )
  if (crossArmPx > 0.5f) {
    val lineStroke = 1.dp.toPx()
    drawLine(
      brush =
        Brush.horizontalGradient(
          colors = listOf(Color.Transparent, coreColor.copy(alpha = 0.85f * clamped), Color.Transparent),
          startX = center.x - crossArmPx,
          endX = center.x + crossArmPx,
        ),
      start = Offset(center.x - crossArmPx, center.y),
      end = Offset(center.x + crossArmPx, center.y),
      strokeWidth = lineStroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      brush =
        Brush.verticalGradient(
          colors = listOf(Color.Transparent, coreColor.copy(alpha = 0.85f * clamped), Color.Transparent),
          startY = center.y - crossArmPx,
          endY = center.y + crossArmPx,
        ),
      start = Offset(center.x, center.y - crossArmPx),
      end = Offset(center.x, center.y + crossArmPx),
      strokeWidth = lineStroke,
      cap = StrokeCap.Round,
    )
  }
}

