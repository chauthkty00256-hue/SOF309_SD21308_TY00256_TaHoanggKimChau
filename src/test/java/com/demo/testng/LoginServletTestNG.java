package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@Listeners(ServletExtentListener.class)
public class LoginServletTestNG {

    private AuthService authService;
    private LoginServlet loginServlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        loginServlet = new LoginServlet(authService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập phải forward về login.jsp (BR-AUTH-01)")
    public void testDoGetUnauthenticatedForwardsToLoginPage() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        loginServlet.doGet(request, response);

        verify(dispatcher, times(1)).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_02 [R-02]: LoginServlet.doGet khi đã đăng nhập phải redirect sang /shows (BR-AUTH-01)")
    public void testDoGetAuthenticatedRedirectsToShows() throws Exception {
        User loggedInUser = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(loggedInUser);

        loginServlet.doGet(request, response);

        verify(response, times(1)).sendRedirect("/shows");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_03: LoginServlet.doPost hợp lệ tạo Session currentUser và redirect /shows (BR-AUTH-01)")
    public void testDoPostValidCredentialsSetsSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(request.getSession(true)).thenReturn(session);

        loginServlet.doPost(request, response);

        verify(session, times(1)).setAttribute("currentUser", admin);
        verify(response, times(1)).sendRedirect("/shows");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_04: LoginServlet.doPost sai thông tin hoặc tài khoản bị khóa hiển thị error trên login.jsp (BR-AUTH-02)")
    public void testDoPostInvalidOrLockedCredentialsForwardsWithError() throws Exception {
        // Trường hợp 1: Sai mật khẩu -> authService.login trả về null
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Wrong123");
        when(authService.login("admin", "Wrong123")).thenReturn(null);

        loginServlet.doPost(request, response);

        verify(request, times(1)).setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng");
        verify(dispatcher, times(1)).forward(request, response);
        verify(response, never()).sendRedirect(anyString());

        // Trường hợp 2: Tài khoản bị khóa -> authService.login ném IllegalStateException
        reset(request, response, dispatcher, authService);
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        loginServlet.doPost(request, response);

        verify(request, times(1)).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher, times(1)).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }
}
