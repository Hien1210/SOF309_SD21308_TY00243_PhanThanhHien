# Lịch sử commit trong quá trình làm SOF309

> Cập nhật lần cuối: 09/12/2026
> Repo: [Hien1210/SOF309_SD21308_TY00243_PhanThanhHien](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien)
> Mỗi dòng: **Thời gian** - **ID commit (bấm vào để xem trên GitHub)** - **Đã làm xong việc gì**

---

### 11/11/2026

| Thời gian | Commit ID | Đã làm xong |
|---|---|---|
| 13:25 | [`7659eb5`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/7659eb5) | Khởi tạo repo (Initial commit). |
| 14:07 | [`ab38691`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/ab38691) | Thêm source code web GameNest (Y1) vào repo. |
| 14:18 | [`ed1e88c`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/ed1e88c) | Merge pull request #1 - gộp nhánh thêm GameNest vào `main`. |

### 12/11/2026

| Thời gian | Commit ID | Đã làm xong |
|---|---|---|
| 19:53 | [`7c1ad2b`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/7c1ad2b) | Y2: thêm Test Plan/Test Case cho phạm vi GameNest. Y3: viết JUnit test cho tầng Service, dùng Mockito giả lập DAO. |

### 25/11/2026

| Thời gian | Commit ID | Đã làm xong |
|---|---|---|
| 13:37 | [`23c2d85`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/23c2d85) | Bật và cho pass thật `LoginTest` (Selenium) chạy với GameNest ở local. |

### 26/11/2026

| Thời gian | Commit ID | Đã làm xong |
|---|---|---|
| 18:20 | [`05cecd4`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/05cecd4) | Y4 - Phần 1 & 2: hoàn thiện bộ Selenium + TestNG (Page Object Model, đăng ký + OTP, CRUD game, phân quyền truy cập). 14/14 test pass ở local. |

### 27/11/2026

| Thời gian | Commit ID | Đã làm xong |
|---|---|---|
| 17:43 | [`ff97f61`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/ff97f61) | Y4 (Tuần 4): commit ảnh chụp lỗi mẫu thật từ `ScreenshotListener` vào `screenshots/`. |
| 18:11 | [`7eeb0f3`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/7eeb0f3) | Y6: thêm nhật ký AI số 03 (làm Selenium POM + debug TestNG). |
| 19:00 | [`35f7142`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/35f7142) | Y6: thêm nhật ký AI số 01 (thiết kế test) và số 02 (viết script JUnit). |
| 19:12 | [`d9647cb`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/d9647cb) | Y6: thêm nhật ký AI số 04 (debug lỗi Selenium/TestNG thật trong phiên làm việc). |
| 19:56 | [`d5fc553`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/d5fc553) | Y5: thêm job CI mới `selenium-smoke` - chạy Selenium thật trên GitHub Actions với SQL Server + Tomcat thật (lần đầu, còn lỗi). |

### 28/11/2026 - Ngày debug CI nhiều nhất

| Thời gian | Commit ID | Đã làm xong |
|---|---|---|
| 10:32 | [`a44fb1f`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/a44fb1f) | Phát hiện và sửa lỗi "báo xanh giả" (`BUILD SUCCESS` dù test fail); thêm log chẩn đoán cho lỗi `driver = null`. |
| 10:45 | [`cec1600`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/cec1600) | Thử đổi từ `maven-failsafe-plugin` sang Surefire, ép chạy ở bước `integration-test`. |
| 10:50 | [`13297dc`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/13297dc) | Chẩn đoán vòng 2: thêm try-catch + log định danh instance để kiểm tra. |
| 10:53 | [`198a8e7`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/198a8e7) | Chẩn đoán vòng 3: xác minh bằng reflection là annotation `@BeforeMethod` và version TestNG đều đúng. |
| 14:39 | [`d49688e`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/d49688e) | Thử đổi cách lọc nhóm "smoke" bằng XML native thay vì `-Dgroups=` dòng lệnh. |
| 14:46 | [`84f19ca`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/84f19ca) | Thử ghim runner GitHub Actions về bản Ubuntu LTS ổn định (24.04). |
| 14:51 | [`25368b0`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/25368b0) | **Tìm ra và sửa nguyên nhân thật #1:** tắt lượt chạy test "ẩn" chạy trước khi Tomcat kịp bật. |
| 14:56 | [`b215e1d`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/b215e1d) | Thêm bước gọi thẳng TestNG (bỏ qua Maven Surefire) để chẩn đoán tiếp. |
| 14:59 | [`bc679e4`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/bc679e4) | In thêm file kết quả XML của TestNG để xem chi tiết lỗi. |
| 15:03 | [`017aba9`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/017aba9) | Đổi chẩn đoán sang chạy TestNG không dùng file XML/không lọc nhóm - phát hiện PASS 10/10, thu hẹp đúng nguyên nhân về việc lọc nhóm. |
| 15:09 | [`0825e10`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/0825e10) | **Tìm ra và sửa nguyên nhân thật #2:** khai báo rõ `groups` cho `@BeforeMethod`/`@AfterMethod`; dọn sạch toàn bộ code chẩn đoán tạm. **CI Selenium chạy xanh thật 100%** từ đây. Đã merge `--ff-only` lên `main` cùng ngày. |

### 01/12/2026 - Hoàn thiện hồ sơ Y6 (ai-logs 05, 06 + AI Code Review)

| Thời gian | Commit ID | Đã làm xong |
|---|---|---|
| 16:58 | [`b67bccf`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/b67bccf) | Thêm thư mục nhật ký cá nhân `nhat-ky-lam-sof309/` (tiến độ, nhật ký lỗi, lịch sử commit). |
| 17:18 | [`f87d9b9`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/f87d9b9) | Y6: thêm nhật ký AI số 05 (`05_github_actions_ai.md`) - ghi lại đúng 2 nguyên nhân gốc của lỗi CI đã debug ngày 28/11. |
| 18:11 | [`55a5073`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/55a5073) | Y6: áp dụng AI Code Review - xóa `SampleControllerTest.java` (file mẫu thừa, trùng mã TC), thêm `groups` cho `RegisterOtpTest` (phòng bug tương tự lỗi CI); thêm nhật ký AI số 06 (`06_code_review_ai.md`). **Đủ 6/6 file ai-logs**, đã merge lên `main`. |

### 09/12/2026 - Bổ sung theo "đề mẫu" giảng viên gửi (TestNG-Servlet-mock + 2 Selenium còn thiếu)

| Thời gian | Commit ID | Đã làm xong |
|---|---|---|
| 02:16 | [`4727ac1`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/4727ac1) | Thêm tầng TestNG-Servlet-mock mới (test thẳng Servlet, giả lập request/response, không mở trình duyệt) - 12 test case (TC_TN_01-12) trên 3 Servlet (`LoginServlet`, `RegisterServlet`, `AdminGameCreateServlet`), dùng reflection để không phải sửa code DEV. Đã verify qua CI thật, merge lên `main`. |
| 02:42 | [`0c61161`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/0c61161) | Thêm 1 test Selenium "đăng ký thành công" (TC_REG_01, mức UI) vào `RegisterOtpTest.java` - trước đó file này chỉ có test nhánh lỗi (sai OTP). |
| 03:12 | [`f68396a`](https://github.com/Hien1210/SOF309_SD21308_TY00243_PhanThanhHien/commit/f68396a) | Thêm `GameSearchPage.java` + `GameSearchTest.java` - 2 test Selenium mới (TC_GAME_13/14) cho trang tìm kiếm game công khai (`/games`), trước đó chưa có test nào. Tiện thể sửa luôn 1 race condition mới phát hiện khi viết test này (xem mục 12, file nhật ký lỗi). |

---

## Tóm tắt: hành trình sửa lỗi CI (28/11)

Lỗi `driver is null` bị debug qua **10 commit liên tiếp trong 1 ngày**, đi qua nhiều giả thuyết sai trước khi tìm ra 2 nguyên nhân thật (xem chi tiết tại `nhat-ky-gap-loi-bug-va-fix-loi-bug-sof309.md`, mục 6-8):
1. ~~Failsafe không gọi `@BeforeMethod`~~ → không đúng, đổi sang Surefire vẫn lỗi.
2. ~~Do bản Ubuntu runner mới~~ → không đúng, ghim về bản LTS vẫn lỗi.
3. ~~Do `-Dgroups=` dòng lệnh~~ → gần đúng nhưng chưa đủ (nguyên nhân thật rộng hơn, nằm ở cách TestNG xử lý lọc nhóm nói chung, dù XML hay dòng lệnh).
4. **Đúng #1:** 2 lượt chạy test trùng cấu hình khiến Maven tự bỏ lượt chạy thật.
5. **Đúng #2:** Config method không khai báo `groups` bị loại khỏi suite khi lọc nhóm.

→ Bài học: khi debug CI, nên **tách biến** từng lớp một (Maven → Surefire → TestNG thuần) để biết chính xác lỗi nằm ở lớp nào, thay vì đổi nhiều thứ cùng lúc.
