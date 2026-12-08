# Nhật ký & tiến độ môn SOF309 - Kiểm thử nâng cao cùng AI

> Cập nhật lần cuối: 09/12/2026
> Ghi theo đúng lộ trình 6 tuần trong `docs/HUONG_DAN_CHI_TIET_6_TUAN.md`.

## Tóm tắt nhanh: đang ở đâu rồi?

| Tuần | Nội dung (Y mấy) | Tình trạng |
|---|---|---|
| Tuần 1 | Y1 (khởi tạo repo, tích hợp web GameNest) + Y2 (thiết kế Test Plan/Test Case bằng AI) | ✅ Xong |
| Tuần 2 | Y3 (Unit Test Controller với JUnit 5 + Mockito) | ✅ Xong |
| Tuần 3 | Y4 - Phần 1 (Selenium Page Object Model cơ bản) | ✅ Xong |
| Tuần 4 | Y4 - Phần 2 (TestNG nâng cao: groups, @DataProvider, dependsOnMethods, chụp ảnh lỗi) | ✅ Xong |
| Tuần 5 | Y5 (CI/CD GitHub Actions chạy thật) + Y6 (ghi nhật ký debug AI) | ✅ Xong |
| Tuần 6 | Y6 (AI Code Review, soạn slide, đóng gói nộp bài) | ✅ Xong **AI Code Review**; còn soạn slide + đóng gói |
| Bổ sung | Sau khi xem "đề mẫu" của giảng viên: tầng TestNG-Servlet-mock + 2 Selenium còn thiếu (đăng ký thành công, tìm kiếm game) | ✅ Xong |
| Tuần 7 | Bảo vệ assignment | ⏳ Chưa tới |

**Nói ngắn gọn:** đã làm xong **toàn bộ phần code, hạ tầng kiểm thử và hồ sơ Y1-Y6**, và sau khi giảng viên gửi 1 repo "đề mẫu" để đối chiếu, đã **lấp xong 2 trong 3 khoảng trống phát hiện được** so với đề mẫu đó (xem mục "Bổ sung sau khi đối chiếu đề mẫu" bên dưới). Việc còn lại: 1 việc nhỏ hoãn lại (upload báo cáo TestNG HTML lên CI Artifacts) + soạn slide thuyết trình + đóng gói file nộp bài.

---

## Chi tiết từng phần đã làm

### Y1 - Web GameNest + tích hợp repo
Dự án GameNest (web bán/quản lý game bằng Jakarta Servlet + JSP + SQL Server) đã có sẵn trong repo, đóng gói thành file `.war` bằng Maven.

### Y2 - Test Plan & Test Case
- `docs/TEST_PLAN.md`: kế hoạch kiểm thử tổng thể.
- `docs/TEST_CASES.md`: bảng test case chi tiết (ví dụ TC_AUTH_01, TC_GAME_01...), có cập nhật thêm các case riêng cho Selenium khi làm Y4.

### Y3 - Unit Test với JUnit 5 + Mockito
Viết test cho tầng Service bằng JUnit 5, dùng **Mockito** để giả lập (mock) tầng DAO - không cần kết nối DB thật khi test logic:
- `GameServiceTest.java`
- `LoginServiceTest.java`
- `RegisterServiceTest.java`
- ~~`SampleControllerTest.java`~~ (file mẫu/template gốc - đã xóa ở bước AI Code Review Y6 vì trùng mã test case với `LoginServiceTest.java`, xem phần Y6 bên dưới)

### Y4 - Phần 1: Selenium Page Object Model (POM)
Xây dựng các class "Page Object" đại diện cho từng trang web, giúp code test không bị lặp lại và dễ sửa khi UI thay đổi:
- `LoginPage.java`, `RegisterPage.java`, `GamePage.java`
- `DriverFactory.java`: tạo và quản lý ChromeDriver dùng chung (tự chuyển sang chế độ headless khi chạy trên CI)

### Y4 - Phần 2: TestNG nâng cao
- `LoginDataDrivenTest.java`: dùng `@DataProvider` để chạy lại 1 kịch bản đăng nhập với nhiều bộ tài khoản khác nhau (đúng/sai password/bị khóa) chỉ bằng 1 đoạn code.
- `GameCrudTest.java`: dùng `groups` (smoke/regression) và `dependsOnMethods` để ràng buộc thứ tự Thêm → Sửa → Vô hiệu hóa → Kích hoạt lại game.
- `RegisterOtpTest.java`: kiểm thử luồng đăng ký + xác thực OTP qua email thật.
- `ScreenshotListener.java`: tự động chụp ảnh màn hình mỗi khi 1 test fail, lưu vào `screenshots/`.
- Kết quả: **14/14 test Selenium pass ở máy local.**

### Y5 - CI/CD với GitHub Actions (chạy test tự động)
Đây là phần tốn nhiều công sức debug nhất. Có 2 lớp:
1. **Job `test` (unit test):** mỗi lần push code lên GitHub, tự động chạy `mvn clean test` (30 unit test JUnit) - đã xanh ổn định từ đầu.
2. **Job `selenium-smoke` (Selenium thật trên CI):** dựng hẳn 1 môi trường "giả lập máy thật" ngay trên GitHub:
   - Chạy 1 SQL Server thật trong container.
   - Tự tạo database + chạy đủ các file migration + tạo tài khoản test (`qa_admin`, `qa_test`, `qa_banned`).
   - Tự deploy file `.war` vào 1 Tomcat thật (qua plugin Cargo).
   - Chạy Chrome ở chế độ headless (không hiện giao diện) để test nhóm `smoke` (đăng nhập + xem danh sách game).

   Trong lúc làm phần này gặp 2 lỗi khó (`driver` luôn bị `null`), đã debug nhiều vòng và tìm ra:
   - **Lỗi 1:** Maven tự tạo 1 "lượt chạy test ẩn" chạy *trước khi* Tomcat kịp khởi động, khiến lượt chạy thật (sau khi Tomcat đã lên) bị bỏ qua. → Đã tắt lượt chạy ẩn đó.
   - **Lỗi 2:** TestNG, khi lọc test theo nhóm (`smoke`) ngay trong file cấu hình XML, vô tình bỏ luôn bước "chuẩn bị" (`@BeforeMethod` - nơi tạo trình duyệt Chrome) nếu bước đó không được khai báo rõ thuộc nhóm nào. → Đã khai báo rõ nhóm cho bước chuẩn bị đó.
   - Sau khi sửa cả 2 lỗi: **CI chạy xanh thật 100%** trên cả nhánh làm việc và nhánh `main` (test thật trong ~23-25 giây, không phải báo xanh giả).

### Y6 - Nhật ký làm việc với AI (debug log) + AI Code Review
Thư mục `docs/ai-logs/` đã **đủ 6/6 file** theo đúng yêu cầu:
- `01_test_design_ai.md` - nhật ký làm Test Plan/Test Case (Y2)
- `02_junit_script_ai.md` - nhật ký viết JUnit (Y3)
- `03_selenium_pom_ai.md` - nhật ký làm Selenium POM (Y4)
- `04_debug_logs_ai.md` - nhật ký debug lỗi Selenium ở local
- `05_github_actions_ai.md` - nhật ký debug CI/CD (2 nguyên nhân gốc của lỗi `driver=null`)
- `06_code_review_ai.md` - nhật ký nhờ AI review toàn bộ 13 file code test

**Kết quả AI Code Review (Bước 6.1):** gửi toàn bộ code kiểm thử cho AI review theo 3 hướng (selector, code thừa, cấu trúc). Đã áp dụng 2 điểm:
- Xóa `SampleControllerTest.java` (file mẫu cũ, trùng mã TC_AUTH_01/02 với case thật).
- Thêm `groups = {"smoke", "regression"}` cho `setUp()`/`tearDown()` của `RegisterOtpTest.java` - nhất quán với 2 class đã sửa ở bug CI, phòng trước bug tương tự nếu chạy `-Dgroups=regression` ở local.
- **Không xóa `LoginTest.java`** dù AI đề xuất ban đầu - vì đây là deliverable đích danh bắt buộc của Tuần 3 (đã nộp từ 22/11), không phải code thừa thật.
- Đã xác nhận CI vẫn xanh 100% sau khi sửa, merge lên `main`.

### Bổ sung sau khi đối chiếu đề mẫu của giảng viên (09/12/2026)

Giảng viên gửi 1 repo "đề mẫu" (`SOF309ProjectTestDemo`) để tham khảo. Đối chiếu kỹ mới phát hiện: **"TestNG" theo đúng ý giảng viên là 1 tầng kiểm thử riêng biệt, hoàn toàn khác với Selenium** - test thẳng vào class Servlet (gọi `doPost()`/`doGet()` bằng tay, giả lập `HttpServletRequest`/`HttpServletResponse`), **không mở trình duyệt**. Trước đó dự án chỉ dùng TestNG như công cụ điều phối Selenium (đúng ra thuộc về cột "Selenium"), nên đây là khoảng trống thật, không phải hiểu sai - phải làm bổ sung trước khi bảo vệ.

Đối chiếu xong, tìm ra 3 việc cần làm, đã làm xong 2/3:

**1. Tầng TestNG-Servlet-mock (đã xong)** - viết mới hoàn toàn, không đụng tới `src/main/` (code DEV):
- `ServletTestSupport.java`: helper dùng kỹ thuật **reflection** để (a) gán thẳng mock Mockito vào field `private final` của servlet (vì servlet GameNest không có "khe hở" như constructor nhận Service từ bên ngoài để test, khác đề mẫu của giảng viên) và (b) gọi được method `protected doPost()/doGet()` từ khác package.
- `LoginServletTest.java` (6 case), `RegisterServletTest.java` (3 case), `AdminGameCreateServletTest.java` (3 case) → tổng **12 test case mới** (TC_TN_01-12), test đúng cả nhánh lỗi (sai mật khẩu, trùng tên, ngày phát hành sai định dạng...).
- Thêm profile Maven riêng `servlet-testng` (chạy bằng `mvn test -Pservlet-testng`, không ảnh hưởng tới `mvn test` mặc định - đã xác nhận 28/28 JUnit vẫn pass y hệt).
- Đã verify qua CI thật (log: `Tests run: 12, Failures: 0`), merge lên `main`.

**2. Selenium test đăng ký thành công (đã xong)** - trước đó `RegisterOtpTest.java` chỉ test nhánh lỗi (nhập sai OTP), chưa có test nhánh đúng (TC_REG_01 ở mức UI). Thêm 1 test mới: đăng ký với dữ liệu hợp lệ → xác nhận chuyển đúng sang màn hình xác thực OTP. (Rào cản đã biết: không đọc được OTP thật từ email, nên dừng ở bước xác nhận chuyển màn hình, không test tiếp bước nhập mã OTP thật - đã ghi rõ giới hạn này trong Javadoc của file.)

**3. Selenium test tìm kiếm game công khai (đã xong)** - trang `/games` (không cần đăng nhập) trước đó chưa có test nào. Thêm `GameSearchPage.java` (Page Object mới) + `GameSearchTest.java` với 2 case: tìm đúng tên game vừa tạo (TC_GAME_13) và tìm từ khóa không tồn tại → hiện "Không tìm thấy game nào." (TC_GAME_14). Cả 2 đều tự tạo dữ liệu riêng (tên gắn timestamp), không phụ thuộc DB có sẵn.

**Việc 3 (hoãn lại, chưa làm):** Upload báo cáo HTML gốc của TestNG (`test-output/`) lên GitHub Actions Artifacts trong `test.yml`, theo đúng yêu cầu của README đề mẫu. Ưu tiên thấp nhất trong 3 việc, để làm sau.

---

## Việc còn lại (chưa làm)

1. "Việc 3" ở trên: upload TestNG HTML report lên CI Artifacts.
2. Soạn slide thuyết trình (10-12 slide) theo đúng cấu trúc đề bài (Bước 6.3).
3. Đóng gói file nộp bài (`<MSSV>_<HoTen>_SOF309_Assignment.zip`) (Bước 6.4).
4. Chuẩn bị cho Tuần 7 (bảo vệ assignment).
