package com.example.bbshapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bbshapp.R


@Composable
fun QuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    boxSize: Dp = 35.dp,
    iconSize: Dp = 18.dp,
    fontSize: TextUnit = 18.sp,
    textWidth: Dp = 40.dp,
    minValue: Int = 1,
    maxValue: Int = 99,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(MaterialTheme.shapes.small)
                .background(
                    color = if (quantity == minValue) Color(0xff1e1d1b) else Color.Black
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {
                        if (quantity > minValue)
                            onQuantityChange(-1)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.minus),
                contentDescription = "Add",
                tint = Color.White,
                modifier = Modifier.size(iconSize)
            )
        }

        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = fontSize
            ),
            modifier = Modifier.width(textWidth),
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(MaterialTheme.shapes.small)
                .background(
                    color = if (quantity == maxValue) Color(0xff1e1d1b) else Color.Black
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {
                        if (quantity < maxValue)
                            onQuantityChange(1)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.plus),
                contentDescription = "Add",
                tint = Color.White,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun FilledQuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    minValue: Int = 1,
    maxValue: Int = 99,
    boxSize: Dp = 35.dp,
    iconSize: Dp = 18.dp,
    fontSize: TextUnit = 18.sp,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.background(
            color = Color.Black,
            shape = MaterialTheme.shapes.small
        )
    ) {
        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(MaterialTheme.shapes.small)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {
                        if (quantity > minValue)
                            onQuantityChange(-1)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.minus),
                contentDescription = "Add",
                tint = Color.White,
                modifier = Modifier.size(iconSize)
            )
        }

        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = fontSize
            ),
            modifier = Modifier.width(25.dp),
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(MaterialTheme.shapes.small)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {
                        if (quantity < maxValue)
                            onQuantityChange(1)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.plus),
                contentDescription = "Add",
                tint = Color.White,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}