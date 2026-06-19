package com.saucedemo.config;

public record FrameworkConfig(
        String baseUrl,
        String browser,
        boolean headless,
        int slowMoMilliseconds,
        int actionTimeoutMilliseconds,
        int navigationTimeoutMilliseconds,
        String username,
        String password,
        String invalidUsername,
        String reportType,
        boolean captureScreenshotOnFailure,
        boolean captureTraceOnFailure,
        boolean recordVideo,
        String firstName,
        String lastName,
        String postcode) { }


