# Nhật ký AI: AI review & tối ưu mã nguồn test (Y6)

## 1. Ngữ cảnh & Mục tiêu
Sau khi hoàn thành Y1-Y5, gửi toàn bộ code kiểm thử (13 file Java trong `src/test/java/com/poly/sof309/`, cùng `testng.xml`/`testng-ci-smoke.xml`) cho AI yêu cầu review theo đúng 3 hướng đề bài nêu: **tối ưu selector**, **bỏ code thừa**, **refactor cấu trúc**. Phạm vi review chỉ là chất lượng code (không đối chiếu lại bảng `docs/TEST_CASES.md`).

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Chúng ta còn thiếu file 06_code_review_ai.md, dành cho bước AI review code. Hãy đi review code trước khi viết nội dung file đó."
(AI tự đọc toàn bộ 13 file test: `LoginDataDrivenTest`, `GameCrudTest`, `RegisterOtpTest`, `LoginTest`, `GameServiceTest`, `LoginServiceTest`, `RegisterServiceTest`, `SampleControllerTest`, `LoginPage`, `RegisterPage`, `GamePage`, `DriverFactory`, `ScreenshotListener`, cùng `testng.xml`.)

## 3. Kết quả do AI sinh ra (Raw Output)

**Bỏ code thừa:**
- `LoginTest.java` (JUnit) - không còn được gọi ở đâu (profile `selenium-ui` chỉ chạy qua `testng.xml`, build mặc định loại trừ `**/ui/**`), trùng lặp logic tạo ChromeDriver đã có trong `DriverFactory`.
- `SampleControllerTest.java` - file mẫu/template gốc, hàm `authenticate()` giả, trùng mã `TC_AUTH_01`/`TC_AUTH_02` với 2 case thật trong `LoginServiceTest.java`.

**Refactor / tính nhất quán:**
- `RegisterOtpTest.setUp()`/`tearDown()` chưa khai báo `groups` tường minh như `LoginDataDrivenTest`/`GameCrudTest` (vừa sửa ở bug CI tuần trước) - trong khi `testng.xml` vẫn ghi hướng dẫn chạy `-Dgroups=regression` ở local, nên sẽ dính lại đúng bug `driver is null`.

**Tối ưu selector:** `LoginPage`/`RegisterPage` dùng trùng 1 selector thông báo lỗi; `LoginPage.btnLogin` dùng XPath toàn trang cho nút submit - cả 2 không nghiêm trọng, chỉ là điểm có thể gọn hơn.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa

- **Không xóa `LoginTest.java` như AI đề xuất ban đầu:** kiểm tra lại `docs/HUONG_DAN_CHI_TIET_6_TUAN.md` (Bước 3.3, Tuần 3) thì file này được đề bài **đặt tên đích danh** là deliverable bắt buộc của Tuần 3, đã nộp thật từ 22/11 (commit `23c2d85`). Xóa sẽ mất bằng chứng đã nộp của 1 tuần - giữ nguyên, chấp nhận phần trùng lặp nhỏ với `DriverFactory`.
- **Xóa `SampleControllerTest.java`:** xác nhận đề bài (Tuần 2, Bước 2.1) chỉ nêu tên ví dụ minh họa, không đích danh file này, và 3 file `*ServiceTest.java` đã thay thế hoàn toàn vai trò của nó - an toàn để xóa.
- **Thêm `groups = {"smoke", "regression"}`** cho `@BeforeMethod`/`@AfterMethod` của `RegisterOtpTest.java` - đúng với đề xuất của AI, để nhất quán với 2 class kia và chặn trước nguy cơ dính lại bug CI đã debug ở Tuần 5.
- **Không đổi selector:** 2 điểm AI nêu ở phần selector không phải lỗi, chỉ là có thể gọn hơn - quyết định giữ nguyên vì không ảnh hưởng tới kết quả test, tránh sửa không cần thiết.
