package com.saucedemo.tests;

import com.saucedemo.config.*;
import com.saucedemo.core.PlaywrightManager;
import com.saucedemo.reporting.ExtentReportManager;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import com.microsoft.playwright.Page;
import lombok.Getter;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.ByteArrayInputStream;

public abstract class BaseTest {
    protected FrameworkConfig config;
    @Getter
    protected PlaywrightManager manager;

    @BeforeMethod(alwaysRun = true)
    public void setUp(java.lang.reflect.Method method) {
        config = ConfigLoader.load();
        ExtentReportManager.start(method.getName());
        manager = new PlaywrightManager(config);
        manager.start();
    }

    @AfterMethod(alwaysRun = true, description = "Teardown and test cleanup")
    public void tearDown(ITestResult result) {
        if (manager != null && manager.page() != null) {
            java.nio.file.Path videoPath = null;

            // 1. If video recording is enabled, safely grab the path while the page is alive
            if (manager.page().video() != null) {
                videoPath = manager.page().video().path();
            }

            // 2. Execute screenshots and text logs while browser context is active
            Allure.step("Executing post-test cleanup & reporting data", () -> {
                captureScreenshot();
                Allure.addAttachment("Final URL", "text/plain", manager.page().url());
            });

            // 3. Stop manager (This finalizes and unlocks the video file on your disk!)
            manager.stop();

            // 4. Now that the file is unlocked, safely attach it to Allure
            if (videoPath != null && java.nio.file.Files.exists(videoPath)) {
                try (java.io.InputStream videoStream = java.nio.file.Files.newInputStream(videoPath)) {
                    Allure.addAttachment("Execution Video", "video/webm", videoStream, ".webm");
                } catch (Exception e) {
                    System.out.println("Failed to attach video to Allure: " + e.getMessage());
                }
            }
        }

        ExtentReportManager.flush();
    }

    // Helper method decorated with @Step so it renders as a distinct sub-step in Allure
    @Step("Capturing failure screenshot from Playwright")
    private void captureScreenshot() {
        try {
            byte[] screenshot = manager.page().screenshot(
                    new Page.ScreenshotOptions().setFullPage(true)
            );
            Allure.addAttachment("Failed Test Screenshot", new ByteArrayInputStream(screenshot));
        } catch (Exception e) {
            Allure.addAttachment("Screenshot Error Trace", "text/plain", e.getMessage());
        }
    }
}