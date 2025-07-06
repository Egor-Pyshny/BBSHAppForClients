package com.example.bbshapp.ui.components

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.TransitionState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.bbshapp.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch


@SuppressLint("RememberReturnType")
@ExperimentalCoroutinesApi
@Composable
fun AnimatedHeartButton(
    buttonState: MutableState<HeartButtonState>,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    val imageRes = if (buttonState.value == HeartButtonState.ACTIVE) R.drawable.favorite_filled else R.drawable.favorite
    val image = painterResource(imageRes)

    Icon(
        painter = image,
        contentDescription = null,
        modifier = modifier
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                coroutineScope.launch {
                    scale.animateTo(
                        targetValue = 0.8f,
                        animationSpec = tween(durationMillis = 200)
                    )
                    scale.animateTo(
                        targetValue = 1.2f,
                        animationSpec = tween(durationMillis = 200)
                    )
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 10)
                    )
                    buttonState.value = if (buttonState.value == HeartButtonState.IDLE) HeartButtonState.ACTIVE else HeartButtonState.IDLE
                    onToggle()
                }
            }
            .scale(scale.value)
            .width(32.dp)
            .height(32.dp),
        tint = if (buttonState.value == HeartButtonState.IDLE) Color(0xFFc1c3ca) else Color(0xFFfd2624)
    )
}

enum class HeartButtonState {
    IDLE, ACTIVE
}