# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

> **Dự án:** Cinema Ticket Mini (`com.demo:cinema-ticket-mini:1.0.0`) — Môn **SOF309**
> **Nguyên tắc kiểm thử:** Kiểm thử độc lập (Chế độ A — **0 file trong `src/main/` bị chỉnh sửa**, xác minh bằng `git diff --name-only -- src/main`). Mọi sai lệch giữa ứng dụng và [BUSINESS_RULES.md](BUSINESS_RULES.md) được giữ nguyên kết quả **`Fail` trung thực**.
> **Tài liệu liên kết:** [docs/SPECIFICATIONS.md](docs/SPECIFICATIONS.md) · [docs/TEST_PLAN.md](docs/TEST_PLAN.md) · [docs/TEST_CASES.md](docs/TEST_CASES.md) · [docs/BUG_REPORTS.md](docs/BUG_REPORTS.md) · [testcase.md](testcase.md)

---

## Phần 1: Test Plan Ngắn gọn (Y2)

- **Mục tiêu:** Kiểm chứng toàn bộ **17 quy tắc nghiệp vụ (`BR-*`)** và **4 yêu cầu phi chức năng (`NFR-*`)** trên đủ 3 tầng công cụ (**JUnit 5**, **TestNG + Mockito**, **Selenium 4 POM**), đồng thời tự động hóa trên **GitHub Actions CI/CD** và báo cáo trung thực các bug thật của phần DEV.
- **Phạm vi kiểm thử (4 Phân hệ — 51 Test Cases):**
  - **Tầng Service (JUnit 5 — 29 TC / 59 lượt chạy parameterized):** `AuthService` (`11 TC`), `ShowService` (`10 TC`), `TicketPricingService` (`8 TC`).
  - **Tầng Servlet (TestNG + Mockito — 12 TC, gồm 5 `smoke`):** `LoginServlet` (`4 TC`), `RegisterServlet` (`2 TC`), `LogoutServlet` (`2 TC`), `ShowServlet` (`4 TC`).
  - **Tầng UI E2E (Selenium 4 POM — 10 TC):** Đăng ký `/register` (`2 TC`), Đăng nhập & Đăng xuất `/login` (`3 TC`), CRUD & Tìm kiếm suất chiếu `/shows` (`5 TC`).
- **Môi trường & Công cụ:**
  - **Local:** Windows 11, JDK 21 (compile release 17), Maven 3.10.0, Embedded Tomcat 10.1.34, Edge 159 Headless (`-Dbrowser=edge -Dheadless=true`), Chrome hỗ trợ sẵn cho CI Linux.
  - **CI/CD:** GitHub Actions `ubuntu-latest`, Temurin JDK 17, Chrome Stable `--headless=new`, ExtentReports 5.1.2 (nhúng ảnh Base64), Maven Surefire & TestNG HTML Reports.
- **Chiến lược dữ liệu test & Cô lập:**
  - **Unit Test:** Gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để khôi phục dữ liệu mẫu (`3 users`, `5 shows`) trước mỗi ca.
  - **Servlet Test:** Cô lập hoàn toàn bằng Mockito (`HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`) kèm `@BeforeMethod(alwaysRun = true)`.
  - **Selenium UI:** Sinh dữ liệu động unique qua `DataGenerator` (`reg_<6số>`, `MV-<6số>`) khớp chặt regex `^[a-zA-Z0-9_]{3,20}$` và `^[A-Z0-9-]{3,15}$` để chạy lặp lại nhiều lần trên RAM `AppServer` không bị trùng mã; kết hợp **Port-Safe Server Startup** trong `BaseUiTest`.
- **Tiêu chí hoàn thành (Pass / Fail / Exit Criteria):**
  - Đạt **51/28 Test Cases** (vượt định mức ở cả 3 tầng và nhóm `smoke` `5/3`).
  - **100%** các ca không bị chặn bởi bug DEV đạt **PASS ổn định 2 lần chạy liên tiếp** (`48/48 Pass`).
  - **3/3** ca giả thuyết lỗi (`TC_JU_28 🔶`, `TC_NG_02 🔶`, `TC_SE_10 🔶`) bắt đúng 3 lỗi thật của DEV, giữ nguyên trạng thái **`Fail` trung thực** và lập đủ báo cáo trong [docs/BUG_REPORTS.md](docs/BUG_REPORTS.md).

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Gen AI + RAG Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:**
  > *"Đọc toàn bộ `BUSINESS_RULES.md`, `README.md`, `pom.xml`, `testng.xml`, `testcase.md` và mã nguồn `src/main/` (chỉ đọc). Chuẩn hóa đặc tả sang `docs/SPECIFICATIONS.md` (trích xuất BR, NFR, AMB-XX, R-xx), lập `docs/TEST_PLAN.md` 7 mục IEEE 829, sau đó thiết kế bộ Test Case áp dụng đủ 6 kỹ thuật EP/BVA/DT/ST/EG/SEC và Field-Level Validation vào `docs/TEST_CASES.md` (10 cột) đồng bộ 1-1 sang `testcase.md` (đạt ≥ 28 TC: JUnit ≥ 12, TestNG ≥ 8 với ≥ 3 smoke, Selenium ≥ 8)."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Trích xuất đầy đủ `17 BR-*`, `4 NFR-*`, phát hiện sớm `6 AMB-XX` (như `AMB-01` chưa phân quyền `ADMIN`/`USER` trên `/shows`, `AMB-03` giới hạn trên của `TicketPricingService`) và đối chiếu ra **3 rủi ro mức Cao (`R-01`, `R-02`, `R-03`)**; thiết kế **51 Test Cases** phủ 100% quy tắc và đạt Self-Quality Gate 6/6.
  - **Hiệu chỉnh của sinh viên:** Tách riêng ca validation định dạng `email` (`TC_JU_08`) và trùng `email` (`TC_JU_09`) thay vì gộp chung; đánh dấu ký hiệu `🔶` cho 3 ca kiểm chứng rủi ro `R-01..R-03` và đồng bộ khớp ID gốc `TC_JU_XX`, `TC_NG_XX`, `TC_SE_XX` của `testcase.md`.

### Giai đoạn 2: Sinh Page Object & Test Script 3 Tầng (JUnit 5, TestNG + Mockito, Selenium POM)
- **Prompt đã dùng:**
  > *"Từ `docs/TEST_CASES.md` và `testcase.md`, triển khai 3 tầng mã nguồn kiểm thử trong `src/test/java/com/demo/` gồm: (1) JUnit 5 với `@ParameterizedTest` & reset `DataStore`; (2) TestNG + Mockito cho 4 Servlet với `groups = {\"smoke\", \"regression\"}` và `ServletExtentListener`; (3) Selenium 4 POM (`BasePage`, `LoginPage`, `RegisterPage`, `ShowsPage`, `DriverManager`, `DataGenerator`, `BaseUiTest` Port-Safe, `SeleniumReportExtension` nhúng ảnh Base64). Không dùng `Thread.sleep()`, không đặt assertion trong Page Object."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Sinh đồng bộ **19 file Java** biên dịch **0 lỗi ngay lần đầu**; tuân thủ tuyệt đối POM (`0` assertion trong `pages/`, `0` `Thread.sleep()`); sử dụng `clickAndWaitForReload()` với `window.__navMarker` tránh `StaleElementReferenceException` và `DataGenerator` sinh mã `MV-<6số>` khớp regex `^[A-Z0-9-]{3,15}$`.
  - **Hiệu chỉnh của sinh viên:**
    - Đổi tên listener TestNG từ `TestNgExtentListener` thành **`ServletExtentListener`** để tránh khớp pattern `<include>**/testng/**/*Test*.java</include>` của Surefire.
    - Bổ sung `alwaysRun = true` cho tất cả `@BeforeMethod` trong TestNG để lệnh `mvn -B test -Ptestng -Dgroups=smoke` không bỏ qua hàm khởi tạo mock.

### Giai đoạn 3: Debug Stack Trace & Xử lý Sự cố Môi trường Thực tế
- **Prompt / Vấn đề thực tế gặp phải:**
  1. **Lỗi `HTTP 503 - ClassNotFoundException: org.apache.jasper.servlet.JspServlet`** khi chạy `mvn compile exec:java` trên Maven 3.10 + JDK 21 (do `exec:java` chạy chung JVM/classloader của Maven khiến Embedded Tomcat không nhìn thấy `tomcat-embed-jasper`).
  2. **Lỗi tải dependency Maven chậm/timeout (`Connection reset`)** do ưu tiên IPv6 trên Windows khi tải `junit-platform-*:1.10.3` lần đầu.
  3. **Lỗi `SessionNotCreatedException: CreateProcess error=4551, An Application Control policy has blocked this file`** khi Windows 11 Smart App Control chặn `chromedriver.exe` chưa ký số Microsoft.
- **Cách xử lý & Phân biệt lỗi môi trường vs lỗi DEV:**
  - Khởi chạy `AppServer` trên **JVM riêng** bằng `mvn exec:exec -Dexec.executable=java -Dexec.args="-Dport=... -cp %classpath com.demo.AppServer"`, đồng thời xây dựng **Port-Safe Server Startup** trong `BaseUiTest` kiểm tra HTTP `200` trên `/login` bằng `Proxy.NO_PROXY` và tự lấy cổng trống nếu cổng 8080 bận/lỗi.
  - Truyền `-Djava.net.preferIPv4Stack=true` khi tải dependency lần đầu, sau đó chạy offline (`-o`) cực nhanh (~2.4s cho JUnit 5, ~6s cho TestNG).
  - Bổ sung hỗ trợ `-Dbrowser=edge` kèm hàm `configureCachedEdgeDriverIfNeeded()` trong `DriverManager.java` để sử dụng `msedgedriver.exe` đã ký số Microsoft trên Windows 11 (giữ Chrome mặc định cho Linux CI).
  - Sau khi xử lý 3 lỗi môi trường, **48/48** ca bình thường đều **PASS ổn định 2 lần liên tiếp**, chứng minh 3 ca FAIL còn lại là **100% bug thật của ứng dụng**, không phải lỗi script/locator.

### Giai đoạn 4: Sinh & Giải thích File YAML GitHub Actions CI/CD (`.github/workflows/ci-tests.yml`)
- **Prompt đã dùng:**
  > *"Tạo `.github/workflows/ci-tests.yml` gồm 3 Job cho dự án Java Maven 3 profile: Job 1 Smoke Gate (`-Ptestng -Dgroups=smoke`), Job 2 Unit + Full TestNG (tách thư mục report `target/ci-reports/junit/` và `testng/`), Job 3 Selenium UI Headless (chạy `AppServer` bằng `mvn exec:exec` trên JVM riêng và chờ HTTP 200 trước khi chạy `-Pselenium -Dheadless=true`), hỗ trợ `workflow_dispatch` và `actions/upload-artifact@v4`."*
- **Giải thích cấu trúc YAML & Hiệu chỉnh của sinh viên:**
  - **Cổng `smoke` (`smoke-tests`):** Chạy `mvn -B test -Ptestng -Dgroups=smoke` (`5/5 PASS`), đóng vai trò cổng kiểm duyệt nhanh trước khi chạy Job 2 & Job 3.
  - **Tách report không bị ghi đè (`unit-and-servlet-full`):** Sau khi chạy `-Pjunit`, sao chép `target/surefire-reports/*` sang `target/ci-reports/junit/` trước khi chạy `-Ptestng` (dùng mẫu `EXIT_CODE=0; mvn ... || EXIT_CODE=$?` để tránh `set -e` bỏ qua bước copy report khi có ca Fail bắt bug DEV).
  - **AppServer trên CI (`selenium-ui-tests`):** Dùng `mvn -B exec:exec` trên JVM riêng thay vì `exec:java` để tránh lỗi `503 JspServlet`, kèm vòng lặp `curl -fsS http://localhost:8080/login` chờ sẵn sàng rồi mới chạy `-Pselenium -Dheadless=true`.
  - **Upload Artifacts (`if: always()`):** Đảm bảo mọi báo cáo Surefire, TestNG HTML, Extent HTML (nhúng ảnh Base64 không vỡ ảnh khi tải về máy khác) và thư mục `screenshots/` luôn được lưu giữ 14 ngày.

### Giai đoạn 5: AI Code Review, Quyết định Tiếp thu & Đối soát Bug Thực tế

#### 5.1. Kết quả AI Code Review trên 19 file trong `src/test/`
| Tiêu chí Review | Kết quả kiểm tra thực tế | Quyết định tiếp thu |
| :--- | :--- | :--- |
| 1. Tuân thủ POM | `0` câu lệnh `assert`/`Assert` trong `src/test/java/com/demo/selenium/pages/*.java`; 100% locator dùng `By.id` / CSS ngữ nghĩa (`tr[data-show-code='...']`) xác minh từ JSP thật. | Đạt chuẩn — giữ nguyên kiến trúc. |
| 2. Không `Thread.sleep()` / debug log | Quét toàn bộ `src/test/` cho ra **0** `Thread.sleep` và **0** `System.out.println`. | Đạt chuẩn — dùng 100% `WebDriverWait` & `FluentWait`. |
| 3. Tính độc lập & Cô lập dữ liệu | `AuthServiceTest` & `ShowServiceTest` đều gọi `DataStore.getInstance().reset()` ở `@BeforeEach`; `BaseUiTest` Port-Safe; `DataGenerator` sinh mã `MV-<6số>` unique. | Đạt chuẩn — chạy liên tiếp 2 lần không flaky. |
| 4. Trung thực Assertion & Bảo vệ code DEV | `git diff --name-only -- src/main` trả về rỗng (`0` file bị sửa); không nới lỏng assertion ở 3 ca bắt bug DEV. | Đạt chuẩn — giữ nguyên `Fail` trung thực. |
| 5. Góp ý tối ưu nhỏ khi compile | Cảnh báo deprecation nhẹ từ `element.getAttribute("value")` trong Selenium 4.27 (`BasePage.java`) và `EXIT_CODE` dưới `set -e` trong `.github/workflows/ci-tests.yml`. | Đã tiếp thu sửa ngay `EXIT_CODE=0; mvn ... \|\| EXIT_CODE=$?` trong YAML CI để bảo toàn Artifacts; ghi nhận `getDomProperty("value")` cho đợt nâng cấp Selenium tiếp theo. |

#### 5.2. Các Bug DEV Thực tế Phát hiện được (Fail trung thực theo `BUSINESS_RULES.md`)
1. **`BUG_PRICE_01` (`Critical` / `P1` — `TC_JU_28 🔶` / `BR-PRICE-03`):**
   - **Vị trí code DEV:** [TicketPricingService.java](src/main/java/com/demo/service/TicketPricingService.java#L38-L42).
   - **Hiện tượng:** Khi tính `calculateTotal(200_000, 5, "MEMBER10")` (`afterBulk = 900.000`), nhánh `MEMBER10` tính `promoDiscount = afterBulk * 0.10` (`90.000`) mà **quên áp mức trần tối đa `PROMO_MEMBER_CAP = 80.000 VNĐ`**, trả về `810.000` thay vì `820.000`.
2. **`BUG_AUTH_01` (`High` / `P1` — `TC_NG_02 🔶` / `BR-AUTH-01`):**
   - **Vị trí code DEV:** [LoginServlet.java](src/main/java/com/demo/servlet/LoginServlet.java#L24-L28).
   - **Hiện tượng:** `LoginServlet.doGet` luôn forward thẳng về `/WEB-INF/views/login.jsp` mà không kiểm tra `session != null && session.getAttribute("currentUser") != null` để `sendRedirect("/shows")` khi người dùng đã đăng nhập.
3. **`BUG_SHOW_01` (`High` / `P1` — `TC_SE_10 🔶` / `BR-SHOW-08`):**
   - **Vị trí code DEV:** [shows.jsp](src/main/webapp/WEB-INF/views/shows.jsp#L85) vs [ShowServlet.java](src/main/java/com/demo/servlet/ShowServlet.java#L36).
   - **Hiện tượng:** Ô tìm kiếm `#search-input` trên `shows.jsp` đặt `name="q"`, trong khi `ShowServlet.doGet` đọc `req.getParameter("keyword")`. Khi tìm `"Dune"`, ứng dụng gửi `/shows?q=Dune` và luôn trả đủ cả **5 suất chiếu** thay vì chỉ **1 dòng `MV-002`**. Bằng chứng ảnh: [FAILED_ShowCrudSeleniumTest_testSearchShowByKeywordFiltersTable_20261214_123716.png](screenshots/FAILED_ShowCrudSeleniumTest_testSearchShowByKeywordFiltersTable_20261214_123716.png).

---

## Phần 3: Bảng Tổng Hợp Trình Bày / Bảo Vệ (4 Cột)

| Báo cáo / Trình bày | JUnit 5 | TestNG | Selenium 4 (POM) |
| :--- | :--- | :--- | :--- |
| **Testcase** | **29 TC** (`TC_JU_01` – `TC_JU_29`, 59 lượt chạy parameterized) | **12 TC** (`TC_NG_01` – `TC_NG_12`, gồm **5 `smoke`**) | **10 TC** (`TC_SE_01` – `TC_SE_10`: `/register` 2, `/login` 3, `/shows` 5) |
| **Các class đã code** | `AuthServiceTest.java`, `ShowServiceTest.java`, `TicketPricingServiceTest.java` | `LoginServletTestNG.java`, `RegisterServletTestNG.java`, `LogoutServletTestNG.java`, `ShowServletTestNG.java`, `ServletExtentListener.java`, `testng.xml` | `BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ShowsPage.java`, `DriverManager.java`, `DataGenerator.java`, `SeleniumReportExtension.java`, `BaseUiTest.java`, `RegisterSeleniumTest.java`, `LoginSeleniumTest.java`, `ShowCrudSeleniumTest.java` |
| **Kết quả & Report** | `mvn -B test -Pjunit`: **28 Pass / 1 Fail** (`BUG_PRICE_01`) + Surefire Report (`target/surefire-reports/`) | `smoke`: **5/5 Pass** · Full: **11 Pass / 1 Fail** (`BUG_AUTH_01`) + `emailable-report.html` + `reports/extent-testng-report.html` | `mvn -B test -Pselenium -Dbrowser=edge -Dheadless=true`: **9 Pass / 1 Fail** (`BUG_SHOW_01`) + `reports/extent-selenium-report.html` (Base64) + 10 ảnh `screenshots/` |

---

## Phần 4: 6 Câu Hỏi Q&A Bảo Vệ / Review Kỹ Thuật

1. **Hỏi: Vì sao 3 Test Case (`TC_JU_28`, `TC_NG_02`, `TC_SE_10`) bị `Fail` mà không sửa lại để cả bộ test chạy xanh 100%?**
   - **Trả lời:** Theo nguyên tắc kiểm thử độc lập của đề bài SOF309, `BUSINESS_RULES.md` là nguồn sự thật duy nhất và sinh viên bị cấm sửa code DEV trong `src/main/`. Cả 3 ca Fail đều bắt đúng 3 lỗi lập trình có thật (`MEMBER10` quên áp trần `80.000`, `LoginServlet.doGet` thiếu kiểm tra session, và `shows.jsp` dùng `name="q"` lệch với `keyword`). Nới lỏng assertion để ép Pass sẽ làm mất hoàn toàn giá trị phát hiện lỗi của bộ test.
2. **Hỏi: Kiến trúc Page Object Model (POM) trong dự án này được tổ chức như thế nào để dễ bảo trì?**
   - **Trả lời:** Tách rõ 4 package: `pages/` chỉ chứa locator `By.id`/CSS xác minh từ JSP thật và thao tác UI (tuyệt đối không chứa assertion); `tests/` chứa kịch bản kiểm thử và assertion gắn ID TC; `utils/` chứa `DriverManager` (`ThreadLocal<WebDriver>`) và `DataGenerator`; `listeners/` chứa `SeleniumReportExtension` tự động chụp ảnh và xuất Extent Report. Khi UI thay đổi ID nút bấm, chỉ cần sửa đúng 1 dòng trong Page class.
3. **Hỏi: Làm sao chạy lại bộ Selenium nhiều lần liên tiếp trên RAM `AppServer` mà không bị lỗi trùng username hoặc trùng mã suất chiếu?**
   - **Trả lời:** Sử dụng `DataGenerator` kết hợp 4 chữ số cuối timestamp + `AtomicInteger` tạo chuỗi động 6 số (`reg_XXXXXX`, `MV-XXXXXX`), luôn đảm bảo vừa duy nhất ở mỗi lần chạy vừa khớp chặt regex `^[a-zA-Z0-9_]{3,20}$` và `^[A-Z0-9-]{3,15}$`. Với các ca Sửa/Xóa (`TC_SE_08`, `TC_SE_09`), test tự tạo bản ghi động mới rồi thao tác trên chính bản ghi đó, không làm hỏng 5 bản ghi mẫu `MV-001..MV-005`.
4. **Hỏi: Cơ chế lọc group `smoke` trong TestNG hoạt động ra sao trong `pom.xml`?**
   - **Trả lời:** Khi chạy `mvn -B test -Ptestng -Dgroups=smoke`, profile `testng-groups` trong `pom.xml` tự động kích hoạt nhờ property `groups`, ghi đè `<suiteXmlFiles>` và chỉ thực thi các method có `groups = {"smoke", ...}` (5 ca cốt lõi phủ đủ 4 Servlet). Mọi `@BeforeMethod` đều gắn `alwaysRun = true` để mock không bị `NullPointerException` khi chạy lọc nhóm.
5. **Hỏi: Tại sao ảnh chụp trong `reports/extent-selenium-report.html` không bị vỡ khi tải Artifact từ GitHub Actions về máy khác?**
   - **Trả lời:** Trong `SeleniumReportExtension`, ngoài việc lưu file `.png` ra thư mục `screenshots/` (`PASS_*.png`, `FAILED_*.png`), ảnh còn được chụp dưới dạng chuỗi `OutputType.BASE64` và nhúng trực tiếp vào HTML thông qua `MediaEntityBuilder.createScreenCaptureFromBase64String(...)`, giúp file Extent HTML tự chứa hoàn toàn mà không phụ thuộc đường dẫn ổ đĩa cục bộ.
6. **Hỏi: Vì sao trên GitHub Actions (và Local) dùng `mvn exec:exec` để khởi chạy `AppServer` thay vì `mvn exec:java`?**
   - **Trả lời:** `mvn exec:java` chạy `AppServer` trong cùng JVM/classloader của Maven khiến `WebappClassLoaderBase` của Embedded Tomcat 10.1 không nạp được `org.apache.jasper.servlet.JspServlet` (trả HTTP 503). Chạy bằng `mvn exec:exec` (JVM riêng với `%classpath`) hoặc khởi động nhúng từ `BaseUiTest` giúp Jasper JSP nạp đầy đủ và trả `HTTP 200` ổn định.

---

## Phần 5: Checklist Kiểm Tra & Đóng Gói Bàn Giao Cuối Cùng

1. **Xác minh mã nguồn DEV sạch 100%:**
   ```powershell
   git diff --name-only -- src/main
   # Kỳ vọng: kết quả rỗng (0 file bị chỉnh sửa)
   ```
2. **Đẩy mã nguồn lên GitHub & Kiểm tra CI/CD:**
   ```powershell
   git status
   # Commit & push lên nhánh main (người dùng tự chạy git add/commit/push)
   ```
   - Mở tab **Actions** trên GitHub → xác nhận Job 1 (`Smoke Gate`) xanh `5/5`, Job 2 & Job 3 upload đầy đủ 3 gói Artifacts (`smoke-testng-reports`, `unit-and-testng-reports`, `selenium-ui-reports`).
   - Tải về `selenium-ui-reports` → mở `reports/extent-selenium-report.html` kiểm tra ảnh Base64 hiển thị rõ nét.
3. **Đóng gói file `.zip` nộp LMS (`<TenSV>_<MSSV>_SOF309_Assignment.zip`):**
   - **Giữ lại:** `src/`, `pom.xml`, `testng.xml`, `README.md`, `BUSINESS_RULES.md`, `testcase.md`, `AI_EVIDENCE.md`, `.github/workflows/`, `docs/`, `reports/`, `screenshots/`.
   - **Loại bỏ trước khi nén:** `.git/`, `target/`, `.idea/`, `.smarttomcat/`, `.agent/` (nếu giảng viên chỉ yêu cầu source code & tài liệu bài làm).
