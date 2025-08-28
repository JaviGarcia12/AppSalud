package com.example.appentreno1.ble


import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.util.*

/**
 * BLEManager: escanea, se conecta y lee datos de servicios GATT (por ejemplo, sensor de frecuencia cardíaca).
 * Requiere permisos de LOCATION (Android < 12) y BLUETOOTH_SCAN/BLUETOOTH_CONNECT/BLUETOOTH_ADVERTISE (Android 12+).
 */
@SuppressLint("MissingPermission")
class BleManager(private val context: Context) {

    companion object {
        private const val TAG = "BleManager"

        // UUID estándar de servicio de frecuencia cardíaca
        val HR_SERVICE_UUID: UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
        val HR_MEASUREMENT_CHAR_UUID: UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")

        // Timeout para escaneo en ms
        private const val SCAN_PERIOD: Long = 10000
    }

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        manager.adapter
    }

    private var bleScanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner
    private var scanning = false
    private val handler = Handler(Looper.getMainLooper())

    private val _scanResults = MutableLiveData<List<ScanResult>>(emptyList())
    val scanResults: LiveData<List<ScanResult>> = _scanResults

    private var scanCallback: ScanCallback? = null

    private var bluetoothGatt: BluetoothGatt? = null
    private val _heartRate = MutableLiveData<Int>()
    val heartRate: LiveData<Int> = _heartRate

    /**
     * Iniciar escaneo BLE filtrando por Heart Rate Service.
     */
    fun startScan() {
        if (scanning) return
        if (!hasScanPermissions()) return

        bleScanner = bluetoothAdapter?.bluetoothLeScanner
        if (bleScanner == null) {
            Log.e(TAG, "BluetoothLeScanner no está disponible")
            return
        }

        // Filtro para Heart Rate Service
        val filters = listOf(
            ScanFilter.Builder()
                .setServiceUuid(ParcelUuid(HR_SERVICE_UUID))
                .build()
        )
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        scanCallback = object : ScanCallback() {
            private val results = mutableListOf<ScanResult>()

            override fun onScanResult(callbackType: Int, result: ScanResult) {
                if (!results.any { it.device.address == result.device.address }) {
                    results.add(result)
                    _scanResults.postValue(results)
                }
            }

            override fun onBatchScanResults(results: List<ScanResult>) {
                this.results.clear()
                this.results.addAll(results)
                _scanResults.postValue(this.results)
            }

            override fun onScanFailed(errorCode: Int) {
                Log.e(TAG, "Escaneo fallido: $errorCode")
            }
        }

        handler.postDelayed({
            stopScan()
        }, SCAN_PERIOD)

        scanning = true
        bleScanner?.startScan(filters, settings, scanCallback)
        Log.d(TAG, "Escaneo iniciado")
    }

    /**
     * Detener escaneo BLE.
     */
    fun stopScan() {
        if (scanning && scanCallback != null && hasScanPermissions()) {
            bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback)
            Log.d(TAG, "Escaneo detenido")
        }
        scanCallback = null
        scanning = false
    }

    /**
     * Conectar a un dispositivo BLE a través de su dirección MAC.
     */
    fun connect(address: String) {
        if (!hasConnectPermissions()) return

        val device = bluetoothAdapter?.getRemoteDevice(address)
        if (device == null) {
            Log.e(TAG, "Dispositivo no encontrado con dirección $address")
            return
        }

        bluetoothGatt = device.connectGatt(context, false, gattCallback)
        Log.d(TAG, "Conectando a GATT: $address")
    }

    /**
     * Desconectar y cerrar GATT.
     */
    fun disconnect() {
        bluetoothGatt?.let { gatt ->
            gatt.disconnect()
            gatt.close()
            Log.d(TAG, "Gatt desconectado y cerrado")
        }
        bluetoothGatt = null
    }

    /**
     * BluetoothGattCallback para manejar eventos GATT.
     */
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                Log.d(TAG, "Conectado a GATT servidor. Descubriendo servicios...")
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                Log.d(TAG, "Desconectado de GATT servidor")
                _heartRate.postValue(0)
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d(TAG, "Servicios descubiertos")
                enableHeartRateNotification(gatt)
            } else {
                Log.e(TAG, "Error al descubrir servicios: $status")
            }
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            if (characteristic.uuid == HR_MEASUREMENT_CHAR_UUID) {
                val bpm = parseHeartRate(characteristic.value)
                _heartRate.postValue(bpm)
                Log.d(TAG, "Lectura HR: $bpm BPM")
            }
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS && characteristic.uuid == HR_MEASUREMENT_CHAR_UUID) {
                val bpm = parseHeartRate(characteristic.value)
                _heartRate.postValue(bpm)
                Log.d(TAG, "Lectura HR (read): $bpm BPM")
            }
        }
    }

    /**
     * Habilitar notificaciones en la característica de Heart Rate.
     */
    private fun enableHeartRateNotification(gatt: BluetoothGatt) {
        val service = gatt.getService(HR_SERVICE_UUID) ?: run {
            Log.e(TAG, "Servicio HR no encontrado")
            return
        }
        val hrChar = service.getCharacteristic(HR_MEASUREMENT_CHAR_UUID) ?: run {
            Log.e(TAG, "Característica HR no encontrada")
            return
        }
        gatt.setCharacteristicNotification(hrChar, true)

        // Configurar descriptor para notificaciones (CCC Descriptor)
        val descriptor = hrChar.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"))
        descriptor?.let {
            it.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            gatt.writeDescriptor(it)
        }
        Log.d(TAG, "Notificaciones HR habilitadas")
    }

    /**
     * Parsear los bytes de la característica de frecuencia cardíaca (formato BLE estándar).
     */
    private fun parseHeartRate(data: ByteArray): Int {
        if (data.isEmpty()) return 0
        val flag = data[0].toInt()
        // Si el bit 0 de ‘flag’ es 0, el valor HR está en el segundo byte, de lo contrario ocupa dos bytes.
        return if (flag and 0x01 == 0) {
            data[1].toInt() and 0xFF
        } else {
            ((data[2].toInt() and 0xFF) shl 8) or (data[1].toInt() and 0xFF)
        }
    }

    /**
     * Verificar permisos de escaneo Bluetooth (Android 12+ y <12).
     */
    private fun hasScanPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Verificar permisos de conexión Bluetooth (Android 12+ y <12).
     */
    private fun hasConnectPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Solicitar permisos necesarios (llamar desde Activity antes de usar startScan/connect).
     */
    fun requestPermissions(activity: Activity, requestCode: Int) {
        val perms = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms.add(Manifest.permission.BLUETOOTH_SCAN)
            perms.add(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            perms.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        ActivityCompat.requestPermissions(activity, perms.toTypedArray(), requestCode)
    }
}
