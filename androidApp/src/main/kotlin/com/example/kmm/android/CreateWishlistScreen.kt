package com.example.kmm.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import WishlistApp
import data.*
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWishlistScreen(navController: NavController, app: WishlistApp) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(WishlistType.BIRTHDAY) }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    // Mock current user ID
    val currentUserId = "demo_user"
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Wishlist") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                if (title.isNotBlank() && selectedDate != null) {
                                    app.createWishlist(
                                        userId = currentUserId,
                                        title = title,
                                        type = selectedType,
                                        eventDate = selectedDate!!,
                                        description = description.takeIf { it.isNotBlank() }
                                    )
                                    navController.popBackStack()
                                }
                            }
                        },
                        enabled = title.isNotBlank() && selectedDate != null
                    ) {
                        Text("Create")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Wishlist Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            // Description input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )
            
            // Type selection
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .selectableGroup()
                ) {
                    Text(
                        text = "Wishlist Type",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    WishlistType.values().forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = (selectedType == type),
                                    onClick = { selectedType = type },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedType == type),
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                when (type) {
                                    WishlistType.BIRTHDAY -> Icons.Default.Cake
                                    WishlistType.CHRISTMAS -> Icons.Default.Star
                                },
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = type.name.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
            
            // Date selection
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Event Date",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Button(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            selectedDate?.let { 
                                utils.DateUtils.formatEventDate(it)
                            } ?: "Select Date"
                        )
                    }
                }
            }
            
            // Quick date options
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Quick Options",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                // Set to next month (approximate birthday)
                                val calendar = Calendar.getInstance()
                                calendar.add(Calendar.MONTH, 1)
                                selectedDate = calendar.timeInMillis
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Next Month")
                        }
                        
                        OutlinedButton(
                            onClick = {
                                // Set to December 25th
                                val calendar = Calendar.getInstance()
                                calendar.set(Calendar.MONTH, Calendar.DECEMBER)
                                calendar.set(Calendar.DAY_OF_MONTH, 25)
                                if (calendar.timeInMillis < System.currentTimeMillis()) {
                                    calendar.add(Calendar.YEAR, 1)
                                }
                                selectedDate = calendar.timeInMillis
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Christmas")
                        }
                    }
                }
            }
        }
    }
    
    // Note: In a real app, you'd use a proper DatePicker dialog
    // For now, we'll use the quick options above
}