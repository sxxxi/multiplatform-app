package dev.sxxxi.multiplatform.domain.model.sntdb

enum class ConversionMode(
    val value: Int
) {
    Calc(0x01),
    Map(0x02),
    Pat(0x10),
    Switch(0x04),
    Special(0x80)
}