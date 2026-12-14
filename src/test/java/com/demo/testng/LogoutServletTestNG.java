package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ServletExtentListener.class)
public class LogoutServletTestNG {

    private LogoutServlet logoutServlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        logoutServlet = new LogoutServlet(mock(AuthService.class));
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_07: LogoutServlet.doGet khi có Session phải gọi invalidate() và redirect /login (BR-AUTH-05)")
    public void testDoGetWithActiveSessionInvalidatesAndRedirects() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        logoutServlet.doGet(request, response);

        verify(session, times(1)).invalidate();
        verify(response, times(1)).sendRedirect("/login");
    }

    @Test(groups = {"regression"},
            description = "TC_NG_08: LogoutServlet.doPost khi không có Session vẫn redirect /login không lỗi (BR-AUTH-05)")
    public void testDoPostWithoutSessionRedirectsCleanly() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        logoutServlet.doPost(request, response);

        verify(session, never()).invalidate();
        verify(response, times(1)).sendRedirect("/login");
    }
}
