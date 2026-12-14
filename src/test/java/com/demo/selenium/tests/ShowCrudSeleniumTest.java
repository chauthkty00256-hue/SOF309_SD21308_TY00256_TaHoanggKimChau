package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import com.demo.selenium.utils.DataGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Shows CRUD & Search Tests (TC_SE_06 - TC_SE_10)")
class ShowCrudSeleniumTest extends BaseUiTest {

    private ShowsPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl());
        loginPage.login("admin", "Admin123");
        ShowsPage showsPage = new ShowsPage(driver);
        assertTrue(showsPage.isShowsTableVisible(), "Đăng nhập admin phải mở được bảng suất chiếu");
        return showsPage;
    }

    @Test
    @DisplayName("TC_SE_06: Thêm mới suất chiếu hợp lệ bằng mã động hỗ trợ tiếng Việt UTF-8 (BR-SHOW-02..06, NFR-01, NFR-03)")
    void testCreateShowSuccess() {
        ShowsPage showsPage = loginAsAdmin();
        String showCode = DataGenerator.uniqueShowCode();

        showsPage.saveShow(showCode, "Lật Mặt 7", "95000", "120", "Gia đình");

        assertTrue(showsPage.hasSuccessMessage(),
                "Thêm suất chiếu hợp lệ phải hiển thị #success-msg");
        assertTrue(showsPage.getSuccessMessage().contains("Thêm suất chiếu mới thành công"),
                "Thông báo thành công phải khớp đặc tả");
        assertTrue(showsPage.hasShowCode(showCode),
                "Bảng #show-table phải hiển thị dòng suất chiếu mới " + showCode);
        assertTrue(showsPage.getShowRowTextByCode(showCode).contains("Lật Mặt 7"),
                "Tên phim tiếng Việt UTF-8 phải hiển thị chính xác trong bảng");
    }

    @Test
    @DisplayName("TC_SE_07: Thêm suất chiếu thất bại khi trùng mã MV-001 (BR-SHOW-02)")
    void testCreateShowDuplicateCodeShowsError() {
        ShowsPage showsPage = loginAsAdmin();

        showsPage.saveShow("MV-001", "Phim Trung Ma", "100000", "30", "Action");

        assertTrue(showsPage.hasErrorMessage(),
                "Thêm trùng mã MV-001 phải hiển thị #error-msg");
        assertTrue(showsPage.getErrorMessage().contains("Mã suất chiếu đã tồn tại"),
                "Nội dung #error-msg phải chứa 'Mã suất chiếu đã tồn tại'");
        assertEquals(1, showsPage.countShowsWithCode("MV-001"),
                "Không được sinh thêm dòng trùng mã MV-001 trong bảng");
    }

    @Test
    @DisplayName("TC_SE_08: Sửa suất chiếu vừa tạo cập nhật đúng bản ghi hiện có (BR-SHOW-07, NFR-03)")
    void testEditShowUpdatesExistingRecord() {
        ShowsPage showsPage = loginAsAdmin();
        String showCode = DataGenerator.uniqueShowCode();

        showsPage.saveShow(showCode, "Phim Truoc Khi Sua", "90000", "60", "Action");
        assertTrue(showsPage.hasShowCode(showCode), "Bản ghi động phải được tạo trước khi sửa");

        showsPage.clickEditByCode(showCode);
        showsPage.updateCurrentlyEditingShow("Phim Da Cap Nhat", "135000", "80", "Drama");

        assertTrue(showsPage.hasSuccessMessage(),
                "Cập nhật suất chiếu phải hiển thị #success-msg");
        assertTrue(showsPage.getSuccessMessage().contains("Cập nhật suất chiếu thành công"),
                "Thông báo cập nhật phải khớp đặc tả");
        assertEquals(1, showsPage.countShowsWithCode(showCode),
                "Sửa suất chiếu phải cập nhật đúng bản ghi cũ, không tạo thêm bản ghi trùng mã");
        assertTrue(showsPage.getShowRowTextByCode(showCode).contains("Phim Da Cap Nhat"),
                "Tên phim mới sau khi sửa phải hiển thị trong bảng");
    }

    @Test
    @DisplayName("TC_SE_09: Xóa suất chiếu vừa tạo khỏi bảng danh sách (BR-SHOW-07, NFR-03)")
    void testDeleteShowRemovesRecordFromTable() {
        ShowsPage showsPage = loginAsAdmin();
        String showCode = DataGenerator.uniqueShowCode();

        showsPage.saveShow(showCode, "Phim Se Bi Xoa", "85000", "45", "Comedy");
        assertTrue(showsPage.hasShowCode(showCode), "Bản ghi động phải tồn tại trước khi xóa");

        showsPage.deleteShowByCode(showCode);

        assertTrue(showsPage.hasSuccessMessage(),
                "Xóa suất chiếu phải hiển thị #success-msg");
        assertTrue(showsPage.getSuccessMessage().contains("Đã xóa suất chiếu thành công"),
                "Thông báo xóa phải khớp đặc tả");
        assertFalse(showsPage.hasShowCode(showCode),
                "Dòng suất chiếu " + showCode + " phải biến mất khỏi bảng sau khi xóa");
    }

    @Test
    @DisplayName("TC_SE_10 [R-03]: Tìm kiếm theo từ khóa 'Dune' trên shows.jsp phải lọc chỉ còn MV-002 (BR-SHOW-08)")
    void testSearchShowByKeywordFiltersTable() {
        ShowsPage showsPage = loginAsAdmin();

        showsPage.search("Dune");

        List<String> displayedCodes = showsPage.getAllDisplayedShowCodes();
        assertEquals(1, displayedCodes.size(),
                "Vi phạm BR-SHOW-08 (R-03): Tìm kiếm từ khóa 'Dune' phải chỉ trả về 1 kết quả (MV-002), thực tế: " + displayedCodes);
        assertEquals("MV-002", displayedCodes.get(0),
                "Kết quả tìm kiếm cho 'Dune' phải là MV-002");
    }
}
