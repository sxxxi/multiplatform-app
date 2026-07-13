package dev.sxxxi.multiplatform.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sxxxi.multiplatform.ui.navigation.NavRoot
import dev.sxxxi.multiplatform.ui.widget.BottomBarViewModel
import dev.sxxxi.multiplatform.ui.widget.BottomBarWidget
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalGridApi::class)
@Composable
@Preview
fun App() {
    val bottomBarViewModel: BottomBarViewModel = koinViewModel()
    val bottomBarUiState by bottomBarViewModel.uiState.collectAsStateWithLifecycle()

    MaterialTheme {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize(),
        ) {
            NavRoot(
                modifier = Modifier
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
            )
            BottomBarWidget(
                scanResults = bottomBarUiState.scanResults,
                onStartScan = { bottomBarViewModel.scan() },
                onStopScan = { bottomBarViewModel.stopScan() },
            )
        }
    }
}