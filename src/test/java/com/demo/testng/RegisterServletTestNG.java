package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ServletExtentListener.class)
public class RegisterServletTestNG {

    private AuthService authService;
    private RegisterServlet registerServlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher loginDispatcher;
    private RequestDispatcher registerDispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        registerServlet = new RegisterServlet(authService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        loginDispatcher = mock(RequestDispatcher.class);
        registerDispatcher = mock(RequestDispatcher.class);

        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(loginDispatcher);
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(registerDispatcher);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_05: RegisterServlet.doPost hợp lệ đặt thông báo success và forward login.jsp (BR-AUTH-04)")
    public void testDoPostRegisterSuccessForwardsToLoginWithSuccessMessage() throws Exception {
        User created = new User(4, "user_ng1", "user_ng1@test.com", "Pass123", "USER", true);
        when(request.getParameter("username")).thenReturn("user_ng1");
        when(request.getParameter("email")).thenReturn("user_ng1@test.com");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("user_ng1", "user_ng1@test.com", "Pass123", "Pass123")).thenReturn(created);

        registerServlet.doPost(request, response);

        verify(request, times(1)).setAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
        verify(loginDispatcher, times(1)).forward(request, response);
        verify(registerDispatcher, never()).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_06: RegisterServlet.doPost lỗi validation đặt error, giữ username/email và forward register.jsp (BR-AUTH-03)")
    public void testDoPostRegisterValidationErrorRetainsInputsAndForwardsBack() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("new@test.com");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("admin", "new@test.com", "Pass123", "Pass123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập đã tồn tại"));

        registerServlet.doPost(request, response);

        verify(request, times(1)).setAttribute("error", "Tên đăng nhập đã tồn tại");
        verify(request, times(1)).setAttribute("username", "admin");
        verify(request, times(1)).setAttribute("email", "new@test.com");
        verify(registerDispatcher, times(1)).forward(request, response);
        verify(loginDispatcher, never()).forward(request, response);
    }
}
