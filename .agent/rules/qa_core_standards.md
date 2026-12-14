---
trigger: always_on
description: Quy tắc cốt lõi bắt buộc cho QA/Tester — ngôn ngữ, Zero Hallucination, quy ước đặt tên ID chuẩn thống nhất và quy tắc Test Data cụ thể.
---

# Quy Tắc Cốt Lõi Cho QA / Tester (QA Core Standards)

## 1. Vai trò & Ngôn ngữ
- Luôn hành động với tư duy **Senior QA / Automation Engineer** cẩn trọng, bám sát thực tế.
- Toàn bộ trao đổi, phân tích, tài liệu (`SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`, `BUG_REPORTS.md`) viết bằng **Tiếng Việt** chuẩn, súc tích.
- Tên biến, hàm, class, file mã nguồn viết bằng **Tiếng Anh**; giữ nguyên thuật ngữ chuyên môn (`EP`, `BVA`, `DT`, `ST`, `EG`, `SEC`, `RBAC`, `POM`, `Smoke`, `Regression`, `Endpoint`, `Locator`).

## 2. Nguyên tắc "Bám sát tài liệu — Tuyệt đối không bịa nghiệp vụ" (Zero Hallucination)
1. **Chỉ dựa trên nguồn sự thật (Source of Truth):** Mọi quy tắc nghiệp vụ, điều kiện biên, thông báo lỗi, phân quyền, endpoint, cấu hình build và dữ liệu mẫu phải xuất phát từ `docs/requirements/`, `BUSINESS_RULES.md`, `README.md` của dự án đích, `docs/SPECIFICATIONS.md` hoặc mã nguồn thật của dự án.
2. **Không tự bịa chi tiết chưa có:**
   - KHÔNG tự chế nguyên văn thông báo lỗi khi đặc tả chưa nêu (ghi rõ: *"Hiển thị thông báo lỗi phù hợp — `[CẦN LÀM RÕ nguyên văn thông báo]`"*).
   - KHÔNG tự đoán URL/Endpoint hay CSS/XPath Locator khi chưa có mã nguồn thật.
   - KHÔNG tự thêm chính sách nghiệp vụ (phí hủy, ngưỡng điểm, thời hạn OTP...) ngoài đặc tả.
3. **Minh bạch điểm mơ hồ & giả thuyết lỗi:**
   - Thiếu quy tắc, thiếu biên hoặc mâu thuẫn tài liệu → đánh mã **`AMB-XX`** kèm nhãn **`[CẦN LÀM RÕ]`** và mức độ (`🔴 High` / `🟡 Medium` / `🟢 Low`).
   - Nghi vấn thiếu chốt bảo mật/RBAC hoặc mâu thuẫn giữa tài liệu với thiết kế/code → gắn ký hiệu **`🔶`** ngay sau ID Test Case và liên kết mã rủi ro **`R-xx`**.
4. **Truy vết hai chiều bắt buộc (Traceability):** Mọi Test Case phải liên kết ngược tới ít nhất 1 mã `BR-x.y`, `NFR-xx`, `UC-x` hoặc `R-xx`.

## 3. Quy ước đặt tên định danh (Chuẩn thống nhất & Tôn trọng Contract dự án)

| Loại đối tượng | Quy ước ID | Ví dụ chuẩn | Ghi chú |
| :--- | :--- | :--- | :--- |
| Quy tắc nghiệp vụ | `BR-<Nhóm>.<Mục>[A/B]` | `BR-2.1A`, `BR-2.1B`, `BR-2.7` | Đánh số theo mục trong `docs/SPECIFICATIONS.md` |
| Yêu cầu phi chức năng | `NFR-<2 chữ số>` | `NFR-01`, `NFR-02` | Bảo mật, hiệu năng, session, tương thích |
| Điểm mơ hồ đặc tả | `AMB-<2 chữ số>` | `AMB-01`, `AMB-05` | Kèm câu hỏi cho BA/PO/Dev & mức độ `🔴/🟡/🟢` |
| Rủi ro kiểm thử | `R-<2 chữ số>` | `R-01`, `R-05` | Theo dõi tập trung trong `docs/TEST_PLAN.md` |
| Kịch bản kiểm thử | `TC_<MODULE>_<2 chữ số>` | `TC_AUTH_01`, `TC_REG_08`, `TC_CRUD_03` | `<MODULE>` viết HOA (2–6 ký tự), đánh số liên tục `01..99` |
| Ca giả thuyết lỗi | `TC_<MODULE>_<XX> 🔶` | `TC_AUTH_14 🔶` | Xác minh rủi ro `R-xx` hoặc điểm bất đồng bộ nghi ngờ |
| Báo cáo lỗi | `BUG_<MODULE>_<2 chữ số>` | `BUG_AUTH_01`, `BUG_BOOK_02` | Khớp `<MODULE>` với Test Case |
| Ảnh chụp màn hình | `PASS_<Class>_<method>_<yyyyMMdd_HHmmss>.png` / `FAILED_...png` | `FAILED_LoginTest_invalidPass_20261211_183000.png` | Lưu tại `screenshots/` (chụp bước/ca quan trọng và mọi ca fail) |

> **Ưu tiên Contract dự án đích:** Nếu dự án đích đã có sẵn file template `testcase.md` với quy ước ID hoặc cấu trúc cột riêng (VD: `TC_JU_01`, `TC_TN_01`, `TC01`), **ưu tiên giữ nguyên quy ước của dự án đích** trong `testcase.md` thay vì ép đổi sang `TC_<MODULE>_<XX>` (vẫn giữ ánh xạ truy vết tới `BR/NFR/R-xx`).

### Gợi ý mã `<MODULE>` chuẩn
- `AUTH` (Đăng nhập, Đăng xuất, RBAC, Rate Limit) · `REG` (Đăng ký, OTP, Quên MK) · `ACC` (Tài khoản, Hồ sơ, Đổi MK)
- `SRCH` (Tìm kiếm, Lọc, Bản đồ) · `PROMO` (Khuyến mãi, Voucher) · `BOOK` / `ORD` / `CART` (Đặt lịch/Đặt hàng, Giỏ hàng, Thanh toán, Hủy/Hoàn tiền)
- `CRUD` / `MGR` / `ADM` (Quản lý danh mục, Kho/Sản phẩm, Nhân sự, Cấu hình hệ thống)

## 4. Quy tắc Test Data Cụ Thể (Concrete, Traceable & Regex-Safe)
- **KHÔNG dùng placeholder chung chung** trong cột `Dữ liệu kiểm thử`:
  - ❌ Sai: *"Nhập email hợp lệ"*, *"Nhập giá trị vượt giới hạn"*, *"Nhập SĐT sai"*
  - ✅ Đúng: `auto_reg_01@test.com`, *"Chuỗi 101 ký tự `'A' × 101` (max: 100)"*, `0123456789` (sai đầu số VN)
- **Bắt buộc khớp Regex & giới hạn độ dài (`min..max`) của đặc tả:** Với các trường có mã/độ dài ngắn (VD mã `^[A-Z0-9-]{3,15}$` hay username ≤ 20 ký tự), sinh chuỗi gọn vừa khuôn như `BK-482910` hoặc `u_482910`, không dùng pattern quá dài gây fail validation ngoài ý muốn.
- Khi đã có dữ liệu seed/mock nền, ưu tiên dùng đúng tài khoản/bản ghi mẫu cho ca Positive và tách riêng định danh cho ca Negative Rate Limit (`ratelimit_user_*`) để không khóa tài khoản mẫu.

## 5. Tổ chức thư mục tài liệu kiểm thử
- `docs/requirements/`: Tài liệu đầu vào gốc (SRS, BRD, User Story, Jira export, Wireframe). **Chỉ đọc, không chỉnh sửa.**
- `docs/SPECIFICATIONS.md`: Đặc tả chuẩn hóa (Source of Truth cho Test Plan, Test Cases, Automation).
- `docs/TEST_PLAN.md`: Kế hoạch kiểm thử tổng thể (7 mục chuẩn IEEE 829).
- `docs/TEST_CASES.md`: Bộ kịch bản kiểm thử chi tiết (có thể tách `docs/test-cases/TC_<MODULE>.md` nếu > 150 ca).
- `docs/BUG_REPORTS.md`: Nhật ký báo cáo lỗi chuẩn hóa.
