package com.example.bbshapp.ui.messages.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.bbshapp.di.BroadcastEntryPoint
import com.example.bbshapp.domain.models.Message
import com.example.bbshapp.ui.authSheet.viewmodel.AuthSheetViewModel
import com.example.bbshapp.ui.messages.viewmodel.MessageViewModel
import com.example.bbshapp.ui.profile.viewmodel.ProfileViewModel
import com.example.bbshapp.ui.sheetState.domain.SheetType
import com.example.bbshapp.ui.sheetState.viewModel.SheetStateViewModel
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.EntryPointAccessors
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(
    sheetStateViewModel: SheetStateViewModel,
    messagesModalSheetState: SheetState,
    authSheetViewModel: AuthSheetViewModel,
    profileViewModel: ProfileViewModel,
    messagesViewModel: MessageViewModel,
    modifier: Modifier = Modifier
) {
    val messages by messagesViewModel.messagesStatus.collectAsState()
    val entryPoint = EntryPointAccessors.fromApplication(
        LocalContext.current.applicationContext,
        BroadcastEntryPoint::class.java
    )
    val windowSizeProvider = entryPoint.windowSizeProvider()

    LaunchedEffect(messages) {
        if (messages is FirebaseResponse.Success) {
            val data = (messages as FirebaseResponse.Success<List<Message>>).data
            val list = data.filter { !it.isRead }
            if (list.isNotEmpty()) {
                messagesViewModel.markMessagesAsRead(list)
            }
        }
    }

    ModalBottomSheet(
        shape = MaterialTheme.shapes.medium.copy(
            bottomEnd = CornerSize(0),
            bottomStart = CornerSize(0),
        ),
        onDismissRequest = { sheetStateViewModel.setSheet(SheetType.None) },
        sheetState = messagesModalSheetState,
        sheetGesturesEnabled = false,
        dragHandle = {
            Box(
                modifier = Modifier.fillMaxWidth().background(
                    color = if (messages is FirebaseResponse.Loading || messages == null)
                        Color.Black.copy(alpha = 0.1f)
                    else
                        Color.Transparent,
                )
            ) {
                if (!(messages is FirebaseResponse.Loading || messages == null)) {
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
        when (messages) {
            is FirebaseResponse.Failure -> {}
            is FirebaseResponse.Loading -> {}
            is FirebaseResponse.Success -> {
                val data = (messages as FirebaseResponse.Success<List<Message>>).data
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
                                    MessageCard(
                                        message = data[index]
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
                                    text = "Сообщений пока нет"
                                )
                            }
                        }
                    }
                }
            }
            null -> {}
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MessageCard(
    message: Message,
) {
    Card (
        modifier = Modifier.fillMaxWidth().background(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.medium
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val date: Date = message.createdAt.toDate()
                val instant = date.toInstant()
                val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                    .withZone(ZoneId.systemDefault())
                Text(
                    text = formatter.format(instant),
                )
            }
            Text(
                text = message.title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            if (message.body.isNotEmpty()) {
                Text(
                    text = message.body,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Normal
                    )
                )
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}