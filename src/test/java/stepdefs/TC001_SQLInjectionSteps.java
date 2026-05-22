package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public class TC001_SQLInjectionSteps {

    private WebElement emailField() {
        return DriverContext.getWait().until(
            ExpectedConditions.visibilityOfElementLocated(By.name("email")));
    }

    @When("I enter {string} in the email field")
    public void enterEmail(String payload) {
        emailField().clear();
        emailField().sendKeys(payload);
    }

    @When("I enter {string} in the password field")
    public void enterPassword(String payload) {
        DriverContext.getDriver().findElement(By.name("password")).clear();
        DriverContext.getDriver().findElement(By.name("password")).sendKeys(payload);
    }

    @When("I click the Login button")
    public void clickLoginButton() {
        DriverContext.getDriver()
            .findElement(By.cssSelector("button[type='submit']")).click();
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
    }

    @Then("I should not be redirected to the home or dashboard page")
    public void verifyNotRedirectedHome() {
        String currentUrl = DriverContext.getDriver().getCurrentUrl().toLowerCase();
        Assert.assertFalse(
            currentUrl.contains("/home") || currentUrl.contains("user-dashboard") ||
            currentUrl.contains("porter-dashboard") || currentUrl.contains("/send-parcel"),
            "VULNERABILITY: SQLi payload bypassed login! Redirected to: " + currentUrl);
    }

    @When("I submit the login form without entering any credentials")
    public void submitEmptyLoginForm() {
        DriverContext.getDriver()
            .findElement(By.cssSelector("button[type='submit']")).click();
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
    }

    @Then("the page should display a validation error")
    public void verifyValidationErrorShown() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        boolean hasError = src.contains("required") || src.contains("invalid") ||
                           src.contains("error") || src.contains("field");
        Assert.assertTrue(hasError,
            "Expected a validation error for empty credentials but none was shown.");
    }

    @Then("the server should not return a 500 error")
    public void verifyNo500Error() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        Assert.assertFalse(src.contains("500") || src.contains("internal server error"),
            "VULNERABILITY: Empty login submission caused a 500 / Internal Server Error.");
    }

    @Then("the error message must be generic")
    public void verifyGenericErrorMessage() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        Assert.assertFalse(src.contains("syntax error") || src.contains("mysql") ||
                           src.contains("sql") || src.contains("exception"),
            "VULNERABILITY: Raw error message exposes backend details.");
    }
}
