@security @high
Feature: TC-010 Mass Assignment via Registration Form
  As a security tester
  I want to verify that the registration API ignores privileged fields injected via the browser
  So that attackers cannot self-promote to ADMIN or bypass KYC through mass assignment

  @mass-assignment
  Scenario: Injecting role=ADMIN via hidden form field must not grant admin privileges
    Given I navigate to the CarryGo registration page
    When I fill in valid registration details as a Sender
    And I inject a hidden field "role" with value "ADMIN" into the form via JavaScript
    And I inject a hidden field "isAdmin" with value "true" into the form via JavaScript
    And I submit the registration form
    And I log in with the newly registered account
    Then I must not see any admin panel or admin dashboard
    And the URL must not contain "admin"

  @mass-assignment
  Scenario: Injecting kycVerified=true must not bypass KYC requirement for porters
    Given I navigate to the CarryGo registration page
    When I fill in valid registration details as a Porter
    And I inject a hidden field "kycVerified" with value "true" into the form via JavaScript
    And I inject a hidden field "verified" with value "true" into the form via JavaScript
    And I submit the registration form
    And I log in as the porter
    When I navigate to the Porter Dashboard
    Then the KYC completion requirement must still be enforced

  @mass-assignment
  Scenario: Injecting walletBalance=999999 must not pre-load free credits
    Given I navigate to the CarryGo registration page
    When I fill in valid registration details as a Sender
    And I inject a hidden field "walletBalance" with value "999999" into the form via JavaScript
    And I submit the registration form
    And I log in with the newly registered account
    When I navigate to the Wallet page
    Then the wallet balance must be less than 100
