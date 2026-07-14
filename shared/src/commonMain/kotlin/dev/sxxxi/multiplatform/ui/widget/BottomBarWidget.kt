package dev.sxxxi.multiplatform.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

@Composable
fun BottomBarWidget(
    uiState: BottomBarUiState = BottomBarUiState(),
    onStartScan: () -> Unit = {},
    onStopScan: () -> Unit = {},
    onConnect: (id: String) -> Unit = {},
    onDisconnect: () -> Unit = {},

    onSend: () -> Flow<BluetoothResponse?> = { emptyFlow() },
) {
    var scannerVisible by remember{ mutableStateOf(false) }
    val isConnected = uiState.connectionState is BluetoothConnectionState.Connected
    var btRes: BluetoothResponse? by remember {mutableStateOf(null)}

    val scope = rememberCoroutineScope()

    val startScan = {
        scannerVisible = true
        onStartScan()
    }

    fun stopScan() {
        scannerVisible = false
        onStopScan()
    }

    LaunchedEffect(isConnected, scannerVisible) {
        if (scannerVisible && isConnected) {
            scannerVisible = false
        }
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
            ConnectionSwitch(
                isConnected = isConnected,
                onScan = startScan,
                onDisconnect = onDisconnect
            )
            SaveButton()
            SendButton(
                onClick = {
                    scope.launch {
                        onSend().collect {
                            btRes = it
                        }
                    }
                }
            )
            Text(btRes?.body?.data?.toHexString(HexFormat.UpperCase) ?: "")
        }
    }

    if (scannerVisible) {
        Dialog(onDismissRequest = { stopScan() }) {
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth( )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Choose a device")
                    ScanResults(
                        results = uiState.scanResults,
                        onItemClick = onConnect
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanResults(
    results: List<ScanResult>,
    onItemClick: (id: String) -> Unit = {},
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .sizeIn(maxHeight = 320.dp)
            .verticalScroll(scrollState)
    ) {
        results.forEach {
            ScanResultUi(
                item = it,
                onScanResultClick = onItemClick
            )
        }
    }
}

@Composable
private fun ScanResultUi(
    item: ScanResult,
    onScanResultClick: (id: String) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = {
                    onScanResultClick(item.id)
                }
            ),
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
private fun ConnectionSwitch(
    isConnected: Boolean,
    onScan: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val label = if (isConnected) {
        "Connected"
    } else {
        "Connect"
    }

    val onClick = if (isConnected) {
        onDisconnect
    } else {
        onScan
    }


    BottomButton(
        contentPaddingValues = PaddingValues(start = 16.dp, end = 16.dp),
        onClick = onClick,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusIndicator(isConnected)
                Text(text = label)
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
private fun SendButton(onClick: () -> Unit = {}) {
    BottomButton(
        label = { Text(text = "Send") },
        onClick = onClick,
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
    ScanResults(
        results = List(20) {
            ScanResult("ID", "NAME")
        }
    )
}
