package com.bilicache.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IncrementalCommentUpdateDialog(
    initialLimit: Int,
    onDismissRequest: () -> Unit,
    onConfirm: (targetMainCommentLimit: Int) -> Unit
) {
    var selectedLimit by remember(initialLimit) { mutableStateOf(initialLimit.coerceAtLeast(0)) }
    val initialCustomMode = remember(initialLimit) {
        initialLimit !in MAIN_COMMENT_LIMIT_PRESET_VALUES
    }
    var isCustomMode by remember(initialLimit) { mutableStateOf(initialCustomMode) }
    var customText by remember(initialLimit) {
        mutableStateOf(if (initialCustomMode && initialLimit > 0) initialLimit.toString() else "")
    }

    val customLimit = parseCustomCommentLimit(customText)
    val selectedTarget = if (isCustomMode) customLimit else selectedLimit

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("增量更新评论区") },
        text = {
            Column {
                Text(
                    "设置本次更新要抓取到的主评论上限（不含楼中楼）。已有评论会保留；上限调高后会继续补抓此前未缓存的评论。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                MainCommentLimitSelector(
                    selectedLimit = selectedLimit,
                    isCustomMode = isCustomMode,
                    customText = customText,
                    onSelectPreset = { limit ->
                        selectedLimit = limit
                        isCustomMode = false
                    },
                    onSelectCustom = { isCustomMode = true },
                    onCustomTextChange = { text ->
                        customText = text
                        parseCustomCommentLimit(text)?.let { selectedLimit = it }
                    },
                    helperTextWhenEmpty = "请输入大于 0 的整数；选择「全部抓取」可取消上限",
                    errorTextWhenInvalid = "请输入大于 0 的整数，或选择「全部抓取」",
                    chipFontSizeSp = 11f
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selectedTarget?.let(onConfirm) },
                enabled = selectedTarget != null
            ) {
                Text("开始更新")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) { Text("取消") }
        }
    )
}
