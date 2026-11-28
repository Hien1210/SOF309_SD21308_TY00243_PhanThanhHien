package com.poly.sof309.ui.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4-P2] TẠO & QUẢN LÝ WebDriver DÙNG CHUNG CHO CÁC TEST TESTNG
 * Gom logic headless-if-CI (đang lặp lại trong LoginTest.java - không sửa
 * file đó) và giữ driver hiện tại theo ThreadLocal để ScreenshotListener
 * lấy được đúng driver của test đang fail.
 * =========================================================================
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> CURRENT = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver createChromeDriver() {
        // [TẠM THỜI - chẩn đoán lỗi driver null trên CI, sẽ gỡ sau khi xác định xong]
        System.out.println("[DEBUG] DriverFactory.createChromeDriver() entered, CI=" + System.getenv("CI"));
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getenv("CI"))) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        WebDriver driver = new ChromeDriver(options);
        System.out.println("[DEBUG] new ChromeDriver(options) succeeded");
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();
        CURRENT.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        return CURRENT.get();
    }

    public static void quitDriver() {
        WebDriver driver = CURRENT.get();
        if (driver != null) {
            driver.quit();
            CURRENT.remove();
        }
    }
}
