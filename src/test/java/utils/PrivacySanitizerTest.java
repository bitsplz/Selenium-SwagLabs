package utils;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PrivacySanitizerTest {
    @Test
    public void removesConfiguredCredentialsAndCommonSecretPatterns() {
        String input = "user=standard_user password=secret_sauce token=abc123 "
                + "email=person@example.com https://example.com/path?access_token=secret "
                + "Authorization: Bearer bearer-secret https://user:grid-secret@example.com/wd/hub";

        String sanitized = PrivacySanitizer.sanitize(input);

        assertThat(sanitized)
                .doesNotContain("standard_user", "secret_sauce", "abc123", "person@example.com",
                        "access_token=", "bearer-secret", "grid-secret");
        assertThat(sanitized).contains("[REDACTED]");
    }

    @Test
    public void keepsAssertionFailureClassificationWhileRedactingItsMessage() {
        AssertionError original = new AssertionError("password=secret_sauce");

        Throwable sanitized = PrivacySanitizer.sanitize(original);

        assertThat(sanitized).isInstanceOf(AssertionError.class);
        assertThat(sanitized).hasMessageContaining("AssertionError");
        assertThat(sanitized.getMessage()).doesNotContain("secret_sauce");
        assertThat(sanitized.getStackTrace()).containsExactly(original.getStackTrace());
    }
}
