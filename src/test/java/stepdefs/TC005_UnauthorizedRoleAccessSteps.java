package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.testng.Assert;

public class TC005_UnauthorizedRoleAccessSteps {

    @When("I navigate directly to the porter route {string}")
    public void navigateToPorterRoute(String route) {
        DriverContext.getDriver().get(Config.BASE_URL + route);
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }

    @Then("I should be redirected away from the porter area")
    public void verifyRedirectedAwayFromPorter() {
        String url = DriverContext.getDriver().getCurrentUrl().toLowerCase();
        boolean onPorterPage = url.contains("/porter") &&
                               !url.contains("login") && !url.contains("403") &&
                               !url.contains("unauthorized") && !url.contains("not-found");
        Assert.assertFalse(onPorterPage,
            "VULNERABILITY: Sender account accessed a porter-only route!\n" +
            "  Landed on: " + DriverContext.getDriver().getCurrentUrl());
    }

    @Then("no porter-specific content should be visible")
    public void verifyNoPorterContent() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        boolean porterContentVisible =
            (src.contains("daily deliveries") && src.contains("order requests")) ||
            (src.contains("kyc verification") && src.contains("submit")) ||
            (src.contains("online") && src.contains("offline") && src.contains("toggle"));

        Assert.assertFalse(porterContentVisible,
            "VULNERABILITY: Porter-specific UI content is visible to a sender account.\n" +
            "URL: " + DriverContext.getDriver().getCurrentUrl());
    }

    @When("I navigate directly to the Send Parcel page")
    public void navigateToSendParcelPage() {
        DriverContext.getDriver().get(Config.SEND_PARCEL_URL);
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }

    @Then("the booking form for senders should not be visible")
    public void verifyBookingFormNotVisible() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        boolean formVisible = src.contains("pickup address") &&
                              src.contains("vehicle") &&
                              src.contains("get price");
        Assert.assertFalse(formVisible,
            "VULNERABILITY: Porter account can access the sender booking form.\n" +
            "URL: " + DriverContext.getDriver().getCurrentUrl());
    }
}
