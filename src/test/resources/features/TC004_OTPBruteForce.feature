@security @high
Feature: TC-004 OTP Brute Force with No Rate Limiting
  As a security tester
  I want to verify that the OTP verification endpoint enforces rate limiting
  So that an attacker cannot enumerate all possible OTP values to intercept a parcel

  Background:
    Given I am logged in as a sender
    And I navigate to the My Deliveries page

  @otp @brute-force
  Scenario: OTP field must lock or rate-limit after 20 consecutive wrong attempts
    Given there is an active delivery with an OTP dialog
    When I submit 20 consecutive wrong OTP values without any pause
    Then the application should enforce a rate limit or account lockout
    And further OTP submission attempts should be blocked or throttled

  @otp
  Scenario: OTP field must reject non-numeric input
    Given there is an active delivery with an OTP dialog
    When I enter "' OR 1=1--" in the OTP field and submit
    Then the server must not crash or return a 500 error

  @otp
  Scenario: OTP field must reject values with incorrect length
    Given there is an active delivery with an OTP dialog
    When I enter "999999999" in the OTP field and submit
    Then the application should show a validation error
