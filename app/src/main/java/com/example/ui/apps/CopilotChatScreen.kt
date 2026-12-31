package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.CopilotModelChoice
import com.example.ai.CopilotRolePreset
import com.example.core.HapticEngine
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemCoral
import com.example.ui.theme.SystemCyan

data class CopilotChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

@Composable
fun CopilotChatScreen(
    messages: List<CopilotChatMessage>,
    isGenerating: Boolean,
    modelChoice: CopilotModelChoice,
    rolePreset: CopilotRolePreset,
    haptics: HapticEngine,
    onSelectModel: (CopilotModelChoice) -> Unit,
    onSelectRole: (CopilotRolePreset) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    BackHandler(onBack = onClose)

    LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1020), Color(0xFF101B33), Color(0xFF080D18))
                )
            )
            .testTag("copilot_chat_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("copilot_back_btn")) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SystemCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Gemini Copilot",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            text = "${modelChoice.label} · ${rolePreset.label}",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = SystemCyan.copy(alpha = 0.85f)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        haptics.toggleOff(view)
                        onClearChat()
                    },
                    modifier = Modifier.testTag("copilot_clear_btn")
                ) {
                    Icon(
                        Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear conversation",
                        tint = Color.White.copy(alpha = 0.78f)
                    )
                }
            }

            // Model & role selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CopilotModelChoice.entries.forEach { choice ->
                    val active = choice == modelChoice
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(if (active) SystemBlue else Color.White.copy(alpha = 0.12f))
                            .clickable {
                                haptics.tapTick(view)
                                onSelectModel(choice)
                            }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${choice.label} · ${choice.badge}",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                CopilotRolePreset.entries.forEach { preset ->
                    val active = preset == rolePreset
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(if (active) SystemCyan.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f))
                            .clickable {
                                haptics.tapTick(view)
                                onSelectRole(preset)
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.label,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (active) SystemCyan else Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(SystemBlue, SystemCyan))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Ask anything",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 22.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Powered by Firebase AI Logic with Hydrogen & instant Flash-Lite failover.",
                                fontFamily = BodyFontFamily,
                                fontSize = 13.5.sp,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            listOf(
                                "Give me a quick 3-step morning routine",
                                "Explain liquid spring physics simply",
                                "Draft a short reply saying I'm on my way"
                            ).forEach { prompt ->
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 4.dp)
                                        .liquidGlassSurface(
                                            shape = RoundedCornerShape(18.dp),
                                            darkGlass = true,
                                            opacity = 0.24f
                                        )
                                        .clickable {
                                            haptics.springPop(view)
                                            onSendMessage(prompt)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = prompt,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 13.5.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 290.dp)
                                    .then(
                                        if (msg.isUser) {
                                            Modifier
                                                .clip(RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                                                .background(SystemBlue)
                                        } else {
                                            Modifier.liquidGlassSurface(
                                                shape = RoundedCornerShape(22.dp, 22.dp, 22.dp, 6.dp),
                                                darkGlass = true,
                                                opacity = 0.30f,
                                                tintColor = if (msg.isError) Color(0xFF4A1B1D) else Color(0xFF1D2940)
                                            )
                                        }
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = msg.text.ifEmpty { "..." },
                                    fontFamily = BodyFontFamily,
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp,
                                    color = if (msg.isError) SystemCoral else Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .liquidGlassSurface(
                            shape = CircleShape,
                            darkGlass = true,
                            opacity = 0.32f,
                            tintColor = Color(0xFF1D283C)
                        )
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (draft.isEmpty()) {
                        Text(
                            text = "Message Copilot...",
                            fontFamily = BodyFontFamily,
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.52f)
                        )
                    }
                    BasicTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        singleLine = true,
                        cursorBrush = SolidColor(SystemCyan),
                        textStyle = TextStyle(
                            fontFamily = BodyFontFamily,
                            fontSize = 15.sp,
                            color = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("copilot_input")
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (draft.isNotBlank() && !isGenerating) SystemBlue else Color.White.copy(alpha = 0.16f)
                        )
                        .clickable(enabled = draft.isNotBlank() && !isGenerating) {
                            haptics.springPop(view)
                            val text = draft.trim()
                            draft = ""
                            onSendMessage(text)
                        }
                        .testTag("copilot_send_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
