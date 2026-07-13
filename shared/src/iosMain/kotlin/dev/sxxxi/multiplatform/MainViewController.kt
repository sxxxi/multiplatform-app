package dev.sxxxi.multiplatform

import androidx.compose.ui.window.ComposeUIViewController
import dev.sxxxi.multiplatform.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin {}
    }
) {
    App()
}
