package com.example.feature.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.FilterListOff
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected as semanticSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.core.time.DatePickerLocalDateMapper
import com.example.core.time.LocalClock
import com.example.core.time.ObserveTodayTimeAndLifecycle
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TaskEntity
import com.example.domain.category.CategoryUseCases
import com.example.domain.repository.TaskRepository
import com.example.domain.task.TaskCategoryFilter
import com.example.domain.task.TaskPriorityFilter
import com.example.domain.task.TaskQueryFilter
import com.example.domain.task.TaskReminderUseCases
import com.example.domain.task.TaskScheduleFilter
import com.example.domain.task.TaskSortOption
import com.example.domain.task.TaskStatusFilter
import com.example.domain.task.TaskUseCases
import com.example.feature.tasks.components.CategoryManagerSheet
import com.example.feature.tasks.components.CategoryTokens
import com.example.feature.tasks.components.TaskEditorSheet
import com.example.feature.tasks.components.TaskListItemCard
import com.example.feature.tasks.components.drawGoldPinpointGlint
import com.example.feature.tasks.components.toLocalizedMessage
import com.example.feature.tasks.components.yawmi24kGoldFoilSurface
import com.example.feature.tasks.components.yawmiGoldBevelFrame
import com.example.ui.components.YawmiMetallicAlertDialog
import com.example.ui.components.YawmiMetallicDatePickerDialog
import com.example.ui.components.YawmiMetallicDialogConfirmButton
import com.example.ui.components.YawmiMetallicFab
import com.example.ui.components.YawmiMetallicOutlinedButton
import com.example.ui.components.yawmiMetallicDatePickerColors
import com.example.ui.components.yawmiScreenBackground
import com.example.ui.theme.GOLD_ANTIQUE
import com.example.ui.theme.GOLD_BASE
import com.example.ui.theme.GOLD_BRIGHT
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.GOLD_DEEP
import com.example.ui.theme.GOLD_INK
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LIGHT_GOLD_TEXT
import com.example.ui.theme.LocalYawmiMetallicPalette
import com.example.ui.theme.LocalYawmiSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
  taskRepository: TaskRepository,
  taskUseCases: TaskUseCases,
  categoryUseCases: CategoryUseCases,
  localClock: LocalClock,
  onShowSnackbar: (String) -> Unit = {},
  modifier: Modifier = Modifier,
  onOpenTaskDetail: ((String) -> Unit)? = null,
  taskReminderUseCases: TaskReminderUseCases? = null,
) {
  val viewModel: TasksViewModel =
    viewModel(
      factory =
        TasksViewModelFactory(
          taskRepository = taskRepository,
          categoryUseCases = categoryUseCases,
          taskUseCases = taskUseCases,
          localClock = localClock,
        )
    )
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current

  ObserveTodayTimeAndLifecycle(
    onStarted = viewModel::onForegroundStarted,
    onResumed = viewModel::onForegroundResumed,
    onStopped = viewModel::onForegroundStopped,
    onSystemTimeChanged = viewModel::onSystemTimeOrZoneChanged,
  )

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is TasksUiEvent.DomainFailure ->
          onShowSnackbar(event.error.toLocalizedMessage(context))
      }
    }
  }

  var showEditor by remember { mutableStateOf(false) }
  var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
  var showCategoryManager by remember { mutableStateOf(false) }
  var taskPendingDelete by remember { mutableStateOf<TaskEntity?>(null) }
  var taskPendingPostponeDate by remember { mutableStateOf<TaskEntity?>(null) }
  var showSortMenu by remember { mutableStateOf(false) }
  var filtersExpanded by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()

  LaunchedEffect(uiState.filter) {
    listState.scrollToItem(0)
  }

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
      taskReminderUseCases = taskReminderUseCases,
      onPartialSaveWarning = onShowSnackbar,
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
      text = {
        Text(stringResource(R.string.task_delete_dialog_message, target.title))
      },
      confirmButton = {
        YawmiMetallicDialogConfirmButton(
          onClick = {
            viewModel.deleteTask(target.id)
            taskPendingDelete = null
          },
          isDestructive = true,
          modifier = Modifier.testTag("task_delete_confirm_btn"),
        ) {
          Text(stringResource(R.string.action_delete))
        }
      },
      dismissButton = {
        YawmiMetallicOutlinedButton(
          onClick = { taskPendingDelete = null },
          modifier = Modifier.testTag("task_delete_cancel_btn"),
        ) {
          Text(stringResource(R.string.action_cancel))
        }
      },
      modifier = Modifier.testTag("task_delete_confirm_dialog"),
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
          modifier = Modifier.testTag("task_postpone_date_confirm_btn"),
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

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .yawmiScreenBackground()
        .testTag("screen_tasks")
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 760.dp)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(R.string.tasks_title),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            val countBadgeShape = MaterialTheme.shapes.small
            Box(
              modifier =
                Modifier.clip(countBadgeShape)
                  .yawmi24kGoldFoilSurface(
                    cornerRadius = 10.dp,
                    isDark = palette.isDark,
                    layoutDirection = layoutDirection,
                    compactTextFriendly = true,
                    showSecondaryGlint = false,
                  ),
            ) {
              Text(
                text = stringResource(R.string.tasks_count_label, uiState.items.size),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                  ),
                color = GOLD_INK,
                modifier =
                  Modifier.padding(horizontal = 10.dp, vertical = 4.dp).testTag("tasks_count_text"),
              )
            }
          }

          TextButton(
            onClick = { showCategoryManager = true },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("tasks_manage_categories_btn"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Settings,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(stringResource(R.string.category_manage))
          }
        }

        OutlinedTextField(
          value = uiState.filter.searchQuery,
          onValueChange = viewModel::onSearchQueryChange,
          placeholder = { Text(stringResource(R.string.tasks_search_hint)) },
          leadingIcon = {
            Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
          },
          trailingIcon = {
            if (uiState.filter.searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { viewModel.onSearchQueryChange("") },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("tasks_search_clear_btn"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Clear,
                  contentDescription = stringResource(R.string.action_clear),
                )
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.medium,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = Color.Transparent,
              unfocusedContainerColor = Color.Transparent,
              focusedBorderColor = if (palette.isDark) GOLD_BRIGHT else LIGHT_GOLD_TEXT,
              unfocusedBorderColor =
                if (palette.isDark) GOLD_BASE.copy(alpha = 0.78f)
                else GOLD_ANTIQUE.copy(alpha = 0.72f),
              focusedLeadingIconColor = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT,
              unfocusedLeadingIconColor = if (palette.isDark) GOLD_BASE else GOLD_ANTIQUE,
              cursorColor = if (palette.isDark) GOLD_BRIGHT else LIGHT_GOLD_TEXT,
            ),
          modifier = Modifier.fillMaxWidth().testTag("tasks_search_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box {
            TasksGoldFramedButton(
              onClick = { showSortMenu = true },
              modifier = Modifier.testTag("tasks_sort_btn"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.Sort,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text =
                  "${stringResource(R.string.tasks_sort_label)}: ${
                    stringResource(uiState.filter.sortOption.labelRes())
                  }"
              )
            }
            DropdownMenu(
              expanded = showSortMenu,
              onDismissRequest = { showSortMenu = false },
            ) {
              SortMenuItem(
                label = stringResource(R.string.tasks_sort_schedule),
                selected = uiState.filter.sortOption == TaskSortOption.SCHEDULE_ASC,
                tag = "tasks_sort_schedule",
                onClick = {
                  showSortMenu = false
                  viewModel.onSortOptionChange(TaskSortOption.SCHEDULE_ASC)
                },
              )
              SortMenuItem(
                label = stringResource(R.string.tasks_sort_priority),
                selected = uiState.filter.sortOption == TaskSortOption.PRIORITY_DESC,
                tag = "tasks_sort_priority",
                onClick = {
                  showSortMenu = false
                  viewModel.onSortOptionChange(TaskSortOption.PRIORITY_DESC)
                },
              )
              SortMenuItem(
                label = stringResource(R.string.tasks_sort_newest),
                selected = uiState.filter.sortOption == TaskSortOption.NEWEST_FIRST,
                tag = "tasks_sort_newest",
                onClick = {
                  showSortMenu = false
                  viewModel.onSortOptionChange(TaskSortOption.NEWEST_FIRST)
                },
              )
              SortMenuItem(
                label = stringResource(R.string.tasks_sort_title),
                selected = uiState.filter.sortOption == TaskSortOption.TITLE_ASC,
                tag = "tasks_sort_title",
                onClick = {
                  showSortMenu = false
                  viewModel.onSortOptionChange(TaskSortOption.TITLE_ASC)
                },
              )
            }
          }

          TasksGoldFilterChip(
            selected = filtersExpanded || uiState.filter.hasActiveFilters,
            onSelectedChange = { filtersExpanded = !filtersExpanded },
            leadingIcon = {
              Icon(
                imageVector = Icons.Outlined.FilterList,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            label = { Text(stringResource(R.string.tasks_filters_toggle)) },
            modifier = Modifier.testTag("tasks_toggle_filters_btn"),
          )

          Spacer(modifier = Modifier.weight(1f))

          if (uiState.filter.hasActiveFilters) {
            TextButton(
              onClick = viewModel::clearFilters,
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("tasks_clear_filters_btn"),
            ) {
              Icon(
                imageVector = Icons.Outlined.FilterListOff,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(4.dp))
              Text(stringResource(R.string.tasks_filter_clear))
            }
          }
        }
      }

      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth().testTag("tasks_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        item(key = "filters_panel") {
          AnimatedVisibility(visible = filtersExpanded) {
            TasksFilterPanel(
              filter = uiState.filter,
              categories = uiState.categories,
              onStatusFilterChange = viewModel::onStatusFilterChange,
              onScheduleFilterChange = viewModel::onScheduleFilterChange,
              onPriorityFilterChange = viewModel::onPriorityFilterChange,
              onCategoryFilterChange = viewModel::onCategoryFilterChange,
              modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).testTag("filters_panel"),
            )
          }
        }

        if (!uiState.isLoading && uiState.allTaskCount == 0) {
          item(key = "empty_state") {
            TasksPriorityGoldSectionCard(
              modifier =
                Modifier.fillMaxWidth().widthIn(max = 760.dp).testTag("tasks_empty_state"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                EmptyStateGoldHaloIcon(isDark = palette.isDark) {
                  Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = if (palette.isDark) GOLD_CHAMPAGNE else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                  )
                }
                Text(
                  text = stringResource(R.string.tasks_empty_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.tasks_empty_desc),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                TasksGoldCtaButton(
                  onClick = {
                    editingTask = null
                    showEditor = true
                  },
                  modifier = Modifier.testTag("tasks_empty_add_btn"),
                ) {
                  Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                  Spacer(modifier = Modifier.size(6.dp))
                  Text(stringResource(R.string.action_add))
                }
              }
            }
          }
        } else if (!uiState.isLoading && uiState.items.isEmpty()) {
          item(key = "filtered_empty_state") {
            val filteredEmptyShape = MaterialTheme.shapes.large
            Card(
              colors =
                CardDefaults.cardColors(
                  containerColor = Color.Transparent,
                  contentColor = MaterialTheme.colorScheme.onSurface,
                ),
              border = null,
              shape = filteredEmptyShape,
              modifier =
                Modifier.fillMaxWidth()
                  .widthIn(max = 760.dp)
                  .clip(filteredEmptyShape)
                  .yawmiGoldBevelFrame(
                    cornerRadius = 18.dp,
                    isDark = palette.isDark,
                    layoutDirection = layoutDirection,
                    showCornerGlint = true,
                    prominent = true,
                  )
                  .testTag("tasks_filtered_empty_state"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                EmptyStateGoldHaloIcon(isDark = palette.isDark) {
                  Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT,
                    modifier = Modifier.size(36.dp),
                  )
                }
                Text(
                  text = stringResource(R.string.tasks_filtered_empty_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.tasks_filtered_empty_desc),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TasksGoldFramedButton(
                  onClick = viewModel::clearFilters,
                  modifier = Modifier.testTag("tasks_empty_clear_filters_btn"),
                ) {
                  Text(stringResource(R.string.tasks_filter_clear))
                }
              }
            }
          }
        } else if (uiState.filter.sortOption == TaskSortOption.SCHEDULE_ASC) {
          val scheduledItems = uiState.items.filter { it.task.scheduledDate != null }
          val unscheduledItems = uiState.items.filter { it.task.scheduledDate == null }

          if (scheduledItems.isNotEmpty()) {
            item(key = "section_scheduled") {
              SectionLabel(
                text = stringResource(R.string.tasks_section_scheduled),
                modifier =
                  Modifier.fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .testTag("tasks_section_scheduled"),
              )
            }
            items(scheduledItems, key = { it.task.id }) { item ->
              TaskListItemCard(
                item = item,
                todayDate = uiState.todayDate,
                onToggleComplete = viewModel::completeOrReopenTask,
                onPostponeToDate = { t, date -> viewModel.postponeToDate(t.id, date) },
                onPostponePickDate = { t -> taskPendingPostponeDate = t },
                onEditClick = { t ->
                  editingTask = t
                  showEditor = true
                },
                onTaskClick = { t ->
                  onOpenTaskDetail?.invoke(t.id) ?: run {
                    editingTask = t
                    showEditor = true
                  }
                },
                onDeleteClick = { t -> taskPendingDelete = t },
                useMetallicBorder = true,
                modifier = Modifier.widthIn(max = 760.dp),
              )
            }
          }

          if (unscheduledItems.isNotEmpty()) {
            item(key = "section_unscheduled") {
              SectionLabel(
                text = stringResource(R.string.tasks_section_unscheduled),
                modifier =
                  Modifier.fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .testTag("tasks_section_unscheduled"),
              )
            }
            items(unscheduledItems, key = { it.task.id }) { item ->
              TaskListItemCard(
                item = item,
                todayDate = uiState.todayDate,
                onToggleComplete = viewModel::completeOrReopenTask,
                onPostponeToDate = { t, date -> viewModel.postponeToDate(t.id, date) },
                onPostponePickDate = { t -> taskPendingPostponeDate = t },
                onEditClick = { t ->
                  editingTask = t
                  showEditor = true
                },
                onTaskClick = { t ->
                  onOpenTaskDetail?.invoke(t.id) ?: run {
                    editingTask = t
                    showEditor = true
                  }
                },
                onDeleteClick = { t -> taskPendingDelete = t },
                useMetallicBorder = true,
                modifier = Modifier.widthIn(max = 760.dp),
              )
            }
          }
        } else {
          items(uiState.items, key = { it.task.id }) { item ->
            TaskListItemCard(
              item = item,
              todayDate = uiState.todayDate,
              onToggleComplete = viewModel::completeOrReopenTask,
              onPostponeToDate = { t, date -> viewModel.postponeToDate(t.id, date) },
              onPostponePickDate = { t -> taskPendingPostponeDate = t },
              onEditClick = { t ->
                editingTask = t
                showEditor = true
              },
              onTaskClick = { t ->
                onOpenTaskDetail?.invoke(t.id) ?: run {
                  editingTask = t
                  showEditor = true
                }
              },
              onDeleteClick = { t -> taskPendingDelete = t },
              useMetallicBorder = true,
              modifier = Modifier.widthIn(max = 760.dp),
            )
          }
        }
      }
    }

    Box(
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .drawBehind {
            val glowColor =
              if (palette.isDark) GOLD_BRIGHT.copy(alpha = 0.28f) else GOLD_BASE.copy(alpha = 0.22f)
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(glowColor, Color.Transparent),
                  center = center,
                  radius = size.minDimension * 0.72f,
                ),
              radius = size.minDimension * 0.72f,
              center = center,
            )
          }
    ) {
      YawmiMetallicFab(
        onClick = {
          editingTask = null
          showEditor = true
        },
        shape = CircleShape,
        contentDescription = stringResource(R.string.fab_quick_add_desc),
        modifier = Modifier.size(58.dp).testTag("tasks_add_fab"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          modifier = Modifier.size(28.dp),
        )
      }
    }
  }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = modifier.padding(top = 6.dp, bottom = 2.dp),
  )
}

@Composable
private fun SortMenuItem(
  label: String,
  selected: Boolean,
  tag: String,
  onClick: () -> Unit,
) {
  DropdownMenuItem(
    text = {
      Text(
        text = label,
        color =
          if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
      )
    },
    onClick = onClick,
    modifier = Modifier.testTag(tag),
  )
}

@Composable
private fun TasksFilterPanel(
  filter: TaskQueryFilter,
  categories: List<CategoryEntity>,
  onStatusFilterChange: (TaskStatusFilter) -> Unit,
  onScheduleFilterChange: (TaskScheduleFilter) -> Unit,
  onPriorityFilterChange: (TaskPriorityFilter) -> Unit,
  onCategoryFilterChange: (TaskCategoryFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    // Status filters
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier =
        Modifier.fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("tasks_filter_status_row"),
    ) {
      val statusOptions =
        listOf(
          Triple(TaskStatusFilter.ALL, R.string.tasks_filter_status_all, "tasks_filter_status_all"),
          Triple(
            TaskStatusFilter.ACTIVE,
            R.string.tasks_filter_status_active,
            "tasks_filter_status_active",
          ),
          Triple(
            TaskStatusFilter.PENDING,
            R.string.tasks_filter_status_pending,
            "tasks_filter_status_pending",
          ),
          Triple(
            TaskStatusFilter.IN_PROGRESS,
            R.string.tasks_filter_status_in_progress,
            "tasks_filter_status_in_progress",
          ),
          Triple(
            TaskStatusFilter.COMPLETED,
            R.string.tasks_filter_status_completed,
            "tasks_filter_status_completed",
          ),
          Triple(
            TaskStatusFilter.CANCELLED,
            R.string.tasks_filter_status_cancelled,
            "tasks_filter_status_cancelled",
          ),
        )
      statusOptions.forEach { (option, labelRes, tag) ->
        YawmiFilterChip(
          selected = filter.statusFilter == option,
          label = stringResource(labelRes),
          tag = tag,
          onClick = { onStatusFilterChange(option) },
        )
      }
    }

    // Schedule filters
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier =
        Modifier.fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("tasks_filter_schedule_row"),
    ) {
      val scheduleOptions =
        listOf(
          Triple(
            TaskScheduleFilter.ALL,
            R.string.tasks_filter_schedule_all,
            "tasks_filter_schedule_all",
          ),
          Triple(
            TaskScheduleFilter.TODAY,
            R.string.tasks_filter_schedule_today,
            "tasks_filter_schedule_today",
          ),
          Triple(
            TaskScheduleFilter.UPCOMING,
            R.string.tasks_filter_schedule_upcoming,
            "tasks_filter_schedule_upcoming",
          ),
          Triple(
            TaskScheduleFilter.OVERDUE,
            R.string.tasks_filter_schedule_overdue,
            "tasks_filter_schedule_overdue",
          ),
          Triple(
            TaskScheduleFilter.UNSCHEDULED,
            R.string.tasks_filter_schedule_unscheduled,
            "tasks_filter_schedule_unscheduled",
          ),
        )
      scheduleOptions.forEach { (option, labelRes, tag) ->
        YawmiFilterChip(
          selected = filter.scheduleFilter == option,
          label = stringResource(labelRes),
          tag = tag,
          onClick = { onScheduleFilterChange(option) },
        )
      }
    }

    // Priority & Category filters
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier =
        Modifier.fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("tasks_filter_priority_category_row"),
    ) {
      val priorityOptions =
        listOf(
          Triple(
            TaskPriorityFilter.ALL,
            R.string.tasks_filter_priority_all,
            "tasks_filter_priority_all",
          ),
          Triple(TaskPriorityFilter.HIGH, R.string.priority_high, "tasks_filter_priority_high"),
          Triple(
            TaskPriorityFilter.MEDIUM,
            R.string.priority_medium,
            "tasks_filter_priority_medium",
          ),
          Triple(TaskPriorityFilter.LOW, R.string.priority_low, "tasks_filter_priority_low"),
        )
      priorityOptions.forEach { (option, labelRes, tag) ->
        YawmiFilterChip(
          selected = filter.priorityFilter == option,
          label = stringResource(labelRes),
          tag = tag,
          onClick = { onPriorityFilterChange(option) },
        )
      }

      YawmiFilterChip(
        selected = filter.categoryFilter == TaskCategoryFilter.All,
        label = stringResource(R.string.tasks_filter_category_all),
        tag = "tasks_filter_category_all",
        onClick = { onCategoryFilterChange(TaskCategoryFilter.All) },
      )
      YawmiFilterChip(
        selected = filter.categoryFilter == TaskCategoryFilter.Uncategorized,
        label = stringResource(R.string.tasks_filter_category_none),
        tag = "tasks_filter_category_none",
        onClick = { onCategoryFilterChange(TaskCategoryFilter.Uncategorized) },
      )
      categories.forEach { cat ->
        val dotColor = CategoryTokens.resolveColor(cat.colorToken)
        val isCatSelected = filter.categoryFilter == TaskCategoryFilter.ByCategory(cat.id)
        TasksGoldFilterChip(
          selected = isCatSelected,
          onSelectedChange = { onCategoryFilterChange(TaskCategoryFilter.ByCategory(cat.id)) },
          leadingIcon = {
            Box(
              modifier =
                Modifier.size(10.dp)
                  .clip(CircleShape)
                  .background(dotColor)
                  .border(
                    width = if (isCatSelected) 1.dp else 0.dp,
                    color = if (isCatSelected) GOLD_INK.copy(alpha = 0.45f) else Color.Transparent,
                    shape = CircleShape,
                  )
            )
          },
          label = { Text(cat.name) },
          modifier = Modifier.testTag("tasks_filter_category_${cat.id}"),
        )
      }
    }
  }
}

@Composable
private fun YawmiFilterChip(
  selected: Boolean,
  label: String,
  tag: String,
  onClick: () -> Unit,
) {
  TasksGoldFilterChip(
    selected = selected,
    onSelectedChange = { onClick() },
    label = { Text(label) },
    modifier = Modifier.testTag(tag),
  )
}

@Composable
private fun TasksGoldCtaButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable RowScope.() -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val shape = MaterialTheme.shapes.medium
  val elevation = if (isPressed) 2.dp else 6.dp

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .defaultMinSize(minWidth = ButtonDefaults.MinWidth, minHeight = 48.dp)
        .minimumInteractiveComponentSize()
        .shadow(elevation = elevation, shape = shape, clip = false)
        .clip(shape)
        .yawmi24kGoldFoilSurface(
          cornerRadius = 14.dp,
          isDark = palette.isDark,
          layoutDirection = layoutDirection,
          isPressed = isPressed,
          compactTextFriendly = true,
          showSecondaryGlint = true,
        )
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = GOLD_INK),
          role = Role.Button,
          onClick = onClick,
        )
        .padding(ButtonDefaults.ContentPadding),
  ) {
    CompositionLocalProvider(LocalContentColor provides GOLD_INK) {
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
private fun TasksGoldFramedButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable RowScope.() -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val shape = MaterialTheme.shapes.medium
  val contentColor = if (palette.isDark) GOLD_CHAMPAGNE else LIGHT_GOLD_TEXT

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .defaultMinSize(minWidth = ButtonDefaults.MinWidth, minHeight = 48.dp)
        .minimumInteractiveComponentSize()
        .clip(shape)
        .yawmiGoldBevelFrame(
          cornerRadius = 14.dp,
          isDark = palette.isDark,
          layoutDirection = layoutDirection,
          showCornerGlint = true,
          prominent = false,
          pressedOverlayAlpha = if (isPressed) 0.12f else 0f,
        )
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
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
private fun TasksGoldFilterChip(
  selected: Boolean,
  onSelectedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: (@Composable () -> Unit)? = null,
  label: @Composable () -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val semantic = LocalYawmiSemanticColors.current
  val layoutDirection = LocalLayoutDirection.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val isGoldActive = selected || isPressed
  val shape = MaterialTheme.shapes.small

  val inactiveBorder = if (palette.isDark) Color(0xFF2D271A) else semantic.borderSubtle
  val inactiveContent =
    if (palette.isDark) Color(0xFFDAD4C7) else MaterialTheme.colorScheme.onSurfaceVariant
  val contentColor = if (isGoldActive) GOLD_INK else inactiveContent

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
    modifier =
      modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .minimumInteractiveComponentSize()
        .clip(shape)
        .then(
          if (isGoldActive) {
            Modifier.yawmi24kGoldFoilSurface(
              cornerRadius = 10.dp,
              isDark = palette.isDark,
              layoutDirection = layoutDirection,
              isPressed = isPressed && !selected,
              compactTextFriendly = true,
              showSecondaryGlint = true,
            )
          } else {
            Modifier.border(width = 1.dp, color = inactiveBorder, shape = shape)
          }
        )
        .semantics { semanticSelected = selected }
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
          role = Role.Checkbox,
          onClick = { onSelectedChange(!selected) },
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

@Composable
private fun EmptyStateGoldHaloIcon(
  isDark: Boolean,
  iconContent: @Composable () -> Unit,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.size(56.dp).drawWithCache {
        val glowColor =
          if (isDark) GOLD_BRIGHT.copy(alpha = 0.18f) else GOLD_BASE.copy(alpha = 0.12f)
        val sparkleColor =
          if (isDark) GOLD_CHAMPAGNE.copy(alpha = 0.60f) else GOLD_BASE.copy(alpha = 0.42f)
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
            radius = 1.8.dp.toPx(),
            center = Offset(size.width * 0.16f, size.height * 0.34f),
          )
          drawCircle(
            color = sparkleSoft,
            radius = 1.4.dp.toPx(),
            center = Offset(size.width * 0.84f, size.height * 0.28f),
          )
          drawCircle(
            color = sparkleSoft,
            radius = 1.2.dp.toPx(),
            center = Offset(size.width * 0.22f, size.height * 0.72f),
          )
        }
      },
  ) {
    iconContent()
  }
}

@Composable
private fun TasksPriorityGoldSectionCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val palette = LocalYawmiMetallicPalette.current
  val layoutDirection = LocalLayoutDirection.current
  val cardShape = RoundedCornerShape(18.dp)
  val elevation = if (palette.isDark) 5.dp else 3.dp

  Surface(
    modifier = modifier,
    shape = cardShape,
    color = Color.Transparent,
    shadowElevation = elevation,
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(cardShape)
          .drawWithCache {
            val width = size.width.coerceAtLeast(1f)
            val height = size.height.coerceAtLeast(1f)
            val isRtl = layoutDirection == LayoutDirection.Rtl
            val startX = if (isRtl) width else 0f
            val endX = if (isRtl) 0f else width
            val cornerRadiusPx = 18.dp.toPx()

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

            // 1. Exact copy of ImportantPrioritiesSectionCard opaque obsidian (Dark) / ivory (Light) base
            val baseBrush =
              if (palette.isDark) {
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
                  0.00f to Color(0xFFFCF7EB),
                  0.42f to Color(0xFFF5ECD7),
                  0.78f to Color(0xFFEDE2C7),
                  1.00f to Color(0xFFF7F0DF),
                  start = Offset(startX, 0f),
                  end = Offset(endX, height),
                )
              }

            // 2. Corner radial sheen & delicate brushed metallic diagonal streak
            val cornerGlowCenter =
              Offset(if (isRtl) width * 0.14f else width * 0.86f, height * 0.18f)
            val cornerGlowAlpha = if (palette.isDark) 0.14f else 0.18f
            val cornerGlowBrush =
              Brush.radialGradient(
                0.00f to GOLD_BRIGHT.copy(alpha = cornerGlowAlpha),
                0.48f to GOLD_BASE.copy(alpha = cornerGlowAlpha * 0.45f),
                1.00f to Color.Transparent,
                center = cornerGlowCenter,
                radius = width * 0.56f,
              )

            val streakStart = Offset(lerpCoord(startX, endX, 0.42f), height * 0.04f)
            val streakEnd = Offset(endX, height * 0.36f)
            val streakAlpha = if (palette.isDark) 0.22f else 0.20f
            val streakBrush =
              Brush.linearGradient(
                0.00f to Color.Transparent,
                0.45f to Color(0xFFFFF5CC).copy(alpha = streakAlpha),
                0.78f to GOLD_CHAMPAGNE.copy(alpha = streakAlpha * 0.75f),
                1.00f to Color.Transparent,
                start = streakStart,
                end = streakEnd,
              )

            // 3. Sculptural lower wave + metallic crest hairline
            val wavePath =
              Path().apply {
                moveTo(startX, height * 0.80f)
                cubicTo(
                  lerpCoord(startX, endX, 0.34f),
                  height * 0.62f,
                  lerpCoord(startX, endX, 0.68f),
                  height * 0.96f,
                  endX,
                  height * 0.60f,
                )
                lineTo(endX, height)
                lineTo(startX, height)
                close()
              }
            val curveStrokePath =
              Path().apply {
                moveTo(startX, height * 0.82f)
                cubicTo(
                  lerpCoord(startX, endX, 0.36f),
                  height * 0.61f,
                  lerpCoord(startX, endX, 0.72f),
                  height * 0.92f,
                  endX,
                  height * 0.56f,
                )
              }
            val waveFillColor = GOLD_BASE.copy(alpha = if (palette.isDark) 0.085f else 0.075f)
            val curveStrokeBrush =
              Brush.linearGradient(
                0.00f to GOLD_DEEP.copy(alpha = 0.22f),
                0.45f to GOLD_BASE.copy(alpha = 0.36f),
                0.82f to GOLD_CHAMPAGNE.copy(alpha = 0.54f),
                1.00f to GOLD_BRIGHT.copy(alpha = 0.42f),
                start = Offset(startX, height * 0.82f),
                end = Offset(endX, height * 0.56f),
              )

            // 4. Multi-layered shiny metallic gold border (PRIORITY tier)
            val outerChamferBrush =
              Brush.verticalGradient(
                colors =
                  if (palette.isDark) {
                    listOf(Color(0xFF8C6218), Color(0xFF47300A))
                  } else {
                    listOf(Color(0xFFB58628), Color(0xFF704D12))
                  },
                startY = 0f,
                endY = height,
              )
            val primaryRimBrush =
              Brush.linearGradient(
                0.00f to Color(0xFFFFF6CC),
                0.22f to Color(0xFFF0C64C),
                0.50f to Color(0xFF9E6F1A),
                0.76f to Color(0xFFD4AF37),
                1.00f to Color(0xFFFFF2B8),
                start = Offset(startX, 0f),
                end = Offset(endX, height),
              )

            val insetPx = 1.2.dp.toPx()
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
                    Color(0xFFFFF7D4).copy(alpha = if (palette.isDark) 0.40f else 0.45f),
                    GOLD_CHAMPAGNE.copy(alpha = 0.12f),
                    Color.Transparent,
                  ),
                startY = 0f,
                endY = height * 0.50f,
              )

            val outerLipStroke = Stroke(width = 2.2.dp.toPx())
            val primaryRimStroke =
              Stroke(width = (if (palette.isDark) 1.45.dp else 1.35.dp).toPx())
            val innerBevelStroke = Stroke(width = 0.75.dp.toPx())
            val waveStroke = Stroke(width = 1.1.dp.toPx())

            // 5. Two pinpoint corner specular glints matching ImportantPrioritiesSectionCard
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
                  strokeWidth = 1.1.dp.toPx(),
                  cap = StrokeCap.Round,
                )
                drawPath(path = wavePath, color = waveFillColor)
                drawPath(path = curveStrokePath, brush = curveStrokeBrush, style = waveStroke)
                drawPath(
                  path = innerBevelPath,
                  brush = innerHighlightBrush,
                  style = innerBevelStroke,
                )
              }

              drawPath(path = cardClipPath, brush = outerChamferBrush, style = outerLipStroke)
              drawPath(path = cardClipPath, brush = primaryRimBrush, style = primaryRimStroke)

              drawGoldPinpointGlint(
                center = primaryGlintCenter,
                radius = 12.dp.toPx(),
                coreColor = glintColorCore,
                intensity = if (palette.isDark) 0.72f else 0.56f,
                crossArmPx = 4.2.dp.toPx(),
              )
              drawGoldPinpointGlint(
                center = secondaryGlintCenter,
                radius = 9.dp.toPx(),
                coreColor = glintColorCore,
                intensity = if (palette.isDark) 0.50f else 0.38f,
                crossArmPx = 3.dp.toPx(),
              )
            }
          }
    ) {
      CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        content()
      }
    }
  }
}

private fun lerpCoord(start: Float, stop: Float, fraction: Float): Float =
  start + (stop - start) * fraction

private fun TaskSortOption.labelRes(): Int =
  when (this) {
    TaskSortOption.SCHEDULE_ASC -> R.string.tasks_sort_schedule
    TaskSortOption.PRIORITY_DESC -> R.string.tasks_sort_priority
    TaskSortOption.NEWEST_FIRST -> R.string.tasks_sort_newest
    TaskSortOption.TITLE_ASC -> R.string.tasks_sort_title
  }
