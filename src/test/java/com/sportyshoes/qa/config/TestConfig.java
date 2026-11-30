package com.sportyshoes.qa.config;

public final class TestConfig {
    private TestConfig() {}
    public static String baseUrl() { return trim(System.getProperty("baseUrl", "http://localhost:8080")); }
    public static String apiBaseUrl() { return trim(System.getProperty("apiBaseUrl", baseUrl())); }
    public static boolean headless() { return Boolean.parseBoolean(System.getProperty("headless", "true")); }
    public static String browser() { return System.getProperty("browser", "chrome").toLowerCase(); }
    public static String username() { return System.getProperty("test.username", "qa.user@example.test"); }
    public static String password() { return System.getProperty("test.password", "ChangeMe-For-Test-Only"); }
    private static String trim(String value) { return value.replaceAll("/+$", ""); }
}
