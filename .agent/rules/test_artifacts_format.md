---
trigger: always_on
description: Định dạng chuẩn cho Bảng Test Case 10 cột, Automation Metadata, Self-Quality Gate 6 tiêu chí, Test Plan 7 mục, Bug Report và Bảng tổng hợp 4 cột đa nền tảng.
---

# Quy Chuẩn Định Dạng Tài Liệu Kiểm Thử (Test Artifacts Format)

## 1. Cấu trúc chuẩn `docs/TEST_CASES.md`

### 1.1. Phần mở đầu bắt buộc
1. **Header tổng quan:** Dự án, tài liệu tham chiếu (`docs/SPECIFICATIONS.md`, `docs/TEST_PLAN.md`), giai đoạn/môi trường, tổng số ca, ngày cập nhật.
2. **Bảng "Cách đọc bảng"**: giải thích `BR / NFR`, `P · Kỹ thuật · Tầng`, ký hiệu `🔶`, quy ước dữ liệu mẫu.
3. **Bảng "Dữ liệu nền (Baseline Test Data)"**: Tài khoản theo vai trò, thực thể nghiệp vụ, mã khuyến mãi/OTP (ghi rõ trạng thái nếu đang ở giai đoạn đặc tả chưa có dữ liệu mẫu).

### 1.2. Bảng Test Case chuẩn 10 cột
Mỗi phân hệ nằm trong một mục `## <STT>. <TÊN PHÂN HỆ> (<N> CA)` với đúng 10 cột:

| Test Case ID | Chức năng | Mô tả ca kiểm thử | Loại | Các bước thực hiện | Dữ liệu kiểm thử | Kết quả mong đợi | BR / NFR | P · Kỹ thuật · Tầng | Trạng thái |
| :---: | :---: | :--- | :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| **TC_AUTH_01** | Đăng nhập | Mô tả điều kiện & mục tiêu ca | Positive | 1. Bước 1<br>2. Bước 2<br>3. Bước 3 | Dữ liệu cụ thể (không placeholder) | Kết quả quan sát được (UI/API/DB/Session/Thông báo) | BR-2.1B | P1 · EP · Unit, UI | Chưa chạy |

#### Giá trị chuẩn trong bảng:
- **Loại:** `Positive` | `Negative` | `Positive / Negative`
- **Ưu tiên (`P`):**
  - `P1` (`@Smoke`, `@CriticalPath`): Bắt buộc đạt, luồng cốt lõi, bảo mật/RBAC, chặn phát hành.
  - `P2` (`@Regression`, `@Boundary`): Hồi quy quan trọng, giá trị biên, quy tắc phụ.
  - `P3`: Chấp nhận rủi ro thấp / ca biên hiếm gặp / giao diện phụ.
- **Kỹ thuật:** `EP` (Phân vùng tương đương) · `BVA` (Giá trị biên) · `DT` (Bảng quyết định) · `ST` (Chuyển trạng thái) · `EG` (Đoán lỗi) · `SEC` (Bảo mật/RBAC)
- **Tầng thực thi (Auto Type):** `Unit` | `Integ` | `UI` | `API` | `Manual` | `Tĩnh` (có thể kết hợp, VD: `Unit, UI`).
- **Trạng thái:** `Chưa chạy` | `Pass` | `Fail` | `Blocked` | `Skip`

> **Tùy chọn mở rộng khi cần xuất Excel / Google Sheets / Jira:** Có thể sinh thêm bản tóm tắt ánh xạ `TC ID | Automatable (Yes/No/Partial) | Auto Type (Unit/API/UI/N/A) | Tags (@Smoke, @Regression, @Security, @Boundary)` cuối tài liệu để nạp thẳng sang Automation hoặc công cụ quản lý test.

### 1.3. Self-Quality Gate 6 Tiêu Chí (Bắt buộc tự kiểm trước khi xuất Test Cases)
1. **Unique TC ID:** Không trùng ID, đúng quy ước `TC_<MODULE>_<XX>` (hoặc quy ước sẵn có của dự án đích).
2. **Steps ↔ Expected rõ ràng:** Mỗi bước thực hiện cụ thể, tái lập được, kết quả mong đợi kiểm chứng được (measurable).
3. **Concrete & Regex-Safe Test Data:** 100% dữ liệu kiểm thử là giá trị cụ thể, không có placeholder chung chung, khớp regex & `min..max` đặc tả.
4. **Field-Level Validation Coverage:** Không gộp validation nhiều trường input khác nhau vào chung 1 TC khi đặc tả quy định thông báo riêng cho từng trường.
5. **Traceability & Automation Ready:** 100% ca có `BR/NFR/R-xx` và gắn đúng `P · Kỹ thuật · Tầng`.
6. **Scope & Quota Coverage:** Phủ đủ 100% class/module/endpoint/luồng trong phạm vi và đạt đủ định mức số lượng tối thiểu theo từng công cụ/nhóm (VD số TC Unit, API/Servlet, `smoke`, UI từng luồng) nếu tài liệu dự án hoặc Test Plan có quy định.

---

## 2. Cấu trúc chuẩn `docs/TEST_PLAN.md` (7 Mục — Chuẩn IEEE 829)
1. **Mục tiêu kiểm thử** (Chức năng, Unit Test, API/Servlet Test, UI Automation POM, RBAC, CI/CD)
2. **Phạm vi kiểm thử** (`2.1 Trong phạm vi — In-Scope`, `2.2 Ngoài phạm vi — Out-of-Scope`)
3. **Chiến lược kiểm thử** (Bảng: Loại kiểm thử | Phương pháp & Kỹ thuật | Công cụ / Tầng thực thi)
4. **Tiêu chí Vào / Ra / Tạm dừng & Tiếp tục** (`Entry`, `Exit`, `Suspension / Resumption Criteria`)
5. **Môi trường & Dữ liệu kiểm thử** (Bảng so sánh Local vs CI/CD + Dữ liệu mẫu chuẩn)
6. **Quản lý Rủi ro & Biện pháp giảm thiểu** (Bảng: `Mã rủi ro (R-xx) | Mô tả rủi ro | Mức độ | Biện pháp giảm thiểu`)
7. **Lịch trình & Sản phẩm bàn giao** (Các giai đoạn từ Đặc tả → Test Cases → Unit Test → API/UI Automation → CI/CD & Báo cáo)

---

## 3. Cấu trúc chuẩn Báo cáo Lỗi (`docs/BUG_REPORTS.md`)

```markdown
### BUG_<MODULE>_<XX>: [<Tên Module>] <Mô tả ngắn gọn hiện tượng & điều kiện>

| Thuộc tính | Giá trị |
| :--- | :--- |
| **ID Lỗi** | `BUG_<MODULE>_<XX>` |
| **Severity** | `Critical` / `High` / `Medium` / `Low` |
| **Priority** | `P1` / `P2` / `P3` |
| **Trạng thái** | `Open` / `In Progress` / `Fixed` / `Verified` / `Closed` |
| **Truy vết** | `TC_<MODULE>_<XX>` · `BR-x.y` / `NFR-xx` / `R-xx` |
| **Môi trường** | OS / Trình duyệt / Phiên bản app / Chế độ DB |

- **Điều kiện tiên quyết:** ...
- **Các bước tái hiện:**
  1. ...
  2. ...
- **Dữ liệu kiểm thử:** ...
- **Kết quả thực tế:** ...
- **Kết quả mong đợi:** (trích đúng theo `BR/NFR`)
- **Bằng chứng:** `screenshots/FAILED_...png` / log / HTTP response
- **Ghi chú kỹ thuật (nếu có):** File/dòng code hoặc nguyên nhân nghi ngờ
```

---

## 4. Quy chuẩn đồng bộ `testcase.md` & Bảng Tổng Hợp / Bảo Vệ 4 Cột
Áp dụng cho **cả Mode QUICK lẫn Mode FULL RBT** khi dự án đích có sẵn file `testcase.md` ở thư mục gốc (hoặc yêu cầu bảng tổng hợp theo công cụ):
1. **Bảo toàn cấu trúc gốc:** Giữ nguyên cấu trúc phần đầu, tên cột và quy ước ID có sẵn của khung `testcase.md` trong dự án đích; đồng bộ đầy đủ toàn bộ các ca đã thiết kế/viết code kèm cột `Trạng thái` thực tế (`Pass` / `Fail` theo kết quả chạy thật, gắn `🔶` với ca bắt bug thật của DEV).
2. **Bảng Tổng Hợp Trình Bày / Bảo Vệ 4 cột** (điều chỉnh tên 3 cột công cụ linh hoạt theo stack thực tế — VD `JUnit 5 | TestNG | Selenium 4`, `Vitest/Jest | Supertest | Playwright`, hoặc `pytest Unit | pytest API | Playwright/Selenium`):

```markdown
| Báo cáo / Trình bày | <Công cụ 1: Unit> (VD: JUnit 5) | <Công cụ 2: API/Servlet> (VD: TestNG) | <Công cụ 3: UI E2E> (VD: Selenium 4) |
| :--- | :--- | :--- | :--- |
| **Testcase** | Số lượng/danh sách TC tầng Unit trong `testcase.md` | Số lượng/danh sách TC (ghi rõ số `smoke`) | Số lượng/danh sách TC UI theo từng luồng |
| **Các class/file đã code** | `*ServiceTest.java` (hoặc `*.unit.test.ts`) | `*ServletTestNG.java` + `testng.xml` (hoặc `*.api.test.*`) | `*Page.*` + `*Test.*` (POM) |
| **Kết quả & Report** | Kết quả chạy Unit + Surefire / Vitest / pytest Report | Kết quả chạy `smoke` & full + TestNG/Extent/Excel Report | Kết quả chạy UI + Extent/HTML/Excel Report & Screenshots |
```
