package com.example.bbshapp.ui.main.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil3.ImageLoader
import com.example.bbshapp.R
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.MainNavGraph
import com.example.bbshapp.ui.Route
import com.example.bbshapp.ui.authSheet.ui.AuthBottomSheet
import com.example.bbshapp.ui.authSheet.viewmodel.AuthSheetViewModel
import com.example.bbshapp.ui.bucket.ui.BucketScreen
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.components.AnimatedDrawerItem
import com.example.bbshapp.ui.components.BottomBar
import com.example.bbshapp.ui.components.TopBar
import com.example.bbshapp.ui.main.viewmodel.MainScreenViewModel
import com.example.bbshapp.ui.messages.viewmodel.MessageViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.ColumnScrollbar
import my.nanihadesuka.compose.ScrollbarSettings


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainScreenViewModel,
    messagesViewModel: MessageViewModel,
    bottomSheetViewModel: AuthSheetViewModel,
    sheetStateViewModel: SheetStateViewModel,
    imageLoader: ImageLoader,
    profileViewModel: ProfileViewModel,
    bucketViewModel: BucketViewModel,
    navController: NavHostController = rememberNavController(),
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val isLoggedIn by bottomSheetViewModel.isSignedIn().collectAsState(initial = false)
    val drawerMinOffsetAbs = -with(LocalDensity.current) { (-260).dp.toPx() }.dp
    val width = 260.dp
    val scrollState = rememberScrollState()
    val items =
        listOf(
            R.drawable.account,
            R.drawable.ballot,
            R.drawable.cart,
            R.drawable.history,
            R.drawable.email,
        )
    val itemsText = stringArrayResource(R.array.left_items)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    BackHandler {  }
    if (currentDestination?.route == GraphRoutes.PickLocation.route) {
        MainNavGraph(
            menuViewModel = viewModel,
            messagesViewModel = messagesViewModel,
            imageLoader = imageLoader,
            navController = navController,
            profileViewModel = profileViewModel,
            modifier = Modifier.fillMaxSize(),
            bottomSheetViewModel = bottomSheetViewModel,
            bucketViewModel = bucketViewModel,
            sheetStateViewModel = sheetStateViewModel
        )
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            modifier = Modifier.animateContentSize(
                animationSpec = tween(
                    durationMillis = 0,
                    easing = FastOutSlowInEasing
                )
            ),
            drawerContent = {
                ModalDrawerSheet(
                    drawerState = drawerState,
                    drawerShape = RectangleShape,
                    modifier = Modifier.requiredWidth(260.dp),
                    drawerContainerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    ColumnScrollbar(
                        state = scrollState,
                        settings = ScrollbarSettings.Default.copy(
                            thumbUnselectedColor = Color(0xFF000000),
                            thumbSelectedColor = Color(0xFF000000),
                            thumbThickness = 3.dp,
                            hideDisplacement = 0.dp,
                            durationAnimationMillis = 400,
                            hideDelayMillis = 2000,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(scrollState)
                                .fillMaxWidth().padding(top = 10.dp)
                        ) {
                            items.forEachIndexed { index, item ->
                                AnimatedDrawerItem(
                                    text = itemsText[index],
                                    icon = painterResource(items[index]),
                                    index = index,
                                    messagesViewModel = messagesViewModel,
                                    drawerState = drawerState,
                                    bucketViewModel = bucketViewModel,
                                    onItemClick = {
                                        scope.launch {
                                            drawerState.close()
                                        }
                                        when (index) {
                                            0 -> {
                                                if (isLoggedIn) {
                                                    navController.navigate(GraphRoutes.Profile.route)
                                                } else {
                                                    sheetStateViewModel.setSheet(SheetType.None)
                                                }
                                            }
                                            1 -> {
                                                navController.navigate(GraphRoutes.MainScreen.route)
                                                sheetStateViewModel.setSheet(SheetType.None)
                                            }
                                            2 -> {
                                                sheetStateViewModel.setSheet(SheetType.Bucket)
                                            }
                                            3 -> {
                                                sheetStateViewModel.setSheet(SheetType.Orders)
                                            }
                                            4 -> {
                                                sheetStateViewModel.setSheet(SheetType.Messages)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            },
            gesturesEnabled = drawerState.isOpen,
        ) {
            Scaffold(
                bottomBar = {
                    BottomBar(
                        navController = navController,
                        bucketViewModel = bucketViewModel,
                        onTabPressed = { it: Route ->
                            if (it == GraphRoutes.Profile && !isLoggedIn) {
                                sheetStateViewModel.setSheet(SheetType.Auth)
                            } else if (it == GraphRoutes.Bucket) {
                                sheetStateViewModel.setSheet(SheetType.Bucket)
                            } else {
                                navController.navigate(it.route)
                            }
                        }
                    )
                },
                topBar = {
                    TopBar(
                        navController = navController,
                        onNavigationIconClick = {
                            scope.launch {
                                drawerState.open()
                            }
                        },
                        sheetStateViewModel = sheetStateViewModel
                    )
                },
                modifier = Modifier
                    .offset(x = (drawerState.currentOffset.dp + drawerMinOffsetAbs) * (width / drawerMinOffsetAbs))
            ) { padding ->
                MainNavGraph(
                    menuViewModel = viewModel,
                    messagesViewModel = messagesViewModel,
                    imageLoader = imageLoader,
                    navController = navController,
                    profileViewModel = profileViewModel,
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    bottomSheetViewModel = bottomSheetViewModel,
                    bucketViewModel = bucketViewModel,
                    sheetStateViewModel = sheetStateViewModel,
                )
            }
        }
    }
}

