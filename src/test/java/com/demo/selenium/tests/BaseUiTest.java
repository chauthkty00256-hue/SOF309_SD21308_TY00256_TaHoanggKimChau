package com.demo.selenium.tests;

import com.demo.AppServer;
import com.demo.selenium.listeners.SeleniumReportExtension;
import com.demo.selenium.utils.DriverManager;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URI;
import java.time.Duration;

@ExtendWith(SeleniumReportExtension.class)
public abstract class BaseUiTest {

    private static final Object SERVER_LOCK = new Object();
    private static volatile String resolvedBaseUrl;
    private static Tomcat embeddedTomcat;

    protected WebDriver driver;

    @BeforeAll
    static void ensureServerReady() throws Exception {
        synchronized (SERVER_LOCK) {
            if (resolvedBaseUrl != null && isLoginEndpointHealthy(resolvedBaseUrl)) {
                return;
            }

            String configuredUrl = System.getProperty("baseUrl");
            if (configuredUrl != null && !configuredUrl.isBlank()) {
                String cleanUrl = configuredUrl.endsWith("/")
                        ? configuredUrl.substring(0, configuredUrl.length() - 1)
                        : configuredUrl;
                if (isLoginEndpointHealthy(cleanUrl)) {
                    resolvedBaseUrl = cleanUrl;
                    return;
                }
            }

            // Port-Safe: Tái sử dụng server sẵn có trên 8080 nếu trả về HTTP 200
            String defaultUrl = "http://localhost:8080";
            if (isLoginEndpointHealthy(defaultUrl)) {
                resolvedBaseUrl = defaultUrl;
                return;
            }

            // Nếu 8080 trống thì khởi động trên 8080, ngược lại chọn cổng trống ngẫu nhiên để tránh BindException
            int port = isPortAvailable(8080) ? 8080 : findFreePort();
            embeddedTomcat = AppServer.createAndStart(port);
            String candidateUrl = "http://localhost:" + port;

            new FluentWait<>(candidateUrl)
                    .withTimeout(Duration.ofSeconds(20))
                    .pollingEvery(Duration.ofMillis(250))
                    .until(BaseUiTest::isLoginEndpointHealthy);

            resolvedBaseUrl = candidateUrl;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (embeddedTomcat != null) {
                    try {
                        embeddedTomcat.stop();
                        embeddedTomcat.destroy();
                    } catch (Exception ignored) {
                    }
                }
            }));
        }
    }

    @BeforeEach
    void setUpBrowser() {
        driver = DriverManager.initDriver();
    }

    @AfterEach
    void tearDownBrowser() {
        DriverManager.quitDriver();
    }

    protected String baseUrl() {
        return resolvedBaseUrl;
    }

    private static boolean isLoginEndpointHealthy(String baseUrl) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(baseUrl + "/login")
                    .toURL()
                    .openConnection(Proxy.NO_PROXY);
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            int status = conn.getResponseCode();
            conn.disconnect();
            return status == 200;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean isPortAvailable(int port) {
        try (ServerSocket socket = new ServerSocket(port)) {
            socket.setReuseAddress(true);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            socket.setReuseAddress(true);
            return socket.getLocalPort();
        }
    }
}
