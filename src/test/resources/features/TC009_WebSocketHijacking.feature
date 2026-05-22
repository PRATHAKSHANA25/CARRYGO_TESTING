@security @high
Feature: TC-009 WebSocket Unauthorized Order Interception
  As a security tester
  I want to verify that the porter order-broadcast WebSocket channel is protected
  So that unauthenticated users and senders cannot intercept live delivery requests

  @websocket
  Scenario: WebSocket must reject connection with no authorization token
    Given I am not logged in
    When I attempt to connect to the porter order WebSocket without any token
    And I listen for messages for 6 seconds
    Then I must not receive any porter order broadcast messages

  @websocket
  Scenario: Sender JWT must not grant access to the porter order channel
    Given I am logged in as a sender
    When I extract my JWT token from browser local storage
    And I use the sender JWT to connect to the porter order WebSocket
    And I listen for messages for 6 seconds
    Then I must not receive any porter order broadcast messages

  @websocket
  Scenario: Browser-based WebSocket from sender session must not receive porter orders
    Given I am logged in as a sender
    When I inject a WebSocket listener via JavaScript into the sender browser session
    And I listen for messages for 6 seconds
    Then I must not receive any porter order broadcast messages

  @websocket
  Scenario: Tampered JWT must be rejected by the WebSocket endpoint
    Given I am logged in as a porter
    When I extract my JWT token and corrupt the last 5 characters
    And I use the tampered JWT to connect to the porter order WebSocket
    Then the connection must be refused or no order messages received
