package com.example.bbshapp.ui.orders.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.domain.models.OrderStatus
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.Snack
import com.example.bbshapp.ui.authSheet.viewmodel.AuthSheetViewModel
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.orders.viewmodel.OrderViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import com.example.bbshapp.utils.FirebaseResponse
import com.example.bbshapp.utils.millisToDateTime
import dagger.hilt.android.EntryPointAccessors

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    ordersViewModel: OrderViewModel,
    bucketViewModel: BucketViewModel,
    sheetStateViewModel: SheetStateViewModel,
    ordersModalSheetState: SheetState,
    authSheetViewModel: AuthSheetViewModel,
    profileViewModel: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()
    val appState = entryPoint.appState()
    val isLoggedIn by authSheetViewModel.isSignedIn().collectAsState(initial = false)
    val userState by profileViewModel.uiState.collectAsState()
    val orders by ordersViewModel.ordersStatus.collectAsState()

    LaunchedEffect(Unit) {
        if (!isLoggedIn && userState.user != null) {
            ordersViewModel.getOrders(
                userId = userState.user!!.id,
                locationId = appState.getState().pickedLocation.id
            )
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            ordersViewModel.stopListeningOrders()
        }
    }

    ModalBottomSheet(
        shape = MaterialTheme.shapes.medium.copy(
            bottomEnd = CornerSize(0),
            bottomStart = CornerSize(0),
        ),
        onDismissRequest = { sheetStateViewModel.setSheet(SheetType.None) },
        sheetState = ordersModalSheetState,
        sheetGesturesEnabled = false,
        dragHandle = {
            Box(
                modifier = Modifier.fillMaxWidth().background(
                        color = if (orders is FirebaseResponse.Loading || orders == null)
                            Color.Black.copy(alpha = 0.1f)
                        else
                            Color.Transparent,
                    )
            ) {
                if (!(orders is FirebaseResponse.Loading || orders == null)) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).zIndex(10f)
                            .padding(
                                end = windowSizeProvider.getEdgeSpacing(),
                                top = 8.dp,
                                bottom = 8.dp,
                            ).background(
                                color = Color.Black,
                                shape = RoundedCornerShape(100)
                            )
                            .clickable {
                                sheetStateViewModel.setSheet(SheetType.None)
                            },
                    ) {
                        Icon(
                            modifier = Modifier.padding(4.dp),
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.5f),
    ) {
        when (orders) {
            is FirebaseResponse.Failure -> {}
            is FirebaseResponse.Success -> {
                val data = (orders as FirebaseResponse.Success<List<Order>>).data
                Scaffold(
                    modifier = modifier.fillMaxHeight(.9f),
                ) { p ->
                    Box(modifier = modifier.fillMaxSize()) {
                        if (data.isNotEmpty()) {
                            LazyColumn (
                                modifier = Modifier.padding(
                                    bottom = p.calculateBottomPadding(),
                                    start = windowSizeProvider.getEdgeSpacing(),
                                    end = windowSizeProvider.getEdgeSpacing(),
                                ).fillMaxSize(),
                                verticalArrangement = Arrangement.Top,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                items(data.size) { index ->
                                    OrderCard(
                                        order = data[index],
                                        onRepeatClick = { order ->
                                            val dishes = order.dishes.map {
                                                it.dish.sizes = listOf(it.price)
                                                it
                                            }
                                            bucketViewModel.setDishes(dishes)
                                            sheetStateViewModel.setSheet(SheetType.Bucket)
                                        }
                                    )
                                }
                                item {
                                    Spacer(
                                        modifier = Modifier.fillMaxWidth().height(20.dp)
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.padding(
                                    bottom = p.calculateBottomPadding(),
                                    start = windowSizeProvider.getEdgeSpacing(),
                                    end = windowSizeProvider.getEdgeSpacing(),
                                ).fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "Нет заказов"
                                )
                            }
                        }
                    }
                }
            }
            is FirebaseResponse.Loading -> {
                Column(
                    modifier = modifier.fillMaxHeight(.92f),
                ) {
                    Box(
                        modifier = modifier.fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            null -> {
                Column(
                    modifier = Modifier.padding(
                        start = windowSizeProvider.getEdgeSpacing(),
                        end = windowSizeProvider.getEdgeSpacing(),
                    ).fillMaxSize(.92f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Нет заказов"
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OrderCard(
    order: Order,
    onRepeatClick: (order: Order) -> Unit
) {
    Card (
        modifier = Modifier.fillMaxWidth().background(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.medium
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = millisToDateTime(order.updatedTime),
                )
                StatusBar(order.status)
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Заказ №${order.orderNumber}",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Самовывоз",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal
                )
            )
            Text(
                text = order.locationName,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal
                )
            )

            Spacer(Modifier.height(2.dp))
            Text(
                text = "------",
                color = Color.White,
            )
            Spacer(Modifier.height(2.dp))

            if (order.comment.isNotBlank()) {
                Text(text = "Комментарий:", color = Color.White)
                Text(
                    text = order.comment,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                Divider(color = Color.Gray.copy(alpha = 0.3f))
                Spacer(Modifier.height(8.dp))
            }

            order.dishes.forEachIndexed { index, dish ->
                val name = dish.dish.title
                val weight = dish.price.weight
                val price = dish.dish.sizes[0].price
                val quantity = dish.quantity
                Row {
                    Text(
                        text = "${index + 1}. ",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal
                        )
                    )
                    Column {
                        Text(
                            text = "$name, ${weight} г",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Normal
                            )
                        )
                        Text(
                            text = "$price руб. × $quantity шт.",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }

                if (dish.dish is Shawarma && dish.dish.extras.isNotEmpty()) {
                    dish.dish.extras.forEach { extra ->
                        val extraName = extra.item.title
                        val extraPrice = extra.price.price
                        val extraWeight = extra.price.weight
                        val extraQty = extra.quantity
                        Row {
                            Text(
                                text = "+ ",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Normal
                                ),
                                modifier = Modifier.padding(top = 3.dp)
                            )
                            Column {
                                Text(
                                    text = "$extraName, ${extraWeight} г",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Normal
                                    ),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    text = "$extraPrice руб. × $extraQty шт.",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp
                                    )
                                )
                            }
                        }
                    }
                }
                if (index != order.dishes.size - 1) {
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = "------",
                color = Color.White,
            )
            Spacer(Modifier.height(2.dp))

            val total = order.dishes.sumOf { it.price.price.toDouble() }

            Text(
                text = "Форма оплаты: ${order.payment}",
                color = Color.White
            )
            Text(
                text = "Итого: ${total.toInt()} руб.",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal
                )
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Повторить заказ",
                color = Color(0xFFab4848),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.W500
                ),
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {onRepeatClick(order)}
                )
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
fun StatusBar(
    status: OrderStatus
) {
    when (status) {
        OrderStatus.PENDING -> {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.extraSmall
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "ожидание",
                    fontSize = 13.sp,
                )
            }
        }
        OrderStatus.ACCEPTED -> {
            Box(
                modifier = Modifier
                    .background(
                        color = Color(0xFF1f8f1f),
                        shape = MaterialTheme.shapes.extraSmall
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "принят",
                    fontSize = 13.sp
                )
            }
        }
        OrderStatus.DECLINED -> {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.onTertiaryFixedVariant,
                        shape = MaterialTheme.shapes.extraSmall
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "отклонен",
                    fontSize = 13.sp,
                )
            }
        }
    }
}
