package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class ShowsPage extends BasePage {

    private static final By WELCOME_USER = By.id("welcome-user");
    private static final By LOGOUT_BUTTON = By.id("btn-logout");
    private static final By ERROR_BANNER = By.id("error-msg");
    private static final By SUCCESS_BANNER = By.id("success-msg");
    private static final By CODE_INPUT = By.id("code");
    private static final By TITLE_INPUT = By.id("title");
    private static final By TICKET_PRICE_INPUT = By.id("ticketPrice");
    private static final By SEATS_INPUT = By.id("seats");
    private static final By GENRE_INPUT = By.id("genre");
    private static final By SAVE_BUTTON = By.id("btn-save");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By SEARCH_BUTTON = By.id("btn-search");
    private static final By SHOW_TABLE = By.id("show-table");
    private static final By TABLE_ROWS = By.cssSelector("#show-table tbody tr");

    public ShowsPage(WebDriver driver) {
        super(driver);
    }

    public ShowsPage openDirect(String baseUrl) {
        driver.get(baseUrl + "/shows");
        waitForPageReady();
        return this;
    }

    public boolean isShowsTableVisible() {
        return isDisplayed(SHOW_TABLE);
    }

    public String getWelcomeText() {
        return waitVisible(WELCOME_USER).getText().trim();
    }

    public LoginPage logout() {
        clickAndWaitForReload(LOGOUT_BUTTON);
        return new LoginPage(driver);
    }

    public void saveShow(String code, String title, String ticketPrice, String seats, String genre) {
        type(CODE_INPUT, code);
        type(TITLE_INPUT, title);
        type(TICKET_PRICE_INPUT, ticketPrice);
        type(SEATS_INPUT, seats);
        type(GENRE_INPUT, genre);
        clickAndWaitForReload(SAVE_BUTTON);
    }

    public void clickEditByCode(String code) {
        String id = getShowIdByCode(code);
        waitClickable(By.id("btn-edit-" + id)).click();
    }

    public void updateCurrentlyEditingShow(String title, String ticketPrice, String seats, String genre) {
        type(TITLE_INPUT, title);
        type(TICKET_PRICE_INPUT, ticketPrice);
        type(SEATS_INPUT, seats);
        type(GENRE_INPUT, genre);
        clickAndWaitForReload(SAVE_BUTTON);
    }

    public void deleteShowByCode(String code) {
        String id = getShowIdByCode(code);
        clickAndWaitForReload(By.id("btn-delete-" + id));
    }

    public void search(String keyword) {
        type(SEARCH_INPUT, keyword);
        clickAndWaitForReload(SEARCH_BUTTON);
    }

    public String getShowIdByCode(String code) {
        WebElement row = waitVisible(By.cssSelector("tr[data-show-code='" + code + "']"));
        return row.findElement(By.cssSelector("td:first-child")).getText().trim();
    }

    public boolean hasShowCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-show-code='" + code + "']")).isEmpty();
    }

    public int countShowsWithCode(String code) {
        return driver.findElements(By.cssSelector("tr[data-show-code='" + code + "']")).size();
    }

    public String getShowRowTextByCode(String code) {
        WebElement row = waitVisible(By.cssSelector("tr[data-show-code='" + code + "']"));
        return row.getText().trim();
    }

    public List<String> getAllDisplayedShowCodes() {
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        List<String> codes = new ArrayList<>();
        for (WebElement row : rows) {
            String code = row.getAttribute("data-show-code");
            if (code != null) {
                codes.add(code);
            }
        }
        return codes;
    }

    public boolean hasSuccessMessage() {
        return isDisplayed(SUCCESS_BANNER);
    }

    public String getSuccessMessage() {
        return getTextIfPresent(SUCCESS_BANNER);
    }

    public boolean hasErrorMessage() {
        return isDisplayed(ERROR_BANNER);
    }

    public String getErrorMessage() {
        return getTextIfPresent(ERROR_BANNER);
    }
}
