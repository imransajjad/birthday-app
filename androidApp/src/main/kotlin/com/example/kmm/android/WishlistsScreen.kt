package com.example.kmm.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import WishlistApp
import data.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistsScreen(navController: NavController, app: WishlistApp) {
    var wishlists by remember { mutableStateOf<List<Wishlist>>(emptyList()) }
    var selectedWishlist by remember { mutableStateOf<Wishlist?>(null) }
    var wishlistItems by remember { mutableStateOf<List<WishlistItem>>(emptyList()) }
    val scope = rememberCoroutineScope()
    
    // Mock current user ID
    val currentUserId = "demo_user"
    
    LaunchedEffect(Unit) {
        wishlists = app.getWishlistsForUser(currentUserId)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectedWishlist == null) "My Wishlists" else selectedWishlist!!.title) },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (selectedWishlist != null) {
                            selectedWishlist = null
                        } else {
                            navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (selectedWishlist != null) {
                        IconButton(onClick = { /* Add item */ }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Item")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (selectedWishlist == null) {
            // Show wishlists list
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                if (wishlists.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.List,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "No wishlists yet",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Text(
                                text = "Create your first wishlist!",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn {
                        items(wishlists) { wishlist ->
                            WishlistCard(
                                wishlist = wishlist,
                                onClick = {
                                    selectedWishlist = wishlist
                                    scope.launch {
                                        wishlistItems = app.getWishlistItems(wishlist.id, currentUserId)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Show wishlist items
            WishlistItemsView(
                wishlist = selectedWishlist!!,
                items = wishlistItems,
                currentUserId = currentUserId,
                app = app,
                onItemsUpdated = {
                    scope.launch {
                        wishlistItems = app.getWishlistItems(selectedWishlist!!.id, currentUserId)
                    }
                }
            )
        }
    }
}

@Composable
fun WishlistCard(
    wishlist: Wishlist,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = wishlist.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${wishlist.type.name} • ${utils.DateUtils.formatEventDate(wishlist.eventDate)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                Icon(
                    when (wishlist.type) {
                        WishlistType.BIRTHDAY -> Icons.Default.Cake
                        WishlistType.CHRISTMAS -> Icons.Default.Star
                    },
                    contentDescription = null
                )
            }
            
            wishlist.description?.let { description ->
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun WishlistItemsView(
    wishlist: Wishlist,
    items: List<WishlistItem>,
    currentUserId: String,
    app: WishlistApp,
    onItemsUpdated: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isOwner = wishlist.userId == currentUserId
    val canMarkPurchased = !isOwner && !utils.DateUtils.isEventPassed(wishlist.eventDate)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Wishlist info
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = utils.DateUtils.formatEventDate(wishlist.eventDate),
                    style = MaterialTheme.typography.titleMedium
                )
                wishlist.description?.let { description ->
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Items",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        if (items.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No items in this wishlist yet",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn {
                items(items) { item ->
                    WishlistItemCard(
                        item = item,
                        canMarkPurchased = canMarkPurchased,
                        onMarkPurchased = {
                            scope.launch {
                                app.markItemAsPurchased(item.id, currentUserId)
                                onItemsUpdated()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WishlistItemCard(
    item: WishlistItem,
    canMarkPurchased: Boolean,
    onMarkPurchased: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    
                    item.description?.let { description ->
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    
                    item.price?.let { price ->
                        Text(
                            text = "$${String.format("%.2f", price)}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    if (item.isMarkedAsPurchased) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Purchased",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Purchased",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else if (canMarkPurchased) {
                        Button(
                            onClick = onMarkPurchased,
                            size = ButtonDefaults.SmallButtonSize
                        ) {
                            Text("Mark Purchased")
                        }
                    }
                }
            }
        }
    }
}