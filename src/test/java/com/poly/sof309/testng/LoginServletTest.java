package com.poly.sof309.testng;

import com.gamenest.controller.LoginServlet;
import com.gamenest.exception.AccountStatusException;
import com.gamenest.exception.AuthenticationException;
import com.gamenest.model.Account;
import com.gamenest.model.AccountRole;
import com.gamenest.service.AccountService;
import com.poly.sof309.testng.support.ServletTestSupport;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

/**
 * =========================================================================
 * [TestNG] Kiểm thử tầng Servlet cho LoginServlet - theo đúng khuôn mẫu
 * repo đề mẫu của giảng viên (SOF309ProjectTestDemo): mock
 * HttpServletRequest/HttpServletResponse/HttpSession/RequestDispatcher,
 * gọi thẳng doPost() - KHÔNG mở trình duyệt (khác hẳn Selenium ở Y4, nơi
 * TestNG chỉ đóng vai trò điều phối chứ không phải tầng kiểm thử riêng).
 *
 * LoginServlet lấy AccountService qua field cứng (private final, khởi tạo
 * ngay khi khai báo field) - không có constructor nhận Service để test,
 * nên dùng ServletTestSupport (reflection) tráo field đó bằng mock, giữ
 * nguyên 100% code trong src/main/. doPost() cũng được gọi qua
 * ServletTestSupport vì là method `protected`, khác package test.
 * =========================================================================
 */
public class LoginServletTest {

    private LoginServlet servlet;
    private AccountService mockAccountService;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(groups = {"smoke", "regression"})
    public void setUp() throws Exception {
        servlet = new LoginServlet();
        mockAccountService = mock(AccountService.class);
        ServletTestSupport.injectField(servlet, "accountService", mockAccountService);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    private Account fakeAccount(String role) {
        Account account = new Account();
        account.setAccountId(1);
        account.setUsername("qa_test");
        account.setDisplayName("QA Test");
        account.setRole(role);
        return account;
    }

    @Test(groups = "smoke", description = "TC_TN_01: Login hop le role USER -> redirect /account/home.jsp")
    public void loginValidUser_redirectsToHome() throws Exception {
        when(request.getParameter("identifier")).thenReturn("qa_test");
        when(request.getParameter("password")).thenReturn("QaTest@2026!");
        when(request.getSession(false)).thenReturn(null);
        when(request.getSession(true)).thenReturn(session);
        when(mockAccountService.login("qa_test", "QaTest@2026!")).thenReturn(fakeAccount(AccountRole.USER));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(session).setAttribute("role", AccountRole.USER);
        verify(response).sendRedirect("/account/home.jsp");
    }

    @Test(groups = "regression", description = "TC_TN_02: Login hop le role ADMIN -> redirect /admin/dashboard")
    public void loginValidAdmin_redirectsToAdminDashboard() throws Exception {
        when(request.getParameter("identifier")).thenReturn("qa_admin");
        when(request.getParameter("password")).thenReturn("QaAdmin@2026!");
        when(request.getSession(false)).thenReturn(null);
        when(request.getSession(true)).thenReturn(session);
        when(mockAccountService.login("qa_admin", "QaAdmin@2026!")).thenReturn(fakeAccount(AccountRole.ADMIN));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(response).sendRedirect("/admin/dashboard");
    }

    @Test(groups = "regression", description = "TC_TN_03: Login hop le role MODERATOR -> redirect /moderator/dashboard")
    public void loginValidModerator_redirectsToModeratorDashboard() throws Exception {
        when(request.getParameter("identifier")).thenReturn("qa_mod");
        when(request.getParameter("password")).thenReturn("QaMod@2026!");
        when(request.getSession(false)).thenReturn(null);
        when(request.getSession(true)).thenReturn(session);
        when(mockAccountService.login("qa_mod", "QaMod@2026!")).thenReturn(fakeAccount(AccountRole.MODERATOR));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(response).sendRedirect("/moderator/dashboard");
    }

    @Test(groups = "regression", description = "TC_TN_04: Sai mat khau -> forward ve login.jsp kem error")
    public void loginWrongPassword_forwardsWithError() throws Exception {
        when(request.getParameter("identifier")).thenReturn("qa_test");
        when(request.getParameter("password")).thenReturn("wrong-password");
        when(mockAccountService.login("qa_test", "wrong-password"))
                .thenThrow(new AuthenticationException("Sai tài khoản hoặc mật khẩu."));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = "regression", description = "TC_TN_05: Tai khoan bi khoa -> forward kem error")
    public void loginBannedAccount_forwardsWithError() throws Exception {
        when(request.getParameter("identifier")).thenReturn("qa_banned");
        when(request.getParameter("password")).thenReturn("QaBanned@2026!");
        when(mockAccountService.login("qa_banned", "QaBanned@2026!"))
                .thenThrow(new AccountStatusException("Tài khoản đã bị khóa."));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = "smoke", description = "TC_TN_06: Co session cu con song -> phai invalidate (chong session fixation)")
    public void login_existingSession_invalidatesOldSessionFirst() throws Exception {
        HttpSession oldSession = mock(HttpSession.class);
        when(request.getParameter("identifier")).thenReturn("qa_test");
        when(request.getParameter("password")).thenReturn("QaTest@2026!");
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(session);
        when(mockAccountService.login("qa_test", "QaTest@2026!")).thenReturn(fakeAccount(AccountRole.USER));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(oldSession).invalidate();
        verify(response).sendRedirect("/account/home.jsp");
    }
}
