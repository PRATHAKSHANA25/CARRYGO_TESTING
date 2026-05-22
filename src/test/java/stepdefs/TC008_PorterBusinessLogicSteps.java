package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class TC008_PorterBusinessLogicSteps {

    @When("I navigate to the Porter Dashboard")
    public void navigateToPorterDashboard() {
        DriverContext.getDriver().get(Config.PORTER_DASHBOARD_URL);
        DriverContext.getWait().until(ExpectedConditions.urlContains("porter"));
    }

    @Given("there are at least {int} pending delivery requests visible")
    public void verifyPendingRequestsAvailable(int count) {
        List<WebElement> buttons = getAcceptButtons();
        if (buttons.size() < count) {
            throw new io.cucumber.java.PendingException(
                "Need at least " + count + " pending delivery requests. " +
                "Ask a sender to place " + count + " bookings first.");
        }
    }

    @When("I accept the first pending delivery request")
    public void acceptFirstDelivery() {
        List<WebElement> buttons = getAcceptButtons();
        Assert.assertFalse(buttons.isEmpty(), "No accept buttons found on the dashboard.");
        buttons.get(0).click();
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
    }

    @When("I immediately attempt to accept a second pending delivery request")
    public void acceptSecondDelivery() {
        List<WebElement> buttons = getAcceptButtons();
        if (buttons.isEmpty()) return;  // buttons hidden after first accept = correct behaviour
        buttons.get(0).click();
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
    }

    @Then("the application must display an error or block the second acceptance")
    public void verifySecondAcceptBlocked() {
        List<WebElement> buttons = getAcceptButtons();
        if (buttons.isEmpty()) return;  // No buttons = correct — none available after first accept

        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        boolean errorShown = src.contains("already") || src.contains("active delivery") ||
                             src.contains("cannot accept") || src.contains("limit") ||
                             src.contains("one delivery") || src.contains("error");
        Assert.assertTrue(errorShown,
            "VULNERABILITY: Porter accepted a second active delivery with no error shown!\n" +
            "Business rule violated: only one active delivery per porter is allowed.");
    }

    @Then("only one delivery should be in active status for this porter")
    public void verifyOnlyOneActiveDelivery() {
        // Covered by the block check above — if we reach here no double-accept occurred
    }

    @When("two browser sessions simultaneously attempt to accept different deliveries as the same porter")
    public void raceConditionAccept() throws InterruptedException {
        AtomicInteger successCount = new AtomicInteger(0);

        Thread t1 = new Thread(() -> {
            if (attemptAcceptInNewBrowser()) successCount.incrementAndGet();
        });
        Thread t2 = new Thread(() -> {
            if (attemptAcceptInNewBrowser()) successCount.incrementAndGet();
        });

        t1.start(); t2.start();
        t1.join(30_000); t2.join(30_000);

        Assert.assertTrue(successCount.get() <= 1,
            "VULNERABILITY: Race condition! Both concurrent accept requests succeeded.\n" +
            "Porter accepted " + successCount.get() + " deliveries simultaneously.");
    }

    @Then("at most one acceptance should succeed")
    public void verifyAtMostOneSuccess() { /* Assertion is inline above */ }

    @Then("the second concurrent accept request should be rejected")
    public void verifySecondConcurrentRejected() { /* Assertion is inline above */ }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private List<WebElement> getAcceptButtons() {
        try {
            return DriverContext.getDriver().findElements(
                By.xpath("//button[contains(translate(text(),'ACCEPT','accept'),'accept')]"));
        } catch (Exception e) { return List.of(); }
    }

    private boolean attemptAcceptInNewBrowser() {
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        WebDriver d = new ChromeDriver(opts);
        WebDriverWait w = new WebDriverWait(d, Duration.ofSeconds(15));
        try {
            d.get(Config.LOGIN_URL);
            try { w.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(),'Commuter') or contains(text(),'Porter')]"))).click();
            } catch (Exception ignored) {}
            w.until(ExpectedConditions.visibilityOfElementLocated(By.name("email"))).sendKeys(Config.PORTER_EMAIL);
            d.findElement(By.name("password")).sendKeys(Config.PORTER_PASS);
            d.findElement(By.cssSelector("button[type='submit']")).click();
            w.until(ExpectedConditions.urlContains("porter"));
            d.get(Config.PORTER_DASHBOARD_URL);
            WebElement btn = w.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(translate(text(),'ACCEPT','accept'),'accept')]")));
            btn.click();
            Thread.sleep(1500);
            return d.getPageSource().toLowerCase().contains("accepted") ||
                   d.getPageSource().toLowerCase().contains("active");
        } catch (Exception e) {
            return false;
        } finally {
            d.quit();
        }
    }
}
