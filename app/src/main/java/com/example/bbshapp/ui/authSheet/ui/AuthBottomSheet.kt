package com.example.bbshapp.ui.authSheet.ui

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bbshapp.R
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.ui.GraphRoutes
import com.example.bbshapp.ui.authSheet.viewmodel.AuthSheetViewModel
import com.example.bbshapp.ui.components.OtpInputField
import com.example.bbshapp.ui.components.PhoneNumberTextField
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import com.example.bbshapp.ui.utils.PhoneVisualTransformation
import com.example.bbshapp.utils.FirebaseResponse
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken
import com.razzaghi.compose_loading_dots.LoadingScaly
import com.razzaghi.compose_loading_dots.core.rememberDotsLoadingController
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthBottomSheet(
    sheetStateViewModel: SheetStateViewModel,
    bottomSheetViewModel: AuthSheetViewModel,
    profileViewModel: ProfileViewModel,
    authSheetState: SheetState,
    modifier: Modifier = Modifier,
) {
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val context = LocalContext.current
    val windowSizeProvider = entryPoint.windowSizeProvider()
    val uiState by bottomSheetViewModel.uiState.collectAsState()
    val signInState by bottomSheetViewModel.signInUser.collectAsState()
    var phoneStage by remember { mutableStateOf(true) }
    var offerta by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }
    var code by remember { mutableStateOf("") }
    var isOtpFilled by remember { mutableStateOf(false) }
    var otpValidationResponse by remember { mutableStateOf<FirebaseResponse<Nothing>?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(key1 = uiState.isActive, key2 = uiState.remainingTime) {
        if (!uiState.isActive && uiState.remainingTime > 0) {
            delay(1000)
            val time = uiState.remainingTime-1
            bottomSheetViewModel.setRemainingTime(time)
        } else if (uiState.remainingTime == 0) {
            bottomSheetViewModel.setIsActive(true)
        }
    }
    ModalBottomSheet(
        onDismissRequest = { sheetStateViewModel.setSheet(SheetType.None) },
        sheetState = authSheetState,
        sheetGesturesEnabled = false,
        dragHandle = {},
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.5f),
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = windowSizeProvider.getEdgeSpacing()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(
                Modifier.padding(top = 24.dp)
            )
            Image(
                painter = painterResource(R.drawable.auth),
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                contentScale = ContentScale.FillBounds
            )
            Text(
                text = "Авторизация",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 8.dp, top = 24.dp)
            )
            if (phoneStage) {
                Text(
                    text = stringResource(R.string.auth_text),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.W500
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                        bottom = 24.dp,
                        end = windowSizeProvider.getEdgeSpacing() * 2,
                        start = windowSizeProvider.getEdgeSpacing() * 2,
                    )
                )
                PhoneNumberTextField(
                    value = uiState.phone,
                    onValueChange = {

                        val filtered = it.filter {
                            it.isDigit()
                        }

                        if (filtered.length <= 12) {
                            bottomSheetViewModel.setPhone(filtered)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    visualTransformation = PhoneVisualTransformation(
                        mask = "+XXX (XX) XXX-XX-XX",
                        maskNumber = 'X',
                    ),
                    label = R.string.enter_phone,
                )
            } else {
                Text(
                    text = stringResource(R.string.code_sended),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.W500
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                        bottom = 24.dp,
                        end = windowSizeProvider.getEdgeSpacing() * 2,
                        start = windowSizeProvider.getEdgeSpacing() * 2,
                    )
                )
                when (otpValidationResponse) {
                    is FirebaseResponse.Success -> {

                    }

                    is FirebaseResponse.Loading -> {
                        val rememberLoadingScalyController = rememberDotsLoadingController()
                        rememberLoadingScalyController.updateSelectedDotsDuration(600)
                        rememberLoadingScalyController.updateSelectedDotsColor(Color.White)
                        rememberLoadingScalyController.updateSelectedDotsSize(15.dp)
                        LoadingScaly(controller = rememberLoadingScalyController)
                    }

                    else -> {
                        if (otpValidationResponse is FirebaseResponse.Failure) {
                            error = true
                            errorText = context.getString(R.string.otp_error)
                        }
                        OtpInputField(
                            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                            otpText = code,
                            shouldCursorBlink = false,
                            onOtpModified = { value, otpFilled ->
                                code = value
                                isOtpFilled = otpFilled
                                if (otpFilled) {
                                    bottomSheetViewModel.signIn(uiState.phone)
//                                val auth: FirebaseAuth = FirebaseAuth.getInstance();
                                    keyboardController?.hide()
//                                val options = PhoneAuthOptions.newBuilder(auth)
//                                    .setPhoneNumber("+${uiState.phone}")
//                                    .setTimeout(30L, TimeUnit.SECONDS)
//                                    .setActivity(uiState.activity!!)
//                                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
//                                        override fun onVerificationCompleted(p0: PhoneAuthCredential) {
//                                            bottomSheetViewModel.setShowBottomSheet(false)
//                                        }
//
//                                        override fun onVerificationFailed(p0: FirebaseException) {
//                                            otpValidationResponse = FirebaseResponse.Failure(
//                                                errorMessage = "",
//                                                code = 400,
//                                            )
//                                        }
//
//                                        override fun onCodeSent(verificationId: String, p1: ForceResendingToken) {
//                                            otpValidationResponse = FirebaseResponse.Loading
//                                            super.onCodeSent(verificationId, p1)
//                                        }
//                                    })
//                                    .build()
//                                PhoneAuthProvider.verifyPhoneNumber(options)
                                }
                            }
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.height(96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (error) {
                    Text(
                        text = errorText!!,
                        modifier = Modifier.padding(
                            end = windowSizeProvider.getEdgeSpacing() * 2,
                            start = windowSizeProvider.getEdgeSpacing() * 2,
                        ).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color(0xFFa54c57)
                        ),
                    )
                }

            }

            if (phoneStage) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(
                        bottom = 20.dp,
                    ).fillMaxWidth()
                ) {
                    Checkbox(
                        checked = offerta,
                        onCheckedChange = {
                            offerta = it
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary
                        ),
                    )
                    Text(
                        text = stringResource(R.string.offerta),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.W500
                        ),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Button(
                    onClick = {
                        if (uiState.phone.length != 12) {
                            error = true
                            errorText = context.getString(R.string.wrong_phone)
                        } else if (!offerta) {
                            error = true
                            errorText = context.getString(R.string.confirm_offerta)
                        } else if (!uiState.isActive) {
                            error = true
                            errorText =
                                "Отправить код повторно можно будет через ${uiState.remainingTime}"
                        } else {
                            bottomSheetViewModel.setIsActive(false)
                            bottomSheetViewModel.setRemainingTime(30)
                            error = false
                            errorText = null
                            phoneStage = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(
                        top = ButtonDefaults.ContentPadding.calculateTopPadding() + 7.dp,
                        bottom = ButtonDefaults.ContentPadding.calculateBottomPadding() + 7.dp,
                        start = windowSizeProvider.getEdgeSpacing(),
                        end = windowSizeProvider.getEdgeSpacing(),
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp, bottom = 40.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.get_sms),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            } else {
                Button(
                    onClick = {
                        bottomSheetViewModel.setIsActive(false)
                        bottomSheetViewModel.setRemainingTime(30)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF1b1b1b)
                    ),
                    enabled = uiState.isActive,
                    contentPadding = PaddingValues(
                        top = ButtonDefaults.ContentPadding.calculateTopPadding() + 7.dp,
                        bottom = ButtonDefaults.ContentPadding.calculateBottomPadding() + 7.dp,
                        start = windowSizeProvider.getEdgeSpacing(),
                        end = windowSizeProvider.getEdgeSpacing(),
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp, bottom = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            Text(
                                text = stringResource(R.string.resend_sms),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (!uiState.isActive) {
                                Text(
                                    text = "Через ${uiState.remainingTime} секунд",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        phoneStage = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    contentPadding = PaddingValues(
                        top = 5.dp,
                        bottom = 5.dp,
                        start = windowSizeProvider.getEdgeSpacing(),
                        end = windowSizeProvider.getEdgeSpacing(),
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp, bottom = 40.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painterResource(R.drawable.left_arrow),
                            contentDescription = "Zoom In",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = stringResource(R.string.change_phone),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            textAlign = TextAlign.Start,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            }
        }
        when (signInState) {
            is FirebaseResponse.Failure -> TODO()
            is FirebaseResponse.Success -> {
                val user = (signInState as FirebaseResponse.Success<User>).data
                runBlocking {
                    bottomSheetViewModel.saveUserPhone(uiState.phone)
                }
                profileViewModel.setUser(user)
                sheetStateViewModel.setSheet(SheetType.None)
            }
            else -> {}
        }
    }

}