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

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;

@RunWith(AndroidJUnit4.class)
public class MainActivityInstrumentedTest {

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
    public void semOcorrencias_exibeEstadoVazioEPainelHardware() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.cardHardwareStatus)).check(matches(isDisplayed()));
            onView(withId(R.id.chipInternetStatus)).check(matches(isDisplayed()));
            onView(withId(R.id.chipGps)).check(matches(isDisplayed()));
            onView(withId(R.id.chipCamera)).check(matches(isDisplayed()));
            onView(withId(R.id.chipAudio)).check(matches(isDisplayed()));
            onView(withId(R.id.chipGyro)).check(matches(isDisplayed()));
            onView(withId(R.id.tvTotalOcorrencias)).check(matches(withText(R.string.status_total_zero)));
            onView(withId(R.id.layoutEmptyState)).check(matches(isDisplayed()));
            onView(withId(R.id.rvOcorrencias)).check(matches(not(isDisplayed())));
        }
    }

    @Test
    public void comOcorrenciaNoBanco_exibeListaEContagem() {
        Ocorrencia o = new Ocorrencia(
                0L, "Calçada danificada", "Calçada Quebrada", "Piso solto",
                "05/12/2026 18:10", -23.55, -46.63, "Praça da Sé - Centro",
                null, null, 0, 0f, 0f, 0f, "Estável"
        );
        dao.inserir(o);

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.layoutEmptyState)).check(matches(not(isDisplayed())));
            onView(withId(R.id.rvOcorrencias)).check(matches(isDisplayed()));
            onView(withText("Calçada danificada")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void clicarBotaoNovoRegistro_abreTelaDeCadastro() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.fabNovoRegistro)).perform(click());
            onView(withId(R.id.etTitulo)).check(matches(isDisplayed()));
            onView(withId(R.id.btnSalvarOcorrencia)).check(matches(isDisplayed()));
        }
    }
}
