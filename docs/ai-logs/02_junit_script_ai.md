# Nhật ký AI: Viết Unit Test JUnit 5 + Mockito cho tầng Service (Y3)

## 1. Ngữ cảnh & Mục tiêu
Viết Unit Test cho 3 Service cốt lõi — `AccountService.prepareRegistration()`, `AccountService.login()`, `GameService` (CRUD) — ứng với các Test Case đã thiết kế ở Y2 (`TC_REG_*`, `TC_AUTH_*`, `TC_GAME_*`). Yêu cầu bắt buộc áp dụng `@ParameterizedTest` + `@CsvSource`/`@ValueSource` (kiểm tra biên) và `assertThrows()` (kiểm tra ngoại lệ nghiệp vụ), đồng thời cách ly hoàn toàn khỏi database thật bằng Mockito.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Viết Unit Test JUnit 5 cho `AccountService.login(String identifier, String password)` (file đính kèm), dùng Mockito để mock `AccountDAO` — không được kết nối DB thật. Bám sát đúng các Test Case TC_AUTH_01 đến TC_AUTH_07 trong `docs/TEST_CASES.md`: đăng nhập bằng username, bằng email, tài khoản ADMIN, sai password, tài khoản không tồn tại, bỏ trống password, tài khoản bị khóa (BANNED). Mỗi test case cách ly dữ liệu riêng (tạo lại Account/mock trong `@BeforeEach`), có `@DisplayName` ghi rõ mã TC tương ứng."
>
> (Lặp lại tương tự cho `AccountService.prepareRegistration(...)` ứng với TC_REG_01-08, và cho `GameService` các hàm `createGame/updateGame/deactivateGame/activateGame` ứng với TC_GAME_01-10, có dùng `@ParameterizedTest` cho các case biên độ dài tên/password.)

## 3. Kết quả do AI sinh ra (Raw Output)
AI sinh ra 3 class test đầy đủ (`LoginServiceTest`, `RegisterServiceTest`, `GameServiceTest`) với cấu trúc `@BeforeEach` tạo `mock(XxxDAO.class)` mới mỗi test, dùng `when(...).thenReturn(...)` để dựng kịch bản, và `assertThrows(...)` cho các ca lỗi. Bản AI sinh ban đầu gọi các phương thức DAO với chữ ký hơi khác thực tế (ví dụ đoán `accountDAO.findByUsername(...)` dùng chung cho cả username lẫn email) và chưa xử lý đúng ngoại lệ cho tài khoản bị khóa.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Sửa đúng chữ ký DAO thật:** đổi thành `accountDAO.findByUsernameOrEmail(...)` (khớp `AccountDAO.java` thật, DAO tự xử lý cả 2 trường hợp username/email trong 1 câu query), thay vì tách 2 hàm riêng như AI đoán.
- **Bổ sung TC_AUTH_07 (tài khoản BANNED):** AI ban đầu chỉ test sai password/tài khoản không tồn tại; sinh viên bổ sung case `activeAccount.setStatus(AccountStatus.BANNED)` + `assertThrows(AccountStatusException.class, ...)` để phủ đủ 7 test case đã thiết kế ở Y2.
- **Làm rõ phạm vi TC_AUTH_03:** chỉ assert `result.getRole() == AccountRole.ADMIN`, không assert hành vi điều hướng (thuộc Servlet, không thuộc Service) — ghi chú thẳng trong Javadoc class để người đọc sau không hiểu nhầm.
- **Loại TC_REG_09/10 (OTP sai/hết hạn) khỏi phạm vi JUnit:** phát hiện `OtpService` tự khởi tạo `SystemSettingsService`/kết nối DB thật bên trong constructor mặc định, không thể inject mock qua constructor hiện có → ghi chú trong Javadoc để chuyển các case này sang kiểm thử bằng Selenium ở Y4, tránh viết unit test giả tạo không cách ly được.
- **Dùng `@ParameterizedTest` thật cho giá trị biên** (TC_REG_07/08 password 7 vs 8 ký tự, TC_GAME_04 tên game 150 vs 151 ký tự) thay vì 2 hàm test riêng lẻ như bản AI sinh đầu tiên, đúng yêu cầu kỹ thuật của đề bài.
