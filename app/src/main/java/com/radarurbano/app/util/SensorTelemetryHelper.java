package com.radarurbano.app.util;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Utilitário para captura e telemetria do Giroscópio (com fallback para Acelerômetro).
 * Analisa a estabilidade angular do dispositivo para orientar a captura de fotos nítidas.
 */
public class SensorTelemetryHelper implements SensorEventListener {

    public interface SensorTelemetryCallback {
        void onTelemetryUpdate(float x, float y, float z, boolean isEstavel, String tipoSensor);
    }

    private final SensorManager sensorManager;
    private Sensor sensor;
    private String tipoSensorNome = "Nenhum";
    private boolean isGyroscope = false;
    private SensorTelemetryCallback callback;

    // Limiar de estabilidade para Giroscópio (rad/s) e Acelerômetro (variação m/s²)
    private static final float GYRO_STABILITY_THRESHOLD = 0.35f;
    private static final float ACCEL_STABILITY_THRESHOLD = 0.45f;

    private float lastAccelMagnitude = SensorManager.GRAVITY_EARTH;

    public SensorTelemetryHelper(Context context) {
        sensorManager = context != null ? (SensorManager) context.getSystemService(Context.SENSOR_SERVICE) : null;
        if (sensorManager != null) {
            sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
            if (sensor != null) {
                isGyroscope = true;
                tipoSensorNome = "Giroscópio";
            } else {
                // Fallback para Acelerômetro (ótimo para emuladores ou aparelhos sem giroscópio físico)
                sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                if (sensor != null) {
                    isGyroscope = false;
                    tipoSensorNome = "Acelerômetro (Modo Fallback)";
                }
            }
        }
    }

    public void setCallback(SensorTelemetryCallback callback) {
        this.callback = callback;
    }

    public void startListening() {
        if (sensorManager != null && sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    public void stopListening() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    public boolean hasSensor() {
        return sensor != null;
    }

    public String getTipoSensorNome() {
        return tipoSensorNome;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null || event.values == null || event.values.length < 3) return;

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        float magnitude = calcularMagnitude(x, y, z);
        boolean isEstavel;
        if (isGyroscope) {
            // No giroscópio, a velocidade angular total é o módulo do vetor rad/s
            isEstavel = isGiroscopioEstavel(x, y, z);
        } else {
            // No acelerômetro, detectamos oscilação brusca em relação à gravidade
            isEstavel = isAcelerometroEstavel(magnitude, lastAccelMagnitude);
            lastAccelMagnitude = magnitude;
        }

        if (callback != null) {
            callback.onTelemetryUpdate(x, y, z, isEstavel, tipoSensorNome);
        }
    }

    public static float calcularMagnitude(float x, float y, float z) {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public static boolean isGiroscopioEstavel(float x, float y, float z) {
        return calcularMagnitude(x, y, z) < GYRO_STABILITY_THRESHOLD;
    }

    public static boolean isAcelerometroEstavel(float magnitudeAtual, float magnitudeAnterior) {
        return Math.abs(magnitudeAtual - magnitudeAnterior) < ACCEL_STABILITY_THRESHOLD;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Não é necessário tratar alterações de calibração para esta finalidade
    }
}
