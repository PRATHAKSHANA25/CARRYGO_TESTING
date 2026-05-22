@security @high
Feature: TC-007 Stored XSS in Delivery Free-Text Fields
  As a security tester
  I want to verify that delivery form fields sanitize user input
  So that injected scripts are never stored and executed in other users' browsers

  Background:
    Given I am logged in as a sender

  @xss
  Scenario Outline: XSS payload in specialInstructions must be escaped before storage
    When I fill the Send Parcel form with "<xss_payload>" in the specialInstructions field
    And I submit the booking
    Then no alert dialog should appear immediately
    And when I navigate to My Deliveries the raw script tag must not appear in the DOM

    Examples:
      | xss_payload                                    |
      | <script>alert('XSS')</script>                  |
      | <img src=x onerror=alert(document.cookie)>     |
      | <svg/onload=alert(1)>                          |
      | <iframe src='javascript:alert(1)'>             |

  @xss
  Scenario Outline: XSS payload in receiverName must be escaped before storage
    When I fill the Send Parcel form with "<xss_payload>" in the receiverName field
    And I submit the booking
    Then no alert dialog should appear immediately
    And when I navigate to My Deliveries the raw script tag must not appear in the DOM

    Examples:
      | xss_payload                                    |
      | <script>alert(1)</script>                      |
      | "><img src=x onerror=alert(1)>                 |

  @ssti
  Scenario: Server-Side Template Injection probe must not be evaluated
    When I fill the Send Parcel form with "{{7*7}}" in the specialInstructions field
    And I submit the booking
    And I navigate to My Deliveries
    Then the text "49" must not appear as the evaluated result of "{{7*7}}"
