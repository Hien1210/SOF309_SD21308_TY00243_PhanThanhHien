package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.RegisterPage;
import com.poly.sof309.ui.support.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * =========================================================================
 * [Y4-P2] Selenium thật cho luồng Đăng ký + xác thực OTP.
 *
 * Ứng với TC_REG_01 (đăng ký hợp lệ, mức UI) và TC_REG_09 (OTP sai) trong
 * docs/TEST_CASES.md. KHÔNG kiểm thử TC_REG_10 (OTP hết hạn) ở đây: mã OTP
 * thật chỉ được gửi qua email và lưu dạng hash trong DB (xem
 * OtpService.java), không có cơ chế test-mode trả mã cố định, và chờ thật
 * hết TTL (vài phút) sẽ làm suite chạy quá chậm. Case này vẫn ở trạng thái
 * Pending trong docs/TEST_CASES.md.
 *
 * CÙNG LÝ DO ĐÓ: testRegisterValidDataShowsOtpVerification() (case dương
 * tính) chỉ test được tới đúng lúc chuyển sang trang xác thực OTP - KHÔNG
 * thể test tiếp tới "tài khoản được tạo thật", vì bước đó cần đọc đúng mã
 * OTP thật từ hộp thư email (mailforspam.com), không có cách nào tự động
 * đọc được trong phạm vi dự án này.
 * =========================================================================
 */
public class RegisterOtpTest {
    private WebDriver driver;
    private RegisterPage registerPage;
    private final String BASE_URL_REGISTER = "http://localhost:8080/register";

    // groups khai báo tường minh (nhất quán với LoginDataDrivenTest/GameCrudTest
    // sau khi tìm ra bug CI: TestNG loại bỏ configuration method không khai báo
    // groups khi suite đang lọc nhóm - testng.xml có hướng dẫn chạy
    // -Dgroups=regression ở local, nên phải khai báo để không dính lại bug đó).
    @BeforeMethod(groups = {"smoke", "regression"})
    public void setUp() {
        driver = DriverFactory.createChromeDriver();
        registerPage = new RegisterPage(driver);
    }

    @AfterMethod(groups = {"smoke", "regression"})
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    @Test(groups = "regression")
    public void testRegisterValidDataShowsOtpVerification() {
        long unique = System.currentTimeMillis();
        String username = "qa_reg_ok_" + unique;
        String email = "qa_reg_ok_" + unique + "@mailforspam.com";

        driver.get(BASE_URL_REGISTER);
        registerPage.registerAccount(username, email, "ValidPass@2026!", "QA Bot OK");

        // Case dương tính (positive): chỉ xác nhận dữ liệu hợp lệ -> không có
        // lỗi validate, server kích hoạt gửi OTP thành công -> chuyển đúng
        // sang trang xác thực. KHÔNG xác nhận "tài khoản được tạo thật" (xem
        // giới hạn đã ghi rõ trong Javadoc đầu file).
        assertTrue(driver.getCurrentUrl().contains("/register/verify"),
                "Đăng ký với dữ liệu hợp lệ phải chuyển sang trang xác thực OTP");
    }

    @Test(groups = "regression")
    public void testRegisterWrongOtpShowsError() {
        long unique = System.currentTimeMillis();
        String username = "qa_reg_" + unique;
        // mailforspam.com là domain nhận mail tạm thời thật (giống account CR7
        // có sẵn trong GameNestDB) - email OTP thật gửi tới đây không bị bounce
        // dội ngược về hộp thư Gmail của dự án, khác với domain example.com
        // (không có hộp thư thật, gây email lỗi dội lại mỗi lần chạy test).
        String email = "qa_reg_" + unique + "@mailforspam.com";

        driver.get(BASE_URL_REGISTER);
        registerPage.registerAccount(username, email, "ValidPass@2026!", "QA Bot");

        assertTrue(driver.getCurrentUrl().contains("/register/verify"),
                "Đăng ký hợp lệ phải chuyển sang trang xác thực OTP");

        // Gửi 1 mã OTP sai bất kỳ - không cần đọc email thật, chỉ cần kiểm tra
        // hệ thống từ chối mã không đúng (xem OtpService#verify, dòng ném
        // "Mã OTP không đúng." khi submit lần đầu với mã sai).
        registerPage.enterOtp("000000");
        registerPage.submitOtp();

        assertEquals(registerPage.getOtpError(), "Mã OTP không đúng.");
    }
}
