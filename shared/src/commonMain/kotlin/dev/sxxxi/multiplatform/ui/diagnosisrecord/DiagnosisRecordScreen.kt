package dev.sxxxi.multiplatform.ui.diagnosisrecord

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val rowPaddingValues = PaddingValues(
    horizontal = 16.dp, vertical = 4.dp
)
private val cardShape = ShapeDefaults.Small

@OptIn(ExperimentalGridApi::class)
@Composable
fun DiagnosisRecordScreen(
    uiState: DiagnosisRecordUiState,
    viewModel: DiagnosisRecordViewModel = koinViewModel(),
) {
    val connectionState by viewModel.bluetoothConnectionState.collectAsStateWithLifecycle()
    LaunchedEffect(connectionState) {
        if (connectionState is BluetoothConnectionState.Connected) {
            Logger.i(tag = "UI") { "Starting Polling" }
            launch {
                delay(1000.milliseconds)
                Logger.i(tag = "UI") { viewModel.getCodes().map { it and 0xff }.joinToString(", ") }
            }
            while (true) {
                viewModel.updateParams()
                delay(1.seconds)
            }
        } else {
            Logger.i(tag = "UI") { "Stopping Polling" }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column (
            modifier = Modifier
                .padding(8.dp),
        ) {
            ScreenHeader(uiState.serialNumber)
            Spacer(Modifier.height(8.dp))
            Grid(
                modifier = Modifier.fillMaxSize(),
                config = {
                    column(1f)
                    row(0.5f)
                    row(0.5f)
                    gap(8.dp)
                }
            ) {
                DiagnosisRecords(
                    items = uiState.diagnosisRecords
                )
                EngineSpeedRecords(
                    items = uiState.engineSpeedRecords
                )
            }
        }
    }
}

@Composable
private fun ScreenHeader(ecmNumber: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = cardShape,
    ) {
        Text(
            modifier = Modifier
                .padding(16.dp),
            text = "ECM Number: $ecmNumber"
        )
    }
}

@Composable
private fun DiagnosisRecords(
    items: List<DiagnosisRecordItemUi>
) {
    val scrollState = rememberScrollState()

    Card (
        modifier = Modifier
            .fillMaxSize(),
        shape = cardShape,
    ) {
        DiagnosisRecordsHeader()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            items.forEach {
                DiagnosisRecord(it)
            }
        }
    }
}

@Composable
private fun EngineSpeedRecords(
    items: List<EngineSpeedRecordItemUi>
) {
    val scrollState = rememberScrollState()

    Card (
        modifier = Modifier
            .fillMaxSize(),
        shape = cardShape,
    ) {
        EngineSpeedRecordsHeader()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            items.forEach {
                EngineSpeedRecord(
                    item = it
                )
            }
        }
    }
}

@Composable
private fun DiagnosisRecordsHeader() {
    TableHeaderCard {
        DiagnosisRecordRowTemplate(
            modifier = Modifier
                .padding(rowPaddingValues),
            col1 = {
                Text("Code")
            },
            col2 = {
                Text("Item name")
            },
            col3 = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    text = "Count",
                )
            },
        )
    }
}

@Composable
private fun EngineSpeedRecordsHeader() {
    TableHeaderCard {
        EngineSpeedRecordRowTemplate(
            modifier = Modifier.padding(rowPaddingValues),
            col1 = {
                Text("Engine Speed")
            },
            col2 = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    text = "Time[h]"
                )
            },
        )
    }
}

@Composable
@OptIn(ExperimentalGridApi::class)
private fun DiagnosisRecord(
    item: DiagnosisRecordItemUi
) {
    DiagnosisRecordRowTemplate(
        modifier = Modifier
            .padding(rowPaddingValues),
        col1 = {
            Text(text = "${item.code}", textAlign = TextAlign.Center)
        },
        col2 = {
            Text(text = item.name)
        },
        col3 = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "${item.occurrenceCount}",
                textAlign = TextAlign.End
            )
        },
    )
}

@Composable
private fun EngineSpeedRecord(item: EngineSpeedRecordItemUi) {
    EngineSpeedRecordRowTemplate(
        modifier = Modifier.padding(rowPaddingValues),
        col1 = {
            Text("${item.lower} - ${item.upper} r/min")
        },
        col2 = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "${item.time}",
                textAlign = TextAlign.End
            )
        },
    )
}

@Composable
private fun TableHeaderCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        shape = RectangleShape
    ) {
        content()
    }
}

@Composable
@OptIn(ExperimentalGridApi::class)
private fun EngineSpeedRecordRowTemplate(
    modifier: Modifier = Modifier,
    col1: @Composable () -> Unit,
    col2: @Composable () -> Unit,
) {
    Grid(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier),
        config = {
            column(1.fr)
            column(0.20f)
        }
    ) {
        col1()
        col2()
    }
}

@Composable
@OptIn(ExperimentalGridApi::class)
private fun DiagnosisRecordRowTemplate(
    modifier: Modifier = Modifier,
    col1: @Composable () -> Unit,
    col2: @Composable () -> Unit,
    col3: @Composable () -> Unit,
) {
    Grid(
        modifier = Modifier
            .fillMaxWidth().then(modifier),
        config = {
            column(0.20f)
            column(1.fr)
            column(0.15f)
        }
    ) {
        col1()
        col2()
        col3()
    }
}

@Composable
@Preview
private fun DiagnosisRecordScreenPreview() {
    val uiState = DiagnosisRecordUiState(
        serialNumber = "6S1-8591A-53",
        diagnosisRecords = List(160) {
            DiagnosisRecordItemUi(5, "Test Sensor", 10)
        },
        engineSpeedRecords = List(160) {
            EngineSpeedRecordItemUi(1000, 2000, 3.5)
        }
    )
    DiagnosisRecordScreen(uiState = uiState)
}