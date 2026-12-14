package com.demo.junit;

import com.demo.model.MovieShow;
import com.demo.repository.DataStore;
import com.demo.service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - ShowService Unit Tests (TC_JU_12 - TC_JU_21)")
class ShowServiceTest {

    private ShowService showService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        showService = new ShowService(DataStore.getInstance());
    }

    @Test
    @DisplayName("TC_JU_12: Tạo suất chiếu hợp lệ, chuẩn hóa code in hoa & hỗ trợ UTF-8 (BR-SHOW-02..06, NFR-01)")
    void testCreateShowSuccessAndNormalizeCode() {
        MovieShow created = showService.create(" mv-100 ", "Đào, Phở và Piano", 95000, 100, "Lịch sử");

        assertNotNull(created, "Tạo suất chiếu hợp lệ phải trả về MovieShow");
        assertEquals(6, created.getId(), "ID tự tăng tiếp theo sau 5 suất chiếu mẫu phải là 6");
        assertEquals("MV-100", created.getCode(), "Mã suất chiếu phải được trim() và toUpperCase()");
        assertEquals("Đào, Phở và Piano", created.getTitle(), "Tên phim tiếng Việt UTF-8 phải được giữ nguyên");
        assertEquals(6, showService.findAll().size(), "Tổng số suất chiếu trong DataStore phải tăng lên 6");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "AB", "ABCDEFGHIJKLMNOP", "MV_009", "MV 009"})
    @DisplayName("TC_JU_13: Tạo suất chiếu thất bại khi code rỗng, ngoài biên 3-15 hoặc sai ký tự (BR-SHOW-02)")
    void testCreateShowInvalidCode(String invalidCode) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> showService.create(invalidCode, "Valid Movie", 90000, 50, "Action"),
                "Mã suất chiếu sai quy tắc phải ném IllegalArgumentException"
        );
        assertFalse(ex.getMessage().isBlank(), "Thông báo lỗi mã suất chiếu không được rỗng");
    }

    @Test
    @DisplayName("TC_JU_14: Tạo suất chiếu thất bại khi code trùng không phân biệt hoa/thường (BR-SHOW-02)")
    void testCreateShowDuplicateCode() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> showService.create("mv-001", "Test Movie", 90000, 50, "Action"),
                "Trùng mã suất chiếu phải ném IllegalArgumentException"
        );
        assertEquals("Mã suất chiếu đã tồn tại", ex.getMessage(), "Thông báo trùng mã phải khớp đặc tả");
    }

    @Test
    @DisplayName("TC_JU_15: Tạo suất chiếu thất bại khi title rỗng hoặc ngoài biên 2-100 ký tự (BR-SHOW-03)")
    void testCreateShowInvalidTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-T01", "", 90000, 50, "Drama"),
                "Tên phim rỗng phải bị từ chối");
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-T02", "   ", 90000, 50, "Drama"),
                "Tên phim chỉ khoảng trắng phải bị từ chối");
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-T03", "A", 90000, 50, "Drama"),
                "Tên phim 1 ký tự (min-1) phải bị từ chối");
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-T04", "T".repeat(101), 90000, 50, "Drama"),
                "Tên phim 101 ký tự (max+1) phải bị từ chối");
    }

    @Test
    @DisplayName("TC_JU_16: Kiểm tra biên ticketPrice (0 < price <= 5.000.000) (BR-SHOW-04)")
    void testCreateShowTicketPriceBoundaries() {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-P01", "Price Zero", 0, 50, "Drama"),
                "Giá vé = 0 phải bị từ chối");
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-P02", "Price Negative", -1000, 50, "Drama"),
                "Giá vé âm phải bị từ chối");
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-P03", "Price Over Max", 5_000_001, 50, "Drama"),
                "Giá vé > 5.000.000 phải bị từ chối");

        MovieShow minValid = showService.create("MV-B01", "Price Min Valid", 1, 50, "Drama");
        MovieShow maxValid = showService.create("MV-B02", "Price Max Valid", 5_000_000, 50, "Drama");
        assertEquals(1.0, minValid.getTicketPrice(), "Giá vé biên 1 VNĐ phải hợp lệ");
        assertEquals(5_000_000.0, maxValid.getTicketPrice(), "Giá vé biên 5.000.000 VNĐ phải hợp lệ");
    }

    @Test
    @DisplayName("TC_JU_17: Kiểm tra biên seats (0 <= seats <= 500) (BR-SHOW-05)")
    void testCreateShowSeatsBoundaries() {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-S01", "Seats Negative", 90000, -1, "Drama"),
                "Số ghế = -1 phải bị từ chối");
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-S02", "Seats Over Max", 90000, 501, "Drama"),
                "Số ghế = 501 phải bị từ chối");

        MovieShow soldOut = showService.create("MV-S00", "Sold Out Show", 90000, 0, "Drama");
        MovieShow maxSeats = showService.create("MV-S500", "Max Seats Show", 90000, 500, "Drama");
        assertEquals(0, soldOut.getSeats(), "Số ghế = 0 (hết vé) phải hợp lệ");
        assertEquals(500, maxSeats.getSeats(), "Số ghế = 500 (biên trên) phải hợp lệ");
    }

    @Test
    @DisplayName("TC_JU_18: Tạo suất chiếu thất bại khi genre rỗng hoặc vượt quá 50 ký tự (BR-SHOW-06)")
    void testCreateShowInvalidGenre() {
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-G01", "Genre Empty", 90000, 50, ""),
                "Thể loại rỗng phải bị từ chối");
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-G02", "Genre Null", 90000, 50, null),
                "Thể loại null phải bị từ chối");
        assertThrows(IllegalArgumentException.class,
                () -> showService.create("MV-G03", "Genre Too Long", 90000, 50, "G".repeat(51)),
                "Thể loại 51 ký tự (max+1) phải bị từ chối");
    }

    @Test
    @DisplayName("TC_JU_19: Cập nhật giữ nguyên code chính nó thành công; trùng code bản ghi khác bị từ chối (BR-SHOW-02, BR-SHOW-07)")
    void testUpdateShowSameCodeAllowedAndDuplicateRejected() {
        MovieShow updated = showService.update(1, "MV-001", "Mai 2024 Deluxe", 105000, 100, "Drama");
        assertEquals(1, updated.getId(), "ID bản ghi cập nhật phải giữ nguyên");
        assertEquals("MV-001", updated.getCode(), "Giữ nguyên mã của chính bản ghi đang sửa phải thành công");
        assertEquals("Mai 2024 Deluxe", updated.getTitle(), "Tên phim phải được cập nhật");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> showService.update(1, "MV-002", "Conflict Code", 105000, 100, "Drama"),
                "Đổi sang mã đã thuộc về suất chiếu khác phải ném IllegalArgumentException"
        );
        assertEquals("Mã suất chiếu đã tồn tại", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_20: Xóa ID hợp lệ thành công; update & delete với ID không tồn tại ném lỗi (BR-SHOW-07)")
    void testDeleteValidAndNotFoundIds() {
        showService.delete(1);
        assertNull(showService.findById(1), "Suất chiếu ID=1 sau khi xóa không được tồn tại nữa");
        assertEquals(4, showService.findAll().size(), "Danh sách sau khi xóa 1 bản ghi phải còn 4");

        IllegalArgumentException exUpdate = assertThrows(
                IllegalArgumentException.class,
                () -> showService.update(999, "MV-999", "Ghost Movie", 100000, 10, "Horror"),
                "Update ID không tồn tại phải ném IllegalArgumentException"
        );
        assertEquals("Không tìm thấy suất chiếu với ID: 999", exUpdate.getMessage());

        IllegalArgumentException exDelete = assertThrows(
                IllegalArgumentException.class,
                () -> showService.delete(999),
                "Delete ID không tồn tại phải ném IllegalArgumentException"
        );
        assertEquals("Không tìm thấy suất chiếu với ID: 999", exDelete.getMessage());
    }

    @Test
    @DisplayName("TC_JU_21: Tìm kiếm theo code, title, genre không phân biệt hoa/thường & keyword rỗng/null (BR-SHOW-08)")
    void testSearchShows() {
        assertEquals(5, showService.search(null).size(), "Keyword null phải trả về toàn bộ 5 suất chiếu");
        assertEquals(5, showService.search("   ").size(), "Keyword rỗng phải trả về toàn bộ 5 suất chiếu");

        List<MovieShow> byCode = showService.search("mv-002");
        assertEquals(1, byCode.size(), "Tìm theo code mv-002 phải trả về 1 bản ghi");
        assertEquals("MV-002", byCode.get(0).getCode());

        List<MovieShow> byTitle = showService.search("panda");
        assertEquals(1, byTitle.size(), "Tìm theo title panda phải trả về Kung Fu Panda 4");
        assertEquals("MV-003", byTitle.get(0).getCode());

        List<MovieShow> byGenre = showService.search("SCI-FI");
        assertEquals(2, byGenre.size(), "Tìm theo genre SCI-FI phải trả về 2 suất chiếu (MV-002, MV-005)");

        assertTrue(showService.search("khongtonTai").isEmpty(), "Từ khóa không khớp phải trả về danh sách rỗng");
    }
}
