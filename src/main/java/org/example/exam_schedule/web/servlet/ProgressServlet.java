package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.ProgressDao;
import org.example.exam_schedule.model.SessionUser;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/progress")
public class ProgressServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(ProgressServlet.class.getName());
    private final ProgressDao progressDao = new ProgressDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SessionUser currentUser = getSessionUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return;
        }

        moveFlashToRequest(request);
        request.setAttribute("currentPath", "/progress");

        try {
            progressDao.refreshProgressForUser(currentUser.getUserId());
            request.setAttribute("progressList", progressDao.findByUserId(currentUser.getUserId()));
            forward(request, response, "progress.jsp");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Unable to load progress page.", ex);
            request.setAttribute("errorMessage", "Could not load progress data.");
            forward(request, response, "error.jsp");
        }
    }
}
