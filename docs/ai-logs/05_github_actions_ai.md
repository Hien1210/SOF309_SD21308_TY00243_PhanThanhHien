# Nhật ký AI: Dùng AI viết & debug workflow CI/CD (Y5)

## 1. Ngữ cảnh & Mục tiêu
Sau khi bộ Selenium/TestNG (Y4-P1/P2) đã chạy ổn 14/14 ở máy local, Tuần 5 yêu cầu phải đưa được bộ test này chạy **thật** trên GitHub Actions - không chỉ chạy 30 unit test JUnit như trước, mà phải có job riêng tự dựng cả SQL Server thật, deploy GameNest thật vào Tomcat thật, rồi chạy Chrome headless để test nhóm `smoke`. Toàn bộ phần thiết kế workflow, lẫn phần debug khi chạy thật bị lỗi, đều làm việc trực tiếp với AI: mỗi lần CI fail, copy log lỗi thật từ GitHub Actions gửi cho AI phân tích trước khi sửa.

---

## Sự cố 1: Thiết kế hạ tầng CI cho Selenium (hỏi AI từ đầu)

**Prompt:** Yêu cầu AI thiết kế thêm 1 job mới `selenium-smoke` trong `.github/workflows/test.yml` và 1 profile `ci-selenium` trong `pom.xml`, sao cho Selenium chạy được thật trên GitHub Actions (có SQL Server thật, có web GameNest thật đang chạy), nhưng tuyệt đối không ảnh hưởng tới job `test` (unit test) đang chạy ổn sẵn.

**Kết quả AI sinh ra:**
- Dùng `services:` của GitHub Actions để chạy 1 container SQL Server thật (`mcr.microsoft.com/mssql/server:2022-latest`).
- Cài thêm `sqlcmd` (không có sẵn trên runner Ubuntu), chạy đủ các file migration trong `db/`, rồi seed 3 tài khoản test (`qa_admin`, `qa_test`, `qa_banned`) bằng file SQL riêng chỉ dùng cho CI.
- Dùng `cargo-maven3-plugin` để tự đóng gói và deploy file `.war` vào 1 Tomcat thật, bật lên ngay trong lúc build.

**Chỉnh sửa của sinh viên & lý do sửa:**
- AI ban đầu để context deploy là `"ROOT"` - phải đổi thành `"/"` vì gặp đúng bug đã biết của Cargo (CARGO-1563) khi deploy lại ở context `ROOT`, trong khi code test lại hardcode URL không có path riêng (`http://localhost:8080/login`), nên bắt buộc phải deploy ở context gốc.

---

## Sự cố 2: CI báo "Thành công" (BUILD SUCCESS) dù test thật đang Fail

**Prompt (log lỗi gửi AI):**
```
[ERROR] Tests run: 4, Failures: 4, Errors: 0, Skipped: 0
...
[INFO] BUILD SUCCESS
```

**Kết quả AI phân tích:** Thuộc tính `testFailureIgnore=true` (vốn chỉ nên dùng để Maven không dừng giữa đường, cho `cargo:stop` có cơ hội tắt Tomcat dù test fail) bị đặt ở cấp dùng chung cho 2 bước chạy test liên tiếp, nên cả 2 bước đều "im lặng" bỏ qua lỗi test - không còn bước nào thật sự quyết định build fail khi có lỗi.

**Sửa:** Bỏ `testFailureIgnore` ra khỏi cấu hình dùng chung; thêm 1 bước riêng trong `test.yml` tự đọc file báo cáo kết quả test (`target/smoke-reports/*.txt`), nếu phát hiện có `Failures` hoặc `Errors` thì tự `exit 1` để job báo đỏ đúng với thực tế.

---

## Sự cố 3: `driver` luôn bị `null` (`NullPointerException`) - nguyên nhân thật #1

**Prompt (log lỗi gửi AI):**
```
java.lang.NullPointerException: Cannot invoke "org.openqa.selenium.WebDriver.get(String)" because "this.driver" is null
	at com.poly.sof309.ui.tests.LoginDataDrivenTest.testLoginDataDriven(LoginDataDrivenTest.java:52)
```
(Toàn bộ 4 test đều fail y hệt, chỉ trong chưa tới 1 giây - quá nhanh để thật sự thử mở Chrome.)

**Kết quả AI phân tích (sau nhiều vòng loại trừ giả thuyết sai - đổi `maven-failsafe-plugin` sang Surefire, thêm log chẩn đoán xác nhận annotation/version TestNG đều đúng):** Đọc kỹ thứ tự các bước trong log build, phát hiện Maven tự tạo ra 1 lượt chạy test "ẩn" ở bước `test` (do `pom.xml` gốc không khai báo rõ "chạy ở bước nào" cho plugin test) - lượt ẩn này chạy **trước khi** Tomcat kịp bật ở bước sau. Vì lượt ẩn và lượt chạy thật (cố tình đặt sau khi Tomcat bật) dùng chung 1 cấu hình, Maven tự nhận ra trùng và in dòng `Skipping execution of surefire because it has already been run for this configuration` - bỏ qua hẳn lượt chạy thật, chỉ chạy lượt ẩn (lúc đó web chưa bật, nhưng dù web có bật hay chưa thì `setUp()` tạo trình duyệt cũng không hề được gọi ở lượt này).

**Sửa:** Khai báo thêm 1 execution tắt hẳn lượt chạy ẩn đó (`<phase>none</phase>`), chỉ giữ đúng 1 lượt chạy thật, đúng lúc Tomcat đã bật.

---

## Sự cố 4: `driver` vẫn `null` sau khi đã sửa lỗi #1 - nguyên nhân thật #2

**Prompt:** Sau khi sửa lỗi #1, log lỗi vẫn y hệt - đưa tiếp log mới cho AI, kèm yêu cầu tìm cách chẩn đoán triệt để hơn.

**Kết quả AI phân tích:** Đề xuất và thực hiện 1 thử nghiệm tách biến: gọi thẳng `org.testng.TestNG` bằng `java`, **bỏ qua hoàn toàn** Maven/Surefire. Kết quả:
- Chạy với file cấu hình suite đang lọc nhóm "smoke" → vẫn lỗi `driver is null` y hệt.
- Chạy **không dùng file suite, không lọc nhóm** (`-testclass`, TestNG mặc định thuần) → **PASS 10/10**, mọi thứ (TestNG, Chrome, Tomcat, SQL Server) đều hoạt động đúng.

→ Xác nhận chắc chắn: TestNG (bản 7.10.2), khi suite có lọc theo nhóm (`<groups><run><include name="smoke"/></run></groups>`), **vẫn loại bỏ** luôn các method `@BeforeMethod`/`@AfterMethod` nào không khai báo rõ thuộc nhóm nào - trái với những gì tài liệu TestNG mô tả.

**Sửa:** Khai báo tường minh `groups = {"smoke", "regression"}` ngay trên `@BeforeMethod`/`@AfterMethod` (`setUp()`/`tearDown()`) của `LoginDataDrivenTest` và `GameCrudTest`, đảm bảo luôn được tính vào bất kỳ nhóm nào đang được lọc chạy.

---

## Kết quả cuối cùng
Sau khi sửa đúng cả 2 nguyên nhân: CI chạy Selenium thật trên GitHub Actions **xanh 100%** - `Tests run: 4, Failures: 0, Errors: 0`, mất ~23-25 giây (thời gian thật của Chrome headless đăng nhập + kiểm tra trang admin, không phải báo xanh giả). Đã xác nhận trên cả nhánh làm việc (`Thanhhien`) và `main` sau khi merge.
