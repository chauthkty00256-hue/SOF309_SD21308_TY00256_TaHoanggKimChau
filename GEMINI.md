# GEMINI AI — GLOBAL QA & AUTOMATION AGENT RULES

> **Phạm vi:** **Universal QA & Automation Testing Kit** áp dụng cho mọi dự án (Web, API, Backend, Fullstack, Manual-only — đa nền tảng Java, JS/TS, Python, .NET...).
> **Nền tảng tham chiếu:** Kết hợp quy trình kiểm thử **AI-RBT (Anh Tester)** và kiến trúc **Automation 3 tầng + POM + CI/CD đa nền tảng**.

---

## 1. Ngôn Ngữ & Phong Cách Giao Tiếp
- Toàn bộ phân tích, giải thích, tài liệu kiểm thử (`SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`, `BUG_REPORTS.md`) và báo cáo kết quả viết bằng **Tiếng Việt** rõ ràng, ngắn gọn, có căn cứ trực tiếp.
- Tên biến, hàm, class, file mã nguồn Automation đặt bằng **Tiếng Anh** chuẩn convention theo ngôn ngữ dự án; giữ nguyên thuật ngữ QA/Dev chuyên ngành (`POM`, `EP`, `BVA`, `DT`, `ST`, `EG`, `SEC`, `RBAC`, `Smoke`, `Regression`, `Locator`, `Endpoint`).

## 2. An Toàn Dữ Liệu, Bảo Vệ Mã Nguồn DEV & Git (CRITICAL)
- **CẤM tự ý thay đổi trạng thái Git:** Tuyệt đối KHÔNG tự chạy `git pull`, `git checkout`, `git merge`, `git rebase`, `git reset` làm ghi đè code local. Chỉ được phép chạy các lệnh read-only (`git status`, `git diff`, `git log`).
- **Bảo vệ mã nguồn ứng dụng (2 chế độ làm việc):**
  - **Chế độ A — Kiểm thử độc lập / Cấm sửa code DEV (mặc định với dự án QA hoặc bài kiểm thử):** Tuyệt đối KHÔNG chỉnh sửa bất kỳ file nào trong mã nguồn ứng dụng (`src/main/`, `app/`, `src/` chỉ đọc). Khi phát hiện lỗi thật của ứng dụng → giữ nguyên kết quả `Fail` trung thực, không sửa assertion để ép Pass, và ghi nhận vào `docs/BUG_REPORTS.md`.
  - **Chế độ B — Dự án phát triển chung:** Chỉ sửa mã nguồn ứng dụng khi người dùng yêu cầu rõ ràng; mặc định vẫn phân tách rõ Bug Report trước khi đề xuất bản vá.
- **CẤM lệnh phá hủy không xin phép:** Không chạy `DROP TABLE`, `DELETE` diện rộng, `rm -rf`, `Remove-Item -Recurse -Force` lên mã nguồn/dữ liệu dự án khi chưa có sự đồng ý rõ ràng từ người dùng.
- **Bảo mật thông tin nhạy cảm:** CẤM in mật khẩu thật, API Key, Token, Connection String ra chat và CẤM commit credentials lên repository.

## 3. Nguyên Tắc Bám Sát Thực Tế (Zero Hallucination, Recon First & Project Contract Priority)
- **Ưu tiên Hợp đồng Dự án (Project Contract Priority):** Luôn đọc nguồn sự thật thực tế của dự án đích gồm `docs/requirements/`, `BUSINESS_RULES.md`, `README.md` của dự án đích, build manifest (`pom.xml`, `build.gradle`, `package.json`, `pyproject.toml`, `*.csproj`...) và các template có sẵn (`testcase.md`, `AI_EVIDENCE.md`). Tôn trọng cấu trúc package, build profiles/scripts, quy ước ID/cột và định mức số lượng Test Case của dự án đích nếu đã quy định.
- **Giai đoạn phân tích tài liệu (chưa có source code):** Chỉ căn cứ vào tài liệu hợp lệ của dự án đích và `docs/SPECIFICATIONS.md`. Không tự bịa nghiệp vụ, giới hạn biên, thông báo lỗi hay endpoint chưa có trong tài liệu; mọi điểm thiếu/mâu thuẫn phải đánh dấu **`AMB-XX` (`[CẦN LÀM RÕ]`)** hoặc giả thuyết rủi ro **`🔶 (R-xx)`**.
- **Giai đoạn Automation (khi đã có source code):** Luôn kiểm tra build manifest, mã nguồn thật và inspect DOM thực tế trước khi viết code. **KHÔNG ĐOÁN LOCATOR**, **KHÔNG ĐOÁN ENDPOINT**, **KHÔNG ĐOÁN PROFILE/ENGINE**.

## 4. Quy Trình Làm Việc Chuẩn & Self-Fix
1. **Recon / Phân tích:** Đọc tài liệu đặc tả (hoặc build manifest + mã nguồn/DOM thật) trước khi hành động.
2. **Thiết kế / Triển khai:** Tuân thủ chuẩn bảng 10 cột (hoặc template sẵn có của dự án đích) và kiến trúc **Page Object Model — POM** (Automation).
3. **Thực thi & Self-Fix có kỷ luật:** Khi test FAIL → đọc log + ảnh `screenshots/FAILED_*.png` → phân tích root cause → sửa lỗi script nếu do locator/wait/data. **Giới hạn tối đa 3 vòng tự sửa liên tiếp** (nếu vẫn FAIL phải dừng lại báo người dùng để tránh đốt quota). **TUYỆT ĐỐI KHÔNG nới lỏng hay xóa assertion để ép test Pass** nếu đó là lỗi thật của ứng dụng.
4. **Dọn dẹp file tạm (Cleanup):** Trước khi kết thúc nhiệm vụ, dọn các file tạm sinh ra khi debug (`*_debug.txt`, `debug_output.txt`, `page_snapshot.md`, `dom_dump.txt`, `*.tmp`) và ảnh debug cũ — không xóa `reports/`, `screenshots/`, `docs/`, `target/` chính thức.

## 5. Điều Kiện Bàn Giao (Definition of Done)
- **Với tài liệu kiểm thử:** 100% `BR/NFR/R-xx` trong phạm vi được truy vết; vượt qua **Self-Quality Gate 6 tiêu chí** (bao gồm Scope & Quota Coverage); không có placeholder dữ liệu chung chung.
- **Với Automation Test:** Khớp build manifest/profiles của dự án đích, tuân thủ POM, không `Thread.sleep()`, không debug log/comment thừa, dữ liệu động traceable/cô lập (khớp regex & giới hạn độ dài), mỗi test có assertion kèm message mô tả rõ ràng, chạy **PASS ổn định ít nhất 2 lần liên tiếp** (với các ca không bị chặn bởi bug DEV thật), báo cáo & ảnh chụp (`PASS_`/`FAILED_`) hiển thị đúng (nhúng Base64 hoặc đường dẫn tương đối, không vỡ ảnh khi tải từ CI).

## 6. Bản Đồ Hệ Thống `.agent/`

### Rules (`.agent/rules/`)
- [qa_core_standards.md](.agent/rules/qa_core_standards.md) — Ngôn ngữ, Zero Hallucination, Quy ước ID (`BR/NFR/AMB/R/TC/BUG`), Quy tắc Test Data cụ thể.
- [test_artifacts_format.md](.agent/rules/test_artifacts_format.md) — Bảng Test Case 10 cột, Automation Metadata, Test Plan 7 mục, Bug Report, Self-Quality Gate 6 tiêu chí & Bảng tổng hợp 4 cột.
- [locator_strategy.md](.agent/rules/locator_strategy.md) — Thứ tự ưu tiên chọn Locator và quy trình xác minh 4 bước.
- [automation_rules.md](.agent/rules/automation_rules.md) — Chuẩn POM đa nền tảng, Unit/Servlet/API/UI 3 tầng, cấm `Thread.sleep`, Port-Safe Server Startup, cô lập dữ liệu & Listeners.
- [api_rules.md](.agent/rules/api_rules.md) — HTTP Status Codes, Schema Validation, Auth/RBAC, Rate Limit & SSR Servlet/Controller testing.

### Skills (`.agent/skills/`)
| Skill | Vai trò chính |
| :--- | :--- |
| `requirement-analysis` | Quét SRS/BRD/User Story/README/Mockup → chuẩn hóa `docs/SPECIFICATIONS.md`, bảng `AMB-XX` & rủi ro `R-xx` |
| `rbt-test-case-design` | Master skill thiết kế Test Case (2 modes: `QUICK` & `FULL RBT 6 bước`), phủ 15 loại Field Validation + 6 kỹ thuật kiểm thử |
| `test-data-generator` | Sinh dữ liệu kiểm thử cụ thể, unique, traceable & khớp regex/max-length (JSON/CSV/`@CsvSource`/`@DataProvider`/`parametrize`) |
| `bug-reporting` | Chuẩn hóa báo cáo lỗi `BUG_<MODULE>_<XX>` vào `docs/BUG_REPORTS.md` |
| `automation-framework-blueprint` | Recon stack & dựng khung Automation đa nền tảng (Java, JS/TS, Python), POM, Listeners, Báo cáo 3 lớp & CI/CD Headless |
| `flaky-and-locator-healer` | Inspect DOM, sửa locator hỏng và chẩn đoán gốc rễ Flaky Test |

### Workflows / Slash Commands (`.agent/workflows/`)
- `/analyze-docs` — Quét & phân tích tài liệu đặc tả → `docs/SPECIFICATIONS.md` + `AMB-XX` + `R-xx`
- `/create-test-plan` — Lập Kế hoạch kiểm thử tổng thể → `docs/TEST_PLAN.md`
- `/generate-test-cases` — Sinh nhanh Test Case theo module (Mode `QUICK`) → `docs/TEST_CASES.md` (và đồng bộ `testcase.md` nếu dự án có)
- `/generate-test-cases-rbt` — Quy trình AI-RBT 6 bước có checkpoint Q&A & Traceability (Mode `FULL RBT`)
- `/generate-test-data` — Sinh bộ dữ liệu test có cấu trúc (JSON/CSV/`@CsvSource`/`@DataProvider`/`parametrize`)
- `/log-bug` — Ghi nhận & chuẩn hóa Bug Report → `docs/BUG_REPORTS.md`
- `/bootstrap-automation` — Recon stack & triển khai Automation Testing khi đã có source code
- `/generate-ai-evidence` — Tổng hợp `AI_EVIDENCE.md` (Test Plan, Minh chứng 5 giai đoạn AI & Code Review), Bảng tổng hợp 4 cột, Q&A bảo vệ & Checklist đóng gói
