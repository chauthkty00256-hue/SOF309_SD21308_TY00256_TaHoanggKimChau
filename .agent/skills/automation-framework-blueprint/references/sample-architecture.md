# Kiến Trúc Automation Tham Chiếu Đa Nền Tảng (Java / JS-TS / Python)

Tài liệu tham chiếu này chuẩn hóa kiến trúc **Automation 3 tầng (Unit · Servlet/Controller/API · UI E2E POM)** để áp dụng linh hoạt cho mọi dự án Web/API mà vẫn giữ chặt chất lượng kỹ thuật, báo cáo và CI/CD.

---

## 1. Sơ đồ thư mục chuẩn theo từng Stack & Cấu trúc Build

> **Nguyên tắc chọn mẫu:** Đọc `pom.xml` / `build.gradle` / `package.json` / `pyproject.toml` trước để chọn đúng cấu trúc khớp với profiles/package có sẵn của dự án đích.

### 1.1. Java — Mẫu A: Tách 3 công cụ / 3 Maven Profiles (`-Pjunit`, `-Ptestng`, `-Pselenium`)
Phù hợp dự án Java Servlet/JSP hoặc bài tập/dự án chia 3 profile rõ ràng:

```text
<project-root>/
├── .github/workflows/ci-tests.yml      # CI 3 Job: smoke -> unit & servlet -> selenium headless
├── docs/                               # SPECIFICATIONS.md, TEST_PLAN.md, TEST_CASES.md, BUG_REPORTS.md
├── reports/                            # Extent HTML (extent-*.html) & Excel (*.xlsx)
├── screenshots/                        # PASS_*.png & FAILED_*.png
├── testng.xml                          # Suite & groups (smoke, regression) cho TestNG
└── src/test/java/<base-package>/       # VD: com/demo/
    ├── junit/                          # Unit Test tầng Service (JUnit 5 + Mockito)
    ├── testng/                         # Servlet/Controller Mock Test & smoke group (TestNG + Mockito)
    └── selenium/                       # E2E UI Test (POM)
        ├── pages/                      # BasePage + LoginPage + RegisterPage + <Feature>Page
        ├── tests/                      # BaseUiTest + *SeleniumTest
        ├── utils/                      # DriverManager (ThreadLocal) + DataGenerator + ServerHelper
        └── listeners/                  # ReportListener / Extension (Screenshot, Extent Base64, Excel)
```

### 1.2. Java — Mẫu B: Tách theo tầng nghiệp vụ (Spring Boot / MVC)
Phù hợp dự án Spring Boot hoặc 2 profile (Unit/Controller + UI E2E):

```text
src/test/java/<base-package>/
├── service/                            # Unit Test Business Logic (JUnit 5 + Mockito)
├── controller/                         # API / MVC Test (MockMvc / REST Assured / TestNG)
├── util/                               # Unit Test tiện ích (Validation, RateLimiter...)
└── ui/
    ├── pages/                          # BasePage + <Feature>Page
    ├── tests/                          # BaseUiTest + <Feature>Test
    ├── utils/                          # DriverManager + DataGenerator
    └── listeners/                      # Screenshot + Extent + Excel Listeners
```

### 1.3. JavaScript / TypeScript (React, Next.js, Vue, Node/Express, NestJS)

```text
<project-root>/
├── .github/workflows/ci-tests.yml      # Job 1: unit/api -> Job 2: playwright headless
├── playwright.config.ts                # webServer (port-safe), projects, html/trace/screenshot
└── tests/
    ├── unit/                           # *.unit.test.ts (Vitest / Jest)
    ├── api/                            # *.api.test.ts (Supertest / Playwright APIRequestContext)
    └── ui/
        ├── pages/                      # BasePage.ts + <Feature>Page.ts (POM)
        ├── specs/                      # <feature>.spec.ts (@smoke, @regression)
        └── utils/                      # data-generator.ts
```

### 1.4. Python (FastAPI, Django, Flask)

```text
<project-root>/
├── .github/workflows/ci-tests.yml
├── pytest.ini                          # markers: unit, api, smoke, regression
└── tests/
    ├── conftest.py                     # fixtures: client, port-safe live_server, browser/page
    ├── unit/                           # test_*_service.py (pytest + unittest.mock)
    ├── api/                            # test_*_api.py (TestClient / httpx)
    └── ui/
        ├── pages/                      # base_page.py + <feature>_page.py
        └── specs/                      # test_<feature>_ui.py
```

---

## 2. Stack & Lệnh chạy chuẩn

| Stack | Tầng Unit | Tầng Servlet / API | Tầng UI E2E | Lệnh chạy chuẩn |
| :--- | :--- | :--- | :--- | :--- |
| **Java 17 + Maven (3-profile)** | `junit-jupiter` + `mockito-core` | `testng` + `mockito-core` | `selenium-java` (4.x) | `mvn -B test -Pjunit` · `mvn -B test -Ptestng -Dgroups=smoke` · `mvn -B test -Ptestng` · `mvn -B test -Pselenium -Dbrowser=edge` (Win11) / `-Dheadless=true` (CI) |
| **Java Spring Boot** | `junit-jupiter` + `mockito` | `spring-boot-starter-test` (`MockMvc`) / `rest-assured` | `selenium-java` / `playwright` | `mvn -B test` (Unit/API) · `mvn -B test -Dgroups=smoke` · `mvn -B verify -Dheadless=true` |
| **Node / TS** | `vitest` / `jest` | `supertest` | `@playwright/test` | `npm test` · `npx playwright test --grep @smoke` · `npx playwright test` |
| **Python** | `pytest` + `pytest-mock` | `httpx` / `TestClient` | `playwright` / `selenium` | `pytest -m unit` · `pytest -m smoke` · `pytest --html=reports/report.html` |

---

## 3. Điểm nhấn thiết kế cốt lõi cần giữ nguyên

- **`BasePage`:** `WebDriverWait(driver, Duration.ofSeconds(15))`; `waitForPageReady()` kiểm tra `document.readyState === 'complete'`; hàm `clickAndWaitForReload()` dùng `window.__navMarker` tránh `StaleElementReferenceException`; hàm `type()` có fallback JS + dispatch event `input`/`change`.
- **`DriverManager`:** `ThreadLocal<WebDriver>`; đặt `implicitlyWait(Duration.ZERO)`; hỗ trợ cả **Chrome** (mặc định & CI) và **Edge (`-Dbrowser=edge`)** (Windows 11 Safe, quét cache `msedgedriver.exe` tránh lỗi `error=4551`). Tắt password manager bubble.
- **`BaseUiTest` (Port-Safe & Data Isolation):** Kiểm tra `baseUrl`/port trước khi bật Embedded Server — nếu server đã chạy sẵn thì tái sử dụng (tránh `BindException`), chưa chạy mới khởi động nền và chờ ready bằng `FluentWait`. Reset In-memory Store (`reset()`) hoặc cô lập mock data trước mỗi ca.
- **Surefire + TestNG + Extent Report:**
  - Nếu dùng TestNG qua Surefire: đảm bảo `usedefaultlisteners=true` (hoặc chỉ định `<suiteXmlFiles>`) để xuất `emailable-report.html` & `index.html`; kiểm tra tham số `-Dgroups=smoke` thực sự chỉ chạy đúng số ca thuộc group `smoke`.
  - Khi nhúng ảnh chụp vào **Extent HTML Report**, luôn dùng **Base64 (`MediaEntityBuilder.createScreenCaptureFromBase64String(...)`)** hoặc **đường dẫn tương đối (`../screenshots/...`)** để mở artifact trên máy khác không bị vỡ ảnh.
- **CI/CD (`.github/workflows/ci-tests.yml`):** Hỗ trợ `workflow_dispatch` (chọn chạy `all` hoặc riêng `smoke`), tách thư mục report khi chạy nhiều Maven profile (`target/ci-reports/junit/`, `target/ci-reports/testng/`), dùng `actions/upload-artifact@v4` với `if: always()`.
