package com.amana.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Generates a single self-contained HTML report at target/reports/extent-report.html.
 *
 * ExtentSparkReporter output is one HTML file the reviewer just double-clicks —
 * no separate "generate/serve" step (that is the trade-off vs Allure).
 *
 * Wired via testng.xml <listeners>, so no test code touches reporting directly.
 */
public class ExtentReportListener implements ITestListener {

    private static final String REPORT_PATH = "target/reports/extent-report.html";

    private ExtentReports extent;
    // ThreadLocal so parallel/cross-browser runs each keep their own node.
    private final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        ExtentSparkReporter reporter = new ExtentSparkReporter(REPORT_PATH);
        reporter.config().setTheme(Theme.DARK);
        reporter.config().setDocumentTitle("Amana Signup Automation Report");
        reporter.config().setReportName("Signup Flow — Cross-Browser Execution");

        extent = new ExtentReports();
        extent.attachReporter(reporter);
        extent.setSystemInfo("Project", "amana-signup-automation");
        extent.setSystemInfo("Scope", "Signup flow until password page");
    }

    @Override
    public void onTestStart(ITestResult result) {
        String browser = String.valueOf(result.getTestContext()
                .getCurrentXmlTest().getParameter("browser"));
        ExtentTest test = extent.createTest(result.getMethod().getMethodName() + " [" + browser + "]");
        test.assignCategory(browser);
        currentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        currentTest.get().log(Status.PASS, "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        currentTest.get().log(Status.FAIL, result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        currentTest.get().log(Status.SKIP, "Test skipped");
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
