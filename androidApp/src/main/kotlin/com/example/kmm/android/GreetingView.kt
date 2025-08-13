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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import WishlistApp
import data.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistAppMain() {
    val navController = rememberNavController()
    val app = remember { WishlistApp() }
    
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController, app) }
        composable("friends") { FriendsScreen(navController, app) }
        composable("wishlists") { WishlistsScreen(navController, app) }
        composable("create_wishlist") { CreateWishlistScreen(navController, app) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, app: WishlistApp) {
    var currentUser by remember { mutableStateOf<User?>(null) }
    var friendsWishlists by remember { mutableStateOf<List<Pair<User, List<Wishlist>>>>(emptyList()) }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        // Create demo user if none exists
        currentUser = app.createUser("demo_user", "demo@example.com", "Demo User")
        friendsWishlists = app.getFriendsWishlists(currentUser!!.id)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WishList") },
                actions = {
                    IconButton(onClick = { navController.navigate("friends") }) {
                        Icon(Icons.Default.People, contentDescription = "Friends")
                    }
                    IconButton(onClick = { navController.navigate("wishlists") }) {
                        Icon(Icons.Default.List, contentDescription = "My Lists")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("create_wishlist") }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Wishlist")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            currentUser?.let { user ->
                Text(
                    text = "Welcome, ${user.displayName}!",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            
            Text(
                text = "Friends' Wishlists",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            if (friendsWishlists.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.People,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No friends' wishlists yet",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            text = "Add friends to see their wishlists!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn {
                    items(friendsWishlists) { (friend, wishlists) ->
                        FriendWishlistCard(friend, wishlists) { wishlist ->
                            // Navigate to wishlist details
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FriendWishlistCard(
    friend: User,
    wishlists: List<Wishlist>,
    onWishlistClick: (Wishlist) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = friend.displayName,
                style = MaterialTheme.typography.titleMedium
            )
            
            wishlists.forEach { wishlist ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = wishlist.title,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "${wishlist.type.name} • ${utils.DateUtils.formatEventDate(wishlist.eventDate)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    Button(
                        onClick = { onWishlistClick(wishlist) }
                    ) {
                        Text("View")
                    }
                }
            }
        }
    }
}