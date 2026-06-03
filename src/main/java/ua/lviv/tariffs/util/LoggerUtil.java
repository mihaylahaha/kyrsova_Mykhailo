package ua.lviv.tariffs.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.InputStream;
import java.util.Properties;

public final class LoggerUtil {

    static {
        loadProperties("/app.properties");
    }

    public static void loadProperties(String resourcePath) {
        try (InputStream is = LoggerUtil.class.getResourceAsStream(resourcePath)) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                props.forEach((key, val) -> {
                    if (System.getProperty((String) key) == null) {
                        System.setProperty((String) key, (String) val);
                    }
                });
                System.setProperty("mail.smtp.starttls.enable", "true");
                System.setProperty("mail.smtp.auth", "true");
            } else {
                throw new java.io.FileNotFoundException("Resource not found: " + resourcePath);
            }
        } catch (Exception e) {
            System.err.println("Failed to load properties: " + e.getMessage());
        }
    }

    private static final Logger logger = LogManager.getLogger(LoggerUtil.class);

    private LoggerUtil() {}

    public static void appStarted() { logger.info("Application started"); }
    public static void appFinished() { logger.info("Application finished"); }
    public static void userAction(String action) { logger.info("User action: {}", action); }
    public static void warn(String message) { logger.warn(message); }
    public static void error(String message, Exception e) { logger.error(message, e); }
}
