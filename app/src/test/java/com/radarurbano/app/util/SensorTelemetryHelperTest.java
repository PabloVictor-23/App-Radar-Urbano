package com.radarurbano.app.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SensorTelemetryHelperTest {

    @Test
    public void calcularMagnitude_retornaNormaEuclidiana() {
        assertEquals(0.0f, SensorTelemetryHelper.calcularMagnitude(0f, 0f, 0f), 0.0001f);
        assertEquals(5.0f, SensorTelemetryHelper.calcularMagnitude(3f, 4f, 0f), 0.0001f);
        assertEquals(1.0f, SensorTelemetryHelper.calcularMagnitude(0f, -1f, 0f), 0.0001f);
    }

    @Test
    public void isGiroscopioEstavel_respeitaLimiarDeEstabilidade() {
        assertTrue(SensorTelemetryHelper.isGiroscopioEstavel(0f, 0f, 0f));
        assertTrue(SensorTelemetryHelper.isGiroscopioEstavel(0.1f, 0.1f, 0.1f));
        assertFalse(SensorTelemetryHelper.isGiroscopioEstavel(0.35f, 0f, 0f));
        assertFalse(SensorTelemetryHelper.isGiroscopioEstavel(1.2f, -0.4f, 0.3f));
    }

    @Test
    public void isAcelerometroEstavel_detectaVariacaoBrusca() {
        assertTrue(SensorTelemetryHelper.isAcelerometroEstavel(9.81f, 9.81f));
        assertTrue(SensorTelemetryHelper.isAcelerometroEstavel(10.10f, 9.81f));
        assertFalse(SensorTelemetryHelper.isAcelerometroEstavel(10.27f, 9.81f));
        assertFalse(SensorTelemetryHelper.isAcelerometroEstavel(8.50f, 9.81f));
    }

    @Test
    public void construtorComContextoNulo_naoFalhaEInformaSemSensor() {
        SensorTelemetryHelper helper = new SensorTelemetryHelper(null);
        assertFalse(helper.hasSensor());
        assertEquals("Nenhum", helper.getTipoSensorNome());
        helper.setCallback((x, y, z, isEstavel, tipoSensor) -> {});
        helper.startListening();
        helper.stopListening();
    }
}
