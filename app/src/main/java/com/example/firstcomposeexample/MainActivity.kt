package com.example.firstcomposeexample

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firstcomposeexample.chatapp.presentation.ui.ChatActivity
import com.example.firstcomposeexample.datamodel.AITextSumrizeViewModel
import com.example.firstcomposeexample.modellayer.UserListScreen
import com.example.firstcomposeexample.swipecardsapp.SwipeCardActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    @SuppressLint("CoroutineCreationDuringComposition")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MainScreen()

            val nameFlow = MutableStateFlow("Sachin")
            val ageFlow = MutableStateFlow(253)

            lifecycleScope.launch {
                nameFlow
                    .combine(ageFlow) { name, age ->
                        "$name is $age years old"
                    }
                    .collect {
                        println(it)
                    }
            }


        }
    }
}

@Composable
fun MainScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ChatScreen()
        Spacer(modifier = Modifier.height(20.dp))
        LazyColumnExample()
        Spacer(modifier = Modifier.height(20.dp))
        CoroutineAppNavigation()
        Spacer(modifier = Modifier.height(20.dp))
        CoroutineDay1Screen()
        AITextSumrizeScreen()
        Spacer(modifier = Modifier.height(20.dp))
        CounterScreenFlow()
    }
}

@Composable
fun CoroutineDay1Screen() {

    var text by remember { mutableStateOf("Click button") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {

        Text(text)

        Spacer(modifier = Modifier.height(20.dp))
        val context = LocalContext.current
        Button(onClick = {
            scope.launch {
                text = "Loading..."
                delay(2000)
                text = "Finished after 2 sec"

                val intent = Intent(context, SwipeCardActivity::class.java)
                context.startActivity(intent)
            }
        }) {
            Text("Swipe Card Demo")
        }
    }
}

@Composable
fun CoroutineAppNavigation() {

    var text by remember { mutableStateOf("Idle") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)){
        Text(text)

        Button(onClick = {
            scope.launch {
                text = "Loading..."

                val result = withContext(Dispatchers.IO) {
                    delay(3000)
                    "Data from IO Thread"
                }

                text = result

            }
        }) {
            Text("Fetch Data From IO Thread and then navigate")
        }

        if(text.toString().equals("Data from IO Thread")){
            val context = LocalContext.current
            val intent = Intent(context, HomeActivity::class.java)
            context.startActivity(intent)
        }
    }
}

@Composable
fun ChatScreen() {
    val context = LocalContext.current
    Column(modifier = Modifier.padding(16.dp)) {
        Button(
            onClick = {
                val intent = Intent(context, ChatActivity::class.java)
                context.startActivity(intent)
            }
        ) {
            Text("Chat With Sachin")
        }
    }
}

@Composable
fun LazyColumnExample(viewModel: OpViewModel = viewModel()) {

    val state by viewModel._state.collectAsState()
    val users by viewModel.users.collectAsState()
    val context = LocalContext.current

    Column(modifier = Modifier.padding(16.dp).height(400.dp)) {

        Text(text = state)

        Button(onClick = {
            viewModel.loadUsers()
        }) {
            Text("Load user data then Lazy List Shown")
        }

        Spacer(modifier = Modifier.height(8.dp))

        UserListScreen(users = users) { clickedUser ->
            Toast.makeText(context, "Clicked: ${clickedUser.name}", Toast.LENGTH_SHORT).show()
        }
    }
}


@Composable
fun CombinedScreen() {

    Row(
        modifier = Modifier.fillMaxSize()
    ) {

        Box(
            modifier = Modifier
                .weight(1f)   // Take half width
                .fillMaxHeight()
        ) {
            CoroutineDay1Screen()
        }

        Box(
            modifier = Modifier
                .weight(1f)   // Take half width
                .fillMaxHeight()
        ) {
            CoroutineAppNavigation()
        }
    }
}

// flow simple example for counter
@Composable
fun CounterScreenFlow(
    viewModel: FlowViewModel = viewModel()
) {
    val counter by viewModel.counterFlow.collectAsState()

    Box(
        modifier = Modifier
            .padding(16.dp),
    ) {
        Text(
            text = "Counter: $counter",
            fontSize = 24.sp,
        )

    }
}

@Composable
fun AITextSumrizeScreen(viewModel: AITextSumrizeViewModel = viewModel()) {

    var prompt by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
    ) {

        TextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Ask Gemini") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                viewModel.sendPrompt(prompt)
            }
        ) {
            Text("Send")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("AI Response:")
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .height(150.dp)              // 👈 fixed height
                .verticalScroll(scrollState) // 👈 scroll enabled
                .padding(8.dp)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { context ->
                    TextView(context)
                },
                update = { textView ->
                    val markwon = io.noties.markwon.Markwon.create(textView.context)
                    markwon.setMarkdown(textView, viewModel.aiResponse)
                }
            )
        }
    }
}
