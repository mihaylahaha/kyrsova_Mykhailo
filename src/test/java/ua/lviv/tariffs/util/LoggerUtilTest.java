package ua.lviv.tariffs.util;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Constructor;
import static org.junit.jupiter.api.Assertions.*;

public class LoggerUtilTest {

    @Test
    public void testLoggingMethods() {
        assertDoesNotThrow(() -> {
            LoggerUtil.appStarted();
            LoggerUtil.userAction("Testing logger util");
            LoggerUtil.warn("Testing warning log");
            LoggerUtil.appFinished();
        });
    }

    @Test
    public void testErrorLogging() {
        assertDoesNotThrow(() -> {
            LoggerUtil.error("Testing error log", new Exception("Test exception"));
        });
    }

    @Test
    public void testLoadNonexistentProperties() {
        assertDoesNotThrow(() -> {
            LoggerUtil.loadProperties("/nonexistent.properties");
        });
    }

    @Test
    public void testPrivateConstructor() throws Exception {
        Constructor<LoggerUtil> constructor = LoggerUtil.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        LoggerUtil instance = constructor.newInstance();
        assertNotNull(instance);
    }
}
