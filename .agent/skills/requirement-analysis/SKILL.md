---
name: requirement-analysis
description: >-
  Phân tích tài liệu đặc tả yêu cầu (SRS, BRD, User Story, Jira ticket, API spec, Wireframe/Mockup) trong workspace
  để trích xuất vai trò (RBAC), quy tắc nghiệp vụ (BR/NFR), đặc tả trường dữ liệu, sơ đồ trạng thái, dependencies,
  điểm mơ hồ (AMB-XX kèm mức độ rủi ro) và rủi ro sơ bộ (R-xx), chuẩn hóa thành docs/SPECIFICATIONS.md.
  KHÔNG sinh test cases trong kỹ năng này. Sử dụng khi bắt đầu dự án mới hoặc khi tài liệu yêu cầu thay đổi.
---

# Kỹ Năng Phân Tích Tài Liệu Đặc Tả (Requirement Analysis)

## Mục tiêu
Biến tài liệu yêu cầu đầu vào (SRS, BRD, User Story, Jira export, Mockup) thành bản đặc tả kiểm thử chuẩn hóa **`docs/SPECIFICATIONS.md`** làm nguồn sự thật duy nhất (Source of Truth) — đồng thời phát hiện sớm các điểm mơ hồ (`AMB-XX`) và rủi ro (`R-xx`) trước khi thiết kế Test Plan & Test Cases.

> **Ràng buộc:** Kỹ năng này chỉ tập trung hiểu, phân rã, chuẩn hóa đặc tả và phát hiện lỗ hổng yêu cầu — **KHÔNG sinh Test Cases**.

## Quy trình thực hiện 6 bước

### Bước 1: Kiểm kê & Đọc hiểu tài liệu đầu vào
1. Quét toàn bộ file trong `docs/requirements/` (và thư mục gốc nếu người dùng đặt tài liệu ở đó).
2. Liệt kê rõ danh sách file tìm thấy (tên file, định dạng, phạm vi).
3. Nếu có ảnh mockup/wireframe → đọc và đối chiếu từng màn hình với nội dung văn bản để phát hiện sự không nhất quán (inconsistency).
4. Nếu gặp file nhị phân không đọc được trực tiếp, báo rõ cho người dùng thay vì suy đoán nội dung.

### Bước 2: Trích xuất Tổng quan, Vai trò (RBAC) & Phân rã Module
1. **Tổng quan dự án:** Tên hệ thống, mục tiêu, nền tảng/công nghệ (nếu tài liệu có nêu), phạm vi tích hợp bên ngoài.
2. **Ma trận Vai trò (Roles / RBAC):** Liệt kê từng vai trò (`RoleID` nếu có, tên vai trò, trang chủ mặc định, phạm vi quyền, quy tắc cô lập dữ liệu theo chi nhánh/tenant).
3. **Danh sách Phân hệ / Module:** Ánh xạ từng phân hệ với mã `<MODULE>` viết hoa ngắn gọn (`AUTH`, `REG`, `ACC`, `SRCH`, `PROMO`, `BOOK`/`ORD`, `CRUD`, `ADM`...) và ghi rõ quan hệ phụ thuộc (Dependencies) giữa các module.

### Bước 3: Trích xuất Quy tắc nghiệp vụ (`BR-x.y`) & Đặc tả trường dữ liệu
Với từng chức năng trong mỗi phân hệ:
- Gắn mã quy tắc nghiệp vụ nhất quán (`BR-2.1A`, `BR-2.1B`, ...).
- Trích xuất User Story / Acceptance Criteria (nếu tài liệu theo chuẩn Agile/Jira).
- Lập **Bảng Đặc Tả Trường Dữ Liệu & Validation**:
  `| Trường (Label / Field) | Loại UI / Kiểu | Bắt buộc | Ràng buộc dữ liệu (Min/Max/Regex/Trùng lặp/Mặc định) | Thông báo lỗi (đúng theo tài liệu) |`
- Ghi rõ luồng xử lý chính (Happy Path), luồng thay thế (Alternate Paths), luồng ngoại lệ (Exception Paths) và thứ tự ưu tiên validation.

### Bước 4: Trích xuất Chuyển trạng thái & Yêu cầu phi chức năng (`NFR-xx`)
1. **Ma trận Trạng thái (State Transitions):** Vòng đời các thực thể chính (tài khoản, đơn hàng/đặt lịch, phê duyệt đối tác, khuyến mãi, tồn kho...), nêu rõ chuyển đổi hợp lệ và chuyển đổi bị cấm.
2. **Yêu cầu phi chức năng (`NFR-xx`):** Bảo mật (mã hóa mật khẩu, session timeout, rate limit, chống dò tài khoản, kiểm tra MIME/dung lượng file), hiệu năng, tương thích trình duyệt/UTF-8, giới hạn dịch vụ ngoài.

### Bước 5: Phát hiện Điểm mơ hồ (`AMB-XX`) & Rủi ro sơ bộ (`R-xx`) — Trọng tâm
Rà soát chủ động các cụm từ mơ hồ (*"tùy trường hợp"*, *"tương tự"*, *"v.v."*), thiếu giá trị biên, thiếu thông báo lỗi, thiếu quy định phân quyền, hoặc lệch giữa văn bản và mockup:
- **Bảng Điểm Mơ Hồ (`AMB-XX`):**
  `| Mã | Chủ đề / Vị trí | Câu hỏi cần làm rõ với BA/PO/Dev | Tác động nếu chưa chốt | Mức độ |`
  - Mức độ: `🔴 High` (chặn thiết kế/sai lệch nghiệp vụ cốt lõi) · `🟡 Medium` (thiếu biên/message) · `🟢 Low` (chi tiết UI phụ).
- **Bảng Rủi Ro Sơ Bộ (`R-xx`):**
  `| Mã rủi ro | Mô tả rủi ro | Mức độ (Cao/Trung bình/Thấp) | Hướng kiểm thử / Giảm thiểu |`

### Bước 6: Xuất `docs/SPECIFICATIONS.md` & Tự kiểm tra
- Lưu toàn bộ kết quả vào `docs/SPECIFICATIONS.md`.
- **Checklist tự kiểm tra:**
  - [ ] Mọi con số, giới hạn biên, tên vai trò, thông báo lỗi đều có căn cứ từ tài liệu gốc (Zero Hallucination).
  - [ ] Mọi chỗ tài liệu thiếu đều được ghi thành `AMB-XX` (`[CẦN LÀM RÕ]`).
  - [ ] Đủ mã `BR-x.y`, `NFR-xx`, `R-xx` để `/create-test-plan` và `/generate-test-cases` truy vết trực tiếp.
