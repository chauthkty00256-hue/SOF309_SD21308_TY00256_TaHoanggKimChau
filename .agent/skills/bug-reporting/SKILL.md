---
name: bug-reporting
description: >-
  Phân tích sự cố kiểm thử (từ kết quả manual, log stacktrace hoặc ảnh chụp screenshots/FAILED_*.png),
  phân loại Severity/Priority, đối chiếu với BR/NFR và TC_ID, sau đó lập Bug Report chuẩn hóa
  trong docs/BUG_REPORTS.md. Sử dụng khi phát hiện lỗi trong quá trình test hoặc review đặc tả/mã nguồn.
---

# Kỹ Năng Lập Báo Cáo Lỗi Chuẩn Hóa (Bug Reporting)

## Mục tiêu
Biến mọi phát hiện lỗi (từ kiểm thử thủ công, Unit Test, UI Automation hay rà soát mã nguồn) thành một **Bug Report** sắc bén, tái hiện được ngay ở lần đầu và truy vết rõ ràng về `TC_ID` và `BR/NFR`.

## Quy trình thực hiện
1. **Thu thập & Đối chiếu đặc tả:**
   - Đọc hiện tượng lỗi, `TC_<MODULE>_<XX>`, log/stacktrace, HTTP response hoặc ảnh chụp `screenshots/FAILED_*.png`.
   - Đối chiếu với `docs/SPECIFICATIONS.md` để xác nhận đây là **lỗi thật (Defect)** chứ không phải nhầm nghiệp vụ hay dữ liệu test sai.
   - Nếu thiếu thông tin tái hiện (môi trường, vai trò, bước thao tác), liệt kê mục thiếu với nhãn `[CẦN BỔ SUNG]`.
2. **Đánh giá Severity & Priority:**
   - `Critical`: Sập ứng dụng/500 trên luồng chính, lỗ hổng bảo mật/vượt quyền RBAC, sai lệch tiền bạc/mất dữ liệu, chặn kiểm thử.
   - `High`: Chức năng chính sai đặc tả, không có workaround.
   - `Medium`: Lỗi chức năng phụ hoặc lỗi validation có workaround.
   - `Low`: Lỗi UI nhẹ, chính tả, căn chỉnh.
   - `Priority`: `P1` (sửa ngay) · `P2` (sửa trong đợt hiện tại) · `P3` (backlog).
3. **Ghi nhận vào `docs/BUG_REPORTS.md`:**
   - Cấp mã tiếp theo `BUG_<MODULE>_<XX>` không trùng ID cũ.
   - Viết đầy đủ các mục theo đúng mẫu trong `.agent/rules/test_artifacts_format.md`.
   - Đề xuất cập nhật trạng thái `Fail` cho ca `TC_<MODULE>_<XX>` tương ứng trong `docs/TEST_CASES.md`.
