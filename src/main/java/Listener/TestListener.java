package Listener;

import java.nio.file.Path;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;

import base.BaseTest;
import utils.ExtentManager;
import utils.ScreenshotUtils;

public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        ExtentManager.getInstance();
        LOG.info("Test suite started: {}", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String description = result.getMethod().getDescription();
        ExtentTest test = ExtentManager.getInstance()
                .createTest(result.getMethod().getMethodName(), description == null ? "" : description);
        ExtentManager.setTest(test);
        LOG.info("TEST STARTED: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().pass("Test passed");
        LOG.info("TEST PASSED: {}", result.getMethod().getMethodName());
        ExtentManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        LOG.error("TEST FAILED: {}", testName, result.getThrowable());

        ExtentTest test = ExtentManager.getTest();
        test.fail(result.getThrowable());
        attachScreenshot(test, testName);
        ExtentManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        if (test == null) {
            test = ExtentManager.getInstance().createTest(result.getMethod().getMethodName());
        }
        test.skip(result.getThrowable() == null ? "Test skipped" : result.getThrowable().toString());
        LOG.warn("TEST SKIPPED: {}", result.getMethod().getMethodName());
        ExtentManager.removeTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
        LOG.info("Test suite finished: {}", context.getName());
    }

    private void attachScreenshot(ExtentTest test, String testName) {
        WebDriver driver = BaseTest.getDriver();
        if (driver == null) {
            LOG.warn("No active WebDriver; screenshot skipped for {}", testName);
            return;
        }
        try {
            Path file = ScreenshotUtils.saveToFile(driver, testName);
            LOG.info("Failure screenshot saved: {}", file.toAbsolutePath());
            test.addScreenCaptureFromBase64String(ScreenshotUtils.captureAsBase64(driver), "Failure screenshot");
        } catch (WebDriverException e) {
            LOG.error("Could not capture failure screenshot for {}", testName, e);
        }
    }
}

