package dev.sxxxi.multiplatform.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import dev.sxxxi.multiplatform.ui.screens.EngineMonitorScreen
import dev.sxxxi.multiplatform.ui.screens.MainMenuScreen


@Composable
fun NavRoot(modifier: Modifier) {
    val backStack = rememberSerializable(
        serializer = SnapshotStateListSerializer()
    ) { mutableStateListOf<Screen>(MainMenu) }

    val entryProvider: (Any) -> NavEntry<Any> = entryProvider {
        entry<MainMenu> {
            MainMenuScreen(onNavigateEngineMonitor = { backStack.add(EngineMonitor) })
        }
        entry<EngineMonitor> { EngineMonitorScreen() }
    }

    Column(modifier = modifier) {
        NavDisplay(
            modifier = Modifier.fillMaxSize(),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider,
        )
    }
}

