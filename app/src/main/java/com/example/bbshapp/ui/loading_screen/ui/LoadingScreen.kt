package com.example.bbshapp.ui.loading_screen.ui

import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.example.bbshapp.R
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.main.viewmodel.MainScreenViewModel
import com.example.bbshapp.ui.messages.viewmodel.MessageViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.utils.FirebaseResponse
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.runBlocking

@Composable
fun LoadingScreen(
    viewModel: MainScreenViewModel,
    messagesViewModel: MessageViewModel,
    profileViewModel: ProfileViewModel,
    imageLoader: ImageLoader,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var imagesLoaded by remember { mutableStateOf(false) }
    var loadImages by remember { mutableStateOf(false) }
    var id by remember { mutableStateOf<String?>(null) }
    val menuRequest by viewModel.menu.collectAsState()
    val isLoggedIn by profileViewModel.isSignedIn().collectAsState(initial = null)
    val userState by profileViewModel.getUser.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getMenu()
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            id = FirebaseAuth.getInstance().uid ?: "undefined"
        }
    }
    LaunchedEffect(key1 = loadImages, key2 = isLoggedIn, key3 = id) {
        if (loadImages && !imagesLoaded) {
            imagesLoaded = true
            val menu = (menuRequest as FirebaseResponse.Success<Menu>).data
            menu.shawarmas.forEach { shawarma ->
                val request = ImageRequest.Builder(context)
                    .data(shawarma.imageUrl)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .build()
                imageLoader.enqueue(request)
            }
            menu.snacks.forEach { shawarma ->
                val request = ImageRequest.Builder(context)
                    .data(shawarma.imageUrl)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .build()
                imageLoader.enqueue(request)
            }
            menu.sauces.forEach { shawarma ->
                val request = ImageRequest.Builder(context)
                    .data(shawarma.imageUrl)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .build()
                imageLoader.enqueue(request)
            }
            menu.extras.forEach { shawarma ->
                val request = ImageRequest.Builder(context)
                    .data(shawarma.imageUrl)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .build()
                imageLoader.enqueue(request)
            }
        }
        if (isLoggedIn != null && id != null) {
            if (isLoggedIn!!) {
                if (id == "undefined") {
                    runBlocking {
                        profileViewModel.setIsLoggedIn(false)
                    }
                    profileViewModel.setIsSignedIn(false)
                    isLoading = false
                } else {
                    profileViewModel.getUser(id!!)
                }
            } else {
                profileViewModel.setIsSignedIn(false)
                isLoading = false
            }
        }
    }
    if (menuRequest is FirebaseResponse.Success) {
        loadImages = true
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
            }
        } else {
            navController.navigate(GraphRoutes.MainGraph.route)
        }
    }
    when(userState) {
        is FirebaseResponse.Failure -> {
            runBlocking {
                profileViewModel.setIsLoggedIn(false)
            }
            profileViewModel.setIsSignedIn(false)
            isLoading = false
        }
        is FirebaseResponse.Loading -> {}
        is FirebaseResponse.Success -> {
            val user = (userState as FirebaseResponse.Success<User?>).data
            if (user == null) {
                runBlocking {
                    profileViewModel.setIsLoggedIn(false)
                }
                profileViewModel.setIsSignedIn(false)
            } else {
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    Firebase.firestore.collection("users").document(user.id)
                        .update("fcmToken", token)
                }
                profileViewModel.setIsSignedIn(true)
                profileViewModel.setUser(user)
                messagesViewModel.getMessages(user.id)
            }
            isLoading = false
        }
    }
}
