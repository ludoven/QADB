package com.ludoven.adbtool.pages

import adbtool_desktop.composeapp.generated.resources.Res
import adbtool_desktop.composeapp.generated.resources.ic_logo_no_background
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.ludoven.adbtool.QadbTokens
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ludoven.adbtool.ui.icons.CompatIconVectors
import com.ludoven.adbtool.ui.icons.IconParkIcons
import com.ludoven.adbtool.ui.mac.*
import com.ludoven.adbtool.util.tr

// Read the application's active theme on every composition, including live theme changes.
private val agentIsDark: Boolean
    @Composable get() = MaterialTheme.colorScheme.background.luminance() < 0.5f

internal val AgentCanvas: Color
    @Composable get() = if (agentIsDark) Color(0xFF212121) else QadbTokens.bg1
private val AgentInk: Color
    @Composable get() = QadbTokens.textPrimary
private val AgentMuted: Color
    @Composable get() = QadbTokens.textSecondary
private val AgentComposerSurface: Color
    @Composable get() = if (agentIsDark) Color(0xFF2D2D2D) else QadbTokens.bg2
private val AgentBorder: Color
    @Composable get() = if (agentIsDark) Color(0xFF484848) else QadbTokens.border
private val AgentDeviceSurface: Color
    @Composable get() = if (agentIsDark) Color(0xFF282828) else QadbTokens.bg3
private val AgentDisabledSurface: Color
    @Composable get() = if (agentIsDark) Color(0xFF595959) else QadbTokens.bg3

@Composable
internal fun AgentWorkspaceHeader(onHistory: () -> Unit, onNewTask: () -> Unit, onPreview: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        WorkspaceIcon(IconParkIcons.Time, tr("agent_workspace.task_history"), onHistory)
        WorkspaceIcon(CompatIconVectors.Add, tr("agent_workspace.new_task"), onNewTask)
        Spacer(Modifier.weight(1f))
        Surface(onClick = onPreview, shape = RoundedCornerShape(8.dp), color = AgentCanvas,
            border = BorderStroke(1.dp, AgentBorder)) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Icon(IconParkIcons.Phone, null, tint = AgentMuted, modifier = Modifier.size(15.dp))
                Text(tr("agent_workspace.device_screen"), color = AgentInk, fontSize = 14.sp)
            }
        }
    }
}

@Composable
internal fun AgentWorkspaceWelcome(onPrompt: (String) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(Modifier.offset(y = 22.dp).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(Res.drawable.ic_logo_no_background), null, Modifier.size(64.dp),
                colorFilter = ColorFilter.tint(AgentInk))
            Spacer(Modifier.height(24.dp))
            Text(tr("agent_workspace.what_would_you_like_your_device_to"),
                color = AgentInk, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(28.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WelcomeSuggestion(IconParkIcons.Phone, tr("agent_workspace.inspect_current_screen")) {
                    onPrompt(tr("agent_workspace.capture_and_inspect_the_current_screen_s"))
                }
                WelcomeSuggestion(IconParkIcons.Setting, tr("agent_workspace.open_system_settings")) {
                    onPrompt(tr("agent_workspace.open_android_system_settings"))
                }
            }
        }
    }
}

@Composable
private fun WelcomeSuggestion(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = AgentCanvas, shape = RoundedCornerShape(8.dp)) {
        Row(Modifier.width(216.dp).padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, null, tint = AgentMuted, modifier = Modifier.size(20.dp))
            Text(label, color = AgentMuted, fontSize = 16.sp)
        }
    }
}

@Composable
internal fun AgentWorkspaceComposer(
    prompt: String, onPromptChange: (String) -> Unit, connected: Boolean, deviceLabel: String,
    modelLabel: String, canSend: Boolean, running: Boolean, setupRequired: Boolean,
    onSend: () -> Unit, onCancel: () -> Unit, onDevices: () -> Unit, onModel: () -> Unit,
    onNewTask: () -> Unit, onHistory: () -> Unit, onSettings: () -> Unit, onInspect: () -> Unit
) {
    var value by remember { mutableStateOf(TextFieldValue(prompt)) }
    var menu by remember { mutableStateOf(false) }
    LaunchedEffect(prompt) {
        if (value.text != prompt) value = TextFieldValue(prompt, TextRange(prompt.length))
    }
    Column(Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 16.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
            Surface(onClick = onDevices, color = AgentDeviceSurface, shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, AgentBorder)) {
                Row(Modifier.padding(horizontal = 8.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(IconParkIcons.Phone, null, tint = AgentMuted, modifier = Modifier.size(13.dp))
                    Box(Modifier.size(6.dp).background(if (connected) QadbTokens.success else QadbTokens.warning, CircleShape))
                    Text(deviceLabel, color = AgentMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(6.dp))
            Surface(color = AgentComposerSurface, shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AgentBorder)) {
                Column(Modifier.padding(14.dp)) {
                    BasicTextField(value = value, onValueChange = { value = it; onPromptChange(it.text) },
                        textStyle = TextStyle(color = AgentInk, fontSize = 14.sp, lineHeight = 22.sp),
                        cursorBrush = SolidColor(AgentInk), maxLines = 8,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp, max = 160.dp)
                            .semantics { contentDescription = tr("agent_workspace.device_task") }
                            .onPreviewKeyEvent { event ->
                                if (shouldSubmitAgentComposerOnEnter(event.type == KeyEventType.KeyDown,
                                        event.key == Key.Enter, event.isShiftPressed, value.composition != null)) {
                                    if (canSend || (setupRequired && prompt.isNotBlank())) onSend()
                                    true
                                } else false
                            },
                        decorationBox = { field ->
                            Box { if (value.text.isEmpty()) Text(tr("agent_workspace.describe_a_device_task"),
                                color = AgentMuted, fontSize = 14.sp); field() }
                        })
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            WorkspaceIcon(CompatIconVectors.Add, tr("agent_workspace.more_task_actions"), { menu = true })
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                listOf(tr("agent_workspace.new_task") to onNewTask,
                                    tr("agent_workspace.task_history") to onHistory,
                                    tr("agent_workspace.agent_settings_and_permissions") to onSettings).forEach { (label, action) ->
                                    DropdownMenuItem(text = { Text(label) }, onClick = { menu = false; action() })
                                }
                            }
                        }
                        WorkspaceIcon(IconParkIcons.Camera, tr("agent_workspace.inspect_current_screen"), onInspect)
                        Spacer(Modifier.weight(1f))
                        Surface(onClick = onModel, color = Color.Transparent, shape = RoundedCornerShape(6.dp)) {
                            Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(modelLabel, color = AgentMuted, fontSize = 14.sp, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 180.dp))
                                Icon(IconParkIcons.ArrowDown, null, tint = AgentMuted, modifier = Modifier.size(13.dp))
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(onClick = if (running) onCancel else onSend,
                            enabled = running || canSend || (setupRequired && prompt.isNotBlank()),
                            color = if (running || canSend || (setupRequired && prompt.isNotBlank())) AgentInk else AgentDisabledSurface,
                            shape = CircleShape,
                            modifier = Modifier.size(34.dp).semantics {
                                contentDescription = if (running) tr("agent_workspace.stop_task") else tr("agent_workspace.send_task")
                            }) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(if (running) IconParkIcons.Close else CompatIconVectors.ArrowUpward,
                                    null, tint = AgentCanvas, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.Transparent, shape = RoundedCornerShape(7.dp),
        modifier = Modifier.size(34.dp).semantics { contentDescription = label }) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = AgentMuted, modifier = Modifier.size(19.dp)) }
    }
}
