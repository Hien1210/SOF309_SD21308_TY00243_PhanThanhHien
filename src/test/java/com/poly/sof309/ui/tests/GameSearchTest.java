package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.GamePage;
import com.poly.sof309.ui.pages.GameSearchPage;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.support.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

/**
 * =========================================================================
 * [Y4-P2] Selenium thật cho tính năng Tìm kiếm game công khai (/games,
 * GamesServlet.java - không cần đăng nhập, chỉ hiển thị game ACTIVE).
 *
 * Ứng với TC_GAME_13/14 (mới thêm) trong docs/TEST_CASES.md - lấp đúng
 * khoảng trống "CRUD + Tìm kiếm" mà repo đề mẫu của giảng viên yêu cầu
 * (GameCrudTest trước đó chỉ test CRUD ở trang Admin, chưa test Tìm kiếm
 * ở trang công khai).
 *
 * DB không có sẵn game nào (bảng Games khởi tạo rỗng), nên mỗi test tự
 * tạo 1 game mới (qua Admin, tái dùng GamePage) rồi mới tìm kiếm đúng tên
 * đó - không phụ thuộc dữ liệu có sẵn trong DB, đảm bảo test ổn định dù
 * chạy ở máy nào, lúc nào.
 * =========================================================================
 */
public class GameSearchTest {
    private WebDriver driver;
    private LoginPage loginPage;
    private GamePage gamePage;
    private GameSearchPage searchPage;

    private static final String BASE_URL = "http://localhost:8080";
    private static final String ADMIN_USERNAME = "qa_admin";
    private static final String ADMIN_PASSWORD = "QaAdmin@2026!";

    @BeforeMethod(groups = {"smoke", "regression"})
    public void setUp() {
        driver = DriverFactory.createChromeDriver();
        loginPage = new LoginPage(driver);
        gamePage = new GamePage(driver);
        searchPage = new GameSearchPage(driver);
    }

    @AfterMethod(groups = {"smoke", "regression"})
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    private String createGameAsAdmin(String name) {
        driver.get(BASE_URL + "/login");
        loginPage.login(ADMIN_USERNAME, ADMIN_PASSWORD);

        driver.get(BASE_URL + "/admin/games");
        gamePage.openNewGameForm();
        gamePage.fillGameForm(name, "Mô tả test tìm kiếm", null, "2024-01-01");
        gamePage.submitForm();
        gamePage.findGameRow(name); // cho phep redirect/forward on xong hoan toan truoc khi roi trang admin
        return name;
    }

    @Test(groups = "regression", description = "TC_GAME_13: Tim kiem dung ten game da tao -> hien thi trong ket qua")
    public void searchExistingGame_showsInResults() {
        String gameName = "Search QA " + System.currentTimeMillis();
        createGameAsAdmin(gameName);

        driver.get(BASE_URL + "/games");
        searchPage.search(gameName);

        assertTrue(searchPage.isGameInResults(gameName),
                "Phải tìm thấy đúng game vừa tạo (\"" + gameName + "\") trong kết quả tìm kiếm");
    }

    @Test(groups = "regression", description = "TC_GAME_14: Tim kiem tu khoa khong ton tai -> hien thi 'Khong tim thay'")
    public void searchNonExistentGame_showsEmptyMessage() {
        driver.get(BASE_URL + "/games");
        searchPage.search("Khong_Ton_Tai_" + System.currentTimeMillis());

        assertTrue(searchPage.isEmptyMessageShown(),
                "Phải hiển thị thông báo \"Không tìm thấy game nào.\" khi không có kết quả");
    }
}
