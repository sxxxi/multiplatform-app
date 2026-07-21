package dev.sxxxi.multiplatform.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sxxxi.multiplatform.ui.navigation.NavRoot
import dev.sxxxi.multiplatform.ui.theme.MultiplatformTheme
import dev.sxxxi.multiplatform.ui.widget.BottomBarWidget
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalGridApi::class)
@Composable
@Preview
fun App() {
    val appViewModel: AppViewModel = koinViewModel()
    val bottomBarUiState by appViewModel.uiState.collectAsStateWithLifecycle()

    MultiplatformTheme {
        Scaffold(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background),
            contentWindowInsets = WindowInsets.safeDrawing
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
            ) {
                NavRoot(
                    modifier = Modifier
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.background)
                )
                BottomBarWidget(
                    uiState = bottomBarUiState,
                    onStartScan = { appViewModel.scan() },
                    onStopScan = { appViewModel.stopScan() },
                    onConnect = appViewModel::connect,
                    onDisconnect = appViewModel::disconnect,
                    onSend = appViewModel::sendRequest,
                )
            }
        }
    }
}