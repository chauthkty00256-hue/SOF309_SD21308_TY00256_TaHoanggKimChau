---
name: test-data-generator
description: >-
  Sinh dữ liệu kiểm thử có cấu trúc, cụ thể, unique, traceable và khớp regex/max-length (Positive, Negative,
  Boundary, Edge/Security) cho Manual Test Cases lẫn Automation Data-Driven Testing đa stack (JSON, CSV,
  @CsvSource, @DataProvider, test.each, pytest parametrize). Sử dụng khi cần tạo bộ dữ liệu test hoặc cô lập dữ liệu kiểm thử.
---

# Kỹ Năng Sinh Dữ Liệu Kiểm Thử (Test Data Generator)

## Mục tiêu
Tạo bộ dữ liệu kiểm thử **cụ thể, duy nhất (unique), dễ truy vết (traceable), khớp regex/độ dài của đặc tả và cô lập an toàn** — loại bỏ hoàn toàn các placeholder chung chung và tránh làm bẩn/khóa tài khoản mẫu khi chạy lặp lại hoặc trên CI/CD.

## Quy chuẩn định dạng dữ liệu động (Constraint-First & Traceable Pattern)
Luôn kiểm tra **Regex** và **Max-Length (`min..max`)** trong `docs/SPECIFICATIONS.md` trước khi chọn mẫu:
1. **Dạng đầy đủ (cho Email, Text dài không bó hẹp độ dài):**
   ```text
   Format: <prefix>_<testName>_<yyyyMMddHHmmss>_<rand>
   ```
   - **Email:** `auto_<testName>_<timestamp>@test.com` (VD: `auto_reg_20261211183000@test.com`)
2. **Dạng rút gọn (bắt buộc khi trường có Regex hoặc Max-Length chặt — VD mã `^[A-Z0-9-]{3,15}$` hay username ≤ 20 ký tự):**
   - **Mã thực thể (Code/ID):** `<PREFIX>-<6 số cuối timestamp>` (VD: `BK-482910`, dài 9 ký tự, khớp `^[A-Z0-9-]{3,15}$`)
   - **Username ngắn:** `u_<6 số cuối timestamp>` hoặc `usr_<6 số>` (dài 8–10 ký tự)
3. **Các mẫu chuẩn khác:**
   - **SĐT VN hợp lệ:** Đầu số `03/05/07/08/09` đủ 10 số + biến thể `+84...` / `84...` để kiểm tra chuẩn hóa
   - **Mật khẩu mạnh mẫu:** `Test@1234` (đủ chữ hoa, chữ thường, số, ký tự đặc biệt, ≥ 8 ký tự)
   - **Tài khoản Rate Limit tách riêng:** `ratelimit_<case>_<timestamp>` (tuyệt đối không dùng tài khoản mẫu chính `admin`, `student`...)

## 4 nhóm dữ liệu bắt buộc phủ
1. **Positive (Happy Path):** Hợp lệ theo từng vai trò (Admin, User/Student, Manager, Staff...) và từng phương thức nhập.
2. **Negative:** Rỗng (`""`), `null`, chỉ khoảng trắng (`"   "`), sai định dạng email/SĐT/ngày/regex, sai loại tệp MIME, trùng bản ghi đang tồn tại.
3. **Boundary (`BVA`):** Đúng cặp `min - 1`, `min`, `max`, `max + 1` dựa trên đúng số liệu trong `docs/SPECIFICATIONS.md`.
4. **Edge & Security:** Tiếng Việt có dấu, khoảng trắng đầu/cuối, XSS (`<script>alert(1)</script>`), SQLi (`' OR 1=1--`), Open Redirect (`//evil.com/phishing`), file giả magic bytes.

## Định dạng đầu ra linh hoạt & Cô lập dữ liệu
Tùy giai đoạn và stack dự án, xuất đúng định dạng tương ứng:
- **Giai đoạn Manual / Đặc tả:** Bảng Markdown "Dữ liệu nền" (đầu `docs/TEST_CASES.md`) + giá trị cụ thể trong từng dòng test case.
- **Java Unit Test (JUnit 5):** Khối `@CsvSource({ ... })` hoặc `Stream<Arguments>` (kèm nhắc gọi `reset()` In-memory Store trong `@BeforeEach`).
- **Java Servlet / UI (TestNG):** Hàm `@DataProvider`, file JSON `mock-data/*.json` (cô lập sang `target/test-mock-data/`), hoặc `DataGenerator.java`.
- **JS/TS (Vitest / Jest / Playwright):** `test.each([...])` hoặc fixture JSON + helper `dataGenerator.ts`.
- **Python (pytest):** `@pytest.mark.parametrize(...)` hoặc fixture trong `conftest.py`.
