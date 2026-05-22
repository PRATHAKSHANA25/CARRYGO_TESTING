@security @critical
Feature: TC-002 Insecure Direct Object Reference on Deliveries
  As a security tester
  I want to verify that delivery details are protected by ownership checks
  So that one sender cannot access another sender's delivery records or OTP

  Background:
    Given I am logged in as a sender

  @idor
  Scenario: Unauthenticated user must not access delivery details
    Given I am not logged in
    When I navigate directly to a delivery detail URL with ID "1"
    Then I should be redirected to the login page

  @idor
  Scenario: Sender must not access delivery belonging to another user by ID manipulation
    Given I am on the My Deliveries page
    When I probe delivery detail URLs with IDs ranging from 1 to 20
    Then no delivery details belonging to other users should be visible

  @idor
  Scenario: OTP must never be rendered in plain text on the deliveries page
    When I navigate to the My Deliveries page
    Then no OTP values should be visible in the page source

  @idor
  Scenario: Manipulating delivery ID in the URL must redirect to an error page
    When I navigate directly to a delivery detail URL with ID "999999"
    Then I should see a not-found or access-denied message
