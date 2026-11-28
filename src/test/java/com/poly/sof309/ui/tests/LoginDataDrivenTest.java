package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.support.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * =========================================================================
 * [Y4-P2] DATA-DRIVEN TESTING VỚI @DataProvider (theo đúng mẫu đề bài,
 * Tuần 4 - Bước 4.2): chạy lại luồng đăng nhập với nhiều bộ tài khoản
 * khác nhau (hợp lệ / sai password / tài khoản bị khóa) trong 1 test.
 *
 * Ứng với TC_AUTH_01 (đăng nhập hợp lệ), TC_AUTH_04 (sai password) và
 * TC_AUTH_07 (tài khoản BANNED) trong docs/TEST_CASES.md - các case này
 * đã Pass ở tầng Service (JUnit), test này bổ sung xác nhận UI thật.
 * =========================================================================
 */
public class LoginDataDrivenTest {
    private WebDriver driver;
    private LoginPage loginPage;
    private final String BASE_URL = "http://localhost:8080/login";

    // groups khai báo tường minh (KHÔNG để trống) - đã xác nhận qua debug
    // thật trên CI: TestNG 7.10.2 lọc theo <groups><run><include> trong
    // suite XML (testng-ci-smoke.xml) VẪN loại bỏ configuration method nào
    // không khai báo groups, dù tài liệu TestNG nói ngược lại. Khai báo đủ
    // cả 2 nhóm đang dùng trong dự án để setUp/tearDown luôn được gọi dù
    // suite lọc theo nhóm nào.
    @BeforeMethod(groups = {"smoke", "regression"})
    public void setUp() {
        driver = DriverFactory.createChromeDriver();
        loginPage = new LoginPage(driver);
    }

    @AfterMethod(groups = {"smoke", "regression"})
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][]{
                {"qa_test", "QaTest@2026!", true},
                {"qa_test", "wrong-password", false},
                {"qa_banned", "QaBanned@2026!", false}
        };
    }

    @Test(dataProvider = "loginAccounts", groups = "smoke")
    public void testLoginDataDriven(String username, String password, boolean expectSuccess) {
        driver.get(BASE_URL);
        loginPage.login(username, password);

        if (expectSuccess) {
            assertTrue(driver.getCurrentUrl().contains("/home") || driver.getCurrentUrl().contains("/dashboard"),
                    "Đăng nhập hợp lệ phải chuyển về trang chủ");
        } else {
            assertTrue(driver.getCurrentUrl().contains("/login"),
                    "Đăng nhập thất bại phải ở lại trang /login");
            assertFalse(loginPage.getErrorMessage().isBlank(),
                    "Phải hiển thị thông báo lỗi khi đăng nhập thất bại");
        }
    }
}
