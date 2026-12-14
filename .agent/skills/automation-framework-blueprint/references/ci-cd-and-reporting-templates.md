# Mẫu Chuẩn CI/CD, DriverManager (Win11 Safe), Port-Safe Server & Báo Cáo

Tài liệu tham chiếu tái sử dụng cho mọi dự án Web/API Automation (đã kiểm chứng trên Windows 11 local lẫn GitHub Actions `ubuntu-latest`).

---

## 1. Mẫu `DriverManager` chống lỗi Windows 11 Smart App Control (`error=4551`)
- Mặc định dùng **Chrome** (chạy mượt trên Linux CI `ubuntu-latest`).
- Hỗ trợ **`-Dbrowser=edge`** cho máy Windows 11 bật Smart App Control (quét `msedgedriver.exe` đã ký số của Microsoft trong `%USERPROFILE%\.cache\selenium\msedgedriver\` khi chưa truyền `-Dwebdriver.edge.driver`).
- Đặt `implicitlyWait(Duration.ZERO)` (100% Explicit Wait), tắt Chrome/Edge Password Manager bubble.

```java
private static void configureCachedEdgeDriverIfNeeded() {
    String configured = System.getProperty("webdriver.edge.driver");
    if (configured != null && !configured.isBlank() && Files.exists(Paths.get(configured))) {
        return;
    }
    String userHome = System.getProperty("user.home");
    if (userHome == null || userHome.isBlank()) return;
    Path cacheRoot = Paths.get(userHome, ".cache", "selenium", "msedgedriver");
    if (!Files.isDirectory(cacheRoot)) return;
    try (Stream<Path> walk = Files.walk(cacheRoot, 4)) {
        walk.filter(Files::isRegularFile)
            .filter(p -> p.getFileName().toString().equalsIgnoreCase("msedgedriver.exe"))
            .max(Comparator.comparing(Path::toString))
            .ifPresent(p -> System.setProperty("webdriver.edge.driver", p.toAbsolutePath().toString()));
    } catch (IOException ignored) {}
}
```

---

## 2. Mẫu `BasePage.clickAndWaitForReload()` (Chống `StaleElementReferenceException`)
```java
protected void clickAndWaitForReload(By locator) {
    JavascriptExecutor js = (JavascriptExecutor) driver;
    js.executeScript("window.__navMarker = 1;");
    waitClickable(locator).click();
    wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
            "return window.__navMarker !== 1 && document.readyState === 'complete';")));
}
```

---

## 3. Mẫu Port-Safe Server Startup (`BaseUiTest` / `ServerHelper`)
Luôn kiểm tra `baseUrl` trước khi tự khởi động Embedded Server để không bị `BindException: Address already in use` khi chạy local đã bật app sẵn:

```java
protected static boolean isServerReachable(String baseUrl) {
    try {
        HttpURLConnection conn = (HttpURLConnection) URI.create(baseUrl).toURL().openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(1500);
        conn.setReadTimeout(1500);
        int code = conn.getResponseCode();
        return code >= 200 && code < 500;
    } catch (IOException e) {
        return false;
    }
}
// Trong @BeforeAll / @BeforeSuite:
// if (!isServerReachable(BASE_URL)) { startEmbeddedServer(); waitUntilReachableWithFluentWait(BASE_URL); startedBySuite = true; }
```

---

## 4. Mẫu Bộ Báo Cáo Tự Động (Không vỡ ảnh khi tải Artifact CI)
1. **Maven Surefire:** `target/surefire-reports/`
2. **TestNG HTML Report:** Bật `usedefaultlisteners=true` (hoặc cấu hình `<suiteXmlFiles>`) trong Surefire profile `-Ptestng` để luôn xuất `target/surefire-reports/emailable-report.html` và `index.html`.
3. **Extent Report HTML (`com.aventstack:extentreports`):** `reports/extent-testng-report.html` và `reports/extent-selenium-report.html`.
   - **Bắt buộc nhúng ảnh bằng Base64 hoặc đường dẫn tương đối (`../screenshots/...`)** — tuyệt đối KHÔNG ghi path tuyệt đối `/home/runner/...` hay `C:\...` để tránh vỡ ảnh khi mở trên máy khác:
   ```java
   String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
   test.info("Evidence", MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
   ```
4. **Excel Report (`.xlsx` thuần JDK):** `reports/TestNG_Results.xlsx` và `reports/Selenium_Results.xlsx` (2 sheet `Summary` & `Results`).
5. **Screenshots (`screenshots/`):** Lưu dạng `PASS_<Class>_<method>_<yyyyMMdd_HHmmss>.png` (bước/ca UI quan trọng) và `FAILED_<Class>_<method>_<yyyyMMdd_HHmmss>.png` (mọi ca fail). Trước khi chốt bàn giao, xóa ảnh debug cũ và chạy lại **1 lượt sạch**.

---

## 5. Mẫu GitHub Actions YAML Hoàn Chỉnh

### Mẫu A — Java Maven 3 Job (`.github/workflows/ci-tests.yml`)
*(Nếu dự án là bài kiểm thử độc lập có giữ ca `Fail` bắt bug DEV thật ở bộ full/UI, bật `continue-on-error: true` có chú thích rõ ở job tương ứng; mặc định cổng `smoke` bắt buộc xanh.)*

```yaml
name: CI Automated Tests

on:
  push:
    branches: [ main, master ]
  pull_request:
    branches: [ main, master ]
  workflow_dispatch:
    inputs:
      suite:
        description: 'Chọn bộ test chạy thủ công'
        required: true
        default: 'all'
        type: choice
        options: [ 'all', 'smoke', 'junit', 'testng', 'selenium' ]

jobs:
  smoke-tests:
    name: Job 1 - Smoke Gate (TestNG)
    if: ${{ github.event_name != 'workflow_dispatch' || github.event.inputs.suite == 'all' || github.event.inputs.suite == 'smoke' }}
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'
          cache: 'maven'
      - name: Run Smoke Tests
        run: mvn -B test -Ptestng -Dgroups=smoke
      - name: Upload Smoke Reports
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: smoke-testng-reports
          path: |
            target/surefire-reports/
            reports/
          retention-days: 14

  unit-and-servlet-full:
    name: Job 2 - Unit (JUnit 5) & Full Servlet (TestNG)
    needs: smoke-tests
    if: ${{ always() && (needs.smoke-tests.result == 'success' || needs.smoke-tests.result == 'skipped') && (github.event_name != 'workflow_dispatch' || github.event.inputs.suite == 'all' || github.event.inputs.suite == 'junit' || github.event.inputs.suite == 'testng') }}
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'
          cache: 'maven'
      - name: Run JUnit 5 Unit Tests
        if: ${{ github.event_name != 'workflow_dispatch' || github.event.inputs.suite == 'all' || github.event.inputs.suite == 'junit' }}
        run: |
          mvn -B test -Pjunit
          mkdir -p target/ci-reports/junit
          cp -r target/surefire-reports/* target/ci-reports/junit/ || true
      - name: Run Full TestNG Servlet Tests
        if: ${{ always() && (github.event_name != 'workflow_dispatch' || github.event.inputs.suite == 'all' || github.event.inputs.suite == 'testng') }}
        run: |
          mvn -B test -Ptestng
          mkdir -p target/ci-reports/testng
          cp -r target/surefire-reports/* target/ci-reports/testng/ || true
      - name: Upload Unit & TestNG Reports
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: unit-and-testng-reports
          path: |
            target/ci-reports/
            reports/
          retention-days: 14

  selenium-ui-tests:
    name: Job 3 - Selenium UI E2E (Chrome Headless)
    needs: smoke-tests
    if: ${{ always() && (needs.smoke-tests.result == 'success' || needs.smoke-tests.result == 'skipped') && (github.event_name != 'workflow_dispatch' || github.event.inputs.suite == 'all' || github.event.inputs.suite == 'selenium') }}
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'
          cache: 'maven'
      - name: Setup Chrome & ChromeDriver
        uses: browser-actions/setup-chrome@v1
        with:
          chrome-version: stable
          install-chromedriver: true
      - name: Start AppServer in background & wait HTTP 200 (bo qua buoc nay neu BaseUiTest tu bat server)
        run: |
          mvn -B test-compile
          nohup mvn -B exec:java > target/app-server.log 2>&1 &
          for i in $(seq 1 30); do
            if curl -fsS http://localhost:8080/ >/dev/null 2>&1; then echo "AppServer ready"; exit 0; fi
            sleep 1
          done
          echo "AppServer did not start cleanly — check target/app-server.log"; cat target/app-server.log || true; exit 1
      - name: Run Selenium UI Tests Headless
        run: mvn -B test -Pselenium -Dheadless=true
      - name: Upload Selenium Reports & Screenshots
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: selenium-ui-reports
          path: |
            target/surefire-reports/
            reports/
            screenshots/
          retention-days: 14
```

### Mẫu B — JS/TS (Vitest + Playwright) & Python (pytest + Playwright)

```yaml
# --- JS/TS (Playwright + Vitest) ---
jobs:
  unit-and-api:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with: { node-version: '20', cache: 'npm' }
      - run: npm ci && npm test
  ui-e2e:
    needs: unit-and-api
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with: { node-version: '20', cache: 'npm' }
      - run: npm ci && npx playwright install --with-deps chromium
      - run: npx playwright test
      - if: always()
        uses: actions/upload-artifact@v4
        with: { name: playwright-report, path: "playwright-report/\ntest-results/", retention-days: 14 }
```

```yaml
# --- Python (pytest + Playwright) ---
jobs:
  pytest-suite:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v5
        with: { python-version: '3.11', cache: 'pip' }
      - run: pip install -r requirements.txt && playwright install --with-deps chromium
      - run: pytest -m smoke && pytest --html=reports/pytest-report.html --self-contained-html
      - if: always()
        uses: actions/upload-artifact@v4
        with: { name: pytest-reports, path: "reports/\nscreenshots/", retention-days: 14 }
```
