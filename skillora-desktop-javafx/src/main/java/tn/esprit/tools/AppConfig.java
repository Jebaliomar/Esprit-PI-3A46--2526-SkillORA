package tn.esprit.tools;

import io.github.cdimascio.dotenv.Dotenv;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class AppConfig {

    private static final Logger LOGGER = Logger.getLogger(AppConfig.class.getName());
    private static final String CONFIG_RESOURCE = "config.properties";

    private static Properties properties;
    private static boolean groqLoadMessagePrinted;

    private AppConfig() {
    }

    public static synchronized String get(String key, String fallback) {
        String value = load().getProperty(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public static synchronized String require(String key) {
        String value = get(key, "");
        if (value.isBlank()) {
            throw new IllegalStateException("Missing required configuration key '" + key
                    + "'. Add it to src/main/resources/config.properties.");
        }
        return value;
    }

    public static synchronized void loadEnvironment() {
        load();
    }

    public static synchronized String getEnv(String key) {
        return getEnv(key, "");
    }

    public static synchronized String getEnv(String key, String fallback) {
        String value = firstNonBlank(
                System.getProperty(key),
                System.getenv(key),
                load().getProperty(key)
        );
        return value.isBlank() ? fallback : value;
    }

    public static synchronized String getFirstEnv(String fallback, String... keys) {
        if (keys != null) {
            for (String key : keys) {
                String value = getEnv(key, "");
                if (!value.isBlank()) {
                    return value;
                }
            }
        }
        return fallback == null ? "" : fallback.trim();
    }

    public static synchronized String getGroqApiKey() {
        String apiKey = get("groq.api.key", "");
        if (!apiKey.isBlank() && !groqLoadMessagePrinted) {
            LOGGER.info("Groq API key loaded from config.properties");
            groqLoadMessagePrinted = true;
        }
        return apiKey;
    }

    public static synchronized String requireGroqApiKey() {
        return require("groq.api.key");
    }

    public static synchronized String getMailSender() {
        return get("mail.sender", "");
    }

    public static synchronized String requireMailSender() {
        return require("mail.sender");
    }

    public static synchronized String getMailPassword() {
        return get("mail.password", "");
    }

    public static synchronized String requireMailPassword() {
        return require("mail.password");
    }

    public static synchronized String getGoogleCalendarApiKey() {
        return get("GOOGLE_CALENDAR_API_KEY", "");
    }

    public static synchronized String requireGoogleCalendarApiKey() {
        return require("GOOGLE_CALENDAR_API_KEY");
    }

    public static synchronized String getPlagiarismApiKey() {
        return getFirstEnv("", "PLAGIARISM_API_KEY");
    }

    public static synchronized boolean hasGroqApiKey() {
        return !getGroqApiKey().isBlank();
    }

    public static synchronized int getInt(String key, int fallback) {
        String value = get(key, "");
        if (value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static synchronized long getLong(String key, long fallback) {
        String value = get(key, "");
        if (value.isBlank()) {
            return fallback;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static Properties load() {
        if (properties != null) {
            return properties;
        }
        properties = new Properties();
        loadFromClasspath(properties, "app.properties");
        loadFromClasspath(properties, CONFIG_RESOURCE);
        loadFromFile(properties, Path.of("app.properties"));
        loadFromFile(properties, Path.of("config.properties"));
        loadFromFile(properties, Path.of("config", "config.properties"));
        loadFromDotenv(properties);
        return properties;
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.trim().isBlank()) {
                return value.trim();
            }
        }
        return "";
    }

    private static void loadFromClasspath(Properties target, String resourceName) {
        try (InputStream inputStream = AppConfig.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (inputStream != null) {
                target.load(inputStream);
                LOGGER.info(() -> "Loaded " + resourceName + " from classpath");
            }
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "Unable to load " + resourceName + " from classpath", exception);
        }
    }

    private static void loadFromFile(Properties target, Path path) {
        if (!Files.exists(path)) {
            return;
        }
        try (InputStream inputStream = new FileInputStream(path.toFile())) {
            target.load(inputStream);
            LOGGER.info(() -> "Loaded config from " + path.toAbsolutePath());
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "Unable to load config from " + path.toAbsolutePath(), exception);
        }
    }

    private static void loadFromDotenv(Properties target) {
        try {
            Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
            for (io.github.cdimascio.dotenv.DotenvEntry entry : dotenv.entries()) {
                target.setProperty(entry.getKey(), entry.getValue());
            }
            LOGGER.info("Loaded configuration from .env");
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "Unable to load configuration from .env", exception);
        }
    }
}
