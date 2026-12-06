package com.radarurbano.app.model;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class OcorrenciaTest {

    @Test
    public void construtorCompleto_preencheTodosOsCampos() {
        Ocorrencia o = new Ocorrencia(
                42L,
                "Buraco na Av. Paulista",
                "Buraco na Via",
                "Buraco profundo próximo à faixa de pedestres",
                "05/12/2026 18:30",
                -23.561684,
                -46.655981,
                "Av. Paulista, 1000 - Bela Vista, São Paulo - SP",
                "/storage/foto_1.jpg",
                "/storage/audio_1.m4a",
                18,
                0.05f,
                -0.02f,
                0.01f,
                "Estável"
        );

        assertEquals(42L, o.getId());
        assertEquals("Buraco na Av. Paulista", o.getTitulo());
        assertEquals("Buraco na Via", o.getCategoria());
        assertEquals("Buraco profundo próximo à faixa de pedestres", o.getDescricao());
        assertEquals("05/12/2026 18:30", o.getDataHora());
        assertEquals(-23.561684, o.getLatitude(), 0.000001);
        assertEquals(-46.655981, o.getLongitude(), 0.000001);
        assertEquals("Av. Paulista, 1000 - Bela Vista, São Paulo - SP", o.getEndereco());
        assertEquals("/storage/foto_1.jpg", o.getCaminhoFoto());
        assertEquals("/storage/audio_1.m4a", o.getCaminhoAudio());
        assertEquals(18, o.getDuracaoAudioSegundos());
        assertEquals(0.05f, o.getGiroscopioX(), 0.0001f);
        assertEquals(-0.02f, o.getGiroscopioY(), 0.0001f);
        assertEquals(0.01f, o.getGiroscopioZ(), 0.0001f);
        assertEquals("Estável", o.getEstabilidadeSensor());
    }

    @Test
    public void construtorVazioESetters_atualizamCamposCorretamente() {
        Ocorrencia o = new Ocorrencia();
        assertEquals(0L, o.getId());
        assertNull(o.getTitulo());

        o.setId(7L);
        o.setTitulo("Poste sem luz");
        o.setCategoria("Iluminação Pública");
        o.setDescricao("Lâmpada piscando há 3 dias");
        o.setDataHora("05/12/2026 19:00");
        o.setLatitude(-22.9068);
        o.setLongitude(-43.1729);
        o.setEndereco("Rua Primeiro de Março, Centro");
        o.setCaminhoFoto("/tmp/img.jpg");
        o.setCaminhoAudio("/tmp/rec.m4a");
        o.setDuracaoAudioSegundos(12);
        o.setGiroscopioX(0.4f);
        o.setGiroscopioY(0.5f);
        o.setGiroscopioZ(0.6f);
        o.setEstabilidadeSensor("Em Movimento");

        assertEquals(7L, o.getId());
        assertEquals("Poste sem luz", o.getTitulo());
        assertEquals("Iluminação Pública", o.getCategoria());
        assertEquals("Lâmpada piscando há 3 dias", o.getDescricao());
        assertEquals("05/12/2026 19:00", o.getDataHora());
        assertEquals(-22.9068, o.getLatitude(), 0.0001);
        assertEquals(-43.1729, o.getLongitude(), 0.0001);
        assertEquals("Rua Primeiro de Março, Centro", o.getEndereco());
        assertEquals("/tmp/img.jpg", o.getCaminhoFoto());
        assertEquals("/tmp/rec.m4a", o.getCaminhoAudio());
        assertEquals(12, o.getDuracaoAudioSegundos());
        assertEquals(0.4f, o.getGiroscopioX(), 0.0001f);
        assertEquals(0.5f, o.getGiroscopioY(), 0.0001f);
        assertEquals(0.6f, o.getGiroscopioZ(), 0.0001f);
        assertEquals("Em Movimento", o.getEstabilidadeSensor());
    }

    @Test
    public void hasFoto_validaCaminhosNulosVaziosEValidos() {
        Ocorrencia o = new Ocorrencia();
        assertFalse(o.hasFoto());

        o.setCaminhoFoto("");
        assertFalse(o.hasFoto());

        o.setCaminhoFoto("   ");
        assertFalse(o.hasFoto());

        o.setCaminhoFoto("/sdcard/Pictures/foto.jpg");
        assertTrue(o.hasFoto());
    }

    @Test
    public void hasAudio_validaCaminhosNulosVaziosEValidos() {
        Ocorrencia o = new Ocorrencia();
        assertFalse(o.hasAudio());

        o.setCaminhoAudio("");
        assertFalse(o.hasAudio());

        o.setCaminhoAudio("   ");
        assertFalse(o.hasAudio());

        o.setCaminhoAudio("/sdcard/Music/audio.m4a");
        assertTrue(o.hasAudio());
    }

    @Test
    public void hasLocation_validaCoordenadasZeradasEValidas() {
        Ocorrencia o = new Ocorrencia();
        assertFalse(o.hasLocation());

        o.setLatitude(-23.561684);
        o.setLongitude(0.0);
        assertTrue(o.hasLocation());

        o.setLatitude(0.0);
        o.setLongitude(-46.655981);
        assertTrue(o.hasLocation());

        o.setLatitude(-23.561684);
        o.setLongitude(-46.655981);
        assertTrue(o.hasLocation());
    }

    @Test
    public void serializacao_preservaTodosOsDados() throws Exception {
        Ocorrencia original = new Ocorrencia(
                99L, "Vazamento na calçada", "Vazamento de Água",
                "Água limpa jorrando", "05/12/2026 20:00",
                -25.4284, -49.2733, "Rua XV de Novembro, Curitiba - PR",
                "/foto.jpg", "/audio.m4a", 9,
                0.1f, 0.2f, 0.3f, "Estável"
        );

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
        }

        Ocorrencia restaurada;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            restaurada = (Ocorrencia) ois.readObject();
        }

        assertEquals(original.getId(), restaurada.getId());
        assertEquals(original.getTitulo(), restaurada.getTitulo());
        assertEquals(original.getCategoria(), restaurada.getCategoria());
        assertEquals(original.getDescricao(), restaurada.getDescricao());
        assertEquals(original.getDataHora(), restaurada.getDataHora());
        assertEquals(original.getLatitude(), restaurada.getLatitude(), 0.000001);
        assertEquals(original.getLongitude(), restaurada.getLongitude(), 0.000001);
        assertEquals(original.getEndereco(), restaurada.getEndereco());
        assertEquals(original.getCaminhoFoto(), restaurada.getCaminhoFoto());
        assertEquals(original.getCaminhoAudio(), restaurada.getCaminhoAudio());
        assertEquals(original.getDuracaoAudioSegundos(), restaurada.getDuracaoAudioSegundos());
        assertEquals(original.getGiroscopioX(), restaurada.getGiroscopioX(), 0.0001f);
        assertEquals(original.getGiroscopioY(), restaurada.getGiroscopioY(), 0.0001f);
        assertEquals(original.getGiroscopioZ(), restaurada.getGiroscopioZ(), 0.0001f);
        assertEquals(original.getEstabilidadeSensor(), restaurada.getEstabilidadeSensor());
    }
}
