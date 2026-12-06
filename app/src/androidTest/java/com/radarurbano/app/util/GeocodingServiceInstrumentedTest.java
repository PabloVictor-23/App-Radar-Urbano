package com.radarurbano.app.util;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class GeocodingServiceInstrumentedTest {

    @Test
    public void formatarEnderecoJson_extraiCamposNominatim() throws Exception {
        String raw = "{"
                + "\"display_name\":\"Fallback Completo\","
                + "\"address\":{"
                + "  \"road\":\"Av. Paulista\","
                + "  \"house_number\":\"1578\","
                + "  \"suburb\":\"Bela Vista\","
                + "  \"city\":\"São Paulo\","
                + "  \"state\":\"São Paulo\""
                + "}"
                + "}";
        String formatado = GeocodingService.formatarEndereco(new JSONObject(raw));
        assertEquals("Av. Paulista, 1578 - Bela Vista, São Paulo - São Paulo", formatado);
    }

    @Test
    public void formatarEnderecoJson_semAddress_usaDisplayName() throws Exception {
        String raw = "{\"display_name\":\"Praça da Sé, São Paulo\"}";
        assertEquals("Praça da Sé, São Paulo", GeocodingService.formatarEndereco(new JSONObject(raw)));
    }

    @Test
    public void buscarEnderecoReversoPorUrl_http200_invocaOnSuccess() throws Exception {
        String body = "{\"address\":{\"road\":\"Rua XV de Novembro\",\"house_number\":\"500\",\"suburb\":\"Centro\",\"city\":\"Curitiba\",\"state\":\"Paraná\"}}";
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread serverThread = new Thread(() -> responderHttp(server, 200, body));
            serverThread.start();

            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<String> sucesso = new AtomicReference<>();
            AtomicReference<String> erro = new AtomicReference<>();

            GeocodingService.buscarEnderecoReversoPorUrl("http://127.0.0.1:" + port + "/reverse", new GeocodingService.GeocodingCallback() {
                @Override
                public void onSuccess(String enderecoCompleto) {
                    sucesso.set(enderecoCompleto);
                    latch.countDown();
                }

                @Override
                public void onError(String mensagemErro) {
                    erro.set(mensagemErro);
                    latch.countDown();
                }
            });

            assertTrue("Callback deve ser chamado", latch.await(5, TimeUnit.SECONDS));
            assertEquals("Rua XV de Novembro, 500 - Centro, Curitiba - Paraná", sucesso.get());
            assertEquals(null, erro.get());
        }
    }

    @Test
    public void buscarEnderecoReversoPorUrl_http500_invocaOnError() throws Exception {
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread serverThread = new Thread(() -> responderHttp(server, 500, "{\"error\":\"Internal\"}"));
            serverThread.start();

            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<String> erro = new AtomicReference<>();

            GeocodingService.buscarEnderecoReversoPorUrl("http://127.0.0.1:" + port + "/reverse", new GeocodingService.GeocodingCallback() {
                @Override
                public void onSuccess(String enderecoCompleto) {
                    latch.countDown();
                }

                @Override
                public void onError(String mensagemErro) {
                    erro.set(mensagemErro);
                    latch.countDown();
                }
            });

            assertTrue("Callback de erro deve ser chamado", latch.await(5, TimeUnit.SECONDS));
            assertNotNull(erro.get());
            assertTrue(erro.get().contains("HTTP 500"));
        }
    }

    private void responderHttp(ServerSocket server, int statusCode, String body) {
        try (Socket socket = server.accept();
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            out.write("HTTP/1.1 " + statusCode + " OK\r\n");
            out.write("Content-Type: application/json; charset=utf-8\r\n");
            out.write("Content-Length: " + bytes.length + "\r\n");
            out.write("Connection: close\r\n\r\n");
            out.write(body);
            out.flush();
        } catch (Exception ignored) {
        }
    }
}
