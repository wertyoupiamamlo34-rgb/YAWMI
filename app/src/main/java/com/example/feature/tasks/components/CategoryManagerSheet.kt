package com.example.feature.tasks.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.ProvideYawmiLocale
import com.example.core.preferences.AppLanguage
import com.example.data.local.entity.CategoryEntity
import com.example.domain.category.CategoryDomainResult
import com.example.domain.category.CategoryInput
import com.example.domain.category.CategoryUseCases
import com.example.ui.components.YawmiMetallicIconBadge
import com.example.ui.components.YawmiMetallicSheetDragHandle
import com.example.ui.components.YawmiOpaqueCardTier
import com.example.ui.components.accessibleInkOn
import com.example.ui.components.yawmiScreenBackground
import com.example.ui.theme.GOLD_BASE
import com.example.ui.theme.GOLD_CHAMPAGNE
import com.example.ui.theme.LIGHT_GOLD_TEXT
import com.example.ui.theme.LocalYawmiMetallicPalette
import com.example.ui.theme.LocalYawmiSemanticColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagerSheet(
  categories: List<CategoryEntity>,
  categoryUseCases: CategoryUseCases,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val currentLanguage =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) AppLanguage.ARABIC
    else AppLanguage.ENGLISH
  val palette = LocalYawmiMetallicPalette.current
  val sheetBackgroundColor =
    if (palette.isDark) Color(0xFF0D0B08) else MaterialTheme.colorScheme.background

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = sheetBackgroundColor,
    contentColor = MaterialTheme.colorScheme.onBackground,
    dragHandle = null,
    modifier = modifier.testTag("category_manager_sheet"),
  ) {
    ProvideYawmiLocale(language = currentLanguage) {
      CategoryManagerSheetContent(
        categories = categories,
        categoryUseCases = categoryUseCases,
        onDismiss = onDismiss,
      )
    }
  }
}

@Composable
private fun CategoryManagerSheetContent(
  categories: List<CategoryEntity>,
  categoryUseCases: CategoryUseCases,
  onDismiss: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val semantic = LocalYawmiSemanticColors.current
  val palette = LocalYawmiMetallicPalette.current
  val goldAccentColor = taskEditorGoldAccentColor()
  val sectionLabelColor = taskEditorSecondaryLabelColor()
  val textFieldColors = taskEditorGoldTextFieldColors()

  var editingCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
  var nameInput by rememberSaveable { mutableStateOf("") }
  var selectedColorToken by rememberSaveable { mutableStateOf(CategoryTokens.COLOR_TOKENS.first()) }
  var selectedIconName by rememberSaveable { mutableStateOf(CategoryTokens.ICON_TOKENS.first()) }
  var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
  var isSaving by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxWidth().yawmiScreenBackground()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      YawmiMetallicSheetDragHandle()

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
          YawmiMetallicIconBadge(highlighted = true, size = 34.dp) {
            Icon(
              imageVector = Icons.Outlined.Category,
              contentDescription = null,
              tint = goldAccentColor,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = stringResource(R.string.category_manager_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        TextButton(
          onClick = onDismiss,
          colors = ButtonDefaults.textButtonColors(contentColor = goldAccentColor),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("category_close_btn"),
        ) {
          Text(
            text = stringResource(R.string.action_close),
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      val formCardShape = MaterialTheme.shapes.large
      Surface(
        shape = formCardShape,
        color = Color.Transparent,
        border = null,
        modifier =
          Modifier.fillMaxWidth()
            .taskEditorGoldFrame(
              cornerRadius = 16.dp,
              shape = formCardShape,
              useOpaqueSurface = true,
              tier = YawmiOpaqueCardTier.PROMINENT,
              showWave = true,
              showCornerGlint = true,
              showSecondaryGlint = true,
            ),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedTextField(
            value = nameInput,
            onValueChange = {
              nameInput = it
              errorMessage = null
            },
            label = { Text(stringResource(R.string.category_name_label)) },
            placeholder = { Text(stringResource(R.string.category_name_hint)) },
            singleLine = true,
            isError = errorMessage != null,
            supportingText =
              errorMessage?.let { msg ->
                { Text(msg, modifier = Modifier.testTag("category_name_error")) }
              },
            shape = MaterialTheme.shapes.medium,
            colors = textFieldColors,
            modifier = Modifier.fillMaxWidth().testTag("category_name_input"),
          )

          Text(
            text = stringResource(R.string.category_color_label),
            style = MaterialTheme.typography.labelLarge,
            color = sectionLabelColor,
          )

          val swatchTrayShape = MaterialTheme.shapes.medium
          Surface(
            shape = swatchTrayShape,
            color = Color.Transparent,
            border = null,
            modifier =
              Modifier.fillMaxWidth()
                .taskEditorGoldFrame(
                  cornerRadius = 12.dp,
                  shape = swatchTrayShape,
                  useOpaqueSurface = true,
                  tier = YawmiOpaqueCardTier.STANDARD,
                  showCornerGlint = false,
                ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CategoryTokens.COLOR_TOKENS.forEach { token ->
                val swatchColor = CategoryTokens.resolveColor(token)
                val selected = selectedColorToken == token
                val ringColor =
                  when {
                    selected && palette.isDark -> GOLD_CHAMPAGNE
                    selected -> LIGHT_GOLD_TEXT
                    else -> semantic.borderSubtle
                  }
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(48.dp)
                      .clip(CircleShape)
                      .clickable { selectedColorToken = token }
                      .testTag("category_color_$token"),
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                      Modifier.size(34.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                          width = if (selected) 2.5.dp else 1.dp,
                          color = ringColor,
                          shape = CircleShape,
                        ),
                  ) {
                    if (selected) {
                      Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = token,
                        tint = accessibleInkOn(swatchColor),
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (editingCategoryId != null) {
              TaskEditorGoldFramedButton(
                onClick = {
                  editingCategoryId = null
                  nameInput = ""
                  errorMessage = null
                },
                modifier = Modifier.testTag("category_cancel_edit_btn"),
              ) {
                Text(stringResource(R.string.action_cancel))
              }
            }
            TaskEditorGoldButton(
              enabled = !isSaving,
              onClick = {
                isSaving = true
                scope.launch {
                  val result =
                    try {
                      val input =
                        CategoryInput(
                          name = nameInput,
                          colorToken = selectedColorToken,
                          iconName = selectedIconName,
                          sortOrder = categories.size,
                        )
                      val currentId = editingCategoryId
                      if (currentId == null) {
                        categoryUseCases.createCategory(input)
                      } else {
                        categoryUseCases.updateCategory(currentId, input)
                      }
                    } finally {
                      isSaving = false
                    }
                  when (result) {
                    is CategoryDomainResult.Success -> {
                      editingCategoryId = null
                      nameInput = ""
                      errorMessage = null
                    }
                    is CategoryDomainResult.Failure -> {
                      errorMessage = result.error.toLocalizedMessage(context)
                    }
                  }
                }
              },
              modifier = Modifier.weight(1f).testTag("category_save_btn"),
            ) {
              Text(
                text =
                  if (editingCategoryId == null) stringResource(R.string.action_add)
                  else stringResource(R.string.category_save_edit)
              )
            }
          }
        }
      }

      if (categories.isEmpty()) {
        val emptyShape = MaterialTheme.shapes.medium
        Surface(
          shape = emptyShape,
          color = Color.Transparent,
          border = null,
          modifier =
            Modifier.fillMaxWidth()
              .taskEditorGoldFrame(
                cornerRadius = 14.dp,
                shape = emptyShape,
                useOpaqueSurface = true,
                tier = YawmiOpaqueCardTier.STANDARD,
                showCornerGlint = false,
              ),
        ) {
          Text(
            text = stringResource(R.string.category_empty_state),
            style = MaterialTheme.typography.bodyMedium,
            color = sectionLabelColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).testTag("category_empty_text"),
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(220.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(categories, key = { it.id }) { cat ->
            val catColor = CategoryTokens.resolveColor(cat.colorToken)
            val itemShape = MaterialTheme.shapes.medium
            Surface(
              color = Color.Transparent,
              border = null,
              shape = itemShape,
              modifier =
                Modifier.fillMaxWidth()
                  .taskEditorGoldFrame(
                    cornerRadius = 12.dp,
                    shape = itemShape,
                    useOpaqueSurface = true,
                    tier = YawmiOpaqueCardTier.STANDARD,
                    showCornerGlint = true,
                  ),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(30.dp)
                      .clip(CircleShape)
                      .background(
                        if (palette.isDark) Color(0xFF231D12) else Color(0xFFF6EFE0)
                      )
                      .border(
                        width = 0.9.dp,
                        color = GOLD_BASE.copy(alpha = if (palette.isDark) 0.45f else 0.35f),
                        shape = CircleShape,
                      ),
                ) {
                  Icon(
                    imageVector = CategoryTokens.resolveIcon(cat.iconName),
                    contentDescription = null,
                    tint = catColor,
                    modifier = Modifier.size(16.dp),
                  )
                }
                Box(
                  modifier = Modifier.size(10.dp).clip(CircleShape).background(catColor)
                )
                Text(
                  text = cat.name,
                  style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = {
                    editingCategoryId = cat.id
                    nameInput = cat.name
                    selectedColorToken = cat.colorToken
                    selectedIconName = cat.iconName
                    errorMessage = null
                  },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("category_edit_${cat.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.action_edit),
                    tint = goldAccentColor,
                  )
                }
                IconButton(
                  onClick = {
                    scope.launch {
                      if (editingCategoryId == cat.id) {
                        editingCategoryId = null
                        nameInput = ""
                      }
                      categoryUseCases.deleteCategory(cat.id)
                    }
                  },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("category_delete_${cat.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error,
                  )
                }
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
    }
  }
}
