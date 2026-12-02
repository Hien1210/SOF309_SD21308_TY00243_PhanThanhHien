# Báo cáo tổng hợp: JUnit / Selenium / TestNG trong dự án SOF309 - GameNest

> Báo cáo theo đúng khung bảng thầy giáo yêu cầu (Testcase / Các class đã code / Kết quả), tách theo 3 công nghệ tương ứng đúng 3 giai đoạn đã làm: **JUnit = Y3**, **Selenium = Y4 - Phần 1**, **TestNG = Y4 - Phần 2**.

## Bảng tổng hợp

| | **JUnit** (Y3) | **Selenium** (Y4 - Phần 1) | **TestNG** (Y4 - Phần 2) |
|---|---|---|---|
| **Testcase** | 28 test case: `TC_REG_01→08`, `TC_AUTH_01→07`, `TC_GAME_01→10` - kiểm thử tầng Service, dùng Mockito giả lập DAO | 1 test case cơ bản (`TC_AUTH_01` ở mức UI) - đăng nhập qua trình duyệt thật | Các test case thể hiện kỹ thuật nâng cao: `@DataProvider` (`TC_AUTH_04`/`07`), `dependsOnMethods` (`TC_GAME_01→07→09→10`), `groups` smoke/regression (`TC_GAME_12`, `TC_REG_09`) |
| **Các class đã code** | `LoginServiceTest.java`<br>`RegisterServiceTest.java`<br>`GameServiceTest.java` | `LoginPage.java`<br>`RegisterPage.java`<br>`GamePage.java` (Page Object Model)<br>`DriverFactory.java`<br>`LoginTest.java` | `LoginDataDrivenTest.java`<br>`GameCrudTest.java`<br>`RegisterOtpTest.java`<br>`ScreenshotListener.java`<br>`testng.xml` / `testng-ci-smoke.xml` |
| **Kết quả** | **28/28 Pass** - chạy bằng `mvn test`, xanh ổn định trên CI (job `test`) | **Pass** ở local (`LoginTest.java`, Selenium cơ bản qua JUnit) | **14/14 Pass** ở local (toàn bộ suite); **4/4 Pass thật** trên CI (job `selenium-smoke`, ~23-25 giây) |

---

## Giải thích chi tiết từng cột

### Cột JUnit (Y3) - Unit Test tầng Backend/Service
Kiểm thử **logic nghiệp vụ thuần Java**, không mở trình duyệt, không cần web đang chạy. Dùng **Mockito** giả lập tầng DAO để cô lập hoàn toàn khỏi database thật - mỗi test độc lập, chạy nhanh, ổn định.

- `LoginServiceTest.java` - 7 test case (TC_AUTH_01→07): đăng nhập hợp lệ, sai password, tài khoản không tồn tại, tài khoản bị khóa...
- `RegisterServiceTest.java` - 9 test case (TC_REG_01→08, có 1 case biên `01b`): validate username/email/password, trùng tài khoản...
- `GameServiceTest.java` - 12 test case (TC_GAME_01→10, có 2 case biên `04`, `10b`): CRUD game, validate tên/ngày phát hành...

### Cột Selenium (Y4 - Phần 1) - Page Object Model cơ bản
Xây dựng khung tự động hóa giao diện theo chuẩn **Page Object Model (POM)**: tách riêng phần "định vị phần tử trên trang" (Locator) khỏi phần "test case", giúp code dễ bảo trì khi giao diện đổi.

- `LoginPage.java` / `RegisterPage.java` / `GamePage.java` - mỗi class đại diện 1 trang web, chứa `By` locator + hành động (click, nhập liệu).
- `DriverFactory.java` - tạo và quản lý `ChromeDriver` dùng chung, tự chuyển headless khi chạy trên CI.
- `LoginTest.java` - bài test Selenium đầu tiên (JUnit cơ bản, chưa dùng TestNG): mở Chrome thật, đăng nhập, kiểm tra URL sau khi đăng nhập.

### Cột TestNG (Y4 - Phần 2) - Kỹ thuật kiểm thử nâng cao
**Lưu ý quan trọng:** TestNG **không thay thế** Selenium - TestNG là **framework điều phối** (quyết định test nào chạy, thứ tự gì, bao nhiêu lần), còn **Selenium vẫn là thứ thực sự mở trình duyệt** bên trong các test này. Cột này tách riêng vì thể hiện kỹ thuật **nâng cao hơn** so với cột Selenium cơ bản.

- `LoginDataDrivenTest.java` - dùng `@DataProvider` chạy lại 1 kịch bản đăng nhập với 3 bộ dữ liệu khác nhau (đúng / sai password / bị khóa) chỉ bằng 1 đoạn code.
- `GameCrudTest.java` - dùng `groups` (`smoke`/`regression`) và `dependsOnMethods` để ràng buộc đúng thứ tự Thêm → Sửa → Vô hiệu hóa → Kích hoạt lại game.
- `RegisterOtpTest.java` - kiểm thử luồng đăng ký + xác thực OTP qua email thật.
- `ScreenshotListener.java` - tự động chụp ảnh màn hình mỗi khi 1 test fail (triển khai `ITestListener`).
- `testng.xml` (chạy đầy đủ ở local) / `testng-ci-smoke.xml` (chỉ chạy nhóm `smoke` trên CI).

---

## Ghi chú tổng kết

Tổng cộng: **28 test case JUnit** (tầng Backend) + **14 test case Selenium/TestNG** (tầng UI, gồm cả cơ bản lẫn nâng cao) = **42 test case tự động hóa**, cộng với hạ tầng **CI/CD GitHub Actions** (Y5) tự động chạy lại toàn bộ mỗi lần push code - không có test nào chỉ "khai trên giấy" mà không chạy thật.
