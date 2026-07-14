package dev.sxxxi.multiplatform

import androidx.compose.ui.window.ComposeUIViewController
import dev.sxxxi.multiplatform.di.initKoin
import dev.sxxxi.multiplatform.ui.app.App

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin {}
    }
) {
    App()
}
