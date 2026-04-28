package com.example.firstcomposeexample.modellayer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun UserListScreen(users: List<MvvmUser>, onItemClick: (MvvmUser) -> Unit) {
    // State to track which item is currently selected
    var selectedUserId by remember { mutableIntStateOf(-1) }

    LazyColumn(modifier = Modifier.fillMaxHeight()) {
        items(users) { user ->
            val isSelected = user.id == selectedUserId

            UserItem(
                user = user,
                isSelected = isSelected,
                onClick = {
                    selectedUserId = user.id
                    onItemClick(user)
                }
            )

            // ✔ Added Divider
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 8.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@Composable
fun UserItem(user: MvvmUser, isSelected: Boolean, onClick: (MvvmUser) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable { onClick(user) },
        // ✔ Highlight clicked item & Add background
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 6.dp else 2.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Name: ${user.name}",
                style = MaterialTheme.typography.titleMedium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Unspecified
            )
            Text(text = "Age: ${user.age}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}