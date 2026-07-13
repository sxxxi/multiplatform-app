package dev.sxxxi.multiplatform.ui.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.sxxxi.multiplatform.ui.diagnosisrecord.DiagnosisRecordScreen
import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorScreen
import dev.sxxxi.multiplatform.ui.enginemonitor.EngineMonitorViewModel
import dev.sxxxi.multiplatform.ui.mainmenu.MainMenuScreen
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<Screen>.mainMenu(navigate: (Screen) -> Unit) {
    entry<MainMenu> {
        MainMenuScreen(
            onNavigateEngineMonitor = { navigate(EngineMonitor) },
            onNavigateDiagnosisRecord = { navigate(DiagnosisRecord) }
        )
    }
}

fun EntryProviderScope<Screen>.engineMonitor() {
    entry<EngineMonitor> {
        val engineMonitorViewModel: EngineMonitorViewModel = koinViewModel()
        val uiState by engineMonitorViewModel.engineMonitorUiState.collectAsStateWithLifecycle()
        EngineMonitorScreen(uiState = uiState)
    }
}

fun EntryProviderScope<Screen>.diagnosisRecord() {
    entry<DiagnosisRecord> {
        DiagnosisRecordScreen()
    }
}