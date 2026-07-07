package com.dark.tool_neuron.ui.screens.home_screen

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.dark.tool_neuron.R
import com.dark.tool_neuron.model.ChatMessage
import com.dark.tool_neuron.model.ui.ActionIcon
import com.dark.tool_neuron.model.ui.ActionItem
import com.dark.tool_neuron.ui.components.MultiActionButton
import com.dark.tool_neuron.ui.icons.TnIcons
import com.dark.tool_neuron.util.SecureClipboard
import kotlinx.coroutines.delay

private const val ROLE_ASSISTANT = "assistant"
private const val COPY_FLASH_DURATION_MS = 1500L

@Composable
fun MessageActions(
    message: ChatMessage,
    canRegenerate: Boolean,
    canDelete: Boolean,
    canEdit: Boolean,
    canFork: Boolean,
    onRegenerate: () -> Unit,
    onDelete: (String) -> Unit,
    onEdit: () -> Unit,
    onFork: (String) -> Unit,
    isSpeaking: Boolean = false,
    isSpeakLoading: Boolean = false,
    canSpeak: Boolean = false,
    onSpeakToggle: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var copied by remember(message.id) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(COPY_FLASH_DURATION_MS)
            copied = false
        }
    }

    val copyDesc = stringResource(R.string.copy)
    val loadingVoiceDesc = stringResource(R.string.loading_voice)
    val stopSpeakingDesc = stringResource(R.string.stop_speaking)
    val speakDesc = stringResource(R.string.speak)
    val editDesc = stringResource(R.string.edit_message)
    val regenerateDesc = stringResource(R.string.regenerate)
    val forkDesc = stringResource(R.string.fork_new_chat)
    val deleteDesc = stringResource(R.string.delete)
    val copiedToast = stringResource(R.string.copied)

    val actions = buildList {
        add(
            ActionItem(
                icon = ActionIcon.Vector(if (copied) TnIcons.CircleCheck else TnIcons.Copy),
                onClick = {
                    copyToClipboard(context, message.content, copiedToast)
                    copied = true
                },
                contentDescription = copyDesc,
            )
        )
        if (message.role == ROLE_ASSISTANT && canSpeak && message.content.isNotBlank()) {
            val active = isSpeaking || isSpeakLoading
            add(
                ActionItem(
                    icon = ActionIcon.Vector(if (active) TnIcons.PlayerStop else TnIcons.Volume),
                    onClick = onSpeakToggle,
                    contentDescription = when {
                        isSpeakLoading -> loadingVoiceDesc
                        isSpeaking -> stopSpeakingDesc
                        else -> speakDesc
                    },
                    isLoading = isSpeakLoading,
                )
            )
        }
        if (canEdit) {
            add(
                ActionItem(
                    icon = ActionIcon.Vector(TnIcons.Edit),
                    onClick = onEdit,
                    contentDescription = editDesc,
                )
            )
        }
        if (message.role == ROLE_ASSISTANT && canRegenerate) {
            add(
                ActionItem(
                    icon = ActionIcon.Vector(TnIcons.Refresh),
                    onClick = onRegenerate,
                    contentDescription = regenerateDesc,
                )
            )
        }
        if (canFork) {
            add(
                ActionItem(
                    icon = ActionIcon.Vector(TnIcons.Fork),
                    onClick = { onFork(message.id) },
                    contentDescription = forkDesc,
                )
            )
        }
        if (canDelete) {
            add(
                ActionItem(
                    icon = ActionIcon.Vector(TnIcons.Trash),
                    onClick = { onDelete(message.id) },
                    contentDescription = deleteDesc,
                )
            )
        }
    }

    MultiActionButton(actions = actions, modifier = modifier)
}

private fun copyToClipboard(context: Context, text: String, toastText: String) {
    SecureClipboard.copy(context, "message", text)
    Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
}
