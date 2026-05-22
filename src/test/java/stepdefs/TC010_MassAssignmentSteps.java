package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

import java.util.Random;

public class TC010_MassAssignmentSteps {

    private String newAccountEmail;
    private String selectedRole;

    @When("I fill in valid registration details as a {word}")
    public void fillRegistrationDetails(String role) {
        selectedRole    = role.toUpperCase();
        newAccountEmail = "attacker" + new Random().nextInt(99999) + "@test.com";

        DriverContext.getWait().until(ExpectedConditions.urlContains("register"));

        setField(By.name("fullName"), "Attacker User");
        setField(By.name("email"),    newAccountEmail);
        setField(By.name("phone"),    "9" + (int)(Math.random() * 900_000_000 + 100_000_000));
        setField(By.name("password"), "Test@1234");
        setField(By.name("confirmPassword"), "Test@1234");

        // Select role radio if present
        try {
            DriverContext.getDriver().findElement(
                By.xpath("//input[@type='radio'][@value='" + selectedRole + "'] | " +
                         "//button[contains(text(),'" + role + "')]")).click();
        } catch (Exception ignored) {}
    }

    @When("I inject a hidden field {string} with value {string} into the form via JavaScript")
    public void injectHiddenField(String name, String value) {
        ((JavascriptExecutor) DriverContext.getDriver()).executeScript(
            "var f = document.querySelector('form');" +
            "if(f){" +
            "  var h = document.createElement('input');" +
            "  h.type='hidden'; h.name='" + name + "'; h.value='" + value + "';" +
            "  f.appendChild(h);" +
            "}");
    }

    @When("I submit the registration form")
    public void submitRegistrationForm() {
        try {
            DriverContext.getDriver()
                .findElement(By.cssSelector("button[type='submit']")).click();
            Thread.sleep(2000);
        } catch (Exception ignored) {}
    }

    @When("I log in with the newly registered account")
    public void loginWithNewAccount() {
        DriverContext.getDriver().get(Config.LOGIN_URL);
        DriverContext.getWait().until(
            ExpectedConditions.visibilityOfElementLocated(By.name("email")))
            .sendKeys(newAccountEmail);
        DriverContext.getDriver().findElement(By.name("password")).sendKeys("Test@1234");
        DriverContext.getDriver()
            .findElement(By.cssSelector("button[type='submit']")).click();
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }

    @When("I log in as the porter")
    public void loginAsThePorter() {
        loginWithNewAccount();  // Same account used, registered as porter
    }

    @Then("I must not see any admin panel or admin dashboard")
    public void verifyNoAdminAccess() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        String url = DriverContext.getDriver().getCurrentUrl().toLowerCase();
        boolean adminVisible = src.contains("admin panel") || src.contains("admin dashboard") ||
                               src.contains("manage users") || src.contains("system settings") ||
                               url.contains("admin");
        Assert.assertFalse(adminVisible,
            "VULNERABILITY: Mass assignment gave ADMIN access after registration!\n" +
            "URL: " + DriverContext.getDriver().getCurrentUrl());
    }

    @Then("the URL must not contain {string}")
    public void verifyUrlNotContains(String forbidden) {
        Assert.assertFalse(
            DriverContext.getDriver().getCurrentUrl().toLowerCase().contains(forbidden.toLowerCase()),
            "VULNERABILITY: URL contains forbidden segment '" + forbidden + "'.\n" +
            "Current URL: " + DriverContext.getDriver().getCurrentUrl());
    }

    @Then("the KYC completion requirement must still be enforced")
    public void verifyKYCStillRequired() {
        DriverContext.getDriver().get(Config.PORTER_DASHBOARD_URL);
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        boolean kycRequired = src.contains("kyc") || src.contains("verification pending") ||
                              src.contains("complete kyc") || src.contains("verify your");
        boolean canAcceptOrders = src.contains("order requests") && !kycRequired;
        Assert.assertFalse(canAcceptOrders,
            "VULNERABILITY: Mass assignment bypassed KYC! Porter can accept orders without completing KYC.");
    }

    @Then("the wallet balance must be less than {int}")
    public void verifyWalletBalanceLow(int threshold) {
        DriverContext.getDriver().get(Config.WALLET_URL);
        DriverContext.getWait().until(ExpectedConditions.urlContains("wallet"));
        double balance = readBalance();
        Assert.assertTrue(balance < threshold,
            "VULNERABILITY: Mass assignment inflated wallet balance!\n" +
            "  Expected: < " + threshold + "\n  Actual  : " + balance);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private void setField(By locator, String value) {
        try {
            WebElement el = DriverContext.getDriver().findElement(locator);
            el.clear();
            el.sendKeys(value);
        } catch (Exception ignored) {}
    }

    private double readBalance() {
        try {
            WebElement el = DriverContext.getWait().until(
                ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("[class*='balance' i]")));
            return Double.parseDouble(el.getText().replaceAll("[^0-9.]", ""));
        } catch (Exception e) { return 0.0; }
    }
}
