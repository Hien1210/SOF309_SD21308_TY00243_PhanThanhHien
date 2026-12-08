package com.poly.sof309.testng;

import com.gamenest.controller.admin.AdminGameCreateServlet;
import com.gamenest.exception.DuplicateGameException;
import com.gamenest.exception.ValidationException;
import com.gamenest.model.AuditAction;
import com.gamenest.model.AuditModule;
import com.gamenest.model.AuditTargetType;
import com.gamenest.model.Game;
import com.gamenest.service.AuditLogService;
import com.gamenest.service.GameService;
import com.poly.sof309.testng.support.ServletTestSupport;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDate;

import static org.mockito.Mockito.*;

/**
 * =========================================================================
 * [TestNG] Kiểm thử tầng Servlet cho AdminGameCreateServlet - mock
 * HttpServletRequest/HttpServletResponse/RequestDispatcher, gọi thẳng
 * doPost(), KHÔNG mở trình duyệt.
 *
 * AdminGameCreateServlet lấy GameService + AuditLogService qua field cứng
 * (private final), nên dùng ServletTestSupport (reflection) tráo cả 2
 * field bằng mock, giữ nguyên 100% code trong src/main/. doPost() cũng
 * được gọi qua ServletTestSupport vì là method `protected`, khác package
 * test.
 *
 * TC_TN_12 kiểm thử đúng logic nằm NGAY TRONG servlet (parseReleaseDate) -
 * không thuộc GameService - đây chính là lỗ hổng mà GameServiceTest.java
 * (Y3) đã ghi rõ "không test được ở Service, để dành Selenium" (TC_GAME_05
 * trong docs/TEST_CASES.md). Lấp lỗ hổng này bằng TestNG sát nghĩa hơn
 * Selenium vì đây là lỗi do chính servlet validate, không phải do UI.
 * =========================================================================
 */
public class AdminGameCreateServletTest {

    private AdminGameCreateServlet servlet;
    private GameService mockGameService;
    private AuditLogService mockAuditLogService;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;

    @BeforeMethod(groups = {"smoke", "regression"})
    public void setUp() throws Exception {
        servlet = new AdminGameCreateServlet();
        mockGameService = mock(GameService.class);
        mockAuditLogService = mock(AuditLogService.class);
        ServletTestSupport.injectField(servlet, "gameService", mockGameService);
        ServletTestSupport.injectField(servlet, "auditLogService", mockAuditLogService);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = "smoke", description = "TC_TN_10: Tao game hop le -> ghi audit log, redirect /admin/games")
    public void createGameValid_logsAuditAndRedirects() throws Exception {
        when(request.getParameter("name")).thenReturn("Valorant QA");
        when(request.getParameter("description")).thenReturn("Mô tả test");
        when(request.getParameter("coverImageUrl")).thenReturn(null);
        when(request.getParameter("releaseDate")).thenReturn("2024-01-01");
        when(request.getParameter("status")).thenReturn(null);

        Game created = new Game();
        created.setGameId(1);
        created.setName("Valorant QA");
        when(mockGameService.createGame("Valorant QA", "Mô tả test", null, LocalDate.of(2024, 1, 1), null))
                .thenReturn(created);

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(mockAuditLogService).log(eq(request), eq(AuditModule.GAMES), eq(AuditAction.CREATE),
                eq(1), eq(AuditTargetType.GAME), anyString());
        verify(response).sendRedirect("/admin/games");
    }

    @Test(groups = "regression", description = "TC_TN_11: Ten game da ton tai -> forward kem error, khong ghi audit log")
    public void createGameDuplicateName_forwardsWithError() throws Exception {
        when(request.getParameter("name")).thenReturn("Game Đã Tồn Tại");
        when(request.getParameter("releaseDate")).thenReturn("2024-01-01");
        when(mockGameService.createGame("Game Đã Tồn Tại", null, null, LocalDate.of(2024, 1, 1), null))
                .thenThrow(new DuplicateGameException("Tên game đã tồn tại."));

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
        verifyNoInteractions(mockAuditLogService);
    }

    @Test(groups = "regression", description = "TC_TN_12: Ngay phat hanh sai dinh dang (logic nam trong servlet) -> forward kem error, khong goi GameService")
    public void createGameInvalidReleaseDateFormat_forwardsWithErrorWithoutCallingService() throws Exception {
        when(request.getParameter("name")).thenReturn("Old Game");
        when(request.getParameter("releaseDate")).thenReturn("32/13/2024");

        ServletTestSupport.invokeDoPost(servlet, request, response);

        verify(request).setAttribute(eq("error"), eq("Ngày phát hành không hợp lệ."));
        verify(dispatcher).forward(request, response);
        verifyNoInteractions(mockGameService);
        verifyNoInteractions(mockAuditLogService);
        verify(response, never()).sendRedirect(anyString());
    }
}
