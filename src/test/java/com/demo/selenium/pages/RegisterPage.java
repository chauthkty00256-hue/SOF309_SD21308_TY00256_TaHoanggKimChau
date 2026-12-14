package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("username");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By CONFIRM_PASSWORD_INPUT = By.id("confirmPassword");
    private static final By REGISTER_BUTTON = By.id("btn-register");
    private static final By REGISTER_FORM = By.id("register-form");
    private static final By ERROR_BANNER = By.id("error-msg");
    private static final By LOGIN_LINK = By.id("link-login");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        waitForPageReady();
        waitVisible(REGISTER_FORM);
        return this;
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(USERNAME_INPUT, username);
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        type(CONFIRM_PASSWORD_INPUT, confirmPassword);
        clickAndWaitForReload(REGISTER_BUTTON);
    }

    public LoginPage goToLogin() {
        clickAndWaitForReload(LOGIN_LINK);
        return new LoginPage(driver);
    }

    public boolean isRegisterFormVisible() {
        return isDisplayed(REGISTER_FORM);
    }

    public boolean hasErrorMessage() {
        return isDisplayed(ERROR_BANNER);
    }

    public String getErrorMessage() {
        return getTextIfPresent(ERROR_BANNER);
    }

    public String getUsernameValue() {
        return waitVisible(USERNAME_INPUT).getAttribute("value");
    }

    public String getEmailValue() {
        return waitVisible(EMAIL_INPUT).getAttribute("value");
    }
}
