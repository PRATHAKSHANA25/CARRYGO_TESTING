package base;

import config.Config;
import context.DriverContext;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

// Utility base — WebDriver lifecycle is managed by Hooks.java (Cucumber @Before/@After)
public class BaseTest {

    protected WebDriver driver()  { return DriverContext.getDriver(); }

    protected boolean isOnPage(String urlFragment) {
        try {
            DriverContext.getWait().until(ExpectedConditions.urlContains(urlFragment));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected String executeJs(String script) {
        return (String) ((JavascriptExecutor) driver()).executeScript(script);
    }
}
