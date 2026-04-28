package com.example.firstcomposeexample.chatapp.presentation.ui

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstcomposeexample.chatapp.presentation.viewmodel.ChatViewModel
import com.example.firstcomposeexample.chatapp.domain.model.ChatMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val messages by viewModel.messages.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val streamingMessage by viewModel.streamingMessage.collectAsState()
    val isStreaming by viewModel.isStreaming.collectAsState()

    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Scroll to bottom when messages list size changes OR when streaming text grows
    LaunchedEffect(messages.size, streamingMessage) {
        if (messages.isNotEmpty() || streamingMessage != null) {
            val totalItems = messages.size + (if (streamingMessage != null) 1 else 0)
            if (totalItems > 0) {
                listState.animateScrollToItem(totalItems - 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text("Sachin AI Agent", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            )
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(
                items = messages,
                // FIXED: Use a stable key that doesn't depend on text content
                key = { index, message -> "msg-${message.role}-$index" }
            ) { _, message ->
                ChatBubble(message = message)
            }

            // Streaming Bubble: Shown while AI is generating
            streamingMessage?.let { text ->
                item(key = "streaming-bubble") {
                    ChatBubble(message = ChatMessage(role = "model", text = text))
                }
            }

            item(key = "typing-indicator") {
                AnimatedVisibility(
                    visible = loading && streamingMessage == null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut()
                ) {
                    TypingBubble()
                }
            }
            
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type a message...") },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4,
                    enabled = !isStreaming
                )

                Spacer(modifier = Modifier.width(8.dp))

                if (isStreaming) {
                    // Show STOP button during streaming
                    IconButton(
                        onClick = { viewModel.cancelStreaming() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Stop",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    // Show SEND button when not streaming
                    IconButton(
                        onClick = { if (input.isNotBlank()) { viewModel.sendMessage(input); input = "" } }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == "user"
    
    // FIXED: Only reset animation when the SENDER changes, not the TEXT.
    // This stops the bubble from hiding during real-time streaming updates.
    var visible by remember(message.role) { mutableStateOf(false) }

    LaunchedEffect(message.role) {
        visible = true
    }

    val bubbleColor by animateColorAsState(
        targetValue = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        label = "color"
    )

    val textColor by animateColorAsState(
        targetValue = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "text"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.95f),
        exit = fadeOut()
    ) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp, topEnd = 16.dp, 
                    bottomStart = if (isUser) 16.dp else 4.dp, 
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                color = bubbleColor,
                tonalElevation = 2.dp
            ) {
                Text(
                    text = message.text,
                    color = textColor,
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .widthIn(max = 280.dp)
                )
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    val transition = rememberInfiniteTransition(label = "typing")
    val alpha by transition.animateFloat(
        initialValue = 0.4f, targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(800), repeatMode = RepeatMode.Reverse),
        label = "alpha"
    )

    Row(modifier = Modifier.fillMaxWidth(), Arrangement.Start) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.alpha(alpha)
        ) {
            Text("Sachin is typing...", modifier = Modifier.padding(12.dp), fontSize = 14.sp)
        }
    }
}
