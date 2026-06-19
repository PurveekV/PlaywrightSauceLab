package com.saucedemo.listeners;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import com.saucedemo.reporting.ExtentReportManager;
import com.saucedemo.tests.BaseTest;
import com.saucedemo.utils.ArtifactPaths;
import io.qameta.allure.Allure;
import org.testng.*;
import java.io.*;
import java.nio.file.*;
import java.time.*;

public final class TestListener implements ITestListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        // Initialize your Extent Reports when the suite starts
        ExtentReportManager.start(suite.getName());
    }


    @Override
    public void onTestStart(ITestResult result) {
        // Create a new test node in Extent Reports before each test runs
        ExtentReportManager.create();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentReportManager.current().pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Object instance = result.getInstance();
        if (!(instance instanceof BaseTest test) || test.getManager() == null) return;

        try {
            String stamp = LocalDateTime.now().toString().replace(':', '-');
            Page page = test.getManager().page();

            // 1. Capture the screenshot directly as a byte array
            byte[] screenshotBytes = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));

            // 2. Save it to disk for file paths if you still want the hard copies
            Path screenshotPath = ArtifactPaths.screenshots().resolve(result.getName() + "-" + stamp + ".png");
            Files.write(screenshotPath, screenshotBytes);

            // 3. Log Failure and add Base64 screenshot to Extent Reports
            String base64Image = java.util.Base64.getEncoder().encodeToString(screenshotBytes);
            ExtentReportManager.current().fail(result.getThrowable());

            // FIX: Use addScreenCaptureFromBase64String instead of FromPath
            ExtentReportManager.current().addScreenCaptureFromBase64String(base64Image, "Failure screenshot");

            // 4. Attach to Allure using the existing byte array
            try (InputStream in = new ByteArrayInputStream(screenshotBytes)) {
                Allure.addAttachment("Failure screenshot", "image/png", in, ".png");
            }

            // 5. Save Playwright Trace
            Path trace = ArtifactPaths.traces().resolve(result.getName() + "-" + stamp + ".zip");
            test.getManager().context().tracing().stop(new Tracing.StopOptions().setPath(trace));

        } catch (Exception e) {
            ExtentReportManager.current().warning("Evidence capture failed: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentReportManager.create();
        ExtentReportManager.current().skip("Test skipped: " + result.getThrowable());
    }

    @Override
    public void onFinish(ISuite suite) {
        // Flush and close the Extent Reports when the suite completes
        ExtentReportManager.flush();
    }


    }
