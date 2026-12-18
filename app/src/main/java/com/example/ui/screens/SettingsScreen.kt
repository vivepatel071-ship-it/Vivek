package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AlertConfig
import com.example.model.AppLanguage
import com.example.model.FuelType
import com.example.model.ThemeMode
import com.example.model.VehicleConfig
import com.example.model.VehicleType
import com.example.ui.AppStrings
import com.example.ui.RiderUiState

@Composable
fun SettingsScreen(
    state: RiderUiState,
    strings: AppStrings,
    onSaveVehicleConfig: (VehicleConfig) -> Unit,
    onSaveAlertConfig: (AlertConfig) -> Unit,
    onTestAlertSound: () -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onEnableNotificationAccess: () -> Unit,
    onRequestPostNotificationPermission: () -> Unit,
    onShowSavedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedVehicle by remember(state.vehicleConfig.vehicleType) {
        mutableStateOf(state.vehicleConfig.vehicleType)
    }
    var selectedFuel by remember(state.vehicleConfig.fuelType) {
        mutableStateOf(state.vehicleConfig.fuelType)
    }
    var mileageText by remember(state.vehicleConfig.mileageKmPerUnit) {
        mutableStateOf(state.vehicleConfig.mileageKmPerUnit.toString())
    }
    var fuelPriceText by remember(state.vehicleConfig.fuelPricePerUnit) {
        mutableStateOf(state.vehicleConfig.fuelPricePerUnit.toString())
    }
    var minKmText by remember(state.vehicleConfig.minProfitPerKm) {
        mutableStateOf(state.vehicleConfig.minProfitPerKm.toString())
    }
    var minHrText by remember(state.vehicleConfig.minProfitPerHour) {
        mutableStateOf(state.vehicleConfig.minProfitPerHour.toString())
    }
    var dailyText by remember(state.vehicleConfig.dailyTarget) {
        mutableStateOf(state.vehicleConfig.dailyTarget.toInt().toString())
    }
    var weeklyText by remember(state.vehicleConfig.weeklyTarget) {
        mutableStateOf(state.vehicleConfig.weeklyTarget.toInt().toString())
    }
    var monthlyText by remember(state.vehicleConfig.monthlyTarget) {
        mutableStateOf(state.vehicleConfig.monthlyTarget.toInt().toString())
    }

    LaunchedEffect(state.vehicleConfig) {
        selectedVehicle = state.vehicleConfig.vehicleType
        selectedFuel = state.vehicleConfig.fuelType
        mileageText = state.vehicleConfig.mileageKmPerUnit.toString()
        fuelPriceText = state.vehicleConfig.fuelPricePerUnit.toString()
        minKmText = state.vehicleConfig.minProfitPerKm.toString()
        minHrText = state.vehicleConfig.minProfitPerHour.toString()
        dailyText = state.vehicleConfig.dailyTarget.toInt().toString()
        weeklyText = state.vehicleConfig.weeklyTarget.toInt().toString()
        monthlyText = state.vehicleConfig.monthlyTarget.toInt().toString()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Language & Theme Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.appearanceLanguage,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(strings.languageLabel, style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.language == AppLanguage.ENGLISH,
                            onClick = { onChangeLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English") },
                            modifier = Modifier.testTag("lang_english_chip")
                        )
                        FilterChip(
                            selected = state.language == AppLanguage.HINDI,
                            onClick = { onChangeLanguage(AppLanguage.HINDI) },
                            label = { Text("हिन्दी (Hindi)") },
                            modifier = Modifier.testTag("lang_hindi_chip")
                        )
                    }

                    Text(strings.themeLabel, style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.themeMode == ThemeMode.SYSTEM,
                            onClick = { onChangeThemeMode(ThemeMode.SYSTEM) },
                            label = { Text(strings.themeSystem) }
                        )
                        FilterChip(
                            selected = state.themeMode == ThemeMode.LIGHT,
                            onClick = { onChangeThemeMode(ThemeMode.LIGHT) },
                            label = { Text(strings.themeLight) }
                        )
                        FilterChip(
                            selected = state.themeMode == ThemeMode.DARK,
                            onClick = { onChangeThemeMode(ThemeMode.DARK) },
                            label = { Text(strings.themeDark) }
                        )
                    }
                }
            }
        }

        // Vehicle & Expense Settings Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.vehicleSettings,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            VehicleType.BIKE to strings.vehicleBike,
                            VehicleType.SCOOTER to strings.vehicleScooter,
                            VehicleType.CAR to strings.vehicleCar,
                            VehicleType.EV to strings.vehicleEv
                        ).forEach { (type, label) ->
                            FilterChip(
                                selected = selectedVehicle == type,
                                onClick = {
                                    selectedVehicle = type
                                    selectedFuel = type.defaultFuel
                                    mileageText = type.defaultMileage.toString()
                                    fuelPriceText = type.defaultFuelPrice.toString()
                                },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text(strings.fuelType, style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FuelType.entries.forEach { fuel ->
                            FilterChip(
                                selected = selectedFuel == fuel,
                                onClick = { selectedFuel = fuel },
                                label = { Text(fuel.name) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mileageText,
                            onValueChange = { mileageText = it },
                            label = { Text(strings.mileageLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = fuelPriceText,
                            onValueChange = { fuelPriceText = it },
                            label = { Text(strings.fuelPriceLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minKmText,
                            onValueChange = { minKmText = it },
                            label = { Text(strings.minProfitKmLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minHrText,
                            onValueChange = { minHrText = it },
                            label = { Text(strings.minProfitHrLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dailyText,
                            onValueChange = { dailyText = it },
                            label = { Text(strings.dailyTargetLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weeklyText,
                            onValueChange = { weeklyText = it },
                            label = { Text(strings.weeklyTargetLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = monthlyText,
                        onValueChange = { monthlyText = it },
                        label = { Text(strings.monthlyTargetLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val updated = VehicleConfig(
                                vehicleType = selectedVehicle,
                                fuelType = selectedFuel,
                                mileageKmPerUnit = mileageText.toDoubleOrNull()?.coerceAtLeast(1.0)
                                    ?: state.vehicleConfig.mileageKmPerUnit,
                                fuelPricePerUnit = fuelPriceText.toDoubleOrNull()?.coerceAtLeast(0.0)
                                    ?: state.vehicleConfig.fuelPricePerUnit,
                                minProfitPerKm = minKmText.toDoubleOrNull()?.coerceAtLeast(0.0)
                                    ?: state.vehicleConfig.minProfitPerKm,
                                minProfitPerHour = minHrText.toDoubleOrNull()?.coerceAtLeast(0.0)
                                    ?: state.vehicleConfig.minProfitPerHour,
                                dailyTarget = dailyText.toDoubleOrNull()?.coerceAtLeast(100.0)
                                    ?: state.vehicleConfig.dailyTarget,
                                weeklyTarget = weeklyText.toDoubleOrNull()?.coerceAtLeast(500.0)
                                    ?: state.vehicleConfig.weeklyTarget,
                                monthlyTarget = monthlyText.toDoubleOrNull()?.coerceAtLeast(1000.0)
                                    ?: state.vehicleConfig.monthlyTarget
                            )
                            onSaveVehicleConfig(updated)
                            onShowSavedMessage(strings.settingsSaved)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_vehicle_settings_button")
                    ) {
                        Text(strings.saveSettings)
                    }
                }
            }
        }

        // Alert Preferences & Background Monitoring Card
        item {
            val alert = state.alertConfig
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.alertSettings,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    SettingToggleRow(
                        title = strings.bgMonitorTitle,
                        subtitle = strings.bgMonitorDesc,
                        checked = alert.backgroundMonitoringEnabled,
                        onCheckedChange = {
                            onSaveAlertConfig(alert.copy(backgroundMonitoringEnabled = it))
                        }
                    )
                    SettingToggleRow(
                        title = strings.soundAlerts,
                        checked = alert.soundEnabled,
                        onCheckedChange = { onSaveAlertConfig(alert.copy(soundEnabled = it)) }
                    )
                    SettingToggleRow(
                        title = strings.vibrationAlerts,
                        checked = alert.vibrationEnabled,
                        onCheckedChange = { onSaveAlertConfig(alert.copy(vibrationEnabled = it)) }
                    )
                    SettingToggleRow(
                        title = strings.bestOrderAlerts,
                        checked = alert.alertOnGreen,
                        onCheckedChange = { onSaveAlertConfig(alert.copy(alertOnGreen = it)) }
                    )
                    SettingToggleRow(
                        title = strings.averageOrderAlerts,
                        checked = alert.alertOnYellow,
                        onCheckedChange = { onSaveAlertConfig(alert.copy(alertOnYellow = it)) }
                    )
                    SettingToggleRow(
                        title = strings.lowProfitAlerts,
                        checked = alert.alertOnRed,
                        onCheckedChange = { onSaveAlertConfig(alert.copy(alertOnRed = it)) }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onTestAlertSound,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(strings.testAlertSound)
                    }
                }
            }
        }

        // Beginner Setup & Permission Guide Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.beginnerGuideTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(strings.beginnerStep1, style = MaterialTheme.typography.bodySmall)
                    Text(strings.beginnerStep2, style = MaterialTheme.typography.bodySmall)
                    Text(strings.beginnerStep3, style = MaterialTheme.typography.bodySmall)
                    Text(strings.beginnerStep4, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = strings.noPasswordNote,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onEnableNotificationAccess,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(strings.enableNotifAccess, maxLines = 1)
                        }
                        if (!state.postNotificationsGranted) {
                            OutlinedButton(
                                onClick = onRequestPostNotificationPermission,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(strings.notifPermissionBtn, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
