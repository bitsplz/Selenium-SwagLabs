package utils;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

public class ConfigurationManagerTest {
    @Test
    public void loadsPropertiesFromTheClasspath() {
        assertThat(ConfigurationManager.loadProperties("SwagLabs").getProperty("URL"))
                .isEqualTo("https://www.saucedemo.com/");
    }

    @Test
    public void reportsMissingConfigurationResources() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> ConfigurationManager.loadProperties("missing-configuration"));
    }
}
