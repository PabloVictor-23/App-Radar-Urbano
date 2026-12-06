package com.radarurbano.app;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.radarurbano.app.database.OcorrenciaDao;
import com.radarurbano.app.databinding.ActivityDetalhesOcorrenciaBinding;
import com.radarurbano.app.model.Ocorrencia;
import com.radarurbano.app.util.AppExecutors;
import com.radarurbano.app.util.AudioPlayerHelper;
import com.radarurbano.app.util.NetworkUtils;

import java.io.File;
import java.util.Locale;

/**
 * Tela de Detalhes da Ocorrência.
 * Apresenta a fotografia em alta resolução, o player de áudio funcional (MediaPlayer),
 * os dados técnicos do Giroscópio e o mapa interativo Leaflet (OpenStreetMap) via WebView.
 */
public class DetalhesOcorrenciaActivity extends AppCompatActivity {

    private ActivityDetalhesOcorrenciaBinding binding;
    private OcorrenciaDao ocorrenciaDao;
    private Ocorrencia ocorrencia;
    private AudioPlayerHelper audioPlayerHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetalhesOcorrenciaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ocorrenciaDao = new OcorrenciaDao(this);
        audioPlayerHelper = new AudioPlayerHelper();

        configurarToolbar();

        long id = getIntent().getLongExtra("ocorrencia_id", -1);
        if (id != -1) {
            carregarDetalhes(id);
        } else {
            Toast.makeText(this, "Ocorrência não encontrada.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void configurarToolbar() {
        setSupportActionBar(binding.toolbarDetalhes);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void carregarDetalhes(long id) {
        AppExecutors.getInstance().diskIO(() -> {
            ocorrencia = ocorrenciaDao.buscarPorId(id);
            AppExecutors.getInstance().mainThread(() -> {
                if (ocorrencia != null) {
                    exibirDadosOcorrencia();
                } else {
                    Toast.makeText(this, "Registro não localizado no banco de dados.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        });
    }

    private void exibirDadosOcorrencia() {
        // Título e Descrição
        binding.tvDetalhesTitulo.setText(ocorrencia.getTitulo());
        String categoria = ocorrencia.getCategoria() != null ? ocorrencia.getCategoria() : "";
        binding.tvDetalhesCategoria.setText(categoria.toUpperCase(Locale.getDefault()));
        aplicarCorCategoria(ocorrencia.getCategoria());

        if (ocorrencia.getDescricao() != null && !ocorrencia.getDescricao().trim().isEmpty()) {
            binding.tvDetalhesDescricao.setText(ocorrencia.getDescricao());
            binding.tvDetalhesDescricao.setVisibility(View.VISIBLE);
        } else {
            binding.tvDetalhesDescricao.setVisibility(View.GONE);
        }

        binding.tvDetalhesDataHora.setText(ocorrencia.getDataHora());

        // Endereço
        if (ocorrencia.getEndereco() != null && !ocorrencia.getEndereco().trim().isEmpty()) {
            binding.tvDetalhesEndereco.setText(ocorrencia.getEndereco());
        } else {
            binding.tvDetalhesEndereco.setText("Endereço não identificado.");
        }

        // Foto Grande
        carregarFotoGrande(ocorrencia.getCaminhoFoto(), ocorrencia.getCategoria());

        // Player de Áudio Embutido
        configurarPlayerAudio();

        // Giroscópio & Telemetria
        configurarTelemetriaGiroscopio();

        // Mapa Web Interativo (Leaflet + OpenStreetMap)
        configurarMapaWeb();

        // Botão Excluir
        binding.btnDetalhesExcluir.setOnClickListener(v -> confirmarExclusao());
    }

    private void aplicarCorCategoria(String categoria) {
        int cor = Color.parseColor("#0F4C81");
        if (categoria != null) {
            switch (categoria) {
                case "Buraco na Via":
                    cor = Color.parseColor("#D32F2F");
                    break;
                case "Iluminação Pública":
                    cor = Color.parseColor("#F57F17");
                    break;
                case "Vazamento de Água":
                    cor = Color.parseColor("#1976D2");
                    break;
                case "Lixo Irregular":
                    cor = Color.parseColor("#388E3C");
                    break;
                default:
                    cor = Color.parseColor("#7B1FA2");
                    break;
            }
        }
        if (binding.tvDetalhesCategoria.getBackground() instanceof android.graphics.drawable.GradientDrawable) {
            ((android.graphics.drawable.GradientDrawable) binding.tvDetalhesCategoria.getBackground()).setColor(cor);
        } else {
            binding.tvDetalhesCategoria.setBackgroundColor(cor);
        }
    }

    private void carregarFotoGrande(String caminhoFoto, String categoria) {
        if (caminhoFoto != null && !caminhoFoto.trim().isEmpty()) {
            File file = new File(caminhoFoto);
            if (file.exists()) {
                try {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = 1;
                    Bitmap bitmap = BitmapFactory.decodeFile(caminhoFoto, options);
                    if (bitmap != null) {
                        binding.ivFotoGrande.setImageBitmap(bitmap);
                        binding.ivFotoGrande.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                        return;
                    }
                } catch (Exception ignored) {}
            }
        }

        // Ícone ilustrativo caso não haja foto registrada
        int icone = R.drawable.ic_camera;
        if (categoria != null) {
            switch (categoria) {
                case "Buraco na Via":
                    icone = R.drawable.ic_category_buraco;
                    break;
                case "Iluminação Pública":
                    icone = R.drawable.ic_category_luz;
                    break;
                case "Vazamento de Água":
                    icone = R.drawable.ic_category_vazamento;
                    break;
                case "Lixo Irregular":
                    icone = R.drawable.ic_category_lixo;
                    break;
                default:
                    icone = R.drawable.ic_category_outros;
                    break;
            }
        }
        binding.ivFotoGrande.setImageDrawable(ContextCompat.getDrawable(this, icone));
        binding.ivFotoGrande.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
    }

    // =========================================================================
    // PLAYER DE ÁUDIO EMBUTIDO (MediaPlayer)
    // =========================================================================
    private void configurarPlayerAudio() {
        if (!ocorrencia.hasAudio()) {
            binding.cardPlayerAudio.setVisibility(View.GONE);
            return;
        }

        binding.cardPlayerAudio.setVisibility(View.VISIBLE);
        int duracaoMs = ocorrencia.getDuracaoAudioSegundos() * 1000;
        binding.tvDetalhesTempoAudio.setText("00:00 / " + AudioPlayerHelper.formatTime(duracaoMs));
        binding.seekBarDetalhesAudio.setMax(duracaoMs);

        audioPlayerHelper.setListener(new AudioPlayerHelper.AudioPlayerListener() {
            @Override
            public void onPlaybackStarted(int totalDurationMs) {
                binding.btnDetalhesPlayPause.setIconResource(R.drawable.ic_pause);
                binding.seekBarDetalhesAudio.setMax(totalDurationMs);
            }

            @Override
            public void onPlaybackProgress(int currentPositionMs, int totalDurationMs, String formattedProgress) {
                binding.seekBarDetalhesAudio.setProgress(currentPositionMs);
                binding.tvDetalhesTempoAudio.setText(formattedProgress);
            }

            @Override
            public void onPlaybackPaused() {
                binding.btnDetalhesPlayPause.setIconResource(R.drawable.ic_play);
            }

            @Override
            public void onPlaybackResumed() {
                binding.btnDetalhesPlayPause.setIconResource(R.drawable.ic_pause);
            }

            @Override
            public void onPlaybackCompleted() {
                binding.btnDetalhesPlayPause.setIconResource(R.drawable.ic_play);
                binding.seekBarDetalhesAudio.setProgress(0);
                binding.tvDetalhesTempoAudio.setText("00:00 / " + AudioPlayerHelper.formatTime(duracaoMs));
            }

            @Override
            public void onPlaybackError(String errorMessage) {
                Toast.makeText(DetalhesOcorrenciaActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                binding.btnDetalhesPlayPause.setIconResource(R.drawable.ic_play);
            }
        });

        binding.btnDetalhesPlayPause.setOnClickListener(v -> {
            if (audioPlayerHelper.isPlaying()) {
                audioPlayerHelper.pause();
            } else if (audioPlayerHelper.isPaused()) {
                audioPlayerHelper.resume();
            } else {
                audioPlayerHelper.play(ocorrencia.getCaminhoAudio());
            }
        });

        binding.seekBarDetalhesAudio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    audioPlayerHelper.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // =========================================================================
    // METADADOS DO GIROSCÓPIO
    // =========================================================================
    private void configurarTelemetriaGiroscopio() {
        String est = ocorrencia.getEstabilidadeSensor();
        if (est == null || est.isEmpty()) est = "Não Informado";
        binding.tvDetalhesEstabilidade.setText(est);

        boolean isEstavel = "Estável".equalsIgnoreCase(est);
        int corTexto = ContextCompat.getColor(this, isEstavel ? R.color.sensor_stable : R.color.sensor_moving);
        int corFundo = ContextCompat.getColor(this, isEstavel ? R.color.sensor_stable_bg : R.color.sensor_moving_bg);

        binding.tvDetalhesEstabilidade.setTextColor(corTexto);
        if (binding.tvDetalhesEstabilidade.getBackground() instanceof android.graphics.drawable.GradientDrawable) {
            ((android.graphics.drawable.GradientDrawable) binding.tvDetalhesEstabilidade.getBackground()).setColor(corFundo);
        } else {
            binding.tvDetalhesEstabilidade.setBackgroundColor(corFundo);
        }

        binding.tvDetalhesEixosGiroscopio.setText(String.format(Locale.getDefault(),
                "Eixo X: %.2f rad/s  |  Eixo Y: %.2f rad/s  |  Eixo Z: %.2f rad/s",
                ocorrencia.getGiroscopioX(),
                ocorrencia.getGiroscopioY(),
                ocorrencia.getGiroscopioZ()));
    }

    // =========================================================================
    // MAPA WEB INTERATIVO (Leaflet / OpenStreetMap via WebView)
    // =========================================================================
    private void configurarMapaWeb() {
        double lat = ocorrencia.getLatitude();
        double lon = ocorrencia.getLongitude();

        binding.tvDetalhesCoordenadas.setText(String.format(Locale.getDefault(),
                "Coordenadas GPS: Lat %.6f, Lon %.6f", lat, lon));

        // Indicador de Conexão à Internet
        boolean online = NetworkUtils.isInternetConnected(this);
        if (online) {
            binding.chipDetalhesInternet.setText("Internet Conectada");
            binding.chipDetalhesInternet.setTextColor(ContextCompat.getColor(this, R.color.sensor_stable));
            binding.chipDetalhesInternet.setChipBackgroundColorResource(R.color.sensor_stable_bg);
        } else {
            binding.chipDetalhesInternet.setText("Modo Offline");
            binding.chipDetalhesInternet.setTextColor(ContextCompat.getColor(this, R.color.status_offline));
            binding.chipDetalhesInternet.setChipBackgroundColorResource(R.color.sensor_moving_bg);
        }

        // Configuração segura do WebView para renderizar Leaflet.js
        WebSettings webSettings = binding.webViewMapa.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);

        binding.webViewMapa.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Injeta chamada JavaScript para posicionar pino e centrar mapa
                String script = String.format(Locale.US,
                        "javascript:initMap(%f, %f, '%s', '%s');",
                        lat, lon,
                        escaparTextoJs(ocorrencia.getTitulo()),
                        escaparTextoJs(ocorrencia.getCategoria()));
                binding.webViewMapa.evaluateJavascript(script, null);
            }
        });

        // Carrega o arquivo HTML com Leaflet dos assets locais
        binding.webViewMapa.loadUrl("file:///android_asset/leaflet_map.html");
    }

    static String escaparTextoJs(String texto) {
        if (texto == null) return "";
        return texto
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private void confirmarExclusao() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.btn_confirmar, (dialog, which) -> {
                    AppExecutors.getInstance().diskIO(() -> {
                        ocorrenciaDao.excluir(ocorrencia.getId());
                        AppExecutors.getInstance().mainThread(() -> {
                            Toast.makeText(this, R.string.msg_excluida_sucesso, Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    });
                })
                .setNegativeButton(R.string.btn_cancelar, null)
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (audioPlayerHelper != null) {
            audioPlayerHelper.stop();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioPlayerHelper != null) {
            audioPlayerHelper.release();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
