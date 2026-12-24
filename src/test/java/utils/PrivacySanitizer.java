package utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.regex.Pattern;

public final class PrivacySanitizer {
    private static final Pattern EMAIL = Pattern.compile(
            "(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b");
    private static final Pattern SECRET_ASSIGNMENT = Pattern.compile(
            "(?i)(password|passwd|token|secret|authorization|api[_-]?key|cookie|set-cookie)\\s*[:=]\\s*([^\\s,;]+)");
    private static final Pattern BEARER_TOKEN = Pattern.compile(
            "(?i)(authorization\\s*[:=]\\s*bearer\\s+)[^\\s,;]+");
    private static final Pattern URL_CREDENTIALS = Pattern.compile(
            "(?i)(https?://)[^/@\\s:]+:[^/@\\s]+@");
    private static final Pattern URL_QUERY = Pattern.compile(
            "(?i)(https?://[^\\s?]+)\\?[^\\s]+");
    private static final List<String> SENSITIVE_VALUES = loadSensitiveValues();

    private PrivacySanitizer() {
    }

    public static String sanitize(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }

        String sanitized = value;
        for (String sensitive : SENSITIVE_VALUES) {
            sanitized = sanitized.replace(sensitive, "[REDACTED]");
        }
        sanitized = EMAIL.matcher(sanitized).replaceAll("[REDACTED_EMAIL]");
        sanitized = BEARER_TOKEN.matcher(sanitized).replaceAll("$1[REDACTED]");
        sanitized = SECRET_ASSIGNMENT.matcher(sanitized).replaceAll("$1=[REDACTED]");
        sanitized = URL_CREDENTIALS.matcher(sanitized).replaceAll("$1[REDACTED]@");
        return URL_QUERY.matcher(sanitized).replaceAll("$1?[REDACTED]");
    }

    public static Throwable sanitize(Throwable failure) {
        if (failure == null) {
            return null;
        }

        String message = failure.getClass().getName();
        String safeMessage = sanitize(failure.getMessage());
        if (safeMessage != null && !safeMessage.isBlank()) {
            message += ": " + safeMessage;
        }

        Throwable sanitized = failure instanceof AssertionError
                ? new AssertionError(message)
                : new RuntimeException(message);
        sanitized.setStackTrace(failure.getStackTrace());
        return sanitized;
    }

    private static List<String> loadSensitiveValues() {
        Properties properties = EnvironmentConfiguration.loadSensitiveProperties();
        List<String> values = new ArrayList<>();
        for (String name : properties.stringPropertyNames()) {
            String normalized = name.toLowerCase(Locale.ROOT);
            if (normalized.contains("password") || normalized.contains("username")
                    || normalized.contains("user") || normalized.contains("token")
                    || normalized.contains("secret") || normalized.contains("credential")
                    || normalized.contains("email")) {
                for (String value : properties.getProperty(name).split(",")) {
                    if (!value.isBlank()) {
                        values.add(value.trim());
                    }
                }
            }
        }
        return values.stream().distinct()
                .sorted(Comparator.comparingInt(String::length).reversed())
                .toList();
    }
}
