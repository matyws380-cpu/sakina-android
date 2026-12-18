package com.example.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class CompassAccuracy(
  val arabicLabel: String,
  val needsCalibration: Boolean,
) {
  HIGH("عالية", false),
  MEDIUM("متوسطة", false),
  LOW("منخفضة • حرّك الهاتف بشكل 8", true),
  UNRELIABLE("غير معايرة • حرّك الهاتف بشكل 8", true),
}

data class CompassReading(
  val azimuthDegrees: Float?,
  val hasSensor: Boolean,
  val accuracy: CompassAccuracy = CompassAccuracy.HIGH,
)

fun observeCompassAzimuth(context: Context): Flow<CompassReading> = callbackFlow {
  val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
  val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
  val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
  val magnetSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

  if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magnetSensor == null))) {
    trySend(CompassReading(azimuthDegrees = null, hasSensor = false, accuracy = CompassAccuracy.UNRELIABLE))
    awaitClose { }
    return@callbackFlow
  }

  val rotationMatrix = FloatArray(9)
  val orientation = FloatArray(3)
  val gravity = FloatArray(3)
  val geomagnetic = FloatArray(3)
  var hasGravity = false
  var hasMagnet = false
  var smoothedAzimuth: Float? = null
  var currentAccuracy = CompassAccuracy.HIGH

  fun mapAccuracy(sensorAccuracy: Int): CompassAccuracy =
    when (sensorAccuracy) {
      SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> CompassAccuracy.HIGH
      SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> CompassAccuracy.MEDIUM
      SensorManager.SENSOR_STATUS_ACCURACY_LOW -> CompassAccuracy.LOW
      else -> CompassAccuracy.UNRELIABLE
    }

  fun emitSmoothed(rawDegrees: Float) {
    val prev = smoothedAzimuth
    val next =
      if (prev == null) {
        rawDegrees
      } else {
        var delta = rawDegrees - prev
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        if (abs(delta) < 0.4f) prev else ((prev + 0.18f * delta + 360f) % 360f)
      }
    smoothedAzimuth = next
    trySend(CompassReading(azimuthDegrees = next, hasSensor = true, accuracy = currentAccuracy))
  }

  val listener =
    object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
          Sensor.TYPE_ROTATION_VECTOR -> {
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            SensorManager.getOrientation(rotationMatrix, orientation)
            val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
            emitSmoothed(deg)
          }
          Sensor.TYPE_ACCELEROMETER -> {
            System.arraycopy(event.values, 0, gravity, 0, 3)
            hasGravity = true
          }
          Sensor.TYPE_MAGNETIC_FIELD -> {
            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
            hasMagnet = true
          }
        }
        if (rotationSensor == null && hasGravity && hasMagnet) {
          if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
            SensorManager.getOrientation(rotationMatrix, orientation)
            val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
            emitSmoothed(deg)
          }
        }
      }

      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_ROTATION_VECTOR || sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
          currentAccuracy = mapAccuracy(accuracy)
          trySend(
            CompassReading(
              azimuthDegrees = smoothedAzimuth,
              hasSensor = true,
              accuracy = currentAccuracy,
            )
          )
        }
      }
    }

  if (rotationSensor != null) {
    sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
  } else {
    sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
    sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
  }

  awaitClose { sensorManager.unregisterListener(listener) }
}
