---
description: Lập Kế hoạch Kiểm thử tổng thể (docs/TEST_PLAN.md) đầy đủ 7 mục chuẩn IEEE 829 & dự án mẫu SOF309 từ docs/SPECIFICATIONS.md, kèm checkpoint xác nhận phạm vi & rủi ro.
skills:
  - requirement-analysis
---

> **BẮT BUỘC:** Đọc `.agent/rules/qa_core_standards.md` và `.agent/rules/test_artifacts_format.md` trước khi thực hiện.

# Quy Trình Lập Kế Hoạch Kiểm Thử (`/create-test-plan`)

## Các bước thực hiện

### Bước 1: Kiểm tra tài liệu nền
- Đọc `docs/SPECIFICATIONS.md` (và các file bổ sung trong `docs/requirements/` nếu cần).
- Nếu chưa có `docs/SPECIFICATIONS.md`, đề xuất chạy `/analyze-docs` trước để chuẩn hóa `BR/NFR/AMB/R-xx`.

### Bước 2: Đánh giá Phạm vi & Mức độ Rủi ro (`⏸️ CHECKPOINT` khi dự án lớn > 3 module)
- Tổng hợp danh sách Module, đánh giá Risk Level sơ bộ (`🔴 High` / `🟡 Medium` / `🟢 Low`), xác định rõ **In-Scope** vs **Out-of-Scope**.
- Nếu còn `AMB-XX` mức `🔴 High` ảnh hưởng trực tiếp tới phạm vi kiểm thử → liệt kê ngắn gọn để người dùng xác nhận trước khi chốt kế hoạch (hoặc tiếp tục nếu người dùng yêu cầu sinh thẳng bản nháp đầy đủ).

### Bước 3: Soạn `docs/TEST_PLAN.md` đầy đủ 7 mục chuẩn
1. **Mục tiêu kiểm thử** (Chức năng, Unit Test, UI Automation POM, RBAC, CI/CD)
2. **Phạm vi kiểm thử** (`2.1 Trong phạm vi — In-Scope`, `2.2 Ngoài phạm vi — Out-of-Scope`)
3. **Chiến lược kiểm thử** (Bảng ánh xạ Loại kiểm thử ↔ Kỹ thuật `EP/BVA/DT/ST/EG/SEC` ↔ Công cụ / Tầng thực thi)
4. **Tiêu chí Vào / Ra / Tạm dừng & Tiếp tục** (`Entry`, `Exit`, `Suspension / Resumption Criteria` có chỉ số định lượng)
5. **Môi trường & Dữ liệu kiểm thử** (Bảng so sánh Local vs CI/CD + Dữ liệu mẫu chuẩn; đánh dấu `[CẬP NHẬT KHI CÓ SOURCE]` cho phần chưa chốt kỹ thuật)
6. **Quản lý Rủi ro & Biện pháp giảm thiểu** (Bảng đầy đủ `R-01..R-xx`)
7. **Lịch trình & Sản phẩm bàn giao** (Từ Đặc tả → Test Cases → Unit Test → UI POM → CI/CD & Báo cáo)

### Bước 4: Ghi file & Đề xuất bước tiếp theo
- Lưu kết quả vào `docs/TEST_PLAN.md`.
- Báo cáo tóm tắt phạm vi, danh sách rủi ro `R-xx` trọng yếu và đề xuất chạy `/generate-test-cases <MODULE>` (QUICK) hoặc `/generate-test-cases-rbt` (FULL RBT).
