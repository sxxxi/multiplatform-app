package dev.sxxxi.multiplatform.ui.mainmenu

import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import multiplatform.shared.generated.resources.Res
import multiplatform.shared.generated.resources.mainmenu_btn_diag_record
import multiplatform.shared.generated.resources.mainmenu_btn_engine_monitor
import multiplatform.shared.generated.resources.mainmenu_btn_oil_change_record
import multiplatform.shared.generated.resources.mainmenu_btn_rc_reset
import multiplatform.shared.generated.resources.mainmenu_btn_saved_files
import multiplatform.shared.generated.resources.mainmenu_btn_settings
import multiplatform.shared.generated.resources.mainmenu_btn_tachometer
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val navButtonModifier = Modifier
    .fillMaxSize()
    .padding(4.dp)

@Composable
@OptIn(ExperimentalGridApi::class)
fun MainMenuScreen(
    onNavigateEngineMonitor: () -> Unit = {},
    onNavigateDiagnosisRecord: () -> Unit = {},
) {
    Grid(
        config = {
            repeat(2) {
                column(0.5f)
            }
        }
    ) {
        NavButton(
            label = Res.string.mainmenu_btn_diag_record,
            onClick = onNavigateDiagnosisRecord
        )
        NavButton(
            label = Res.string.mainmenu_btn_engine_monitor,
            onClick = onNavigateEngineMonitor
        )
        /*
        NavButton(
            label = Res.string.mainmenu_btn_tachometer,
            onClick = {  }
        )
        NavButton(
            label = Res.string.mainmenu_btn_saved_files,
            onClick = {  }
        )
        NavButton(
            label = Res.string.mainmenu_btn_rc_reset,
            onClick = {  }
        )
        NavButton(
            label = Res.string.mainmenu_btn_oil_change_record,
            onClick = {  }
        )
        NavButton(
            label = Res.string.mainmenu_btn_settings,
            onClick = {  }
        )
         */
    }
}

@Composable
private fun NavButton(
    label: StringResource,
    onClick: () -> Unit,
) {
    Button(
        modifier = navButtonModifier,
        onClick = onClick,
        shape = ShapeDefaults.ExtraSmall,
    ) {
        Text(
            text = stringResource(label),
        )
    }
}