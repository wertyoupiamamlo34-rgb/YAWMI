package com.example.feature.tasks.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.YawmiMetallicDialogSurface
import com.example.ui.components.YawmiMetallicIconBadge
import com.example.ui.theme.GOLD_BASE
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.GOLD_INK
import com.example.ui.theme.LocalYawmiMetallicPalette
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YawmiTimePickerDialog(
  title: String,
  initialTime: LocalTime,
  onConfirm: (LocalTime) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  initialInputMode: Boolean = false,
) {
  val timePickerState =
    rememberTimePickerState(
      initialHour = initialTime.hour,
      initialMinute = initialTime.minute,
      is24Hour = true,
    )
  var useTextInput by rememberSaveable { mutableStateOf(initialInputMode) }

  YawmiMetallicDialogSurface(
    onDismissRequest = onDismiss,
    modifier = modifier.testTag("yawmi_time_picker_dialog"),
  ) {
    val palette = LocalYawmiMetallicPalette.current
    val goldAccentColor = taskEditorGoldAccentColor()
    val goldDividerColor = taskEditorGoldDividerColor()

    val timePickerColors =
      TimePickerDefaults.colors(
        clockDialColor = if (palette.isDark) Color(0xFF14100A) else Color(0xFFFAF5E8),
        clockDialSelectedContentColor = GOLD_INK,
        clockDialUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
        selectorColor = GOLD_BASE,
        containerColor = Color.Transparent,
        periodSelectorBorderColor = GOLD_BASE,
        periodSelectorSelectedContainerColor = GOLD_BASE,
        periodSelectorUnselectedContainerColor =
          if (palette.isDark) Color(0xFF1C160E) else Color(0xFFF3ECE0),
        periodSelectorSelectedContentColor = GOLD_INK,
        periodSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        timeSelectorSelectedContainerColor =
          if (palette.isDark) Color(0xFF3A2D13) else Color(0xFFF4E3B5),
        timeSelectorUnselectedContainerColor =
          if (palette.isDark) Color(0xFF1C160E) else Color(0xFFF2EBDC),
        timeSelectorSelectedContentColor =
          if (palette.isDark) GOLD_CHAMPAGNE else GOLD_INK,
        timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
      )

    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          YawmiMetallicIconBadge(highlighted = true, size = 32.dp) {
            Icon(
              imageVector = Icons.Outlined.Schedule,
              contentDescription = null,
              tint = goldAccentColor,
              modifier = Modifier.size(17.dp),
            )
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
        }
        IconButton(
          onClick = { useTextInput = !useTextInput },
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("yawmi_time_picker_mode_toggle"),
        ) {
          Icon(
            imageVector =
              if (useTextInput) Icons.Outlined.Schedule else Icons.Outlined.Keyboard,
            contentDescription =
              stringResource(
                if (useTextInput) R.string.task_time_picker_switch_to_dial
                else R.string.task_time_picker_switch_to_input
              ),
            tint = goldAccentColor,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = goldDividerColor)
      Spacer(modifier = Modifier.height(14.dp))

      // Keep clock dial geometry and HH:mm numeric fields in natural LTR order even under Arabic RTL.
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        if (useTextInput) {
          TimeInput(
            state = timePickerState,
            colors = timePickerColors,
            modifier = Modifier.testTag("yawmi_time_picker_input"),
          )
        } else {
          TimePicker(
            state = timePickerState,
            colors = timePickerColors,
            modifier = Modifier.testTag("yawmi_time_picker_dial"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TaskEditorGoldFramedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).testTag("yawmi_time_picker_cancel_btn"),
        ) {
          Text(stringResource(R.string.action_cancel))
        }
        TaskEditorGoldButton(
          onClick = {
            onConfirm(LocalTime.of(timePickerState.hour, timePickerState.minute))
          },
          modifier = Modifier.weight(1f).testTag("yawmi_time_picker_confirm_btn"),
        ) {
          Text(stringResource(R.string.action_confirm))
        }
      }
    }
  }
}
