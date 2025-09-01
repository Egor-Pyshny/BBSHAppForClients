package com.example.bbshapp.ui

import android.app.Activity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.ui.authSheet.ui.AuthBottomSheet
import com.example.bbshapp.ui.authSheet.viewmodel.AuthSheetViewModel
import com.example.bbshapp.ui.bucket.ui.BucketScreen
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.carousel_screen.ui.CarouselScreen
import com.example.bbshapp.ui.carousel_screen.viewmodel.CarouselViewModel
import com.example.bbshapp.ui.loading_screen.ui.LoadingScreen
import com.example.bbshapp.ui.location_picker.ui.LocationPickerScreen
import com.example.bbshapp.ui.main.ui.MainScreen
import com.example.bbshapp.ui.main.ui.MenuScreen
import com.example.bbshapp.ui.main.viewmodel.MainScreenViewModel
import com.example.bbshapp.ui.messages.ui.MessagesScreen
import com.example.bbshapp.ui.messages.viewmodel.MessageViewModel
import com.example.bbshapp.ui.orders.ui.OrdersScreen
import com.example.bbshapp.ui.orders.viewmodel.OrderViewModel
import com.example.bbshapp.ui.profile.ui.ProfileEditScreen
import com.example.bbshapp.ui.profile.ui.ProfileScreen
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import com.example.compose.BBSHAppTheme
import dagger.hilt.android.EntryPointAccessors

open class Route(val route: String)

sealed class GraphRoutes {
    data object PickLocation : Route("pick_location")
    data object Loading : Route("loading")
    data object MainScreen : Route("main_screen")
    data object Bucket : Route("bucket")
    data object Profile : Route("profile")
    data object EditProfile : Route("edit_profile")
    data object MainGraph : Route("main_graph")
    data object StartGraph : Route("start_graph")
}

@Composable
fun RootNavGraph(
    activity: Activity,
    navController: NavHostController = rememberNavController(),
) {
    val startDestination = GraphRoutes.Loading.route
    val menuViewModel: MainScreenViewModel = hiltViewModel()
    val messagesViewModel: MessageViewModel = hiltViewModel()
    val profileViewModel: ProfileViewModel = hiltViewModel()
    val bucketViewModel: BucketViewModel = hiltViewModel()
    val bottomSheetViewModel: AuthSheetViewModel = viewModel()
    val sheetStateViewModel: SheetStateViewModel = viewModel()

    bottomSheetViewModel.setActivity(activity)

    val context = LocalContext.current

    val imageLoader = ImageLoader.Builder(context)
        .memoryCache {
            MemoryCache.Builder()
                .maxSizePercent(context, 0.5)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(context.cacheDir.resolve("image_cache"))
                .maxSizePercent(0.4)
                .build()
        }
        .build()
    BBSHAppTheme {
        NavHost(
            navController = navController,
            route = GraphRoutes.StartGraph.route,
            startDestination = startDestination,
        ) {
            composable(route = GraphRoutes.Loading.route) {
                LoadingScreen(
                    viewModel = menuViewModel,
                    messagesViewModel = messagesViewModel,
                    imageLoader = imageLoader,
                    navController = navController,
                    profileViewModel = profileViewModel,
                )
            }
            composable(route = GraphRoutes.MainGraph.route) {
                MainScreen(
                    viewModel = menuViewModel,
                    messagesViewModel = messagesViewModel,
                    bottomSheetViewModel = bottomSheetViewModel,
                    imageLoader = imageLoader,
                    profileViewModel = profileViewModel,
                    bucketViewModel = bucketViewModel,
                    sheetStateViewModel = sheetStateViewModel,
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavGraph(
    navController: NavHostController,
    menuViewModel: MainScreenViewModel,
    messagesViewModel: MessageViewModel,
    bucketViewModel: BucketViewModel,
    bottomSheetViewModel: AuthSheetViewModel,
    sheetStateViewModel: SheetStateViewModel,
    imageLoader: ImageLoader,
    profileViewModel: ProfileViewModel,
    modifier: Modifier = Modifier,
) {
    val authSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    val bucketModalSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    val menuModalSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    val ordersModalSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    val messagesModalSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    val bottomSheetState by bottomSheetViewModel.uiState.collectAsState()
    val sheetState by sheetStateViewModel.uiState.collectAsState()
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()
    val carouselViewModel: CarouselViewModel = hiltViewModel()
    val ordersViewModel: OrderViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        route = GraphRoutes.MainGraph.route,
        startDestination = GraphRoutes.PickLocation.route,
        modifier = modifier,
    ) {
        composable(route = GraphRoutes.PickLocation.route) {
            LocationPickerScreen(
                navController = navController
            )
        }
        composable(route = GraphRoutes.Profile.route) {
            ProfileScreen(
                profileViewModel = profileViewModel,
            )
        }
        composable(route = GraphRoutes.MainScreen.route) {
            MenuScreen(
                viewModel = menuViewModel,
                imageLoader = imageLoader,
                navController = navController,
                modifier = Modifier.fillMaxSize(),
                bucketViewModel = bucketViewModel,
                sheetStateViewModel = sheetStateViewModel,
                carouselViewModel = carouselViewModel,
            )
        }
    }

    when (sheetState.sheet) {
        SheetType.Auth -> {
            AuthBottomSheet(
                sheetStateViewModel = sheetStateViewModel,
                bottomSheetViewModel = bottomSheetViewModel,
                profileViewModel = profileViewModel,
                authSheetState = authSheetState,
                messageViewModel = messagesViewModel,
            )
        }
        SheetType.Bucket -> {
            BucketScreen(
                navController = navController,
                bucketViewModel = bucketViewModel,
                sheetStateViewModel = sheetStateViewModel,
                authSheetViewModel = bottomSheetViewModel,
                menuViewModel = menuViewModel,
                imageLoader = imageLoader,
                profileViewModel = profileViewModel,
            )
        }
        SheetType.MenuCarousel -> {
            CarouselScreen(
                bucketViewModel = bucketViewModel,
                menuViewModel = menuViewModel,
                carouselViewModel = carouselViewModel,
                sheetState = menuModalSheetState,
                sheetStateViewModel = sheetStateViewModel,
                imageLoader = imageLoader
            )
        }
        SheetType.UserEdit -> {
            ProfileEditScreen(
                profileViewModel = profileViewModel,
                sheetStateViewModel = sheetStateViewModel,
                bucketModalSheetState = bucketModalSheetState,
            )
        }
        SheetType.Orders -> {
            OrdersScreen(
                ordersViewModel = ordersViewModel,
                sheetStateViewModel = sheetStateViewModel,
                ordersModalSheetState = ordersModalSheetState,
                authSheetViewModel = bottomSheetViewModel,
                profileViewModel = profileViewModel,
                bucketViewModel = bucketViewModel,
            )
        }
        SheetType.Messages -> {
            MessagesScreen(
                sheetStateViewModel = sheetStateViewModel,
                messagesModalSheetState = messagesModalSheetState,
                authSheetViewModel = bottomSheetViewModel,
                profileViewModel = profileViewModel,
                messagesViewModel = messagesViewModel,
            )
        }
        SheetType.None -> Unit
    }
}