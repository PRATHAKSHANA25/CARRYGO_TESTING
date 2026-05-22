package context;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DriverContext {

    private static final ThreadLocal<WebDriver>    driverThread = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> waitThread  = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThread.get();
    }

    public static WebDriverWait getWait() {
        return waitThread.get();
    }

    public static void setDriver(WebDriver driver, int explicitWaitSeconds) {
        driverThread.set(driver);
        waitThread.set(new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds)));
    }

    public static void quitDriver() {
        if (driverThread.get() != null) {
            driverThread.get().quit();
            driverThread.remove();
            waitThread.remove();
        }
    }
}
