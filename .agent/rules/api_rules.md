---
trigger: model_decision
description: Quy chuẩn kiểm thử API, HTTP Endpoints & SSR Servlet/Controller (Status Codes, Schema, Auth/RBAC, Rate Limit, Forward/Redirect/Session) — áp dụng khi phân tích spec hoặc viết API/Servlet/Controller test.
---

# Quy Chuẩn Kiểm Thử API, HTTP Endpoints & SSR Servlet (API & Controller Rules)

Áp dụng khi thiết kế Test Case tầng `API` / `Unit` (Servlet/Controller) hoặc viết script kiểm thử bằng TestNG + Mockito, JUnit 5 + Mockito, MockMvc, REST Assured, Supertest, httpx hoặc Playwright API.

## 1. Ma trận HTTP Status Codes bắt buộc kiểm tra
| Nhóm | Status Code | Tình huống kiểm thử tiêu biểu |
| :--- | :---: | :--- |
| Thành công | `200 OK` / `201 Created` / `204 No Content` | Đọc, tạo mới, cập nhật, xóa thành công đúng payload/schema |
| Lỗi đầu vào | `400 Bad Request` / `422 Unprocessable Entity` | Thiếu trường bắt buộc, sai kiểu/định dạng, vi phạm giá trị biên `BVA` |
| Xác thực | `401 Unauthorized` (hoặc redirect `/login` với SSR) | Chưa đăng nhập, token/session hết hạn, sai credentials |
| Phân quyền | `403 Forbidden` | Đúng đăng nhập nhưng sai vai trò (`RoleID`) hoặc truy cập chéo chi nhánh/tenant (IDOR) |
| Không tồn tại | `404 Not Found` | ID không tồn tại hoặc đã bị xóa mềm |
| Xung đột | `409 Conflict` | Trùng Email/Username/Mã/SĐT, trùng khung giờ đặt, thao tác sai trạng thái (`ST`) |
| Chống lạm dụng | `429 Too Many Requests` | Vượt ngưỡng Rate Limit (đăng nhập sai, gửi lại OTP, quên mật khẩu) |
| Lỗi hệ thống | `500` / `503` | Xác nhận hệ thống không để lộ stacktrace nhạy cảm ra response client |

## 2. Nguyên tắc kiểm thử Payload & Bảo mật API
- **Xác minh cả 3 lớp:** HTTP Status Code → JSON Schema / Kiểu dữ liệu trường trả về → Nội dung thông báo/giá trị nghiệp vụ + tác động xuống DB/Store.
- **Không phụ thuộc dịch vụ bên thứ ba thật:** Mock các cổng thanh toán, SMTP, Cloud Storage trong môi trường Unit/CI để test chạy nhanh và ổn định.
- **Kiểm tra dữ liệu nhạy cảm trong Response:** Không bao giờ trả về `passwordHash`, `secretKey`, `apiKey` hay thông tin nội bộ của người dùng khác.
- **Kiểm tra phòng chống tấn công cơ bản:** SQL Injection (`' OR 1=1--`), XSS (`<script>alert(1)</script>`), Open Redirect (`redirect=//evil.com`), và upload file giả MIME / magic bytes.

## 3. Quy chuẩn kiểm thử tầng Server-Side Rendering (Servlet / MVC Controller)
Khi kiểm thử Controller/Servlet trả về HTML/JSP qua mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`:
1. **Xác minh điều hướng (`forward` vs `sendRedirect`):** Kiểm tra chính xác path đích của `request.getRequestDispatcher("...").forward(req, resp)` khi báo lỗi/render view, và `response.sendRedirect("...")` khi thành công (PRG pattern) hoặc bị chặn chưa đăng nhập.
2. **Xác minh dữ liệu truyền qua Request/Session:** Kiểm tra `request.setAttribute("error", ...)` / dữ liệu danh sách trước khi forward, và `session.setAttribute(...)` khi đăng nhập thành công.
3. **Xác minh vòng đời Session (`Logout` / Hết hạn):** Kiểm tra `session.invalidate()` được gọi khi đăng xuất (kèm xử lý an toàn khi `getSession(false)` trả về `null`) và chặn truy cập route bảo vệ khi session trống/sai vai trò RBAC.
4. **Reset trạng thái dùng chung:** Nếu Servlet đọc/ghi `DataStore` in-memory, reset dữ liệu sạch trước mỗi test method (`@BeforeMethod` / `@BeforeEach`).
