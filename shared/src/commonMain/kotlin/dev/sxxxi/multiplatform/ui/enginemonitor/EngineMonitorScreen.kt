package dev.sxxxi.multiplatform.ui.enginemonitor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import kotlinx.coroutines.delay
import multiplatform.shared.generated.resources.Res
import multiplatform.shared.generated.resources.intake_air_pressure_imperial
import multiplatform.shared.generated.resources.intake_air_pressure_metric
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Duration.Companion.seconds

private val engineParamModifier = Modifier
        .fillMaxSize()
        .height(120.dp)

private fun toStringResource(id: Int): StringResource = when (id) {
    40 -> Res.string.intake_air_pressure_metric
    41 -> Res.string.intake_air_pressure_imperial
    else -> Res.string.intake_air_pressure_metric
}

@Composable
@OptIn(ExperimentalGridApi::class)
fun EngineMonitorScreen(
    modifier: Modifier = Modifier,
    engineMonitorViewModel: EngineMonitorViewModel = koinViewModel(),
    uiState: EngineMonitorUiState = EngineMonitorUiState(),
) {
    val connectionState by engineMonitorViewModel.bluetoothConnectionState.collectAsStateWithLifecycle()

    LaunchedEffect(connectionState) {
        if (connectionState is BluetoothConnectionState.Connected) {
            Logger.i(tag = "UI") { "Starting Polling" }
            while (true) {
                engineMonitorViewModel.updateParams()
                delay(1.seconds)
            }
        } else {
            Logger.i(tag = "UI") { "Stopping Polling" }
        }
    }

    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .then(modifier),
    ) {
        LazyVerticalGrid(
            modifier = engineParamModifier
                .padding(8.dp),
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(uiState.engineParams) {
                EngineParam(param = it)
            }
        }
    }
}

@Composable
private fun EngineParam(
    modifier: Modifier = Modifier,
    param: EngineParamItem,
) {
    Column(
        modifier = engineParamModifier.then(modifier),
    ) {
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = param.value)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = param.unit)
            }
        }
        Text(
            modifier = Modifier.padding(start = 16.dp),
            text = stringResource(
                toStringResource(param.id)
            )
        )
    }
}

@Composable
@Preview
private fun EngineParamScreenPreview() {
    val uiState = EngineMonitorUiState(
        engineParams = List(20) {
            EngineParamItem(40, "10.00", "V")
        }
    )
    EngineMonitorScreen(uiState = uiState)
}

private fun archive() {
    /*
    val engineMonitorViewModel: EngineMonitorViewModel = koinViewModel()
    val devices by engineMonitorViewModel.scanResults.map { l ->
        l.filter { d -> d.name?.startsWith("YDIS") ?: false }
    }.collectAsStateWithLifecycle(initialValue = listOf())

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = devices.joinToString(", ") { it.id.toString() })
        Button(onClick = { engineMonitorViewModel.scan() }) {
            Text("Increment")
        }
    }
     */
}