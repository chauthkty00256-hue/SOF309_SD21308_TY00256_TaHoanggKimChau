# Đặc Tả Yêu Cầu Kiểm Thử Chuẩn Hóa — Cinema Ticket Mini (SOF309)

> **Vai trò tài liệu:** Nguồn sự thật duy nhất (Single Source of Truth) cho Test Plan, Thiết kế Test Cases và Automation Testing.
> **Ngày phân tích:** 2026-12-14
> **Trạng thái nguồn:** Đã đối chiếu tài liệu đặc tả gốc (`BUSINESS_RULES.md`, `README.md`, `pom.xml`, `testng.xml`, `testcase.md`, `AI_EVIDENCE.md`) và mã nguồn/dữ liệu mẫu hiện có (`src/main/` — chỉ đọc).

---

## 1. Kiểm Kê Tài Liệu Đầu Vào

| STT | Tệp tài liệu | Định dạng | Phạm vi / Vai trò |
| :-: | :--- | :---: | :--- |
| 1 | [BUSINESS_RULES.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/BUSINESS_RULES.md) | Markdown | Đặc tả quy tắc nghiệp vụ chuẩn (`BR-AUTH-*`, `BR-SHOW-*`, `BR-PRICE-*`) |
| 2 | [README.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/README.md) | Markdown | Đề bài SOF309, yêu cầu Y1–Y6, định mức Test Case, tài khoản/dữ liệu mẫu, lệnh chạy |
| 3 | [pom.xml](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/pom.xml) | XML | Build manifest Maven, Java 17, dependencies & 4 profiles (`junit`, `testng`, `testng-groups`, `selenium`) |
| 4 | [testng.xml](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/testng.xml) | XML | Cấu hình Suite TestNG (`CinemaTicketMiniSuite`, package `com.demo.testng`) |
| 5 | [testcase.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/testcase.md) | Markdown | Khung template bảng Test Case sẵn có của dự án đích (`TC_JU_XX`, `TC_NG_XX`, `TC_SE_XX`) |
| 6 | [AI_EVIDENCE.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/AI_EVIDENCE.md) | Markdown | Khung báo cáo Test Plan (Y2) & Minh chứng 5 giai đoạn ứng dụng AI (Y6) |
| 7 | `src/main/resources/data/{users.csv, shows.csv}` | CSV | Dữ liệu nền khởi tạo cho `DataStore` (3 users, 5 shows) |
| 8 | `src/main/java/com/demo/**` & `src/main/webapp/WEB-INF/views/*.jsp` | Java / JSP | Mã nguồn ứng dụng DEV (chỉ đọc để đối chiếu rủi ro `R-xx`, tuyệt đối không sửa) |

*(Ghi chú: Thư mục `docs/requirements/` chưa có; toàn bộ tài liệu đề bài và đặc tả đặt trực tiếp ở thư mục gốc của dự án.)*

---

## 2. Tổng Quan Dự Án & Project Contract

### 2.1. Tổng quan hệ thống
- **Tên hệ thống:** Cinema Ticket Mini (Quản lý Suất chiếu Phim & Tính giá vé).
- **Kiến trúc & Công nghệ:** Java 17, Servlet/JSP (Jakarta EE / JSTL 3.0), Embedded Tomcat 10.1.34, lưu trữ dữ liệu trên RAM nạp từ file CSV (`DataStore` Singleton — không cần cài đặt DB ngoài).
- **Cổng mặc định:** `http://localhost:8080` (hỗ trợ cấu hình qua `-Dport=<PORT>` hoặc biến môi trường `PORT`).

### 2.2. Project Contract & Ràng buộc kiểm thử bắt buộc
1. **Chế độ bảo vệ mã nguồn DEV (Chế độ A — Cấm sửa `src/main/`):**
   - Tuyệt đối **KHÔNG chỉnh sửa** bất kỳ file nào trong `src/main/`.
   - Mọi sai khác giữa hành vi thực tế của ứng dụng và `BUSINESS_RULES.md` phải được giữ nguyên kết quả **`Fail` trung thực** trong báo cáo kiểm thử và ghi nhận vào `docs/BUG_REPORTS.md` / `AI_EVIDENCE.md`.
2. **Định mức số lượng Test Case tối thiểu (Tổng ≥ 28 TC):**
   - **JUnit 5** (`src/test/java/com/demo/junit/`): **≥ 12 Test Cases** — phủ đủ 3 class `AuthService`, `ShowService`, `TicketPricingService` (positive, negative, giá trị biên; khuyến khích `@ParameterizedTest`, `@BeforeEach` gọi `DataStore.getInstance().reset()`).
   - **TestNG** (`src/test/java/com/demo/testng/` + `testng.xml`): **≥ 8 Test Cases** — phủ đủ 4 Servlet (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`) với Mockito (`HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`); có ít nhất **3 Test Cases** thuộc group `smoke`, chạy được `mvn test -Ptestng -Dgroups=smoke`.
   - **Selenium 4 POM** (`src/test/java/com/demo/selenium/` gồm `pages/` và `tests/`): **≥ 8 Test Cases** — phủ đủ 3 luồng UI: Đăng ký (`/register` ≥ 2 TC), Đăng nhập (`/login` ≥ 2 TC), CRUD + Tìm kiếm (`/shows` ≥ 4 TC); hỗ trợ `--headless=new` trên CI và chụp ảnh màn hình.
3. **Quy ước ID & Template đồng bộ:**
   - File `testcase.md` gốc sử dụng quy ước ID `TC_JU_XX`, `TC_NG_XX`, `TC_SE_XX` (cần bảo toàn cấu trúc và đồng bộ kết quả thực tế).
   - Tài liệu `docs/TEST_CASES.md` áp dụng chuẩn bảng 10 cột và truy vết chéo tới `BR-*`, `NFR-*`, `R-*` (có thể ánh xạ 1-1 với `TC_JU_XX` / `TC_NG_XX` / `TC_SE_XX`).
4. **Build Profiles & Báo cáo bắt buộc:**
   - `mvn test -Pjunit` → Surefire Report (`target/surefire-reports/`).
   - `mvn test -Ptestng` & `mvn test -Ptestng -Dgroups=smoke` → TestNG HTML Report (`emailable-report.html` / `index.html`) và/hoặc Extent Report.
   - `mvn test -Pselenium` → Extent Report / Surefire Report + Screenshots.
   - CI/CD: GitHub Actions trong `.github/workflows/` tự chạy test khi `push`/`pull_request`, hỗ trợ group `smoke`, upload Artifacts.

---

## 3. Ma Trận Vai Trò (Roles / RBAC)

| Vai trò (`role`) | Trạng thái (`active`) | Trang sau đăng nhập | Phạm vi quyền theo `BUSINESS_RULES.md` | Ghi chú |
| :---: | :---: | :---: | :--- | :--- |
| **Guest** (Chưa đăng nhập) | N/A | `/login` | Truy cập `/login`, `/register`, `/logout`. Bị chặn truy cập `/shows` (`GET`/`POST` đều redirect `/login`). | `session == null` hoặc `currentUser == null` |
| **`ADMIN`** | `true` | `/shows` | Đăng nhập, đăng xuất, xem/tìm kiếm/thêm/sửa/xóa suất chiếu trên `/shows`. | Tài khoản mẫu: `admin` |
| **`USER`** | `true` | `/shows` | Đăng nhập, đăng xuất, xem/tìm kiếm/thêm/sửa/xóa suất chiếu trên `/shows`. | Tài khoản mẫu: `staff`, hoặc tài khoản đăng ký mới |
| **Locked User** (`USER`/`ADMIN`) | `false` | Không được vào | Không thể đăng nhập (`IllegalStateException("Tài khoản đã bị khóa")`). | Tài khoản mẫu: `locked` |

*(Xem thêm `AMB-01` về việc tài liệu chưa phân tách quyền hạn riêng giữa `ADMIN` và `USER` trên `/shows`.)*

---

## 4. Danh Sách Phân Hệ (Modules) & Dependencies

| Mã `<MODULE>` | Tên phân hệ | Thành phần liên quan | Phụ thuộc (Dependencies) |
| :---: | :--- | :--- | :--- |
| **`AUTH`** | Xác thực & Phiên làm việc (Đăng nhập, Đăng xuất, Kiểm soát truy cập) | `AuthService.login`, `LoginServlet`, `LogoutServlet`, `login.jsp` | `DataStore` (`users.csv`), `HttpSession` |
| **`REG`** | Đăng ký tài khoản | `AuthService.register`, `AuthService.isValidPassword`, `RegisterServlet`, `register.jsp` | `DataStore` (`users.csv`), luồng tiếp nối sang `AUTH` (`/login`) |
| **`SHOW`** | Quản lý Suất chiếu Phim (CRUD & Tìm kiếm) | `ShowService`, `ShowServlet`, `shows.jsp` | Phụ thuộc xác thực từ `AUTH` (`currentUser` trong Session), `DataStore` (`shows.csv`) |
| **`PRICE`** | Tính Tổng Tiền Vé & Khuyến mãi | `TicketPricingService.calculateTotal` | Độc lập (Pure Business Logic — không phụ thuộc `DataStore` hay Servlet) |

---

## 5. Quy Tắc Nghiệp Vụ (`BR-*`) & Đặc Tả Trường Dữ Liệu

### 5.1. Phân hệ `AUTH` — Đăng nhập & Đăng xuất
- **`BR-AUTH-01` (Xác thực thành công):**
  - So sánh `username` không phân biệt hoa/thường sau khi `trim()`, khớp `password` (phân biệt hoa/thường) và `active == true`.
  - Web (`/login`): tạo `HttpSession`, lưu `currentUser`, redirect sang `/shows`.
  - Nếu đã đăng nhập (`session.getAttribute("currentUser") != null`) mà gọi `GET /login` → redirect ngay sang `/shows`.
- **`BR-AUTH-02` (Xác thực thất bại & Tài khoản bị khóa):**
  - `username` hoặc `password` null/rỗng, hoặc sai thông tin → `AuthService.login` trả về `null`; UI `/login` hiển thị lỗi tại `#error-msg`.
  - Đúng mật khẩu nhưng `active == false` → ném `IllegalStateException("Tài khoản đã bị khóa")`; UI `/login` hiển thị lỗi tại `#error-msg`.
- **`BR-AUTH-05` (Đăng xuất):**
  - `GET` hoặc `POST` tới `/logout`: nếu có `HttpSession` thì gọi `session.invalidate()`, sau đó redirect về `/login`.

| Trường (Field / Selector) | Loại UI / Kiểu | Bắt buộc | Ràng buộc dữ liệu | Thông báo lỗi (theo tài liệu / code) |
| :--- | :---: | :---: | :--- | :--- |
| `username` (`#username`) | `text` / `String` | Có | `trim()`, không phân biệt hoa/thường khi tra cứu | Hiển thị tại `#error-msg` (`[CẦN LÀM RÕ nguyên văn - AMB-04]`; code hiện tại: `"Tên đăng nhập hoặc mật khẩu không đúng"`) |
| `password` (`#password`) | `password` / `String` | Có | Phân biệt hoa/thường, không `trim()` | Như trên; nếu tài khoản bị khóa: `"Tài khoản đã bị khóa"` |

### 5.2. Phân hệ `REG` — Đăng ký tài khoản
- **`BR-AUTH-03` (Ràng buộc dữ liệu đầu vào):** Mọi vi phạm ném `IllegalArgumentException` kèm thông báo tiếng Việt rõ ràng; trên UI `/register` giữ lại giá trị `username`, `email` và hiển thị lỗi tại `#error-msg`.
- **`BR-AUTH-04` (Đăng ký thành công):** Tạo `User` mới với `role = "USER"`, `active = true`, ID tự tăng; trên UI `/register` chuyển về `login.jsp` kèm thông báo thành công tại `#success-msg`.

| Trường (Field / Selector) | Loại UI / Kiểu | Bắt buộc | Ràng buộc dữ liệu (Min/Max/Regex/Trùng lặp) | Thông báo lỗi (theo `AuthService`) |
| :--- | :---: | :---: | :--- | :--- |
| `username` (`#username`) | `text` / `String` | Có | Sau `trim()`: `^[a-zA-Z0-9_]{3,20}$` (3–20 ký tự, chữ/số/`_`); không trùng (case-insensitive) | Sai định dạng: `"Tên đăng nhập phải từ 3–20 ký tự (chữ cái, số, dấu gạch dưới)"`<br>Trùng: `"Tên đăng nhập đã tồn tại"` |
| `email` (`#email`) | `email` / `String` | Có | Sau `trim()`: `^[^@\s]+@[^@\s]+\.[^@\s]+$`; không trùng (case-insensitive) | Sai định dạng: `"Email không đúng định dạng"`<br>Trùng: `"Email đã được sử dụng"` |
| `password` (`#password`) | `password` / `String` | Có | Độ dài `6..32`, không chứa khoảng trắng, ít nhất 1 chữ cái và 1 chữ số | `"Mật khẩu phải từ 6–32 ký tự, không chứa khoảng trắng, có ít nhất 1 chữ cái và 1 chữ số"` |
| `confirmPassword` (`#confirmPassword`) | `password` / `String` | Có | Khớp chính xác với `password` | `"Xác nhận mật khẩu không khớp"` |

**Thứ tự kiểm tra validation (theo `AuthService.register`):** `username` (regex → trùng) → `email` (regex → trùng) → `password` → `confirmPassword`.

### 5.3. Phân hệ `SHOW` — Quản lý Suất chiếu Phim (CRUD & Tìm kiếm)
- **`BR-SHOW-01` (Kiểm soát truy cập):** Mọi request `GET`/`POST` đến `/shows` phải kiểm tra `session != null && session.getAttribute("currentUser") != null`. Nếu chưa đăng nhập → `sendRedirect("/login")`, không thực hiện thao tác dữ liệu nào.
- **`BR-SHOW-02` – `BR-SHOW-06` (Validation cho `create` & `update`):** Ném `IllegalArgumentException` nếu vi phạm.
- **`BR-SHOW-07` (Sửa & Xóa theo ID):**
  - `update(id, ...)` hoặc `delete(id)` với `id` không tồn tại → ném `IllegalArgumentException("Không tìm thấy suất chiếu với ID: " + id)`.
  - Trên `shows.jsp`: bấm `#btn-edit-{id}` → điền form (gồm `#show-id`) → bấm `#btn-save` → cập nhật đúng bản ghi có ID tương ứng (không tạo mới, không báo trùng mã với chính nó) và hiển thị thông báo thành công tại `#success-msg`.
- **`BR-SHOW-08` (Tìm kiếm):** `ShowService.search(keyword)`: `keyword` null/rỗng sau `trim()` → trả về toàn bộ danh sách; ngược lại tìm không phân biệt hoa/thường theo `code`, `title`, hoặc `genre`.

| Trường (Field / Selector) | Loại UI / Kiểu | Bắt buộc | Ràng buộc dữ liệu (Min/Max/Regex/Trùng lặp) | Thông báo lỗi (theo `ShowService` / `ShowServlet`) |
| :--- | :---: | :---: | :--- | :--- |
| `code` (`#code`) | `text` / `String` | Có | Sau `trim().toUpperCase()`: `^[A-Z0-9-]{3,15}$`; không trùng (case-insensitive; cho phép giữ nguyên khi `update` chính nó) | Trống: `"Mã suất chiếu không được để trống"`<br>Sai định dạng: `"Mã suất chiếu phải từ 3–15 ký tự (A-Z, 0-9, -)"`<br>Trùng: `"Mã suất chiếu đã tồn tại"` |
| `title` (`#title`) | `text` / `String` | Có | Sau `trim()`: độ dài `2..100` ký tự | Trống: `"Tên phim không được để trống"`<br>Sai độ dài: `"Tên phim phải từ 2–100 ký tự"` |
| `ticketPrice` (`#ticketPrice`) | `number` / `double` | Có | `0 < ticketPrice <= 5_000_000` | Sai kiểu số (Servlet): `"Giá vé và số ghế phải là số hợp lệ"`<br>Ngoài biên: `"Giá vé phải > 0 và <= 5.000.000 VNĐ"` |
| `seats` (`#seats`) | `number` / `int` | Có | `0 <= seats <= 500` (`0` hợp lệ = hết vé) | Sai kiểu số (Servlet): `"Giá vé và số ghế phải là số hợp lệ"`<br>Ngoài biên: `"Số ghế trống phải từ 0 đến 500"` |
| `genre` (`#genre`) | `text` / `String` | Có | Sau `trim()`: không rỗng, độ dài `<= 50` ký tự | Trống: `"Thể loại không được để trống"`<br>Quá dài: `"Thể loại không được vượt quá 50 ký tự"` |
| `keyword` (`#search-input`) | `text` / `String` | Không | `trim()`, tìm substring không phân biệt hoa/thường theo `code`, `title`, `genre` | Không báo lỗi (trả về danh sách rỗng nếu không khớp) |

### 5.4. Phân hệ `PRICE` — Tính Tổng Tiền Vé & Khuyến Mãi (`TicketPricingService.calculateTotal`)
- **`BR-PRICE-01` (Kiểm tra đầu vào):** `ticketPrice > 0` và `quantity >= 1`. Vi phạm → ném `IllegalArgumentException`.
- **`BR-PRICE-02` (Giảm giá theo số lượng — Bulk Discount):**
  - `subtotal = ticketPrice * quantity`.
  - `1–3` vé: giảm `0%` · `4–7` vé: giảm `10%` · `>= 8` vé: giảm `15%`.
  - `afterBulk = subtotal * (1 - bulkDiscountRate)`.
- **`BR-PRICE-03` (Mã khuyến mãi & Trần tối đa):**
  - `promoCode` null hoặc rỗng sau `trim()` → không giảm thêm (`finalTotal = afterBulk`).
  - Chuẩn hóa `trim().toUpperCase()`:
    - `POPCORN20`: giảm `20%` trên `afterBulk` nếu `afterBulk >= 400_000`, trần tối đa `150_000` (`MAX_CAP = 150_000`). Nếu `afterBulk < 400_000` → giảm `0` (không ném lỗi).
    - `MEMBER10`: giảm `10%` trên `afterBulk` nếu `afterBulk >= 200_000`, trần tối đa `80_000` (`MAX_CAP = 80_000`). Nếu `afterBulk < 200_000` → giảm `0` (không ném lỗi).
    - Mã khác → ném `IllegalArgumentException("Mã khuyến mãi không hợp lệ")`.
- **`BR-PRICE-04` (Làm tròn kết quả):** Làm tròn đến hàng đơn vị bằng `Math.round(finalTotal)`.

---

## 6. Ma Trận Chuyển Trạng Thái (State Transitions)

### 6.1. Phiên người dùng (`Session State`)
| Trạng thái hiện tại | Hành động / Sự kiện | Trạng thái đích | Điều kiện / Hành vi bị cấm |
| :--- | :--- | :--- | :--- |
| `Unauthenticated` | `POST /login` (hợp lệ, `active=true`) | `Authenticated` | Redirect `/shows`, gắn `currentUser` vào Session |
| `Unauthenticated` | `POST /login` (sai MK hoặc `active=false`) | `Unauthenticated` | Giữ nguyên trạng thái, hiển thị `#error-msg` |
| `Unauthenticated` | `GET` / `POST /shows` | `Unauthenticated` | **Cấm truy cập dữ liệu**, redirect `/login` |
| `Authenticated` | `GET /login` | `Authenticated` | Theo `BR-AUTH-01`: phải redirect `/shows` *(hiện có rủi ro `R-02`)* |
| `Authenticated` | `GET` / `POST /logout` | `Unauthenticated` | `session.invalidate()`, redirect `/login` |

### 6.2. Vòng đời Suất chiếu (`MovieShow`)
| Trạng thái hiện tại | Hành động | Trạng thái đích | Ghi chú |
| :--- | :--- | :--- | :--- |
| Chưa tồn tại | `create(...)` hợp lệ | Đang hoạt động (`seats > 0`) hoặc Hết vé (`seats == 0`) | Gán ID tự tăng, chuẩn hóa `code` in hoa |
| Đang tồn tại | `update(id, ...)` hợp lệ | Đã cập nhật (giữ nguyên `id`) | Cho phép giữ nguyên `code` cũ, không trùng `code` bản ghi khác |
| Đang tồn tại | `delete(id)` | Đã xóa | Xóa khỏi `DataStore`; gọi lại `update`/`delete` với `id` này sẽ ném lỗi |

---

## 7. Yêu Cầu Phi Chức Năng (`NFR-xx`)

| Mã NFR | Danh mục | Mô tả yêu cầu | Nguồn tham chiếu |
| :---: | :--- | :--- | :--- |
| **`NFR-01`** | Mã hóa ký tự (UTF-8) | Toàn bộ request/response Servlet, JSP và thông báo lỗi tiếng Việt phải hỗ trợ `UTF-8` không lỗi font. | `pom.xml`, `LoginServlet`, `RegisterServlet`, `ShowServlet` |
| **`NFR-02`** | Kiểm soát phiên & Truy cập | Không cho phép truy cập `/shows` khi chưa có Session hợp lệ; đăng xuất phải hủy Session (`invalidate()`). | `BR-AUTH-05`, `BR-SHOW-01` |
| **`NFR-03`** | Khả năng chạy lặp lại (Idempotency / Test Isolation) | Dữ liệu test Selenium phải độc lập/động (VD mã `MV-<6 số cuối timestamp>` khớp `^[A-Z0-9-]{3,15}$`) để chạy lại nhiều lần không lỗi trùng dữ liệu trên RAM của `AppServer`; JUnit phải reset `DataStore` trước mỗi test. | `README.md` (Yêu cầu 2 & 3) |
| **`NFR-04`** | Tương thích CI/CD Headless | Bộ test phải chạy ổn định trên môi trường CI/CD (GitHub Actions Ubuntu/Windows), trình duyệt Chrome hỗ trợ `--headless=new`, xuất báo cáo & artifacts đầy đủ. | `README.md` (Yêu cầu 4) |

---

## 8. Dữ Liệu Nền (Baseline Test Data)

### 8.1. Tài khoản mẫu (`src/main/resources/data/users.csv`)
| ID | `username` | `email` | `password` | `role` | `active` |
| :-: | :--- | :--- | :--- | :---: | :---: |
| 1 | `admin` | `admin@cinema.local` | `Admin123` | `ADMIN` | `true` |
| 2 | `staff` | `staff@cinema.local` | `Staff123` | `USER` | `true` |
| 3 | `locked` | `locked@cinema.local` | `Locked123` | `USER` | `false` |

### 8.2. Suất chiếu mẫu (`src/main/resources/data/shows.csv`)
| ID | `code` | `title` | `ticketPrice` (VNĐ) | `seats` | `genre` | Ghi chú |
| :-: | :---: | :--- | :---: | :---: | :---: | :--- |
| 1 | `MV-001` | `Mai 2024` | `95000` | `120` | `Romance` | Còn vé |
| 2 | `MV-002` | `Dune Part Two` | `120000` | `85` | `Sci-Fi` | Còn vé |
| 3 | `MV-003` | `Kung Fu Panda 4` | `85000` | `60` | `Animation` | Còn vé |
| 4 | `MV-004` | `Exhuma` | `110000` | `40` | `Horror` | Còn vé |
| 5 | `MV-005` | `Interstellar IMAX` | `150000` | `0` | `Sci-Fi` | Hết vé (`seats = 0`, biên hợp lệ) |

---

## 9. Bảng Điểm Mơ Hồ (`AMB-XX`) — `[CẦN LÀM RÕ]`

| Mã | Chủ đề / Vị trí | Câu hỏi cần làm rõ với BA / PO / Dev | Tác động nếu chưa chốt | Mức độ |
| :---: | :--- | :--- | :--- | :---: |
| **`AMB-01`** | Phân quyền `ADMIN` vs `USER` trên `/shows` (`BR-SHOW-01`) | `USER` (`staff` hoặc tài khoản mới đăng ký) có được phép thêm/sửa/xóa suất chiếu như `ADMIN`, hay chỉ được xem/tìm kiếm? | Có thể bỏ sót hoặc viết sai kỳ vọng test RBAC phân quyền theo vai trò. | 🟡 Medium |
| **`AMB-02`** | Truy cập `GET /register` khi đã đăng nhập (`BR-AUTH-03`) | Nếu người dùng đã có Session `currentUser` và truy cập `GET /register`, hệ thống có chuyển hướng sang `/shows` (giống `/login`) hay vẫn hiển thị form đăng ký? | Không rõ hành vi mong đợi cho ca negative/session trên `RegisterServlet`. | 🟡 Medium |
| **`AMB-03`** | Giới hạn trên của `ticketPrice` & `quantity` trong `TicketPricingService` (`BR-PRICE-01`) | `calculateTotal` có áp dụng giới hạn `ticketPrice <= 5.000.000` (như `ShowService`) và giới hạn số lượng vé tối đa (VD `<= 500`) hay không? | Cần chốt để xác định ca biên trên (upper boundary) cho `TicketPricingService`. | 🟡 Medium |
| **`AMB-04`** | Nguyên văn thông báo lỗi đăng nhập sai (`BR-AUTH-02`) | `BUSINESS_RULES.md` chỉ yêu cầu hiển thị thông báo lỗi tại `#error-msg` mà không chốt nguyên văn (code hiện tại trả `"Tên đăng nhập hoặc mật khẩu không đúng"`). Có bắt buộc kiểm tra khớp chính xác chuỗi này không? | Dễ fail gián tiếp nếu assertion so sánh chuỗi cứng khác với tài liệu. | 🟡 Medium |
| **`AMB-05`** | Xác nhận trước khi xóa suất chiếu trên UI (`BR-SHOW-07`) | Khi bấm nút Xóa (`#btn-delete-{id}`) trên `shows.jsp`, có cần hiển thị hộp thoại xác nhận (`confirm`) trước khi xóa hay xóa ngay lập tức (như hiện tại)? | Ảnh hưởng kịch bản Selenium khi thao tác xóa (có cần xử lý `Alert` hay không). | 🟢 Low |
| **`AMB-06`** | Chính sách Rate Limit & Session Timeout | Hệ thống có yêu cầu khóa tài khoản sau `N` lần đăng nhập sai liên tiếp hoặc cấu hình timeout cho Session không? | Ảnh hưởng phạm vi kiểm thử bảo mật nâng cao (`NFR`). | 🟢 Low |

---

## 10. Bảng Rủi Ro Sơ Bộ (`R-xx`) — Đã Đối Chiếu Mã Nguồn

| Mã rủi ro | Mô tả rủi ro | Mức độ | Hướng kiểm thử / Giảm thiểu |
| :---: | :--- | :---: | :--- |
| **`R-01`** | **Sai logic trần khuyến mãi `MEMBER10` (`BR-PRICE-03`):** Trong `TicketPricingService.java`, mã `MEMBER10` tính `afterBulk * 0.10` nhưng **quên áp dụng trần tối đa `80.000 VNĐ`** (`PROMO_MEMBER_CAP`). Khi `afterBulk > 800.000`, tổng tiền bị giảm quá mức. | **Cao** | Thiết kế ca giá trị biên `MEMBER10` vượt trần (VD `afterBulk = 900.000` hoặc `1.000.000`) trong JUnit 5 (gắn `🔶`) để bắt lỗi trung thực và ghi vào `BUG_REPORTS.md`. |
| **`R-02`** | **Thiếu redirect khi đã đăng nhập truy cập `GET /login` (`BR-AUTH-01`):** `LoginServlet.doGet` luôn forward về `login.jsp` mà không kiểm tra `session.getAttribute("currentUser") != null`. | **Cao** | Thiết kế ca TestNG (`LoginServlet`) và/hoặc Selenium (gắn `🔶`) kiểm tra `GET /login` khi đã có `currentUser` trong Session → kỳ vọng `sendRedirect("/shows")`. |
| **`R-03`** | **Lệch tham số tìm kiếm giữa UI và Servlet (`BR-SHOW-08`):** `shows.jsp` đặt `<input id="search-input" name="q">`, trong khi `ShowServlet.doGet` đọc `req.getParameter("keyword")`. Tìm kiếm trên giao diện luôn trả về toàn bộ danh sách. | **Cao** | Thiết kế ca Selenium tìm kiếm theo từ khóa trên `shows.jsp` (gắn `🔶`) để xác minh danh sách được lọc đúng và bắt lỗi lệch param `q` vs `keyword`. |
| **`R-04`** | **Nhiễu dữ liệu trên RAM (`DataStore` Singleton):** Các test tạo/sửa/xóa trên `DataStore` ảnh hưởng lẫn nhau nếu không cô lập trạng thái. | **Trung bình** | JUnit gọi `DataStore.getInstance().reset()` trong `@BeforeEach`; Selenium sinh dữ liệu động gắn timestamp ngắn (VD `MV-<6 số>`, `u_<6 số>`) khớp regex. |
| **`R-05`** | **Lỗi nạp Jasper JSP khi chạy `mvn exec:java`:** Chạy Embedded Tomcat qua `exec:java` trong cùng JVM của Maven có thể gặp `503 - ClassNotFoundException: JspServlet`. | **Trung bình** | Khi khởi chạy `AppServer` cho Selenium (Local & CI/CD), chạy trên JVM riêng (`mvn exec:exec` hoặc `java -cp ... com.demo.AppServer`). |
| **`R-06`** | **Lỗi ký tự đặc biệt / XSS trong `shows.jsp`:** Nút Sửa dùng inline JS `onclick="editShow('${item.id}', ..., '${item.title}', ...)"` không escape dấu nháy đơn `'`, có thể làm hỏng thao tác sửa nếu tên phim chứa `'`. | **Thấp** | Lưu ý trong dữ liệu test Positive tránh dấu `'` ngoài ý muốn; có thể bổ sung ca Edge/Security kiểm tra tên phim chứa ký tự đặc biệt. |
