package com.example.bbshapp.ui.main.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.ImageLoader
import coil3.compose.SubcomposeAsyncImage
import com.example.bbshapp.R
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.MeasurementUnit
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.Snack
import com.example.bbshapp.domain.models.Tags
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.carousel_screen.viewmodel.CarouselViewModel
import com.example.bbshapp.ui.components.AnimatedHeartButton
import com.example.bbshapp.ui.components.HeartButtonState
import com.example.bbshapp.ui.main.viewmodel.MainScreenViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import com.example.bbshapp.ui.utils.RequestState
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch


@Composable
fun MenuScreen(
    viewModel: MainScreenViewModel,
    bucketViewModel: BucketViewModel,
    profileViewModel: ProfileViewModel,
    sheetStateViewModel: SheetStateViewModel,
    carouselViewModel: CarouselViewModel,
    imageLoader: ImageLoader,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()
    val appState = entryPoint.appState()
    val coroutineScope = rememberCoroutineScope()

    val menuRequest by viewModel.menu.collectAsState()
    val profileRequest by profileViewModel.getUser.collectAsState()

    val listState = rememberLazyListState()
    val menuItems = stringArrayResource(R.array.nav_buttons)
    val sectionStartIndexes: MutableList<Int> = mutableListOf()
    val density = LocalDensity.current
    val headerHeight = remember { mutableIntStateOf(0) }

    val selectedIndex by remember {
        derivedStateOf {
            val visibleIndex = listState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.offset >= headerHeight.intValue + 70 }
                ?.index ?: listState.firstVisibleItemIndex

            sectionStartIndexes.indexOfLast { it <= visibleIndex - 1}
        }
    }
    val onAddClick = { it: MenuItem ->
        bucketViewModel.addDish(
            it,
            1,
            it.sizes[0],
        )
    }
    val state = getRequestState(
        menuRequest = menuRequest,
        profileRequest = profileRequest,
    )
    when (state) {
        RequestState.PENDING -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        RequestState.READY -> {
            val _menu = (menuRequest as FirebaseResponse.Success<Menu>).data
            val menu = _menu.filter(location = appState.getState().pickedLocation)

            val user = (profileRequest as FirebaseResponse.Success<User?>).data

            sectionStartIndexes += 0
            sectionStartIndexes += sectionStartIndexes.last() + menu.shawarmas.size + 3
            sectionStartIndexes += sectionStartIndexes.last() + menu.snacks.size + 1
            sectionStartIndexes += sectionStartIndexes.last() + menu.sauces.size + 1
            LazyColumn(
                modifier = modifier,
                state = listState,
            ) {
                item {
                    LocationButton(
                        modifier =  Modifier.fillMaxWidth()
                            .padding(
                                start = windowSizeProvider.getEdgeSpacing(),
                                end = windowSizeProvider.getEdgeSpacing(),
                                bottom = 5.dp,
                            ),
                        onClick = {
                            navController.navigate(GraphRoutes.PickLocation.route)
                        },
                        location = appState.getState().pickedLocation.title,
                    )
                }
                stickyHeader {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth()
                            .background(color = MaterialTheme.colorScheme.primaryContainer)
                            .onGloballyPositioned {
                                headerHeight.intValue = with(density) {
                                    it.size.height
                                }
                            },
                    ) {
                        item {
                            VerticalDivider(thickness = windowSizeProvider.getEdgeSpacing())
                        }
                        items(menuItems.size) { index ->
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        listState.scrollToItem(
                                            sectionStartIndexes[index],
                                            -headerHeight.value
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor =
                                    if (index != selectedIndex)
                                        MaterialTheme.colorScheme.secondaryContainer
                                    else
                                        Color.Black
                                ),
                                contentPadding = PaddingValues(
                                    top = ButtonDefaults.ContentPadding.calculateTopPadding(),
                                    bottom = ButtonDefaults.ContentPadding.calculateBottomPadding(),
                                    start = 15.dp,
                                    end = 15.dp,
                                ),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Text(
                                    text = menuItems[index],
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    ),
                                )
                            }
                            if (index != menuItems.size-1) {
                                VerticalDivider(thickness = 14.dp)
                            }
                        }
                        item {
                            VerticalDivider(thickness = windowSizeProvider.getEdgeSpacing())
                        }
                    }
                    HorizontalDivider(
                        thickness = 10.dp,
                        color = MaterialTheme.colorScheme.primaryContainer
                    )
                }
                items(menu.shawarmas.size) { index ->
                    val item = menu.shawarmas[index]
                    MenuItemCard(
                        menuItem = item,
                        isFavourite = user?.favourites?.contains(item.id) == true,
                        modifier = Modifier.fillMaxWidth()
                            .padding(
                                bottom = 12.dp,
                                start = windowSizeProvider.getEdgeSpacing(),
                                end = windowSizeProvider.getEdgeSpacing(),
                            ),
                        imageLoader = imageLoader,
                        onClick = {
                            carouselViewModel.setSelectedIndex(index)
                            sheetStateViewModel.setSheet(SheetType.MenuCarousel)
                        },
                        onHeartClick = { isFavourite, id ->
                            if (user != null) {
                                val list = user.favourites.toMutableList()
                                if (!isFavourite) {
                                    list += id
                                } else {
                                    list -= id
                                }
                                profileViewModel.updateProfileFavourites(user.id, list)
                            }
                        },
                        onAddClick = {onAddClick(menu.shawarmas[index])},
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.snacks),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(
                            start = windowSizeProvider.getEdgeSpacing(),
                            top = 16.dp,
                            bottom = 16.dp,
                        )
                    )
                }
                items(menu.snacks.size) { index ->
                    MenuItemCard(
                        menuItem = menu.snacks[index],
                        isFavourite = true,
                        modifier = Modifier.fillMaxWidth()
                            .padding(
                                bottom = 12.dp,
                                start = windowSizeProvider.getEdgeSpacing(),
                                end = windowSizeProvider.getEdgeSpacing(),
                            ),
                        imageLoader = imageLoader,
                        onClick = {
                            carouselViewModel.setSelectedIndex(
                                index+menu.shawarmas.size
                            )
                            sheetStateViewModel.setSheet(SheetType.MenuCarousel)
                        },
                        onHeartClick = { isFavourite, id ->

                        },
                        onAddClick = {onAddClick(menu.snacks[index])},
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.sauces),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(
                            start = windowSizeProvider.getEdgeSpacing(),
                            top = 16.dp,
                            bottom = 16.dp,
                        )
                    )
                }
                items(menu.sauces.size) { index ->
                    MenuItemCard(
                        menuItem = menu.sauces[index],
                        isFavourite = true,
                        modifier = Modifier.fillMaxWidth()
                            .padding(
                                bottom = 12.dp,

                                start = windowSizeProvider.getEdgeSpacing(),
                                end = windowSizeProvider.getEdgeSpacing(),
                            ),
                        imageLoader = imageLoader,
                        onClick = {
                            carouselViewModel.setSelectedIndex(
                                index+menu.shawarmas.size+menu.snacks.size
                            )
                            sheetStateViewModel.setSheet(SheetType.MenuCarousel)
                        },
                        onHeartClick = { isFavourite, id ->

                        },
                        onAddClick = {onAddClick(menu.sauces[index])},
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.extras),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(
                            start = windowSizeProvider.getEdgeSpacing(),
                            top = 16.dp,
                            bottom = 16.dp,
                        )
                    )
                }
                items(menu.extras.size) { index ->
                    MenuItemCard(
                        menuItem = menu.extras[index],
                        isFavourite = true,
                        modifier = Modifier.fillMaxWidth()
                            .padding(
                                bottom = 12.dp,

                                start = windowSizeProvider.getEdgeSpacing(),
                                end = windowSizeProvider.getEdgeSpacing(),
                            ),
                        imageLoader = imageLoader,
                        onClick = {
                            carouselViewModel.setSelectedIndex(
                                index+menu.shawarmas.size+menu.snacks.size+menu.sauces.size
                            )
                            sheetStateViewModel.setSheet(SheetType.MenuCarousel)
                        },
                        onHeartClick = { isFavourite, id ->

                        },
                        onAddClick = {onAddClick(menu.extras[index])},
                    )
                }
            }
        }
        RequestState.ERROR -> {

        }
        else -> {}
    }
}

fun getRequestState(
    menuRequest: FirebaseResponse<Menu>,
    profileRequest: FirebaseResponse<User?>
): RequestState {
    if (menuRequest is FirebaseResponse.Loading ||
        profileRequest is FirebaseResponse.Loading) {
        return RequestState.PENDING
    }
    if (menuRequest is FirebaseResponse.Failure ||
        profileRequest is FirebaseResponse.Failure) {
        return RequestState.ERROR
    }
    if (menuRequest is FirebaseResponse.Success &&
        profileRequest is FirebaseResponse.Success) {
        return RequestState.READY
    }
    return RequestState.PENDING
}


@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun MenuItemCard(
    menuItem: MenuItem,
    imageLoader: ImageLoader,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onAddClick: () -> Unit,
    onHeartClick: (isFavourite: Boolean, id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val btnState = remember { mutableStateOf(
        if (isFavourite)
            HeartButtonState.ACTIVE
        else
            HeartButtonState.IDLE
    ) }
    Card(
        modifier = modifier.clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
            onClick = onClick
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                SubcomposeAsyncImage (
                    model = menuItem.imageUrl,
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
                    modifier = Modifier.align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        if (menuItem is Shawarma) {
                            TagsRow(
                                tags = menuItem.tags,
                                modifier = Modifier.weight(1f).fillMaxSize()
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f).fillMaxSize())
                        }
                        Box(
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .clip(MaterialTheme.shapes.medium),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedHeartButton(
                                buttonState = btnState,
                                onToggle = {
                                    onHeartClick(isFavourite, menuItem.id)
                                },
                            )
                        }
                    }
                }
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(
                            top = 10.dp,
                            start = 16.dp,
                        ),
                    verticalAlignment = Alignment.Bottom
                ) {
                    var text = "${menuItem.sizes[0].weight} г"
                    if (menuItem is Snack) {
                        if (menuItem.measurementUnit == MeasurementUnit.PIECE) {
                            text = "${menuItem.sizes[0].weight} шт"
                        }
                    }

                    val priceTag = text
                    val annotatedString = buildAnnotatedString {
                        withStyle(
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            ).toSpanStyle()
                        ) {
                            append("${menuItem.title}  ")
                        }
                        appendInlineContent("price", "[price]")
                    }
                    val inlineContent = mapOf(
                        "price" to InlineTextContent(
                            Placeholder(
                                width = 80.sp,
                                height = 15.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                            )
                        ) {
                            Text(
                                text = priceTag,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.W500,
                                    color = Color(0xFF999999)
                                )
                            )
                        }
                    )
                    Text(
                        text = annotatedString,
                        inlineContent = inlineContent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                        textAlign = TextAlign.Start,
                    )
                }
                if (menuItem.description != null && menuItem.description!!.isNotEmpty()) {
                    Text(
                        modifier = Modifier.fillMaxWidth()
                            .padding(
                                top = 5.dp,
                                start = 16.dp,
                                end = 16.dp,
                            ),
                        text = menuItem.description!!,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF999999),
                            lineHeight = 20.sp,
                        ),
                        textAlign = TextAlign.Start,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(
                            top = 8.dp,
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val text =
                        if (menuItem.sizes.size == 1) {
                            "${menuItem.sizes[0].price} руб."
                        } else {
                            "от ${menuItem.sizes[0].price} руб."
                        }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        ),
                        textAlign = TextAlign.Start,
                    )
                    Box(
                        modifier = Modifier
                            .size(35.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(Color.Black)
                            .clickable(
                                onClick = onAddClick
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.plus),
                            contentDescription = "Add",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagsRow(
    tags: Tags,
    modifier: Modifier = Modifier
){
    FlowRow(
        modifier = modifier,
    ) {
        if (tags.new) {
            Box(
                modifier = Modifier
                    .height(40.dp).padding(end = 8.dp, bottom = 8.dp)
                    .background(
                        color = Color(0xFFc570ff),
                        shape = MaterialTheme.shapes.small
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.new_tag),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }
        }
        if (tags.top) {
            Box(
                modifier = Modifier
                    .height(40.dp).padding(end = 8.dp, bottom = 8.dp)
                    .background(
                        color = Color(0xFF3d97e5),
                        shape = MaterialTheme.shapes.small
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.top_tag),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }
        }
        if (tags.spicy) {
            Box(
                modifier = Modifier
                    .height(40.dp).padding(end = 8.dp, bottom = 8.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFfd8721), Color(0xFFff4d27))
                        ),
                        shape = MaterialTheme.shapes.small
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.spicy_tag),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }
        }
    }
}

@Composable
fun LocationButton(
    modifier: Modifier,
    location: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Icon(
            painter = painterResource(R.drawable.pin),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.height(
                MaterialTheme.typography.titleMedium.fontSize.value.dp
            ).padding(end = 3.dp)
        )
        Text(
            text = location,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.White,
            ),
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}