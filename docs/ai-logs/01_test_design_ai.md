# Nhật ký AI: Sinh Test Plan & Test Case bằng AI + RAG (Y2)

## 1. Ngữ cảnh & Mục tiêu
Sau khi hoàn thành Y1 (đưa web GameNest vào `src/main/` và chạy mượt local), cần thiết kế bộ Test Plan và Test Case cho 3 luồng nghiệp vụ được chọn kiểm thử trong assignment: **Đăng ký tài khoản (có OTP qua email)**, **Đăng nhập**, và **CRUD Game (vai trò Admin)**. Mục tiêu là dùng AI + RAG (đưa `docs/SPECIFICATIONS.md` làm ngữ cảnh) để sinh ra `docs/TEST_PLAN.md` và `docs/TEST_CASES.md` áp dụng đúng kỹ thuật Phân vùng tương đương và Phân tích giá trị biên.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Bạn là QA Lead. Dưới đây là đặc tả nghiệp vụ dự án Web GameNest của tôi (dán toàn bộ nội dung `docs/SPECIFICATIONS.md`: công nghệ Jakarta Servlet/JSP thuần + SQL Server, 3 luồng Đăng ký+OTP/Đăng nhập/CRUD Game Admin, các quy tắc nghiệp vụ về độ dài username/password, định dạng email, ràng buộc ngày phát hành game...). Hãy áp dụng kỹ thuật Phân vùng tương đương và Phân tích giá trị biên để thiết kế Test Plan (mục tiêu, phạm vi, chiến lược, tiêu chí hoàn thành) và Bộ Test Case chi tiết (mã TC, mô tả, loại Positive/Negative, các bước, dữ liệu kiểm thử, kết quả mong đợi) cho tầng Controller/Service và tầng UI."

## 3. Kết quả do AI sinh ra (Raw Output)
AI sinh ra bản nháp đầy đủ cấu trúc: `TEST_PLAN.md` với 5 mục (Mục tiêu, Phạm vi, Chiến lược, Môi trường, Tiêu chí hoàn thành) và `TEST_CASES.md` dạng bảng với các nhóm mã `TC_REG_*` (đăng ký), `TC_AUTH_*` (đăng nhập), `TC_GAME_*` (CRUD Game) — mỗi dòng gồm mô tả, loại test, bước thực hiện, dữ liệu, kết quả mong đợi. Bản AI sinh ban đầu dùng tên biến/exception chung chung kiểu mẫu (ví dụ `UserNotFoundException`, `ProductController`) chưa khớp đúng tên lớp thật trong code GameNest.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Đổi tên theo đúng domain thật:** `ProductController`/`CrudPage` (tên mẫu AI dùng theo khuôn đề bài) → đổi thành `GameService`/`GamePage` cho khớp nghiệp vụ game thật; exception đổi thành `ValidationException`, `DuplicateAccountException`, `DuplicateGameException`, `AuthenticationException`, `AccountStatusException` đúng tên lớp thật trong `com.gamenest.exception`.
- **Bổ sung ràng buộc đặc thù GameNest** mà AI không biết trước (vì chỉ có trong code, không có trong đặc tả tóm tắt): ví dụ TC_GAME_04 giới hạn tên game 150 ký tự, TC_GAME_06 ràng buộc ngày phát hành từ 1950-01-01 đến hôm nay+5 năm.
- **Thêm chiến lược TestNG** (`groups`, `@DataProvider`, `ITestListener`) vào `TEST_PLAN.md` mục Chiến lược kiểm thử ngay từ đầu, dù lúc đó Y4-P2 chưa làm, để định hướng trước cho các tuần sau.
