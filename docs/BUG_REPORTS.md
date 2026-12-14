# Nhật Ký Báo Cáo Lỗi — Cinema Ticket Mini (SOF309)

> **Dự án:** Cinema Ticket Mini (`com.demo:cinema-ticket-mini:1.0.0`)
> **Tài liệu đối chiếu:** [BUSINESS_RULES.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/BUSINESS_RULES.md), [SPECIFICATIONS.md](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/docs/SPECIFICATIONS.md)
> **Chế độ kiểm thử:** Chế độ A — Kiểm thử độc lập (không sửa mã nguồn `src/main/`, giữ nguyên kết quả `Fail` trung thực).
> **Tổng số lỗi phát hiện:** **3 lỗi** (`1 Critical`, `2 High`).

---

## Bảng Tổng Hợp Lỗi

| ID Lỗi | Phân hệ | Tóm tắt lỗi | Severity | Priority | Truy vết TC / BR / Risk | Trạng thái |
| :---: | :---: | :--- | :---: | :---: | :---: | :---: |
| **`BUG_PRICE_01`** | `PRICE` | Mã khuyến mãi `MEMBER10` không áp dụng trần giảm giá tối đa `80.000 VNĐ` | `Critical` | `P1` | `TC_PRICE_07` (`TC_JU_28`) · `BR-PRICE-03` · `R-01` | `Open` |
| **`BUG_AUTH_01`** | `AUTH` | `LoginServlet.doGet` không redirect sang `/shows` khi người dùng đã đăng nhập | `High` | `P1` | `TC_AUTH_06` (`TC_NG_02`) · `BR-AUTH-01` · `R-02` | `Open` |
| **`BUG_SHOW_01`** | `SHOW` | Ô tìm kiếm trên `shows.jsp` gửi param `q` thay vì `keyword` khiến tìm kiếm UI luôn trả toàn bộ danh sách | `High` | `P1` | `TC_SHOW_19` (`TC_SE_10`) · `BR-SHOW-08` · `R-03` | `Open` |

---

### BUG_PRICE_01: [PRICE] Mã khuyến mãi `MEMBER10` không áp dụng trần giảm giá tối đa `80.000 VNĐ`

| Thuộc tính | Giá trị |
| :--- | :--- |
| **ID Lỗi** | `BUG_PRICE_01` |
| **Severity** | `Critical` (sai lệch trực tiếp số tiền thanh toán) |
| **Priority** | `P1` |
| **Trạng thái** | `Open` |
| **Truy vết** | `TC_PRICE_07` (`TC_JU_28`) · `BR-PRICE-03` · `R-01` |
| **Môi trường** | Windows 11 / JDK 21 (target 17) / Maven 3.10.0 / JUnit 5 (`mvn -B test -Pjunit`) |

- **Điều kiện tiên quyết:** Khởi tạo đối tượng `new TicketPricingService()`.
- **Các bước tái hiện:**
  1. Gọi `pricingService.calculateTotal(200_000, 5, "MEMBER10")`.
  2. Đối chiếu giá trị trả về với công thức chuẩn trong `BR-PRICE-02` & `BR-PRICE-03`: `subtotal = 1.000.000`, giảm 10% theo bậc `4–7` vé → `afterBulk = 900.000`; `10%` của `900.000 = 90.000` vượt trần `80.000 VNĐ`.
- **Dữ liệu kiểm thử:** `ticketPrice = 200000`, `quantity = 5`, `promoCode = "MEMBER10"`.
- **Kết quả thực tế:** Hàm trả về `810000.0` (giảm toàn bộ `90.000 VNĐ`, bỏ qua trần tối đa `80.000 VNĐ`).
- **Kết quả mong đợi:** Theo `BR-PRICE-03`, mức giảm từ mã `MEMBER10` bị giới hạn tối đa `80.000 VNĐ` (`MAX_CAP = 80_000`), tổng tiền phải trả là `820000.0`.
- **Bằng chứng:** Log Surefire [com.demo.junit.TicketPricingServiceTest.txt](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/target/surefire-reports/com.demo.junit.TicketPricingServiceTest.txt):
  `AssertionFailedError: Vi pham BR-PRICE-03 (R-01): expected: <820000.0> but was: <810000.0>`.
- **Ghi chú kỹ thuật:** Tại [TicketPricingService.java](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/src/main/java/com/demo/service/TicketPricingService.java#L38-L42), nhánh `MEMBER10` gán `promoDiscount = afterBulk * 0.10;` mà quên gọi `Math.min(afterBulk * 0.10, PROMO_MEMBER_CAP)`.

---

### BUG_AUTH_01: [AUTH] `LoginServlet.doGet` không chuyển hướng sang `/shows` khi người dùng đã đăng nhập

| Thuộc tính | Giá trị |
| :--- | :--- |
| **ID Lỗi** | `BUG_AUTH_01` |
| **Severity** | `High` |
| **Priority** | `P1` |
| **Trạng thái** | `Open` |
| **Truy vết** | `TC_AUTH_06` (`TC_NG_02`) · `BR-AUTH-01` · `R-02` |
| **Môi trường** | Windows 11 / JDK 21 (target 17) / Maven 3.10.0 / TestNG 7.10.2 + Mockito (`mvn -B test -Ptestng`) |

- **Điều kiện tiên quyết:** Người dùng đã đăng nhập thành công, `HttpSession` đang chứa thuộc tính `currentUser != null`.
- **Các bước tái hiện:**
  1. Mock `req.getSession(false)` trả về `session` có `session.getAttribute("currentUser") = User(admin)`.
  2. Gọi `loginServlet.doGet(req, resp)` (hoặc truy cập `GET /login` trên trình duyệt khi đã đăng nhập).
- **Dữ liệu kiểm thử:** `currentUser = User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true)`.
- **Kết quả thực tế:** `LoginServlet.doGet` không gọi `resp.sendRedirect("/shows")` mà luôn forward thẳng về `/WEB-INF/views/login.jsp`.
- **Kết quả mong đợi:** Theo `BR-AUTH-01`, nếu `session.getAttribute("currentUser") != null` khi truy cập `GET /login`, hệ thống phải gọi `resp.sendRedirect(req.getContextPath() + "/shows")` ngay lập tức.
- **Bằng chứng:** Báo cáo [extent-testng-report.html](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/reports/extent-testng-report.html) & Surefire TestNG:
  `Wanted but not invoked: httpServletResponse.sendRedirect("/shows"); Actually, there were zero interactions with this mock.`
- **Ghi chú kỹ thuật:** Tại [LoginServlet.java](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/src/main/java/com/demo/servlet/LoginServlet.java#L24-L28), `doGet` thiếu đoạn kiểm tra `HttpSession session = req.getSession(false); if (session != null && session.getAttribute("currentUser") != null) { resp.sendRedirect(req.getContextPath() + "/shows"); return; }`.

---

### BUG_SHOW_01: [SHOW] Tìm kiếm suất chiếu trên giao diện `/shows` không lọc dữ liệu do lệch tên tham số `q` vs `keyword`

| Thuộc tính | Giá trị |
| :--- | :--- |
| **ID Lỗi** | `BUG_SHOW_01` |
| **Severity** | `High` |
| **Priority** | `P1` |
| **Trạng thái** | `Open` |
| **Truy vết** | `TC_SHOW_19` (`TC_SE_10`) · `BR-SHOW-08` · `R-03` |
| **Môi trường** | Windows 11 / Edge 159 Headless (`1440x900`) / Embedded Tomcat 10.1.34 / Selenium 4.27.0 (`mvn -B test -Pselenium -Dbrowser=edge -Dheadless=true`) |

- **Điều kiện tiên quyết:** Người dùng đã đăng nhập (`admin` / `Admin123`) và đang ở trang `/shows` với 5 suất chiếu mẫu (`MV-001` – `MV-005`).
- **Các bước tái hiện:**
  1. Nhập từ khóa `"Dune"` vào ô tìm kiếm `#search-input`.
  2. Bấm nút **Tìm kiếm** (`#btn-search`).
  3. Quan sát URL và danh sách suất chiếu trong bảng `#show-table`.
- **Dữ liệu kiểm thử:** `keyword = "Dune"`.
- **Kết quả thực tế:** Trình duyệt gửi request `GET /shows?q=Dune`; bảng `#show-table` vẫn hiển thị toàn bộ **5 suất chiếu** (`[MV-001, MV-002, MV-003, MV-004, MV-005]`), không lọc theo từ khóa.
- **Kết quả mong đợi:** Theo `BR-SHOW-08`, hệ thống phải tìm không phân biệt hoa/thường theo `code`, `title`, hoặc `genre` và chỉ hiển thị đúng **1 dòng** khớp từ khóa `"Dune"` là `MV-002` (`Dune Part Two`).
- **Bằng chứng:**
  - Ảnh chụp lỗi: [FAILED_ShowCrudSeleniumTest_testSearchShowByKeywordFiltersTable_20261214_123716.png](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/screenshots/FAILED_ShowCrudSeleniumTest_testSearchShowByKeywordFiltersTable_20261214_123716.png)
  - Extent Report (nhúng Base64): [extent-selenium-report.html](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/reports/extent-selenium-report.html)
  - Log Surefire: `AssertionFailedError: expected: <1> but was: <5>`.
- **Ghi chú kỹ thuật:** Tại [shows.jsp](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/src/main/webapp/WEB-INF/views/shows.jsp#L85), ô input đặt `name="q"`, trong khi [ShowServlet.java](file:///d:/SOF309_SD21308_TY00256_TaHoanggKimChau/src/main/java/com/demo/servlet/ShowServlet.java#L36) đọc `req.getParameter("keyword")` dẫn đến `keyword` luôn là `null` và Servlet gọi `showService.findAll()`.
