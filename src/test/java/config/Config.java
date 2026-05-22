package config;

public class Config {

    public static final String BASE_URL =
        "https://carrygo-git-finalf-919e18-kovelahemakoushikeswarreddys-projects.vercel.app";

    // Update this to the Spring Boot backend host if it differs from the frontend
    public static final String API_BASE   = BASE_URL + "/api";
    public static final String WS_URL     = "wss://carrygo-git-finalf-919e18-kovelahemakoushikeswarreddys-projects.vercel.app/ws/orders";

    // Angular routes
    public static final String LOGIN_URL    = BASE_URL + "/login";
    public static final String REGISTER_URL = BASE_URL + "/register";
    public static final String HOME_URL     = BASE_URL + "/home";
    public static final String WALLET_URL   = BASE_URL + "/wallet";
    public static final String DELIVERIES_URL = BASE_URL + "/my-deliveries";
    public static final String SEND_PARCEL_URL = BASE_URL + "/send-parcel";
    public static final String PORTER_DASHBOARD_URL = BASE_URL + "/porter/dashboard";
    public static final String PORTER_KYC_URL       = BASE_URL + "/porter/kyc";
    public static final String PORTER_WALLET_URL    = BASE_URL + "/porter/wallet";
    public static final String INTERCITY_URL        = BASE_URL + "/intercity";

    // Test accounts — register these manually before running the suite
    public static final String SENDER_EMAIL  = "akshaya@gmail.com";
    public static final String SENDER_PASS   = "@abc123A";
    public static final String PORTER_EMAIL  = "rithu@gmail.com";
    public static final String PORTER_PASS   = "@Rithu123";

    public static final int    IMPLICIT_WAIT  = 10;   // seconds
    public static final int    EXPLICIT_WAIT  = 15;   // seconds
    public static final int    PAGE_LOAD_WAIT = 30;   // seconds
    public static final String REPORT_PATH    = "reports/SecurityTestReport.html";
}
