 # Nhật ký AI: Debug stack trace trong lúc chạy Selenium/TestNG thật (Y5/Y6)

## 1. Ngữ cảnh & Mục tiêu
Sau khi code Selenium/TestNG (Y4-P1/P2) chạy lần đầu trên máy local, liên tiếp gặp nhiều lỗi thật khi thực thi `mvn test -Pselenium-ui`. Mỗi lần fail, copy nguyên log lỗi (hoặc ảnh chụp màn hình do `ScreenshotListener` tự sinh) gửi cho AI phân tích nguyên nhân trước khi sửa, thay vì đoán mò.

---

## Sự cố 1: Maven `BUILD FAILURE` khi tải dependency

**Prompt (log lỗi gửi AI):**
```
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-surefire-plugin:3.2.5:test
[ERROR]     Could not transfer artifact org.apache.maven.surefire:surefire-grouper:jar:3...
```

**Kết quả AI phân tích:** Kiểm tra thư mục cache `~/.m2/repository/org/apache/maven/surefire/surefire-grouper/3.2.5/` thấy có file `.jar.lastUpdated` nhưng **không có** file `.jar` thật — dấu hiệu lần tải trước bị đứt giữa chừng, Maven ghi nhớ "đã thử và lỗi" nên các lần sau không tải lại nữa. Dùng `curl` kiểm tra lại thấy Maven Central vẫn tải được file này bình thường (HTTP 200) → kết luận đây là cache cục bộ bị hỏng, không phải lỗi mạng hay lỗi code.

**Sửa:** Xóa thư mục cache hỏng (`surefire-grouper/3.2.5/`), chạy lại để Maven tải mới hoàn chỉnh.

---

## Sự cố 2: `TimeoutException` chờ điều kiện sau khi đăng nhập

**Prompt (log lỗi gửi AI):**
```
org.openqa.selenium.TimeoutException:
Expected condition failed: waiting for at least one condition to be valid:
1. condition not to be valid: url to contain "/login". Current url: "http://localhost:8080/login"
2. visibility of element found by By.cssSelector: .alert-error span:not(.alert-icon), but...
NoSuchElementException: Unable to locate element...
(tried for 10 seconds with 500 milliseconds interval)
```

**Kết quả AI phân tích:** Đây là lần đăng nhập **đầu tiên** trong cả suite, ngay sau khi Tomcat vừa khởi động — request đầu tiên tới app thường chậm hơn bình thường vì JSP phải biên dịch lần đầu và pool kết nối SQL Server mới khởi tạo. 10 giây không đủ cho đúng lần đầu tiên này, trong khi 13 test còn lại (chạy sau, server đã "ấm") đều nhanh và pass.

**Sửa:** Tăng thời gian chờ (`WebDriverWait`) trong `LoginPage` từ 10 giây lên 20 giây.

---

## Sự cố 3: `JavascriptException` / `NoSuchElementException` khi thao tác form

**Prompt (log lỗi gửi AI):**
```
org.openqa.selenium.JavascriptException:
javascript error: Cannot read properties of null (reading 'removeAttribute')
Command: [... executeScript {script=document.getElementById('name').removeAttribute('required');}]
```
```
org.openqa.selenium.NoSuchElementException:
no such element: Unable to locate element: {"method":"css selector","selector":"#name"}
```

**Kết quả AI phân tích:** Cả 2 lỗi đều do `#name` không tồn tại trên trang lúc đó — nghĩa là trình duyệt **không thực sự đang ở trang** `/admin/games/new` như code giả định, mà bị `AdminAuthorizationFilter` đá về trang đăng nhập (vì phiên đăng nhập Admin chưa kịp thiết lập xong trước khi test điều hướng tiếp). Cùng gốc với Sự cố 2: thiếu bước đợi sau khi đăng nhập.

**Sửa:** Thêm `waitForLoginOutcome()` vào `LoginPage.login()` — đợi tới khi URL rời khỏi `/login` **hoặc** thông báo lỗi hiện ra, trước khi coi như đăng nhập đã xong. Vì `loginAsAdmin()`/`loginAsNonAdmin()` trong `GameCrudTest` đều gọi qua `login()`, sửa 1 chỗ này khắc phục luôn cả 2 lỗi.

---

## Sự cố 4: Ảnh chụp lỗi cho thấy `ERR_CONNECTION_REFUSED`

**Prompt:** Mở trực tiếp 1 ảnh `.png` do `ScreenshotListener` tự sinh trong `screenshots/` lúc test fail để xem thử trang đang hiển thị gì lúc đó.

**Kết quả AI phân tích (từ nội dung ảnh):** Ảnh cho thấy rõ trang lỗi của Chrome **"This site can't be reached — localhost refused to connect. ERR_CONNECTION_REFUSED"**. Nhiều test đầu tiên trong suite fail gần như cùng lúc (trong vòng ~22 giây) với kích thước ảnh giống hệt nhau — xác nhận lúc đó GameNest **chưa kịp chạy xong** ở `localhost:8080`, không phải bug code.

**Sửa (về quy trình, không phải code):** Yêu cầu đợi dòng log `Server startup in [...] milliseconds` từ SmartTomcat xuất hiện hẳn trước khi bấm chạy Maven test.

---

## Sự cố 5: Cấu hình `pom.xml` khiến 2 provider test (JUnit + TestNG) chạy lẫn lộn

**Prompt (log lỗi gửi AI):** Kết quả build cho thấy `TEST-com.poly.sof309.ui.tests.LoginTest.xml` (một file JUnit, không thuộc `testng.xml`) vẫn được sinh ra và báo fail trong cùng lần chạy `mvn test -Pselenium-ui`.

**Kết quả AI phân tích:** `<dependencies>` của `maven-surefire-plugin` là danh sách có cấu trúc riêng của Maven (không phải XML tự do như `<configuration>`), nên thuộc tính `combine.self="override"` **không có tác dụng** ở đây — 2 provider (`surefire-junit-platform` của build mặc định và `surefire-testng` của profile) luôn bị cộng dồn thay vì ghi đè, khiến cả 2 cùng chạy.

**Sửa:** Thay vì cố ghi đè provider, chặn hẳn việc quét class ở nhánh JUnit bằng `<exclude>**/*.java</exclude>` trong profile `selenium-ui` — provider TestNG vẫn chạy bình thường vì đã có `suiteXmlFiles` chỉ định sẵn class, không phụ thuộc kết quả quét này.
