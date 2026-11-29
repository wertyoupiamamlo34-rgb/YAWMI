package com.example.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected as semanticSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.core.preferences.AppLanguage
import com.example.core.time.DatePickerLocalDateMapper
import com.example.core.time.LocalClock
import com.example.core.time.ObserveTodayTimeAndLifecycle
import com.example.core.time.formatLocalizedHeader
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TaskStatus
import com.example.domain.category.CategoryUseCases
import com.example.domain.repository.TaskRepository
import com.example.domain.task.CalendarDaySummary
import com.example.domain.task.CalendarDayTaskItem
import com.example.domain.task.CalendarProjection
import com.example.domain.task.CalendarViewMode
import com.example.domain.task.TaskUseCases
import com.example.feature.tasks.TaskListItemUi
import com.example.feature.tasks.components.CategoryManagerSheet
import com.example.feature.tasks.components.TaskEditorSheet
import com.example.feature.tasks.components.TaskListItemCard
import com.example.feature.tasks.components.toLocalizedMessage
import com.example.feature.tasks.components.yawmi24kGoldFoilSurface
import com.example.ui.components.YawmiMetallicAlertDialog
import com.example.ui.components.YawmiMetallicButton
import com.example.ui.components.YawmiMetallicDatePickerDialog
import com.example.ui.components.YawmiMetallicDialogConfirmButton
import com.example.ui.components.YawmiMetallicFab
import com.example.ui.components.YawmiMetallicIconBadge
import com.example.ui.components.YawmiMetallicOutlinedButton
import com.example.ui.components.YawmiOpaqueCardTier
import com.example.ui.components.yawmiMetallicDatePickerColors
import com.example.ui.components.yawmiOpaqueMetallicCardSurface
import com.example.ui.components.yawmiScreenBackground
import com.example.ui.theme.GOLD_ANTIQUE
import com.example.ui.theme.GOLD_BASE
import com.example.ui.theme.GOLD_BRIGHT
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.GOLD_INK
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LIGHT_GOLD_TEXT
import com.example.ui.theme.LocalYawmiMetallicPalette
import com.example.ui.theme.LocalYawmiSemanticColors
import java.time.DayOfWeek
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
  language: AppLanguage,
  taskRepository: TaskRepository,
  taskUseCases: TaskUseCases,
  categoryUseCases: CategoryUseCases,
  localClock: LocalClock,
  onOpenTaskDetail: (String) -> Unit,
  onShowSnackbar: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val firstDayOfWeek =
    remember(language) {
      if (language == AppLanguage.ARABIC) DayOfWeek.SATURDAY else DayOfWeek.SUNDAY
    }

  val viewModel: CalendarViewModel =
    viewModel(
      factory =
        CalendarViewModelFactory(
          taskRepository = taskRepository,
          categoryUseCases = categoryUseCases,
          taskUseCases = taskUseCases,
          localClock = localClock,
          firstDayOfWeek = firstDayOfWeek,
        )
    )

  LaunchedEffect(firstDayOfWeek) {
    viewModel.setFirstDayOfWeek(firstDayOfWeek)
  }

  ObserveTodayTimeAndLifecycle(
    onStarted = viewModel::onForegroundStarted,
    onResumed = viewModel::onForegroundResumed,
    onStopped = viewModel::onForegroundStopped,
    onSystemTimeChanged = viewModel::onSystemTimeOrZoneChanged,
  )

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is CalendarUiEvent.DomainFailure ->
          onShowSnackbar(event.error.toLocalizedMessage(context))
      }
    }
  }

  var showEditor by remember { mutableStateOf(false) }
  var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
  var showCategoryManager by remember { mutableStateOf(false) }
  var taskPendingDelete by remember { mutableStateOf<TaskEntity?>(null) }
  var taskPendingPostponeDate by remember { mutableStateOf<TaskEntity?>(null) }

  val projection = uiState.projection
  val locale = remember(language) { Locale.forLanguageTag(language.tag) }

  if (showEditor) {
    TaskEditorSheet(
      existingTask = editingTask,
      categories = uiState.categories,
      taskUseCases = taskUseCases,
      localClock = localClock,
      onManageCategoriesClick = { showCategoryManager = true },
      onSaved = {
        showEditor = false
        editingTask = null
      },
      onDismiss = {
        showEditor = false
        editingTask = null
      },
      initialScheduledDate =
        if (editingTask == null) projection.selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        else null,
    )
  }

  if (showCategoryManager) {
    CategoryManagerSheet(
      categories = uiState.categories,
      categoryUseCases = categoryUseCases,
      onDismiss = { showCategoryManager = false },
    )
  }

  taskPendingDelete?.let { target ->
    YawmiMetallicAlertDialog(
      onDismissRequest = { taskPendingDelete = null },
      icon = {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(18.dp),
        )
      },
      title = { Text(stringResource(R.string.task_delete_dialog_title)) },
      text = { Text(stringResource(R.string.task_delete_dialog_message, target.title)) },
      confirmButton = {
        YawmiMetallicDialogConfirmButton(
          onClick = {
            viewModel.deleteTask(target.id)
            taskPendingDelete = null
          },
          isDestructive = true,
          modifier = Modifier.testTag("calendar_delete_confirm_btn"),
        ) {
          Text(stringResource(R.string.action_delete))
        }
      },
      dismissButton = {
        YawmiMetallicOutlinedButton(
          onClick = { taskPendingDelete = null },
          modifier = Modifier.testTag("calendar_delete_cancel_btn"),
        ) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    )
  }

  taskPendingPostponeDate?.let { target ->
    val datePickerState =
      rememberDatePickerState(
        initialSelectedDateMillis =
          DatePickerLocalDateMapper.initialPickerMillis(
            existingIsoDate = target.scheduledDate,
            localClock = localClock,
          )
      )
    YawmiMetallicDatePickerDialog(
      onDismissRequest = { taskPendingPostponeDate = null },
      confirmButton = {
        YawmiMetallicDialogConfirmButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              val pickedDate = DatePickerLocalDateMapper.pickerMillisToLocalDate(millis)
              viewModel.postponeToDate(taskId = target.id, targetDate = pickedDate)
            }
            taskPendingPostponeDate = null
          },
          modifier = Modifier.testTag("calendar_postpone_date_confirm_btn"),
        ) {
          Text(stringResource(R.string.action_save))
        }
      },
      dismissButton = {
        YawmiMetallicOutlinedButton(onClick = { taskPendingPostponeDate = null }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    ) {
      DatePicker(
        state = datePickerState,
        colors = yawmiMetallicDatePickerColors(),
      )
    }
  }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().yawmiScreenBackground().testTag("screen_calendar")
  ) {
    val isExpanded = maxWidth >= 840.dp

    if (isExpanded) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        Column(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CalendarTopControls(
            projection = projection,
            locale = locale,
            onSelectMode = viewModel::setViewMode,
            onPrevious = viewModel::navigatePrevious,
            onNext = viewModel::navigateNext,
            onJumpToToday = viewModel::jumpToToday,
          )
          CalendarViewSurface(
            projection = projection,
            locale = locale,
            onSelectDate = viewModel::selectDate,
          )
        }

        LazyColumn(
          modifier = Modifier.weight(1.1f).fillMaxHeight().testTag("calendar_agenda_list"),
          contentPadding = PaddingValues(bottom = 88.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item(key = "agenda_header") {
            CalendarAgendaHeader(
              projection = projection,
              language = language,
              onAddForSelectedDate = {
                editingTask = null
                showEditor = true
              },
            )
          }
          if (projection.selectedDayTasks.isEmpty()) {
            item(key = "agenda_empty") {
              CalendarAgendaEmptyCard(
                selectedDateFormatted = projection.selectedDate.formatLocalizedHeader(language),
                onAddClick = {
                  editingTask = null
                  showEditor = true
                },
              )
            }
          } else {
            items(projection.selectedDayTasks, key = { it.task.id }) { item ->
              CalendarAgendaTaskCard(
                item = item,
                todayDate = projection.todayDate,
                onToggleComplete = viewModel::completeOrReopenTask,
                onPostponeToDate = { t, date -> viewModel.postponeToDate(t.id, date) },
                onPostponePickDate = { t -> taskPendingPostponeDate = t },
                onEditClick = { t ->
                  editingTask = t
                  showEditor = true
                },
                onOpenTaskDetail = onOpenTaskDetail,
                onDeleteClick = { t -> taskPendingDelete = t },
              )
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calendar_scroll_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        item(key = "calendar_controls") {
          CalendarTopControls(
            projection = projection,
            locale = locale,
            onSelectMode = viewModel::setViewMode,
            onPrevious = viewModel::navigatePrevious,
            onNext = viewModel::navigateNext,
            onJumpToToday = viewModel::jumpToToday,
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
          )
        }

        item(key = "calendar_surface") {
          CalendarViewSurface(
            projection = projection,
            locale = locale,
            onSelectDate = viewModel::selectDate,
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
          )
        }

        item(key = "agenda_header") {
          CalendarAgendaHeader(
            projection = projection,
            language = language,
            onAddForSelectedDate = {
              editingTask = null
              showEditor = true
            },
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
          )
        }

        if (projection.selectedDayTasks.isEmpty()) {
          item(key = "agenda_empty") {
            CalendarAgendaEmptyCard(
              selectedDateFormatted = projection.selectedDate.formatLocalizedHeader(language),
              onAddClick = {
                editingTask = null
                showEditor = true
              },
              modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
            )
          }
        } else {
          items(projection.selectedDayTasks, key = { it.task.id }) { item ->
            CalendarAgendaTaskCard(
              item = item,
              todayDate = projection.todayDate,
              onToggleComplete = viewModel::completeOrReopenTask,
              onPostponeToDate = { t, date -> viewModel.postponeToDate(t.id, date) },
              onPostponePickDate = { t -> taskPendingPostponeDate = t },
              onEditClick = { t ->
                editingTask = t
                showEditor = true
              },
              onOpenTaskDetail = onOpenTaskDetail,
              onDeleteClick = { t -> taskPendingDelete = t },
              modifier = Modifier.widthIn(max = 720.dp),
            )
          }
        }
      }
    }

    YawmiMetallicFab(
      onClick = {
        editingTask = null
        showEditor = true
      },
      contentDescription = stringResource(R.string.fab_quick_add_desc),
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(20.dp)
          .testTag("calendar_add_fab"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = null,
      )
    }
  }
}

@Composable
private fun CalendarTopControls(
  projection: CalendarProjection,
  locale: Locale,
  onSelectMode: (CalendarViewMode) -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onJumpToToday: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val navButtonBg = if (palette.isDark) Color(0xFF1D170E) else Color(0xFFFAF3E2)
  val navButtonBorder =
    if (palette.isDark) Color(0xFF6B5322) else GOLD_ANTIQUE.copy(alpha = 0.36f)
  val switchTrayShape = RoundedCornerShape(14.dp)

  val monthTitle =
    remember(projection.focusedMonth, locale) {
      projection.focusedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }
  val isNotOnToday =
    projection.selectedDate != projection.todayDate ||
      projection.focusedMonth != YearMonth.from(projection.todayDate)

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = monthTitle,
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("calendar_period_title"),
        )
        Text(
          text =
            stringResource(
              R.string.calendar_month_task_count,
              projection.scheduledTaskCountInMonth,
            ),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (isNotOnToday) {
          TextButton(
            onClick = onJumpToToday,
            colors = ButtonDefaults.textButtonColors(contentColor = goldAccent),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(navButtonBg)
                .border(1.dp, navButtonBorder, RoundedCornerShape(10.dp))
                .testTag("calendar_today_btn"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Today,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
              text = stringResource(R.string.calendar_action_today),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            )
          }
        }
        IconButton(
          onClick = onPrevious,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(40.dp)
              .clip(CircleShape)
              .background(navButtonBg)
              .border(1.dp, navButtonBorder, CircleShape)
              .testTag("calendar_prev_btn"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.calendar_prev_period_desc),
            tint = goldAccent,
          )
        }
        IconButton(
          onClick = onNext,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(40.dp)
              .clip(CircleShape)
              .background(navButtonBg)
              .border(1.dp, navButtonBorder, CircleShape)
              .testTag("calendar_next_btn"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = stringResource(R.string.calendar_next_period_desc),
            tint = goldAccent,
          )
        }
      }
    }

    // Metallic Gold Segmented Switch Bar
    Surface(
      modifier =
        Modifier.fillMaxWidth()
          .clip(switchTrayShape)
          .yawmiOpaqueMetallicCardSurface(
            cornerRadius = 14.dp,
            isDark = palette.isDark,
            layoutDirection = layoutDirection,
            tier = YawmiOpaqueCardTier.STANDARD,
            showWave = false,
            showGlint = true,
            showSecondaryGlint = false,
          ),
      color = Color.Transparent,
      border = null,
      shape = switchTrayShape,
    ) {
      val modes =
        listOf(
          Triple(CalendarViewMode.DAY, R.string.calendar_mode_day, "calendar_mode_day"),
          Triple(CalendarViewMode.WEEK, R.string.calendar_mode_week, "calendar_mode_week"),
          Triple(CalendarViewMode.MONTH, R.string.calendar_mode_month, "calendar_mode_month"),
        )
      Row(
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        modes.forEach { (mode, labelRes, tag) ->
          val isSelected = projection.mode == mode
          val tabInteraction = remember(mode) { MutableInteractionSource() }
          val isPressed by tabInteraction.collectIsPressedAsState()
          val tabShape = RoundedCornerShape(10.dp)
          val contentColor = if (isSelected) GOLD_INK else MaterialTheme.colorScheme.onSurfaceVariant

          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.weight(1f)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .minimumInteractiveComponentSize()
                .clip(tabShape)
                .then(
                  if (isSelected) {
                    Modifier.yawmi24kGoldFoilSurface(
                      cornerRadius = 10.dp,
                      isDark = palette.isDark,
                      layoutDirection = layoutDirection,
                      isPressed = isPressed,
                      compactTextFriendly = true,
                      showSecondaryGlint = false,
                    )
                  } else {
                    Modifier
                  }
                )
                .semantics { semanticSelected = isSelected }
                .clickable(
                  indication = ripple(color = contentColor),
                  interactionSource = tabInteraction,
                  role = Role.Tab,
                  onClick = { onSelectMode(mode) },
                )
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .testTag(tag),
          ) {
            Text(
              text = stringResource(labelRes),
              style =
                MaterialTheme.typography.labelLarge.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
              color = contentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CalendarViewSurface(
  projection: CalendarProjection,
  locale: Locale,
  onSelectDate: (java.time.LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  when (projection.mode) {
    CalendarViewMode.MONTH ->
      CalendarMonthGridCard(
        projection = projection,
        locale = locale,
        onSelectDate = onSelectDate,
        modifier = modifier,
      )
    CalendarViewMode.WEEK ->
      CalendarWeekStripCard(
        projection = projection,
        locale = locale,
        onSelectDate = onSelectDate,
        modifier = modifier,
      )
    CalendarViewMode.DAY ->
      CalendarDayBannerCard(
        projection = projection,
        locale = locale,
        modifier = modifier,
      )
  }
}

@Composable
private fun CalendarMonthGridCard(
  projection: CalendarProjection,
  locale: Locale,
  onSelectDate: (java.time.LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val cardShape = RoundedCornerShape(20.dp)
  val weekdayHeaderColor =
    if (palette.isDark) GOLD_CHAMPAGNE.copy(alpha = 0.86f) else LIGHT_GOLD_TEXT
  val dividerColor =
    if (palette.isDark) GOLD_BASE.copy(alpha = 0.22f) else GOLD_ANTIQUE.copy(alpha = 0.20f)
  val weeks = remember(projection.monthDays) { projection.monthDays.chunked(7) }

  Surface(
    color = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = null,
    shape = cardShape,
    modifier =
      modifier
        .fillMaxWidth()
        .shadow(elevation = if (palette.isDark) 6.dp else 4.dp, shape = cardShape, clip = false)
        .clip(cardShape)
        .yawmiOpaqueMetallicCardSurface(
          cornerRadius = 20.dp,
          isDark = palette.isDark,
          layoutDirection = layoutDirection,
          tier = YawmiOpaqueCardTier.PROMINENT,
          showWave = false,
          showGlint = true,
          showSecondaryGlint = true,
        )
        .testTag("calendar_month_grid"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth()) {
        projection.weekdayHeaders.forEach { dayOfWeek ->
          Text(
            text = dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = weekdayHeaderColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(bottom = 4.dp),
          )
        }
      }

      HorizontalDivider(color = dividerColor, modifier = Modifier.padding(bottom = 2.dp))

      weeks.forEach { week ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          week.forEach { day ->
            CalendarDayCell(
              day = day,
              tag = "calendar_day_${day.date}",
              onClick = { onSelectDate(day.date) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CalendarWeekStripCard(
  projection: CalendarProjection,
  locale: Locale,
  onSelectDate: (java.time.LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val cardShape = RoundedCornerShape(20.dp)
  val todayBg = if (palette.isDark) Color(0xFF282011) else Color(0xFFF3E4BA)
  val todayBorder = if (palette.isDark) GOLD_BASE else LIGHT_GOLD_TEXT
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT

  Surface(
    color = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = null,
    shape = cardShape,
    modifier =
      modifier
        .fillMaxWidth()
        .shadow(elevation = if (palette.isDark) 6.dp else 4.dp, shape = cardShape, clip = false)
        .clip(cardShape)
        .yawmiOpaqueMetallicCardSurface(
          cornerRadius = 20.dp,
          isDark = palette.isDark,
          layoutDirection = layoutDirection,
          tier = YawmiOpaqueCardTier.PROMINENT,
          showWave = false,
          showGlint = true,
          showSecondaryGlint = true,
        )
        .testTag("calendar_week_strip"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      projection.weekDays.forEach { day ->
        val tileShape = RoundedCornerShape(12.dp)
        val weekdayColor =
          when {
            day.isSelected -> GOLD_INK
            day.isToday -> goldAccent
            else -> MaterialTheme.colorScheme.onSurfaceVariant
          }
        val dayNumColor =
          when {
            day.isSelected -> GOLD_INK
            day.isToday -> goldAccent
            else -> MaterialTheme.colorScheme.onSurface
          }

        Column(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(tileShape)
              .then(
                when {
                  day.isSelected ->
                    Modifier.yawmi24kGoldFoilSurface(
                      cornerRadius = 12.dp,
                      isDark = palette.isDark,
                      layoutDirection = layoutDirection,
                      compactTextFriendly = true,
                      showSecondaryGlint = false,
                    )
                  day.isToday ->
                    Modifier.background(todayBg, tileShape)
                      .border(width = 1.25.dp, color = todayBorder, shape = tileShape)
                  else -> Modifier
                }
              )
              .clickable { onSelectDate(day.date) }
              .padding(vertical = 8.dp, horizontal = 2.dp)
              .testTag("calendar_week_day_${day.date}"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
            style =
              MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (day.isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium
              ),
            color = weekdayColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = day.date.dayOfMonth.toString(),
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (day.isToday || day.isSelected) FontWeight.Bold else FontWeight.Medium,
              ),
            color = dayNumColor,
          )
          DayIndicatorDots(day = day, onSelectedGold = day.isSelected)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarDayBannerCard(
  projection: CalendarProjection,
  locale: Locale,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val semantic = LocalYawmiSemanticColors.current
  val cardShape = RoundedCornerShape(20.dp)
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val activePillContainer = if (palette.isDark) Color(0xFF282011) else Color(0xFFF6E7BE)
  val dividerColor =
    if (palette.isDark) GOLD_BASE.copy(alpha = 0.24f) else GOLD_ANTIQUE.copy(alpha = 0.22f)

  val selectedSummary =
    projection.weekDays.firstOrNull { it.date == projection.selectedDate }
      ?: CalendarDaySummary(
        date = projection.selectedDate,
        isCurrentMonth = true,
        isToday = projection.selectedDate == projection.todayDate,
        isSelected = true,
        totalCount = projection.selectedDayTasks.size,
        activeCount = projection.selectedDayTasks.count { it.task.status != TaskStatus.COMPLETED },
        completedCount = projection.selectedDayTasks.count { it.task.status == TaskStatus.COMPLETED },
        overdueCount = projection.selectedDayTasks.count { it.isOverdue },
      )
  val weekdayName =
    remember(projection.selectedDate, locale) {
      projection.selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
    }

  Surface(
    color = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = null,
    shape = cardShape,
    modifier =
      modifier
        .fillMaxWidth()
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
        )
        .testTag("calendar_day_summary"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        YawmiMetallicIconBadge(highlighted = true, size = 38.dp) {
          Icon(
            imageVector = Icons.Outlined.Today,
            contentDescription = null,
            tint = goldAccent,
            modifier = Modifier.size(20.dp),
          )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = weekdayName,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = projection.selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            color = goldAccent,
          )
        }
      }

      HorizontalDivider(color = dividerColor)

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SummaryStatPill(
          text = stringResource(R.string.calendar_day_summary_active, selectedSummary.activeCount),
          contentColor = goldAccent,
          containerColor = activePillContainer,
          borderColor = goldAccent.copy(alpha = 0.35f),
        )
        SummaryStatPill(
          text =
            stringResource(R.string.calendar_day_summary_completed, selectedSummary.completedCount),
          contentColor = semantic.success,
          containerColor = semantic.success.copy(alpha = 0.14f),
          borderColor = semantic.success.copy(alpha = 0.32f),
        )
        if (selectedSummary.overdueCount > 0) {
          SummaryStatPill(
            text =
              stringResource(R.string.calendar_day_summary_overdue, selectedSummary.overdueCount),
            contentColor = semantic.overdue,
            containerColor = semantic.overdue.copy(alpha = 0.14f),
            borderColor = semantic.overdue.copy(alpha = 0.35f),
          )
        }
      }
    }
  }
}

@Composable
private fun CalendarDayCell(
  day: CalendarDaySummary,
  tag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val cellShape = RoundedCornerShape(12.dp)
  val todayBg = if (palette.isDark) Color(0xFF282011) else Color(0xFFF3E4BA)
  val todayBorder = if (palette.isDark) GOLD_BASE else LIGHT_GOLD_TEXT
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT

  val textColor =
    when {
      day.isSelected -> GOLD_INK
      day.isToday -> goldAccent
      else -> MaterialTheme.colorScheme.onSurface
    }
  val selectedDesc = if (day.isSelected) "selected" else ""

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(48.dp)
        .clip(cellShape)
        .then(
          when {
            day.isSelected ->
              Modifier.yawmi24kGoldFoilSurface(
                cornerRadius = 12.dp,
                isDark = palette.isDark,
                layoutDirection = layoutDirection,
                compactTextFriendly = true,
                showSecondaryGlint = false,
              )
            day.isToday ->
              Modifier.background(todayBg, cellShape)
                .border(width = 1.25.dp, color = todayBorder, shape = cellShape)
            else -> Modifier
          }
        )
        .clickable(onClick = onClick)
        .alpha(if (day.isCurrentMonth) 1f else 0.42f)
        .semantics { stateDescription = selectedDesc }
        .testTag(tag),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(vertical = 5.dp, horizontal = 2.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = day.date.dayOfMonth.toString(),
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = if (day.isToday || day.isSelected) FontWeight.Bold else FontWeight.Medium,
          ),
        color = textColor,
      )
      DayIndicatorDots(day = day, onSelectedGold = day.isSelected)
    }
  }
}

@Composable
private fun DayIndicatorDots(
  day: CalendarDaySummary,
  onSelectedGold: Boolean = false,
) {
  val palette = LocalYawmiMetallicPalette.current
  val semantic = LocalYawmiSemanticColors.current
  val overdueDotColor = if (onSelectedGold) Color(0xFF8C1D18) else semantic.overdue
  val activeDotColor =
    when {
      onSelectedGold -> GOLD_INK
      palette.isDark -> GOLD_CHAMPAGNE
      else -> LIGHT_GOLD_TEXT
    }
  val completedDotColor = if (onSelectedGold) Color(0xFF0F5A36) else semantic.success

  Row(
    modifier = Modifier.height(8.dp),
    horizontalArrangement = Arrangement.spacedBy(3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (day.overdueCount > 0) {
      Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(overdueDotColor))
    }
    if (day.activeCount > day.overdueCount) {
      Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(activeDotColor))
    }
    if (day.completedCount > 0) {
      Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(completedDotColor))
    }
  }
}

@Composable
private fun SummaryStatPill(
  text: String,
  contentColor: Color,
  containerColor: Color,
  borderColor: Color,
) {
  val shape = RoundedCornerShape(10.dp)
  Box(
    modifier =
      Modifier.clip(shape)
        .background(containerColor, shape)
        .border(width = 0.85.dp, color = borderColor, shape = shape)
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = contentColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    )
  }
}

@Composable
private fun CalendarAgendaHeader(
  projection: CalendarProjection,
  language: AppLanguage,
  onAddForSelectedDate: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val countShape = RoundedCornerShape(10.dp)

  Row(
    modifier = modifier.fillMaxWidth().testTag("calendar_agenda_header"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      YawmiMetallicIconBadge(highlighted = true, size = 34.dp) {
        Icon(
          imageVector = Icons.Outlined.CalendarMonth,
          contentDescription = null,
          tint = goldAccent,
          modifier = Modifier.size(18.dp),
        )
      }
      Column {
        Text(
          text = stringResource(R.string.calendar_agenda_title),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = projection.selectedDate.formatLocalizedHeader(language),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.testTag("calendar_selected_date_label"),
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.clip(countShape)
            .yawmi24kGoldFoilSurface(
              cornerRadius = 10.dp,
              isDark = palette.isDark,
              layoutDirection = layoutDirection,
              compactTextFriendly = true,
              showSecondaryGlint = false,
            )
      ) {
        Text(
          text = projection.selectedDayTasks.size.toString(),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
            ),
          color = GOLD_INK,
          modifier =
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp).testTag("calendar_agenda_count"),
        )
      }
      TextButton(
        onClick = onAddForSelectedDate,
        colors = ButtonDefaults.textButtonColors(contentColor = goldAccent),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("calendar_agenda_add_btn"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.size(4.dp))
        Text(
          text = stringResource(R.string.action_add),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )
      }
    }
  }
}

@Composable
private fun CalendarAgendaEmptyCard(
  selectedDateFormatted: String,
  onAddClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val cardShape = RoundedCornerShape(20.dp)
  val goldAccent = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT
  val medallionBg = if (palette.isDark) Color(0xFF282011) else Color(0xFFF6E7BE)
  val medallionBorder =
    if (palette.isDark) GOLD_BASE.copy(alpha = 0.62f) else LIGHT_GOLD_TEXT.copy(alpha = 0.45f)

  Surface(
    color = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = null,
    shape = cardShape,
    modifier =
      modifier
        .fillMaxWidth()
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
        )
        .testTag("calendar_agenda_empty"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(66.dp).drawWithCache {
            val glowColor =
              if (palette.isDark) GOLD_BRIGHT.copy(alpha = 0.20f) else GOLD_BASE.copy(alpha = 0.14f)
            val sparkleColor =
              if (palette.isDark) GOLD_CHAMPAGNE.copy(alpha = 0.60f)
              else GOLD_BASE.copy(alpha = 0.45f)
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
                radius = 1.8.dp.toPx(),
                center = Offset(size.width * 0.16f, size.height * 0.26f),
              )
              drawCircle(
                color = sparkleColor.copy(alpha = 0.35f),
                radius = 1.4.dp.toPx(),
                center = Offset(size.width * 0.84f, size.height * 0.72f),
              )
            }
          },
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(50.dp)
              .clip(CircleShape)
              .background(medallionBg)
              .border(width = 1.1.dp, color = medallionBorder, shape = CircleShape),
        ) {
          Icon(
            imageVector = Icons.Outlined.EventAvailable,
            contentDescription = null,
            tint = goldAccent,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      Text(
        text = stringResource(R.string.calendar_agenda_empty_title),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = stringResource(R.string.calendar_agenda_empty_desc, selectedDateFormatted),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      YawmiMetallicButton(
        onClick = onAddClick,
        modifier = Modifier.testTag("calendar_empty_add_btn"),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
        Spacer(modifier = Modifier.size(6.dp))
        Text(
          text = stringResource(R.string.action_add),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}

@Composable
private fun CalendarAgendaTaskCard(
  item: CalendarDayTaskItem,
  todayDate: java.time.LocalDate,
  onToggleComplete: (TaskEntity) -> Unit,
  onPostponeToDate: (TaskEntity, java.time.LocalDate) -> Unit,
  onPostponePickDate: (TaskEntity) -> Unit,
  onEditClick: (TaskEntity) -> Unit,
  onOpenTaskDetail: (String) -> Unit,
  onDeleteClick: (TaskEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  TaskListItemCard(
    item =
      TaskListItemUi(
        task = item.task,
        category = item.category,
        isOverdue = item.isOverdue,
      ),
    todayDate = todayDate,
    onToggleComplete = onToggleComplete,
    onPostponeToDate = onPostponeToDate,
    onPostponePickDate = onPostponePickDate,
    onEditClick = onEditClick,
    onTaskClick = { t -> onOpenTaskDetail(t.id) },
    onDeleteClick = onDeleteClick,
    useMetallicBorder = true,
    modifier = modifier,
  )
}
