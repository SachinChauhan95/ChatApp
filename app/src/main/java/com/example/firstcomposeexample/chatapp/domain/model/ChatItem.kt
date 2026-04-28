package com.example.firstcomposeexample.chatapp.domain.model

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import com.example.firstcomposeexample.chatapp.data.local.ChatEntity

@Composable
fun ChatItem(
    modifier: Modifier = Modifier,
    chat: ChatEntity,
    isSelected: Boolean, // ✅ NEW
    onClick: () -> Unit,
    onDelete: (ChatEntity) -> Unit,
    onPin: () -> Unit,
    onLongClick: () -> Unit,
    onRename: (ChatEntity) -> Unit
) {

    // 🔥 Menu state
    var showMenu by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete(chat)   // ✅ trigger delete + snackbar
                true
            } else false
        }
    )

    // 🔥 CRITICAL FIX: Reset when item comes back (UNDO)
    LaunchedEffect(chat.id) {
        dismissState.snapTo(SwipeToDismissBoxValue.Settled)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cardColor by animateColorAsState(
        targetValue = when {
            dismissState.targetValue == SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(durationMillis = 220),
        label = "chatItemCardColor"
    )

    val titleColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 220),
        label = "chatItemTitleColor"
    )

    val pinTint by animateColorAsState(
        targetValue = if (chat.isPinned) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 220),
        label = "chatItemPinTint"
    )

    val deleteBackgroundColor by animateColorAsState(
        targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
            MaterialTheme.colorScheme.error
        } else {
            Color.LightGray
        },
        animationSpec = tween(durationMillis = 180),
        label = "chatItemDeleteBackground"
    )

    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.82f),
        label = "chatItemScale"
    )

    val cardElevation by animateDpAsState(
        targetValue = if (isSelected || isPressed) 6.dp else 2.dp,
        animationSpec = tween(durationMillis = 220),
        label = "chatItemElevation"
    )

    val deleteIconScale by animateFloatAsState(
        targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) 1.15f else 1f,
        animationSpec = tween(durationMillis = 180),
        label = "chatItemDeleteIconScale"
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {

            // 🔴 Delete background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(deleteBackgroundColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.graphicsLayer {
                        scaleX = deleteIconScale
                        scaleY = deleteIconScale
                    }
                )
            }
        },
        content = {
            Card(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                    },
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            onClick = onClick,
                            onLongClick = onLongClick
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                )  {

                    Column(modifier = Modifier.weight(1f)) {

                        Text(
                            text = chat.title,
                            color = titleColor,
                            style = MaterialTheme.typography.titleMedium
                        )

                        AnimatedVisibility(
                            visible = chat.isPinned,
                            enter = fadeIn(animationSpec = tween(180)) + expandVertically(animationSpec = tween(220)),
                            exit = fadeOut(animationSpec = tween(140)) + shrinkVertically(animationSpec = tween(180))
                        ) {
                            Text(
                                text = "Pinned",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    // ✅ Show selection check icon
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = scaleIn(animationSpec = spring(dampingRatio = 0.72f, stiffness = 650f)) + fadeIn(animationSpec = tween(150)),
                        exit = scaleOut(animationSpec = tween(120)) + fadeOut(animationSpec = tween(120))
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(22.dp)
                        )
                    }

                    // 📌 Pin button
                    IconButton(onClick = onPin) {
                        Icon(
                            imageVector = if (chat.isPinned)
                                Icons.Default.Star
                            else
                                Icons.Default.StarBorder,
                            contentDescription = "Pin",
                            tint = pinTint
                        )
                    }

                    // ⋮ 3-dot menu button
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "Menu"
                        )
                    }

                    // 🔽 Dropdown Menu
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {

                        DropdownMenuItem(
                            text = { Text("Rename") },
                            onClick = {
                                showMenu = false
                                onRename(chat)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(if (chat.isPinned) "Unpin" else "Pin") },
                            onClick = {
                                showMenu = false
                                onPin()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = {
                                showMenu = false
                                onDelete(chat)
                            }
                        )
                    }
                }
            }
        }
    )
}