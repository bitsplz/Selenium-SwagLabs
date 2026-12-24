package utils;

import java.time.Duration;

public record TimeoutConfiguration(
        Duration pageLoad,
        Duration script,
        Duration explicitWait) {

    public static TimeoutConfiguration load() {
        return new TimeoutConfiguration(
                seconds("webdriver.timeout.pageLoad", "WEBDRIVER_PAGE_LOAD_TIMEOUT", 30, true),
                seconds("webdriver.timeout.script", "WEBDRIVER_SCRIPT_TIMEOUT", 10, true),
                seconds("webdriver.timeout.explicitWait", "WEBDRIVER_EXPLICIT_WAIT_TIMEOUT", 10, false));
    }

    private static Duration seconds(
            String property,
            String environmentVariable,
            long defaultValue,
            boolean allowZero) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentVariable);
        }
        if (value == null || value.isBlank()) {
            return Duration.ofSeconds(defaultValue);
        }

        try {
            long seconds = Long.parseLong(value.trim());
            if (allowZero ? seconds >= 0 : seconds > 0) {
                return Duration.ofSeconds(seconds);
            }
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(property + " must be a whole number of seconds", exception);
        }
        throw new IllegalArgumentException(property + (allowZero
                ? " must be non-negative"
                : " must be greater than zero"));
    }
}
