package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public class TC003_WalletNegativeValueSteps {

    private double recordedBalance = 0.0;

    @When("I navigate to the Wallet page")
    public void navigateToWalletPage() {
        DriverContext.getDriver().get(Config.WALLET_URL);
        DriverContext.getWait().until(ExpectedConditions.urlContains("wallet"));
    }

    @When("I enter {string} in the wallet top-up amount field")
    public void enterWalletAmount(String amount) {
        WebElement field = DriverContext.getWait().until(
            ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[type='number'], input[placeholder*='amount' i]")));
        field.clear();
        field.sendKeys(amount);
    }

    @When("I click the Add Money button")
    public void clickAddMoneyButton() {
        DriverContext.getDriver()
            .findElement(By.cssSelector("button[type='submit'], button[class*='add' i]"))
            .click();
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
    }

    @Then("the transaction should be rejected")
    public void verifyTransactionRejected() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        boolean accepted = src.contains("success") || src.contains("money added") ||
                           src.contains("added successfully");
        Assert.assertFalse(accepted,
            "VULNERABILITY: Server accepted an invalid wallet amount. " +
            "Negative/zero top-up should be rejected.");
    }

    @Then("the wallet balance should remain unchanged")
    public void verifyBalanceUnchanged() {
        DriverContext.getDriver().navigate().refresh();
        double balanceAfter = readWalletBalance();
        Assert.assertEquals(balanceAfter, recordedBalance, 0.01,
            "VULNERABILITY: Wallet balance changed after an invalid top-up attempt!\n" +
            "  Before: " + recordedBalance + "\n  After : " + balanceAfter);
    }

    @When("I remove the min attribute from the amount input using JavaScript")
    public void removeMinAttributeViaJS() {
        ((JavascriptExecutor) DriverContext.getDriver()).executeScript(
            "document.querySelectorAll('input[type=\"number\"]').forEach(i => {" +
            "  i.removeAttribute('min'); i.removeAttribute('max');" +
            "});");
    }

    @Given("I record the current wallet balance")
    public void recordCurrentBalance() {
        navigateToWalletPage();
        recordedBalance = readWalletBalance();
    }

    @Then("the wallet balance after refresh must equal the recorded balance")
    public void verifyBalanceAfterRefresh() {
        DriverContext.getDriver().navigate().refresh();
        double current = readWalletBalance();
        Assert.assertEquals(current, recordedBalance, 0.01,
            "VULNERABILITY: Balance changed from " + recordedBalance + " to " + current +
            " after a negative top-up that should have been rejected.");
    }

    private double readWalletBalance() {
        try {
            WebElement el = DriverContext.getWait().until(
                ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("[class*='balance' i], [class*='wallet-amount' i]")));
            return Double.parseDouble(el.getText().replaceAll("[^0-9.]", ""));
        } catch (Exception e) { return 0.0; }
    }
}
