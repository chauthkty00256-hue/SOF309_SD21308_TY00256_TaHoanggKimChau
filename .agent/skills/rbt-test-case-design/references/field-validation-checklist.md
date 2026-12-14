# Field-Level Validation Checklist (15 Loại Trường) & Scenarios Nâng Cao

> Kế thừa từ **Anh Tester — Antigravity Testing Kit (`rbt_manual_testing`)** để đảm bảo không bỏ sót ca biên & bảo mật khi thiết kế Test Case.

## 1. Bảng Kiểm Tra Validation Theo 15 Loại Trường Input

> **Nguyên tắc:** Liệt kê từng trường input của form/API và sinh ca validation **riêng cho từng trường** khi đặc tả quy định thông báo lỗi riêng — không gom chung nhiều trường lỗi vào 1 TC.

| # | Loại Field | Hạng mục Validation cần kiểm tra (chỉ đối chiếu các mục thuộc phạm vi đặc tả) |
| :---: | :--- | :--- |
| 1 | **Text (Tên, Địa chỉ...)** | Bắt buộc/Tùy chọn · `min-1 / min / max / max+1` · Chỉ khoảng trắng · Khoảng trắng đầu/cuối (`.trim()`) · Ký tự đặc biệt (`<>&"'`) · XSS (`<script>alert(1)</script>`) · SQLi (`' OR 1=1--`) · Tiếng Việt có dấu/Emoji |
| 2 | **Email** | Định dạng chuẩn · Thiếu `@` · Thiếu domain · Chứa khoảng trắng · Nhiều `@` · Vượt max length · Hoa/thường (case-insensitive) · Trùng email đã tồn tại |
| 3 | **Phone (SĐT)** | Chỉ số · Đầu số hợp lệ (VN: `0`, `+84`, `84` + đầu `3/5/7/8/9`) · Thiếu/thừa chữ số · Chứa chữ cái/ký tự lạ · Trùng SĐT ở dạng biến thể (`0901...` vs `+84901...`) |
| 4 | **Password** | Biên độ dài (`min-1`, `min`) · Thiếu chữ hoa / chữ thường / số / ký tự đặc biệt · Chỉ khoảng trắng · Không khớp `confirmPassword` · Mật khẩu mới trùng mật khẩu cũ · Ẩn/hiện mật khẩu |
| 5 | **Number / Currency** | `min-1 / min / max / max+1` · Số âm (`-1`) · Số `0` · Số thập phân · Nhập chữ/ký tự đặc biệt · Tràn số (overflow) · Số `0` ở đầu |
| 6 | **Date / DateTime** | Đúng format (`yyyy-MM-dd` / `dd/MM/yyyy`) · Ngày không tồn tại (`30/02`, `31/04`) · Năm nhuận (`29/02`) · Quá khứ / hôm nay / tương lai (VD: ngày sinh không ở tương lai) · Biên ngày tối đa |
| 7 | **Date Range / Time Picker** | `endTime <= startTime` · Thời lượng `< min` hoặc `> max` · Trùng khung giờ (time conflict) · Ngoài giờ hoạt động · Giới hạn đặt trước tối đa |
| 8 | **Dropdown / Select** | Giá trị mặc định · Chọn từng option hợp lệ · Option bị disabled · Bỏ trống khi bắt buộc · Gửi giá trị không thuộc enum qua request |
| 9 | **Checkbox / Radio** | Trạng thái mặc định · Check/Uncheck · Chưa tích điều khoản bắt buộc (`agree = null`) · Nhóm radio chỉ chọn 1 |
| 10 | **File Upload** | Đúng/sai định dạng (MIME & magic bytes giả `.jpg` chứa text) · Vượt dung lượng tối đa (VD: `> 2MB`, `> 5MB`) · File rỗng `0 KB` · Tên file chứa ký tự đặc biệt |
| 11 | **Textarea / Note** | Biên độ dài tối đa (`max`, `max+1`) · Xuống dòng (`\n`) · HTML tag · Bộ đếm ký tự |
| 12 | **OTP / MFA Code** | Nhập đúng mã (Mock OTP) · Nhập sai mã · OTP hết hạn timeout · Vượt giới hạn nhập sai (VD: 5 lần → khóa tạm 15 phút) · Vượt giới hạn gửi lại OTP (resend limit & cooldown) |
| 13 | **Rich Text Editor (WYSIWYG)** | Lọc HTML nguy hiểm (`<script>`, `<iframe>`) · Paste văn bản có format · Đếm ký tự text thô vs markup |
| 14 | **Multi-Select / Tag Input** | Vượt số lượng chọn tối đa · Chọn trùng · Xóa tag · Giá trị không hợp lệ |
| 15 | **Range Slider / Stepper** | Biên min/max · Sai bước nhảy (step) · Nhập tay ngoài khoảng cho phép |

---

## 2. Checklist Scenarios Chuyên Sâu & Phi Chức Năng (Áp dụng chọn lọc theo rủi ro)
1. **Race Condition & Double Submit:** Bấm liên tiếp nút Lưu/Đặt/Thanh toán 2 lần; 2 người cùng đặt cùng 1 slot/tài nguyên giới hạn tồn kho tại cùng thời điểm.
2. **Session & Auth Resilience:** Hết hạn phiên (session timeout) giữa chừng khi đang điền form; truy cập lại trang bảo vệ sau `/logout`; ngăn Session Fixation & Open Redirect (`?redirect=//evil.com`).
3. **RBAC & Tenant Isolation:** Guest, truy cập chéo vai trò (Customer/Student → Staff/Manager/Admin), người quản lý Chi nhánh A/Tenant A sửa/xóa bản ghi Chi nhánh B/Tenant B (`TenantID=1` vs `TenantID=2`).
4. **Localization & UTF-8:** Tên/ghi chú tiếng Việt đầy đủ dấu (`Nguyễn Thị Thanh Trúc`, `Sách Lập Trình Java Nâng Cao`) hiển thị không lỗi font trên cả UI, DB và báo cáo Excel.
5. **Keyboard Accessibility (A11y):** Điều hướng `Tab`, gửi form bằng `Enter`, đóng modal bằng `Esc` trên các form chính.
