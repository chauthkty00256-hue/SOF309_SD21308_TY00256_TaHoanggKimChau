---
description: Hoàn thiện hồ sơ bảo vệ & bàn giao gồm AI_EVIDENCE.md (Test Plan, Minh chứng 5 giai đoạn AI & AI Code Review), đồng bộ Bảng tổng hợp 4 cột trong testcase.md, bộ Q&A bảo vệ/review và checklist đóng gói sạch.
skills:
  - requirement-analysis
  - bug-reporting
---

> **BẮT BUỘC:** Đọc `.agent/rules/qa_core_standards.md` và `.agent/rules/test_artifacts_format.md` trước khi thực hiện.

# Quy Trình Hoàn Thiện Hồ Sơ AI Evidence & Bảng Tổng Hợp (`/generate-ai-evidence`)

Dùng ở giai đoạn cuối trước khi đóng gói bàn giao dự án QA hoặc bảo vệ đồ án/bài tập kiểm thử đa công nghệ.

## Các bước thực hiện

### Bước 1: Kiểm kê thực tế & Xác minh nguyên tắc bảo vệ mã nguồn DEV
1. Kiểm tra trạng thái Git read-only (`git status`, `git diff --name-only -- src/main`) để xác nhận **0 file trong `src/main/` (hoặc mã nguồn DEV bị khóa) bị chỉnh sửa** nếu đây là dự án kiểm thử độc lập.
2. Đọc các file hiện có trong dự án:
   - Tài liệu đặc tả & hợp đồng dự án (`README.md` dự án đích, `BUSINESS_RULES.md`, `docs/SPECIFICATIONS.md`, `docs/TEST_PLAN.md`)
   - Danh sách Test Case & Định mức (`testcase.md`, `docs/TEST_CASES.md`)
   - Báo cáo lỗi (`docs/BUG_REPORTS.md`)
   - File CI/CD (`.github/workflows/*.yml`) và các báo cáo kết quả thực tế (`target/surefire-reports/`, `reports/`, `screenshots/`, `playwright-report/`)
   - Khung `AI_EVIDENCE.md` ở thư mục gốc (nếu dự án có sẵn).

### Bước 2: Thực hiện AI Code Review trên mã nguồn Test (`src/test/` hoặc `tests/`)
Rà soát toàn bộ mã nguồn kiểm thử theo 5 tiêu chí:
1. Tuân thủ POM (không đặt Assertion trong Page Object, không hardcode locator dễ vỡ).
2. Không có `Thread.sleep()` / `waitForTimeout()`, không còn debug log (`System.out.println` / `console.log` thừa) hay code bị comment.
3. Tính độc lập của test (reset `DataStore` / cô lập mock data / sinh dữ liệu động unique & khớp regex/max-length / Port-Safe Server Startup).
4. Assertion có thông báo rõ ràng, không sửa Assertion để che giấu lỗi thật của ứng dụng.
5. Ghi lại rõ **góp ý review của AI** và **quyết định tiếp thu / chỉnh sửa thực tế**.

### Bước 3: Điền hoàn chỉnh `AI_EVIDENCE.md` (hoặc `docs/AI_LOGS.md`)
Nếu dự án có sẵn `AI_EVIDENCE.md` ở root thì điền trực tiếp theo khung sẵn có (ngược lại tạo mới `AI_EVIDENCE.md`), đảm bảo đủ **2 phần**:
- **Phần 1 — Test Plan Ngắn gọn (Đồng bộ số liệu từ `docs/TEST_PLAN.md` nếu có):** Mục tiêu, phạm vi (các Service/Servlet/API/UI), môi trường & công cụ, chiến lược dữ liệu test (unique/timestamp, reset Store, cô lập Rate Limit), tiêu chí Pass/Fail.
- **Phần 2 — Minh chứng 5 Giai đoạn Sử dụng AI:**
  1. **Giai đoạn 1:** Gen AI + RAG phân tích đặc tả (`BUSINESS_RULES.md` / `docs/SPECIFICATIONS.md`) & thiết kế Test Case (Prompt + kết quả AI + phần chỉnh sửa/bổ sung ca biên & ca `🔶`).
  2. **Giai đoạn 2:** Sinh Page Object & Test Script (Unit Test parameterized, API/Servlet Mock + `smoke`, UI POM + Report/Screenshot).
  3. **Giai đoạn 3:** Debug stack trace / xử lý sự cố thực tế (lỗi môi trường/Win11 driver, locator, wait, phân biệt lỗi script vs bug thật).
  4. **Giai đoạn 4:** Sinh & giải thích file YAML GitHub Actions CI/CD (`workflow_dispatch`, `smoke` gate, tách report từng runner, Headless browser & `upload-artifact@v4`).
  5. **Giai đoạn 5:** AI Code Review, quyết định tiếp thu & đối soát code vs đặc tả:
     - *Nếu phát hiện Bug DEV thật:* ghi rõ ID bug, tên file & dòng code lỗi trong `src/main/` so với quy tắc nghiệp vụ.
     - *Nếu không phát hiện Bug:* tóm tắt kết quả đối soát chéo từng quy tắc nghiệp vụ vs code thật để khẳng định độ phủ và tính trung thực.

### Bước 4: Cập nhật Bảng Tổng Hợp 4 Cột, Q&A Bảo Vệ & Checklist Đóng Gói
1. Xác nhận `testcase.md` (và `docs/TEST_CASES.md`) đã cập nhật đúng trạng thái `Pass` / `Fail` thực tế cho mọi TC, đạt đủ định mức tối thiểu (nếu có) và có **Bảng Tổng Hợp Trình Bày / Bảo Vệ 4 cột** khớp stack thực tế ở cuối `testcase.md`.
2. Xác nhận mọi bug thật đã được ghi chuẩn trong `docs/BUG_REPORTS.md` (trỏ đúng tên file ảnh lỗi mới nhất trong `screenshots/`), và không còn ảnh debug cũ thừa.
3. **Không tự ý xóa hay ghi đè đề bài gốc trong `README.md` của dự án đích** (nếu cần, chỉ bổ sung mục tóm tắt kết quả chạy test & link tài liệu vào cuối file, hoặc giữ nguyên nếu đề bài yêu cầu).
4. Sinh thêm mục **5–7 Câu Hỏi Q&A Bảo Vệ / Review Kỹ Thuật** kèm gợi ý trả lời ngắn gọn dựa trên chính dữ liệu thật của dự án (POM, nhóm `smoke`, dữ liệu động & reset store, xử lý ảnh Extent Base64, cấu trúc YAML CI, bug thật phát hiện được).
5. Trả về **Checklist kiểm tra & đóng gói bàn giao cuối cùng**:
   - Lệnh kiểm tra code DEV sạch (`git diff --name-only -- src/main`) & `git push`.
   - Kiểm tra tab GitHub Actions Xanh & tải thử Artifact kiểm tra ảnh trong Report không bị vỡ.
   - Hướng dẫn nén `.zip` sạch theo đúng quy cách dự án (giữ lại `reports/` và `screenshots/` sạch; loại bỏ `.git/`, `target/`, `node_modules/`, `.venv/`, `tomcat.*/`; cân nhắc loại `.agent/` và `TIPS_QUOTA.md` nếu nộp bài tập/dự án chỉ yêu cầu source + tài liệu kiểm thử).
