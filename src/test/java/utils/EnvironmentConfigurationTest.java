package utils;

import org.testng.annotations.Test;

import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

public class EnvironmentConfigurationTest {
    @Test(groups = "smoke")
    public void loadsQaDefaultsWithoutAStoredPassword() {
        Properties configuration = EnvironmentConfiguration.load(new Properties(), Map.of());

        assertThat(configuration)
                .containsEntry("app.environment", "qa")
                .containsEntry("URL", "https://www.saucedemo.com/")
                .containsEntry("home_page_url", "https://www.saucedemo.com/inventory.html")
                .containsEntry("username", "standard_user")
                .doesNotContainKey("password");
    }

    @Test(groups = "smoke")
    public void systemPropertyOverridesEnvironmentAndProfileUrl() {
        Properties systemProperties = new Properties();
        systemProperties.setProperty("app.environment", "sit");
        systemProperties.setProperty("app.baseUrl", "https://sit-system.example.test");
        Map<String, String> environment = Map.of(
                "APP_BASE_URL_SIT", "https://sit-specific.example.test",
                "APP_BASE_URL", "https://sit-generic.example.test");

        Properties configuration = EnvironmentConfiguration.load(systemProperties, environment);

        assertThat(configuration.getProperty("app.baseUrl")).isEqualTo("https://sit-system.example.test/");
        assertThat(configuration.getProperty("home_page_url"))
                .isEqualTo("https://sit-system.example.test/inventory.html");
    }

    @Test(groups = "smoke")
    public void systemPropertyOverridesSecretEnvironmentVariable() {
        Properties systemProperties = new Properties();
        systemProperties.setProperty("swaglabs.password", "system-test-secret");
        Map<String, String> environment = Map.of("SWAGLABS_PASSWORD", "environment-test-secret");

        Properties configuration = EnvironmentConfiguration.load(systemProperties, environment);

        assertThat(configuration.getProperty("password")).isEqualTo("system-test-secret");
    }

    @Test(groups = "smoke")
    public void environmentSpecificUrlOverridesGenericEnvironmentUrl() {
        Properties systemProperties = new Properties();
        systemProperties.setProperty("app.environment", "staging");
        Map<String, String> environment = Map.of(
                "APP_BASE_URL_STAGING", "https://staging-app.example.test",
                "APP_BASE_URL", "https://test-app.example.test");

        Properties configuration = EnvironmentConfiguration.load(systemProperties, environment);

        assertThat(configuration.getProperty("app.baseUrl")).isEqualTo("https://staging-app.example.test/");
    }

    @Test(groups = "smoke")
    public void selectsAnEnvironmentFromEnvironmentVariables() {
        Map<String, String> environment = Map.of(
                "APP_ENV", "uat",
                "APP_BASE_URL_UAT", "https://uat-app.example.test");

        Properties configuration = EnvironmentConfiguration.load(new Properties(), environment);

        assertThat(configuration)
                .containsEntry("app.environment", "uat")
                .containsEntry("app.baseUrl", "https://uat-app.example.test/");
    }

    @Test(groups = "smoke")
    public void rejectsAnUnconfiguredNonQaEnvironment() {
        Properties systemProperties = new Properties();
        systemProperties.setProperty("app.environment", "uat");

        assertThatIllegalStateException()
                .isThrownBy(() -> EnvironmentConfiguration.load(systemProperties, Map.of()))
                .withMessageContaining("APP_BASE_URL_UAT");
    }

    @Test(groups = "smoke")
    public void rejectsProductionProfilesAndProductionLikeHosts() {
        Properties productionProfile = new Properties();
        productionProfile.setProperty("app.environment", "production");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> EnvironmentConfiguration.load(productionProfile, Map.of()))
                .withMessageContaining("production is not supported");

        Properties productionHost = new Properties();
        productionHost.setProperty("app.baseUrl", "https://api-prod.example.test");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> EnvironmentConfiguration.load(productionHost, Map.of()))
                .withMessageContaining("Production-like hosts")
                .withMessageNotContaining("api-prod.example.test");
    }

    @Test(groups = "smoke")
    public void reportsMissingSecretsWithoutEchoingValues() {
        Properties configuration = new Properties();

        assertThatIllegalStateException()
                .isThrownBy(() -> EnvironmentConfiguration.requireSecret(
                        configuration, "password", "SWAGLABS_PASSWORD", "swaglabs.password"))
                .withMessage("Missing required secret. Configure SWAGLABS_PASSWORD or -Dswaglabs.password.");
    }
}
