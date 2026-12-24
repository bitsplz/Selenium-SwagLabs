package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigurationManager {
    private ConfigurationManager() {
    }

    public static Properties loadProperties(String resourceName) {
        if (resourceName == null || resourceName.isBlank()) {
            throw new IllegalArgumentException("Configuration resource name must not be blank");
        }
        String resource = resourceName.endsWith(".properties")
                ? resourceName
                : resourceName + ".properties";
        ClassLoader classLoader = ConfigurationManager.class.getClassLoader();

        try (InputStream input = classLoader.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalArgumentException("Configuration resource not found on the classpath: " + resource);
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load configuration resource: " + resource, exception);
        }
    }
}
