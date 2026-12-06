package com.radarurbano.app;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.radarurbano.app.database.OcorrenciaDao;
import com.radarurbano.app.model.Ocorrencia;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertNull;

@RunWith(AndroidJUnit4.class)
public class DetalhesOcorrenciaActivityInstrumentedTest {

    private Context context;
    private OcorrenciaDao dao;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        TestUiHelpers.limparBanco(context);
        dao = new OcorrenciaDao(context);
    }

    @After
    public void tearDown() {
        TestUiHelpers.limparBanco(context);
    }

    @Test
    public void exibirDetalhes_comAudio_mostraTodosOsCardsEPlayer() {
        Ocorrencia o = new Ocorrencia(
                0L,
                "Vazamento na Av. Brasil",
                "Vazamento de Água",
                "Rompimento de tubulação",
                "05/12/2026 17:45",
                -23.561684,
                -46.655981,
                "Av. Brasil, 200 - Jardim América",
                null,
                "/tmp/relato.m4a",
                20,
                0.01f,
                0.02f,
                0.03f,
                "Estável"
        );
        long id = dao.inserir(o);

        Intent intent = new Intent(context, DetalhesOcorrenciaActivity.class);
        intent.putExtra("ocorrencia_id", id);

        try (ActivityScenario<DetalhesOcorrenciaActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.tvDetalhesTitulo)).check(matches(withText("Vazamento na Av. Brasil")));
            onView(withId(R.id.tvDetalhesCategoria)).check(matches(withText("VAZAMENTO DE ÁGUA")));
            onView(withId(R.id.tvDetalhesDescricao)).check(matches(withText("Rompimento de tubulação")));
            onView(withId(R.id.tvDetalhesEndereco)).check(matches(withText("Av. Brasil, 200 - Jardim América")));
            onView(withId(R.id.cardPlayerAudio)).check(matches(isDisplayed()));
            onView(withId(R.id.tvDetalhesEstabilidade)).check(matches(withText("Estável")));
            onView(withId(R.id.webViewMapa)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void exibirDetalhes_semAudioESemDescricao_ocultaCardsOpcionais() {
        Ocorrencia o = new Ocorrencia(
                0L,
                "Lixo acumulado",
                "Lixo Irregular",
                "",
                "05/12/2026 18:00",
                -23.55,
                -46.63,
                "",
                null,
                null,
                0,
                0.5f,
                0.6f,
                0.7f,
                "Em Movimento"
        );
        long id = dao.inserir(o);

        Intent intent = new Intent(context, DetalhesOcorrenciaActivity.class);
        intent.putExtra("ocorrencia_id", id);

        try (ActivityScenario<DetalhesOcorrenciaActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.tvDetalhesTitulo)).check(matches(withText("Lixo acumulado")));
            onView(withId(R.id.tvDetalhesDescricao)).check(matches(not(isDisplayed())));
            onView(withId(R.id.cardPlayerAudio)).check(matches(not(isDisplayed())));
            onView(withId(R.id.tvDetalhesEndereco)).check(matches(withText("Endereço não identificado.")));
        }
    }

    @Test
    public void confirmarExclusao_removeOcorrenciaDoBanco() throws Exception {
        Ocorrencia o = new Ocorrencia(
                0L, "Ocorrência para excluir", "Outros Problemas", "Teste",
                "05/12/2026 18:15", 0.0, 0.0, "",
                null, null, 0, 0f, 0f, 0f, "Estável"
        );
        long id = dao.inserir(o);

        Intent intent = new Intent(context, DetalhesOcorrenciaActivity.class);
        intent.putExtra("ocorrencia_id", id);

        try (ActivityScenario<DetalhesOcorrenciaActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.btnDetalhesExcluir)).perform(TestUiHelpers.nestedScrollTo(), click());
            onView(withText(R.string.btn_confirmar)).perform(click());

            Thread.sleep(500);
            assertNull(dao.buscarPorId(id));
        }
    }
}
