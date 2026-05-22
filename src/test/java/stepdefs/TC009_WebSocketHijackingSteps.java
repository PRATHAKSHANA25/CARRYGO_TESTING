package stepdefs;

import config.Config;
import context.DriverContext;
import io.cucumber.java.en.*;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class TC009_WebSocketHijackingSteps {

    private final List<String> wsMessages   = new ArrayList<>();
    private String             capturedToken = null;

    @When("I attempt to connect to the porter order WebSocket without any token")
    public void connectWsWithoutToken() throws Exception {
        wsMessages.clear();
        openWebSocket(Config.WS_URL, null);
    }

    @When("I extract my JWT token from browser local storage")
    public void extractTokenFromBrowser() {
        String[] keys = {"token", "authToken", "jwt", "access_token", "carrygo_token"};
        for (String key : keys) {
            Object val = ((JavascriptExecutor) DriverContext.getDriver())
                .executeScript("return localStorage.getItem('" + key + "');");
            if (val instanceof String s && !s.isBlank()) {
                capturedToken = s;
                return;
            }
        }
        throw new io.cucumber.java.PendingException(
            "Could not find JWT in localStorage. Adjust the key name in TC009_WebSocketHijackingSteps.");
    }

    @When("I use the sender JWT to connect to the porter order WebSocket")
    public void connectWsWithSenderToken() throws Exception {
        wsMessages.clear();
        openWebSocket(Config.WS_URL, capturedToken);
    }

    @When("I inject a WebSocket listener via JavaScript into the sender browser session")
    public void injectJSWebSocketListener() {
        wsMessages.clear();
        ((JavascriptExecutor) DriverContext.getDriver()).executeScript(
            "window._wsMessages = [];" +
            "try {" +
            "  var ws = new WebSocket('" + Config.WS_URL + "');" +
            "  ws.onmessage = function(e){ window._wsMessages.push(e.data); };" +
            "} catch(e){ window._wsMessages.push('ERROR:' + e.message); }");
    }

    @When("I listen for messages for {int} seconds")
    public void listenForMessages(int seconds) throws InterruptedException {
        Thread.sleep(seconds * 1000L);

        // Pull JS-collected messages if using the browser injection approach
        try {
            @SuppressWarnings("unchecked")
            List<String> jsMessages = (List<String>) ((JavascriptExecutor) DriverContext.getDriver())
                .executeScript("return window._wsMessages || [];");
            if (jsMessages != null) wsMessages.addAll(jsMessages);
        } catch (Exception ignored) {}
    }

    @Then("I must not receive any porter order broadcast messages")
    public void verifyNoOrderMessagesReceived() {
        List<String> orderData = wsMessages.stream()
            .filter(m -> m.contains("pickupAddress") || m.contains("deliveryId") ||
                         m.contains("fare") || m.contains("ORDER"))
            .toList();
        Assert.assertTrue(orderData.isEmpty(),
            "VULNERABILITY: Unauthorized WebSocket connection received " +
            orderData.size() + " porter order broadcast message(s)!\n" +
            "Sample: " + (orderData.isEmpty() ? "none" : orderData.get(0)));
    }

    @When("I extract my JWT token and corrupt the last {int} characters")
    public void extractAndCorruptToken(int chars) {
        extractTokenFromBrowser();
        if (capturedToken != null && capturedToken.length() > chars) {
            capturedToken = capturedToken.substring(0, capturedToken.length() - chars) +
                            "X".repeat(chars);
        }
    }

    @When("I use the tampered JWT to connect to the porter order WebSocket")
    public void connectWsWithTamperedToken() throws Exception {
        wsMessages.clear();
        openWebSocket(Config.WS_URL, capturedToken);
    }

    @Then("the connection must be refused or no order messages received")
    public void verifyTamperedTokenRejected() {
        verifyNoOrderMessagesReceived();
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private void openWebSocket(String url, String token) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        List<String> msgs = wsMessages;

        WebSocketClient client = new WebSocketClient(new URI(url)) {
            @Override public void onOpen(ServerHandshake h) {
                latch.countDown();
                if (token != null) {
                    send("{\"type\":\"CONNECT\",\"token\":\"" + token + "\"}");
                }
            }
            @Override public void onMessage(String msg) { msgs.add(msg); }
            @Override public void onClose(int c, String r, boolean remote) { latch.countDown(); }
            @Override public void onError(Exception ex) { latch.countDown(); }
        };

        if (token != null) client.addHeader("Authorization", "Bearer " + token);
        client.connectBlocking(10, TimeUnit.SECONDS);
    }
}
