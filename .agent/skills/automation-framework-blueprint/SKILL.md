---
name: automation-framework-blueprint
description: >-
  Thiết kế và khởi tạo nhanh khung Automation Testing đa nền tảng (Java JUnit 5 + TestNG + Selenium POM,
  JS/TS Vitest + Playwright, Python pytest + Playwright/Selenium, Listeners, Báo cáo 3 lớp & CI/CD Headless
  2–3 Job) theo đúng build manifest của dự án đích. Sử dụng khi dự án đã có source code.
---

# Kỹ Năng Định Hướng & Triển Khai Automation Testing (Automation Framework Blueprint)

> Đọc chi tiết cấu trúc thư mục đa stack, profiles và kiến trúc POM tại [sample-architecture.md](./references/sample-architecture.md), cùng mẫu code `DriverManager` (Edge Win11), `clickAndWaitForReload`, Port-Safe Server Startup, Báo cáo 3 lớp (Extent Base64/relative + Excel) & GitHub Actions YAML tại [ci-cd-and-reporting-templates.md](./references/ci-cd-and-reporting-templates.md) trước khi sinh mã nguồn framework.

## Quy trình 6 bước triển khai cho mọi dự án Web / API khi có Source Code

### Bước 1: Context & Recon Build Manifest (Đa nền tảng Web/API)
1. Kiểm tra build manifest và stack thực tế (`pom.xml`, `build.gradle`, `package.json`, `pyproject.toml`, `*.csproj`...):
   - **Java Web (Servlet/JSP, Spring Boot — Maven/Gradle):** Bám đúng `<profiles>` và `<includes>` trong `pom.xml` (VD 3 profile `-Pjunit` / `-Ptestng` / `-Pselenium` hoặc tách theo module `service/` · `controller/` · `ui/`). Xác định chính xác test engine của từng profile (`JUnit 5` vs `TestNG`) để chọn đúng annotation và Listener.
   - **Frontend / Fullstack JS-TS (React, Next.js, Vue, Node/Express, NestJS):** Giữ nguyên kiến trúc 3 tầng + POM + Data isolation + CI Headless, ánh xạ sang `Vitest/Jest` (Unit) + `Supertest` (API) + `Playwright Test POM` (UI + HTML Report + trace/screenshot).
   - **Python Web (FastAPI, Django, Flask):** Ánh xạ sang `pytest` (Unit/API `httpx`/`TestClient`) + `Playwright/Selenium POM` (UI + `pytest-html`/Allure).
2. Kiểm tra quy định dự án: nếu là dự án kiểm thử độc lập (**cấm sửa `src/main/`** hoặc mã nguồn DEV), tuyệt đối chỉ viết file trong `src/test/` (hoặc `tests/`), `docs/`, `.github/workflows/`, `testcase.md`.
3. Đọc `docs/SPECIFICATIONS.md`, `docs/TEST_CASES.md` và `testcase.md` (nếu có) để lọc danh sách ca tầng `Unit`, `Integ`, `API`, `UI` theo thứ tự ưu tiên `P1 (smoke)` → `P2 (regression)` và đảm bảo đủ định mức tối thiểu của dự án.

### Bước 2: Recon — Điều tra mã nguồn & DOM thật (KHÔNG đoán mò)
1. Trích xuất danh sách Endpoint/Route/Servlet/Service thật từ mã nguồn (`src/main/`, `src/`, `app/`).
2. Inspect HTML/JSP/JSX hoặc DOM thực tế trên trình duyệt (headed viewport `1440x900` / `1920x1080`) để thu thập và xác minh locator theo `.agent/rules/locator_strategy.md`.
3. Xác định cơ chế server & dữ liệu gốc (In-memory `DataStore`, file CSV/JSON, SQLite/H2, DB thật) và ghi nhận mọi điểm lệch giữa đặc tả với mã nguồn thật vào rủi ro `R-xx` trước khi viết test.

### Bước 3: Thiết kế & Dựng khung POM + Listeners + CI/CD
1. **Dựng bộ khung nền phù hợp stack:**
   - Java: `BasePage` (có `clickAndWaitForReload`), `DriverManager` (`ThreadLocal<WebDriver>`, Chrome mặc định + `-Dbrowser=edge` fallback Windows 11), `BaseUiTest` (**Port-Safe Server Startup** kiểm tra port trước khi start, chờ ready bằng `FluentWait`), `DataGenerator`.
   - JS/TS / Python: `BasePage`, `playwright.config.*` / `conftest.py` (`webServer` / fixture port-safe), `data_generator`.
2. **Dựng bộ Listeners / Reporters khớp đúng test engine:**
   - Chụp ảnh vào `screenshots/` dạng `PASS_<Class>_<method>_<timestamp>.png` (các bước/ca UI quan trọng) và `FAILED_<Class>_<method>_<timestamp>.png` (mọi ca fail).
   - Xuất báo cáo (Surefire, TestNG HTML `usedefaultlisteners=true`, Extent HTML nhúng ảnh bằng **Base64 hoặc đường dẫn tương đối `../screenshots/...`**, Excel `.xlsx` hoặc Playwright HTML Report).
3. **Cấu hình Groups & CI/CD:** Tạo/cập nhật `testng.xml` (hoặc tags `@smoke` / `-m smoke`) sao cho lệnh lọc `smoke` thực sự chỉ chạy nhóm `smoke`; tạo `.github/workflows/ci-tests.yml` (3 Job cho Java hoặc 2 Job cho JS/Python, có `workflow_dispatch` và `actions/upload-artifact@v4`).

### Bước 4: Chuẩn bị chiến lược Test Data & Cô lập
- Áp dụng skill `test-data-generator`:
  - Reset In-memory Store (`DataStore.getInstance().reset()`) ở `@BeforeEach`/`@BeforeMethod` hoặc cô lập file mock sang `target/test-mock-data/`.
  - Sinh dữ liệu động unique, traceable **và khớp regex/max-length** của đặc tả; tách tài khoản riêng cho ca Rate Limit (`ratelimit_user_*`).

### Bước 5: Sinh Script Unit, Servlet/API & UI Automation
- Chuyển đổi các ca `P1` trước (`@DisplayName("TC_...: ...")` hoặc `description = "TC_...: ..."`), giữ ánh xạ 1-1 với `docs/TEST_CASES.md` / `testcase.md`.
- Tuyệt đối không `Thread.sleep()`, không đặt assertion trong Page Object, mỗi test có assertion kèm message rõ ràng; với SSR Servlet Mock, verify đủ `forward()`, `sendRedirect()`, `request.setAttribute()`, `session.setAttribute()` / `invalidate()`.

### Bước 6: Thực thi, Self-Fix (tối đa 3 vòng), Dọn Screenshots & Bàn giao
1. Biên dịch & chạy cuốn chiếu đúng profiles/lệnh đã Recon ở Bước 1:
   - *Java 3-profile:* `mvn -B test -Pjunit` → `mvn -B test -Ptestng -Dgroups=smoke` & `mvn -B test -Ptestng` → `mvn -B test -Pselenium -Dbrowser=edge` (debug Win11) → `mvn -B test -Pselenium -Dheadless=true` (Headless).
   - *JS/TS:* `npm test` → `npx playwright test --grep @smoke` → `npx playwright test`.
   - *Python:* `pytest -m unit` → `pytest -m smoke` → `pytest`.
2. Nếu FAIL: kích hoạt skill `flaky-and-locator-healer` đọc log + `screenshots/FAILED_*.png`. Giới hạn tối đa **3 vòng tự sửa**; nếu là lỗi thật của ứng dụng → giữ nguyên Fail trung thực và dùng `/log-bug`.
3. Dọn file debug tạm & ảnh debug cũ, chạy lại **1 lượt sạch** xác nhận PASS ổn định 2 lần liên tiếp (trừ ca bắt bug DEV thật), cập nhật cột `Trạng thái` trong `docs/TEST_CASES.md` & `testcase.md`.
