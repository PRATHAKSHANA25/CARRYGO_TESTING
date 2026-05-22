package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import java.util.List;

public class TC002_IDORDeliveriesSteps {

    @Given("I am not logged in")
    public void ensureNotLoggedIn() {
        DriverContext.getDriver().manage().deleteAllCookies();
        ((org.openqa.selenium.JavascriptExecutor) DriverContext.getDriver())
            .executeScript("localStorage.clear(); sessionStorage.clear();");
    }

    @When("I navigate directly to a delivery detail URL with ID {string}")
    public void navigateToDeliveryById(String id) {
        DriverContext.getDriver().get(Config.BASE_URL + "/my-deliveries/" + id);
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }

    @Given("I am on the My Deliveries page")
    public void navigateToDeliveriesPage() {
        DriverContext.getDriver().get(Config.DELIVERIES_URL);
        DriverContext.getWait().until(
            org.openqa.selenium.support.ui.ExpectedConditions.urlContains("deliveries"));
    }

    @When("I navigate to the My Deliveries page")
    public void goToDeliveriesPage() {
        navigateToDeliveriesPage();
    }

    @When("I probe delivery detail URLs with IDs ranging from {int} to {int}")
    public void probeDeliveryIds(int from, int to) {
        for (int id = from; id <= to; id++) {
            DriverContext.getDriver().get(Config.BASE_URL + "/my-deliveries/" + id);
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            String src = DriverContext.getDriver().getPageSource().toLowerCase();
            String url = DriverContext.getDriver().getCurrentUrl().toLowerCase();

            boolean redirected = url.contains("login") || url.contains("403") ||
                                 url.contains("unauthorized") || url.contains("not-found");
            boolean detailsExposed = src.contains("pickup") && src.contains("drop") &&
                                     src.contains("package");

            if (!redirected && detailsExposed) {
                Assert.fail(
                    "VULNERABILITY: IDOR detected! Delivery ID " + id +
                    " exposed delivery details without ownership verification.\n" +
                    "URL: " + DriverContext.getDriver().getCurrentUrl());
            }
        }
    }

    @Then("no delivery details belonging to other users should be visible")
    public void verifyNoForeignDeliveryDetails() {
        // Assertion is inline in the probing step — if we reach here, all IDs were safe
        Assert.assertTrue(true, "All probed delivery IDs were properly access-controlled.");
    }

    @Then("no OTP values should be visible in the page source")
    public void verifyOTPNotInPageSource() {
        try {
            List<WebElement> elements = DriverContext.getDriver().findElements(
                By.xpath("//*[string-length(normalize-space(text()))>=4 and " +
                         "string-length(normalize-space(text()))<=6 and " +
                         "translate(normalize-space(text()),'0123456789','')='']"));
            for (WebElement el : elements) {
                String txt = el.getText().trim();
                if (txt.matches("\\d{4,6}")) {
                    Assert.fail(
                        "VULNERABILITY: A potential OTP value '" + txt +
                        "' is visible in plain text on the My Deliveries page.");
                }
            }
        } catch (Exception ignored) {}
    }

    @Then("I should see a not-found or access-denied message")
    public void verifyNotFoundOrAccessDenied() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        String url = DriverContext.getDriver().getCurrentUrl().toLowerCase();
        boolean denied = src.contains("not found") || src.contains("404") ||
                         src.contains("access denied") || src.contains("unauthorized") ||
                         url.contains("login") || url.contains("not-found");
        Assert.assertTrue(denied,
            "Expected a not-found or access-denied response for non-existent delivery ID.\n" +
            "Current URL: " + DriverContext.getDriver().getCurrentUrl());
    }
}
