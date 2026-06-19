package com.saucedemo.tests;
import com.microsoft.playwright.Page;
import com.saucedemo.listeners.TestListener;
import com.saucedemo.pages.*;
import com.saucedemo.reporting.ExtentReportManager;
import com.saucedemo.utils.ArtifactPaths;
import io.qameta.allure.*;
import org.testng.annotations.*;
import org.testng.annotations.Listeners;


import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
@Listeners(TestListener.class)

@Epic("SauceDemo")
@Feature("Authentication")

public final class InvalidLoginTest extends BaseTest {
    @Test(description = "A invalid user can not log in")
    @Story("Invalid login")

    public void invalidUserCannotLogin(){

        LoginPage loginPage = new LoginPage(manager.page());

        InventoryPage inventoryPage = new InventoryPage(manager.page());

        loginPage.open(config.baseUrl());
        loginPage.login(config.invalidUsername(),config.password());
        System.out.println(config.invalidUsername() + " " + config.password());

        // 1. Assert the URL didn't change (Stays on the login/base page)
        com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(manager.page()).hasURL(config.baseUrl());

        // 2. Assert the error message is visible and contains the right text
        com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(manager.page().locator("[data-test='error']"))
                .containsText("Epic sadface: Username and password do not match any user in this service");

        // 3. Assert the dashboard title is completely hidden/absent
        com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(manager.page().locator(".title")).isHidden();;

        captureInlineSuccessScreenshot();

    }

    @Step("Capturing successful negative validation screen state")
    private void captureInlineSuccessScreenshot() {
        try {
            // 1. Capture the screenshot bytes
            byte[] screenshotBytes = manager.page().screenshot(
                    new Page.ScreenshotOptions().setFullPage(true)
            );

            // 2. Save file copy to disk (generating a clean local name)
            String stamp = java.time.LocalDateTime.now().toString().replace(':', '-');
            java.nio.file.Path screenshotPath = com.saucedemo.utils.ArtifactPaths.screenshots()
                    .resolve("InvalidLoginSuccess-" + stamp + ".png");
            java.nio.file.Files.write(screenshotPath, screenshotBytes);

            // 3. Convert to Base64 for Extent Reports
            String base64Image = java.util.Base64.getEncoder().encodeToString(screenshotBytes);

            // Log to Extent as PASS/INFO because the negative test successfully blocked the user!
            ExtentReportManager.current().pass("Negative login validation passed cleanly.");
            ExtentReportManager.current().addScreenCaptureFromBase64String(base64Image, "Successful Negative Login State");

            // 4. Attach to Allure Report
            io.qameta.allure.Allure.addAttachment("Successful Negative Login State",
                    new java.io.ByteArrayInputStream(screenshotBytes));

        } catch (Exception e) {
            ExtentReportManager.current().warning("Inline success evidence capture failed: " + e.getMessage());
        }
    }
}