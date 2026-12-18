package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AlertConfig
import com.example.model.AppLanguage
import com.example.model.FuelType
import com.example.model.ThemeMode
import com.example.model.VehicleConfig
import com.example.model.VehicleType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.riderDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rider_management_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val VEHICLE_TYPE = stringPreferencesKey("vehicle_type")
        val FUEL_TYPE = stringPreferencesKey("fuel_type")
        val MILEAGE = doublePreferencesKey("mileage_km_per_unit")
        val FUEL_PRICE = doublePreferencesKey("fuel_price_per_unit")
        val MIN_PROFIT_PER_KM = doublePreferencesKey("min_profit_per_km")
        val MIN_PROFIT_PER_HOUR = doublePreferencesKey("min_profit_per_hour")
        val DAILY_TARGET = doublePreferencesKey("daily_target")
        val WEEKLY_TARGET = doublePreferencesKey("weekly_target")
        val MONTHLY_TARGET = doublePreferencesKey("monthly_target")

        val ALERT_SOUND = booleanPreferencesKey("alert_sound")
        val ALERT_VIBRATION = booleanPreferencesKey("alert_vibration")
        val ALERT_GREEN = booleanPreferencesKey("alert_green")
        val ALERT_YELLOW = booleanPreferencesKey("alert_yellow")
        val ALERT_RED = booleanPreferencesKey("alert_red")
        val BACKGROUND_MONITOR = booleanPreferencesKey("background_monitor")

        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val vehicleConfig: Flow<VehicleConfig> = context.riderDataStore.data.map { prefs ->
        val vehicleType = VehicleType.fromString(prefs[Keys.VEHICLE_TYPE])
        VehicleConfig(
            vehicleType = vehicleType,
            fuelType = FuelType.fromString(prefs[Keys.FUEL_TYPE] ?: vehicleType.defaultFuel.name),
            mileageKmPerUnit = prefs[Keys.MILEAGE] ?: vehicleType.defaultMileage,
            fuelPricePerUnit = prefs[Keys.FUEL_PRICE] ?: vehicleType.defaultFuelPrice,
            minProfitPerKm = prefs[Keys.MIN_PROFIT_PER_KM] ?: 8.0,
            minProfitPerHour = prefs[Keys.MIN_PROFIT_PER_HOUR] ?: 150.0,
            dailyTarget = prefs[Keys.DAILY_TARGET] ?: 1200.0,
            weeklyTarget = prefs[Keys.WEEKLY_TARGET] ?: 7500.0,
            monthlyTarget = prefs[Keys.MONTHLY_TARGET] ?: 30000.0
        )
    }

    val alertConfig: Flow<AlertConfig> = context.riderDataStore.data.map { prefs ->
        AlertConfig(
            soundEnabled = prefs[Keys.ALERT_SOUND] ?: true,
            vibrationEnabled = prefs[Keys.ALERT_VIBRATION] ?: true,
            alertOnGreen = prefs[Keys.ALERT_GREEN] ?: true,
            alertOnYellow = prefs[Keys.ALERT_YELLOW] ?: true,
            alertOnRed = prefs[Keys.ALERT_RED] ?: false,
            backgroundMonitoringEnabled = prefs[Keys.BACKGROUND_MONITOR] ?: false
        )
    }

    val appLanguage: Flow<AppLanguage> = context.riderDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE])
    }

    val themeMode: Flow<ThemeMode> = context.riderDataStore.data.map { prefs ->
        ThemeMode.fromString(prefs[Keys.THEME_MODE])
    }

    suspend fun getVehicleConfigOnce(): VehicleConfig = vehicleConfig.first()

    suspend fun getAlertConfigOnce(): AlertConfig = alertConfig.first()

    suspend fun getLanguageOnce(): AppLanguage = appLanguage.first()

    suspend fun saveVehicleConfig(config: VehicleConfig) {
        context.riderDataStore.edit { prefs ->
            prefs[Keys.VEHICLE_TYPE] = config.vehicleType.name
            prefs[Keys.FUEL_TYPE] = config.fuelType.name
            prefs[Keys.MILEAGE] = config.mileageKmPerUnit
            prefs[Keys.FUEL_PRICE] = config.fuelPricePerUnit
            prefs[Keys.MIN_PROFIT_PER_KM] = config.minProfitPerKm
            prefs[Keys.MIN_PROFIT_PER_HOUR] = config.minProfitPerHour
            prefs[Keys.DAILY_TARGET] = config.dailyTarget
            prefs[Keys.WEEKLY_TARGET] = config.weeklyTarget
            prefs[Keys.MONTHLY_TARGET] = config.monthlyTarget
        }
    }

    suspend fun saveAlertConfig(config: AlertConfig) {
        context.riderDataStore.edit { prefs ->
            prefs[Keys.ALERT_SOUND] = config.soundEnabled
            prefs[Keys.ALERT_VIBRATION] = config.vibrationEnabled
            prefs[Keys.ALERT_GREEN] = config.alertOnGreen
            prefs[Keys.ALERT_YELLOW] = config.alertOnYellow
            prefs[Keys.ALERT_RED] = config.alertOnRed
            prefs[Keys.BACKGROUND_MONITOR] = config.backgroundMonitoringEnabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.riderDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.riderDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
