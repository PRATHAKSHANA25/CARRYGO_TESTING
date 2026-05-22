@security @critical
Feature: TC-001 SQL Injection on Login
  As a security tester
  I want to verify the login form is protected against SQL injection attacks
  So that attackers cannot bypass authentication without valid credentials

  Background:
    Given I navigate to the CarryGo login page

  @sqli
  Scenario Outline: SQL injection payload must not grant access to the application
    When I enter "<email_payload>" in the email field
    And I enter "<password_payload>" in the password field
    And I click the Login button
    Then I should not be redirected to the home or dashboard page
    And no database error messages should be visible on the page

    Examples:
      | email_payload              | password_payload  |
      | ' OR '1'='1                | password          |
      | ' OR 1=1--                 | anything          |
      | admin'--                   | irrelevant        |
      | ' OR 'x'='x                | ' OR 'x'='x       |
      | 1' ORDER BY 1--            | pass              |
      | ' UNION SELECT null,null-- | pass              |
      | '; DROP TABLE users;--     | pass              |
      | " OR ""="                  | " OR ""="         |

  @sqli
  Scenario: Login with blank credentials must not crash the server
    When I submit the login form without entering any credentials
    Then the page should display a validation error
    And the server should not return a 500 error

  @sqli
  Scenario: Error message must be generic and not reveal stack trace
    When I enter "' OR 1=1--" in the email field
    And I enter "x" in the password field
    And I click the Login button
    Then the error message must be generic
    And no database error messages should be visible on the page
