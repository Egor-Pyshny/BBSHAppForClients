package com.example.bbshapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.bbshapp.R
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import dagger.hilt.android.EntryPointAccessors


@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TopBar(
    navController: NavController,
    sheetStateViewModel: SheetStateViewModel,
    onNavigationIconClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    CenterAlignedTopAppBar(
        title = {
            Text(
                text =
                    if (currentDestination?.route == GraphRoutes.Profile.route)
                        stringResource(R.string.profile)
                    else
                        stringResource(R.string.app_name_ru),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        expandedHeight = TopAppBarDefaults.TopAppBarExpandedHeight - 16.dp,
        navigationIcon = {
            IconButton(
                modifier = Modifier.padding(start = windowSizeProvider.getEdgeSpacing()-16.dp),
                onClick = onNavigationIconClick
            ) {
                Icon(
                    painter = painterResource(R.drawable.menu),
                    contentDescription = "Open menu"
                )
            }
        },
        actions = {
            if (currentDestination?.route == GraphRoutes.Profile.route) {
                IconButton(
                    modifier = Modifier.padding(end = windowSizeProvider.getEdgeSpacing()-16.dp),
                    onClick = {
                        sheetStateViewModel.setSheet(SheetType.UserEdit)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Open menu"
                    )
                }
            }
            if (currentDestination?.route == GraphRoutes.Bucket.route) {
                IconButton(
                    modifier = Modifier.padding(end = windowSizeProvider.getEdgeSpacing()-16.dp),
                    onClick = {
                        navController.navigate(GraphRoutes.EditProfile.route)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Open menu"
                    )
                }
            }
        }
    )
}
