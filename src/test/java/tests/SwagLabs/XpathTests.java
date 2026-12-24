package tests.SwagLabs;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.asserts.SoftAssert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pageobjects.swaglabs.components.Waits;
import utils.ReportingListener;

import static org.assertj.core.api.Assertions.assertThat;

@Listeners(ReportingListener.class)
@Epic("Swag Labs")
@Feature("Locator examples")
@Severity(SeverityLevel.MINOR)
public class XpathTests extends BaseTest {
    @BeforeMethod
    public void beforeEach() {
        getDriver().get(properties.getProperty("xpath_test_url"));
    }

    @Test(groups = "regression", description = "Use different xpath")
    public void useDifXpath() {
        SoftAssert softAssert = new SoftAssert();
        WebElement element;
        /** Use of Text() **/
        //verify form heading
        element = getByXpath("//h1[contains(text(),\"User's Application Form\")]");
        softAssert.assertTrue(element.isDisplayed());
        assertThat(element.getText()).isEqualTo("User's Application Form");
        /** Using Position **/
        //select a country using position and assert it is selected successfully
        element = getByXpath("//select[@id='sel1']/option[position()=1]");
        softAssert.assertTrue(element.isDisplayed() & element.isEnabled());
        element.click();
        assertThat(element.isSelected()).isTrue();
        /** Using Index **/
        //select a country using index and assert it is selected successfully
        element = getByXpath("//select[@id='sel1']/option[1]");
        softAssert.assertTrue(element.isDisplayed() & element.isEnabled());
        element.click();
        assertThat(element.isSelected()).isTrue();
        /** Using Preceding **/
        //verify country dropdown is placed before date picker
        assertThat(getByXpath("//input[@id='datepicker']//preceding::select[@id='sel1']").isDisplayed()).isTrue();
        /** Using Last  **/
        //select last checkbox option
        element = getByXpath("(//input[@type='checkbox'])[last()]");
        element.click();
        assertThat(element.isSelected()).isTrue();
        //select second last radio option
        element = getByXpath("(//input[@type='radio'])[last()-1]");
        element.click();
        assertThat(element.isSelected()).isTrue();
        /**- Using AND OR Operator **/
        //chose checkbox option using and with dynamic xpath with variable
        String chkValue = "dance";
        element = getByXpath("//input[@type='checkbox' and @value='"+chkValue+"']");
        element.click();
        assertThat(element.isSelected()).isTrue();
        //verify total count of checkboxes and radio options should be 6
        assertThat(getDriver().findElements(By.xpath("//input[@type='checkbox' or @type='radio']")).size()).isEqualTo(6);
        softAssert.assertAll();
    }

    public WebElement getByXpath(String xpath) {
        return new Waits(getDriver()).untilVisible(By.xpath(xpath));
    }
}
