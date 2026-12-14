package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - AuthService Unit Tests (TC_JU_01 - TC_JU_11)")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService(DataStore.getInstance());
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản ADMIN hợp lệ (BR-AUTH-01)")
    void testLoginSuccessAdmin() {
        User user = authService.login("admin", "Admin123");

        assertNotNull(user, "Đăng nhập hợp lệ phải trả về đối tượng User");
        assertEquals("admin", user.getUsername(), "Username phải là admin");
        assertEquals("ADMIN", user.getRole(), "Vai trò của tài khoản admin phải là ADMIN");
        assertTrue(user.isActive(), "Tài khoản admin phải ở trạng thái active");
    }

    @Test
    @DisplayName("TC_JU_02: Đăng nhập thành công khi username có khoảng trắng & không phân biệt hoa/thường (BR-AUTH-01)")
    void testLoginSuccessTrimAndCaseInsensitiveUsername() {
        User user = authService.login("  StAfF  ", "Staff123");

        assertNotNull(user, "Đăng nhập phải bỏ qua khoảng trắng đầu/cuối và không phân biệt hoa/thường username");
        assertEquals("staff", user.getUsername(), "Username trả về phải là staff");
        assertEquals("USER", user.getRole(), "Vai trò của staff phải là USER");
    }

    @ParameterizedTest(name = "[{index}] username=''{0}'', password=''{1}''")
    @CsvSource(value = {
            "admin, admin123",
            "unknown_user, Admin123",
            "'', Admin123",
            "NULL, Admin123",
            "admin, ''",
            "admin, NULL"
    }, nullValues = "NULL")
    @DisplayName("TC_JU_03: Đăng nhập thất bại khi sai mật khẩu, sai tài khoản hoặc null/rỗng (BR-AUTH-02)")
    void testLoginFailureInvalidCredentials(String username, String password) {
        User result = authService.login(username, password);
        assertNull(result, "Thông tin đăng nhập không hợp lệ phải trả về null");
    }

    @Test
    @DisplayName("TC_JU_04: Đăng nhập thất bại với tài khoản bị khóa active=false (BR-AUTH-02)")
    void testLoginFailureLockedAccount() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123"),
                "Tài khoản bị khóa phải ném IllegalStateException"
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage(), "Thông báo lỗi khóa tài khoản phải khớp đặc tả");
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản mới thành công kèm trim khoảng trắng (BR-AUTH-04)")
    void testRegisterSuccess() {
        User created = authService.register("  new_user01  ", " new_user01@test.com ", "Pass123", "Pass123");

        assertNotNull(created, "Đăng ký thành công phải trả về đối tượng User");
        assertEquals(4, created.getId(), "ID tự tăng tiếp theo sau 3 user mẫu phải là 4");
        assertEquals("new_user01", created.getUsername(), "Username phải được trim()");
        assertEquals("new_user01@test.com", created.getEmail(), "Email phải được trim()");
        assertEquals("USER", created.getRole(), "Vai trò mặc định phải là USER");
        assertTrue(created.isActive(), "Tài khoản mới phải active=true");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ab", "a_1234567890123456789", "user-01", "user 01", "user@01"})
    @DisplayName("TC_JU_06: Đăng ký thất bại khi username vi phạm biên 3-20 hoặc ký tự đặc biệt (BR-AUTH-03)")
    void testRegisterInvalidUsername(String invalidUsername) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(invalidUsername, "valid06@test.com", "Pass123", "Pass123"),
                "Username sai quy tắc phải ném IllegalArgumentException"
        );
        assertTrue(ex.getMessage().contains("3–20 ký tự"),
                "Thông báo lỗi username phải nêu rõ giới hạn 3–20 ký tự");
    }

    @Test
    @DisplayName("TC_JU_07: Đăng ký thất bại khi username trùng lặp không phân biệt hoa/thường (BR-AUTH-03)")
    void testRegisterDuplicateUsernameCaseInsensitive() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("ADMIN", "unique07@test.com", "Pass123", "Pass123"),
                "Username trùng phải ném IllegalArgumentException"
        );
        assertEquals("Tên đăng nhập đã tồn tại", ex.getMessage(), "Thông báo trùng username phải khớp đặc tả");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"invalid-email", "user@domain", "user @test.com", "@test.com", "a@@b.com"})
    @DisplayName("TC_JU_08: Đăng ký thất bại khi email sai định dạng (BR-AUTH-03)")
    void testRegisterInvalidEmailFormat(String invalidEmail) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("valid_user08", invalidEmail, "Pass123", "Pass123"),
                "Email sai định dạng phải ném IllegalArgumentException"
        );
        assertEquals("Email không đúng định dạng", ex.getMessage(), "Thông báo lỗi email phải khớp đặc tả");
    }

    @Test
    @DisplayName("TC_JU_09: Đăng ký thất bại khi email trùng lặp không phân biệt hoa/thường (BR-AUTH-03)")
    void testRegisterDuplicateEmailCaseInsensitive() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("fresh_user09", "ADMIN@CINEMA.LOCAL", "Pass123", "Pass123"),
                "Email trùng phải ném IllegalArgumentException"
        );
        assertEquals("Email đã được sử dụng", ex.getMessage(), "Thông báo trùng email phải khớp đặc tả");
    }

    @Test
    @DisplayName("TC_JU_10: Kiểm tra biên độ dài 6-32 và quy tắc ký tự của password (BR-AUTH-03)")
    void testPasswordValidationBoundaries() {
        String valid32 = "A1" + "b".repeat(30);
        String invalid33 = "A1" + "b".repeat(31);

        assertTrue(authService.isValidPassword("Abcde1"), "Biên dưới 6 ký tự có chữ và số phải hợp lệ");
        assertTrue(authService.isValidPassword(valid32), "Biên trên 32 ký tự có chữ và số phải hợp lệ");

        assertFalse(authService.isValidPassword("Abcd1"), "5 ký tự (min-1) phải không hợp lệ");
        assertFalse(authService.isValidPassword(invalid33), "33 ký tự (max+1) phải không hợp lệ");
        assertFalse(authService.isValidPassword("Abc 123"), "Mật khẩu chứa khoảng trắng phải không hợp lệ");
        assertFalse(authService.isValidPassword("abcdef"), "Mật khẩu thiếu chữ số phải không hợp lệ");
        assertFalse(authService.isValidPassword("123456"), "Mật khẩu thiếu chữ cái phải không hợp lệ");
        assertFalse(authService.isValidPassword(null), "Mật khẩu null phải không hợp lệ");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("valid_user10", "user10@test.com", "Abcd1", "Abcd1"),
                "Đăng ký với mật khẩu không hợp lệ phải ném IllegalArgumentException"
        );
        assertTrue(ex.getMessage().contains("6–32 ký tự"),
                "Thông báo lỗi mật khẩu phải nêu rõ giới hạn 6–32 ký tự");
    }

    @Test
    @DisplayName("TC_JU_11: Đăng ký thất bại khi confirmPassword không khớp hoặc null (BR-AUTH-03)")
    void testRegisterConfirmPasswordMismatch() {
        IllegalArgumentException exMismatch = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("valid_user11", "user11@test.com", "Pass123", "Pass124"),
                "Xác nhận mật khẩu sai phải ném IllegalArgumentException"
        );
        assertEquals("Xác nhận mật khẩu không khớp", exMismatch.getMessage());

        IllegalArgumentException exNull = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("valid_user11b", "user11b@test.com", "Pass123", null),
                "Xác nhận mật khẩu null phải ném IllegalArgumentException"
        );
        assertEquals("Xác nhận mật khẩu không khớp", exNull.getMessage());
    }
}
