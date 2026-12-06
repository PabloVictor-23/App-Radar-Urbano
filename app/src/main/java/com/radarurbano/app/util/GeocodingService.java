package com.radarurbano.app.util;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Serviço assíncrono para Geocodificação Reversa utilizando a API pública do OpenStreetMap (Nominatim).
 * Executa requisição HTTP GET via HttpURLConnection em thread de segundo plano.
 */
public class GeocodingService {

    private static final String NOMINATIM_BASE_URL = "https://nominatim.openstreetmap.org/reverse?format=json&lat=%f&lon=%f&addressdetails=1";
    private static final String USER_AGENT_HEADER = "RadarUrbano-AndroidApp/1.0 (contato@radarurbano.org)";

    public interface GeocodingCallback {
        void onSuccess(String enderecoCompleto);
        void onError(String mensagemErro);
    }

    public static void buscarEnderecoReverso(double latitude, double longitude, GeocodingCallback callback) {
        String urlString = String.format(Locale.US, NOMINATIM_BASE_URL, latitude, longitude);
        buscarEnderecoReversoPorUrl(urlString, callback);
    }

    public static void buscarEnderecoReversoPorUrl(String urlString, GeocodingCallback callback) {
        AppExecutors.getInstance().networkIO(() -> {
            HttpURLConnection connection = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(urlString);

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000); // 10s timeout
                connection.setReadTimeout(10000);
                connection.setRequestProperty("User-Agent", USER_AGENT_HEADER);
                connection.setRequestProperty("Accept", "application/json");

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    InputStream inputStream = connection.getInputStream();
                    reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    JSONObject jsonObject = new JSONObject(response.toString());
                    String enderecoFormatado = formatarEndereco(jsonObject);

                    AppExecutors.getInstance().mainThread(() -> callback.onSuccess(enderecoFormatado));
                } else {
                    final String erroMsg = "Erro na resposta do servidor OpenStreetMap: HTTP " + responseCode;
                    AppExecutors.getInstance().mainThread(() -> callback.onError(erroMsg));
                }
            } catch (Exception e) {
                final String erroMsg = "Falha de conexão com OpenStreetMap: " + (e.getMessage() != null ? e.getMessage() : "Erro desconhecido");
                AppExecutors.getInstance().mainThread(() -> callback.onError(erroMsg));
            } finally {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (Exception ignored) {}
                }
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    static String formatarEndereco(JSONObject json) {
        try {
            if (json.has("address")) {
                JSONObject address = json.getJSONObject("address");

                String rua = address.optString("road", address.optString("pedestrian", address.optString("street", "")));
                String numero = address.optString("house_number", "");
                String bairro = address.optString("suburb", address.optString("neighbourhood", address.optString("city_district", "")));
                String cidade = address.optString("city", address.optString("town", address.optString("village", address.optString("municipality", ""))));
                String estado = address.optString("state", "");

                String formatado = formatarEndereco(rua, numero, bairro, cidade, estado, json.optString("display_name", ""));
                if (!formatado.isEmpty()) {
                    return formatado;
                }
            }

            // Fallback para display_name
            String displayName = json.optString("display_name", "");
            return displayName.isEmpty() ? "Endereço identificado via GPS" : displayName;
        } catch (Exception e) {
            String displayName = json.optString("display_name", "");
            return displayName.isEmpty() ? "Localização registrada" : displayName;
        }
    }

    public static String formatarEndereco(String rua, String numero, String bairro,
                                          String cidade, String estado, String displayName) {
        StringBuilder sb = new StringBuilder();

        if (rua != null && !rua.isEmpty()) {
            sb.append(rua);
            if (numero != null && !numero.isEmpty()) {
                sb.append(", ").append(numero);
            }
        }

        if (bairro != null && !bairro.isEmpty()) {
            if (sb.length() > 0) sb.append(" - ");
            sb.append(bairro);
        }

        if (cidade != null && !cidade.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(cidade);
        }

        if (estado != null && !estado.isEmpty()) {
            if (sb.length() > 0) sb.append(" - ");
            sb.append(estado);
        }

        if (sb.length() > 0) {
            return sb.toString();
        }
        if (displayName != null && !displayName.isEmpty()) {
            return displayName;
        }
        return "Endereço identificado via GPS";
    }
}
