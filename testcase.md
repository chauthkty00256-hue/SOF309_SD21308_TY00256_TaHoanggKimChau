# Danh sách Test Case — Cinema Ticket Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Kết quả chạy thực tế (2 lần liên tiếp) | Ghi chú |
| :--- | :---: | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | **29** (59 lượt chạy parameterized) | **28 Pass / 1 Fail** (`TC_JU_28 🔶`) | `AuthService` (11), `ShowService` (10), `TicketPricingService` (8) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **12** (**5 `smoke`**) | `smoke`: **5/5 Pass** · Full: **11 Pass / 1 Fail** (`TC_NG_02 🔶`) | 4 Servlet + Mockito + `ServletExtentListener` |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | **10** | **9 Pass / 1 Fail** (`TC_SE_10 🔶`) | `/register` (2), `/login` & `/logout` (3), `/shows` (5) + Extent Base64 & Screenshots |
| **Tổng cộng** | **≥ 28** | **51** | **48 Pass / 3 Fail (3 Bug DEV thật)** | Đồng bộ 1-1 với [docs/TEST_CASES.md](docs/TEST_CASES.md) & [docs/BUG_REPORTS.md](docs/BUG_REPORTS.md) |

---

## 2. JUnit 5 Test Cases (`AuthService`, `ShowService`, `TicketPricingService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| TC_JU_01 | Đăng nhập thành công với tài khoản `ADMIN` hợp lệ (`BR-AUTH-01`) | `username="admin", password="Admin123"` | Trả về `User` có `role="ADMIN"`, `active=true` | Trả về `User(admin, ADMIN, active=true)` đúng kỳ vọng | **Pass** |
| TC_JU_02 | Đăng nhập thành công không phân biệt hoa/thường & `trim()` (`BR-AUTH-01`) | `username="  StAfF  ", password="Staff123"` | Trả về `User` có `username="staff"`, `role="USER"` | Trả về `User(staff, USER)` đúng kỳ vọng | **Pass** |
| TC_JU_03 | Đăng nhập thất bại khi sai mật khẩu / tài khoản / null / rỗng (`BR-AUTH-02`) | `("admin","admin123")`, `("unknown","Admin123")`, `("","Admin123")`, `(null,"Admin123")`, `("admin","")`, `("admin",null)` | Trả về `null` | Cả 6 bộ dữ liệu đều trả về `null` | **Pass** |
| TC_JU_04 | Đăng nhập thất bại với tài khoản bị khóa (`BR-AUTH-02`) | `username="locked", password="Locked123"` (`active=false`) | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng `IllegalStateException("Tài khoản đã bị khóa")` | **Pass** |
| TC_JU_05 | Đăng ký tài khoản mới thành công (`BR-AUTH-04`) | `username="  new_user01  "`, `email=" new_user01@test.com "`, `password="Pass123"`, `confirmPassword="Pass123"` | Trả về `User` có `id=4`, `role="USER"`, `active=true` | Tạo đúng `User(id=4, new_user01, USER, active=true)` | **Pass** |
| TC_JU_06 | Đăng ký thất bại do `username` sai biên/regex (`BR-AUTH-03`) | `null`, `""`, `"ab"` (2), `"a_1234567890123456789"` (21), `"user-01"`, `"user 01"`, `"user@01"` | Ném `IllegalArgumentException` chứa `"3–20 ký tự"` | Cả 7 bộ dữ liệu đều ném đúng `IllegalArgumentException` | **Pass** |
| TC_JU_07 | Đăng ký thất bại do `username` trùng lặp (`BR-AUTH-03`) | `username="ADMIN"`, `email="unique07@test.com"`, `password="Pass123"` | Ném `IllegalArgumentException("Tên đăng nhập đã tồn tại")` | Ném đúng `"Tên đăng nhập đã tồn tại"` | **Pass** |
| TC_JU_08 | Đăng ký thất bại do `email` sai định dạng (`BR-AUTH-03`) | `null`, `""`, `"invalid-email"`, `"user@domain"`, `"user @test.com"`, `"@test.com"`, `"a@@b.com"` | Ném `IllegalArgumentException("Email không đúng định dạng")` | Cả 7 bộ dữ liệu đều ném đúng `"Email không đúng định dạng"` | **Pass** |
| TC_JU_09 | Đăng ký thất bại do `email` trùng lặp (`BR-AUTH-03`) | `username="fresh_user09"`, `email="ADMIN@CINEMA.LOCAL"`, `password="Pass123"` | Ném `IllegalArgumentException("Email đã được sử dụng")` | Ném đúng `"Email đã được sử dụng"` | **Pass** |
| TC_JU_10 | Kiểm tra biên `password` (`6..32`, không khoảng trắng, có chữ & số) (`BR-AUTH-03`) | Valid: `"Abcde1"`, 32 ký tự; Invalid: `"Abcd1"` (5), 33 ký tự, `"Abc 123"`, `"abcdef"`, `"123456"`, `null` | `isValidPassword` trả đúng `true`/`false`; `register` với mật khẩu sai ném `IllegalArgumentException` | Đạt 100% cả biên hợp lệ và không hợp lệ | **Pass** |
| TC_JU_11 | Đăng ký thất bại khi `confirmPassword` không khớp / `null` (`BR-AUTH-03`) | `password="Pass123"`, `confirmPassword="Pass124"` và `null` | Ném `IllegalArgumentException("Xác nhận mật khẩu không khớp")` | Cả 2 trường hợp ném đúng `"Xác nhận mật khẩu không khớp"` | **Pass** |
| TC_JU_12 | Tạo suất chiếu hợp lệ, chuẩn hóa `code` & tiếng Việt UTF-8 (`BR-SHOW-02..06`) | `code=" mv-100 "`, `title="Đào, Phở và Piano"`, `ticketPrice=95000`, `seats=100`, `genre="Lịch sử"` | Lưu thành công, `id=6`, `code="MV-100"` | Lưu đúng `id=6`, `code="MV-100"`, giữ nguyên UTF-8 | **Pass** |
| TC_JU_13 | Tạo suất chiếu thất bại khi `code` rỗng / sai biên `3..15` / sai ký tự (`BR-SHOW-02`) | `null`, `""`, `"   "`, `"AB"`, `"ABCDEFGHIJKLMNOP"`, `"MV_009"`, `"MV 009"` | Ném `IllegalArgumentException` về mã suất chiếu | Cả 7 bộ dữ liệu đều ném đúng `IllegalArgumentException` | **Pass** |
| TC_JU_14 | Tạo suất chiếu thất bại khi `code` trùng lặp (`BR-SHOW-02`) | `code="mv-001"`, `title="Test Movie"`, `ticketPrice=90000`, `seats=50`, `genre="Action"` | Ném `IllegalArgumentException("Mã suất chiếu đã tồn tại")` | Ném đúng `"Mã suất chiếu đã tồn tại"` | **Pass** |
| TC_JU_15 | Tạo suất chiếu thất bại khi `title` rỗng / ngoài biên `2..100` (`BR-SHOW-03`) | `""`, `"   "`, `"A"`, chuỗi 101 ký tự | Ném `IllegalArgumentException` về tên phim | Cả 4 trường hợp đều ném đúng `IllegalArgumentException` | **Pass** |
| TC_JU_16 | Kiểm tra biên `ticketPrice` (`0 < price <= 5.000.000`) (`BR-SHOW-04`) | Lỗi: `0`, `-1000`, `5000001`; Hợp lệ: `1`, `5000000` | Ngoài biên ném `IllegalArgumentException`; `1` và `5000000` lưu thành công | Kiểm tra đầy đủ biên dưới & biên trên đều khớp | **Pass** |
| TC_JU_17 | Kiểm tra biên `seats` (`0 <= seats <= 500`) (`BR-SHOW-05`) | Lỗi: `-1`, `501`; Hợp lệ: `0`, `500` | Ngoài biên ném `IllegalArgumentException`; `0` và `500` lưu thành công | `0` (hết vé) và `500` lưu thành công; `-1` & `501` bị chặn | **Pass** |
| TC_JU_18 | Tạo suất chiếu thất bại khi `genre` rỗng / vượt 50 ký tự (`BR-SHOW-06`) | `""`, `null`, chuỗi 51 ký tự | Ném `IllegalArgumentException` về thể loại | Cả 3 trường hợp đều ném đúng `IllegalArgumentException` | **Pass** |
| TC_JU_19 | Cập nhật giữ nguyên `code` chính nó thành công; trùng `code` khác bị lỗi (`BR-SHOW-02, 07`) | `update(1,"MV-001",...)` (hợp lệ) & `update(1,"MV-002",...)` (trùng) | TH1 cập nhật thành công; TH2 ném `IllegalArgumentException("Mã suất chiếu đã tồn tại")` | Cả 2 nhánh cập nhật xử lý đúng đặc tả | **Pass** |
| TC_JU_20 | Xóa ID hợp lệ thành công; `update`/`delete` ID không tồn tại ném lỗi (`BR-SHOW-07`) | `delete(1)` & `update(999,...)`, `delete(999)` | `delete(1)` thành công; `id=999` ném `"Không tìm thấy suất chiếu với ID: 999"` | Xóa ID=1 thành công; ID=999 ném đúng thông báo | **Pass** |
| TC_JU_21 | Tìm kiếm suất chiếu theo `code`, `title`, `genre` & rỗng/null (`BR-SHOW-08`) | `null`, `"   "`, `"mv-002"`, `"panda"`, `"SCI-FI"`, `"khongtonTai"` | Trả lần lượt `5`, `5`, `1`, `1`, `2`, `0` bản ghi | Trả về đúng số lượng và bản ghi ở cả 6 truy vấn | **Pass** |
| TC_JU_22 | Tính tiền thất bại khi `ticketPrice <= 0` (`BR-PRICE-01`) | `ticketPrice=0`, `-50000`, `qty=2`, `promo=null` | Ném `IllegalArgumentException("Giá vé phải lớn hơn 0")` | Cả 2 giá trị đều ném đúng thông báo | **Pass** |
| TC_JU_23 | Tính tiền thất bại khi `quantity < 1` (`BR-PRICE-01`) | `ticketPrice=100000`, `qty=0`, `-3`, `promo=null` | Ném `IllegalArgumentException("Số lượng vé phải >= 1")` | Cả 2 giá trị đều ném đúng thông báo | **Pass** |
| TC_JU_24 | Giảm giá theo số lượng vé 3 bậc `1–3` (0%), `4–7` (10%), `>= 8` (15%) (`BR-PRICE-02`) | `ticketPrice=100000`, `qty=1, 3, 4, 7, 8, 10`, `promo=null` | Trả về `100000`, `300000`, `360000`, `630000`, `680000`, `850000` | Khớp chính xác cả 6 giá trị biên bậc số lượng | **Pass** |
| TC_JU_25 | Mã `POPCORN20` dưới ngưỡng (`< 400k`) & đạt ngưỡng (`>= 400k`) (`BR-PRICE-03`) | `(100000,4,"POPCORN20")` & `(100000,5," popcorn20 ")` | TH1: `360000`; TH2: `360000` (giảm 20% = `90000`) | Cả 2 trường hợp trả về đúng `360000.0` | **Pass** |
| TC_JU_26 | Mã `POPCORN20` áp trần tối đa `150.000 VNĐ` (`BR-PRICE-03`) | `ticketPrice=150000`, `qty=8`, `promo="POPCORN20"` (`afterBulk=1020000`) | Giảm tối đa `150000`, trả về `870000` | Trả về đúng `870000.0` | **Pass** |
| TC_JU_27 | Mã `MEMBER10` dưới ngưỡng (`< 200k`) & đạt ngưỡng chưa chạm trần (`BR-PRICE-03`) | `(95000,2,"MEMBER10")` & `(100000,3," member10 ")` | TH1: `190000`; TH2: `270000` | Trả về đúng `190000.0` và `270000.0` | **Pass** |
| TC_JU_28 🔶 | Mã `MEMBER10` áp trần tối đa `80.000 VNĐ` (`BR-PRICE-03`, `R-01`) | `ticketPrice=200000`, `qty=5`, `promo="MEMBER10"` (`afterBulk=900000`) | Giảm tối đa `80000`, trả về `820000` | **Trả về `810000.0`** — quên áp trần `80.000 VNĐ` (`BUG_PRICE_01`) | **Fail** |
| TC_JU_29 | Mã khuyến mãi không hợp lệ & làm tròn `Math.round` (`BR-PRICE-03, 04`) | `(100000,2,"VIP50")` & `(33333.6,1,"   ")` | TH1 ném `"Mã khuyến mãi không hợp lệ"`; TH2 trả về `33334` | Khớp cả 2 trường hợp | **Pass** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ShowServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :---: | :--- | :--- | :--- | :--- | :---: |
| TC_NG_01 | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập (`BR-AUTH-01`) | `session == null` | Forward về `/WEB-INF/views/login.jsp` | Gọi `forward(req, resp)` đúng 1 lần, không redirect | **Pass** |
| TC_NG_02 🔶 | `regression` | `LoginServlet.doGet` khi đã đăng nhập phải redirect `/shows` (`BR-AUTH-01`, `R-02`) | `session.getAttribute("currentUser") != null` | `sendRedirect("/shows")`, không forward `login.jsp` | **Không gọi `sendRedirect("/shows")`**, vẫn forward `login.jsp` (`BUG_AUTH_01`) | **Fail** |
| TC_NG_03 | `smoke`, `regression` | `LoginServlet.doPost` đăng nhập hợp lệ (`BR-AUTH-01`) | `authService.login` trả `User(admin)` | Lưu `currentUser` vào Session & `sendRedirect("/shows")` | Set `currentUser` và `sendRedirect("/shows")` thành công | **Pass** |
| TC_NG_04 | `regression` | `LoginServlet.doPost` sai thông tin & tài khoản bị khóa (`BR-AUTH-02`) | `login` trả `null` / ném `IllegalStateException` | Set `error` & forward `/WEB-INF/views/login.jsp` | Set đúng `error` và forward `login.jsp` cho cả 2 nhánh | **Pass** |
| TC_NG_05 | `smoke`, `regression` | `RegisterServlet.doPost` đăng ký thành công (`BR-AUTH-04`) | `authService.register` thành công | Set `success` & forward `/WEB-INF/views/login.jsp` | Set đúng `success` và forward `login.jsp` | **Pass** |
| TC_NG_06 | `regression` | `RegisterServlet.doPost` lỗi validation giữ lại input (`BR-AUTH-03`) | `register` ném `IllegalArgumentException` | Set `error`, giữ `username`/`email`, forward `register.jsp` | Giữ đúng `username`/`email` và forward `register.jsp` | **Pass** |
| TC_NG_07 | `smoke`, `regression` | `LogoutServlet.doGet` hủy Session và chuyển hướng (`BR-AUTH-05`) | `session != null` | Gọi `session.invalidate()` & `sendRedirect("/login")` | Gọi `invalidate()` 1 lần và `sendRedirect("/login")` | **Pass** |
| TC_NG_08 | `regression` | `LogoutServlet.doPost` khi chưa có Session (`BR-AUTH-05`) | `session == null` | Không lỗi NPE, `sendRedirect("/login")` | Không ném lỗi, redirect `/login` sạch sẽ | **Pass** |
| TC_NG_09 | `smoke`, `regression` | `ShowServlet.doGet` & `doPost` chặn truy cập chưa đăng nhập (`BR-SHOW-01`) | `session == null` | `sendRedirect("/login")`, không gọi `ShowService` | Cả `doGet`/`doPost` đều redirect `/login`, `verifyNoInteractions(showService)` | **Pass** |
| TC_NG_10 | `regression` | `ShowServlet.doGet` tìm kiếm theo `keyword` & liệt kê tất cả (`BR-SHOW-08`) | Session có `currentUser`, `keyword="Sci-Fi"` / `null` | Gọi `search("Sci-Fi")` / `findAll()`, forward `shows.jsp` | Gọi đúng `search`/`findAll` và forward `shows.jsp` | **Pass** |
| TC_NG_11 | `regression` | `ShowServlet.doPost` thực hiện create, update, delete (`BR-SHOW-07`) | Session có `currentUser`, `id=""` / `id="1"` / `action="delete"` | Gọi đúng `create` / `update` / `delete`, set `success`, forward `shows.jsp` | Khớp cả 3 thao tác CRUD và thông báo `success` | **Pass** |
| TC_NG_12 | `regression` | `ShowServlet.doPost` lỗi định dạng số `ticketPrice`/`seats` (`BR-SHOW-04, 05`) | Session có `currentUser`, `ticketPrice="abc"` | Set `error="Giá vé và số ghế phải là số hợp lệ"`, forward `shows.jsp` | Bắt lỗi `NumberFormatException`, set đúng `error` | **Pass** |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `shows.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| TC_SE_01 | Đăng ký tài khoản mới thành công bằng dữ liệu động (`BR-AUTH-04`) | Mở `/register` → nhập `reg_<6số>`, `reg_<6số>@test.com`, `Pass123`, `Pass123` → bấm `#btn-register` | Chuyển trang đăng nhập, hiển thị `#success-msg` | Chuyển `login.jsp`, hiện `#success-msg` + chụp `PASS_*.png` | **Pass** |
| TC_SE_02 | Đăng ký thất bại khi xác nhận mật khẩu không khớp (`BR-AUTH-03`) | Mở `/register` → nhập `Pass123` / `Pass999` → bấm `#btn-register` | Hiển thị `#error-msg` và giữ nguyên `#username`, `#email` | Hiện `#error-msg` & giữ nguyên input + chụp `PASS_*.png` | **Pass** |
| TC_SE_03 | Đăng nhập thành công trên trình duyệt (`BR-AUTH-01`) | Mở `/login` → nhập `admin` / `Admin123` → bấm `#btn-login` | Chuyển hướng `/shows`, hiển thị `#welcome-user` chứa `"admin"` | Vào `/shows`, hiển thị `"Xin chào, admin"` + chụp `PASS_*.png` | **Pass** |
| TC_SE_04 | Đăng nhập thất bại khi sai mật khẩu & tài khoản bị khóa (`BR-AUTH-02`) | Mở `/login` → thử `admin`/`WrongPass1` và `locked`/`Locked123` | Ở lại `/login`, hiển thị `#error-msg` (`"Tài khoản đã bị khóa"`) | Hiển thị đúng lỗi cho cả 2 tài khoản + chụp `PASS_*.png` | **Pass** |
| TC_SE_05 | Đăng xuất và chặn truy cập trực tiếp `/shows` (`BR-AUTH-05`, `BR-SHOW-01`) | Đăng nhập `admin` → bấm `#btn-logout` → mở trực tiếp `/shows` | Chuyển hướng `/login` ở cả 2 bước | Hủy phiên & chặn truy cập trực tiếp `/shows` + chụp `PASS_*.png` | **Pass** |
| TC_SE_06 | Thêm suất chiếu mới thành công (mã động, UTF-8) (`BR-SHOW-02..06`) | Đăng nhập `admin` → nhập `MV-<6số>`, `"Lật Mặt 7"`, `95000`, `120`, `"Gia đình"` → bấm `#btn-save` | Hiển thị `#success-msg`, bảng `#show-table` có dòng `MV-<6số>` | Lưu & hiển thị đúng UTF-8 `"Lật Mặt 7"` + chụp `PASS_*.png` | **Pass** |
| TC_SE_07 | Thêm suất chiếu thất bại khi trùng mã `MV-001` (`BR-SHOW-02`) | Đăng nhập `admin` → nhập `#code="MV-001"` → bấm `#btn-save` | Hiển thị `#error-msg` chứa `"Mã suất chiếu đã tồn tại"` | Hiện lỗi trùng mã, không tạo trùng dòng + chụp `PASS_*.png` | **Pass** |
| TC_SE_08 | Sửa suất chiếu vừa tạo thành công (`BR-SHOW-07`) | Tạo `MV-<6số>` → bấm `#btn-edit-{id}` → sửa `#title`, `#ticketPrice` → bấm `#btn-save` | Hiển thị `#success-msg`, cập nhật đúng dòng hiện có | Cập nhật đúng 1 dòng `MV-<6số>` + chụp `PASS_*.png` | **Pass** |
| TC_SE_09 | Xóa suất chiếu vừa tạo thành công (`BR-SHOW-07`) | Tạo `MV-<6số>` → bấm `#btn-delete-{id}` | Hiển thị `#success-msg`, dòng `MV-<6số>` biến mất khỏi `#show-table` | Xóa thành công khỏi bảng + chụp `PASS_*.png` | **Pass** |
| TC_SE_10 🔶 | Tìm kiếm suất chiếu theo từ khóa `"Dune"` trên UI (`BR-SHOW-08`, `R-03`) | Đăng nhập `admin` → nhập `"Dune"` vào `#search-input` → bấm `#btn-search` | `#show-table` chỉ còn đúng 1 dòng `MV-002` (`Dune Part Two`) | **Trả đủ 5 dòng `[MV-001..MV-005]`** do lệch param `q` vs `keyword` (`BUG_SHOW_01`) + `FAILED_*.png` | **Fail** |

---

## 5. Bảng Tổng Hợp Trình Bày / Bảo Vệ (4 Cột)

| Báo cáo / Trình bày | JUnit 5 | TestNG | Selenium 4 (POM) |
| :--- | :--- | :--- | :--- |
| **Testcase** | **29 TC** (`TC_JU_01` – `TC_JU_29`, 59 lượt chạy parameterized, gồm `TC_JU_28 🔶`) | **12 TC** (`TC_NG_01` – `TC_NG_12`, gồm **5 `smoke`** & `TC_NG_02 🔶`) | **10 TC** (`TC_SE_01` – `TC_SE_10`: `/register` 2, `/login` 3, `/shows` 5, gồm `TC_SE_10 🔶`) |
| **Các class đã code** | `AuthServiceTest.java`, `ShowServiceTest.java`, `TicketPricingServiceTest.java` | `LoginServletTestNG.java`, `RegisterServletTestNG.java`, `LogoutServletTestNG.java`, `ShowServletTestNG.java`, `ServletExtentListener.java`, `testng.xml` | `BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ShowsPage.java`, `DriverManager.java`, `DataGenerator.java`, `SeleniumReportExtension.java`, `BaseUiTest.java`, `RegisterSeleniumTest.java`, `LoginSeleniumTest.java`, `ShowCrudSeleniumTest.java` |
| **Kết quả & Report** | `mvn -B test -Pjunit`: **28 Pass / 1 Fail** (`58/59` lượt chạy, bắt `BUG_PRICE_01`) + Surefire Report (`target/surefire-reports/`) | `smoke`: **5/5 Pass** · Full `mvn -B test -Ptestng`: **11 Pass / 1 Fail** (bắt `BUG_AUTH_01`) + TestNG HTML (`emailable-report.html`, `index.html`) + `reports/extent-testng-report.html` | `mvn -B test -Pselenium -Dbrowser=edge -Dheadless=true`: **9 Pass / 1 Fail** (bắt `BUG_SHOW_01`) + `reports/extent-selenium-report.html` (nhúng ảnh Base64) + 10 ảnh trong `screenshots/` (`9 PASS_`, `1 FAILED_`) |
