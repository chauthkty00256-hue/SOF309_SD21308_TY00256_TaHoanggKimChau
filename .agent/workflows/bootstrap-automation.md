---
description: Khởi tạo nhanh khung Automation Testing đa nền tảng (Recon build manifest, Unit Test, Servlet/API Test, UI POM, Listeners, Báo cáo 3 lớp & GitHub Actions CI/CD) và chuyển đổi Test Cases khi dự án đã có source code.
skills:
  - automation-framework-blueprint
  - test-data-generator
  - flaky-and-locator-healer
---

> **BẮT BUỘC (MANDATORY SKILL):** Bạn PHẢI nạp và đọc kỹ `.agent/skills/automation-framework-blueprint/SKILL.md`, `.agent/skills/automation-framework-blueprint/references/sample-architecture.md`, `.agent/skills/automation-framework-blueprint/references/ci-cd-and-reporting-templates.md`, `.agent/rules/automation_rules.md` và `.agent/rules/locator_strategy.md` trước khi thực hiện.

# Quy Trình Khởi Tạo Automation Testing Khi Có Source Code (`/bootstrap-automation`)

## Các bước thực hiện

### Bước 1: Recon Build Manifest, Source Code & DOM thực tế (KHÔNG đoán mò)
- Kiểm tra sự hiện diện của mã nguồn ứng dụng (`src/`, `app/`, `pom.xml`, `build.gradle`, `package.json`, `pyproject.toml`...). Nếu workspace chưa có source code → dừng lại thông báo rõ quy trình này dùng sau khi đã có mã nguồn.
- **Recon Build Config & Project Contract:**
  - Đọc `pom.xml` / `build.gradle` / `package.json` / `pyproject.toml` và `README.md` của dự án đích để xác định chính xác: stack, cấu trúc package (`junit/`, `testng/`, `selenium/` hoặc `service/`, `controller/`, `ui/` hoặc JS/Python), build profiles/scripts, test engine của từng profile và định mức số lượng TC/nhóm `smoke`.
  - Xác nhận quy định bảo vệ mã nguồn DEV (nếu cấm sửa `src/main/`, tuyệt đối chỉ thao tác trong `src/test/`, `docs/`, `.github/workflows/`, `testcase.md`).
- **Recon Source Code & DOM:**
  - Danh sách Endpoint/Router/Servlet/Service thật từ mã nguồn.
  - Locator thật (`id`, `data-testid`, `name`, CSS selector) từ HTML/JSP/JSX hoặc inspect DOM trực tiếp.
  - Cơ chế khởi chạy server local (cổng mặc định, `AppServer`) và dữ liệu seed/In-memory `DataStore`.
- Đối chiếu với `docs/SPECIFICATIONS.md` & `docs/TEST_CASES.md`, ghi nhận mọi điểm lệch thành `R-xx`.

### Bước 2: Trình bày kế hoạch dựng khung (`⏸️ CHECKPOINT`)
- Trình bày ngắn gọn cấu trúc sẽ tạo **khớp đúng stack & build manifest của dự án đích** (tham khảo `sample-architecture.md`):
  1. Tầng Unit Test (JUnit 5 + Mockito / Vitest / pytest).
  2. Tầng Servlet/Controller/API Test (TestNG + Mockito mock `HttpServletRequest`/`Response`/`Session`/`RequestDispatcher` + nhóm `smoke`, hoặc `MockMvc`/`Supertest`/`httpx`).
  3. Tầng UI Automation POM (`BasePage`, `<Feature>Page`, `DriverManager` Chrome + Edge Win11, `BaseUiTest` **Port-Safe Server Startup**, `DataGenerator` khớp regex/max-length).
  4. Listeners & Báo cáo tự động (Surefire, TestNG HTML `usedefaultlisteners=true`, Extent HTML nhúng ảnh Base64/relative, Excel `.xlsx` hoặc Playwright HTML Report).
  5. CI/CD GitHub Actions (`.github/workflows/ci-tests.yml` với `workflow_dispatch`, cổng `smoke`, tách report từng profile, Chrome/Playwright Headless và `actions/upload-artifact@v4`).
- Chờ người dùng xác nhận trước khi sinh file code hàng loạt.

### Bước 3: Dựng khung & Triển khai theo 3 đợt (Ưu tiên `P1 / smoke` trước)
- Tạo các lớp nền (`BasePage`, `DriverManager`, `BaseUiTest`, `DataGenerator`, `Listeners`, `testng.xml`, `.github/workflows/ci-tests.yml`).
- Đảm bảo **Port-Safe Server Startup** (kiểm tra port trước khi start server), **Reset/Isolate Data** (`DataStore.getInstance().reset()` hoặc copy mock data), và dữ liệu động ngắn gọn khớp regex/max-length.
- Chuyển đổi toàn bộ ca theo `docs/TEST_CASES.md` & `testcase.md` (ưu tiên `P1 / smoke` trước → `P2 / regression`), gắn `@DisplayName` / `description` chứa đúng ID TC.

### Bước 4: Thực thi, Self-Fix (tối đa 3 vòng), Dọn Screenshots & Bàn giao
- Biên dịch & chạy cuốn chiếu đúng lệnh theo stack đã Recon ở Bước 1:
  - *Java 3-profile:* `mvn -B test -Pjunit` → `mvn -B test -Ptestng -Dgroups=smoke` (kiểm chứng thực sự chỉ chạy đúng số ca `smoke`) → `mvn -B test -Ptestng` → `mvn -B test -Pselenium -Dbrowser=edge` (debug Win11) / `-Dheadless=true` (Headless).
  - *JS/TS:* `npm test` → `npx playwright test --grep @smoke` → `npx playwright test`.
  - *Python:* `pytest -m unit` → `pytest -m smoke` → `pytest`.
- Nếu có test FAIL: dùng skill `flaky-and-locator-healer` đọc log + `screenshots/FAILED_*.png` để tự sửa lỗi script (tối đa 3 vòng); nếu là lỗi thật của ứng dụng (`src/main/`) → **không sửa code DEV, không sửa assertion để ép Pass**, giữ nguyên Fail trung thực và dùng `/log-bug`.
- Trước khi chốt bàn giao: dọn sạch file debug tạm & ảnh debug cũ trong `screenshots/`, chạy lại **1 lượt sạch** để xác nhận PASS ổn định 2 lần liên tiếp (trừ ca bắt bug DEV thật), kiểm tra ảnh trong Extent/HTML Report hiển thị bình thường, và cập nhật trạng thái (`Pass` / `Fail`) vào `docs/TEST_CASES.md` & `testcase.md`.
