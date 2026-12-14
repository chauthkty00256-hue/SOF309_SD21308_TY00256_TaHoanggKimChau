---
trigger: model_decision
description: Chiến lược chọn và xác minh Locator ổn định cho mọi framework UI Automation (Selenium, Playwright) — áp dụng khi inspect DOM, tạo Page Object hoặc sửa locator hỏng.
---

# Chiến Lược Chọn Locator (Locator Strategy)

> Độ ổn định của locator quyết định tuổi thọ của Automation Framework. Tuyệt đối KHÔNG chọn phần tử dựa trên cấu trúc DOM thuần trang trí hoặc class CSS sinh tự động.

## 1. Thứ tự ưu tiên Locator (Từ cao xuống thấp)

### Với Selenium WebDriver (Java — Stack chuẩn SOF309)
1. `By.id("...")` — Nhanh nhất, duy nhất (trừ ID sinh tự động dạng hash).
2. `By.cssSelector("[data-testid='...']")` / `data-test` / `data-qa` — Thuộc tính chuyên dụng cho kiểm thử.
3. `By.name("...")` — Thuộc tính HTML form chuẩn.
4. `By.cssSelector("...")` — Ngắn gọn, tường minh theo thuộc tính ngữ nghĩa (`aria-label`, `type`, `role`).
5. `By.xpath("...")` — Lựa chọn cuối cùng, chỉ dùng XPath tương đối ngắn gọn gắn với thuộc tính/text ổn định.

### Với Playwright (TypeScript/Java — Tùy chọn mở rộng)
1. `getByRole(...)` / `getByLabel(...)` / `getByPlaceholder(...)` (Accessibility / Aria semantic)
2. `getByTestId(...)` (`data-testid`)
3. CSS Selector tường minh (`#id`, `[name='...']`)
4. XPath tương đối (lựa chọn cuối cùng)

## 2. Danh sách NGHIÊM CẤM
- ❌ XPath tuyệt đối phụ thuộc vị trí DOM (`/html/body/div[3]/div[2]/form/div[1]/button`).
- ❌ Class CSS động / hash do framework build sinh ra (`css-1n2xyz-btn`, `sc-bdVaJa`).
- ❌ ID tự sinh thay đổi theo phiên (`ember1234`, `mui-98231`).
- ❌ Chuỗi `nth-child` / `nth-of-type` khi có thuộc tính ngữ nghĩa thay thế.
- ❌ Đoán tên locator mà chưa đọc mã nguồn HTML/JSP/JSX hoặc inspect DOM thật.

## 3. Quy trình xác minh Locator (4 bước bắt buộc)
Trước khi đưa locator vào Page Object class:
1. Xác nhận locator match **đúng 1 phần tử duy nhất** trong phạm vi trang (`count == 1`).
2. Xác nhận phần tử tương tác được thật (không bị che bởi overlay/modal hoặc ẩn `display: none`).
3. Kiểm tra lại sau khi reload/navigate — locator không đổi giá trị.
4. Nếu lấy từ code cũ hoặc tài liệu cũ → **bắt buộc đối chiếu lại DOM hiện tại** (lưu ý các trường hợp đặc biệt như input mật khẩu dùng `type="text"` ẩn bằng CSS).
