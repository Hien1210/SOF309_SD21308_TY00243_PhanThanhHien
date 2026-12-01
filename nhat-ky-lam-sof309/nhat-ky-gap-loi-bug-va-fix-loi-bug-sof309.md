# Nhật ký lỗi (bug) & cách sửa lỗi trong quá trình làm SOF309

> Cập nhật lần cuối: 01/12/2026
> Mỗi mục gồm: **Lỗi gặp phải** (triệu chứng thấy được) → **Nguyên nhân** (vì sao bị) → **Cách sửa**, giải thích đơn giản, không dùng nhiều thuật ngữ khó.

---

## 1. Maven báo lỗi tải thư viện `surefire-grouper` (giai đoạn làm Y4)

- **Lỗi gặp phải:** Chạy `mvn clean test` trong IntelliJ bị `BUILD FAILURE`, báo không tải được 1 file `.jar` tên `surefire-grouper`.
- **Nguyên nhân:** Trong thư mục cache của Maven ở máy (`.m2`), có 1 bản ghi "đang tải" (`.lastUpdated`) của file đó bị dở dang/hỏng từ 1 lần tải trước, nhưng file `.jar` thật thì không có. Maven cứ tin bản ghi dở đó nên không tải lại.
- **Cách sửa:** Xóa thủ công thư mục cache bị hỏng đó trong `.m2`, để Maven tải lại từ đầu.

## 2. Chạy Selenium ở local bị dính luôn cả test JUnit (dự án dùng 2 "người chạy test" khác nhau)

- **Lỗi gặp phải:** Khi thêm TestNG để chạy Selenium, chạy test lại bị dính thêm 1 file test JUnit cũ (`LoginTest.java`) chạy chung, gây lỗi không mong muốn.
- **Nguyên nhân:** Maven Surefire (công cụ chạy test) có 2 "provider" (bộ chạy): 1 cho JUnit, 1 cho TestNG. Khi khai báo lại cấu hình riêng cho TestNG ở 1 profile khác, phần "loại trừ file nào không chạy" không ghi đè được phần cấu hình gốc (vì đây là 1 kiểu danh sách đặc biệt của Maven, không ghi đè theo cách thông thường) → cả 2 bộ chạy cùng hoạt động, quét trúng cả 2 loại file.
- **Cách sửa:** Thay vì cố ghi đè, chặn thẳng tay: loại trừ toàn bộ file `.java` (`**/*.java`) ở profile TestNG - vì danh sách class cần chạy đã được chỉ định sẵn trong file XML cấu hình riêng (`testng.xml`), không cần quét class nữa.

## 3. Test đăng nhập Selenium bị "chạy nhanh hơn trang web" (race condition)

- **Lỗi gặp phải:** Test đăng nhập đôi lúc fail dù đăng nhập đúng, vì code kiểm tra URL ngay sau khi bấm nút, trong khi trang web chưa load xong.
- **Nguyên nhân:** Trình duyệt cần vài trăm millisecond để chuyển trang sau khi bấm "Đăng nhập", nhưng code test không đợi, kiểm tra URL ngay.
- **Cách sửa:** Thêm bước chờ thông minh (`WebDriverWait`): đợi tới khi URL đổi khỏi trang `/login` HOẶC xuất hiện thông báo lỗi, rồi mới kiểm tra kết quả.

## 4. Không test được trường hợp "để trống tên game" vì trình duyệt tự chặn

- **Lỗi gặp phải:** Test nhập tên game trống để kiểm tra lỗi validate, nhưng request không bao giờ gửi tới server để kiểm tra.
- **Nguyên nhân:** Input tên game có thuộc tính HTML `required`, nên trình duyệt tự chặn submit trước khi gửi đi, server chưa kịp chạy logic kiểm tra.
- **Cách sửa:** Dùng JavaScript gỡ bỏ thuộc tính `required` đó trước khi submit, để request thật sự chạm tới logic validate phía server.

## 5. Test bị timeout khi mới khởi động (cold start)

- **Lỗi gặp phải:** Lần chạy test đầu tiên trong 1 lượt chạy hay bị timeout, các lần sau thì ổn.
- **Nguyên nhân:** Lần đầu chạy, server/trình duyệt cần thời gian "khởi động nóng" (load class, kết nối DB lần đầu...) lâu hơn các lần sau.
- **Cách sửa:** Tăng thời gian chờ tối đa (`WebDriverWait`) từ 10 giây lên 20 giây.

---

## 6. CI - Job báo "Thành công" (BUILD SUCCESS) dù test thực tế đang Fail (lỗi nghiêm trọng)

- **Lỗi gặp phải:** Lần đầu cho Selenium chạy thật trên GitHub Actions, log cho thấy rõ 4 test Fail, nhưng Maven vẫn báo `BUILD SUCCESS` và job trên GitHub báo xanh - tức là **báo xanh giả**.
- **Nguyên nhân:** Cấu hình `testFailureIgnore=true` (bỏ qua lỗi test, không chặn build) được đặt ở cấp dùng chung cho 2 bước chạy test liên tiếp (`integration-test` và `verify`), trong khi đáng ra chỉ bước đầu cần bỏ qua lỗi (để dọn dẹp Tomcat), còn bước `verify` phải là bước thật sự quyết định build fail hay không.
- **Cách sửa:** Bỏ `testFailureIgnore` khỏi chỗ dùng chung đó; thêm riêng 1 bước trong file cấu hình GitHub Actions (`test.yml`) tự đọc file báo cáo kết quả test, nếu thấy có lỗi thì tự làm cho job báo đỏ.

## 7. CI - `driver` luôn bị `null` (NullPointerException) - nguyên nhân thật #1: 1 lượt chạy test "ẩn" chạy trước khi web kịp bật lên

- **Lỗi gặp phải:** Mọi test Selenium trên CI đều fail ngay lập tức (dưới 1 giây) với lỗi `Cannot invoke "WebDriver.get(String)" because "this.driver" is null` - nghĩa là bước "mở trình duyệt Chrome" (gọi là `setUp()`) chưa từng được gọi.
- **Nguyên nhân (debug nhiều vòng mới tìm ra):** Trong file `pom.xml`, phần cấu hình chạy test gốc không khai báo rõ "chạy ở bước nào", nên Maven tự tạo ra 1 lượt chạy ẩn ở bước `test` (**trước khi** Tomcat được bật lên ở bước sau). Lượt chạy ẩn này dùng chung cấu hình với lượt chạy thật (được cố tình đặt ở bước sau, sau khi Tomcat đã bật) → Maven thấy 2 lượt chạy có cấu hình giống nhau, nên tự động **bỏ qua** lượt chạy thật, chỉ chạy lượt ẩn (lúc web chưa bật).
- **Cách sửa:** Khai báo tường minh thêm 1 dòng tắt hẳn lượt chạy ẩn đó (`<phase>none</phase>`), để chỉ còn đúng 1 lượt chạy thật, đúng lúc web đã bật.

## 8. CI - `driver` luôn bị `null` - nguyên nhân thật #2: lọc nhóm test theo file XML vô tình bỏ luôn bước "mở trình duyệt"

- **Lỗi gặp phải:** Sau khi sửa lỗi #7 ở trên, lỗi `driver is null` vẫn còn y hệt.
- **Nguyên nhân:** Dùng cơ chế lọc nhóm test trong file cấu hình TestNG (chỉ chạy nhóm "smoke"). Thông thường, bước "chuẩn bị trước mỗi test" (`@BeforeMethod` - nơi tạo trình duyệt Chrome) phải luôn được chạy, không bị ảnh hưởng bởi việc lọc nhóm. Nhưng qua debug thật (gọi thẳng TestNG, bỏ qua hết các lớp trung gian của Maven), xác nhận: nếu bước chuẩn bị đó **không khai báo rõ nó thuộc nhóm nào**, việc lọc nhóm vẫn vô tình loại bỏ luôn nó.
- **Cách sửa:** Khai báo rõ ràng 2 nhóm cho bước chuẩn bị/dọn dẹp (`@BeforeMethod(groups = {"smoke", "regression"})` và `@AfterMethod(groups = {"smoke", "regression"})`), để nó luôn được tính vào bất kỳ nhóm nào đang được lọc chạy.
- **Kết quả sau khi sửa cả 2 lỗi:** CI chạy Selenium thật trên GitHub Actions xanh 100% (4/4 test pass, mất ~23-25 giây thời gian thật - không phải báo xanh giả).

---

## 9. Lỗi "chưa xảy ra nhưng chắc chắn sẽ dính" - phát hiện khi nhờ AI review code (Y6)

- **Lỗi gặp phải:** Không phải lỗi đã xảy ra, mà là 1 **nguy cơ** phát hiện được khi nhờ AI review lại toàn bộ code test: file `RegisterOtpTest.java` có `@BeforeMethod`/`@AfterMethod` **chưa** được sửa giống 2 file kia (`LoginDataDrivenTest`, `GameCrudTest`) ở lỗi #8 phía trên.
- **Nguyên nhân:** File `testng.xml` (dùng ở local) có sẵn dòng hướng dẫn chạy `mvn test -Pselenium-ui -Dgroups=regression`. Nếu ai thật sự gõ đúng lệnh này, `RegisterOtpTest` (có `@Test(groups = "regression")`) sẽ bị lọc trúng - và vì `setUp()`/`tearDown()` của nó chưa khai báo nhóm, sẽ dính lại **đúng bug `driver is null`** đã mất cả 1 ngày để debug ở lỗi #8.
- **Cách sửa:** Thêm `groups = {"smoke", "regression"}` cho `setUp()`/`tearDown()` của `RegisterOtpTest.java` luôn, dù hiện tại chưa ai chạy đúng lệnh đó - sửa trước để tránh lặp lại đúng lỗi đã từng mất nhiều thời gian.
- **Bài học:** Sau khi sửa 1 lỗi ở 1-2 nơi, nên rà lại toàn bộ project xem còn chỗ nào bị lỗi tương tự không (không chỉ sửa đúng chỗ đang báo lỗi), việc nhờ AI review code đã giúp tìm ra đúng chỗ này trước khi nó thực sự gây lỗi.
