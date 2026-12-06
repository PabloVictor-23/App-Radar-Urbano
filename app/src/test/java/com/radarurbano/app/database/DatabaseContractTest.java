package com.radarurbano.app.database;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DatabaseContractTest {

    @Test
    public void constantesDeBanco_saoValidasEDistintas() {
        assertEquals("radar_urbano.db", DatabaseHelper.DATABASE_NAME);
        assertTrue(DatabaseHelper.DATABASE_VERSION >= 1);
        assertEquals("ocorrencias", DatabaseHelper.TABLE_OCORRENCIAS);

        List<String> colunas = Arrays.asList(
                DatabaseHelper.COL_ID,
                DatabaseHelper.COL_TITULO,
                DatabaseHelper.COL_CATEGORIA,
                DatabaseHelper.COL_DESCRICAO,
                DatabaseHelper.COL_DATA_HORA,
                DatabaseHelper.COL_LATITUDE,
                DatabaseHelper.COL_LONGITUDE,
                DatabaseHelper.COL_ENDERECO,
                DatabaseHelper.COL_CAMINHO_FOTO,
                DatabaseHelper.COL_CAMINHO_AUDIO,
                DatabaseHelper.COL_DURACAO_AUDIO,
                DatabaseHelper.COL_GIRO_X,
                DatabaseHelper.COL_GIRO_Y,
                DatabaseHelper.COL_GIRO_Z,
                DatabaseHelper.COL_ESTABILIDADE
        );

        Set<String> unicas = new HashSet<>(colunas);
        assertEquals("Todas as 15 colunas devem ter nomes únicos", 15, unicas.size());
        for (String col : colunas) {
            assertTrue("Nome de coluna não pode ser vazio", col != null && !col.trim().isEmpty());
        }
    }
}
