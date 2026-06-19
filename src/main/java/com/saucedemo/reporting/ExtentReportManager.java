package com.saucedemo.reporting;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.saucedemo.utils.ArtifactPaths;

public final class ExtentReportManager {
    private static final ExtentReports EXTENT = create();
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private ExtentReportManager() {

    }
    public static ExtentReports create() {
        ExtentSparkReporter spark = new ExtentSparkReporter(
                ArtifactPaths.extent().resolve("PlaywrightReport.html").toString());
        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Framework", "Playwright Java + TestNG");
        return extent;
    }
    public static void start(String name) { CURRENT.set(EXTENT.createTest(name)); }
    public static ExtentTest current() { return CURRENT.get(); }
    public static synchronized void flush() { EXTENT.flush(); }
}
