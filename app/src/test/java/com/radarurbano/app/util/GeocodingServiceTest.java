package com.radarurbano.app.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class GeocodingServiceTest {

    @Test
    public void formatarEndereco_comTodosOsCampos_formataCompleto() {
        String resultado = GeocodingService.formatarEndereco(
                "Avenida Paulista",
                "1578",
                "Bela Vista",
                "São Paulo",
                "São Paulo",
                "display"
        );
        assertEquals("Avenida Paulista, 1578 - Bela Vista, São Paulo - São Paulo", resultado);
    }

    @Test
    public void formatarEndereco_semNumero_omiteVirgulaDeNumero() {
        String resultado = GeocodingService.formatarEndereco(
                "Rua das Flores",
                "",
                "Centro",
                "Curitiba",
                "Paraná",
                ""
        );
        assertEquals("Rua das Flores - Centro, Curitiba - Paraná", resultado);
    }

    @Test
    public void formatarEndereco_semRua_comBairroECidade() {
        String resultado = GeocodingService.formatarEndereco(
                "",
                "100",
                "Copacabana",
                "Rio de Janeiro",
                "Rio de Janeiro",
                "fallback"
        );
        assertEquals("Copacabana, Rio de Janeiro - Rio de Janeiro", resultado);
    }

    @Test
    public void formatarEndereco_apenasCidadeEEstado() {
        String resultado = GeocodingService.formatarEndereco(
                null,
                null,
                null,
                "Belo Horizonte",
                "Minas Gerais",
                "fallback"
        );
        assertEquals("Belo Horizonte - Minas Gerais", resultado);
    }

    @Test
    public void formatarEndereco_camposEstruturadosVazios_usaDisplayName() {
        String resultado = GeocodingService.formatarEndereco(
                "", "", "", "", "",
                "Praça da Sé, São Paulo, Brasil"
        );
        assertEquals("Praça da Sé, São Paulo, Brasil", resultado);
    }

    @Test
    public void formatarEndereco_tudoVazioOuNulo_retornaMensagemPadrao() {
        String resultado = GeocodingService.formatarEndereco(null, null, null, null, null, null);
        assertEquals("Endereço identificado via GPS", resultado);
    }
}
