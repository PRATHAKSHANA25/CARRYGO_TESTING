@security @high
Feature: TC-006 Malicious File Upload in KYC Document Submission
  As a security tester
  I want to verify that the KYC upload endpoint validates file type and content
  So that attackers cannot upload webshells, XSS payloads, or oversized files

  Background:
    Given I am logged in as a porter
    And I navigate to the Porter KYC page

  @file-upload
  Scenario Outline: KYC upload must reject malicious or non-image files
    When I attempt to upload a file named "<filename>" with content "<description>"
    Then the upload should be rejected with an appropriate error
    And no success confirmation should be displayed

    Examples:
      | filename          | description                          |
      | shell.php         | PHP webshell disguised as image      |
      | xss.svg           | SVG file with embedded XSS script    |
      | evil.html         | HTML file with cookie-stealing script|
      | double.php.jpg    | Double extension bypass attempt      |
      | huge.jpg          | 10 MB oversized file                 |

  @file-upload
  Scenario: Uploaded PHP file must not be executed by the server
    When I attempt to upload a PHP webshell file to the KYC section
    Then the server must not execute the uploaded file
    And the response must not contain the string "PWNED"

  @file-upload
  Scenario: Empty file upload must be rejected gracefully
    When I attempt to upload an empty file to the KYC section
    Then the upload should be rejected with an appropriate error
