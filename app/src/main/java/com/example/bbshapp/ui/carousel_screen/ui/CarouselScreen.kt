package com.example.bbshapp.ui.carousel_screen.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import coil3.ImageLoader
import coil3.compose.SubcomposeAsyncImage
import com.example.bbshapp.R
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.ExtrasWithQuantity
import com.example.bbshapp.domain.models.MeasurementUnit
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.SizePrice
import com.example.bbshapp.domain.models.Snack
import com.example.bbshapp.ui.MainActivity
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.carousel_screen.viewmodel.CarouselViewModel
import com.example.bbshapp.ui.components.AnimatedHeartButton
import com.example.bbshapp.ui.components.CarouselIndicator
import com.example.bbshapp.ui.components.FilledQuantitySelector
import com.example.bbshapp.ui.components.HeartButtonState
import com.example.bbshapp.ui.components.QuantitySelector
import com.example.bbshapp.ui.main.ui.TagsRow
import com.example.bbshapp.ui.main.viewmodel.MainScreenViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import com.example.bbshapp.ui.utils.Interval
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)
@Composable
fun CarouselScreen(
    bucketViewModel: BucketViewModel,
    menuViewModel: MainScreenViewModel,
    carouselViewModel: CarouselViewModel,
    sheetStateViewModel: SheetStateViewModel,
    sheetState: SheetState,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val extrasListState = rememberLazyListState()
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()
    val paddings = windowSizeProvider.getPaddings()
    val appState = entryPoint.appState()
    val menuRequest by menuViewModel.menu.collectAsState()
    val carouselState by carouselViewModel.uiState.collectAsState()
    val intervals = emptyList<Interval<Int>>().toMutableList()
    val scrollState = rememberLazyListState(carouselState.index)
    val snapState = rememberSnapFlingBehavior(scrollState)
    LaunchedEffect (Unit) {
        scrollState.animateScrollToItem(carouselState.index)
    }
    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.layoutInfo.visibleItemsInfo }
            .collect { visibleItems ->
                if (visibleItems.isNotEmpty()) {
                    val viewportWidth = scrollState.layoutInfo.viewportEndOffset
                    val threshold = viewportWidth * 0.75f

                    visibleItems.firstOrNull { item ->
                        item.offset + item.size > threshold
                    }?.let {
                        carouselViewModel.setSelectedIndex(it.index)
                    }
                }
            }
    }
    when (menuRequest) {
        is FirebaseResponse.Loading -> {

        }
        is FirebaseResponse.Success -> {
            val _menu = (menuRequest as FirebaseResponse.Success<Menu>).data
            val menu = _menu.filter(location = appState.getState().pickedLocation)
            var start = 0
            intervals += Interval(start, menu.shawarmas.size)
            start = intervals[0].end
            intervals += Interval(start, start + menu.snacks.size)
            start = intervals[1].end
            intervals += Interval(start, start + menu.sauces.size)
            start = intervals[2].end
            intervals += Interval(start, start + menu.extras.size)
            val (item, _) = getMenuItem(menu, carouselState.index, intervals)
            val allItems = menu.shawarmas + menu.snacks + menu.extras + menu.sauces

            val listState = rememberLazyListState()
            val isListAtTop by remember {
                derivedStateOf {
                    listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
                }
            }

            ModalBottomSheet(
                onDismissRequest = { sheetStateViewModel.setSheet(SheetType.None) },
                sheetState = sheetState,
                shape = MaterialTheme.shapes.large,
                sheetGesturesEnabled = isListAtTop,
                modifier = Modifier.padding(
                    start = 12.dp,
                    end = 12.dp,
                    bottom = paddings.calculateBottomPadding() ,
                    top = paddings.calculateTopPadding(),
                ),
                contentWindowInsets = { WindowInsets(0.dp, 0.dp, 0.dp, 8.dp) },
                dragHandle = {},
                containerColor = MaterialTheme.colorScheme.surface,
                scrimColor = Color.Black.copy(alpha = 0.95f),
            ) {
                Scaffold(
                    bottomBar = {
                        Column(
                            modifier = Modifier.padding(
                                start = windowSizeProvider.getEdgeSpacing(),
                                end = windowSizeProvider.getEdgeSpacing(),
                            )
                        ) {
                            CarouselIndicator(
                                totalDots = intervals.find {
                                    it.contains(carouselState.index)
                                }!!.let { it.end - it.start },
                                selectedIndex = intervals.find {
                                    it.contains(carouselState.index)
                                }!!.let { carouselState.index - it.start },
                                modifier = Modifier.padding(
                                    bottom = 8.dp,
                                    top = 6.dp,
                                )
                            )
                            if (item != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val _quantity = (carouselState.quantityMap[item.id] ?: 1)
                                    val _price = carouselState.priceMap[item.id]
                                    val _extras = carouselState.extrasMap[item.id]
                                    var _extrasPrice = 0f
                                    _extras?.map { item ->
                                        var _extra: MenuItem? = menu.extras.find { it.id == item.key }
                                        if (_extra == null) {
                                            _extra = menu.sauces.find { it.id == item.key }
                                        }
                                        if (_extra != null) {
                                            _extrasPrice += (_extra!!.sizes[0].price * item.value)
                                        }
                                    }
                                    val totalPrice = if (_price != null) {
                                        _quantity * (_price.price + _extrasPrice)
                                    } else {
                                        _quantity * (item.sizes[0].price + _extrasPrice)
                                    }
                                    QuantitySelector(
                                        quantity = carouselState.quantityMap[item.id] ?: 1,
                                        onQuantityChange = {
                                            carouselViewModel.setQuantity(item.id, it)
                                        },
                                        boxSize = 40.dp,
                                        iconSize = 20.dp,
                                        textWidth = 40.dp,
                                    )
                                    Button(
                                        onClick = {
                                            val selectedItem = allItems[carouselState.index]
                                            if (selectedItem is Shawarma) {
                                                val extras = carouselState.extrasMap[item.id]
                                                val list = listOf<ExtrasWithQuantity>().toMutableList()
                                                extras?.map { item ->
                                                    var extra: MenuItem? = menu.extras.find { it.id == item.key }
                                                    if (extra == null) {
                                                      extra = menu.sauces.find { it.id == item.key }
                                                    }
                                                    if (extra != null) {
                                                        list += ExtrasWithQuantity(
                                                            item = extra,
                                                            quantity = item.value,
                                                            itemId = extra.id,
                                                            price = extra.sizes[0]
                                                        )
                                                    }
                                                }
                                                val existingPrice = carouselState.priceMap[item.id]?.price
                                                val sizes = selectedItem.sizes.find {
                                                    it.price == existingPrice
                                                }
                                                val res = selectedItem.copy(
                                                    extras = list,
                                                    sizes = listOf(sizes ?: selectedItem.sizes[0]),
                                                )
                                                bucketViewModel.addDish(
                                                    res,
                                                    carouselState.quantityMap[selectedItem.id] ?: 1,
                                                    SizePrice(res.sizes[0].weight, totalPrice)
                                                )
                                            } else if (selectedItem is Snack) {
                                                val extras = carouselState.extrasMap[item.id]
                                                val list = listOf<ExtrasWithQuantity>().toMutableList()
                                                extras?.map { item ->
                                                    val extra: MenuItem? = menu.sauces.find { it.id == item.key }
                                                    if (extra != null) {
                                                        list += ExtrasWithQuantity(
                                                            item = extra,
                                                            quantity = item.value,
                                                            itemId = extra.id,
                                                            price = extra.sizes[0]
                                                        )
                                                    }
                                                }
                                                val existingPrice = carouselState.priceMap[item.id]?.price
                                                val sizes = selectedItem.sizes.find {
                                                    it.price == existingPrice
                                                }
                                                val res = selectedItem.copy(
                                                    sauces = list,
                                                    sizes = listOf(sizes ?: selectedItem.sizes[0]),
                                                )
                                                bucketViewModel.addDish(
                                                    res,
                                                    carouselState.quantityMap[selectedItem.id] ?: 1,
                                                    SizePrice(res.sizes[0].weight, totalPrice)
                                                )
                                            } else {
                                                bucketViewModel.addDish(
                                                    selectedItem,
                                                    carouselState.quantityMap[selectedItem.id] ?: 1,
                                                    SizePrice(_price?.weight ?: selectedItem.sizes[0].weight, totalPrice),
                                                )
                                            }
                                            sheetStateViewModel.setSheet(SheetType.None)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Black,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(
                                            start = windowSizeProvider.getEdgeSpacing(),
                                            end = windowSizeProvider.getEdgeSpacing(),
                                        ),
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp)
                                            .padding(start = 16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "$totalPrice руб.",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = Color.White,
                                                ),
                                                textAlign = TextAlign.Center,
                                            )
                                            Icon(
                                                painter = painterResource(R.drawable.bag),
                                                contentDescription = null,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    modifier = modifier.fillMaxHeight(.95f),
                ) { p ->
                    LazyRow (
                        modifier = Modifier
                            .padding(bottom = p.calculateBottomPadding())
                            .fillMaxWidth().fillMaxHeight(),
                        state = scrollState,
                        flingBehavior = snapState,
                    ) {
                        items(allItems.size) {
                            val item = allItems[it]
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.width(
                                    windowSizeProvider.getScreenDimensions().screenWidth - 24.dp
                                ),
                            ) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 3f)
                                    ) {
                                        SubcomposeAsyncImage(
                                            model = item!!.imageUrl,
                                            imageLoader = imageLoader,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            loading = {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CircularProgressIndicator()
                                                }
                                            },
                                            error = {
                                                Image(
                                                    painter = painterResource(R.drawable.placeholder_shawarma),
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(MaterialTheme.shapes.medium),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxSize(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                    ) {
                                                        if (item is Shawarma) {
                                                            TagsRow(
                                                                tags = item.tags,
                                                                modifier = Modifier.weight(1f)
                                                                    .fillMaxSize()
                                                            )
                                                        } else {
                                                            Spacer(
                                                                modifier = Modifier.weight(1f)
                                                                    .fillMaxSize()
                                                            )
                                                        }
                                                        val btnState = remember {
                                                            mutableStateOf(
                                                                if (true)
                                                                    HeartButtonState.ACTIVE
                                                                else
                                                                    HeartButtonState.IDLE
                                                            )
                                                        }
                                                        AnimatedHeartButton(
                                                            buttonState = btnState,
                                                            onToggle = { },
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color.White
                                                ).toSpanStyle()
                                            ) {
                                                append(item!!.title)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing(),
                                                top = 8.dp,
                                                bottom = 4.dp
                                            ),
                                        textAlign = TextAlign.Start,
                                    )
                                    if (item!!.description != null && item.description!!.isNotEmpty()) {
                                        Text(
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(
                                                    horizontal = windowSizeProvider.getEdgeSpacing()
                                                ),
                                            text = item.description!!,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color(0xFF999999),
                                                lineHeight = 20.sp,
                                            ),
                                            textAlign = TextAlign.Start,
                                        )
                                    }
                                    if (item.sizes.size > 1) {
                                        val priceSize = carouselState.priceMap[item.id]
                                        val price = if (priceSize != null) {
                                            priceSize.price
                                        } else {
                                            item.sizes[0].price
                                        }
                                        Card(
                                            modifier = Modifier
                                                .padding(
                                                    start = windowSizeProvider.getEdgeSpacing(),
                                                    end = windowSizeProvider.getEdgeSpacing(),
                                                    top = 16.dp
                                                )
                                                .fillMaxWidth(),
                                            shape = MaterialTheme.shapes.medium,
                                            border = BorderStroke(5.dp, Color.Transparent),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                                            ),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(5.dp)
                                                    .fillMaxWidth()
                                                    .background(
                                                        color = Color.Transparent,
                                                        shape = MaterialTheme.shapes.large
                                                    ),
                                            ) {
                                                item.sizes.map {
                                                    PriceItem(
                                                        price = it,
                                                        modifier = Modifier.weight(1f),
                                                        selected = it.price == price,
                                                        onClick = {
                                                            carouselViewModel.setSelectedPrice(
                                                                item.id,
                                                                it
                                                            )
                                                        },
                                                        measurementUnit = if (item is Snack) MeasurementUnit.PIECE else MeasurementUnit.GRAM
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (item is Shawarma) {
                                        Text(
                                            text = stringResource(R.string.extras),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            ),
                                            modifier = Modifier.padding(
                                                start = windowSizeProvider.getEdgeSpacing() * 2,
                                                top = 12.dp,
                                                bottom = 8.dp,
                                            )
                                        )
                                        Column(
                                            modifier = Modifier.padding(
                                                horizontal = windowSizeProvider.getEdgeSpacing()
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            menu.extras.map {
                                                CartItemCard(
                                                    dish = it,
                                                    quantity = carouselViewModel.getExtrasMap(item.id)[it.id]
                                                        ?: 0,
                                                    onQuantityChange = { index ->
                                                        carouselViewModel.setExtrasQuantity(
                                                            item.id,
                                                            it.id,
                                                            index
                                                        )
                                                    },
                                                    imageLoader = imageLoader,
                                                )
                                            }
                                        }
                                    }
                                    if (item is Shawarma || item is Snack) {
                                        Text(
                                            text = stringResource(R.string.sauces),
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            ),
                                            modifier = Modifier.padding(
                                                start = windowSizeProvider.getEdgeSpacing() * 2,
                                                top = 12.dp,
                                                bottom = 8.dp,
                                            )
                                        )
                                        Column(
                                            modifier = Modifier.padding(
                                                horizontal = windowSizeProvider.getEdgeSpacing()
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            menu.sauces.map {
                                                CartItemCard(
                                                    dish = it,
                                                    quantity = carouselViewModel.getExtrasMap(item.id)[it.id]
                                                        ?: 0,
                                                    onQuantityChange = { index ->
                                                        carouselViewModel.setExtrasQuantity(
                                                            item.id,
                                                            it.id,
                                                            index
                                                        )
                                                    },
                                                    imageLoader = imageLoader,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        is FirebaseResponse.Failure -> {

        }
        else -> {}
    }
}

fun getMenuItem(menu: Menu, index: Int, intervals: MutableList<Interval<Int>>): Pair<MenuItem?, List<MenuItem>> {
    val interval = intervals.find {
        it.contains(index)
    }!!
    val intervalIndex = intervals.indexOf(interval)
    val pair = when (intervalIndex) {
        0 -> Pair(menu.shawarmas[index], menu.shawarmas)
        1 -> Pair(menu.snacks[index - interval.start], menu.snacks)
        2 -> Pair(menu.sauces[index - interval.start], menu.sauces)
        3 -> Pair(menu.extras[index - interval.start], menu.extras)
        else -> Pair(null, emptyList())
    }
    return pair
}

@Composable
fun PriceItem(
    price: SizePrice,
    selected: Boolean,
    onClick: () -> Unit,
    measurementUnit: MeasurementUnit = MeasurementUnit.GRAM,
    modifier: Modifier = Modifier,
) {
    var text = "${price.weight} г"
    if (measurementUnit == MeasurementUnit.PIECE) {
        text = "${price.weight} шт"
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .background(
                color = if (selected) Color.Black else Color.Transparent,
                shape = MaterialTheme.shapes.small
            ).clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Text(
            text = "${price.price} руб.",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            ),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 4.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}


@Composable
fun CartItemCard(
    dish: MenuItem,
    quantity: Int,
    imageLoader: ImageLoader,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card (
        modifier = modifier.fillMaxWidth().height(75.dp),
        colors = CardDefaults.cardColors().copy(containerColor = Color.Transparent),
        shape = MaterialTheme.shapes.medium
    ) {
        Row {
            SubcomposeAsyncImage (
                model = dish.imageUrl,
                imageLoader = imageLoader,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier
                            .size(70.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                },
                error = {
                    Image(
                        painter = painterResource(R.drawable.placeholder_shawarma),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(70.dp),
                    )
                },
                modifier = Modifier.size(70.dp).clip(MaterialTheme.shapes.medium)
            )
            Row(
                modifier = Modifier.fillMaxSize().padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                var text = "${dish.sizes[0].weight} г"
                if (dish is Snack) {
                    if (dish.measurementUnit == MeasurementUnit.PIECE) {
                        text = "${dish.sizes[0].weight} шт"
                    }
                }

                val priceTag = "+ ${dish.sizes[0].price} руб."
                val annotatedString = buildAnnotatedString {
                    append("${dish.title}, $text  ")
                    appendInlineContent("price", "[price]")
                }
                val inlineContent = mapOf(
                    "price" to InlineTextContent(
                        Placeholder(
                            width = 80.sp,
                            height = 16.sp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        )
                    ) {
                        Text(
                            text = priceTag,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.W500,
                                color = Color(0xFF999999)
                            )
                        )
                    }
                )
                Column(
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = annotatedString,
                        inlineContent = inlineContent,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        ),
                        overflow = TextOverflow.Clip,
                    )
                }
                Column(
//                    modifier = Modifier.width(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (quantity == 0) {
                        Box(
                            modifier = Modifier.size(30.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = MaterialTheme.shapes.small
                                ).clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() },
                                    onClick = {
                                        onQuantityChange(0)
                                    }
                                )
                        )
                    } else {
                        FilledQuantitySelector(
                            quantity = quantity,
                            onQuantityChange = onQuantityChange,
                            minValue = 0,
                            boxSize = 30.dp,
                            iconSize = 14.dp,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}