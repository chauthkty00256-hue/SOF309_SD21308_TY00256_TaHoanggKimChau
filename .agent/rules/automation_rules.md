---
trigger: model_decision
description: Quy chuẩn mã nguồn Automation Testing đa nền tảng (Recon build manifest, POM, Unit/Servlet/API/UI 3 tầng, Port-Safe Server, Cô lập dữ liệu, Listeners, Self-Fix và CI/CD) — áp dụng khi dự án đã có source code.
---

# Quy Chuẩn Mã Nguồn Automation Testing (Automation Rules)

Áp dụng kiến trúc **3 tầng (Unit · Servlet/Controller/API · UI E2E POM)**, tự động thích nghi theo stack công nghệ và build config thực tế của từng dự án.

## 1. Recon Build Config & Kiến trúc Page Object Model (POM)
- **Recon Build Config trước khi code:** Luôn đọc `pom.xml` / `build.gradle` / `package.json` / `pyproject.toml` trước để nắm đúng cấu trúc package, profiles/scripts (`-Pjunit`, `-Ptestng`, `-Pselenium`, `npm test`, `pytest`...) và test engine của từng tầng. Tuyệt đối không viết `ITestListener` cho suite đang chạy JUnit 5 hay ngược lại.
- **Tách bạch tuyệt đối 4 thành phần trong tầng UI POM:**
  1. **`pages/` (`BasePage` + `<Feature>Page`):** Khai báo locator (`private static final By` hoặc `readonly Locator`) và các phương thức thao tác UI. **KHÔNG đặt assertion nghiệp vụ trong Page class.**
  2. **`tests/` (`BaseUiTest` + `<Feature>Test`):** Chứa kịch bản kiểm thử, dữ liệu data-driven (`@DataProvider` / `@CsvSource` / fixture), và assertion đối chiếu trực tiếp với ID Test Case.
  3. **`utils/` (`DriverManager`, `DataGenerator`):** Quản lý `ThreadLocal<WebDriver>` (hoặc BrowserContext) tập trung và sinh dữ liệu test động, unique, khớp regex/max-length.
  4. **`listeners/` / `reporters/`:** Chọn đúng cơ chế theo engine thực tế (`ITestListener`/`ISuiteListener` cho TestNG; `TestWatcher`/`AfterTestExecutionCallback` cho JUnit 5; built-in HTML/trace cho Playwright; `pytest-html`/Allure cho Python).
     - Ghi log vòng đời `[START]/[PASS]/[FAIL]/[SKIP]`.
     - Chụp ảnh vào `screenshots/` dạng `PASS_<Class>_<method>_<yyyyMMdd_HHmmss>.png` (cho bước/ca UI quan trọng) và `FAILED_<Class>_<method>_<yyyyMMdd_HHmmss>.png` (mọi ca fail).
     - Xuất **Extent Report HTML** (`reports/extent-*.html`, khi có `extentreports`) và/hoặc **Excel `.xlsx`** (`reports/*.xlsx`). **Bắt buộc nhúng ảnh vào HTML/Extent Report bằng Base64 hoặc đường dẫn tương đối (`../screenshots/...`)** để không bị vỡ hình khi tải Artifact từ CI về máy khác.

## 2. Quy ước đặt tên Code theo Stack
- **Java:**
  - Page class: `PascalCase` + `Page` (`LoginPage.java`, `RegisterPage.java`, `BookPage.java`)
  - Test class: `PascalCase` + `Test` / `TestNG` (`AuthServiceTest.java`, `LoginServletTestNG.java`, `BookSeleniumTest.java`)
  - Test method: `test<Behavior>()` kèm `@DisplayName("TC_...: ...")` hoặc `@Test(description = "TC_...: ...")`
  - Locator biến: `lowerCamelCase` + hậu tố phần tử (`loginButton`, `emailInput`, `errorBanner`)
- **TypeScript / JavaScript (Playwright / Vitest / Jest):**
  - Page class: `LoginPage.ts` · Test file: `login.spec.ts` / `auth.service.test.ts` · Locator: `readonly loginButton`
- **Python (pytest / Playwright / Selenium):**
  - Page class: `login_page.py` · Test file: `test_login.py` / `test_auth_service.py`

## 3. Chiến lược Wait, Port-Safe Server & Thiết lập Browser
- **NGHIÊM CẤM `Thread.sleep()` / `waitForTimeout()`** trong mọi trường hợp.
- Bắt buộc dùng **`WebDriverWait` + `ExpectedConditions`** (hoặc Playwright auto-waiting `expect(locator)`) cho tương tác UI và **`FluentWait` / HTTP polling** để chờ server local sẵn sàng.
- **Port-Safe Server Startup:** Trước khi tự khởi động Embedded/Local Server trong test suite (`@BeforeSuite` / `@BeforeAll` / `webServer`), **luôn kiểm tra `baseUrl`/port đã lắng nghe chưa**. Nếu đã có server chạy sẵn (VD người dùng vừa bật `mvn compile exec:java`), tái sử dụng ngay để tránh `BindException: Address already in use`; nếu chưa chạy mới tự khởi động nền và dọn tắt ở `@AfterSuite`/`@AfterAll` khi chính suite đó mở ra.
- **Viewport, Trình duyệt & Windows 11 Safe:**
  - Debug local: mở trình duyệt thật (`-Dheadless=false` / `--headed`) với desktop viewport cố định (`1440x900` hoặc `1920x1080`).
  - Hỗ trợ cả **Chrome** (mặc định, dùng trên CI Linux `ubuntu-latest`) và **Microsoft Edge** (`-Dbrowser=edge`) trong `DriverManager`. Trên Windows 11 khi dùng `-Dbrowser=edge`, tự quét `msedgedriver.exe` đã ký số trong `%USERPROFILE%\.cache\selenium\msedgedriver\` nếu chưa truyền `-Dwebdriver.edge.driver=...` (tránh lỗi `CreateProcess error=4551` của Smart App Control).
  - CI/CD: mặc định Headless (`--headless=new --no-sandbox --disable-dev-shm-usage --disable-gpu`).
  - Luôn tắt trình quản lý mật khẩu của trình duyệt (`credentials_enable_service=false`, `profile.password_manager_enabled=false`, `--disable-save-password-bubble`) để không chiếm focus làm rỗng `sendKeys()`.

## 4. Cô lập dữ liệu & Tính độc lập của Test (3 Cơ chế)
Mỗi test method phải **độc lập hoàn toàn**, không phụ thuộc thứ tự chạy test khác:
1. **In-Memory Store / Singleton Reset:** Với app lưu dữ liệu trên RAM (VD `DataStore.getInstance().reset()`), bắt buộc gọi reset trong `@BeforeEach` (JUnit 5) / `@BeforeMethod` (TestNG) / `beforeEach` / pytest fixture ở các tầng Unit & Servlet Mock.
2. **File / Mock DB Isolation:** Nếu app đọc/ghi file JSON/CSV/SQLite, sao chép sang thư mục tạm (`target/test-mock-data/`) trước khi chạy test để không làm bẩn dữ liệu gốc.
3. **Real DB / Shared Live Server Cleanup:** Dùng transaction rollback hoặc dữ liệu động unique + cleanup hook.
- **Dữ liệu động Unique, Traceable & Regex-Safe:**
  - Dạng đầy đủ (email/text dài): `auto_<testName>_<yyyyMMddHHmmss>_<rand>@test.com`
  - Dạng ngắn (khi trường có regex/max-length chặt, VD `^[A-Z0-9-]{3,15}$`): `<PREFIX>-<6 số cuối timestamp>` (VD `BK-482910`) hoặc `u_<6 số cuối timestamp>`.
  - Tách tài khoản riêng cho ca Rate Limit / khóa tài khoản (`ratelimit_user_*`), không dùng tài khoản mẫu chính (`admin`, `student`...).

## 5. Phân tầng Unit, Servlet/Controller/API & UI Groups
1. **Unit Test (Tầng Service / Domain / Util):** JUnit 5 (`@ParameterizedTest`, `@CsvSource`, `assertThrows`, `@Timeout`) · Vitest/Jest (`test.each`) · pytest (`@pytest.mark.parametrize`).
2. **Servlet / Controller / API Test:**
   - *SSR Servlet / MVC:* TestNG hoặc JUnit + Mockito mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`; verify `forward(...)`, `sendRedirect(...)`, `request.setAttribute(...)`, `session.invalidate()`.
   - *REST API:* `MockMvc` / `REST Assured` / `Supertest` / `httpx` (`TestClient`).
3. **UI E2E Test & Test Groups (`smoke` / `regression`):**
   - Phân nhóm `groups = {"smoke"}` (hoặc tag `@smoke` / `@pytest.mark.smoke`) cho ca `P1`, `regression` cho ca `P2`; mỗi test có ít nhất **1 assertion kèm message mô tả rõ ràng**.
   - **Kiểm tra cấu hình Runner & Report:** Đảm bảo lệnh lọc `smoke` (`mvn test -Ptestng -Dgroups=smoke`, `npx playwright test --grep @smoke`...) thực sự chỉ chạy đúng số ca `smoke` (không bị file `testng.xml` không khai báo group chạy đè toàn bộ). Với Maven Surefire + TestNG, bật `usedefaultlisteners=true` (hoặc cấu hình `<suiteXmlFiles>`) để xuất đủ `emailable-report.html` / `index.html`.

## 6. Quy tắc Self-Fix & Cleanup trước khi bàn giao
- Khi test FAIL: đọc log + mở `screenshots/FAILED_*.png` → xác định nguyên nhân gốc.
- **Giới hạn tối đa 3 vòng tự sửa**; nếu vẫn FAIL phải dừng lại báo cáo nguyên nhân cho người dùng.
- **KHÔNG sửa/xóa assertion để ép Pass** khi phát hiện lỗi thật của ứng dụng — giữ nguyên Fail và dùng `/log-bug`.
- Xóa toàn bộ `System.out.println` / `console.log` debug tạm, commented-out code, unused imports/locators, dọn ảnh debug cũ rồi chạy sạch xác nhận PASS ổn định 2 lần liên tiếp (với các ca không bị chặn bởi bug DEV thật).
