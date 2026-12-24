package utils;

import java.net.URI;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public final class EnvironmentConfiguration {
    private static final String DEFAULT_ENVIRONMENT = "qa";
    private static final Set<String> SUPPORTED_ENVIRONMENTS = Set.of("qa", "sit", "uat", "staging");
    private static final Map<String, Set<String>> ENVIRONMENT_HOST_MARKERS = Map.of(
            "qa", Set.of("qa", "test", "testing", "dev", "development"),
            "sit", Set.of("sit", "integration", "test"),
            "uat", Set.of("uat", "acceptance", "test"),
            "staging", Set.of("staging", "stage", "preprod", "test"));
    private static final Set<String> PRODUCTION_HOST_MARKERS = Set.of("prod", "production", "live");

    private EnvironmentConfiguration() {
    }

    public static Properties load() {
        return load(System.getProperties(), System.getenv());
    }

    static Properties load(Properties systemProperties, Map<String, String> environmentVariables) {
        String environment = firstNonBlank(
                systemProperties.getProperty("app.environment"),
                environmentVariables.get("APP_ENV"),
                DEFAULT_ENVIRONMENT).toLowerCase(Locale.ROOT);
        if (!SUPPORTED_ENVIRONMENTS.contains(environment)) {
            throw new IllegalArgumentException(
                    "app.environment must be one of qa, sit, uat, or staging; production is not supported");
        }

        Properties profile = ConfigurationManager.loadProperties("environments/" + environment);
        Properties properties = loadSensitiveProperties(systemProperties, environmentVariables);
        properties.putAll(profile);

        String baseUrl = resolveSetting(
                "app.baseUrl", "APP_BASE_URL", environment, profile.getProperty("app.baseUrl"),
                systemProperties, environmentVariables);
        URI applicationUri = validateApplicationUrl(baseUrl, environment);
        String normalizedBaseUrl = normalizeBaseUrl(applicationUri);
        applicationUri = URI.create(normalizedBaseUrl);
        properties.setProperty("app.environment", environment);
        properties.setProperty("app.baseUrl", normalizedBaseUrl);
        properties.setProperty("URL", normalizedBaseUrl);
        properties.setProperty("home_page_url", applicationUri.resolve("inventory.html").toString());
        properties.setProperty("product_page_url", applicationUri.resolve("inventory-item.html?id=").toString());

        String xpathUrl = resolveSetting(
                "app.xpathTestUrl", "APP_XPATH_TEST_URL", environment, properties.getProperty("xpath_test_url"),
                systemProperties, environmentVariables);
        validateTestUrl(xpathUrl, environment);
        properties.setProperty("xpath_test_url", xpathUrl.trim());

        return properties;
    }

    static Properties loadSensitiveProperties() {
        return loadSensitiveProperties(System.getProperties(), System.getenv());
    }

    private static Properties loadSensitiveProperties(
            Properties systemProperties,
            Map<String, String> environmentVariables) {
        Properties properties = ConfigurationManager.loadProperties("SwagLabs");
        properties.putAll(ConfigurationManager.loadProperties("testdata/SwagLabs"));

        String username = resolveSetting(
                "swaglabs.username", "SWAGLABS_USERNAME", null, properties.getProperty("username"),
                systemProperties, environmentVariables);
        if (username != null && !username.isBlank()) {
            properties.setProperty("username", username.trim());
        }

        String password = firstNonBlank(
                systemProperties.getProperty("swaglabs.password"),
                environmentVariables.get("SWAGLABS_PASSWORD"),
                null);
        if (password != null) {
            properties.setProperty("password", password);
        }
        return properties;
    }

    public static String requireSecret(
            Properties properties,
            String propertyName,
            String environmentVariable,
            String systemProperty) {
        String secret = properties.getProperty(propertyName);
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "Missing required secret. Configure " + environmentVariable + " or -D" + systemProperty + ".");
        }
        return secret;
    }

    static String resolveSetting(
            String systemProperty,
            String environmentVariable,
            String environment,
            String profileDefault,
            Properties systemProperties,
            Map<String, String> environmentVariables) {
        String value = systemProperties.getProperty(systemProperty);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }

        if (environment != null) {
            value = environmentVariables.get(environmentVariable + "_" + environment.toUpperCase(Locale.ROOT));
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        value = environmentVariables.get(environmentVariable);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        return profileDefault == null ? null : profileDefault.trim();
    }

    private static URI validateApplicationUrl(String value, String environment) {
        if (value == null || value.isBlank()) {
            String suffix = "_" + environment.toUpperCase(Locale.ROOT);
            throw new IllegalStateException(
                    "No base URL is configured for " + environment.toUpperCase(Locale.ROOT)
                            + ". Set APP_BASE_URL" + suffix + ", APP_BASE_URL, or -Dapp.baseUrl.");
        }

        URI uri = parseUri(value, "app.baseUrl");
        String host = uri.getHost();
        boolean secureScheme = "https".equalsIgnoreCase(uri.getScheme())
                || (isLocalHost(host) && "http".equalsIgnoreCase(uri.getScheme()));
        if (!secureScheme || host == null
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("app.baseUrl must be an absolute HTTPS URL (HTTP is allowed for localhost) "
                    + "without credentials, query, or fragment");
        }
        validateNonProductionHost(host, environment);
        return uri;
    }

    private static void validateTestUrl(String value, String environment) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "No XPath test URL is configured. Set APP_XPATH_TEST_URL or -Dapp.xpathTestUrl.");
        }
        URI uri = parseUri(value, "app.xpathTestUrl");
        String host = uri.getHost();
        if (!uri.isAbsolute() || host == null
                || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("app.xpathTestUrl must be an absolute HTTP(S) URL without credentials");
        }

        validateProductionHost(host);
        if (!isLocalHost(host)
                && !"uitestpractice.com".equalsIgnoreCase(host)
                && !hasEnvironmentMarker(host, environment)) {
            throw new IllegalArgumentException(
                    "app.xpathTestUrl host must be the approved test site or identify the selected non-production environment");
        }
    }

    private static URI parseUri(String value, String propertyName) {
        try {
            return URI.create(value.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(propertyName + " must be a valid absolute URL", exception);
        }
    }

    private static void validateNonProductionHost(String host, String environment) {
        validateProductionHost(host);
        boolean approvedDemoHost = "qa".equals(environment)
                && ("saucedemo.com".equalsIgnoreCase(host) || "www.saucedemo.com".equalsIgnoreCase(host));
        if (!approvedDemoHost && !isLocalHost(host) && !hasEnvironmentMarker(host, environment)) {
            throw new IllegalArgumentException(
                    "app.baseUrl host must identify the selected non-production environment");
        }
    }

    private static void validateProductionHost(String host) {
        boolean productionHost = Arrays.stream(host.toLowerCase(Locale.ROOT).split("\\."))
                .anyMatch(label -> PRODUCTION_HOST_MARKERS.contains(label)
                        || label.matches(".*(?:^|-)(?:prod|production|live)(?:[0-9]+)?(?:-|$).*"));
        if (productionHost) {
            throw new IllegalArgumentException("Production-like hosts are blocked for test execution");
        }
    }

    private static boolean hasEnvironmentMarker(String host, String environment) {
        Set<String> allowedMarkers = ENVIRONMENT_HOST_MARKERS.get(environment);
        return allowedMarkers != null && Arrays.stream(host.toLowerCase(Locale.ROOT).split("\\."))
                .anyMatch(label -> allowedMarkers.contains(label)
                        || allowedMarkers.stream().anyMatch(marker ->
                                label.matches(marker + "(?:[0-9]+|-[a-z0-9]+)?")));
    }

    private static boolean isLocalHost(String host) {
        return "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host);
    }

    private static String normalizeBaseUrl(URI uri) {
        String normalized = uri.normalize().toString();
        return normalized.endsWith("/") ? normalized : normalized + "/";
    }

    private static String firstNonBlank(String first, String second, String fallback) {
        if (first != null && !first.isBlank()) {
            return first.trim();
        }
        if (second != null && !second.isBlank()) {
            return second.trim();
        }
        return fallback;
    }
}
