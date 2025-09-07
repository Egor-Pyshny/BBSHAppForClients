package com.example.bbshapp.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.bbshapp.R
import com.example.bbshapp.data.repository.firebase.FirebaseMessageRepository
import com.example.bbshapp.domain.models.Message
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.messages.viewmodel.MessageViewModel
import com.example.bbshapp.utils.FirebaseResponse
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.ColumnScrollbar
import my.nanihadesuka.compose.ScrollbarSettings

//@Composable
//fun DrawerContent() {
//    val drawerState = rememberDrawerState(DrawerValue.Closed)
//    val scrollState = rememberScrollState()
//    val items =
//        listOf(
//            R.drawable.account,
//            R.drawable.ballot,
//            R.drawable.bag,
//            R.drawable.history,
//            R.drawable.email,
//        )
//    val itemsRoutes =
//        listOf(
//            GraphRoutes.Profile.route,
//            GraphRoutes.MainScreen.route,
//            GraphRoutes.Profile.route,
//            GraphRoutes.Profile.route,
//            GraphRoutes.Profile.route,
//        )
//    val itemsText = stringArrayResource(R.array.left_items)
//    val scope = rememberCoroutineScope()
//    ModalDrawerSheet(
//        drawerState = drawerState,
//        drawerShape = RectangleShape,
//        modifier = Modifier.requiredWidth(260.dp),
//        drawerContainerColor = MaterialTheme.colorScheme.primaryContainer
//    ) {
//        ColumnScrollbar(
//            state = scrollState,
//            settings = ScrollbarSettings.Default.copy(
//                thumbUnselectedColor = Color(0xFF000000),
//                thumbSelectedColor = Color(0xFF000000),
//                thumbThickness = 3.dp,
//                hideDisplacement = 0.dp,
//                durationAnimationMillis = 400,
//                hideDelayMillis = 2000,
//            ),
//        ) {
//            Column(
//                modifier = Modifier
//                    .verticalScroll(scrollState)
//                    .fillMaxWidth().padding(top = 10.dp)
//            ) {
//                items.forEachIndexed { index, item ->
//                    AnimatedDrawerItem(
//                        text = itemsText[index],
//                        icon = painterResource(items[index]),
//                        index = index,
//                        drawerState = drawerState,
//                        onItemClick = {
//                            scope.launch {
//                                drawerState.close()
//                            }
//                        }
//                    )
//                }
//            }
//        }
//    }
//}


@Composable
fun AnimatedDrawerItem(
    text: String,
    icon: Painter,
    index: Int,
    drawerState: DrawerState,
    bucketViewModel: BucketViewModel,
    messagesViewModel: MessageViewModel,
    onItemClick: () -> Unit
) {
    val bucketState by bucketViewModel.bucket.collectAsState()
    val initialOffset = 260.dp
    var shouldAnimate by remember { mutableStateOf(false) }
    val messages by messagesViewModel.messagesStatus.collectAsState()

    val slideOffset by animateDpAsState(
        targetValue = if (shouldAnimate) 0.dp else initialOffset,
        animationSpec = tween(
            durationMillis = 300,
            delayMillis = index*120,
            easing = FastOutSlowInEasing
        ),
        label = "slideAnimation"
    )
    LaunchedEffect(drawerState.isAnimationRunning) {
        if (drawerState.isAnimationRunning) {
            shouldAnimate = true
        }
    }

    Surface(
        modifier = Modifier
            .semantics { role = Role.Tab }
            .heightIn(min = 46.dp)
            .fillMaxWidth(),
        shape = RectangleShape,
    ) {
        Row(
            modifier = Modifier
                .graphicsLayer { translationX = slideOffset.toPx() }
                .padding(start = 16.dp, end = 24.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onItemClick
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                if (text == stringResource(R.string.bucket) && bucketState.dishes.isNotEmpty()) {
                    val amount = bucketState.dishes.sumOf { it.quantity }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd).zIndex(10f)
                            .offset(x = 8.dp, y = (-6).dp)
                            .size(16.dp)
                            .background(Color.Red, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = amount.toString(),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            maxLines = 1
                        )
                    }
                }
                if (text == stringResource(R.string.messages) && messages is FirebaseResponse.Success) {
                    val data = (messages as FirebaseResponse.Success<List<Message>>).data
                    val amount = data.filter { !it.isRead }.size
                    if (amount != 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd).zIndex(10f)
                                .offset(x = 8.dp, y = (-6).dp)
                                .size(16.dp)
                                .background(Color.Red, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = amount.toString(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                maxLines = 1
                            )
                        }
                    }
                }
                Icon(painter = icon, contentDescription = null)
            }
            Spacer(Modifier.width(12.dp))
            Text(text)
            if (text == stringResource(R.string.bucket) && bucketState.dishes.isNotEmpty()) {
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier.background(color = Color.Red)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    val price = bucketState.dishes.sumOf { it.price.price.toDouble() * it.quantity }
                    Text(
                        text = "$price руб.",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}