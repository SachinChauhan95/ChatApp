package com.example.firstcomposeexample


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun HomeScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var count by remember { mutableStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Enter your name")
        Spacer(modifier = Modifier
            .width(16.dp)
            .height(16.dp))
        TextField(
            value = name,
            onValueChange = { name = it },
            placeholder = { Text("Name") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Count: $count")
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Button(onClick = { count++ }) {
                Text("+")
            }
            Spacer(modifier = Modifier.width(18.dp))
            Button(onClick = { if (count > 0) count-- }) {
                Text("-")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                navController.navigate("details/$name/$count")
            }
        ) {
            Text("Go to Details")
        }
    }
}