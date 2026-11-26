package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4] MẪU PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG NHẬP
 * Class này chỉ quản lý các phần tử (Locator) và hành động trên trang Web.
 * =========================================================================
 */
public class LoginPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // 1. Định nghĩa các Locator trên trang đăng nhập của web cá nhân
    private By txtUsername = By.id("identifier");
    private By txtPassword = By.id("password");
    private By btnLogin = By.xpath("//button[@type='submit']");
    // login.jsp render 2 <span> trong .alert-error: span đầu là icon
    // (material-symbols-outlined), span sau mới là nội dung lỗi thật.
    private By lblErrorMessage = By.cssSelector(".alert-error span:not(.alert-icon)");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        // 20s thay vì 10s: request đầu tiên tới app sau khi Tomcat vừa khởi
        // động có thể chậm hơn bình thường (JSP biên dịch lần đầu, pool kết
        // nối DB khởi tạo lần đầu) - 10s từng không đủ cho lần đăng nhập đầu
        // tiên trong cả suite dù các lần sau đó đều rất nhanh.
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // 2. Các hành động nghiệp vụ
    public void enterUsername(String username) {
        driver.findElement(txtUsername).clear();
        driver.findElement(txtUsername).sendKeys(username);
    }

    public void enterPassword(String password) {
        driver.findElement(txtPassword).clear();
        driver.findElement(txtPassword).sendKeys(password);
    }

    public void clickLogin() {
        driver.findElement(btnLogin).click();
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        waitForLoginOutcome();
    }

    /**
     * Sau khi bấm Đăng nhập, trang chuyển hướng qua 1 request mới (redirect
     * thành công hoặc forward về /login kèm lỗi) - việc này mất một khoảng
     * thời gian round-trip. Nếu gọi driver.getCurrentUrl() ngay sau click()
     * mà không đợi, có thể đọc trúng URL cũ trước khi điều hướng kịp xảy ra
     * (race condition, đặc biệt rõ khi máy đang chạy nhiều Selenium cùng
     * lúc). Đợi tới khi 1 trong 2 việc xảy ra: URL rời khỏi "/login" (đăng
     * nhập thành công) hoặc thông báo lỗi hiện ra (đăng nhập thất bại).
     */
    private void waitForLoginOutcome() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.not(ExpectedConditions.urlContains("/login")),
                ExpectedConditions.visibilityOfElementLocated(lblErrorMessage)
        ));
    }

    public String getErrorMessage() {
        return driver.findElement(lblErrorMessage).getText();
    }
}

