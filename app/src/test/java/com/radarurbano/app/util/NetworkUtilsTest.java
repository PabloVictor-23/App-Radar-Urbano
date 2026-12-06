package com.radarurbano.app.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;

public class NetworkUtilsTest {

    @Test
    public void isInternetConnected_comContextoNulo_retornaFalse() {
        assertFalse(NetworkUtils.isInternetConnected(null));
    }
}
