package com.radarurbano.app.util;

import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

/**
 * Utilitário para reprodução de áudio gravado utilizando MediaPlayer.
 * Controla ciclo de vida, progresso em tempo real e finalização do áudio.
 */
public class AudioPlayerHelper {

    public interface AudioPlayerListener {
        void onPlaybackStarted(int totalDurationMs);
        void onPlaybackProgress(int currentPositionMs, int totalDurationMs, String formattedProgress);
        void onPlaybackPaused();
        void onPlaybackResumed();
        void onPlaybackCompleted();
        void onPlaybackError(String errorMessage);
    }

    private MediaPlayer mediaPlayer;
    private boolean isPlaying = false;
    private boolean isPaused = false;
    private String currentFilePath;
    private AudioPlayerListener listener;
    private Handler progressHandler;
    private Runnable progressRunnable;

    public void setListener(AudioPlayerListener listener) {
        this.listener = listener;
    }

    public boolean isPlaying() {
        return mediaPlayer != null && isPlaying;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void play(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            if (listener != null) listener.onPlaybackError("Caminho do arquivo de áudio inválido.");
            return;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            if (listener != null) listener.onPlaybackError("Arquivo de áudio não encontrado no dispositivo.");
            return;
        }

        // Se já está reproduzindo o mesmo arquivo pausado, retoma
        if (filePath.equals(currentFilePath) && isPaused && mediaPlayer != null) {
            resume();
            return;
        }

        stop();
        currentFilePath = filePath;

        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(filePath);
            mediaPlayer.prepare();
            mediaPlayer.start();

            isPlaying = true;
            isPaused = false;

            int duration = mediaPlayer.getDuration();
            if (listener != null) {
                listener.onPlaybackStarted(duration);
            }

            iniciarMonitoramentoProgresso();

            mediaPlayer.setOnCompletionListener(mp -> {
                pararMonitoramentoProgresso();
                isPlaying = false;
                isPaused = false;
                if (listener != null) {
                    listener.onPlaybackCompleted();
                }
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                pararMonitoramentoProgresso();
                isPlaying = false;
                isPaused = false;
                if (listener != null) {
                    listener.onPlaybackError("Erro ao reproduzir áudio (" + what + ", " + extra + ")");
                }
                return true;
            });

        } catch (IOException e) {
            isPlaying = false;
            isPaused = false;
            release();
            if (listener != null) {
                listener.onPlaybackError("Falha na inicialização do player: " + e.getMessage());
            }
        }
    }

    public void pause() {
        if (mediaPlayer != null && isPlaying) {
            mediaPlayer.pause();
            isPlaying = false;
            isPaused = true;
            pararMonitoramentoProgresso();
            if (listener != null) {
                listener.onPlaybackPaused();
            }
        }
    }

    public void resume() {
        if (mediaPlayer != null && isPaused) {
            mediaPlayer.start();
            isPlaying = true;
            isPaused = false;
            iniciarMonitoramentoProgresso();
            if (listener != null) {
                listener.onPlaybackResumed();
            }
        }
    }

    public void stop() {
        pararMonitoramentoProgresso();
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (Exception ignored) {}
            release();
        }
        isPlaying = false;
        isPaused = false;
    }

    public void seekTo(int positionMs) {
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(positionMs);
        }
    }

    public void release() {
        pararMonitoramentoProgresso();
        if (mediaPlayer != null) {
            try {
                mediaPlayer.reset();
                mediaPlayer.release();
            } catch (Exception ignored) {}
            mediaPlayer = null;
        }
        isPlaying = false;
        isPaused = false;
    }

    private void iniciarMonitoramentoProgresso() {
        progressHandler = new Handler(Looper.getMainLooper());
        progressRunnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && isPlaying) {
                    try {
                        int current = mediaPlayer.getCurrentPosition();
                        int total = mediaPlayer.getDuration();
                        String formatted = formatTime(current) + " / " + formatTime(total);
                        if (listener != null) {
                            listener.onPlaybackProgress(current, total, formatted);
                        }
                    } catch (Exception ignored) {}
                    progressHandler.postDelayed(this, 250);
                }
            }
        };
        progressHandler.post(progressRunnable);
    }

    private void pararMonitoramentoProgresso() {
        if (progressHandler != null && progressRunnable != null) {
            progressHandler.removeCallbacks(progressRunnable);
        }
    }

    public static String formatTime(int millis) {
        if (millis < 0) millis = 0;
        int seconds = (millis / 1000) % 60;
        int minutes = (millis / (1000 * 60)) % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }
}
