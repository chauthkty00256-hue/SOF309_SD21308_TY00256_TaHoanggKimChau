---
description: Sinh nhanh bộ Test Case chi tiết theo từng module (Mode QUICK — 1 lượt) vào docs/TEST_CASES.md theo bảng 10 cột chuẩn, phủ EP/BVA/DT/ST/EG/SEC, 15 loại Field Validation, Self-Quality Gate 6 tiêu chí và đồng bộ testcase.md.
skills:
  - rbt-test-case-design
  - test-data-generator
---

> **BẮT BUỘC (MANDATORY SKILL):** Bạn PHẢI nạp và đọc kỹ `.agent/skills/rbt-test-case-design/SKILL.md` (dùng **Mode QUICK**), `.agent/skills/rbt-test-case-design/references/field-validation-checklist.md` và `.agent/rules/test_artifacts_format.md` trước khi bắt đầu.

# Quy Trình Sinh Test Case Nhanh Theo Module (`/generate-test-cases`)

## Cách gọi
- `/generate-test-cases <TÊN_MODULE>` (VD: `/generate-test-cases AUTH`, `/generate-test-cases REG`) — khuyên dùng để tiết kiệm token và đạt độ sâu cao nhất.
- `/generate-test-cases ALL` — sinh tuần tự theo từng module trong `docs/SPECIFICATIONS.md`.

## Các bước thực hiện

### Bước 1: Nạp ngữ cảnh, Kiểm tra mã ID & Định mức tối thiểu
- Đọc `docs/SPECIFICATIONS.md` và `docs/TEST_PLAN.md` (nếu có) để nắm nghiệp vụ và **định mức số lượng Test Case tối thiểu** theo công cụ/class/luồng (nếu Project Contract có quy định).
- Đọc `docs/TEST_CASES.md` (nếu đã tồn tại) để nắm ID `TC_<MODULE>_<XX>` lớn nhất hiện có và bảo toàn các phân hệ đã viết; đọc `testcase.md` ở thư mục gốc (nếu dự án có sẵn) để nắm cấu trúc cột và quy ước ID gốc.
- Nếu phát hiện yêu cầu của module quá mơ hồ (`AMB-XX` mức `🔴 High` chưa chốt) → thông báo rõ và đề xuất chuyển sang `/generate-test-cases-rbt`.

### Bước 2: Thiết kế kịch bản đa kỹ thuật & Field-Level Validation
Với module mục tiêu, sinh đủ các nhóm ca:
1. **Positive (`EP`)**: Happy Path cho mọi vai trò và phương thức hợp lệ.
2. **Field-Level Validation (`EP`, `BVA`)**: Áp dụng checklist 15 loại trường — **KHÔNG gộp nhiều trường lỗi vào 1 TC** khi đặc tả quy định thông báo riêng cho từng trường; kiểm tra biên `min-1 / min / max / max+1`.
3. **Decision Table & State Transition (`DT`, `ST`)**: Tổ hợp nhiều điều kiện và chuyển đổi trạng thái hợp lệ/bị cấm.
4. **Error Guessing & Advanced Non-Functional (`EG`)**: Trùng lặp biến thể, `null`, double-submit, UTF-8/tiếng Việt có dấu, session timeout.
5. **Security & RBAC (`SEC`)**: Guest, truy cập chéo vai trò, cô lập dữ liệu chi nhánh/tenant, rate limit, chống dò tài khoản, file giả MIME.
6. **Giả thuyết lỗi (`🔶`)**: Đánh dấu `🔶` sau ID cho các ca kiểm tra rủi ro `R-xx`.

### Bước 3: Chạy Self-Quality Gate 6 tiêu chí, Ghi `docs/TEST_CASES.md` & Đồng bộ `testcase.md`
- Kiểm tra đủ **6 tiêu chí Self-Quality Gate**:
  1. Unique TC ID (khớp quy ước dự án).
  2. Steps ↔ Expected rõ ràng, kiểm chứng được.
  3. Concrete & Regex-Safe Test Data (0 placeholder, khớp regex/max-length).
  4. Field-Level Coverage.
  5. Traceability 100% `BR/NFR/R-xx` & gắn đúng `P · Kỹ thuật · Tầng`.
  6. **Scope & Quota Coverage:** Phủ đủ mọi class/endpoint/luồng trong phạm vi và đạt/vượt định mức tối thiểu (Unit, API/Servlet, `smoke`, UI từng luồng) nếu dự án có quy định.
- Ghi/cập nhật vào `docs/TEST_CASES.md` đúng **bảng 10 cột chuẩn** (kèm Header, Bảng cách đọc, Bảng dữ liệu nền nếu tạo mới).
- Nếu dự án có sẵn file `testcase.md` ở thư mục gốc, **đồng bộ đầy đủ các ca sang `testcase.md`** (giữ nguyên khung cột và quy ước ID gốc của `testcase.md`) và cập nhật **Bảng Tổng Hợp 4 cột** theo `.agent/rules/test_artifacts_format.md`.

### Bước 4: Báo cáo độ phủ, Định mức & Truy vết
- Trả về tóm tắt: Tổng số ca vừa sinh, `Positive / Negative`, `P1 / P2 / P3`, phân bổ tầng (`Unit / Integ / API / UI / Manual`), đối chiếu với định mức tối thiểu (nếu có), xác nhận độ phủ `BR/NFR/R-xx` và kết quả Self-Quality Gate 6/6.
