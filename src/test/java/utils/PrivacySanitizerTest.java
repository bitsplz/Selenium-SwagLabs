package utils;

import org.testng.annotations.Test;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

public class PrivacySanitizerTest {
    @Test(groups = "smoke")
    public void removesConfiguredCredentialsAndCommonSecretPatterns() {
        String input = "user=standard_user password=unit-test-password token=abc123 "
                + "email=person@example.com https://example.com/path?access_token=secret "
                + "Authorization: Bearer bearer-secret https://user:grid-secret@example.com/wd/hub";

        String sanitized = PrivacySanitizer.sanitize(input);

        assertThat(sanitized)
                .doesNotContain("standard_user", "unit-test-password", "abc123", "person@example.com",
                        "access_token=", "bearer-secret", "grid-secret");
        assertThat(sanitized).contains("[REDACTED]");
    }

    @Test(groups = "smoke")
    public void keepsAssertionFailureClassificationWhileRedactingItsMessage() {
        AssertionError original = new AssertionError("password=unit-test-password");

        Throwable sanitized = PrivacySanitizer.sanitize(original);

        assertThat(sanitized).isInstanceOf(AssertionError.class);
        assertThat(sanitized).hasMessageContaining("AssertionError");
        assertThat(sanitized.getMessage()).doesNotContain("unit-test-password");
        assertThat(sanitized.getStackTrace()).containsExactly(original.getStackTrace());
    }

    @Test(groups = "smoke")
    public void redactsAConfiguredPasswordWithoutEchoingItOnFailure() {
        Properties configuration = EnvironmentConfiguration.load();
        String password = configuration.getProperty("password");
        if (password == null || password.isBlank()) {
            return;
        }

        if (PrivacySanitizer.sanitize("configured value " + password).contains(password)) {
            throw new AssertionError("A configured password was not redacted");
        }
    }
}
