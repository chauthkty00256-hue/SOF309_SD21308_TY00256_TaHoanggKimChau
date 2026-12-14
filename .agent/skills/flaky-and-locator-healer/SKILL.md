---
name: flaky-and-locator-healer
description: >-
  Chẩn đoán test thất bại hoặc chập chờn (Flaky Test), phân tích log & ảnh screenshots/FAILED_*.png,
  inspect DOM thật để chữa locator hỏng theo locator_strategy.md và phân biệt rõ lỗi script với lỗi thật của ứng dụng.
  Sử dụng khi test automation bị FAIL, TimeoutException, NoSuchElementException, StaleElementReferenceException hoặc chạy không ổn định.
---

# Kỹ Năng Chẩn Đoán Flaky Test & Chữa Locator Hỏng (Flaky & Locator Healer)

## Mục tiêu
Tìm đúng nguyên nhân gốc rễ (Root Cause) khi Automation Test bị FAIL hoặc chạy chập chờn — chữa dứt điểm lỗi script theo chuẩn POM/Wait/Locator, hoặc cô lập chính xác lỗi ứng dụng để báo Bug Report.

## Quy trình chẩn đoán 5 bước

### Bước 1: Đọc bằng chứng thực tế
1. Đọc stacktrace lỗi chính xác tại `target/surefire-reports/` hoặc output terminal.
2. Xem ảnh chụp lỗi tương ứng tại `screenshots/FAILED_<Class>_<method>_<timestamp>.png` (nếu là UI test).
3. Kiểm tra xem lỗi xảy ra ở bước Setup/Auth, bước tương tác UI (Locator/Wait), hay bước Assertion.

### Bước 2: Phân loại gốc rễ (Root Cause Classification)
| Triệu chứng | Nguyên nhân điển hình | Hướng xử lý chuẩn |
| :--- | :--- | :--- |
| `NoSuchElementException` / `TimeoutException` | Locator đổi, trang chưa load xong, modal chưa mở, thiếu scroll hoặc popup trình duyệt che | Inspect DOM thật → cập nhật locator theo `.agent/rules/locator_strategy.md` + dùng `WebDriverWait` |
| `StaleElementReferenceException` | DOM re-render sau AJAX/SPA update | Re-locate bằng `By` bên trong `waitVisible/waitClickable`, không lưu cache `WebElement` lâu |
| `ElementClickInterceptedException` | Overlay/loading spinner/toast che nút bấm | Chờ `invisibilityOfElementLocated` của overlay trước khi click; chỉ dùng `jsClick` làm giải pháp cuối |
| Dữ liệu rỗng sau `sendKeys` | Chrome password bubble chiếm focus hoặc input bị mask | Tắt password manager trong `DriverManager` + dùng hàm `BasePage.type()` có verify `value` |
| Pass khi chạy lẻ, Fail khi chạy cả suite | Bẩn dữ liệu mock JSON, khóa Rate Limit dùng chung, hoặc chia sẻ state | Cô lập mock data sang `target/test-mock-data/`, dùng tài khoản riêng cho Rate Limit |
| `AssertionError` trên dữ liệu/hành vi đúng đặc tả | **Lỗi thật của ứng dụng (Application Defect)** | **KHÔNG sửa assertion để ép Pass!** Ghi nhận bằng `/log-bug` vào `docs/BUG_REPORTS.md` |

### Bước 3: Sửa có kỷ luật & Kiểm chứng ổn định
1. Chỉ sửa tối đa **3 vòng lặp Self-Fix**; nếu quá 3 lần vẫn FAIL → dừng lại trình bày phân tích rõ ràng để người dùng quyết định.
2. Sau khi sửa xong lỗi script, chạy lại test **ít nhất 2 lần liên tiếp** để xác nhận hết flaky.
3. Dọn toàn bộ file debug/log tạm trước khi kết thúc.
