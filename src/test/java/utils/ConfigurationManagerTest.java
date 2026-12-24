package utils;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

public class ConfigurationManagerTest {
    @Test(groups = "smoke")
    public void loadsPropertiesFromTheClasspath() {
        assertThat(ConfigurationManager.loadProperties("SwagLabs").getProperty("page_title"))
                .isEqualTo("Swag Labs");
    }

    @Test(groups = "smoke")
    public void reportsMissingConfigurationResources() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> ConfigurationManager.loadProperties("missing-configuration"));
    }
}
