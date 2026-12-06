package com.radarurbano.app.adapter;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.radarurbano.app.R;
import com.radarurbano.app.model.Ocorrencia;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(AndroidJUnit4.class)
public class OcorrenciaAdapterInstrumentedTest {

    private Context themedContext;

    @Before
    public void setUp() {
        Context base = ApplicationProvider.getApplicationContext();
        themedContext = new ContextThemeWrapper(base, R.style.Theme_RadarUrbano);
    }

    @Test
    public void adapter_atualizaContagemComListaNulaEValida() {
        OcorrenciaAdapter adapter = new OcorrenciaAdapter(null);
        assertEquals(0, adapter.getItemCount());

        adapter.setItens(Arrays.asList(new Ocorrencia(), new Ocorrencia()));
        assertEquals(2, adapter.getItemCount());

        adapter.setItens(null);
        assertEquals(0, adapter.getItemCount());
    }

    @Test
    public void viewHolder_exibeDadosFallbackDeEnderecoBadgeAudioECallbacks() {
        AtomicReference<Ocorrencia> clicada = new AtomicReference<>();
        AtomicReference<Ocorrencia> excluida = new AtomicReference<>();

        OcorrenciaAdapter adapter = new OcorrenciaAdapter(new OcorrenciaAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Ocorrencia ocorrencia) {
                clicada.set(ocorrencia);
            }

            @Override
            public void onDeleteClick(Ocorrencia ocorrencia) {
                excluida.set(ocorrencia);
            }
        });

        Ocorrencia semEnderecoComCoords = new Ocorrencia(
                1L, "Poste apagado", "Iluminação Pública", "Escuro total",
                "05/12/2026 20:00", -23.56168, -46.65598, "",
                null, "/tmp/voz.m4a", 5, 0f, 0f, 0f, "Estável"
        );
        Ocorrencia semLocalESemAudio = new Ocorrencia(
                2L, "Lixo na esquina", "Lixo Irregular", "",
                "05/12/2026 20:05", 0.0, 0.0, null,
                null, null, 0, 0f, 0f, 0f, "Estável"
        );

        adapter.setItens(Arrays.asList(semEnderecoComCoords, semLocalESemAudio));

        FrameLayout parent = new FrameLayout(themedContext);
        OcorrenciaAdapter.OcorrenciaViewHolder vh1 = adapter.onCreateViewHolder(parent, 0);
        adapter.onBindViewHolder(vh1, 0);

        TextView tvTitulo1 = vh1.itemView.findViewById(R.id.tvTitulo);
        TextView tvEndereco1 = vh1.itemView.findViewById(R.id.tvEndereco);
        View badgeAudio1 = vh1.itemView.findViewById(R.id.layoutBadgeAudio);
        ImageButton btnExcluir1 = vh1.itemView.findViewById(R.id.btnExcluir);

        assertEquals("Poste apagado", tvTitulo1.getText().toString());
        assertEquals("Lat: -23.56168, Lon: -46.65598", tvEndereco1.getText().toString());
        assertEquals(View.VISIBLE, badgeAudio1.getVisibility());

        vh1.itemView.findViewById(R.id.cardItem).performClick();
        btnExcluir1.performClick();
        assertNotNull(clicada.get());
        assertEquals(1L, clicada.get().getId());
        assertNotNull(excluida.get());
        assertEquals(1L, excluida.get().getId());

        OcorrenciaAdapter.OcorrenciaViewHolder vh2 = adapter.onCreateViewHolder(parent, 0);
        adapter.onBindViewHolder(vh2, 1);
        TextView tvEndereco2 = vh2.itemView.findViewById(R.id.tvEndereco);
        View badgeAudio2 = vh2.itemView.findViewById(R.id.layoutBadgeAudio);
        assertEquals("Localização não informada", tvEndereco2.getText().toString());
        assertEquals(View.GONE, badgeAudio2.getVisibility());
    }
}
