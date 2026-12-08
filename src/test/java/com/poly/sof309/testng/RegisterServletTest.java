package com.poly.sof309.testng;

import com.gamenest.controller.RegisterServlet;
import com.gamenest.dto.PendingRegistration;
import com.gamenest.exception.DuplicateAccountException;
import com.gamenest.exception.ValidationException;
import com.gamenest.model.OtpPurpose;
import com.gamenest.service.AccountService;
import com.gamenest.service.OtpService;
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
 * [TestNG] Kiểm thử tầng Servlet cho RegisterServlet - mock
 * HttpServletRequest/HttpServletResponse/HttpSession/RequestDispatcher,
 * gọi thẳng doPost(), KHÔNG mở trình duyệt.
 *
 * RegisterServlet lấy AccountService + OtpService qua field cứng (private
 * final), nên dùng ServletTestSupport (reflection) tráo cả 2 field bằng
 * mock, giữ nguyên 100% code trong src/main/. doPost() cũng được gọi qua
 * ServletTestSupport vì là method `protected`, khác package test.
 * =========================================================================
 */
public class RegisterServletTest {

    private RegisterServlet servlet;
    private AccountService mockAccountService;
    private OtpService mockOtpService;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(groups = {"smoke", "regression"})
    public void setUp() throws Exception {
        servlet = new RegisterServlet();
        mockAccountService = mock(AccountService.class);
        mockOtpService = mock(OtpService.class);
        ServletTestSupport.injectField(servlet, "accountService", mockAccountService);
        ServletTestSupport.injectField(servlet, "otpService", mockOtpService);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = "smoke", description = "TC_TN_07: Dang ky hop le -> gui OTP, luu pending vao session, redirect /register/verify")
    public void registerValid_sendsOtpAndRedirectsToVerify() throws Exception {
        when(request.getParameter("username")).thenReturn("hien_test01");
        when(request.getParameter("email")).thenReturn("hien_test01@mailforspam.com");
        when(request.getParameter("password")).thenReturn("Password123!");
        when(request.getParameter("displayName")).thenReturn("Hien Test");
        when(request.getSession(true)).thenReturn(session);

        PendingRegistration pending = new PendingRegistration(
                "hien_test01", "hien_test01@mailforspam.com", "hashed-password", "Hien Test");
        when(mockAccountService.prepareRegistration("hien_test01", "hien_test01@mailforspam.com",
                "Password123!", "Hien Test")).thenReturn(pending);

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(mockOtpService).generateAndSend(eq("hien_test01@mailforspam.com"), eq(OtpPurpose.REGISTER));
        verify(session).setAttribute("pendingRegistration", pending);
        verify(response).sendRedirect("/register/verify");
    }

    @Test(groups = "regression", description = "TC_TN_08: Username/email da ton tai -> forward kem error")
    public void registerDuplicateAccount_forwardsWithError() throws Exception {
        when(request.getParameter("username")).thenReturn("existing_user");
        when(request.getParameter("email")).thenReturn("new@mailforspam.com");
        when(request.getParameter("password")).thenReturn("Password123!");
        when(mockAccountService.prepareRegistration("existing_user", "new@mailforspam.com",
                "Password123!", null)).thenThrow(new DuplicateAccountException("Username đã tồn tại."));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
        verifyNoInteractions(mockOtpService);
    }

    @Test(groups = "regression", description = "TC_TN_09: Du lieu khong hop le -> forward kem error")
    public void registerInvalidData_forwardsWithError() throws Exception {
        when(request.getParameter("username")).thenReturn("ab");
        when(request.getParameter("email")).thenReturn("valid@mailforspam.com");
        when(request.getParameter("password")).thenReturn("Password123!");
        when(mockAccountService.prepareRegistration("ab", "valid@mailforspam.com",
                "Password123!", null)).thenThrow(new ValidationException("Username phải từ 3 đến 20 ký tự."));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
        verifyNoInteractions(mockOtpService);
    }
}
