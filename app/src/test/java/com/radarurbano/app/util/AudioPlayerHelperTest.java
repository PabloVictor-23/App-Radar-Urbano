package com.radarurbano.app.util;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

public class AudioPlayerHelperTest {

    @Test
    public void formatTime_formataMilissegundosCorretamente() {
        assertEquals("00:00", AudioPlayerHelper.formatTime(0));
        assertEquals("00:00", AudioPlayerHelper.formatTime(-500));
        assertEquals("00:05", AudioPlayerHelper.formatTime(5000));
        assertEquals("01:05", AudioPlayerHelper.formatTime(65000));
        assertEquals("59:59", AudioPlayerHelper.formatTime(3599000));
    }

    @Test
    public void estadoInicial_naoEstaTocandoNemPausado() {
        AudioPlayerHelper helper = new AudioPlayerHelper();
        assertFalse(helper.isPlaying());
        assertFalse(helper.isPaused());
    }

    @Test
    public void play_comCaminhoNuloOuVazio_disparaOnPlaybackError() {
        AudioPlayerHelper helper = new AudioPlayerHelper();
        AtomicReference<String> erro = new AtomicReference<>();
        helper.setListener(new SimplePlayerListener() {
            @Override
            public void onPlaybackError(String errorMessage) {
                erro.set(errorMessage);
            }
        });

        helper.play(null);
        assertNotNull(erro.get());

        erro.set(null);
        helper.play("   ");
        assertNotNull(erro.get());
    }

    @Test
    public void play_comArquivoInexistente_disparaOnPlaybackError() {
        AudioPlayerHelper helper = new AudioPlayerHelper();
        AtomicReference<String> erro = new AtomicReference<>();
        helper.setListener(new SimplePlayerListener() {
            @Override
            public void onPlaybackError(String errorMessage) {
                erro.set(errorMessage);
            }
        });

        helper.play("caminho_inexistente_radar_urbano_12345.m4a");
        assertEquals("Arquivo de áudio não encontrado no dispositivo.", erro.get());
        assertFalse(helper.isPlaying());
    }

    @Test
    public void controlesSemMidiaAtiva_executamSemExcecao() {
        AudioPlayerHelper helper = new AudioPlayerHelper();
        helper.pause();
        helper.resume();
        helper.seekTo(1500);
        helper.stop();
        helper.release();
        assertFalse(helper.isPlaying());
        assertFalse(helper.isPaused());
    }

    private abstract static class SimplePlayerListener implements AudioPlayerHelper.AudioPlayerListener {
        @Override public void onPlaybackStarted(int totalDurationMs) {}
        @Override public void onPlaybackProgress(int currentPositionMs, int totalDurationMs, String formattedProgress) {}
        @Override public void onPlaybackPaused() {}
        @Override public void onPlaybackResumed() {}
        @Override public void onPlaybackCompleted() {}
    }
}
