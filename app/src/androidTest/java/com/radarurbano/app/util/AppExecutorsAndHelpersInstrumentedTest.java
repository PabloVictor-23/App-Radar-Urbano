package com.radarurbano.app.util;

import android.content.Context;
import android.os.Looper;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class AppExecutorsAndHelpersInstrumentedTest {

    @Test
    public void appExecutors_executaEmThreadsCorretas() throws Exception {
        CountDownLatch latch = new CountDownLatch(3);
        AtomicBoolean diskBackground = new AtomicBoolean(false);
        AtomicBoolean netBackground = new AtomicBoolean(false);
        AtomicBoolean uiMain = new AtomicBoolean(false);

        AppExecutors executors = AppExecutors.getInstance();
        executors.diskIO(() -> {
            diskBackground.set(Looper.myLooper() != Looper.getMainLooper());
            latch.countDown();
        });
        executors.networkIO(() -> {
            netBackground.set(Looper.myLooper() != Looper.getMainLooper());
            latch.countDown();
        });
        executors.mainThread(() -> {
            uiMain.set(Looper.myLooper() == Looper.getMainLooper());
            latch.countDown();
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertTrue(diskBackground.get());
        assertTrue(netBackground.get());
        assertTrue(uiMain.get());
    }

    @Test
    public void networkUtils_retornaBooleanoSemExcecao() {
        Context context = ApplicationProvider.getApplicationContext();
        assertFalse(NetworkUtils.isInternetConnected(null));
        // Apenas garante execução segura em dispositivo/emulador
        NetworkUtils.isInternetConnected(context);
    }

    @Test
    public void sensorTelemetryHelper_inicializaELiberalistenerSemErro() {
        Context context = ApplicationProvider.getApplicationContext();
        SensorTelemetryHelper helper = new SensorTelemetryHelper(context);
        assertNotNull(helper.getTipoSensorNome());
        helper.setCallback((x, y, z, isEstavel, tipoSensor) -> {});
        helper.startListening();
        helper.stopListening();
    }

    @Test
    public void audioRecorderHelper_estadoInicialESegurancaAoPararOcioso() {
        AudioRecorderHelper recorder = new AudioRecorderHelper();
        assertFalse(recorder.isRecording());
        recorder.stopRecording();
        recorder.cancelRecording();
        assertFalse(recorder.isRecording());
    }
}
