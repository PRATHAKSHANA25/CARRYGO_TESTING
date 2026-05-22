@security @high
Feature: TC-008 Porter Business Logic - Multiple Active Deliveries
  As a security tester
  I want to verify that a porter cannot accept more than one active delivery
  So that the business rule "one active delivery per porter" is enforced server-side

  Background:
    Given I am logged in as a porter
    And I navigate to the Porter Dashboard

  @business-logic
  Scenario: Porter must be blocked from accepting a second delivery while one is active
    Given there are at least 2 pending delivery requests visible
    When I accept the first pending delivery request
    And I immediately attempt to accept a second pending delivery request
    Then the application must display an error or block the second acceptance
    And only one delivery should be in active status for this porter

  @business-logic @race-condition
  Scenario: Concurrent race condition must not allow accepting two deliveries simultaneously
    Given there are at least 2 pending delivery requests visible
    When two browser sessions simultaneously attempt to accept different deliveries as the same porter
    Then at most one acceptance should succeed
    And the second concurrent accept request should be rejected
