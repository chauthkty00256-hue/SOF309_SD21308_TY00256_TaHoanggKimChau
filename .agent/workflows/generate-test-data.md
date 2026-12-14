---
description: Sinh bộ dữ liệu kiểm thử có cấu trúc, cụ thể, unique và traceable (Positive, Negative, BVA, Edge/Security) ở dạng Bảng Markdown, JSON mock-data, CSV, @CsvSource hoặc @DataProvider.
skills:
  - test-data-generator
---

> **BẮT BUỘC (MANDATORY SKILL):** Bạn PHẢI nạp và đọc kỹ `.agent/skills/test-data-generator/SKILL.md` và `.agent/rules/qa_core_standards.md` trước khi thực hiện.

# Quy Trình Sinh Dữ Liệu Kiểm Thử (`/generate-test-data`)

## Các bước thực hiện

### Bước 1: Xác định đối tượng & Định dạng đầu ra
- Đọc ràng buộc trường dữ liệu trong `docs/SPECIFICATIONS.md` (hoặc tài liệu người dùng chỉ định).
- Xác định phạm vi (Module/Form/Entity) và định dạng mong muốn:
  - Bảng Markdown Dữ liệu nền (`docs/TEST_CASES.md`)
  - File JSON (`mock-data/<project>-mock-data.json`)
  - Dữ liệu Data-Driven cho Automation (`@CsvSource` JUnit 5, `@DataProvider` TestNG, hoặc CSV/JSON cho Playwright)

### Bước 2: Sinh đủ 4 nhóm dữ liệu (Unique & Traceable)
- **Positive:** Tài khoản đầy đủ các vai trò + dữ liệu hợp lệ theo đúng đặc tả.
- **Negative:** Rỗng, `null`, khoảng trắng, sai định dạng, trùng lặp biến thể (`0...` vs `+84...`), sai MIME.
- **Boundary (`BVA`):** Đúng các mốc `min-1`, `min`, `max`, `max+1`.
- **Edge & Security:** Tiếng Việt có dấu/UTF-8, XSS, SQLi, tài khoản tách riêng cho Rate Limit (`ratelimit_<case>_<ts>`).

### Bước 3: Xuất & Kiểm tra tính nhất quán
- Đảm bảo 100% giá trị đều cụ thể, không có placeholder chung chung, không trùng lặp và khớp hoàn toàn với các quy tắc `BR-x.y` trong `docs/SPECIFICATIONS.md`.
