package dev.sxxxi.multiplatform.domain.repository.sntdb

import co.touchlab.kermit.Logger
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothConnectionState
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothRequest
import dev.sxxxi.multiplatform.domain.model.bluetooth.BluetoothResponse
import dev.sxxxi.multiplatform.domain.model.sntdb.DataUnit
import dev.sxxxi.multiplatform.domain.model.sntdb.EngineData
import dev.sxxxi.multiplatform.domain.repository.bluetooth.BluetoothConnectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EngineDataRepositoryImpl : EngineDataRepository {
    private val _engineData = MutableStateFlow(List(5) { num ->
        EngineData(
            id = num,
            opCode = intArrayOf(0x01, 0x02),
            unit = DataUnit.Volts
        )
    })
    override val engineData: StateFlow<List<EngineData>> = _engineData.asStateFlow()

    override fun updateEngineDataValues(newData: List<EngineData>) {
        _engineData.value = newData
    }
}