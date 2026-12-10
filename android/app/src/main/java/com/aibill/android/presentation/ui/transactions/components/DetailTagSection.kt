package com.aibill.android.presentation.ui.transactions.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.aibill.android.presentation.components.TagEditor

/**
 * 详情页标签编辑区。**保留逗号分隔字符串接口**，与 VM 当前契约兼容；
 * 内部直接复用全 App 唯一的 [TagEditor]（AppChip 视觉），不再自带第二套 chip。
 */
@Composable
fun DetailTagSection(
    tagsText: String,
    onTagsChanged: (String) -> Unit,
    availableTags: List<String> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val tags = remember(tagsText) {
        tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
    TagEditor(
        tags = tags,
        availableTags = availableTags,
        onTagsChanged = { onTagsChanged(it.joinToString(", ")) },
        modifier = modifier,
        // 外层 DetailFieldBlockInline 已带「标签」标题，这里不重复。
        label = "",
    )
}
