package com.example.bbshapp.ui.loading_screen.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.example.bbshapp.R
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.main.viewmodel.MainScreenViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.utils.FirebaseResponse
import kotlinx.coroutines.runBlocking

@Composable
fun LoadingScreen(
    viewModel: MainScreenViewModel,
    profileViewModel: ProfileViewModel,
    imageLoader: ImageLoader,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var imagesLoaded by remember { mutableStateOf(false) }
    var loadImages by remember { mutableStateOf(false) }
    val menuRequest by viewModel.menu.collectAsState()
    val isLoggedIn by profileViewModel.isSignedIn().collectAsState(initial = null)
    val phone by profileViewModel.getUserPhone().collectAsState(initial = null)
    val userState by profileViewModel.getUser.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getMenu()
    }
    LaunchedEffect(key1 = loadImages, key2 = isLoggedIn, key3 = phone) {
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
        if (isLoggedIn != null && phone != null) {
            if (isLoggedIn!!) {
                if (phone == "undefined") {
                    runBlocking {
                        profileViewModel.setIsLoggedIn(false)
                    }
                    profileViewModel.setIsSignedIn(false)
                    isLoading = false
                } else {
                    profileViewModel.getUser(phone!!)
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
        modifier = Modifier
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
                profileViewModel.setIsSignedIn(true)
                profileViewModel.setUser(user)
            }
            isLoading = false
        }
    }
}
