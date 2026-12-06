package com.radarurbano.app;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.radarurbano.app.database.OcorrenciaDao;
import com.radarurbano.app.model.Ocorrencia;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class CadastroOcorrenciaActivityInstrumentedTest {

    private Context context;
    private OcorrenciaDao dao;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        TestUiHelpers.concederPermissoesApp(context);
        TestUiHelpers.limparBanco(context);
        dao = new OcorrenciaDao(context);
    }

    @After
    public void tearDown() {
        TestUiHelpers.limparBanco(context);
    }

    @Test
    public void estadoInicial_botoesAudioECardsVisiveis() {
        try (ActivityScenario<CadastroOcorrenciaActivity> scenario =
                     ActivityScenario.launch(CadastroOcorrenciaActivity.class)) {
            onView(withId(R.id.etTitulo)).check(matches(isDisplayed()));
            onView(withId(R.id.spinnerCategoria)).check(matches(isDisplayed()));
            onView(withId(R.id.btnGravarAudio)).check(matches(isEnabled()));
            onView(withId(R.id.btnPararAudio)).check(matches(not(isEnabled())));
            onView(withId(R.id.btnReproduzirAudio)).check(matches(not(isEnabled())));
        }
    }

    @Test
    public void salvarSemTitulo_impedeGravacaoNoBanco() {
        try (ActivityScenario<CadastroOcorrenciaActivity> scenario =
                     ActivityScenario.launch(CadastroOcorrenciaActivity.class)) {
            onView(withId(R.id.btnSalvarOcorrencia)).perform(TestUiHelpers.nestedScrollTo(), click());
            assertEquals(0, dao.contarTotal());
        }
    }

    @Test
    public void preencherESalvar_persisteOcorrenciaNoSqlite() throws Exception {
        try (ActivityScenario<CadastroOcorrenciaActivity> scenario =
                     ActivityScenario.launch(CadastroOcorrenciaActivity.class)) {
            onView(withId(R.id.etTitulo)).perform(replaceText("Semáforo apagado"), closeSoftKeyboard());
            onView(withId(R.id.etDescricao)).perform(replaceText("Cruzamento sem sinalização"), closeSoftKeyboard());
            onView(withId(R.id.btnSalvarOcorrencia)).perform(TestUiHelpers.nestedScrollTo(), click());

            // Aguarda gravação assíncrona em AppExecutors.diskIO
            Thread.sleep(500);

            List<Ocorrencia> salvas = dao.listarTodas();
            assertEquals(1, salvas.size());
            assertEquals("Semáforo apagado", salvas.get(0).getTitulo());
            assertEquals("Cruzamento sem sinalização", salvas.get(0).getDescricao());
        }
    }
}
