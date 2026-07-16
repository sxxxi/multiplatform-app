package dev.sxxxi.multiplatform.ui.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.sxxxi.multiplatform.ui.diagnosisrecord.DiagnosisRecordItem
import dev.sxxxi.multiplatform.ui.diagnosisrecord.DiagnosisRecordScreen
import dev.sxxxi.multiplatform.ui.diagnosisrecord.DiagnosisRecordUiState
import dev.sxxxi.multiplatform.ui.diagnosisrecord.DiagnosisRecordViewModel
import dev.sxxxi.multiplatform.ui.diagnosisrecord.EngineSpeedRecordItem
import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorScreen
import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorViewModel
import dev.sxxxi.multiplatform.ui.mainmenu.MainMenuScreen
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.mainMenu(navigate: (Screen) -> Unit) {
    entry<MainMenu> {
        MainMenuScreen(
            onNavigateEngineMonitor = { navigate(EngineMonitor) },
            onNavigateDiagnosisRecord = { navigate(DiagnosisRecord) }
        )
    }
}

fun EntryProviderScope<NavKey>.engineMonitor() {
    entry<EngineMonitor> {
        val engineMonitorViewModel: EngineMonitorViewModel = koinViewModel()
        val uiState by engineMonitorViewModel.engineMonitorUiState.collectAsStateWithLifecycle()
        EngineMonitorScreen(uiState = uiState)
    }
}

fun EntryProviderScope<NavKey>.diagnosisRecord() {
    entry<DiagnosisRecord> {
        val viewModel: DiagnosisRecordViewModel = koinViewModel();
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        DiagnosisRecordScreen(uiState = uiState)
    }
}