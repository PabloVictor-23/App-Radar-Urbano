package com.radarurbano.app;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.snackbar.Snackbar;
import com.radarurbano.app.database.OcorrenciaDao;
import com.radarurbano.app.databinding.ActivityCadastroOcorrenciaBinding;
import com.radarurbano.app.model.Ocorrencia;
import com.radarurbano.app.util.AppExecutors;
import com.radarurbano.app.util.AudioPlayerHelper;
import com.radarurbano.app.util.AudioRecorderHelper;
import com.radarurbano.app.util.GeocodingService;
import com.radarurbano.app.util.SensorTelemetryHelper;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Tela de Cadastro de Ocorrências Urbanas.
 * Integra de forma obrigatória os 5 recursos de hardware e conectividade:
 * Câmera, GPS, Microfone, Giroscópio e Internet.
 */
public class CadastroOcorrenciaActivity extends AppCompatActivity {

    private ActivityCadastroOcorrenciaBinding binding;
    private OcorrenciaDao ocorrenciaDao;

    // 1. GPS
    private FusedLocationProviderClient fusedLocationClient;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private String currentEndereco = "";

    // 2. Câmera
    private Uri photoUri;
    private String photoFilePath;
    private ActivityResultLauncher<Uri> takePictureLauncher;

    // 3. Giroscópio
    private SensorTelemetryHelper sensorHelper;
    private float currentGyroX = 0f;
    private float currentGyroY = 0f;
    private float currentGyroZ = 0f;
    private String currentEstabilidade = "Estável";

    // 4. Microfone (Gravação & Player Embutido de Teste)
    private AudioRecorderHelper audioRecorderHelper;
    private AudioPlayerHelper audioPlayerHelper;
    private String audioFilePath = null;
    private int audioDurationSeconds = 0;

    // Permissões
    private ActivityResultLauncher<String[]> permissionsLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCadastroOcorrenciaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ocorrenciaDao = new OcorrenciaDao(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        configurarToolbar();
        configurarCategoriasSpinner();
        configurarCamera();
        configurarGiroscopio();
        configurarAudio();
        configurarGps();
        configurarSalvar();
        configurarGerenciadorPermissoes();
    }

    private void configurarToolbar() {
        setSupportActionBar(binding.toolbarCadastro);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void configurarCategoriasSpinner() {
        String[] categorias = new String[]{
                "Buraco na Via",
                "Iluminação Pública",
                "Vazamento de Água",
                "Lixo Irregular",
                "Sinalização Danificada",
                "Calçada Quebrada",
                "Outros Problemas"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categorias);
        binding.spinnerCategoria.setAdapter(adapter);
    }

    private void configurarGerenciadorPermissoes() {
        permissionsLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean gps = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                    Boolean camera = result.get(Manifest.permission.CAMERA);
                    Boolean audio = result.get(Manifest.permission.RECORD_AUDIO);

                    if (Boolean.TRUE.equals(gps)) {
                        obterCoordenadasGps();
                    }
                    if (Boolean.FALSE.equals(camera) || Boolean.FALSE.equals(audio) || Boolean.FALSE.equals(gps)) {
                        Snackbar.make(binding.getRoot(),
                                "Permissões de Câmera, Microfone ou GPS são necessárias para a experiência completa.",
                                Snackbar.LENGTH_LONG).show();
                    }
                });

        // Solicita permissões necessárias
        permissionsLauncher.launch(new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    // =========================================================================
    // 1. RECURSO CÂMERA (TakePicture + FileProvider)
    // =========================================================================
    private void configurarCamera() {
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && photoFilePath != null) {
                        exibirPreviewFoto(photoFilePath);
                        binding.btnTirarFoto.setText(R.string.btn_trocar_foto);
                    }
                });

        binding.btnTirarFoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                permissionsLauncher.launch(new String[]{Manifest.permission.CAMERA});
                return;
            }
            abrirCamera();
        });
    }

    private void abrirCamera() {
        try {
            File photoFile = criarArquivoFoto();
            photoFilePath = photoFile.getAbsolutePath();
            photoUri = FileProvider.getUriForFile(this,
                    "com.radarurbano.app.fileprovider", photoFile);
            takePictureLauncher.launch(photoUri);
        } catch (IOException e) {
            Toast.makeText(this, "Erro ao criar arquivo de foto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File criarArquivoFoto() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir == null) {
            storageDir = getFilesDir();
        }
        return File.createTempFile("IMG_RADAR_" + timeStamp + "_", ".jpg", storageDir);
    }

    private void exibirPreviewFoto(String caminho) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 2;
            Bitmap bitmap = BitmapFactory.decodeFile(caminho, options);
            if (bitmap != null) {
                binding.ivPreviewFoto.setImageBitmap(bitmap);
                binding.ivPreviewFoto.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            }
        } catch (Exception ignored) {}
    }

    // =========================================================================
    // 2. RECURSO GIROSCÓPIO & TELEMETRIA (SensorManager)
    // =========================================================================
    private void configurarGiroscopio() {
        sensorHelper = new SensorTelemetryHelper(this);
        binding.tvTipoSensor.setText("Sensor ativo: " + sensorHelper.getTipoSensorNome());

        sensorHelper.setCallback((x, y, z, isEstavel, tipoSensor) -> {
            currentGyroX = x;
            currentGyroY = y;
            currentGyroZ = z;
            currentEstabilidade = isEstavel ? "Estável" : "Em Movimento";

            binding.tvEixoX.setText(String.format(Locale.getDefault(), "X: %.2f rad/s", x));
            binding.tvEixoY.setText(String.format(Locale.getDefault(), "Y: %.2f rad/s", y));
            binding.tvEixoZ.setText(String.format(Locale.getDefault(), "Z: %.2f rad/s", z));

            int corStatus = isEstavel ? ContextCompat.getColor(CadastroOcorrenciaActivity.this, R.color.sensor_stable)
                                      : ContextCompat.getColor(CadastroOcorrenciaActivity.this, R.color.sensor_moving);
            int corFundoStatus = isEstavel ? ContextCompat.getColor(CadastroOcorrenciaActivity.this, R.color.sensor_stable_bg)
                                           : ContextCompat.getColor(CadastroOcorrenciaActivity.this, R.color.sensor_moving_bg);

            binding.tvStatusEstabilidade.setText(isEstavel ? R.string.status_estavel : R.string.status_instavel);
            binding.tvStatusEstabilidade.setTextColor(corStatus);

            if (binding.dotEstabilidade.getBackground() instanceof android.graphics.drawable.GradientDrawable) {
                ((android.graphics.drawable.GradientDrawable) binding.dotEstabilidade.getBackground()).setColor(corStatus);
            }
            if (binding.layoutEstabilidade.getBackground() instanceof android.graphics.drawable.GradientDrawable) {
                ((android.graphics.drawable.GradientDrawable) binding.layoutEstabilidade.getBackground()).setColor(corFundoStatus);
            }
        });
    }

    // =========================================================================
    // 3. RECURSO MICROFONE & PLAYER EMBUTIDO (MediaRecorder / MediaPlayer)
    // =========================================================================
    private void configurarAudio() {
        audioRecorderHelper = new AudioRecorderHelper();
        audioPlayerHelper = new AudioPlayerHelper();

        audioRecorderHelper.setListener(new AudioRecorderHelper.AudioRecorderListener() {
            @Override
            public void onRecordingStarted() {
                binding.btnGravarAudio.setEnabled(false);
                binding.btnPararAudio.setEnabled(true);
                binding.btnReproduzirAudio.setEnabled(false);
                binding.tvStatusAudio.setText(R.string.msg_gravando_audio);
                binding.tvCronometroAudio.setTextColor(ContextCompat.getColor(CadastroOcorrenciaActivity.this, R.color.status_offline));
            }

            @Override
            public void onRecordingStopped(String filePath, int durationSeconds) {
                audioFilePath = filePath;
                audioDurationSeconds = durationSeconds;
                binding.btnGravarAudio.setEnabled(true);
                binding.btnPararAudio.setEnabled(false);
                binding.btnReproduzirAudio.setEnabled(true);
                binding.seekBarAudioPreview.setVisibility(View.VISIBLE);
                binding.tvCronometroAudio.setTextColor(ContextCompat.getColor(CadastroOcorrenciaActivity.this, R.color.primary));
                binding.tvStatusAudio.setText(getString(R.string.msg_audio_gravado, AudioPlayerHelper.formatTime(durationSeconds * 1000)));
            }

            @Override
            public void onRecordingProgress(int elapsedSeconds, String formattedTime) {
                binding.tvCronometroAudio.setText(formattedTime);
            }

            @Override
            public void onRecordingError(String errorMessage) {
                binding.btnGravarAudio.setEnabled(true);
                binding.btnPararAudio.setEnabled(false);
                binding.btnReproduzirAudio.setEnabled(false);
                binding.tvStatusAudio.setText("Erro na gravação: " + errorMessage);
            }
        });

        audioPlayerHelper.setListener(new AudioPlayerHelper.AudioPlayerListener() {
            @Override
            public void onPlaybackStarted(int totalDurationMs) {
                binding.btnReproduzirAudio.setText(R.string.btn_pausar_audio);
                binding.btnReproduzirAudio.setIconResource(R.drawable.ic_pause);
                binding.seekBarAudioPreview.setMax(totalDurationMs);
            }

            @Override
            public void onPlaybackProgress(int currentPositionMs, int totalDurationMs, String formattedProgress) {
                binding.seekBarAudioPreview.setProgress(currentPositionMs);
                binding.tvCronometroAudio.setText(AudioPlayerHelper.formatTime(currentPositionMs));
            }

            @Override
            public void onPlaybackPaused() {
                binding.btnReproduzirAudio.setText(R.string.btn_reproduzir_audio);
                binding.btnReproduzirAudio.setIconResource(R.drawable.ic_play);
            }

            @Override
            public void onPlaybackResumed() {
                binding.btnReproduzirAudio.setText(R.string.btn_pausar_audio);
                binding.btnReproduzirAudio.setIconResource(R.drawable.ic_pause);
            }

            @Override
            public void onPlaybackCompleted() {
                binding.btnReproduzirAudio.setText(R.string.btn_reproduzir_audio);
                binding.btnReproduzirAudio.setIconResource(R.drawable.ic_play);
                binding.seekBarAudioPreview.setProgress(0);
                binding.tvCronometroAudio.setText(AudioPlayerHelper.formatTime(audioDurationSeconds * 1000));
            }

            @Override
            public void onPlaybackError(String errorMessage) {
                Toast.makeText(CadastroOcorrenciaActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                binding.btnReproduzirAudio.setText(R.string.btn_reproduzir_audio);
                binding.btnReproduzirAudio.setIconResource(R.drawable.ic_play);
            }
        });

        binding.btnGravarAudio.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                permissionsLauncher.launch(new String[]{Manifest.permission.RECORD_AUDIO});
                return;
            }
            if (audioPlayerHelper.isPlaying()) {
                audioPlayerHelper.stop();
            }
            audioRecorderHelper.startRecording(this);
        });

        binding.btnPararAudio.setOnClickListener(v -> audioRecorderHelper.stopRecording());

        binding.btnReproduzirAudio.setOnClickListener(v -> {
            if (audioPlayerHelper.isPlaying()) {
                audioPlayerHelper.pause();
            } else if (audioPlayerHelper.isPaused()) {
                audioPlayerHelper.resume();
            } else if (audioFilePath != null) {
                audioPlayerHelper.play(audioFilePath);
            }
        });

        binding.seekBarAudioPreview.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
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
    // 4. RECURSO GPS & 5. INTERNET (Nominatim Reverse Geocoding)
    // =========================================================================
    private void configurarGps() {
        binding.btnAtualizarGps.setOnClickListener(v -> obterCoordenadasGps());
        obterCoordenadasGps();
    }

    private void obterCoordenadasGps() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            binding.tvLatitude.setText("GPS: Sem permissão");
            binding.tvLongitude.setText("");
            return;
        }

        binding.progressBarGps.setVisibility(View.VISIBLE);
        binding.tvLatitude.setText(R.string.msg_gps_obtendo);
        binding.tvLongitude.setText("");

        CancellationTokenSource cts = new CancellationTokenSource();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(this, location -> {
                    binding.progressBarGps.setVisibility(View.GONE);
                    if (location != null) {
                        atualizarLocalizacao(location);
                    } else {
                        // Tenta obter última localização conhecida se sinal GPS demorar
                        fusedLocationClient.getLastLocation().addOnSuccessListener(this, lastLoc -> {
                            if (lastLoc != null) {
                                atualizarLocalizacao(lastLoc);
                            } else {
                                binding.tvLatitude.setText("Lat: Sinal GPS Indisponível");
                                binding.tvLongitude.setText("Lon: Tente em área aberta");
                            }
                        });
                    }
                })
                .addOnFailureListener(e -> {
                    binding.progressBarGps.setVisibility(View.GONE);
                    binding.tvLatitude.setText("Erro GPS: " + e.getMessage());
                });
    }

    private void atualizarLocalizacao(Location location) {
        currentLatitude = location.getLatitude();
        currentLongitude = location.getLongitude();

        binding.tvLatitude.setText(String.format(Locale.getDefault(), "Lat: %.6f", currentLatitude));
        binding.tvLongitude.setText(String.format(Locale.getDefault(), "Lon: %.6f", currentLongitude));

        // Busca reversa de endereço via OpenStreetMap Nominatim utilizando a Internet
        binding.tvEnderecoNominatim.setText(R.string.msg_buscando_endereco);
        GeocodingService.buscarEnderecoReverso(currentLatitude, currentLongitude, new GeocodingService.GeocodingCallback() {
            @Override
            public void onSuccess(String enderecoCompleto) {
                currentEndereco = enderecoCompleto;
                binding.tvEnderecoNominatim.setText(enderecoCompleto);
            }

            @Override
            public void onError(String mensagemErro) {
                currentEndereco = String.format(Locale.getDefault(), "Coordenadas: Lat %.5f, Lon %.5f", currentLatitude, currentLongitude);
                binding.tvEnderecoNominatim.setText("Não foi possível obter endereço online (Modo Offline). As coordenadas GPS foram preservadas.");
            }
        });
    }

    // =========================================================================
    // SALVAMENTO NO BANCO SQLITE
    // =========================================================================
    private void configurarSalvar() {
        binding.btnSalvarOcorrencia.setOnClickListener(v -> salvarOcorrencia());
    }

    private void salvarOcorrencia() {
        String titulo = binding.etTitulo.getText() != null ? binding.etTitulo.getText().toString().trim() : "";
        if (titulo.isEmpty()) {
            binding.tilTitulo.setError(getString(R.string.msg_erro_validacao));
            return;
        } else {
            binding.tilTitulo.setError(null);
        }

        String categoria = binding.spinnerCategoria.getSelectedItem() != null ?
                binding.spinnerCategoria.getSelectedItem().toString() : "Geral";
        String descricao = binding.etDescricao.getText() != null ?
                binding.etDescricao.getText().toString().trim() : "";

        String dataHora = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        Ocorrencia ocorrencia = new Ocorrencia();
        ocorrencia.setTitulo(titulo);
        ocorrencia.setCategoria(categoria);
        ocorrencia.setDescricao(descricao);
        ocorrencia.setDataHora(dataHora);
        ocorrencia.setLatitude(currentLatitude);
        ocorrencia.setLongitude(currentLongitude);
        ocorrencia.setEndereco(currentEndereco);
        ocorrencia.setCaminhoFoto(photoFilePath);
        ocorrencia.setCaminhoAudio(audioFilePath);
        ocorrencia.setDuracaoAudioSegundos(audioDurationSeconds);
        ocorrencia.setGiroscopioX(currentGyroX);
        ocorrencia.setGiroscopioY(currentGyroY);
        ocorrencia.setGiroscopioZ(currentGyroZ);
        ocorrencia.setEstabilidadeSensor(currentEstabilidade);

        AppExecutors.getInstance().diskIO(() -> {
            ocorrenciaDao.inserir(ocorrencia);
            AppExecutors.getInstance().mainThread(() -> {
                Toast.makeText(this, R.string.msg_salva_sucesso, Toast.LENGTH_LONG).show();
                finish();
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorHelper != null) {
            sensorHelper.startListening();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorHelper != null) {
            sensorHelper.stopListening();
        }
        if (audioRecorderHelper != null && audioRecorderHelper.isRecording()) {
            audioRecorderHelper.stopRecording();
        }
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
