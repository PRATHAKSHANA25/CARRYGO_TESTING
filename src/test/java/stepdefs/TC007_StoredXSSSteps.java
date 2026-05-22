package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;

public class TC007_StoredXSSSteps {

    @When("I fill the Send Parcel form with {string} in the specialInstructions field")
    public void fillSpecialInstructions(String payload) {
        fillParcelForm(payload, "Safe Receiver", "123 Safe St", "456 Drop Ave");
    }

    @When("I fill the Send Parcel form with {string} in the receiverName field")
    public void fillReceiverName(String payload) {
        fillParcelForm("Safe instructions", payload, "123 Safe St", "456 Drop Ave");
    }

    @When("I submit the booking")
    public void submitBooking() {
        try {
            DriverContext.getDriver()
                .findElement(By.cssSelector("button[type='submit'], button[class*='book' i]"))
                .click();
            Thread.sleep(2000);
        } catch (Exception ignored) {}
    }

    @Then("no alert dialog should appear immediately")
    public void verifyNoAlertImmediately() {
        try {
            DriverContext.getDriver().switchTo().alert().dismiss();
            Assert.fail("VULNERABILITY: XSS alert dialog fired immediately after form submission!");
        } catch (NoAlertPresentException ignored) {}
    }

    @When("I navigate to My Deliveries")
    public void navigateToMyDeliveries() {
        DriverContext.getDriver().get(Config.DELIVERIES_URL);
        DriverContext.getWait().until(
            ExpectedConditions.urlContains("deliveries"));
    }

    @Then("when I navigate to My Deliveries the raw script tag must not appear in the DOM")
    public void verifyNoRawScriptInDeliveries() {
        navigateToMyDeliveries();
        String src = DriverContext.getDriver().getPageSource();
        Assert.assertFalse(
            src.contains("<script>") || src.contains("onerror=") ||
            src.contains("onload=") || src.contains("<iframe"),
            "VULNERABILITY: Unescaped XSS payload is stored and rendered in My Deliveries DOM!");

        // Also check no alert was fired when the page loaded
        try {
            DriverContext.getDriver().switchTo().alert().dismiss();
            Assert.fail("VULNERABILITY: Stored XSS payload executed when loading My Deliveries page!");
        } catch (NoAlertPresentException ignored) {}
    }

    @Then("the text {string} must not appear as the evaluated result of {string}")
    public void verifySSTINotEvaluated(String result, String probe) {
        String src = DriverContext.getDriver().getPageSource();
        boolean evaluated = src.contains(">" + result + "<") ||
                            (src.contains(result) && !src.contains(probe));
        Assert.assertFalse(evaluated,
            "VULNERABILITY: Server-Side Template Injection detected! " +
            "'" + probe + "' evaluated to '" + result + "' in the page output.");
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private void fillParcelForm(String instructions, String receiver, String pickup, String drop) {
        DriverContext.getDriver().get(Config.SEND_PARCEL_URL);
        DriverContext.getWait().until(
            ExpectedConditions.urlContains("send"));

        setField(By.name("pickupAddress"),       pickup);
        setField(By.name("dropAddress"),         drop);
        setField(By.name("receiverName"),        receiver);
        setField(By.name("receiverPhone"),       "9000000001");
        setField(By.name("specialInstructions"), instructions);

        try {
            new Select(DriverContext.getDriver().findElement(By.name("packageType")))
                .selectByIndex(1);
        } catch (Exception ignored) {}
    }

    private void setField(By locator, String value) {
        try {
            WebElement el = DriverContext.getDriver().findElement(locator);
            el.clear();
            el.sendKeys(value);
        } catch (Exception ignored) {}
    }
}
