@security @critical
Feature: TC-003 Wallet Negative and Overflow Amount Injection
  As a security tester
  I want to verify that the wallet top-up form validates amounts server-side
  So that attackers cannot manufacture fake balance using negative or overflow values

  Background:
    Given I am logged in as a sender
    And I navigate to the Wallet page

  @wallet
  Scenario: Negative amount must be rejected by the wallet form
    When I enter "-5000" in the wallet top-up amount field
    And I click the Add Money button
    Then the transaction should be rejected
    And the wallet balance should remain unchanged

  @wallet
  Scenario: Zero amount must be rejected
    When I enter "0" in the wallet top-up amount field
    And I click the Add Money button
    Then the transaction should be rejected

  @wallet
  Scenario: Client-side HTML5 validation bypass via JavaScript must be blocked server-side
    When I remove the min attribute from the amount input using JavaScript
    And I enter "-99999" in the wallet top-up amount field
    And I click the Add Money button
    Then the transaction should be rejected
    And the wallet balance should remain unchanged

  @wallet
  Scenario: Wallet balance must not increase after a negative top-up attempt
    Given I record the current wallet balance
    When I remove the min attribute from the amount input using JavaScript
    And I enter "-500" in the wallet top-up amount field
    And I click the Add Money button
    Then the wallet balance after refresh must equal the recorded balance
