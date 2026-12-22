package org.vaadin.artur.helpers;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.context.ConfigurableApplicationContext;

public class LaunchUtilCharacterizationTest {
    private static final String KEY = "LaunchUtil.hasLaunched";
    private String old;

    @Before
    public void setUp() {
        old = System.getProperty(KEY);
        System.setProperty(KEY, "yes");
    }

    @After
    public void tearDown() {
        if (old == null) {
            System.clearProperty(KEY);
        } else {
            System.setProperty(KEY, old);
        }
    }

    @Test
    public void alreadyLaunchedDoesNothing() {
        ConfigurableApplicationContext app = Mockito.mock(ConfigurableApplicationContext.class);
        LaunchUtil.launchBrowserInDevelopmentMode(app);
        Mockito.verifyNoMoreInteractions(app);
        Assert.assertEquals("yes", System.getProperty(KEY));
    }
}
