package com.saucedemo.core;
import com.microsoft.playwright.*;
import com.saucedemo.config.FrameworkConfig;
import com.saucedemo.utils.ArtifactPaths;


public final class PlaywrightManager{

    private final FrameworkConfig config;
    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    public PlaywrightManager(FrameworkConfig config) {
        this.config = config;
    }

    public void start() {
        playwright = Playwright.create();
        BrowserType.LaunchOptions launch = new BrowserType.LaunchOptions()
                .setHeadless(config.headless())
                .setSlowMo(config.slowMoMilliseconds());
        browser = switch (config.browser().toLowerCase()) {
            case "firefox" -> playwright.firefox().launch(launch);
            case "webkit" -> playwright.webkit().launch(launch);
            default -> playwright.chromium().launch(launch);
        };

        Browser.NewContextOptions options = new Browser.NewContextOptions()
                .setBaseURL(config.baseUrl());
        if (config.recordVideo()) {
            options.setRecordVideoDir(ArtifactPaths.videos()).setRecordVideoSize(1280,720);
        }
        context = browser.newContext(options);
        context.setDefaultTimeout(config.actionTimeoutMilliseconds());
        context.setDefaultNavigationTimeout(config.navigationTimeoutMilliseconds());
        if (config.captureTraceOnFailure()) {
            context.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true).setSnapshots(true).setSources(true));
        }
        page = context.newPage();
    }
    public Page page() { return page; }
    public BrowserContext context() { return context; }
    public void stop() {
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}
