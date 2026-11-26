package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4-P1] PAGE OBJECT MODEL (POM) CHO LUỒNG ĐĂNG KÝ (/register) VÀ
 * XÁC THỰC OTP (/register/verify) - GameNest render 2 màn hình này riêng,
 * nhưng cả 2 cùng thuộc 1 luồng nghiệp vụ nên gộp vào 1 Page Object.
 * =========================================================================
 */
public class RegisterPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // --- /register ---
    private final By txtUsername = By.id("username");
    private final By txtEmail = By.id("email");
    private final By txtPassword = By.id("password");
    private final By txtDisplayName = By.id("displayName");
    private final By btnRegisterSubmit = By.cssSelector(".btn-submit");
    private final By lblRegisterError = By.cssSelector(".alert-error span:not(.alert-icon)");

    // --- /register/verify (2 nút submit trên cùng trang: xác nhận & gửi lại) ---
    private final By txtOtp = By.id("otp");
    private final By btnOtpConfirm = By.cssSelector("button.btn-submit");
    private final By btnOtpResend = By.cssSelector("button.btn-secondary");
    private final By lblOtpError = By.cssSelector(".alert-error span:not(.alert-icon)");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void registerAccount(String username, String email, String password, String displayName) {
        driver.findElement(txtUsername).clear();
        driver.findElement(txtUsername).sendKeys(username);
        driver.findElement(txtEmail).clear();
        driver.findElement(txtEmail).sendKeys(email);
        driver.findElement(txtPassword).clear();
        driver.findElement(txtPassword).sendKeys(password);
        if (displayName != null && !displayName.isBlank()) {
            driver.findElement(txtDisplayName).clear();
            driver.findElement(txtDisplayName).sendKeys(displayName);
        }
        driver.findElement(btnRegisterSubmit).click();
    }

    public String getRegisterError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblRegisterError)).getText();
    }

    public void enterOtp(String code) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(txtOtp));
        driver.findElement(txtOtp).clear();
        driver.findElement(txtOtp).sendKeys(code);
    }

    public void submitOtp() {
        driver.findElement(btnOtpConfirm).click();
    }

    public void resendOtp() {
        driver.findElement(btnOtpResend).click();
    }

    public String getOtpError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblOtpError)).getText();
    }
}
