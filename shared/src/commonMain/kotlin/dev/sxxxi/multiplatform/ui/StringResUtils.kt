package dev.sxxxi.multiplatform.ui

import dev.sxxxi.multiplatform.domain.model.sntdb.Diagnosis
import multiplatform.shared.generated.resources.Res
import multiplatform.shared.generated.resources.diag_air_pressure_sensor
import multiplatform.shared.generated.resources.diag_air_temperature_sensor
import multiplatform.shared.generated.resources.diag_aps
import multiplatform.shared.generated.resources.diag_battery_voltage
import multiplatform.shared.generated.resources.diag_cam_position_sensor_ex
import multiplatform.shared.generated.resources.diag_cam_position_sensor_port_in
import multiplatform.shared.generated.resources.diag_cam_position_sensor_stbd_in
import multiplatform.shared.generated.resources.diag_electronic_throttle_system
import multiplatform.shared.generated.resources.diag_engine_shut_off_switch
import multiplatform.shared.generated.resources.diag_engine_temperature_sensor
import multiplatform.shared.generated.resources.diag_etv_power_supply
import multiplatform.shared.generated.resources.diag_immobilizer
import multiplatform.shared.generated.resources.diag_knock_sensor
import multiplatform.shared.generated.resources.diag_main_power_supply
import multiplatform.shared.generated.resources.diag_neutral_switch
import multiplatform.shared.generated.resources.diag_ocv_port
import multiplatform.shared.generated.resources.diag_ocv_stbd
import multiplatform.shared.generated.resources.diag_oil_pressure_sensor
import multiplatform.shared.generated.resources.diag_pulser_coil
import multiplatform.shared.generated.resources.diag_shift_cutoff_switch
import multiplatform.shared.generated.resources.diag_tps
import multiplatform.shared.generated.resources.diag_water_in_fuel
import multiplatform.shared.generated.resources.undefined
import org.jetbrains.compose.resources.StringResource

object StringResUtils {
    fun diagnosisName(diagnosisId: Int): StringResource = when (diagnosisId) {
        0xA001 -> Res.string.diag_pulser_coil
        0xA005 -> Res.string.diag_battery_voltage
        0xA007 -> Res.string.diag_air_temperature_sensor
        0xA00A -> Res.string.diag_water_in_fuel
        0xA00B -> Res.string.diag_neutral_switch
        0xA00C -> Res.string.diag_engine_shut_off_switch
        0xA00D -> Res.string.diag_air_pressure_sensor
        0xA012 -> Res.string.diag_engine_temperature_sensor
        0xA014 -> Res.string.diag_shift_cutoff_switch
        0xA015 -> Res.string.diag_oil_pressure_sensor
        0xA02D -> Res.string.diag_cam_position_sensor_ex
        0xA02E -> Res.string.diag_cam_position_sensor_stbd_in
        0xA02F -> Res.string.diag_cam_position_sensor_port_in
        0xA032 -> Res.string.diag_ocv_stbd
        0xA033 -> Res.string.diag_ocv_port
        0xA034 -> Res.string.diag_knock_sensor
        0xA036 -> Res.string.diag_tps
        0xA037 -> Res.string.diag_aps
        0xA038 -> Res.string.diag_electronic_throttle_system
        0xA047 -> Res.string.diag_immobilizer
        0xA05F -> Res.string.diag_main_power_supply
        0xA062 -> Res.string.diag_etv_power_supply
        else -> Res.string.undefined
    }
}