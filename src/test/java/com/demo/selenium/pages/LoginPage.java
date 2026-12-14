package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("btn-login");
    private static final By LOGIN_FORM = By.id("login-form");
    private static final By ERROR_BANNER = By.id("error-msg");
    private static final By SUCCESS_BANNER = By.id("success-msg");
    private static final By REGISTER_LINK = By.id("link-register");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitForPageReady();
        waitVisible(LOGIN_FORM);
        return this;
    }

    public void login(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        clickAndWaitForReload(LOGIN_BUTTON);
    }

    public RegisterPage goToRegister() {
        clickAndWaitForReload(REGISTER_LINK);
        return new RegisterPage(driver);
    }

    public boolean isLoginFormVisible() {
        return isDisplayed(LOGIN_FORM);
    }

    public boolean hasErrorMessage() {
        return isDisplayed(ERROR_BANNER);
    }

    public String getErrorMessage() {
        return getTextIfPresent(ERROR_BANNER);
    }

    public boolean hasSuccessMessage() {
        return isDisplayed(SUCCESS_BANNER);
    }

    public String getSuccessMessage() {
        return getTextIfPresent(SUCCESS_BANNER);
    }
}
