package com.bridgelabz.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * UC16 – ApplicationConfig
 *
 * Loads database and application configuration from
 * {@code application.properties} on the classpath.
 * System properties always override file-based values,
 * enabling environment-specific configuration at runtime.
 *
 * Usage:
 * <pre>
 *   ApplicationConfig config = ApplicationConfig.getInstance();
 *   String url = config.getDbUrl();
 * </pre>
 */
public class ApplicationConfig {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationConfig.class);
    private static final String PROPERTIES_FILE = "application.properties";

    // Singleton instance
    private static ApplicationConfig instance;

    private final Properties properties = new Properties();

    // ----------------------------------------------------------------
    // Constructor – loads properties file
    // ----------------------------------------------------------------
    private ApplicationConfig() {
        logger.info("Initialising ApplicationConfig from '{}'", PROPERTIES_FILE);
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {
            if (is != null) {
                properties.load(is);
                logger.info("ApplicationConfig loaded successfully.");
            } else {
                logger.warn("'{}' not found on classpath – using defaults.", PROPERTIES_FILE);
            }
        } catch (IOException e) {
            logger.error("Failed to load '{}': {}", PROPERTIES_FILE, e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // Singleton accessor
    // ----------------------------------------------------------------
    public static synchronized ApplicationConfig getInstance() {
        if (instance == null) {
            instance = new ApplicationConfig();
        }
        return instance;
    }

    // ----------------------------------------------------------------
    // Property accessors (system property overrides file value)
    // ----------------------------------------------------------------

    /** Returns a property value; system property takes precedence. */
    public String getProperty(String key, String defaultValue) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp;
        }
        return properties.getProperty(key, defaultValue);
    }

    // --- Database ---

    public String getDbUrl() {
        return getProperty("db.url",
                "jdbc:h2:./data/quantity_measurement;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1");
    }

    public String getDbUsername() {
        return getProperty("db.username", "sa");
    }

    public String getDbPassword() {
        return getProperty("db.password", "");
    }

    public String getDbDriver() {
        return getProperty("db.driver", "org.h2.Driver");
    }

    // --- Connection Pool ---

    public int getPoolSize() {
        try {
            return Integer.parseInt(getProperty("db.pool.size", "10"));
        } catch (NumberFormatException e) {
            logger.warn("Invalid db.pool.size – defaulting to 10");
            return 10;
        }
    }

    public long getPoolTimeout() {
        try {
            return Long.parseLong(getProperty("db.pool.timeout", "30000"));
        } catch (NumberFormatException e) {
            logger.warn("Invalid db.pool.timeout – defaulting to 30000 ms");
            return 30_000L;
        }
    }

    // --- Schema ---

    public boolean isSchemaAutoCreate() {
        return Boolean.parseBoolean(getProperty("db.schema.auto", "true"));
    }

    // --- Repository type ---

    /** Returns "cache" or "database". */
    public String getRepositoryType() {
        return getProperty("repository.type", "cache");
    }
}
