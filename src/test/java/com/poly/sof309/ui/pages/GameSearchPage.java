package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL (POM) CHO TRANG TÌM KIẾM GAME CÔNG KHAI (/games)
 * Khác hẳn GamePage.java (trang Admin, cần đăng nhập) - trang này công
 * khai, không cần đăng nhập, chỉ hiển thị game đang ACTIVE (xem
 * GamesServlet.java: "Only ACTIVE games are ever shown here").
 * =========================================================================
 */
public class GameSearchPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By searchInput = By.cssSelector(".search-form input[name='q']");
    private final By searchButton = By.cssSelector(".search-form button[type='submit']");
    private final By gameCardTitles = By.cssSelector(".game-grid .game-card h3");
    private final By emptyMessage = By.cssSelector("p.empty");

    public GameSearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void search(String keyword) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        driver.findElement(searchInput).clear();
        driver.findElement(searchInput).sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    public boolean isGameInResults(String name) {
        List<org.openqa.selenium.WebElement> titles = driver.findElements(gameCardTitles);
        return titles.stream().anyMatch(el -> el.getText().equals(name));
    }

    public boolean isEmptyMessageShown() {
        return !driver.findElements(emptyMessage).isEmpty();
    }
}
