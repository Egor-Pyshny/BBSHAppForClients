package com.example.bbshapp.ui.bucket.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil3.ImageLoader
import coil3.compose.SubcomposeAsyncImage
import com.example.bbshapp.R
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.MeasurementUnit
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.Snack
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.authSheet.viewmodel.AuthSheetViewModel
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.components.DottedLine
import com.example.bbshapp.ui.components.DropdownTrailingIcon
import com.example.bbshapp.ui.components.QuantitySelector
import com.example.bbshapp.ui.main.ui.LocationButton
import com.example.bbshapp.ui.main.viewmodel.MainScreenViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import com.example.bbshapp.ui.utils.PhoneVisualTransformation
import com.example.bbshapp.utils.FirebaseResponse
import com.razzaghi.compose_loading_dots.LoadingScaly
import dagger.hilt.android.EntryPointAccessors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BucketScreen(
    bucketViewModel: BucketViewModel,
    authSheetViewModel: AuthSheetViewModel,
    sheetStateViewModel: SheetStateViewModel,
    menuViewModel: MainScreenViewModel,
    profileViewModel: ProfileViewModel,
    imageLoader: ImageLoader,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()
    val appState = entryPoint.appState()
    val bucketState by bucketViewModel.bucket.collectAsState()
    val makeOrderState by bucketViewModel.makeOrderStatus.collectAsState()
    val isLoggedIn by authSheetViewModel.isSignedIn().collectAsState(initial = false)
    val menuRequest by menuViewModel.menu.collectAsState()
    val userState by profileViewModel.uiState.collectAsState()
    var secondStep by remember { mutableStateOf(false) }
    var showCleanBucketDialog by remember { mutableStateOf(false) }
    var showFillAllDialog by remember { mutableStateOf(false) }
    var showBanDialog by remember { mutableStateOf(false) }
    val bucketModalSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    )
    val timeOptions = stringArrayResource(R.array.time_options)
    val paymentMethods = stringArrayResource(R.array.payment_methods)

    var timeExpanded by remember { mutableStateOf(false) }
    var paymentExpanded by remember { mutableStateOf(false) }
    val paymentTextFieldState = rememberTextFieldState()
    val timeTextFieldState = rememberTextFieldState()

    ModalBottomSheet(
        shape = MaterialTheme.shapes.medium.copy(
            bottomEnd = CornerSize(0),
            bottomStart = CornerSize(0),
        ),
        onDismissRequest = { sheetStateViewModel.setSheet(SheetType.None) },
        sheetState = bucketModalSheetState,
        sheetGesturesEnabled = false,
        dragHandle = {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(color = if (makeOrderState is FirebaseResponse.Loading)
                            Color.Black.copy(alpha = 0.7f)
                        else
                            Color.Transparent
                    )
            ) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).zIndex(10f)
                        .padding(
                            end = windowSizeProvider.getEdgeSpacing(),
                            top = 8.dp,
                            bottom = 8.dp,
                        ).background(Color.Black, RoundedCornerShape(100))
                        .clickable {
                            if (secondStep) {
                                secondStep = false
                            } else {
                                sheetStateViewModel.setSheet(SheetType.None)
                            }
                        },
                ) {
                    Icon(
                        modifier = Modifier.padding(4.dp),
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
                if (!secondStep) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).zIndex(10f)
                            .padding(
                                end = windowSizeProvider.getEdgeSpacing() + 42.dp,
                                top = 8.dp,
                                bottom = 8.dp,
                            ).background(Color.Black, RoundedCornerShape(100))
                            .clickable {
                                showCleanBucketDialog = true
                            },
                    ) {
                        Icon(
                            modifier = Modifier.padding(4.dp),
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear",
                            tint = Color.White
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.5f),
    ) {
        when (menuRequest) {
            is FirebaseResponse.Loading -> {}
            is FirebaseResponse.Success -> {
                Scaffold(
                    bottomBar = {
                        if (bucketState.dishes.isNotEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth()
                                    .background(color = if (makeOrderState is FirebaseResponse.Loading)
                                        Color.Black.copy(alpha = 0.7f)
                                    else
                                        Color.Transparent
                                    )
                            ) {
                                Button(
                                    onClick = {
                                        if (!secondStep) {
                                            if (!isLoggedIn || userState.user == null) {
                                                sheetStateViewModel.setSheet(SheetType.Auth)
                                            } else {
                                                secondStep = true
                                                bucketViewModel.setName(userState.user!!.name ?: "")
                                                bucketViewModel.setPhone(userState.user!!.phone)
                                            }
                                        } else {
                                            if (
                                                bucketState.phone.isNotEmpty() &&
                                                bucketState.payment.isNotEmpty() &&
                                                bucketState.time.isNotEmpty() &&
                                                bucketState.name.isNotEmpty()
                                            ) {
                                                if (!isLoggedIn || userState.user == null) {
                                                    sheetStateViewModel.setSheet(SheetType.Auth)
                                                } else {
                                                    if (userState.user!!.banned) {
                                                        showBanDialog = true
                                                    } else {
                                                        bucketViewModel.makeOrder(
                                                            Order(
                                                                userId = userState.user!!.id,
                                                                locationId = appState.getState().pickedLocation.id,
                                                                locationName = appState.getState().pickedLocation.title,
                                                                phone = bucketState.phone,
                                                                name = bucketState.name,
                                                                time = bucketState.time,
                                                                payment = bucketState.payment,
                                                                comment = bucketState.comment,
                                                                dishes = bucketState.dishes
                                                            )
                                                        )
                                                    }
                                                }
                                            } else {
                                                showFillAllDialog = true
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xff1a73e9),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(
                                        top = ButtonDefaults.ContentPadding.calculateTopPadding() + 5.dp,
                                        bottom = ButtonDefaults.ContentPadding.calculateBottomPadding() + 5.dp,
                                        start = windowSizeProvider.getEdgeSpacing(),
                                        end = windowSizeProvider.getEdgeSpacing(),
                                    ),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            top = 5.dp,
                                            bottom = 20.dp,
                                            start = windowSizeProvider.getEdgeSpacing(),
                                            end = windowSizeProvider.getEdgeSpacing()
                                        )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (!secondStep)
                                                stringResource(R.string.continue_text_order)
                                            else
                                                stringResource(R.string.finish_order),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 20.sp
                                            ),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier.matchParentSize()
                                        .background(color = if (makeOrderState is FirebaseResponse.Loading)
                                            Color.Black.copy(alpha = 0.7f)
                                        else
                                            Color.Transparent
                                        )
                                ) {}
                            }
                        }
                    },
                    modifier = modifier.fillMaxHeight(.92f),
                ) { p ->
                    Box(modifier = modifier.fillMaxSize()) {
                        val data = (menuRequest as FirebaseResponse.Success<Menu>).data
                        if (!secondStep) {
                            if (bucketState.dishes.isEmpty()) {
                                Column(
                                    modifier = Modifier.padding(
                                        bottom = p.calculateBottomPadding(),
                                        start = windowSizeProvider.getEdgeSpacing(),
                                        end = windowSizeProvider.getEdgeSpacing(),
                                    ).fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            bottom = p.calculateBottomPadding(),
                                            start = windowSizeProvider.getEdgeSpacing(),
                                            end = windowSizeProvider.getEdgeSpacing(),
                                        ).fillMaxHeight().fillMaxWidth(.8f),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.bag),
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(140.dp)
                                                .padding(bottom = 25.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.empty_bucket_title),
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            text = stringResource(R.string.empty_bucket_description),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Normal,
                                                color = Color.White
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Center,
                                        )
                                        Button(
                                            onClick = {
                                                sheetStateViewModel.setSheet(SheetType.None)
                                                navController.navigate(GraphRoutes.MainScreen.route)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xff1a73e9),
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(
                                                top = ButtonDefaults.ContentPadding.calculateTopPadding() + 5.dp,
                                                bottom = ButtonDefaults.ContentPadding.calculateBottomPadding() + 5.dp,
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing(),
                                            ),
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    top = 20.dp,
                                                )
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.open_bucket),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        color = Color.White,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 20.sp
                                                    ),
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.padding(
                                        bottom = p.calculateBottomPadding(),
                                    ),
                                    state = listState,
                                ) {
                                    item {
                                        Button(
                                            onClick = { navController.navigate(GraphRoutes.PickLocation.route) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            ),
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = modifier.fillMaxWidth()
                                                .padding(
                                                    start = windowSizeProvider.getEdgeSpacing(),
                                                    end = windowSizeProvider.getEdgeSpacing(),
                                                )
                                        ) {
                                            Text(
                                                text = stringResource(R.string.only_pick_up),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = Color.White,
                                                ),
                                                textAlign = TextAlign.Start,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                        }
                                        LocationButton(
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(
                                                    top = if (windowSizeProvider.isMediumHeight) 0.dp else 5.dp,
                                                    start = windowSizeProvider.getEdgeSpacing(),
                                                    end = windowSizeProvider.getEdgeSpacing(),
                                                    bottom = if (windowSizeProvider.isMediumHeight) 5.dp else 10.dp,
                                                ),
                                            onClick = {
                                                navController.navigate(GraphRoutes.PickLocation.route)
                                            },
                                            location = appState.getState().pickedLocation.title,
                                        )
                                    }
                                    items(bucketState.dishes.size) { index ->
                                        CartItemCard(
                                            dish = bucketState.dishes[index].dish,
                                            quantity = bucketState.dishes[index].quantity,
                                            onQuantityChange = {
                                                bucketViewModel.addDish(
                                                    bucketState.dishes[index].dish,
                                                    quantity = it
                                                )
                                            },
                                            imageLoader = imageLoader,
                                        )
                                        if (index != bucketState.dishes.size - 1) {
                                            DottedLine(
                                                modifier = Modifier.padding(
                                                    horizontal = windowSizeProvider.getEdgeSpacing(),
                                                    vertical = 2.dp
                                                ).fillMaxWidth()
                                            )
                                        }
                                    }
                                    item {
                                        Text(
                                            text = stringResource(R.string.add_to_order),
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            ),
                                            modifier = Modifier.padding(
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                top = 20.dp,
                                                bottom = 16.dp,
                                            )
                                        )
                                        LazyRow(
                                            modifier = Modifier.padding(
                                                bottom = 24.dp,
                                            )
                                        ) {
                                            items(data.extras.size) { index ->
                                                if (index == 0)
                                                    VerticalDivider(thickness = 16.dp)
                                                AddToOrderItem(
                                                    dish = data.extras[index],
                                                    imageLoader = imageLoader,
                                                    modifier = Modifier
                                                        .width(114.dp)
                                                        .background(
                                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                                            shape = MaterialTheme.shapes.medium
                                                        ).clickable(
                                                            indication = null,
                                                            interactionSource = remember { MutableInteractionSource() },
                                                            onClick = {
                                                                bucketViewModel.addDish(
                                                                    data.extras[index],
                                                                    1,
                                                                    data.extras[index].sizes[0]
                                                                )
                                                            }
                                                        )
                                                )
                                                VerticalDivider(thickness = 16.dp)
                                            }
                                            items(data.sauces.size) { index ->
                                                AddToOrderItem(
                                                    dish = data.sauces[index],
                                                    imageLoader = imageLoader,
                                                    modifier = Modifier
                                                        .width(114.dp)
                                                        .background(
                                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                                            shape = MaterialTheme.shapes.medium
                                                        ).clickable(
                                                            indication = null,
                                                            interactionSource = remember { MutableInteractionSource() },
                                                            onClick = {
                                                                bucketViewModel.addDish(
                                                                    data.sauces[index],
                                                                    1,
                                                                    data.extras[index].sizes[0]
                                                                )
                                                            }
                                                        )
                                                )
                                                VerticalDivider(thickness = 16.dp)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    top = 5.dp,
                                                    bottom = 20.dp,
                                                    start = windowSizeProvider.getEdgeSpacing(),
                                                    end = windowSizeProvider.getEdgeSpacing()
                                                ).background(
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    shape = MaterialTheme.shapes.medium,
                                                )
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth().padding(
                                                    top = ButtonDefaults.ContentPadding.calculateTopPadding() + 5.dp,
                                                    bottom = ButtonDefaults.ContentPadding.calculateBottomPadding() + 5.dp,
                                                    start = windowSizeProvider.getEdgeSpacing(),
                                                    end = windowSizeProvider.getEdgeSpacing(),
                                                ),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                val price =
                                                    bucketState.dishes.sumOf { it.price.price.toDouble() * it.quantity }
                                                Text(
                                                    text = stringResource(R.string.total_price),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        color = Color.White,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 20.sp
                                                    ),
                                                    textAlign = TextAlign.Center,
                                                )
                                                Text(
                                                    text = "$price руб.",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        color = Color.White,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 20.sp
                                                    ),
                                                    textAlign = TextAlign.Center,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.padding(
                                    bottom = p.calculateBottomPadding(),
                                ),
                                state = listState,
                            ) {
                                item {
                                    Button(
                                        onClick = { navController.navigate(GraphRoutes.PickLocation.route) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        ),
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = modifier.fillMaxWidth()
                                            .padding(
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing(),
                                            )
                                    ) {
                                        Text(
                                            text = stringResource(R.string.only_pick_up),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = Color.White,
                                            ),
                                            textAlign = TextAlign.Start,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                    }
                                    LocationButton(
                                        modifier = Modifier.fillMaxWidth()
                                            .padding(
                                                top = if (windowSizeProvider.isMediumHeight) 0.dp else 5.dp,
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing(),
                                                bottom = if (windowSizeProvider.isMediumHeight) 10.dp else 15.dp,
                                            ),
                                        onClick = {
                                            navController.navigate(GraphRoutes.PickLocation.route)
                                        },
                                        location = appState.getState().pickedLocation.title,
                                    )
                                    Card(
                                        modifier = Modifier.fillMaxWidth()
                                            .padding(
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing(),
                                                bottom = 10.dp
                                            )
                                    ) {
                                        TextField(
                                            value = bucketState.name,
                                            onValueChange = { bucketViewModel.setName(it) },
                                            modifier = Modifier
                                                .fillMaxWidth(),
                                            colors = TextFieldDefaults.colors().copy(
                                                cursorColor = Color(0xff1a73e9),
                                                unfocusedIndicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                focusedIndicatorColor = MaterialTheme.colorScheme.primaryContainer
                                            ),
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                                color = Color.White,
                                            ),
                                            label = {
                                                Text(
                                                    text = "Имя",
                                                    color = Color(0xFF999999),
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            },
                                            singleLine = true,
                                        )
                                        TextField(
                                            value = bucketState.phone,
                                            onValueChange = { bucketViewModel.setPhone(it) },
                                            modifier = Modifier
                                                .fillMaxWidth(),
                                            colors = TextFieldDefaults.colors().copy(
                                                cursorColor = Color(0xff1a73e9),
                                                unfocusedIndicatorColor = Color.Transparent,
                                                focusedIndicatorColor = Color.Transparent,
                                            ),
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                                color = Color.White,
                                            ),
                                            visualTransformation = PhoneVisualTransformation(
                                                mask = "+XXX (XX) XXX-XX-XX",
                                                maskNumber = 'X',
                                            ),
                                            label = {
                                                Text(
                                                    text = "Ваш номер телефона",
                                                    color = Color(0xFF999999),
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            },
                                            singleLine = true,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier.padding(
                                            bottom = 10.dp
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    start = 32.dp,
                                                )
                                                .zIndex(10f)
                                        ) {
                                            Text(
                                                text = "Через сколько минут заберёте?",
                                                fontSize = 14.sp
                                            )
                                        }
                                        ExposedDropdownMenuBox(
                                            expanded = timeExpanded,
                                            onExpandedChange = { timeExpanded = it },
                                            modifier = Modifier.fillMaxWidth().padding(
                                                top = 10.dp,
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing(),
                                            ),
                                        ) {
                                            OutlinedTextField(
                                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                                state = timeTextFieldState,
                                                shape = MaterialTheme.shapes.medium,
                                                readOnly = true,
                                                lineLimits = TextFieldLineLimits.SingleLine,
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Default.Timer,
                                                        contentDescription = "Comment"
                                                    )
                                                },
                                                trailingIcon = { DropdownTrailingIcon(expanded = timeExpanded) },
                                                colors = ExposedDropdownMenuDefaults.textFieldColors(
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent,
                                                    disabledIndicatorColor = Color.Transparent,
                                                    errorIndicatorColor = Color.Transparent,
                                                )
                                            )
                                            ExposedDropdownMenu(
                                                expanded = timeExpanded,
                                                onDismissRequest = { timeExpanded = false },
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                            ) {
                                                timeOptions.forEach { option ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                option,
                                                                style = MaterialTheme.typography.bodyLarge
                                                            )
                                                        },
                                                        onClick = {
                                                            timeTextFieldState.setTextAndPlaceCursorAtEnd(
                                                                option
                                                            )
                                                            bucketViewModel.setTime(option)
                                                            timeExpanded = false
                                                        },
                                                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Box {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    start = 32.dp,
                                                )
                                                .zIndex(10f)
                                        ) {
                                            Text(
                                                text = "Выберите способ оплаты",
                                                fontSize = 14.sp
                                            )
                                        }
                                        ExposedDropdownMenuBox(
                                            expanded = paymentExpanded,
                                            onExpandedChange = { paymentExpanded = it },
                                            modifier = Modifier.fillMaxWidth().padding(
                                                top = 10.dp,
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing(),
                                            ),
                                        ) {
                                            TextField(
                                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                                state = paymentTextFieldState,
                                                shape = MaterialTheme.shapes.medium,
                                                readOnly = true,
                                                lineLimits = TextFieldLineLimits.SingleLine,
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Default.CreditCard,
                                                        contentDescription = "Comment"
                                                    )
                                                },
                                                trailingIcon = { DropdownTrailingIcon(expanded = paymentExpanded) },
                                                colors = ExposedDropdownMenuDefaults.textFieldColors(
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent,
                                                    disabledIndicatorColor = Color.Transparent,
                                                    errorIndicatorColor = Color.Transparent,
                                                )
                                            )
                                            ExposedDropdownMenu(
                                                expanded = paymentExpanded,
                                                onDismissRequest = { paymentExpanded = false },
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                            ) {
                                                paymentMethods.forEach { option ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                option,
                                                                style = MaterialTheme.typography.bodyLarge
                                                            )
                                                        },
                                                        onClick = {
                                                            paymentTextFieldState.setTextAndPlaceCursorAtEnd(
                                                                option
                                                            )
                                                            bucketViewModel.setPayment(option)
                                                            paymentExpanded = false
                                                        },
                                                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    TextField(
                                        modifier = Modifier.fillMaxWidth().padding(
                                            top = 20.dp,
                                            start = windowSizeProvider.getEdgeSpacing(),
                                            end = windowSizeProvider.getEdgeSpacing(),
                                        ),
                                        value = bucketState.comment,
                                        onValueChange = {
                                            bucketViewModel.setComment(it)
                                        },
                                        placeholder = {
                                            Text(
                                                text = "Комментарий к заказу",
                                                fontSize = 16.sp,
                                            )
                                        },
                                        maxLines = 5,
                                        shape = MaterialTheme.shapes.medium,
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Comment,
                                                contentDescription = "Comment"
                                            )
                                        },
                                        colors = ExposedDropdownMenuDefaults.textFieldColors(
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            disabledIndicatorColor = Color.Transparent,
                                            errorIndicatorColor = Color.Transparent,
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                top = 50.dp,
                                                bottom = 20.dp,
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing()
                                            ).background(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = MaterialTheme.shapes.medium,
                                            )
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth().padding(
                                                top = ButtonDefaults.ContentPadding.calculateTopPadding() + 5.dp,
                                                bottom = ButtonDefaults.ContentPadding.calculateBottomPadding() + 5.dp,
                                                start = windowSizeProvider.getEdgeSpacing(),
                                                end = windowSizeProvider.getEdgeSpacing(),
                                            ),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            val price =
                                                bucketState.dishes.sumOf { it.price.price.toDouble() * it.quantity }
                                            Text(
                                                text = stringResource(R.string.total_price),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 20.sp
                                                ),
                                                textAlign = TextAlign.Center,
                                            )
                                            Text(
                                                text = "$price руб.",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 20.sp
                                                ),
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        when (makeOrderState) {
                            is FirebaseResponse.Failure -> {

                            }
                            is FirebaseResponse.Loading -> {
                                Box(
                                    modifier = modifier.fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.7f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                            is FirebaseResponse.Success -> {
                                bucketViewModel.clearOrderStatus()
                                bucketViewModel.clearBucket()
                                sheetStateViewModel.setSheet(SheetType.None)
                            }
                            else -> {}
                        }
                    }
                }
            }
            is FirebaseResponse.Failure -> {

            }
        }
    }
    if (showCleanBucketDialog) {
        AlertDialog(
            onDismissRequest = { showCleanBucketDialog = false },
            title = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.app_name_ru),
                    textAlign = TextAlign.Center,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.confirm_clearing_bucket),
                    textAlign = TextAlign.Center,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        bucketViewModel.clearBucket()
                        showCleanBucketDialog = false
                    },
                ) {
                    Text(text = stringResource(R.string.ok_text))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCleanBucketDialog = false }
                ) {
                    Text("Отменить")
                }
            }
        )
    }
    if (showFillAllDialog) {
        AlertDialog(
            onDismissRequest = { showFillAllDialog = false },
            title = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.app_name_ru),
                    textAlign = TextAlign.Center,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.fill_all),
                    textAlign = TextAlign.Center,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFillAllDialog = false
                    },
                ) {
                    Text(text = stringResource(R.string.ok_text))
                }
            },
            dismissButton = {}
        )
    }
    if (showBanDialog) {
        AlertDialog(
            onDismissRequest = { showBanDialog = false },
            title = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.app_name_ru),
                    textAlign = TextAlign.Center,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.ban_error_text),
                    textAlign = TextAlign.Center,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBanDialog = false
                    }
                ) {
                    Text("Ок")
                }
            },
            dismissButton = {}
        )
    }
}

@Composable
fun AddToOrderItem(
    dish: MenuItem,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier
) {
    Card (
        modifier = modifier,
        colors = CardDefaults.cardColors().copy(containerColor = Color.Transparent),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column (
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
                modifier = Modifier.size(90.dp).clip(MaterialTheme.shapes.medium)
            )
            Text(
                text = dish.title,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(40.dp),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    lineHeight = 18.sp
                ),
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            Text(
                text = "${dish.sizes[0].price} руб.",
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(24.dp),
                style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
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
    val textMeasurer = rememberTextMeasurer()
    Card (
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors().copy(containerColor = Color.Transparent),
        shape = MaterialTheme.shapes.medium
    ) {
        Row{
            SubcomposeAsyncImage (
                model = dish.imageUrl,
                imageLoader = imageLoader,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier
                            .size(90.dp),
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
                        modifier = Modifier.size(90.dp),
                    )
                },
                modifier = Modifier.padding(top = 16.dp, start = 16.dp)
                    .size(90.dp).clip(MaterialTheme.shapes.medium)
            )
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                var text = "${dish.sizes[0].weight} г"
                if (dish is Snack) {
                    if (dish.measurementUnit == MeasurementUnit.PIECE) {
                        text = "${dish.sizes[0].weight} шт"
                    }
                }

                val annotatedString = buildAnnotatedString {
                    withStyle(
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        ).toSpanStyle()
                    ) {
                        append("${dish.title}  ")
                    }
                    if (dish is Shawarma) {
                        dish.extras.map {
                            if (it.quantity > 0) {
                                appendInlineContent(it.item.title, "[${it.item.title}]")
                            }
                        }
                    }
                    if (dish is Snack) {
                        dish.sauces.map {
                            if (it.quantity > 0) {
                                appendInlineContent(it.item.title, "[${it.item.title}]")
                            }
                        }
                    }
                    appendInlineContent("weight", "[weight]")
                }
                val inlineContent = mutableMapOf<String, InlineTextContent>()
                if (dish is Shawarma) {
                    dish.extras.map { item ->
                        var text = "+ ${item.item.title} "
                        if (item.quantity > 1) {
                            text += " (${item.quantity}) "
                        }
                        val measuredText = textMeasurer.measure(
                            text = AnnotatedString(text),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp)
                        )
                        val textWidthSp = with(LocalDensity.current) { measuredText.size.width.toSp() }

                        if (item.quantity > 0) {
                            inlineContent.put(
                                item.item.title, InlineTextContent(
                                    Placeholder(
                                        width = textWidthSp,
                                        height = 20.sp,
                                        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                    )
                                ) {
                                    Text(
                                        text = "+ ${item.item.title} (${item.quantity}) ",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.W500,
                                            color = Color(0xFF999999),
                                            fontSize = 18.sp
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
                if (dish is Snack) {
                    dish.sauces.map { item ->
                        var text = "+ ${item.item.title} "
                        if (item.quantity > 1) {
                            text += " (${item.quantity}) "
                        }
                        val measuredText = textMeasurer.measure(
                            text = AnnotatedString(text),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp)
                        )
                        val textWidthSp = with(LocalDensity.current) { measuredText.size.width.toSp() }

                        if (item.quantity > 0) {
                            inlineContent.put(
                                item.item.title, InlineTextContent(
                                    Placeholder(
                                        width = textWidthSp,
                                        height = 20.sp,
                                        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                    )
                                ) {
                                    Text(
                                        text = "+ ${item.item.title} (${item.quantity}) ",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.W500,
                                            color = Color(0xFF999999),
                                            fontSize = 18.sp
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
                inlineContent.put(
                    "weight", InlineTextContent(
                        Placeholder(
                            width = 80.sp,
                            height = 20.sp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        )
                    ) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.W500,
                                color = Color(0xFF999999),
                                fontSize = 18.sp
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
//                if (dish is Snack) {
//                    dish.sauces.map {
//                        appendInlineContent(it.item.title, "[${it.item.title}]")
//                    }
//                }

                Text(
                    text = dish.description ?: "",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = Color(0xFF999999),
                        lineHeight = 20.sp,
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    var extrasPrice = 0f
                    if (dish is Shawarma) {
                        dish.extras.map { item ->
                            extrasPrice += (item.item.sizes[0].price * item.quantity)
                        }
                    }
                    if (dish is Snack) {
                        dish.sauces.map { item ->
                            extrasPrice += (item.item.sizes[0].price * item.quantity)
                        }
                    }
                    val text = ((dish.sizes[0].price + extrasPrice) * quantity).toString().replace(".0", "")
                    Text(
                        text = "$text руб.",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 19.sp
                        ),
                        fontWeight = FontWeight.Bold
                    )
                    QuantitySelector(
                        quantity = quantity,
                        onQuantityChange = onQuantityChange,
                        minValue = 0,
                    )
                }
            }
        }
    }
}
