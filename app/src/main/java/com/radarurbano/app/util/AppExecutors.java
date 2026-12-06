package com.radarurbano.app.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Utilitário central de concorrência com threads dedicadas para disco, rede e UI.
 * Evita uso de AsyncTask obsoleto e previne NetworkOnMainThreadException.
 */
public class AppExecutors {

    private static AppExecutors instance;

    private final ExecutorService diskIO;
    private final ExecutorService networkIO;
    private final Handler mainThread;

    private AppExecutors() {
        this.diskIO = Executors.newSingleThreadExecutor();
        this.networkIO = Executors.newFixedThreadPool(3);
        this.mainThread = new Handler(Looper.getMainLooper());
    }

    public static synchronized AppExecutors getInstance() {
        if (instance == null) {
            instance = new AppExecutors();
        }
        return instance;
    }

    public void diskIO(Runnable runnable) {
        diskIO.execute(runnable);
    }

    public void networkIO(Runnable runnable) {
        networkIO.execute(runnable);
    }

    public void mainThread(Runnable runnable) {
        mainThread.post(runnable);
    }
}
