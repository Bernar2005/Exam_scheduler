package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.UserDao;
import org.example.exam_schedule.model.SessionUser;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/admin/users")
public class AdminUsersServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(AdminUsersServlet.class.getName());
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SessionUser currentUser = getSessionUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return;
        }
        if (!currentUser.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin access required.");
            return;
        }

        moveFlashToRequest(request);
        request.setAttribute("currentPath", "/admin/users");

        try {
            request.setAttribute("users", userDao.findAll());
            request.setAttribute("userCount", userDao.countAllUsers());
            forward(request, response, "admin-users.jsp");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Unable to load admin users page.", ex);
            request.setAttribute("errorMessage", "Could not load users.");
            forward(request, response, "error.jsp");
        }
    }
}
