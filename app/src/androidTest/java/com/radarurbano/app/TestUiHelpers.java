package com.radarurbano.app;

import android.Manifest;
import android.app.UiAutomation;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.view.View;

import androidx.core.widget.NestedScrollView;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.platform.app.InstrumentationRegistry;

import com.radarurbano.app.database.DatabaseHelper;

import org.hamcrest.Matcher;

final class TestUiHelpers {

    private TestUiHelpers() {
    }

    static void limparBanco(Context context) {
        SQLiteDatabase db = DatabaseHelper.getInstance(context).getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_OCORRENCIAS, null, null);
    }

    static void concederPermissoesApp(Context context) {
        UiAutomation uiAutomation = InstrumentationRegistry.getInstrumentation().getUiAutomation();
        String pkg = context.getPackageName();
        String[] permissoes = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
        };
        for (String perm : permissoes) {
            uiAutomation.executeShellCommand("pm grant " + pkg + " " + perm);
        }
    }

    static ViewAction nestedScrollTo() {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return ViewMatchers.isAssignableFrom(View.class);
            }

            @Override
            public String getDescription() {
                return "Rolar NestedScrollView até a view ficar visível";
            }

            @Override
            public void perform(UiController uiController, View view) {
                View parent = (View) view.getParent();
                while (parent != null && !(parent instanceof NestedScrollView)) {
                    parent = parent.getParent() instanceof View ? (View) parent.getParent() : null;
                }
                if (parent instanceof NestedScrollView) {
                    NestedScrollView scrollView = (NestedScrollView) parent;
                    scrollView.scrollTo(0, view.getTop());
                    uiController.loopMainThreadUntilIdle();
                }
            }
        };
    }
}
