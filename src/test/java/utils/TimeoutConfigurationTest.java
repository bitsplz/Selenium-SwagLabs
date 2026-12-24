package utils;

import org.testng.annotations.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

public class TimeoutConfigurationTest {
    @Test(groups = "smoke")
    public void providesCentralizedTimeoutDefaults() {
        assertThat(TimeoutConfiguration.load())
                .isEqualTo(new TimeoutConfiguration(
                        Duration.ofSeconds(30),
                        Duration.ofSeconds(10),
                        Duration.ofSeconds(10)));
    }

    @Test(groups = "smoke")
    public void acceptsAnExplicitWaitOverride() {
        String property = "webdriver.timeout.explicitWait";
        String previousValue = System.getProperty(property);
        try {
            System.setProperty(property, "3");

            assertThat(TimeoutConfiguration.load().explicitWait()).isEqualTo(Duration.ofSeconds(3));
        } finally {
            restoreProperty(property, previousValue);
        }
    }

    @Test(groups = "smoke")
    public void rejectsAZeroExplicitWait() {
        String property = "webdriver.timeout.explicitWait";
        String previousValue = System.getProperty(property);
        try {
            System.setProperty(property, "0");

            assertThatIllegalArgumentException().isThrownBy(TimeoutConfiguration::load)
                    .withMessageContaining(property);
        } finally {
            restoreProperty(property, previousValue);
        }
    }

    private static void restoreProperty(String property, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(property);
        } else {
            System.setProperty(property, previousValue);
        }
    }
}
