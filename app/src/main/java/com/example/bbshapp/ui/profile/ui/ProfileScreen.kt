package com.example.bbshapp.ui.profile.ui

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil3.ImageLoader
import com.example.bbshapp.R
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.ui.authSheet.viewmodel.AuthSheetViewModel
import com.example.bbshapp.ui.bucket.ui.BucketScreen
import com.example.bbshapp.ui.main.viewmodel.MainScreenViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.utils.PhoneVisualTransformation
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch

@SuppressLint("UnrememberedMutableState")
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    modifier: Modifier = Modifier,
) {
    val userState by profileViewModel.getUser.collectAsState()
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        when (userState) {
            is FirebaseResponse.Failure -> {

            }
            is FirebaseResponse.Success -> {
                val data = (userState as FirebaseResponse.Success<User?>).data
                Column (
                    modifier = Modifier.fillMaxSize().padding(horizontal = windowSizeProvider.getEdgeSpacing()),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.circle_user),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(140.dp).padding(top = 25.dp)
                    )
                    Text(
                        text = "${data!!.name ?: "Имя"} ${data.surname ?: "Фамилия"}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 24.sp,
                        ),
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "+${data.phone.take(3)} (${data.phone.drop(3).take(2)}) ${data.phone.drop(5).take(3)}-${data.phone.drop(8).take(2)}-${data.phone.drop(10)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium ,
                            color = Color.White,
                            fontSize = 18.sp,
                        ),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
            is FirebaseResponse.Loading -> {

            }
        }
    }
}