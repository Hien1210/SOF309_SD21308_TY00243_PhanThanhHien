package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.GamePage;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.support.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * =========================================================================
 * [Y4-P2] CRUD Game (quyền ADMIN) bằng TestNG: groups smoke/regression và
 * dependsOnMethods để ràng buộc thứ tự thêm -> sửa -> vô hiệu hóa -> kích
 * hoạt lại (theo đúng mẫu đề bài, Tuần 4 - Bước 4.1).
 *
 * Ứng với TC_GAME_01, 02, 04, 06, 07, 09, 10 (docs/TEST_CASES.md) đã Pass
 * ở tầng JUnit, và đặc biệt TC_GAME_11 (phân quyền truy cập) vốn chỉ kiểm
 * thử được bằng Selenium vì nằm ở Filter, không thuộc Service.
 *
 * Mỗi test method tự tạo driver + tự đăng nhập riêng (không dùng chung
 * session giữa các method) để testAccessDeniedWhenNotLoggedIn/ForNonAdmin
 * không bị ảnh hưởng bởi session admin của các test khác. Dữ liệu game
 * được lưu thật trong DB nên các method phụ thuộc (dependsOnMethods) vẫn
 * thấy đúng game đã tạo dù đăng nhập lại từ đầu.
 * =========================================================================
 */
public class GameCrudTest {
    private WebDriver driver;
    private GamePage gamePage;
    private LoginPage loginPage;
    private String createdGameName;

    private static final String BASE_URL = "http://localhost:8080";
    private static final String ADMIN_USERNAME = "qa_admin";
    private static final String ADMIN_PASSWORD = "QaAdmin@2026!";
    private static final String NON_ADMIN_USERNAME = "qa_test";
    private static final String NON_ADMIN_PASSWORD = "QaTest@2026!";

    // groups khai báo tường minh (KHÔNG để trống) - đã xác nhận qua debug
    // thật trên CI: TestNG 7.10.2 lọc theo <groups><run><include> trong
    // suite XML (testng-ci-smoke.xml) VẪN loại bỏ configuration method nào
    // không khai báo groups, dù tài liệu TestNG nói ngược lại. Khai báo đủ
    // cả 2 nhóm đang dùng trong dự án để setUp/tearDown luôn được gọi dù
    // suite lọc theo nhóm nào.
    @BeforeMethod(groups = {"smoke", "regression"})
    public void setUp() {
        driver = DriverFactory.createChromeDriver();
        gamePage = new GamePage(driver);
        loginPage = new LoginPage(driver);
    }

    @AfterMethod(groups = {"smoke", "regression"})
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    private void loginAsAdmin() {
        driver.get(BASE_URL + "/login");
        loginPage.login(ADMIN_USERNAME, ADMIN_PASSWORD);
    }

    private void loginAsNonAdmin() {
        driver.get(BASE_URL + "/login");
        loginPage.login(NON_ADMIN_USERNAME, NON_ADMIN_PASSWORD);
    }

    @Test(groups = "smoke")
    public void testGameListDisplayed() {
        loginAsAdmin();
        driver.get(BASE_URL + "/admin/games");
        assertTrue(gamePage.isGameTableVisible(), "Danh sách game phải hiển thị cho Admin");
    }

    @Test(groups = "regression")
    public void testCreateGameSuccess() {
        loginAsAdmin();
        createdGameName = "Valorant QA " + System.currentTimeMillis();

        driver.get(BASE_URL + "/admin/games");
        gamePage.openNewGameForm();
        gamePage.fillGameForm(createdGameName, "Mô tả test tự động", null, "2024-01-01");
        gamePage.submitForm();

        assertTrue(driver.getCurrentUrl().endsWith("/admin/games"), "Tạo thành công phải redirect về /admin/games");
        assertTrue(gamePage.isGameInList(createdGameName), "Game mới phải xuất hiện trong danh sách");
    }

    @Test(groups = "regression", dependsOnMethods = "testCreateGameSuccess")
    public void testEditGameSuccess() {
        loginAsAdmin();
        driver.get(BASE_URL + "/admin/games");
        gamePage.clickEditFor(createdGameName);
        gamePage.fillGameForm(createdGameName, "Mô tả đã được sửa", null, null);
        gamePage.submitForm();

        driver.get(BASE_URL + "/admin/games");
        assertTrue(gamePage.isGameInList(createdGameName), "Game vẫn phải còn trong danh sách sau khi sửa");
    }

    @Test(groups = "regression", dependsOnMethods = "testEditGameSuccess")
    public void testDeactivateGame() {
        loginAsAdmin();
        driver.get(BASE_URL + "/admin/games");
        gamePage.clickStatusToggleFor(createdGameName);

        driver.get(BASE_URL + "/admin/games");
        assertEquals(gamePage.getRowStatusLabel(createdGameName), "Tạm ẩn");
    }

    @Test(groups = "regression", dependsOnMethods = "testDeactivateGame")
    public void testActivateGame() {
        loginAsAdmin();
        driver.get(BASE_URL + "/admin/games");
        gamePage.clickStatusToggleFor(createdGameName);

        driver.get(BASE_URL + "/admin/games");
        assertEquals(gamePage.getRowStatusLabel(createdGameName), "Hoạt động");
    }

    @Test(groups = "regression")
    public void testFormValidationBlankName() {
        loginAsAdmin();
        driver.get(BASE_URL + "/admin/games/new");
        // #name có thuộc tính HTML required - gỡ bỏ qua JS để request thật sự
        // gửi tới server với tên trống, thay vì bị trình duyệt tự chặn trước.
        gamePage.removeNameRequiredAttribute();
        gamePage.fillGameForm("", null, null, null);
        gamePage.submitForm();
        assertEquals(gamePage.getFormError(), "Tên game không được để trống.");
    }

    @Test(groups = "regression")
    public void testFormValidationNameTooLong() {
        loginAsAdmin();
        driver.get(BASE_URL + "/admin/games/new");
        // input #name có maxlength=150 ở HTML, phải set qua JS để vượt qua
        // và thực sự chạm vào validation phía server (xem GamePage.forceSetName).
        gamePage.forceSetName("A".repeat(151));
        gamePage.submitForm();
        assertEquals(gamePage.getFormError(), "Tên game không được vượt quá 150 ký tự.");
    }

    @Test(groups = "regression")
    public void testFormValidationBadReleaseDate() {
        loginAsAdmin();
        driver.get(BASE_URL + "/admin/games/new");
        gamePage.fillGameForm("Old Game QA " + System.currentTimeMillis(), null, null, "1900-01-01");
        gamePage.submitForm();
        assertEquals(gamePage.getFormError(), "Ngày phát hành không hợp lệ.");
    }

    @Test(groups = "regression")
    public void testAccessDeniedWhenNotLoggedIn() {
        // Không đăng nhập - vào thẳng trang admin.
        driver.get(BASE_URL + "/admin/games/new");
        assertTrue(driver.getCurrentUrl().contains("/account/login.jsp"),
                "Chưa đăng nhập phải bị redirect về /account/login.jsp (AdminAuthorizationFilter)");
    }

    @Test(groups = "regression")
    public void testAccessDeniedForNonAdmin() {
        loginAsNonAdmin();
        driver.get(BASE_URL + "/admin/games/new");

        // Đây là forward (không redirect) nên URL KHÔNG đổi - phải assert theo
        // nội dung trang access-denied.jsp, không assert theo URL.
        assertTrue(driver.getCurrentUrl().contains("/admin/games/new"),
                "Forward giữ nguyên URL /admin/games/new, không redirect");
        assertTrue(driver.getPageSource().contains("Bạn không có quyền truy cập trang này."),
                "Phải hiển thị trang access-denied với đúng nội dung");
    }
}
