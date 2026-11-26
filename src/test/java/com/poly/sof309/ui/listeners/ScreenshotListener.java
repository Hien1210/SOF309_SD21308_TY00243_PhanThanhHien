package com.poly.sof309.ui.listeners;

import com.poly.sof309.ui.support.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * =========================================================================
 * [Y4-P2] Tự động chụp ảnh màn hình mỗi khi một test TestNG fail, lưu vào
 * thư mục screenshots/ ở gốc project. Đăng ký qua <listeners> trong
 * testng.xml (không gắn @Listeners trên từng class để tránh chụp trùng).
 * =========================================================================
 */
public class ScreenshotListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverFactory.getDriver();
        if (!(driver instanceof TakesScreenshot)) {
            return;
        }

        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dir = new File("screenshots");
            dir.mkdirs();
            File dest = new File(dir, result.getMethod().getMethodName() + "_" + System.currentTimeMillis() + ".png");
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
