package dev.sxxxi.multiplatform.domain.model.sntdb

import multiplatform.shared.generated.resources.Res
import multiplatform.shared.generated.resources.data_unit_volts
import org.jetbrains.compose.resources.StringResource

sealed class DataUnit(val stringRes: StringResource) {
    data object Volts: DataUnit(Res.string.data_unit_volts)
}
