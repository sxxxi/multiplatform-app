package dev.sxxxi.multiplatform.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun BottomBarWidget() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConnectionSwitch()
            SaveButton()
            SendButton()
        }
    }
}

@Composable
private fun ConnectionSwitch() {
    BottomButton(
        contentPaddingValues = PaddingValues(start = 16.dp, end = 16.dp),
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusIndicator(false)
                Text(text = "Connect")
            }
        }
    )
}

@Composable
private fun SaveButton() {
    BottomButton(
        { Text(text = "Save") }
    )
}

@Composable
private fun SendButton() {
    BottomButton(
        { Text(text = "Send") }
    )
}

@Composable
private fun StatusIndicator(isOnline: Boolean = false) {
    val color = if (isOnline) {
        Color.Green
    } else {
        Color.Gray
    }

    Box(
        modifier = Modifier
            .size(12.dp)
            .background(color, shape = CircleShape)
    )
}

@Composable
private fun BottomButton(
    label: @Composable () -> Unit = {},
    contentPaddingValues: PaddingValues = PaddingValues(horizontal = 16.dp),
    onClick: () -> Unit = {},
) {
    FilledTonalButton(
        onClick = onClick,
        shape = ShapeDefaults.Small,
        contentPadding = contentPaddingValues
    ) {
        label()
    }
}

@Composable
@Preview
private fun BottomBarWidgetPreview() {
    BottomBarWidget()
}