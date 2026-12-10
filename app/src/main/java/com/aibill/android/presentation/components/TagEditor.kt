package com.aibill.android.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.aibill.android.presentation.theme.Tokens

/**
 * 统一标签编辑器。全 App 唯一实现：ManualRecord / Detail / TransactionEditDialog 都复用它。
 *
 * 视觉走共享 [AppChip]（32dp、Tokens.Radius.sm、主色选中态），不再用裸 M3 InputChip/SuggestionChip，
 * 与筛选/分类 chip 同一套语言。
 *
 * 行为：
 * - 已选标签（AppChip 选中态 + 前置 ×，点击移除）
 * - 输入框（回车/Done 提交）
 * - 建议列表（AppChip 未选中态，点击添加）
 *
 * @param label 区块标题；传 "" 可隐藏（调用方已自带标题时用）。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagEditor(
    tags: List<String>,
    availableTags: List<String>,
    onTagsChanged: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "标签",
    placeholder: String = "添加标签",
    maxSuggestions: Int = 5,
) {
    var input by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val suggestions = remember(input, availableTags, tags) {
        if (input.isBlank()) {
            availableTags.filter { it !in tags }.take(maxSuggestions)
        } else {
            availableTags
                .filter { it.contains(input, ignoreCase = true) && it !in tags }
                .take(maxSuggestions)
        }
    }

    fun commitInput() {
        val trimmed = input.trim()
        if (trimmed.isNotBlank() && trimmed !in tags) {
            onTagsChanged(tags + trimmed)
        }
        input = ""
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Tokens.Spacing.xs))
        }

        // 已选标签 + 输入框
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Tokens.Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Tokens.Spacing.xs),
        ) {
            tags.forEach { tag ->
                AppChip(
                    text = tag,
                    selected = true,
                    onClick = { onTagsChanged(tags - tag) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "移除",
                            modifier = Modifier.size(Tokens.IconSize.xs),
                        )
                    },
                )
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .heightIn(min = Tokens.TouchTarget.small),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(Tokens.Radius.sm),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done,
                    capitalization = KeyboardCapitalization.None,
                ),
                keyboardActions = KeyboardActions(onDone = { commitInput() }),
            )
        }

        // 建议
        if (suggestions.isNotEmpty()) {
            Spacer(Modifier.height(Tokens.Spacing.xs))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Tokens.Spacing.xs),
                verticalArrangement = Arrangement.spacedBy(Tokens.Spacing.xs),
            ) {
                suggestions.forEach { suggestion ->
                    AppChip(
                        text = suggestion,
                        selected = false,
                        onClick = {
                            if (suggestion !in tags) {
                                onTagsChanged(tags + suggestion)
                            }
                            input = ""
                        },
                    )
                }
            }
        }
    }
}