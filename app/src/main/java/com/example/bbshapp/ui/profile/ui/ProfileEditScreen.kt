package com.example.bbshapp.ui.profile.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.ImageLoader
import com.example.bbshapp.R
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.ui.bucket.viewmodel.BucketViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileEditViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.EntryPointAccessors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    profileViewModel: ProfileViewModel,
    sheetStateViewModel: SheetStateViewModel,
    bucketModalSheetState: SheetState,
    viewModel: ProfileEditViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()
    val appState = entryPoint.appState()
    val userState by profileViewModel.getUser.collectAsState()
    val updateUserState by profileViewModel.updateUser.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(userState) {
        if (userState is FirebaseResponse.Success) {
            viewModel.setName((userState as FirebaseResponse.Success<User?>).data?.name)
            viewModel.setSurname((userState as FirebaseResponse.Success<User?>).data?.surname)
        }
    }
    var showDialog by remember { mutableStateOf(false) }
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
            ) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).zIndex(10f)
                        .padding(
                            end = windowSizeProvider.getEdgeSpacing(),
                            top = 8.dp,
                            bottom = 8.dp,
                        ).background(Color.Black, RoundedCornerShape(100))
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
        },
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.5f),
    ) {
        Scaffold(
            modifier = modifier.fillMaxHeight(.92f),
        ) { p ->
            when (userState) {
                is FirebaseResponse.Failure -> {

                }

                is FirebaseResponse.Success -> {
                    val data = (userState as FirebaseResponse.Success<User?>).data
                    LazyColumn(
                        modifier = Modifier.padding(
                            bottom = p.calculateBottomPadding(),
                            start = windowSizeProvider.getEdgeSpacing(),
                            end = windowSizeProvider.getEdgeSpacing(),
                        ),
                        state = listState,
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                TextField(
                                    value = uiState.name ?: "",
                                    onValueChange = { viewModel.setName(it) },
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
                                    value = uiState.surname ?: "",
                                    onValueChange = { viewModel.setSurname(it) },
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
                                    label = {
                                        Text(
                                            text = "Фамилия",
                                            color = Color(0xFF999999),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    },
                                    singleLine = true,
                                )
                            }
                            Button(
                                onClick = {
                                    if (
                                        uiState.name != null && uiState.name!!.isNotEmpty() &&
                                        uiState.surname != null && uiState.surname!!.isNotEmpty()
                                    ) {
                                        profileViewModel.updateProfileInfo(
                                            data!!.id,
                                            uiState.name!!,
                                            uiState.surname!!
                                        )
                                    } else {
                                        showDialog = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Black,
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
                                    .padding(top = 20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = stringResource(R.string.save),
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
                    if (showDialog) {
                        AlertDialog(
                            onDismissRequest = { showDialog = false },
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
                                        showDialog = false
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(text = stringResource(R.string.ok_text))
                                }
                            },
                            dismissButton = {}
                        )
                    }
                }

                is FirebaseResponse.Loading -> {

                }
            }
        }
        when (updateUserState) {
            is FirebaseResponse.Failure -> {

            }
            is FirebaseResponse.Loading -> {

            }
            is FirebaseResponse.Success -> {
                sheetStateViewModel.setSheet(SheetType.None)
            }
        }
    }
}