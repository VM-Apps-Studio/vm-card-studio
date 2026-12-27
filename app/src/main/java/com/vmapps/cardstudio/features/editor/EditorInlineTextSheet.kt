package com.vmapps.cardstudio.features.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.design.VmBottomSheet
import com.vmapps.cardstudio.core.design.VmCompactFieldValue
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmPrimaryButton
import com.vmapps.cardstudio.core.design.VmTokens
import kotlinx.coroutines.delay

@Composable
fun EditorInlineTextSheet(
    element: CardElement,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember(element.id, element.text) {
        mutableStateOf(
            TextFieldValue(
                text = element.text,
                selection = TextRange(element.text.length)
            )
        )
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(element.id) {
        delay(VmTokens.Motion.fastMs.toLong())
        runCatching { focusRequester.requestFocus() }
        draft = draft.copy(selection = TextRange(draft.text.length))
    }

    VmBottomSheet(
        title = stringResource(R.string.editor_inline_text_title),
        subtitle = element.name,
        onDismissRequest = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VmGhostButton(stringResource(R.string.action_cancel), onDismiss)
                VmPrimaryButton(
                    text = stringResource(R.string.action_done),
                    onClick = { onSave(draft.text) }
                )
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)) {
            Text(
                text = stringResource(R.string.editor_inline_text_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            VmCompactFieldValue(
                value = draft,
                onValueChange = { draft = it },
                placeholder = element.name,
                modifier = Modifier.focusRequester(focusRequester)
            )
        }
    }
}
