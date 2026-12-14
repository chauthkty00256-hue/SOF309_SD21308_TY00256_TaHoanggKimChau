package com.demo.testng;

import com.demo.model.MovieShow;
import com.demo.model.User;
import com.demo.service.ShowService;
import com.demo.servlet.ShowServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.Mockito.*;

@Listeners(ServletExtentListener.class)
public class ShowServletTestNG {

    private ShowService showService;
    private ShowServlet showServlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private User activeUser;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        showService = mock(ShowService.class);
        showServlet = new ShowServlet(showService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        activeUser = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/shows.jsp")).thenReturn(dispatcher);
    }

    private void mockAuthenticatedSession() {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(activeUser);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_09: ShowServlet.doGet và doPost khi chưa đăng nhập phải redirect /login, không gọi ShowService (BR-SHOW-01)")
    public void testUnauthenticatedGetAndPostRedirectsWithoutCallingService() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        showServlet.doGet(request, response);
        showServlet.doPost(request, response);

        verify(response, times(2)).sendRedirect("/login");
        verifyNoInteractions(showService);
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_10: ShowServlet.doGet đã đăng nhập gọi search(keyword) hoặc findAll() và forward shows.jsp (BR-SHOW-08)")
    public void testDoGetAuthenticatedSearchesByKeywordOrListsAll() throws Exception {
        mockAuthenticatedSession();
        List<MovieShow> sciFiShows = List.of(
                new MovieShow(2, "MV-002", "Dune Part Two", 120000, 85, "Sci-Fi")
        );
        when(request.getParameter("keyword")).thenReturn("Sci-Fi");
        when(showService.search("Sci-Fi")).thenReturn(sciFiShows);

        showServlet.doGet(request, response);

        verify(showService, times(1)).search("Sci-Fi");
        verify(showService, never()).findAll();
        verify(request, times(1)).setAttribute("shows", sciFiShows);
        verify(request, times(1)).setAttribute("keyword", "Sci-Fi");
        verify(dispatcher, times(1)).forward(request, response);

        // Trường hợp không truyền keyword -> gọi findAll()
        reset(showService, dispatcher);
        when(request.getRequestDispatcher("/WEB-INF/views/shows.jsp")).thenReturn(dispatcher);
        when(request.getParameter("keyword")).thenReturn(null);
        when(showService.findAll()).thenReturn(sciFiShows);

        showServlet.doGet(request, response);

        verify(showService, times(1)).findAll();
        verify(showService, never()).search(anyString());
        verify(dispatcher, times(1)).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_11: ShowServlet.doPost xử lý create, update và delete thành công (BR-SHOW-07)")
    public void testDoPostCreateUpdateDeleteFlows() throws Exception {
        mockAuthenticatedSession();
        when(showService.findAll()).thenReturn(List.of());

        // 1. Create (id rỗng)
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("MV-010");
        when(request.getParameter("title")).thenReturn("New Show");
        when(request.getParameter("ticketPrice")).thenReturn("90000");
        when(request.getParameter("seats")).thenReturn("50");
        when(request.getParameter("genre")).thenReturn("Action");

        showServlet.doPost(request, response);

        verify(showService, times(1)).create("MV-010", "New Show", 90000.0, 50, "Action");
        verify(request, times(1)).setAttribute("success", "Thêm suất chiếu mới thành công");

        // 2. Update (id = "1")
        when(request.getParameter("id")).thenReturn("1");
        when(request.getParameter("code")).thenReturn("MV-001");
        when(request.getParameter("title")).thenReturn("Mai 2024 Updated");

        showServlet.doPost(request, response);

        verify(showService, times(1)).update(1, "MV-001", "Mai 2024 Updated", 90000.0, 50, "Action");
        verify(request, times(1)).setAttribute("success", "Cập nhật suất chiếu thành công");

        // 3. Delete (action = "delete")
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");

        showServlet.doPost(request, response);

        verify(showService, times(1)).delete(1);
        verify(request, times(1)).setAttribute("success", "Đã xóa suất chiếu thành công");
        verify(dispatcher, times(3)).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_12: ShowServlet.doPost nhập giá vé/số ghế không phải số trả lỗi định dạng (BR-SHOW-04, BR-SHOW-05)")
    public void testDoPostInvalidNumberFormatSetsError() throws Exception {
        mockAuthenticatedSession();
        when(showService.findAll()).thenReturn(List.of());
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("MV-099");
        when(request.getParameter("title")).thenReturn("Test Show");
        when(request.getParameter("ticketPrice")).thenReturn("abc");
        when(request.getParameter("seats")).thenReturn("50");
        when(request.getParameter("genre")).thenReturn("Action");

        showServlet.doPost(request, response);

        verify(showService, never()).create(anyString(), anyString(), anyDouble(), anyInt(), anyString());
        verify(request, times(1)).setAttribute("error", "Giá vé và số ghế phải là số hợp lệ");
        verify(dispatcher, times(1)).forward(request, response);
    }
}
