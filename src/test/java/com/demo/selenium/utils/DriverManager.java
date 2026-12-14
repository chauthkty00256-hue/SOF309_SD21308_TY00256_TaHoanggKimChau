package com.demo.selenium.utils;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static WebDriver initDriver() {
        if (DRIVER.get() != null) {
            return DRIVER.get();
        }

        String browser = System.getProperty("browser", "chrome").trim().toLowerCase();
        boolean ciEnv = "true".equalsIgnoreCase(System.getenv("CI"));
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", String.valueOf(ciEnv)));

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);

        WebDriver webDriver;
        if ("edge".equals(browser)) {
            configureCachedEdgeDriverIfNeeded();
            EdgeOptions options = new EdgeOptions();
            options.setExperimentalOption("prefs", prefs);
            options.addArguments("--window-size=1440,900");
            options.addArguments("--disable-save-password-bubble");
            options.addArguments("--disable-notifications");
            if (headless) {
                options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
            }
            webDriver = new EdgeDriver(options);
        } else {
            ChromeOptions options = new ChromeOptions();
            options.setExperimentalOption("prefs", prefs);
            options.addArguments("--window-size=1440,900");
            options.addArguments("--disable-save-password-bubble");
            options.addArguments("--disable-notifications");
            if (headless) {
                options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
            }
            webDriver = new ChromeDriver(options);
        }

        webDriver.manage().timeouts().implicitlyWait(Duration.ZERO);
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        if (!headless) {
            webDriver.manage().window().setSize(new Dimension(1440, 900));
        }

        DRIVER.set(webDriver);
        return webDriver;
    }

    public static void quitDriver() {
        WebDriver webDriver = DRIVER.get();
        if (webDriver != null) {
            try {
                webDriver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    private static void configureCachedEdgeDriverIfNeeded() {
        String configured = System.getProperty("webdriver.edge.driver");
        if (configured != null && !configured.isBlank() && Files.exists(Paths.get(configured))) {
            return;
        }
        String userHome = System.getProperty("user.home");
        if (userHome == null || userHome.isBlank()) {
            return;
        }
        Path cacheRoot = Paths.get(userHome, ".cache", "selenium", "msedgedriver");
        if (!Files.isDirectory(cacheRoot)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(cacheRoot, 4)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equalsIgnoreCase("msedgedriver.exe"))
                    .max(Comparator.comparing(Path::toString))
                    .ifPresent(p -> System.setProperty("webdriver.edge.driver", p.toAbsolutePath().toString()));
        } catch (IOException ignored) {
        }
    }
}
