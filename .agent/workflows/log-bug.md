---
description: Phân tích lỗi phát hiện trong quá trình kiểm thử (manual, Unit Test, Selenium/Playwright hoặc review tài liệu/code) và ghi nhận Bug Report chuẩn hóa vào docs/BUG_REPORTS.md.
skills:
  - bug-reporting
---

> **BẮT BUỘC (MANDATORY SKILL):** Bạn PHẢI nạp và đọc kỹ `.agent/skills/bug-reporting/SKILL.md` cùng `.agent/rules/test_artifacts_format.md` trước khi thực hiện.

# Quy Trình Ghi Nhận Báo Cáo Lỗi (`/log-bug`)

## Các bước thực hiện

### Bước 1: Thu thập & Đối chiếu đặc tả
- Đọc mô tả lỗi, log/stacktrace, HTTP response hoặc ảnh chụp (`screenshots/FAILED_*.png`) mà người dùng cung cấp.
- Đối chiếu với `docs/SPECIFICATIONS.md` và `docs/TEST_CASES.md` để xác định chính xác `TC_<MODULE>_<XX>` và mã `BR / NFR / R-xx` bị vi phạm.

### Bước 2: Phân loại & Cấp mã lỗi
- Đánh giá `Severity` (`Critical` / `High` / `Medium` / `Low`) và `Priority` (`P1` / `P2` / `P3`).
- Kiểm tra `docs/BUG_REPORTS.md` (nếu đã có) để cấp ID tiếp theo `BUG_<MODULE>_<XX>`.

### Bước 3: Ghi Bug Report & Đề xuất đồng bộ trạng thái
- Ghi đầy đủ vào `docs/BUG_REPORTS.md` theo đúng mẫu chuẩn (Tiêu đề `[Module] ...`, bảng thuộc tính, Preconditions, Steps, Test Data, Actual vs Expected, Evidence, Ghi chú kỹ thuật).
- Nếu thiếu thông tin tái hiện → đánh dấu rõ `[CẦN BỔ SUNG]`.
- Đề xuất cập nhật trạng thái `Fail` cho `TC_<MODULE>_<XX>` tương ứng trong `docs/TEST_CASES.md`.
