package com.example.firstcomposeexample.chatapp.presentation.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.firstcomposeexample.R
import com.example.agentdemo.ui.theme.AgentDemoTheme // Import your project's theme

@Composable
fun ProfileScreen(onStartChat: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF1A1C1E) // Force dark background for the whole screen
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))
            
            Text(
                text = "Welcome!\nJust to talk with Sachin Agent",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFD7C4A5),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AnimatedProfileUI()
            }

            Button(
                onClick = onStartChat,
                modifier = Modifier.padding(bottom = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD7C4A5))
            ) {
                Text("Start Chatting", color = Color.Black)
            }
        }
    }
}

@Composable
fun AnimatedProfileUI() {
    val infiniteTransition = rememberInfiniteTransition(label = "profileTransition")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(contentAlignment = Alignment.BottomCenter) {
        Canvas(
            modifier = Modifier
                .size(400.dp)
                .offset(y = 150.dp)
        ) {
            val strokeWidth = 4.dp.toPx()
            
            drawArc(
                color = Color(0xFFD7C4A5).copy(alpha = alpha),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                style = Stroke(width = strokeWidth),
                size = size.copy(width = size.width * 0.8f * scale, height = size.height * 0.4f * scale),
                topLeft = center.copy(x = center.x - (size.width * 0.4f * scale), y = center.y - (size.height * 0.2f * scale))
            )

            drawArc(
                color = Color(0xFFD7C4A5).copy(alpha = alpha * 0.5f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                style = Stroke(width = strokeWidth / 2),
                size = size.copy(width = size.width * 0.9f * scale, height = size.height * 0.5f * scale),
                topLeft = center.copy(x = center.x - (size.width * 0.45f * scale), y = center.y - (size.height * 0.25f * scale))
            )
        }

        Box(
            modifier = Modifier
                .size(320.dp)
                .clip(CircleShape)
                .border(4.dp, Color(0xFFD7C4A5), CircleShape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.profile),
                contentDescription = "Profile Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    AgentDemoTheme(darkTheme = true) { // Using the identified theme
        ProfileScreen(onStartChat = {})
    }
}
