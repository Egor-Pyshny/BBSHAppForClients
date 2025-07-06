package com.example.bbshapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.bbshapp.R
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.Route
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel


@Composable
fun BottomBar(
    navController: NavController,
    bucketViewModel: BucketViewModel,
    modifier: Modifier = Modifier,
    onTabPressed: ((Route) -> Unit),
) {
    val bucketState by bucketViewModel.bucket.collectAsState()
    val navigationItemContentList = listOf(
        NavigationItemContent(
            icon = R.drawable.ballot,
            text = stringResource(id = R.string.menu),
            route = GraphRoutes.MainScreen,
        ),
        NavigationItemContent(
            icon = R.drawable.account,
            text = stringResource(id = R.string.profile),
            route = GraphRoutes.Profile,
        ),
        NavigationItemContent(
            icon = R.drawable.bag,
            text = stringResource(id = R.string.bucket),
            route = GraphRoutes.Bucket,
        ),
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val iconSize = 36.dp
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        for (navItem in navigationItemContentList) {
            val selected = currentDestination?.hierarchy?.any { parentRoute ->
                parentRoute.route?.startsWith(navItem.route.route) == true
            } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    onTabPressed(navItem.route)
                },
                icon = {
                    Box {
                        if (navItem.route == GraphRoutes.Bucket && bucketState.dishes.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd).zIndex(10f)
                                    .offset(x = 8.dp, y = (-6).dp)
                                    .size(18.dp)
                                    .background(Color.Red, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val amount = bucketState.dishes.sumOf { it.quantity }
                                Text(
                                    text = amount.toString(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                                    maxLines = 1
                                )
                            }
                        }
                        Icon(
                            modifier = Modifier.size(iconSize),
                            painter = painterResource(navItem.icon),
                            contentDescription = null,
                        )
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF177ad6),
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = Color.Transparent,
                ),
                label = {
                    if (navItem.route == GraphRoutes.Bucket && bucketState.dishes.isNotEmpty()) {
                        val price = bucketState.dishes.sumOf { it.price.price.toDouble() * it.quantity }
                        Text(
                            text = "$price руб.",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp)
                        )
                    } else {
                        Text(
                            text = navItem.text,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp)
                        )
                    }
                },
            )
        }
    }
}

private data class NavigationItemContent(
    val icon: Int,
    val text: String,
    val route: Route,
)