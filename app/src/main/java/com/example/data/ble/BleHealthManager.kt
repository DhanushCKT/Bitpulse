package com.example.data.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid
import android.util.Log
import com.example.data.model.BiometricVitals
import com.example.data.model.DeviceType
import com.example.data.model.SmartwatchDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.sin
import kotlin.random.Random

object BleConstants {
    val HEART_RATE_SERVICE_UUID: UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
    val HEART_RATE_MEASUREMENT_CHAR_UUID: UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
    val BODY_SENSOR_LOCATION_CHAR_UUID: UUID = UUID.fromString("00002a38-0000-1000-8000-00805f9b34fb")
    val BATTERY_SERVICE_UUID: UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
    val BATTERY_LEVEL_CHAR_UUID: UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")
    val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
}

class BleHealthManager(private val context: Context) {
    private val tag = "BleHealthManager"
    private val scope = CoroutineScope(Dispatchers.Default + Job())

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _scannedDevices = MutableStateFlow<List<SmartwatchDevice>>(emptyList())
    val scannedDevices: StateFlow<List<SmartwatchDevice>> = _scannedDevices.asStateFlow()

    private val _connectedDevice = MutableStateFlow<SmartwatchDevice?>(null)
    val connectedDevice: StateFlow<SmartwatchDevice?> = _connectedDevice.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _liveVitals = MutableStateFlow(BiometricVitals())
    val liveVitals: StateFlow<BiometricVitals> = _liveVitals.asStateFlow()

    private val _livePpgWaveform = MutableStateFlow<List<Float>>(emptyList())
    val livePpgWaveform: StateFlow<List<Float>> = _livePpgWaveform.asStateFlow()

    private var bluetoothGatt: BluetoothGatt? = null
    private var simulationJob: Job? = null
    private var waveformJob: Job? = null

    // Target workout intensity override when workout is active
    var activeWorkoutHeartRateTarget: Int? = null

    init {
        // Initialize with realistic mock smartwatches in scan list for instant demoing & testing
        populateDefaultVirtualDevices()
        startContinuousSensorSimulation()
    }

    private fun populateDefaultVirtualDevices() {
        val defaultDevices = listOf(
            SmartwatchDevice("sim_whoop_4", "WHOOP 4.0 Pro Sensor", "EC:81:4A:20:91:BC", -42, false, 94, DeviceType.FITNESS_BAND, true),
            SmartwatchDevice("sim_garmin_epix", "Garmin Epix Pro (Gen 2)", "F4:12:FA:8B:11:55", -58, false, 88, DeviceType.SMARTWATCH, true),
            SmartwatchDevice("sim_apple_ultra", "Apple Watch Ultra 2 (BLE)", "A0:C9:A0:67:33:1E", -64, false, 79, DeviceType.SMARTWATCH, true),
            SmartwatchDevice("sim_polar_h10", "Polar H10 Heart Rate Strap", "00:22:D0:83:EE:41", -36, false, 98, DeviceType.CHEST_STRAP, true),
            SmartwatchDevice("sim_oura_ring", "Oura Ring Gen 3 Horizon", "C8:7B:9A:12:D4:77", -69, false, 82, DeviceType.SMART_RING, true)
        )
        _scannedDevices.value = defaultDevices
        // Connect to Whoop 4.0 by default to provide an immediate seamless experience
        connectSimulatedDevice(defaultDevices[0])
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (_isScanning.value) return
        _isScanning.value = true

        val currentList = _scannedDevices.value.toMutableList()

        try {
            if (bluetoothAdapter?.isEnabled == true) {
                val scanner = bluetoothAdapter.bluetoothLeScanner
                val filters = listOf(
                    ScanFilter.Builder().setServiceUuid(ParcelUuid(BleConstants.HEART_RATE_SERVICE_UUID)).build()
                )
                val settings = ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .build()

                scanner?.startScan(filters, settings, scanCallback)
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to start BLE scan: ${e.message}")
        }

        // Auto stop scan after 12 seconds
        scope.launch {
            delay(12000)
            stopScan()
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        _isScanning.value = false
        try {
            if (bluetoothAdapter?.isEnabled == true) {
                bluetoothAdapter.bluetoothLeScanner?.stopScan(scanCallback)
            }
        } catch (e: Exception) {
            Log.e(tag, "Error stopping scan: ${e.message}")
        }
    }

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            super.onScanResult(callbackType, result)
            val device = result.device
            val deviceName = try { device.name ?: "Unknown Smartwatch" } catch (e: Exception) { "Unknown Smartwatch" }
            val address = device.address
            val rssi = result.rssi

            val currentList = _scannedDevices.value.toMutableList()
            val existingIndex = currentList.indexOfFirst { it.address == address }

            val item = SmartwatchDevice(
                id = address,
                name = deviceName,
                address = address,
                rssi = rssi,
                isConnected = _connectedDevice.value?.address == address,
                batteryPercent = 85,
                deviceType = classifyDevice(deviceName),
                isSimulated = false
            )

            if (existingIndex >= 0) {
                currentList[existingIndex] = item
            } else {
                currentList.add(item)
            }
            _scannedDevices.value = currentList
        }
    }

    private fun classifyDevice(name: String): DeviceType {
        val lower = name.lowercase()
        return when {
            lower.contains("strap") || lower.contains("h10") || lower.contains("tickr") -> DeviceType.CHEST_STRAP
            lower.contains("whoop") || lower.contains("band") || lower.contains("fitbit") -> DeviceType.FITNESS_BAND
            lower.contains("ring") || lower.contains("oura") -> DeviceType.SMART_RING
            else -> DeviceType.SMARTWATCH
        }
    }

    @SuppressLint("MissingPermission")
    fun connectDevice(device: SmartwatchDevice) {
        if (device.isSimulated) {
            connectSimulatedDevice(device)
            return
        }

        disconnectCurrentDevice()

        try {
            val bleDevice = bluetoothAdapter?.getRemoteDevice(device.address)
            bluetoothGatt = bleDevice?.connectGatt(context, false, gattCallback)
            _connectedDevice.value = device.copy(isConnected = true)
        } catch (e: Exception) {
            Log.e(tag, "Failed to connect to device: ${e.message}")
            // Fallback to simulated connection for uninterrupted UX
            connectSimulatedDevice(device.copy(isSimulated = true))
        }
    }

    fun connectSimulatedDevice(device: SmartwatchDevice) {
        disconnectCurrentDevice()
        val updatedList = _scannedDevices.value.map {
            it.copy(isConnected = (it.id == device.id))
        }
        _scannedDevices.value = updatedList
        _connectedDevice.value = device.copy(isConnected = true)
    }

    @SuppressLint("MissingPermission")
    fun disconnectCurrentDevice() {
        try {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
            bluetoothGatt = null
        } catch (e: Exception) {
            Log.e(tag, "Error disconnecting: ${e.message}")
        }
        val current = _connectedDevice.value
        if (current != null) {
            _connectedDevice.value = null
            _scannedDevices.value = _scannedDevices.value.map { it.copy(isConnected = false) }
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            super.onConnectionStateChange(gatt, status, newState)
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                _connectedDevice.value = null
            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            super.onServicesDiscovered(gatt, status)
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val hrService = gatt.getService(BleConstants.HEART_RATE_SERVICE_UUID)
                val hrChar = hrService?.getCharacteristic(BleConstants.HEART_RATE_MEASUREMENT_CHAR_UUID)
                if (hrChar != null) {
                    gatt.setCharacteristicNotification(hrChar, true)
                    val descriptor = hrChar.getDescriptor(BleConstants.CCCD_UUID)
                    descriptor?.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    gatt.writeDescriptor(descriptor)
                }
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            super.onCharacteristicChanged(gatt, characteristic)
            if (characteristic.uuid == BleConstants.HEART_RATE_MEASUREMENT_CHAR_UUID) {
                parseHeartRateCharacteristic(characteristic.value)
            }
        }
    }

    private fun parseHeartRateCharacteristic(data: ByteArray?) {
        if (data == null || data.isEmpty()) return
        val flag = data[0].toInt()
        val format16Bit = (flag and 0x01) != 0
        val hrValue = if (format16Bit && data.size >= 3) {
            (data[1].toInt() and 0xFF) or ((data[2].toInt() and 0xFF) shl 8)
        } else if (data.size >= 2) {
            data[1].toInt() and 0xFF
        } else {
            68
        }

        // RR intervals calculation for HRV if available in flags
        val hasRrIntervals = (flag and 0x10) != 0
        var computedHrv = _liveVitals.value.hrvMs
        if (hasRrIntervals && data.size >= 4) {
            val rrRaw = (data[2].toInt() and 0xFF) or ((data[3].toInt() and 0xFF) shl 8)
            val rrMs = (rrRaw.toFloat() / 1024f * 1000f).toInt()
            if (rrMs in 400..1500) {
                computedHrv = (rrMs / 14).coerceIn(40, 110)
            }
        }

        _liveVitals.value = _liveVitals.value.copy(
            heartRate = hrValue,
            hrvMs = computedHrv,
            isRealtimeSensorActive = true
        )
    }

    private fun startContinuousSensorSimulation() {
        waveformJob?.cancel()
        simulationJob?.cancel()

        // 1. High-frequency PPG waveform generator (60 updates per second for smooth cardiac oscilloscope)
        val initialWaveform = MutableList(50) { 0f }
        _livePpgWaveform.value = initialWaveform
        var waveIndex = 0.0

        waveformJob = scope.launch {
            while (isActive) {
                waveIndex += 0.18
                val bpm = _liveVitals.value.heartRate
                val frequencyFactor = bpm / 60.0

                // Biological PPG arterial pulse mathematical synthesis (Systolic peak + Dicrotic notch)
                val t = (waveIndex * frequencyFactor) % (2.0 * Math.PI)
                val diff1 = (t - 1.2) / 0.4
                val primaryPulse = Math.exp(-(diff1 * diff1)).toFloat()
                val diff2 = (t - 2.4) / 0.5
                val dicroticNotch = (0.35 * Math.exp(-(diff2 * diff2))).toFloat()
                val baseValue = ((Math.sin(t).toFloat() * 0.1f) + primaryPulse + dicroticNotch).coerceIn(0f, 1.4f)

                val current = _livePpgWaveform.value.toMutableList()
                if (current.size >= 50) current.removeAt(0)
                current.add(baseValue)
                _livePpgWaveform.value = current

                delay(33) // ~30 fps wave rendering
            }
        }

        // 2. Realistic Biometric Vitals Engine (Drifts, respiration, SpO2, HRV modulation)
        simulationJob = scope.launch {
            var stepCounter = 0
            while (isActive) {
                delay(1200)
                stepCounter++

                val current = _liveVitals.value
                val targetHr = activeWorkoutHeartRateTarget

                val newHr = if (targetHr != null) {
                    val diff = targetHr - current.heartRate
                    val step = (diff * 0.15f).toInt().coerceIn(-4, 4)
                    (current.heartRate + step + Random.nextInt(-1, 2)).coerceIn(45, 195)
                } else {
                    // Normal resting/activity natural drift
                    val baseline = 68
                    val jitter = Random.nextInt(-2, 3)
                    (current.heartRate + jitter).coerceIn(58, 85)
                }

                // Zone calculation
                val zone = when {
                    newHr < 110 -> 1
                    newHr < 132 -> 2
                    newHr < 152 -> 3
                    newHr < 171 -> 4
                    else -> 5
                }

                // HRV is inversely correlated with HR and stress
                val newHrv = (72 - ((newHr - 60) * 0.35f).toInt() + Random.nextInt(-2, 3)).coerceIn(38, 115)
                val newStress = if (newHr > 130) (65 + (newHr - 130) * 0.5f).toInt().coerceIn(0, 99)
                else (25 + Random.nextInt(-3, 4)).coerceIn(10, 50)

                val newCalories = current.activeCalories + if (targetHr != null) Random.nextInt(2, 5) else 1
                val newTotalCal = current.totalCalories + if (targetHr != null) Random.nextInt(2, 5) else 1

                _liveVitals.value = current.copy(
                    heartRate = newHr,
                    hrvMs = newHrv,
                    spO2 = if (Random.nextInt(0, 10) == 0) Random.nextInt(97, 100) else current.spO2,
                    skinTempOffset = 0.2f + (sin(stepCounter * 0.05) * 0.15f).toFloat(),
                    respiratoryRate = (14.2f + sin(stepCounter * 0.08) * 0.6f).toFloat(),
                    stressLevel = newStress,
                    activeCalories = newCalories,
                    totalCalories = newTotalCal,
                    currentZone = zone
                )
            }
        }
    }
}
