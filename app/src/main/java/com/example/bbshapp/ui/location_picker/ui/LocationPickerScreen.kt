package com.example.bbshapp.ui.location_picker.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PointF
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.LayoutInflater
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.bbshapp.R
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.location_picker.viewmodel.LocationPickerViewModel
import com.example.bbshapp.ui.utils.ScreenDimensions
import com.example.bbshapp.utils.FirebaseResponse
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.razzaghi.compose_loading_dots.LoadingScaly
import com.razzaghi.compose_loading_dots.core.rememberDotsLoadingController
import com.yandex.mapkit.Animation
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.ScreenPoint
import com.yandex.mapkit.ScreenRect
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.geometry.Polyline
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.MapObject
import com.yandex.mapkit.map.MapObjectTapListener
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider
import dagger.hilt.android.EntryPointAccessors
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import my.nanihadesuka.compose.LazyColumnScrollbar
import my.nanihadesuka.compose.ScrollbarSettings
import kotlin.math.round

@OptIn(ExperimentalComposeUiApi::class)
@SuppressLint("UnrememberedMutableState")
@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun LocationPickerScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val hazeState = rememberHazeState()
    val entryPoint = EntryPointAccessors.fromApplication(
        context.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val appState = entryPoint.appState()
    val viewModel: LocationPickerViewModel = hiltViewModel()

    val myMapView = remember {
        mutableStateOf<MapView?>(null)
    }
    val locations by viewModel.locations.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val permissionsGranted = permissions.values.reduce { acc, isPermissionGranted ->
                acc && isPermissionGranted
            }
            if (permissionsGranted) {
                myMapView.value?.let {
                    viewModel.setPendingLocation(true)
                    focusOnUserLocation(it, fusedLocationClient) {
                        viewModel.setPendingLocation(false)
                    }
                }
            } else {
                viewModel.setShowPermissionDeniedDialog(true)
            }
        }
    )
    val tapListener = remember {
        PlacemarkTapListener { location ->
            viewModel.setSelectedLocation(location)
        }
    }

    val rememberLoadingScalyController = rememberDotsLoadingController()
    rememberLoadingScalyController.updateSelectedDotsDuration(600)
    rememberLoadingScalyController.updateSelectedDotsColor(Color.White)
    rememberLoadingScalyController.updateSelectedDotsSize(15.dp)

    val windowSizeProvider = entryPoint.windowSizeProvider()
    val dimensions = windowSizeProvider.getScreenDimensions()
    val height = getLocationsPickerHeight(dimensions)
    val scrollState = rememberLazyListState()

    LaunchedEffect(key1 = uiState.selectedLocation) {
        if (uiState.selectedLocation != null) {
            val userPoint = Point(
                uiState.selectedLocation!!.address.latitude,
                uiState.selectedLocation!!.address.longitude
            )
            val cameraPosition = CameraPosition(
                userPoint,
                17f,
                0f,
                0f,
            )
            myMapView.value?.mapWindow?.map?.move(
                cameraPosition,
                Animation(Animation.Type.LINEAR, 0f),
                null
            )
        }
    }
    LaunchedEffect(key1 = "loadMapView") {
        snapshotFlow { myMapView.value }.collect {
            it?.let {
                MapKitFactory.getInstance().onStart()
                it.onStart()
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            myMapView.value?.onStop()
            MapKitFactory.getInstance().onStop()
        }
    }
    when (locations) {
        is FirebaseResponse.Loading -> {

        }
        is FirebaseResponse.Success -> {
            val places = (locations as FirebaseResponse.Success<List<Location>>).data
            Box (modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        val mapView =
                            LayoutInflater.from(ctx).inflate(R.layout.map_kit, null) as MapView
                        mapView.mapWindow.focusRect = getMapRect(density, height, dimensions)
                            myMapView.value = mapView
                        mapView.mapWindow.map.isZoomGesturesEnabled = true
                        val points =
                            places.map { Point(it.address.latitude, it.address.longitude) }
                        val _geometry = Geometry.fromPolyline(Polyline(points))
                        val position = mapView.mapWindow.map.cameraPosition(
                            _geometry
                        )
                        val cameraPosition = CameraPosition(
                            position.target,
                            position.zoom - 0.5f,
                            position.azimuth,
                            position.tilt
                        )
                        mapView.mapWindow.map.move(cameraPosition)
                        places.forEach {
                            mapView.mapWindow.map.mapObjects.addPlacemark().apply {
                                geometry = Point(it.address.latitude, it.address.longitude)
                                setIcon(
                                    ImageProvider.fromResource(
                                        ctx, R.drawable.pin
                                    ),
                                    IconStyle().apply {
                                        anchor = PointF(0.5f, 1.0f)
                                        scale = .7f
                                        zIndex = 2f
                                    }
                                )
                                userData = it
                                zIndex = 2f
                                addTapListener(tapListener)
                            }
                        }
                        mapView
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(hazeState)
                )
            }
            Box (
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column (
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height),
                    horizontalAlignment = Alignment.End,

                ) {
                    Box(modifier = Modifier
                        .padding(end = 16.dp, bottom = 20.dp)
                        .width(35.dp)
                        .clip(MaterialTheme.shapes.small)
                        .hazeEffect(hazeState) {
                            backgroundColor = Color(0xDF000000)
                            blurRadius = 5.dp
                            blurEnabled = true
                        },
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Column(modifier = Modifier
                            .background(
                                color = Color(0xDF000000),
                                shape = MaterialTheme.shapes.small
                            )
                        ) {
                            IconButton(
                                modifier = Modifier.height(35.dp),
                                onClick = {
                                    val cameraPosition = myMapView.value?.mapWindow?.map?.cameraPosition
                                    if (cameraPosition != null) {
                                        val currentZoom = cameraPosition.zoom
                                        myMapView.value?.mapWindow?.map?.move(
                                            CameraPosition(
                                                cameraPosition.target,
                                                currentZoom + 1f,
                                                cameraPosition.azimuth,
                                                cameraPosition.tilt
                                            ),
                                            Animation(Animation.Type.SMOOTH, 0.3f),
                                            null
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Zoom In",
                                    tint = Color.White,
                                )
                            }

                            IconButton(
                                modifier = Modifier.height(35.dp),
                                onClick = {
                                    val cameraPosition = myMapView.value?.mapWindow?.map?.cameraPosition
                                    if (cameraPosition != null) {
                                        val currentZoom = cameraPosition.zoom
                                        myMapView.value?.mapWindow?.map?.move(
                                            CameraPosition(
                                                cameraPosition.target,
                                                currentZoom - 1f,
                                                cameraPosition.azimuth,
                                                cameraPosition.tilt
                                            ),
                                            Animation(Animation.Type.SMOOTH, 0.3f),
                                            null
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    painterResource(R.drawable.minus),
                                    contentDescription = "Zoom In",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier
                        .padding(end = 16.dp, bottom = 20.dp)
                        .width(35.dp)
                        .clip(MaterialTheme.shapes.small)
                        .hazeEffect(hazeState) {
                            backgroundColor = Color(0xDF000000)
                            blurRadius = 5.dp
                            blurEnabled = true
                        },
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Column(modifier = Modifier
                            .background(
                                color = Color(0xDF000000),
                                shape = MaterialTheme.shapes.small
                            )
                        ) {
                            IconButton(
                                modifier = Modifier.height(35.dp),
                                onClick = {
                                    val locationPermissions = arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                    )
                                    if (ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED) {
                                        myMapView.value?.let {
                                            viewModel.setPendingLocation(true)
                                            focusOnUserLocation(it, fusedLocationClient) {
                                                viewModel.setPendingLocation(false)
                                            }
                                        }
                                    } else {
                                        locationPermissionLauncher.launch(locationPermissions)
                                    }
                                }
                            ) {
                                Icon(
                                    painterResource(R.drawable.my_location),
                                    contentDescription = "Zoom In",
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier
                        .fillMaxSize()
                        .clip(
                            MaterialTheme.shapes.large.copy(
                                bottomEnd = CornerSize(0.dp),
                                bottomStart = CornerSize(0.dp)
                            )
                        )
                        .hazeEffect(hazeState) {
                            backgroundColor = Color(0xDF000000)
                            blurRadius = 5.dp
                            blurEnabled = true
                        },
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(modifier = Modifier
                            .fillMaxSize()
                            .zIndex(2f)
                            .clip(
                                MaterialTheme.shapes.large.copy(
                                    bottomEnd = CornerSize(0.dp),
                                    bottomStart = CornerSize(0.dp)
                                )
                            )
                            .pointerInteropFilter { true }
                        ){}
                        Column(modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = Color(0xDF000000),
                            )
                            .zIndex(5f)
                            .padding(
                                start = windowSizeProvider.getEdgeSpacing(),
                                end = windowSizeProvider.getEdgeSpacing()
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.where_pick),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                modifier = Modifier.padding(top = 15.dp)
                            )
                            LazyColumnScrollbar(
                                state = scrollState,
                                settings = ScrollbarSettings.Default.copy(
                                    thumbUnselectedColor = Color(0xFF9a9f9a),
                                    thumbSelectedColor = Color(0xFF9a9f9a),
                                    thumbThickness = 3.dp,
                                    hideDisplacement = 0.dp,
                                    durationAnimationMillis = 400,
                                    hideDelayMillis = 2000,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 10.dp)
                                    .fillMaxWidth()
                            ) {
                                LazyColumn(
                                    state = scrollState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(),
                                ) {
                                    items(places.size) { location ->
                                        val top =
                                            if (location == 0)
                                                0.dp
                                            else
                                                13.dp
                                        val bottom =
                                            if (location == places.size)
                                                10.dp
                                            else
                                                0.dp
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = top, bottom = bottom)
                                                .pointerInput(Unit) {
                                                    detectTapGestures {
                                                        viewModel.setSelectedLocation(places[location])
                                                    }
                                                },
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            val selected =
                                                if (uiState.selectedLocation != null)
                                                    uiState.selectedLocation!!.id == places[location].id
                                                else
                                                    false
                                            Box(
                                                modifier = Modifier.fillMaxHeight(),
                                                contentAlignment = Alignment.TopCenter
                                            ) {
                                                CustomRadioButton(
                                                    selected = selected,
                                                    onClick = {
                                                        viewModel.setSelectedLocation(places[location])
                                                    },
                                                )
                                            }
                                            Text(
                                                text = places[location].title,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    lineHeight = 20.sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 16.sp
                                                ),
                                                modifier = Modifier.padding(start = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    if (!uiState.pendingLocation) {
                                        if (uiState.selectedLocation != null) {
                                            appState.setLocation(uiState.selectedLocation!!)
                                            navController.navigate(GraphRoutes.MainScreen.route) {
                                                popUpTo(0)
                                            }
                                        } else {
                                            viewModel.setShowLocationIsNullDialog(true)
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Black,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(
                                    top = ButtonDefaults.ContentPadding.calculateTopPadding()+7.dp,
                                    bottom = ButtonDefaults.ContentPadding.calculateBottomPadding()+7.dp,
                                    start = windowSizeProvider.getEdgeSpacing(),
                                    end = windowSizeProvider.getEdgeSpacing(),
                                ),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 5.dp, bottom = 20.dp + windowSizeProvider.getPaddings().calculateBottomPadding())
                            ) {
                                if (uiState.pendingLocation) {
                                    LoadingScaly(controller = rememberLoadingScalyController)
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = stringResource(R.string.continue_text),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp
                                            ),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (uiState.showLocationIsNullDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.setShowLocationIsNullDialog(false) },
                    title = {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(R.string.app_name_ru),
                            textAlign = TextAlign.Center,
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.pick_location),
                            textAlign = TextAlign.Center,
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.setShowLocationIsNullDialog(false)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.ok_text))
                        }
                    },
                    dismissButton = {}
                )
            }
            if (uiState.showPermissionDeniedDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.setShowPermissionDeniedDialog(false) },
                    title = {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(R.string.app_name_ru),
                            textAlign = TextAlign.Center,
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.geolocation_error_text),
                            textAlign = TextAlign.Center,
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.setShowPermissionDeniedDialog(false)
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            }
                        ) {
                            Text("Перейти")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { viewModel.setShowPermissionDeniedDialog(false) }
                        ) {
                            Text("Отменить")
                        }
                    }
                )
            }
        }
        is FirebaseResponse.Failure -> {

        }
    }
}

private fun getLocationsPickerHeight(screen: ScreenDimensions): Dp {
    return min(round(screen.screenHeight.value*0.5f).dp, 420.dp) + 110.dp
}

@SuppressLint("MissingPermission")
private fun focusOnUserLocation(
    mapView: MapView,
    service: FusedLocationProviderClient,
    onSuccess: () -> Unit,
) {
    service.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token,
    ).addOnSuccessListener { location ->
        location?.let {
            val userPoint = Point(it.latitude, it.longitude)
            mapView.mapWindow.map.move(
                CameraPosition(userPoint, 17f, 0f, 0f),
                Animation(Animation.Type.LINEAR, 0f),
                null
            )
            onSuccess()
        }
    }
}

private fun getMapRect(
    density: Density,
    height: Dp,
    dimensions: ScreenDimensions,
): ScreenRect {
    val bottomPartHeight = with (density) { (height-145.dp).toPx() }
    val x = with (density) { (dimensions.screenWidth-51.dp).toPx() }
    val rect = ScreenRect(
        ScreenPoint(0f, 0f),
        ScreenPoint(
            x,
            dimensions.screenHeightPx-bottomPartHeight,
        ),
    )
    return rect
}

@Composable
fun CustomRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val boxSize = 20.dp
    val dotSize = 20.dp

    Box(
        modifier = modifier
            .size(boxSize)
            .clickable(onClick = onClick)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color.White else Color.Gray,
                shape = CircleShape
            ),
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .background(color = Color.Black, shape = CircleShape)
            )
        }
    }
}

private val placemarkTapListener = object : MapObjectTapListener {
    override fun onMapObjectTap(mapObject: MapObject, point: Point): Boolean {
        (mapObject.userData as? Location)?.let { place ->
            // Handle tap
            // Visual feedback

        }
        return true // Consume the event
    }
}

class PlacemarkTapListener(
    private val onPlacemarkClicked: (Location) -> Unit
) : MapObjectTapListener {
    override fun onMapObjectTap(mapObject: MapObject, point: Point): Boolean {
        (mapObject.userData as? Location)?.let { place ->
            onPlacemarkClicked(place)
        }
        return true // Return true to indicate the event was handled
    }
}