package com.radarurbano.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.radarurbano.app.model.Ocorrencia;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class OcorrenciaDaoInstrumentedTest {

    private Context context;
    private OcorrenciaDao dao;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        dao = new OcorrenciaDao(context);
        limparTabela();
    }

    @After
    public void tearDown() {
        limparTabela();
    }

    private void limparTabela() {
        SQLiteDatabase db = DatabaseHelper.getInstance(context).getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_OCORRENCIAS, null, null);
    }

    private Ocorrencia criarExemplo(String titulo, String caminhoFoto, String caminhoAudio) {
        return new Ocorrencia(
                0L,
                titulo,
                "Buraco na Via",
                "Descrição do problema",
                "05/12/2026 18:00",
                -23.561684,
                -46.655981,
                "Av. Paulista, 1000 - São Paulo",
                caminhoFoto,
                caminhoAudio,
                15,
                0.02f,
                -0.01f,
                0.03f,
                "Estável"
        );
    }

    @Test
    public void listarTodas_emTabelaVazia_retornaListaVaziaSemErro() {
        List<Ocorrencia> lista = dao.listarTodas();
        assertNotNull(lista);
        assertTrue(lista.isEmpty());
        assertEquals(0, dao.contarTotal());
    }

    @Test
    public void inserirEBuscarPorId_persisteTodosOsCampos() {
        Ocorrencia nova = criarExemplo("Buraco grande", "/tmp/foto.jpg", "/tmp/audio.m4a");
        long id = dao.inserir(nova);

        assertTrue(id > 0);
        assertEquals(id, nova.getId());
        assertEquals(1, dao.contarTotal());

        Ocorrencia encontrada = dao.buscarPorId(id);
        assertNotNull(encontrada);
        assertEquals("Buraco grande", encontrada.getTitulo());
        assertEquals("Buraco na Via", encontrada.getCategoria());
        assertEquals("Descrição do problema", encontrada.getDescricao());
        assertEquals("05/12/2026 18:00", encontrada.getDataHora());
        assertEquals(-23.561684, encontrada.getLatitude(), 0.000001);
        assertEquals(-46.655981, encontrada.getLongitude(), 0.000001);
        assertEquals("Av. Paulista, 1000 - São Paulo", encontrada.getEndereco());
        assertEquals("/tmp/foto.jpg", encontrada.getCaminhoFoto());
        assertEquals("/tmp/audio.m4a", encontrada.getCaminhoAudio());
        assertEquals(15, encontrada.getDuracaoAudioSegundos());
        assertEquals(0.02f, encontrada.getGiroscopioX(), 0.0001f);
        assertEquals(-0.01f, encontrada.getGiroscopioY(), 0.0001f);
        assertEquals(0.03f, encontrada.getGiroscopioZ(), 0.0001f);
        assertEquals("Estável", encontrada.getEstabilidadeSensor());
    }

    @Test
    public void listarTodas_ordenaPorIdDecrescente() {
        dao.inserir(criarExemplo("Primeira", null, null));
        dao.inserir(criarExemplo("Segunda", null, null));
        dao.inserir(criarExemplo("Terceira", null, null));

        List<Ocorrencia> todas = dao.listarTodas();
        assertEquals(3, todas.size());
        assertEquals("Terceira", todas.get(0).getTitulo());
        assertEquals("Segunda", todas.get(1).getTitulo());
        assertEquals("Primeira", todas.get(2).getTitulo());
    }

    @Test
    public void excluir_removeRegistroEApagaArquivosLocais() throws Exception {
        File fotoTemp = File.createTempFile("teste_foto_", ".jpg", context.getCacheDir());
        File audioTemp = File.createTempFile("teste_audio_", ".m4a", context.getCacheDir());
        assertTrue(fotoTemp.exists());
        assertTrue(audioTemp.exists());

        Ocorrencia o = criarExemplo("Com mídia", fotoTemp.getAbsolutePath(), audioTemp.getAbsolutePath());
        long id = dao.inserir(o);

        boolean excluida = dao.excluir(id);
        assertTrue(excluida);
        assertNull(dao.buscarPorId(id));
        assertEquals(0, dao.contarTotal());
        assertFalse("Foto associada deve ser removida do disco", fotoTemp.exists());
        assertFalse("Áudio associado deve ser removido do disco", audioTemp.exists());
    }

    @Test
    public void excluir_idInexistente_retornaFalse() {
        assertFalse(dao.excluir(999999L));
    }
}
