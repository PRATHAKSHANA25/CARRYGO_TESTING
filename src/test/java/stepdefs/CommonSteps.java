package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public class CommonSteps {

    private WebDriver driver() { return DriverContext.getDriver(); }

    @Given("I navigate to the CarryGo login page")
    public void navigateToLoginPage() {
        driver().get(Config.LOGIN_URL);
        DriverContext.getWait().until(
            ExpectedConditions.visibilityOfElementLocated(By.name("email")));
    }

    @Given("I navigate to the CarryGo registration page")
    public void navigateToRegistrationPage() {
        driver().get(Config.REGISTER_URL);
        DriverContext.getWait().until(ExpectedConditions.urlContains("register"));
    }

    @Given("I am logged in as a sender")
    public void loginAsSender() {
        driver().get(Config.LOGIN_URL);
        DriverContext.getWait().until(
            ExpectedConditions.visibilityOfElementLocated(By.name("email")))
            .sendKeys(Config.SENDER_EMAIL);
        driver().findElement(By.name("password")).sendKeys(Config.SENDER_PASS);
        driver().findElement(By.cssSelector("button[type='submit']")).click();
        // App redirects to /user-dashboard/{id} after sender login
        DriverContext.getWait().until(
            ExpectedConditions.or(
                ExpectedConditions.urlContains("user-dashboard"),
                ExpectedConditions.urlContains("home"),
                ExpectedConditions.urlContains("dashboard")
            ));
    }

    @Given("I am logged in as a porter")
    public void loginAsPorter() {
        driver().get(Config.LOGIN_URL);
        try {
            WebElement tab = DriverContext.getWait().until(
                ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[contains(text(),'Commuter') or contains(text(),'Porter')]")));
            tab.click();
        } catch (TimeoutException ignored) {}
        DriverContext.getWait().until(
            ExpectedConditions.visibilityOfElementLocated(By.name("email")))
            .sendKeys(Config.PORTER_EMAIL);
        driver().findElement(By.name("password")).sendKeys(Config.PORTER_PASS);
        driver().findElement(By.cssSelector("button[type='submit']")).click();
        DriverContext.getWait().until(ExpectedConditions.urlContains("porter"));
    }

    @Then("I should be redirected to the login page")
    public void verifyRedirectedToLogin() {
        DriverContext.getWait().until(ExpectedConditions.urlContains("login"));
        Assert.assertTrue(driver().getCurrentUrl().contains("login"),
            "Expected redirect to login page. Current URL: " + driver().getCurrentUrl());
    }

    @Then("no database error messages should be visible on the page")
    public void verifyNoDatabaseErrorsExposed() {
        String src = driver().getPageSource().toLowerCase();
        for (String leak : new String[]{"syntax error", "mysql", "hibernate",
                                        "sql exception", "stacktrace", "jdbc", "ora-"}) {
            Assert.assertFalse(src.contains(leak),
                "VULNERABILITY: DB error string '" + leak + "' is exposed on the page.");
        }
    }

    @Then("I should not see an alert dialog")
    public void verifyNoAlertDialog() {
        try {
            driver().switchTo().alert().dismiss();
            Assert.fail("VULNERABILITY: An XSS alert dialog was triggered!");
        } catch (NoAlertPresentException ignored) {}
    }
}
