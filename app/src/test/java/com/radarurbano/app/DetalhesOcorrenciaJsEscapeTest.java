package com.radarurbano.app;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DetalhesOcorrenciaJsEscapeTest {

    @Test
    public void escaparTextoJs_comNulo_retornaStringVazia() {
        assertEquals("", DetalhesOcorrenciaActivity.escaparTextoJs(null));
    }

    @Test
    public void escaparTextoJs_escapaAspasBarrasEQuebrasDeLinha() {
        assertEquals("Rua \\'Central\\'", DetalhesOcorrenciaActivity.escaparTextoJs("Rua 'Central'"));
        assertEquals("Local \\\"A\\\"", DetalhesOcorrenciaActivity.escaparTextoJs("Local \"A\""));
        assertEquals("A\\\\B\\nC\\rD", DetalhesOcorrenciaActivity.escaparTextoJs("A\\B\nC\rD"));
    }
}
