-- ============================================================
-- [CI-ONLY] GameNest — Seed test accounts for Selenium smoke group
--
-- KHÔNG BAO GIỜ chạy script này đối với GameNestDB thật (local/production).
-- Chỉ dùng cho SQL Server service container throwaway trong GitHub Actions
-- (xem .github/workflows/test.yml) - mỗi lần CI chạy là một container mới,
-- rỗng, bị hủy ngay sau job. Mật khẩu ở đây là mật khẩu CI-only, không có
-- giá trị bảo mật thật, không liên quan tới tài khoản qa_* ở DB local.
--
-- Chạy SAU 23 migration trong db/ (bằng tài khoản sa nên không bị chặn bởi
-- quyền hạn hạn chế của GameNestSvcLogin được tạo ở db/06).
--
-- 3 tài khoản tương ứng groups="smoke":
--   qa_admin  (ADMIN/ACTIVE)  - GameCrudTest.testGameListDisplayed
--   qa_test   (USER/ACTIVE)   - LoginDataDrivenTest (valid + wrong-password rows)
--   qa_banned (USER/BANNED)   - LoginDataDrivenTest (banned-account row)
--
-- Hash BCrypt dưới đây sinh 1 lần (authoring-time) qua:
--   jshell --class-path <path-to>\jbcrypt-0.4.jar
--   > BCrypt.hashpw("QaAdmin@2026!", BCrypt.gensalt())
-- và đã xác nhận lại bằng BCrypt.checkpw(...) trước khi commit.
-- ============================================================

USE GameNestDB;
GO

INSERT INTO dbo.Accounts (username, email, password_hash, display_name, status, role)
VALUES
    ('qa_admin',  'qa_admin@ci.gamenest.local',  '$2a$10$xuKDDoA/WVz92M5E9jA5I.TFviq1wjA7mD.MDPWZ/sfw14STGPB86',  'QA Admin (CI)',  'ACTIVE', 'ADMIN'),
    ('qa_test',   'qa_test@ci.gamenest.local',   '$2a$10$LUzkY4OmVYiADzfykskXoOPWsNUFAXTP5hM1rIYXlVIQ0UrcMYsnq',   'QA Test (CI)',   'ACTIVE', 'USER'),
    ('qa_banned', 'qa_banned@ci.gamenest.local', '$2a$10$MYAgRimf7BWKWuD3/RQSFOPinS/2hJUk4BckVPpzWEcybG21XvXuO', 'QA Banned (CI)', 'BANNED', 'USER');
GO

-- Xác minh đã insert đúng (không in hash ra log CI).
SELECT username, status, role FROM dbo.Accounts WHERE username IN ('qa_admin', 'qa_test', 'qa_banned');
GO
