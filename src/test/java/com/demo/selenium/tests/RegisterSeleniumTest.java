package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.utils.DataGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Register Flow Tests (TC_SE_01 - TC_SE_02)")
class RegisterSeleniumTest extends BaseUiTest {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công bằng dữ liệu động (BR-AUTH-04, NFR-03)")
    void testRegisterSuccessWithDynamicData() {
        String username = DataGenerator.uniqueUsername("reg");
        String email = DataGenerator.uniqueEmail(username);

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl());
        registerPage.register(username, email, "Pass123", "Pass123");

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.isLoginFormVisible(),
                "Sau khi đăng ký thành công phải chuyển sang trang có form đăng nhập (#login-form)");
        assertTrue(loginPage.hasSuccessMessage(),
                "Phải hiển thị thông báo đăng ký thành công (#success-msg)");
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký thành công"),
                "Nội dung #success-msg phải chứa 'Đăng ký thành công'");
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi confirmPassword không khớp và giữ lại username/email (BR-AUTH-03)")
    void testRegisterMismatchPasswordRetainsInputs() {
        String username = DataGenerator.uniqueUsername("err");
        String email = DataGenerator.uniqueEmail(username);

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl());
        registerPage.register(username, email, "Pass123", "Pass999");

        assertTrue(registerPage.isRegisterFormVisible(),
                "Đăng ký lỗi phải ở lại trang đăng ký (#register-form)");
        assertTrue(registerPage.hasErrorMessage(),
                "Phải hiển thị thông báo lỗi (#error-msg)");
        assertTrue(registerPage.getErrorMessage().contains("Xác nhận mật khẩu không khớp"),
                "Thông báo lỗi phải nêu rõ xác nhận mật khẩu không khớp");
        assertEquals(username, registerPage.getUsernameValue(),
                "Giá trị #username phải được giữ lại sau khi lỗi validation");
        assertEquals(email, registerPage.getEmailValue(),
                "Giá trị #email phải được giữ lại sau khi lỗi validation");
    }
}
