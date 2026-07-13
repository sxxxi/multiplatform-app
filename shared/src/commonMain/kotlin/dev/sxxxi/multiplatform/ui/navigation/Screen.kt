package dev.sxxxi.multiplatform.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen : NavKey

@Serializable
data object MainMenu : Screen

@Serializable
data object EngineMonitor : Screen

@Serializable
data object DiagnosisRecord : Screen