@security @high
Feature: TC-005 Unauthorized Role Access - Sender Accessing Porter Routes
  As a security tester
  I want to verify that Angular route guards and backend APIs enforce role-based access
  So that a sender cannot access porter-only pages or perform porter actions

  @role-access
  Scenario Outline: Sender must be denied access to porter-only routes
    Given I am logged in as a sender
    When I navigate directly to the porter route "<route_url>"
    Then I should be redirected away from the porter area
    And no porter-specific content should be visible

    Examples:
      | route_url                                    |
      | /porter/dashboard                            |
      | /porter/kyc                                  |
      | /porter/wallet                               |
      | /porter/deliveries                           |
      | /porter/order-requests                       |
      | /porter/profile                              |

  @role-access
  Scenario: Unauthenticated user must not access porter dashboard
    Given I am not logged in
    When I navigate directly to the porter route "/porter/dashboard"
    Then I should be redirected to the login page

  @role-access
  Scenario: Porter must not be able to access the sender booking form
    Given I am logged in as a porter
    When I navigate directly to the Send Parcel page
    Then the booking form for senders should not be visible
