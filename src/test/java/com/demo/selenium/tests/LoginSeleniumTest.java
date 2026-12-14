package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Login & Logout Flow Tests (TC_SE_03 - TC_SE_05)")
class LoginSeleniumTest extends BaseUiTest {

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin chuyển sang /shows (BR-AUTH-01)")
    void testLoginSuccessAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl());
        loginPage.login("admin", "Admin123");

        ShowsPage showsPage = new ShowsPage(driver);
        assertTrue(showsPage.getCurrentUrl().contains("/shows"),
                "Đăng nhập thành công phải chuyển hướng tới URL chứa /shows");
        assertTrue(showsPage.isShowsTableVisible(),
                "Trang quản lý suất chiếu phải hiển thị bảng #show-table");
        assertTrue(showsPage.getWelcomeText().contains("admin"),
                "Lời chào #welcome-user phải hiển thị tên tài khoản admin");
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại khi sai mật khẩu và tài khoản bị khóa (BR-AUTH-02)")
    void testLoginFailureInvalidPasswordAndLockedAccount() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl());
        loginPage.login("admin", "WrongPass1");

        assertTrue(loginPage.isLoginFormVisible(),
                "Sai mật khẩu phải ở lại trang đăng nhập");
        assertTrue(loginPage.hasErrorMessage(),
                "Sai mật khẩu phải hiển thị #error-msg");

        loginPage.login("locked", "Locked123");
        assertTrue(loginPage.isLoginFormVisible(),
                "Tài khoản bị khóa phải ở lại trang đăng nhập");
        assertTrue(loginPage.hasErrorMessage(),
                "Tài khoản bị khóa phải hiển thị #error-msg");
        assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"),
                "Thông báo lỗi tài khoản bị khóa phải chứa 'Tài khoản đã bị khóa'");
    }

    @Test
    @DisplayName("TC_SE_05: Đăng xuất hủy phiên và chặn truy cập trực tiếp /shows (BR-AUTH-05, BR-SHOW-01, NFR-02)")
    void testLogoutInvalidatesSessionAndBlocksDirectAccessToShows() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl());
        loginPage.login("admin", "Admin123");

        ShowsPage showsPage = new ShowsPage(driver);
        assertTrue(showsPage.isShowsTableVisible(), "Phải vào được trang /shows trước khi đăng xuất");

        LoginPage afterLogout = showsPage.logout();
        assertTrue(afterLogout.getCurrentUrl().contains("/login"),
                "Sau khi bấm Đăng xuất phải chuyển hướng về /login");
        assertTrue(afterLogout.isLoginFormVisible(),
                "Trang đăng nhập phải hiển thị sau khi đăng xuất");

        showsPage.openDirect(baseUrl());
        assertTrue(driver.getCurrentUrl().contains("/login"),
                "Truy cập trực tiếp /shows sau khi đăng xuất phải bị chuyển ngược về /login");
        assertFalse(showsPage.isShowsTableVisible(),
                "Người dùng chưa đăng nhập không được nhìn thấy bảng #show-table");
    }
}
