package com.radarurbano.app.util;

import android.content.Context;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Utilitário para gravação de áudio utilizando MediaRecorder.
 * Salva arquivos .m4a comprimidos em AAC no diretório de músicas do aplicativo.
 */
public class AudioRecorderHelper {

    public interface AudioRecorderListener {
        void onRecordingStarted();
        void onRecordingStopped(String filePath, int durationSeconds);
        void onRecordingProgress(int elapsedSeconds, String formattedTime);
        void onRecordingError(String errorMessage);
    }

    private MediaRecorder mediaRecorder;
    private boolean isRecording = false;
    private String currentFilePath;
    private int elapsedSeconds = 0;
    private Handler timerHandler;
    private Runnable timerRunnable;
    private AudioRecorderListener listener;

    public void setListener(AudioRecorderListener listener) {
        this.listener = listener;
    }

    public boolean isRecording() {
        return isRecording;
    }

    public String getCurrentFilePath() {
        return currentFilePath;
    }

    public void startRecording(Context context) {
        if (isRecording) return;

        try {
            File outputDir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC);
            if (outputDir == null) {
                outputDir = context.getFilesDir();
            }
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File audioFile = new File(outputDir, "AUDIO_RADAR_" + timeStamp + ".m4a");
            currentFilePath = audioFile.getAbsolutePath();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                mediaRecorder = new MediaRecorder(context);
            } else {
                mediaRecorder = new MediaRecorder();
            }

            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setAudioEncodingBitRate(128000);
            mediaRecorder.setAudioSamplingRate(44100);
            mediaRecorder.setOutputFile(currentFilePath);

            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;
            elapsedSeconds = 0;

            if (listener != null) {
                listener.onRecordingStarted();
            }

            // Iniciar cronômetro
            timerHandler = new Handler(Looper.getMainLooper());
            timerRunnable = new Runnable() {
                @Override
                public void run() {
                    if (isRecording) {
                        elapsedSeconds++;
                        int minutes = elapsedSeconds / 60;
                        int seconds = elapsedSeconds % 60;
                        String formatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);

                        if (listener != null) {
                            listener.onRecordingProgress(elapsedSeconds, formatted);
                        }
                        timerHandler.postDelayed(this, 1000);
                    }
                }
            };
            timerHandler.postDelayed(timerRunnable, 1000);

        } catch (IOException | IllegalStateException e) {
            isRecording = false;
            releaseRecorder();
            if (listener != null) {
                listener.onRecordingError("Falha ao iniciar gravação: " + e.getMessage());
            }
        }
    }

    public void stopRecording() {
        if (!isRecording) return;

        if (timerHandler != null && timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }

        try {
            if (mediaRecorder != null) {
                mediaRecorder.stop();
            }
        } catch (RuntimeException e) {
            // Em caso de clique muito rápido em parar, arquivo pode ficar corrompido
            if (currentFilePath != null) {
                new File(currentFilePath).delete();
                currentFilePath = null;
            }
        } finally {
            releaseRecorder();
            isRecording = false;
        }

        if (listener != null && currentFilePath != null) {
            listener.onRecordingStopped(currentFilePath, elapsedSeconds);
        }
    }

    public void cancelRecording() {
        if (isRecording) {
            stopRecording();
            if (currentFilePath != null) {
                new File(currentFilePath).delete();
                currentFilePath = null;
            }
        }
    }

    private void releaseRecorder() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.reset();
                mediaRecorder.release();
            } catch (Exception ignored) {}
            mediaRecorder = null;
        }
    }
}
