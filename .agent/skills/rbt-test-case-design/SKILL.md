---
name: rbt-test-case-design
description: >-
  Master skill thiết kế Manual Test Cases & Test Scenarios từ docs/SPECIFICATIONS.md và docs/TEST_PLAN.md theo 2 modes:
  QUICK (sinh nhanh 1 lượt cho module rõ ràng) và FULL RBT (quy trình AI-RBT 6 bước có checkpoint Q&A & Traceability).
  Phủ đủ 6 kỹ thuật kiểm thử (EP, BVA, DT, ST, EG, SEC), 15 loại Field-Level Validation, Self-Quality Gate 6 tiêu chí
  và chuẩn bảng 10 cột (đồng bộ testcase.md nếu dự án có sẵn). Sử dụng khi cần thiết kế test case theo module hoặc toàn hệ thống.
---

# Master Skill Thiết Kế Test Case Theo RBT (RBT Test Case Design)

Kết hợp **AI-RBT Framework 2 Modes (Anh Tester)** với **chuẩn bảng 10 cột, truy vết `BR/NFR` và tôn trọng Contract dự án đích**.

> Tham chiếu bảng checklist kiểm tra 15 loại trường nhập liệu và kịch bản phi chức năng nâng cao tại [field-validation-checklist.md](./references/field-validation-checklist.md).

## 1. Hai chế độ hoạt động (Mode Routing)

| Mode | Khi nào sử dụng | Luồng thực thi |
| :--- | :--- | :--- |
| **QUICK** (`/generate-test-cases`) | Module rõ ràng, đã có `docs/SPECIFICATIONS.md`, cần sinh nhanh theo từng module | 1 lượt duy nhất → Xuất bảng 10 cột + Ma trận truy vết + Self-Quality Gate 6 tiêu chí (+ đồng bộ `testcase.md` nếu có) |
| **FULL RBT** (`/generate-test-cases-rbt`) | Dự án/module lớn, yêu cầu phức tạp, còn nhiều điểm mơ hồ, cần đánh giá Risk-Based Testing chặt chẽ | 6 bước tuần tự, **dừng checkpoint** tại Bước 2 (Q&A) và Bước 4 (Review Traceability & Scenarios) |

> Nếu đang chạy **QUICK** nhưng phát hiện đặc tả quá mơ hồ hoặc có mâu thuẫn nghiêm trọng ở luồng cốt lõi → chủ động báo các `AMB-XX` mức `🔴 High` và đề xuất chuyển sang **FULL RBT**.

---

## 2. Mode 1: QUICK — Sinh Test Cases Nhanh Theo Module
1. **Nạp ngữ cảnh:** Đọc `docs/SPECIFICATIONS.md`, `docs/TEST_PLAN.md` (nếu có), `docs/TEST_CASES.md` (để nối tiếp ID không trùng) và `testcase.md` gốc nếu dự án có sẵn.
2. **Phủ đủ 6 kỹ thuật kiểm thử:**
   - **`EP` (Equivalence Partitioning):** Phân vùng hợp lệ & không hợp lệ cho từng vai trò/phương thức đầu vào.
   - **`BVA` (Boundary Value Analysis):** Kiểm tra biên `min - 1`, `min`, `max`, `max + 1` cho mọi giới hạn độ dài, số lượng, khoảng ngày, thời lượng, dung lượng file, rate limit.
   - **`DT` (Decision Table):** Tổ hợp đa điều kiện (khuyến mãi, tính giá, hủy/hoàn tiền, phê duyệt).
   - **`ST` (State Transition):** Chuyển trạng thái hợp lệ và bị cấm trong vòng đời thực thể.
   - **`EG` (Error Guessing):** Trùng lặp biến thể (SĐT `0`/`+84`/`84`, email hoa/thường), `null`, double-submit, xóa bản ghi đang có ràng buộc.
   - **`SEC` (Security & RBAC):** Guest, truy cập chéo vai trò, cô lập chi nhánh/tenant (IDOR), chống dò tài khoản, Open Redirect, Rate Limit, upload file giả MIME.
3. **Phủ Field-Level Validation (15 loại trường):** Tham chiếu [field-validation-checklist.md](./references/field-validation-checklist.md) — **KHÔNG gộp validation nhiều trường vào chung 1 TC** khi đặc tả quy định lỗi riêng.
4. **Phủ Advanced Non-Functional (khi phù hợp ngữ cảnh):** Double Submit/Race Condition, Session Timeout mid-form, UTF-8 Tiếng Việt/Emoji, Keyboard Accessibility, HTTP Status Codes.
5. **Gắn nhãn rủi ro & ưu tiên:**
   - Gắn `🔶` sau `TC_ID` cho các ca xác minh rủi ro `R-xx` hoặc nghi vấn lỗi.
   - Gắn đúng `P1 / P2 / P3`, kỹ thuật (`EP/BVA/DT/ST/EG/SEC`), và tầng thực thi (`Unit / Integ / UI / API / Manual / Tĩnh`).
6. **Chạy Self-Quality Gate 6 tiêu chí** (xem `.agent/rules/test_artifacts_format.md` — gồm kiểm đếm định mức tối thiểu nếu dự án có quy định), ghi vào `docs/TEST_CASES.md` đúng bảng 10 cột chuẩn và **đồng bộ sang `testcase.md`** nếu dự án có sẵn (giữ nguyên khung cột/quy ước ID của `testcase.md`).

---

## 3. Mode 2: FULL RBT — Quy Trình AI-RBT 6 Bước Có Checkpoint
Chạy tuần tự từng bước, **KHÔNG gộp bước**:
1. **Bước 1 — Khởi tạo ngữ cảnh (Context):** Đọc toàn bộ đặc tả (`docs/SPECIFICATIONS.md`, `testcase.md` nếu có), xác nhận tên dự án, vai trò, phạm vi MVP, định mức tối thiểu (nếu có) và dữ liệu nền.
2. **Bước 2 — Phân tích yêu cầu & Q&A (`⏸️ CHECKPOINT 1`):** Liệt kê Happy/Alternate/Exception Paths và các điểm mơ hồ `AMB-01..AMB-XX` (🔴/🟡/🟢) kèm câu hỏi cụ thể. **Dừng chờ người dùng xác nhận/trả lời.**
3. **Bước 3 — Phân rã hệ thống (Decomposition):** Chia rõ Modules / Sub-modules, mã `<MODULE>`, chức năng chính và Dependencies.
4. **Bước 4 — Truy vết & Review Scenarios (`⏸️ CHECKPOINT 2`):** Lập Ma trận `Module ↔ BR/NFR/R-xx`, thực hiện Gap Analysis và liệt kê High-Level Scenarios kèm Risk Level (`🔴 High` / `🟡 Medium` / `🟢 Low`). **Dừng chờ người dùng duyệt phạm vi.**
5. **Bước 5 — Sinh Test Cases chi tiết (RBT Generation):** Áp dụng đủ 6 kỹ thuật + 15 Field Types Validation + Advanced Scenarios, ưu tiên sinh kỹ các module Risk High trước; nếu tổng số ca lớn, chia sinh theo từng Module.
6. **Bước 6 — Chuẩn hóa Bảng 10 Cột, Đồng bộ `testcase.md` & Self-Quality Gate 6 Tiêu Chí:** Ghi vào `docs/TEST_CASES.md`, đồng bộ sang `testcase.md` (nếu dự án có sẵn, giữ nguyên quy ước ID/cột gốc + Bảng tổng hợp 4 cột), đính kèm Tóm tắt độ phủ (`BR/NFR ↔ TC_ID`), kiểm đếm định mức tối thiểu (Scope & Quota Coverage), phân bổ `P1/P2/P3`, phân bổ tầng (`Unit/Integ/UI/API/Manual`) và xác nhận đạt đủ 6/6 tiêu chí Self-Quality Gate.
