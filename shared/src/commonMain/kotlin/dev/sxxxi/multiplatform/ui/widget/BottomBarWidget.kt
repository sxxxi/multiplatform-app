package dev.sxxxi.multiplatform.ui.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun BottomBarWidget(
    scanResults: List<ScanResult> = emptyList(),
    onStartScan: () -> Unit = {},
    onStopScan: () -> Unit = {},
) {
    var scannerVisible by remember{ mutableStateOf(false) }

    fun startScan() {
        scannerVisible = true
        onStartScan()
    }

    fun stopScan() {
        scannerVisible = false
        onStopScan()
    }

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
            ConnectionSwitch { startScan() }
            SaveButton()
            SendButton()
        }
    }

    if (scannerVisible) {
        Dialog(onDismissRequest = { stopScan() }) {
            Card {
                Column(
                    modifier = Modifier
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Choose a device")
                    ScanResults(scanResults)
                }
            }
        }
    }
}

@Composable
private fun ScanResults(results: List<ScanResult>) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .sizeIn(maxHeight = 320.dp)
            .verticalScroll(scrollState)
    ) {
        results.forEach {
            ScanResultUi(it)
        }
    }
}

@Composable
private fun ScanResultUi(
    item: ScanResult,
    onScanResultClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onScanResultClick),
        shape = CardDefaults.outlinedShape
    ) {
        Text(
            modifier = Modifier
                .padding(16.dp),
            text = item.name ?: "No name"
        )
    }
}

@Composable
private fun ConnectionSwitch(onClick: () -> Unit) {
    BottomButton(
        contentPaddingValues = PaddingValues(start = 16.dp, end = 16.dp),
        onClick = onClick,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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

@Composable
@Preview
private fun ScanResultsPreview() {
    ScanResults(List(20) {
        ScanResult("ID", "NAME")
    })
}
