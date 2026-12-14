package com.demo.selenium.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.demo.selenium.utils.DriverManager;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;

public class SeleniumReportExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback, AfterAllCallback {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            try {
                Files.createDirectories(Paths.get("reports"));
                Files.createDirectories(Paths.get("screenshots"));
            } catch (Exception ignored) {
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/extent-selenium-report.html");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setEncoding("UTF-8");
            spark.config().setDocumentTitle("Cinema Ticket Mini - Selenium POM Report");
            spark.config().setReportName("Selenium 4 UI E2E Test Results");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Cinema Ticket Mini (SOF309)");
            extent.setSystemInfo("Layer", "UI E2E Automation (Selenium 4 POM)");
            extent.setSystemInfo("Browser", System.getProperty("browser", "chrome"));
            extent.setSystemInfo("Headless", System.getProperty("headless", String.valueOf("true".equalsIgnoreCase(System.getenv("CI")))));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (extent != null) {
                    extent.flush();
                }
            }));
        }
        return extent;
    }

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        String className = context.getRequiredTestClass().getSimpleName();
        ExtentTest test = getExtent().createTest(context.getDisplayName());
        test.assignCategory(className);
        CURRENT_TEST.set(test);
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        ExtentTest test = CURRENT_TEST.get();
        Optional<Throwable> failure = context.getExecutionException();
        String prefix = failure.isPresent() ? "FAILED" : "PASS";
        String className = context.getRequiredTestClass().getSimpleName();
        String methodName = context.getRequiredTestMethod().getName();

        String base64 = captureScreenshot(prefix, className, methodName);
        if (test != null) {
            if (failure.isPresent()) {
                if (base64 != null) {
                    test.log(Status.FAIL, failure.get(),
                            MediaEntityBuilder.createScreenCaptureFromBase64String(base64, prefix + "_" + methodName).build());
                } else {
                    test.log(Status.FAIL, failure.get());
                }
            } else {
                if (base64 != null) {
                    test.log(Status.PASS, "Test passed cleanly",
                            MediaEntityBuilder.createScreenCaptureFromBase64String(base64, prefix + "_" + methodName).build());
                } else {
                    test.log(Status.PASS, "Test passed cleanly");
                }
            }
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void afterAll(ExtensionContext context) {
        if (extent != null) {
            extent.flush();
        }
    }

    private String captureScreenshot(String prefix, String className, String methodName) {
        WebDriver driver = DriverManager.getDriver();
        if (!(driver instanceof TakesScreenshot takesScreenshot)) {
            return null;
        }
        try {
            String base64 = takesScreenshot.getScreenshotAs(OutputType.BASE64);
            byte[] pngBytes = Base64.getDecoder().decode(base64);
            String fileName = String.format("%s_%s_%s_%s.png",
                    prefix, className, methodName, LocalDateTime.now().format(TS_FMT));
            Path dest = Paths.get("screenshots", fileName);
            Files.createDirectories(dest.getParent());
            Files.write(dest, pngBytes);
            return base64;
        } catch (Exception ignored) {
            return null;
        }
    }
}
