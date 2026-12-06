package com.radarurbano.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.radarurbano.app.adapter.OcorrenciaAdapter;
import com.radarurbano.app.database.OcorrenciaDao;
import com.radarurbano.app.databinding.ActivityMainBinding;
import com.radarurbano.app.model.Ocorrencia;
import com.radarurbano.app.util.AppExecutors;
import com.radarurbano.app.util.NetworkUtils;

import java.util.List;

/**
 * Tela Principal do Radar Urbano.
 * Apresenta o painel de status do hardware/sensores e a lista de ocorrências registradas no SQLite.
 */
public class MainActivity extends AppCompatActivity implements OcorrenciaAdapter.OnItemClickListener {

    private ActivityMainBinding binding;
    private OcorrenciaDao ocorrenciaDao;
    private OcorrenciaAdapter adapter;

    // Gerenciamento de Permissões em Tempo de Execução
    private final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean allGranted = true;
                for (Boolean granted : result.values()) {
                    if (granted == null || !granted) {
                        allGranted = false;
                        break;
                    }
                }
                if (!allGranted) {
                    Snackbar.make(binding.getRoot(),
                            "Algumas permissões foram negadas. Certos recursos de hardware podem ficar indisponíveis.",
                            Snackbar.LENGTH_LONG).show();
                }
                atualizarStatusHardware();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ocorrenciaDao = new OcorrenciaDao(this);

        configurarRecyclerView();
        configurarBotoes();
        solicitarPermissoesIniciais();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarOcorrencias();
        atualizarStatusHardware();
    }

    private void configurarRecyclerView() {
        adapter = new OcorrenciaAdapter(this);
        binding.rvOcorrencias.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOcorrencias.setAdapter(adapter);
    }

    private void configurarBotoes() {
        binding.fabNovoRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CadastroOcorrenciaActivity.class);
            startActivity(intent);
        });
    }

    private void solicitarPermissoesIniciais() {
        String[] permissions = new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
        };

        boolean precisaSolicitar = false;
        for (String perm : permissions) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                precisaSolicitar = true;
                break;
            }
        }

        if (precisaSolicitar) {
            requestPermissionsLauncher.launch(permissions);
        }
    }

    private void carregarOcorrencias() {
        AppExecutors.getInstance().diskIO(() -> {
            List<Ocorrencia> lista = ocorrenciaDao.listarTodas();
            int total = lista.size();

            AppExecutors.getInstance().mainThread(() -> {
                adapter.setItens(lista);

                if (total == 0) {
                    binding.layoutEmptyState.setVisibility(View.VISIBLE);
                    binding.rvOcorrencias.setVisibility(View.GONE);
                    binding.tvTotalOcorrencias.setText(R.string.status_total_zero);
                } else {
                    binding.layoutEmptyState.setVisibility(View.GONE);
                    binding.rvOcorrencias.setVisibility(View.VISIBLE);
                    binding.tvTotalOcorrencias.setText(getString(R.string.status_total_ocorrencias, total));
                }
            });
        });
    }

    private void atualizarStatusHardware() {
        // Status da Internet
        boolean online = NetworkUtils.isInternetConnected(this);
        if (online) {
            binding.chipInternetStatus.setText(R.string.status_internet_online);
            binding.chipInternetStatus.setTextColor(ContextCompat.getColor(this, R.color.sensor_stable));
            binding.chipInternetStatus.setChipBackgroundColorResource(R.color.sensor_stable_bg);
        } else {
            binding.chipInternetStatus.setText(R.string.status_internet_offline);
            binding.chipInternetStatus.setTextColor(ContextCompat.getColor(this, R.color.status_offline));
            binding.chipInternetStatus.setChipBackgroundColorResource(R.color.sensor_moving_bg);
        }

        // Status de Permissões para os 5 Recursos
        boolean temGps = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean temCamera = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
        boolean temAudio = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;

        binding.chipGps.setChipIconTintResource(temGps ? R.color.sensor_stable : R.color.status_offline);
        binding.chipCamera.setChipIconTintResource(temCamera ? R.color.sensor_stable : R.color.status_offline);
        binding.chipAudio.setChipIconTintResource(temAudio ? R.color.sensor_stable : R.color.status_offline);
        binding.chipGyro.setChipIconTintResource(R.color.sensor_stable);
    }

    @Override
    public void onItemClick(Ocorrencia ocorrencia) {
        Intent intent = new Intent(this, DetalhesOcorrenciaActivity.class);
        intent.putExtra("ocorrencia_id", ocorrencia.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Ocorrencia ocorrencia) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.btn_confirmar, (dialog, which) -> {
                    AppExecutors.getInstance().diskIO(() -> {
                        ocorrenciaDao.excluir(ocorrencia.getId());
                        AppExecutors.getInstance().mainThread(() -> {
                            Toast.makeText(this, R.string.msg_excluida_sucesso, Toast.LENGTH_SHORT).show();
                            carregarOcorrencias();
                        });
                    });
                })
                .setNegativeButton(R.string.btn_cancelar, null)
                .show();
    }
}
