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

    @BeforeMethod
    public void setUp() {
        // [TẠM THỜI - chẩn đoán lỗi driver null trên CI, vòng 2: bọc try-catch
        // để bắt bất kỳ Throwable nào có thể đang bị nuốt âm thầm, và in
        // identityHashCode để so sánh có đúng 1 instance giữa setUp() và
        // test method hay không. Sẽ gỡ sau khi xác định xong.]
        System.out.println("[DEBUG2] setUp() ENTER instance=" + System.identityHashCode(this)
                + " thread=" + Thread.currentThread().getName());
        try {
            driver = DriverFactory.createChromeDriver();
            loginPage = new LoginPage(driver);
            System.out.println("[DEBUG2] setUp() SUCCESS instance=" + System.identityHashCode(this)
                    + " driver=" + driver);
        } catch (Throwable t) {
            System.out.println("[DEBUG2] setUp() THREW: " + t);
            t.printStackTrace(System.out);
            throw t;
        }
    }

    @AfterMethod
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
        System.out.println("[DEBUG2] testLoginDataDriven ENTER instance=" + System.identityHashCode(this)
                + " driver=" + driver + " username=" + username);
        // [TẠM THỜI - chẩn đoán vòng 3, sẽ gỡ sau khi xác định xong]
        System.out.println("[DEBUG3] TestNG jar=" + org.testng.TestNG.class.getProtectionDomain().getCodeSource().getLocation());
        for (java.lang.reflect.Method m : this.getClass().getDeclaredMethods()) {
            if (m.isAnnotationPresent(org.testng.annotations.BeforeMethod.class)) {
                System.out.println("[DEBUG3] Found @BeforeMethod on compiled class: " + m.getName());
            }
        }
        System.out.println("[DEBUG3] All declared methods: " + java.util.Arrays.toString(this.getClass().getDeclaredMethods()));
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
