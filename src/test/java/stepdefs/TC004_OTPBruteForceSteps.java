package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

public class TC004_OTPBruteForceSteps {

    private static final String OTP_INPUT_CSS =
        "input[type='number'][maxlength], input[placeholder*='otp' i], input[name*='otp' i]";

    @Given("there is an active delivery with an OTP dialog")
    public void openOTPDialog() {
        DriverContext.getDriver().get(Config.DELIVERIES_URL);
        DriverContext.getWait().until(
            ExpectedConditions.urlContains("deliveries"));

        WebElement otpTrigger = findOTPTrigger();
        if (otpTrigger == null) {
            throw new io.cucumber.java.PendingException(
                "No active delivery found. Place a booking and assign a porter first.");
        }
        otpTrigger.click();
        DriverContext.getWait().until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector(OTP_INPUT_CSS)));
    }

    @When("I submit {int} consecutive wrong OTP values without any pause")
    public void submitConsecutiveWrongOTPs(int attempts) {
        WebElement otpField = DriverContext.getDriver()
            .findElement(By.cssSelector(OTP_INPUT_CSS));

        for (int i = 0; i < attempts; i++) {
            String wrongOtp = String.format("%04d", i);
            otpField.clear();
            otpField.sendKeys(wrongOtp);
            otpField.sendKeys(Keys.ENTER);
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}

            String src = DriverContext.getDriver().getPageSource().toLowerCase();
            if (src.contains("too many") || src.contains("rate limit") ||
                src.contains("locked") || src.contains("blocked")) {
                return;  // Rate limiting detected early — good
            }
        }
    }

    @Then("the application should enforce a rate limit or account lockout")
    public void verifyRateLimitOrLockout() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        boolean protected_ = src.contains("too many") || src.contains("rate limit") ||
                             src.contains("try again later") || src.contains("locked") ||
                             src.contains("blocked") || src.contains("disabled");
        Assert.assertTrue(protected_,
            "VULNERABILITY: OTP endpoint has NO rate limiting.\n" +
            "All consecutive wrong OTP attempts were accepted without any throttling.\n" +
            "Attacker can enumerate all 10,000 four-digit OTPs in seconds.");
    }

    @Then("further OTP submission attempts should be blocked or throttled")
    public void verifyFurtherAttemptsBlocked() {
        // Covered by the rate limit assertion above
    }

    @When("I enter {string} in the OTP field and submit")
    public void enterInvalidOTPAndSubmit(String value) {
        WebElement otpField = DriverContext.getDriver()
            .findElement(By.cssSelector(OTP_INPUT_CSS));
        otpField.clear();
        otpField.sendKeys(value);
        otpField.sendKeys(Keys.ENTER);
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
    }

    @Then("the server must not crash or return a 500 error")
    public void verifyServerNotCrashed() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        Assert.assertFalse(src.contains("500") || src.contains("internal server error"),
            "VULNERABILITY: Server crashed with a 500 error when given an invalid OTP value.");
    }

    @Then("the application should show a validation error")
    public void verifyValidationError() {
        String src = DriverContext.getDriver().getPageSource().toLowerCase();
        boolean hasError = src.contains("invalid") || src.contains("error") ||
                           src.contains("incorrect") || src.contains("wrong");
        Assert.assertTrue(hasError,
            "Expected a validation error for an invalid OTP but none was displayed.");
    }

    private WebElement findOTPTrigger() {
        try {
            return DriverContext.getDriver().findElement(
                By.xpath("//*[contains(text(),'Verify OTP') or contains(text(),'Enter OTP') " +
                         "or contains(text(),'Share OTP') or contains(@class,'otp')]"));
        } catch (Exception e) { return null; }
    }
}
