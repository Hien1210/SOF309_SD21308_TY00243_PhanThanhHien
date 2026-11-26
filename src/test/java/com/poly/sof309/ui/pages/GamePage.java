package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4-P1] PAGE OBJECT MODEL (POM) CHO CRUD GAME (QUYỀN ADMIN)
 * Tương đương "ProductPage.java" trong đề bài gốc, đổi tên theo domain
 * Game của GameNest. Gộp cả màn danh sách (/admin/games) và màn
 * tạo/sửa (/admin/games/new, /admin/games/edit?id=...) vì chúng dùng
 * chung 1 form.jsp.
 * =========================================================================
 */
public class GamePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // --- /admin/games (danh sách) ---
    private final By linkAddNewGame = By.cssSelector("a.admin-btn");
    private final By gameTable = By.cssSelector("table.admin-table");

    // --- /admin/games/new và /admin/games/edit?id=... (form chung) ---
    private final By txtName = By.id("name");
    private final By txtDescription = By.id("description");
    private final By txtCoverImageUrl = By.id("coverImageUrl");
    private final By dateReleaseDate = By.id("releaseDate");
    private final By selectStatus = By.id("status"); // chỉ có khi tạo mới
    private final By btnFormSubmit = By.cssSelector("button.admin-btn");
    private final By lblFormError = By.cssSelector("p[style*='error-color']");

    public GamePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openNewGameForm() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(linkAddNewGame)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(txtName));
    }

    public void fillGameForm(String name, String description, String coverImageUrl, String releaseDateIso) {
        driver.findElement(txtName).clear();
        driver.findElement(txtName).sendKeys(name);
        if (description != null) {
            driver.findElement(txtDescription).clear();
            driver.findElement(txtDescription).sendKeys(description);
        }
        if (coverImageUrl != null) {
            driver.findElement(txtCoverImageUrl).clear();
            driver.findElement(txtCoverImageUrl).sendKeys(coverImageUrl);
        }
        if (releaseDateIso != null) {
            setReleaseDate(releaseDateIso);
        }
    }

    /**
     * Input #name có maxlength="150" ở HTML - sendKeys() bình thường sẽ bị
     * trình duyệt tự chặn, không gõ được quá 150 ký tự, nên không thể dùng
     * cách gõ thường để test boundary 151 ký tự (TC_GAME_04). Set value trực
     * tiếp qua JS để bỏ qua giới hạn HTML và thực sự kiểm tra validation
     * phía server (GameService).
     */
    public void forceSetName(String name) {
        ((JavascriptExecutor) driver).executeScript(
                "document.getElementById('name').value = arguments[0];", name);
    }

    /**
     * Input #name có thuộc tính HTML required="" - nếu submit với tên trống,
     * trình duyệt tự chặn ngay từ client (hiện bong bóng cảnh báo), request
     * không bao giờ gửi tới server nên không thể kiểm tra validation phía
     * server (TC_GAME_02). Gỡ bỏ required qua JS để request thực sự đi tới
     * server, giống lý do dùng forceSetName() cho trường hợp maxlength.
     */
    public void removeNameRequiredAttribute() {
        ((JavascriptExecutor) driver).executeScript(
                "document.getElementById('name').removeAttribute('required');");
    }

    private void setReleaseDate(String isoDate) {
        // input type="date" rất dễ gãy nếu sendKeys từng phần (phụ thuộc bàn phím/locale),
        // nên set trực tiếp value qua JavaScript cho ổn định.
        ((JavascriptExecutor) driver).executeScript(
                "document.getElementById('releaseDate').value = arguments[0];", isoDate);
    }

    public void submitForm() {
        driver.findElement(btnFormSubmit).click();
    }

    public String getFormError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblFormError)).getText();
    }

    public boolean isGameTableVisible() {
        return !driver.findElements(gameTable).isEmpty();
    }

    private By rowByName(String name) {
        return By.xpath("//table[contains(@class,'admin-table')]//tr[td[2][normalize-space()='" + name + "']]");
    }

    public boolean isGameInList(String name) {
        return !driver.findElements(rowByName(name)).isEmpty();
    }

    public WebElement findGameRow(String name) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowByName(name)));
    }

    public String getRowStatusLabel(String name) {
        WebElement row = findGameRow(name);
        return row.findElement(By.xpath("./td[3]")).getText();
    }

    public void clickEditFor(String name) {
        WebElement row = findGameRow(name);
        row.findElement(By.cssSelector("a.btn-edit")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(txtName));
    }

    public void clickStatusToggleFor(String name) {
        WebElement row = findGameRow(name);
        // Tùy trạng thái hiện tại, nút đang hiển thị là "Tạm ẩn" (btn-danger)
        // hoặc "Kích hoạt" (btn-success) - tự tìm nút nào đang có, không giả định trước.
        var dangerButtons = row.findElements(By.cssSelector("button.btn-danger"));
        if (!dangerButtons.isEmpty()) {
            dangerButtons.get(0).click();
        } else {
            row.findElement(By.cssSelector("button.btn-success")).click();
        }
    }
}
