package dev.sxxxi.multiplatform.domain.bluetooth

import kotlin.uuid.Uuid

data class BleDevice(
    val id: Uuid,
    val name: String?,
)

