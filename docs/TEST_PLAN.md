# Kế Hoạch Kiểm Thử Tổng Thể — Cinema Ticket Mini (SOF309)

> **Dự án:** Cinema Ticket Mini (`com.demo:cinema-ticket-mini:1.0.0`)
> **Tài liệu tham chiếu:** [SPECIFICATIONS.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/docs/SPECIFICATIONS.md), [BUSINESS_RULES.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/BUSINESS_RULES.md), [README.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/README.md)
> **Ngày lập:** 2026-12-14
> **Chế độ kiểm thử:** Chế độ A — Kiểm thử độc lập (**TUYỆT ĐỐI KHÔNG sửa mã nguồn DEV trong `src/main/`**; ghi nhận trung thực mọi ca `Fail` do lỗi ứng dụng).

---

## 1. Mục Tiêu Kiểm Thử

1. **Kiểm chứng nghiệp vụ chức năng (Functional Verification):** Đảm bảo toàn bộ 17 quy tắc nghiệp vụ (`BR-AUTH-01..05`, `BR-SHOW-01..08`, `BR-PRICE-01..04`) và 4 yêu cầu phi chức năng (`NFR-01..04`) được bao phủ đầy đủ từ tầng Service đến tầng Servlet và UI.
2. **Unit Test tầng Service (JUnit 5):** Đạt tối thiểu **12 Test Cases** phủ đủ 3 lớp `AuthService`, `ShowService`, `TicketPricingService` (bao gồm Positive, Negative, Giá trị biên và `@ParameterizedTest`), cô lập hoàn toàn trạng thái RAM qua `DataStore.getInstance().reset()`.
3. **Servlet & Smoke Test (TestNG + Mockito):** Đạt tối thiểu **8 Test Cases** (trong đó tối thiểu **3 Test Cases** thuộc group `smoke`) cho 4 Servlet (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`), chạy được cả suite đầy đủ (`-Ptestng`) lẫn riêng nhóm `smoke` (`-Ptestng -Dgroups=smoke`).
4. **UI E2E Automation theo mô hình POM (Selenium 4):** Đạt tối thiểu **8 Test Cases** phủ 3 luồng giao diện chính (`/register ≥ 2`, `/login ≥ 2`, `/shows CRUD + Search ≥ 4`), hỗ trợ chạy Headless (`--headless=new`), xuất báo cáo Extent/Surefire và ảnh chụp màn hình (`screenshots/`).
5. **Kiểm soát truy cập & Phiên làm việc (Access Control / Session):** Đảm bảo chặn 100% truy cập trái phép vào `/shows` khi chưa đăng nhập, hủy Session đúng khi đăng xuất và phát hiện trung thực các sai lệch so với đặc tả (như `R-01`, `R-02`, `R-03`).
6. **Tích hợp CI/CD & Minh chứng AI:** Tự động chạy 3 tầng kiểm thử trên GitHub Actions, tải lên Artifacts báo cáo/ảnh chụp, hoàn thiện `testcase.md`, `docs/BUG_REPORTS.md` và `AI_EVIDENCE.md`.

---

## 2. Phạm Vi Kiểm Thử

### 2.1. Trong phạm vi (In-Scope)

| Mã Module | Phân hệ | Thành phần kiểm thử | Mức rủi ro | Tầng kiểm thử áp dụng |
| :---: | :--- | :--- | :---: | :--- |
| **`AUTH`** | Xác thực & Phiên làm việc | `AuthService.login`, `LoginServlet`, `LogoutServlet`, `login.jsp` | 🔴 High | JUnit 5, TestNG (`smoke`, `regression`), Selenium POM |
| **`REG`** | Đăng ký tài khoản | `AuthService.register`, `AuthService.isValidPassword`, `RegisterServlet`, `register.jsp` | 🟡 Medium | JUnit 5, TestNG, Selenium POM |
| **`SHOW`** | Quản lý Suất chiếu (CRUD & Tìm kiếm) | `ShowService`, `ShowServlet`, `shows.jsp` | 🔴 High | JUnit 5, TestNG (`smoke`, `regression`), Selenium POM |
| **`PRICE`** | Tính Tổng Tiền Vé & Khuyến mãi | `TicketPricingService.calculateTotal` | 🔴 High | JUnit 5 (`@ParameterizedTest`, BVA, DT) |

### 2.2. Ngoài phạm vi (Out-of-Scope)
- Kiểm thử hiệu năng tải cao (Load/Stress/Soak Testing) với hàng nghìn người dùng đồng thời.
- Kiểm thử cơ sở dữ liệu quan hệ (RDBMS/SQL Injection) do ứng dụng lưu dữ liệu in-memory từ CSV (`DataStore`).
- Kiểm thử tương thích đa trình duyệt (Firefox/Safari/Edge) và thiết bị di động — tập trung vào **Google Chrome / Headless Chrome** theo yêu cầu CI/CD.
- Chỉnh sửa, vá lỗi hoặc tối ưu mã nguồn ứng dụng trong `src/main/` (bị cấm theo đề bài SOF309).

---

## 3. Chiến Lược Kiểm Thử

| Loại kiểm thử | Phương pháp & Kỹ thuật áp dụng | Công cụ / Tầng thực thi | Định mức tối thiểu (Contract) |
| :--- | :--- | :--- | :--- |
| **Unit Testing (Service)** | `EP` (Phân vùng tương đương), `BVA` (Giá trị biên: độ dài, giá vé, số ghế, bậc số lượng vé, ngưỡng & trần promo), `DT` (Bảng quyết định giá vé + promo), `EG` (Đoán lỗi null/blank/trùng lặp) | **JUnit 5** (`junit-jupiter 5.11.4`), `@ParameterizedTest`, `@BeforeEach` reset `DataStore` (`mvn test -Pjunit`) | **≥ 12 TC** (phủ `AuthService`, `ShowService`, `TicketPricingService`) |
| **Servlet / Controller Testing** | `EP`, `ST` (Chuyển trạng thái Session: chưa đăng nhập → đăng nhập → đăng xuất), `SEC` (Chặn truy cập `/shows` khi chưa có Session), Mock HTTP request/response/dispatcher | **TestNG 7.10.2** + **Mockito 5.14.2**, `testng.xml`, phân nhóm `smoke` & `regression` (`mvn test -Ptestng` & `-Dgroups=smoke`) | **≥ 8 TC** (phủ 4 Servlet, **≥ 3 TC `smoke`**) |
| **UI E2E Automation (POM)** | `EP`, `ST` (Luồng đăng ký → đăng nhập → thêm/sửa/tìm/xóa → đăng xuất), `EG` (Lỗi form/trùng mã), `SEC` (Truy cập trực tiếp `/shows`) | **Selenium 4.27.0** + **POM** (`pages/`, `tests/`) + **ExtentReports 5.1.2** + Screenshots (`mvn test -Pselenium`) | **≥ 8 TC** (`/register ≥ 2`, `/login ≥ 2`, `/shows ≥ 4`) |
| **Static & Defect Tracking** | Đối chiếu chéo mã nguồn với `BUSINESS_RULES.md`, phân tích stacktrace & ảnh `FAILED_*.png` | `docs/BUG_REPORTS.md`, `testcase.md`, `AI_EVIDENCE.md` | 100% lỗi thật phát hiện được lập `BUG_<MODULE>_<XX>` |

---

## 4. Tiêu Chí Vào / Ra / Tạm Dừng & Tiếp Tục

### 4.1. Tiêu chí Vào (Entry Criteria)
- `docs/SPECIFICATIONS.md` đã được chuẩn hóa từ `BUSINESS_RULES.md` và `README.md`.
- Dự án biên dịch thành công (`mvn test-compile` exit code `0`) với JDK 17+ và Maven 3.9+.
- `AppServer` khởi chạy thành công trên JVM riêng (cổng `8080` hoặc cổng tùy chọn qua `-Dport`), endpoint `/login` và `/register` trả về `HTTP 200`.

### 4.2. Tiêu chí Ra (Exit Criteria)
- **Độ phủ định mức:** Hoàn thành tối thiểu **28 Test Cases** (`JUnit ≥ 12`, `TestNG ≥ 8` với `≥ 3 smoke`, `Selenium ≥ 8`), 100% truy vết được tới `BR-*` / `NFR-*` / `R-*`.
- **Tính ổn định & Trung thực:**
  - **100%** các ca kiểm thử không bị chặn bởi bug DEV chạy **PASS ổn định ít nhất 2 lần liên tiếp**.
  - Các ca kiểm thử bắt lỗi thật của ứng dụng (`R-01`, `R-02`, `R-03`, đánh dấu `🔶`) giữ nguyên trạng thái **`Fail` trung thực** (không sửa code DEV, không nới lỏng assertion) và được ghi nhận đầy đủ trong `docs/BUG_REPORTS.md` & `AI_EVIDENCE.md`.
- **Báo cáo & CI/CD:** Xuất đủ Surefire Report, TestNG Report, Extent Report + Screenshots (`PASS_`/`FAILED_`), đồng bộ `testcase.md`, cấu hình GitHub Actions `.github/workflows/` chạy thành công và upload Artifacts.

### 4.3. Tiêu chí Tạm dừng & Tiếp tục (Suspension / Resumption Criteria)
- **Tạm dừng:** Khi môi trường biên dịch lỗi (`Compilation Error`), `AppServer` không thể khởi động (VD lỗi `503 JspServlet` hoặc chiếm cổng), hoặc Selenium vượt quá **3 vòng tự sửa** mà chưa rõ nguyên nhân gốc.
- **Tiếp tục:** Khi môi trường build/server được khắc phục (VD chạy `AppServer` qua `mvn exec:exec` trên cổng trống) và xác minh `/login` trả về `HTTP 200`.

---

## 5. Môi Trường & Dữ Liệu Kiểm Thử

### 5.1. Bảng so sánh Môi trường Local vs CI/CD

| Thành phần | Môi trường Local (Windows) | Môi trường CI/CD (GitHub Actions) |
| :--- | :--- | :--- |
| **Hệ điều hành** | Windows 11 (x64), PowerShell 5.1 | `ubuntu-latest` (Linux) |
| **JDK / Maven** | JDK 21 (target release 17), Maven 3.10.0 | Temurin JDK 17 (`actions/setup-java@v4`), Maven |
| **Application Server** | Embedded Tomcat 10.1.34 chạy trên JVM riêng (`mvn exec:exec`) tại `http://localhost:8080` (hoặc `8081`) | Khởi chạy nền `AppServer` trên JVM riêng tại `http://localhost:8080` + bước health-check chờ `HTTP 200` |
| **Trình duyệt UI** | Chrome (GUI hoặc `--headless=new` qua `-Dheadless=true`) | Chrome `--headless=new --no-sandbox --disable-dev-shm-usage` |
| **Lưu trữ dữ liệu** | In-memory `DataStore` nạp từ `users.csv` & `shows.csv` | In-memory `DataStore` sạch mỗi lần chạy workflow |

### 5.2. Chiến lược Dữ liệu kiểm thử & Cô lập (Test Data Isolation)
- **Dữ liệu mẫu nền (Read/Positive Baseline):**
  - Tài khoản: `admin` / `Admin123` (`ADMIN`, active), `staff` / `Staff123` (`USER`, active), `locked` / `Locked123` (`USER`, inactive).
  - Suất chiếu: `MV-001` (`Mai 2024`, 95.000, 120 ghế), `MV-002` (`Dune Part Two`, 120.000, 85 ghế), `MV-003` (`Kung Fu Panda 4`, 85.000, 60 ghế), `MV-004` (`Exhuma`, 110.000, 40 ghế), `MV-005` (`Interstellar IMAX`, 150.000, 0 ghế).
- **Cô lập dữ liệu tầng Unit (JUnit 5):** Gọi `DataStore.getInstance().reset()` trong `@BeforeEach` của mọi class test có dùng `DataStore`.
- **Cô lập dữ liệu tầng UI (Selenium):** Sinh dữ liệu động unique gắn 6 chữ số cuối của timestamp cho mỗi lần chạy (VD: `username = u_<6 số>`, `email = u_<6 số>@test.com`, `code = MV-<6 số>`) để đảm bảo khớp regex (`^[a-zA-Z0-9_]{3,20}$`, `^[A-Z0-9-]{3,15}$`) và chạy lặp lại nhiều lần không đụng dữ liệu trên RAM.

---

## 6. Quản Lý Rủi Ro & Biện Pháp Giảm Thiểu

| Mã rủi ro | Mô tả rủi ro | Mức độ | Biện pháp giảm thiểu & Kế hoạch kiểm thử |
| :---: | :--- | :---: | :--- |
| **`R-01`** | `TicketPricingService.calculateTotal` quên áp trần `80.000 VNĐ` cho mã `MEMBER10` (`BR-PRICE-03`). | **Cao** | Thiết kế ca BVA vượt trần `MEMBER10` (`afterBulk > 800.000`) trong JUnit 5 (gắn `🔶`), giữ nguyên `Fail` và lập `BUG_PRICE_01`. |
| **`R-02`** | `LoginServlet.doGet` không redirect sang `/shows` khi người dùng đã đăng nhập (`BR-AUTH-01`). | **Cao** | Thiết kế ca TestNG cho `LoginServlet.doGet` với Session đã có `currentUser` (gắn `🔶`), giữ nguyên `Fail` và lập `BUG_AUTH_01`. |
| **`R-03`** | `shows.jsp` đặt `name="q"` cho `#search-input` trong khi `ShowServlet.doGet` đọc `keyword` (`BR-SHOW-08`). | **Cao** | Thiết kế ca Selenium tìm kiếm theo từ khóa trên `shows.jsp` (gắn `🔶`), giữ nguyên `Fail`, chụp ảnh `FAILED_*.png` và lập `BUG_SHOW_01`. |
| **`R-04`** | Nhiễu dữ liệu in-memory (`DataStore` Singleton) giữa các lần chạy test liên tiếp. | **Trung bình** | Reset `DataStore` ở `@BeforeEach` (JUnit); sinh dữ liệu động unique & tự dọn bản ghi tạo mới (hoặc không sửa/xóa bản ghi mẫu cố định) ở Selenium. |
| **`R-05`** | Lỗi `503 - ClassNotFoundException: JspServlet` khi chạy `AppServer` bằng `mvn exec:java` trên Maven 3.10/JDK 21. | **Trung bình** | Khởi chạy `AppServer` trên JVM riêng bằng `mvn exec:exec` (cả Local và GitHub Actions) và kiểm tra `/login` trả về `HTTP 200` trước khi chạy Selenium. |
| **`R-06`** | Điểm mơ hồ `AMB-01..AMB-06` (phân quyền `ADMIN`/`USER`, giới hạn trên `TicketPricingService`, nguyên văn lỗi đăng nhập) & ký tự `'` trong `shows.jsp`. | **Thấp** | Bám sát `BUSINESS_RULES.md` làm nguồn sự thật; kiểm tra thông báo lỗi theo ý nghĩa/sự hiện diện `#error-msg` khi đặc tả không chốt nguyên văn; tránh ký tự `'` trong ca Positive UI. |

---

## 7. Lịch Trình & Sản Phẩm Bàn Giao

| Giai đoạn | Nội dung thực hiện | Sản phẩm bàn giao (Deliverables) |
| :---: | :--- | :--- |
| **Giai đoạn 1** | Phân tích đặc tả & Lập kế hoạch kiểm thử | [SPECIFICATIONS.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/docs/SPECIFICATIONS.md), [TEST_PLAN.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/docs/TEST_PLAN.md) |
| **Giai đoạn 2** | Thiết kế Test Cases (6 kỹ thuật + Field Validation + Quality Gate) | `docs/TEST_CASES.md` & đồng bộ [testcase.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/testcase.md) (≥ 28 TC) |
| **Giai đoạn 3** | Triển khai & chạy JUnit 5 Unit Test (`AuthService`, `ShowService`, `TicketPricingService`) | `src/test/java/com/demo/junit/*Test.java` + Surefire Report |
| **Giai đoạn 4** | Triển khai & chạy TestNG + Mockito (`Login`, `Register`, `Logout`, `Show` Servlet + `smoke`) | `src/test/java/com/demo/testng/*TestNG.java`, `testng.xml` + TestNG/Extent Report |
| **Giai đoạn 5** | Triển khai & chạy Selenium 4 POM (`/register`, `/login`, `/shows`) | `src/test/java/com/demo/selenium/{pages,tests}/*.java` + Extent Report + `screenshots/` |
| **Giai đoạn 6** | Báo cáo lỗi, CI/CD GitHub Actions & Hoàn thiện Minh chứng AI | `docs/BUG_REPORTS.md`, `.github/workflows/ci.yml`, [AI_EVIDENCE.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/AI_EVIDENCE.md) (kèm Bảng tổng hợp 4 cột) |
