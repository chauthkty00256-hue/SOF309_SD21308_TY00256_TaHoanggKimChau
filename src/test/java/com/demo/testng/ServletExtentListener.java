package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

public class ServletExtentListener implements ITestListener, ISuiteListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            try {
                Path reportDir = Paths.get("reports");
                Files.createDirectories(reportDir);
            } catch (Exception ignored) {
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/extent-testng-report.html");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setEncoding("UTF-8");
            spark.config().setDocumentTitle("Cinema Ticket Mini - TestNG Servlet Report");
            spark.config().setReportName("TestNG + Mockito Servlet Test Results");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Cinema Ticket Mini (SOF309)");
            extent.setSystemInfo("Layer", "Servlet Mock (TestNG + Mockito)");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
        return extent;
    }

    @Override
    public void onStart(ISuite suite) {
        getExtent();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String desc = result.getMethod().getDescription();
        String name = (desc != null && !desc.isBlank())
                ? desc
                : result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        ExtentTest test = getExtent().createTest(name);
        String[] groups = result.getMethod().getGroups();
        if (groups != null && groups.length > 0) {
            test.assignCategory(groups);
        }
        test.info("Class: " + result.getTestClass().getName() + " | Groups: " + Arrays.toString(groups));
        CURRENT_TEST.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.PASS, "Test passed cleanly");
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.FAIL, result.getThrowable());
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.log(Status.SKIP, result.getThrowable());
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void onFinish(ISuite suite) {
        if (extent != null) {
            extent.flush();
        }
    }
}
