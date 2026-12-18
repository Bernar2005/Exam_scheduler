package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.UserDao;
import org.example.exam_schedule.model.SessionUser;
import org.example.exam_schedule.model.User;
import org.example.exam_schedule.util.PasswordUtil;
import org.example.exam_schedule.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (getSessionUser(request) != null) {
            redirect(request, response, "/dashboard");
            return;
        }
        if ("1".equals(request.getParameter("expired"))) {
            request.setAttribute("error", "Your form expired. Please try again.");
        }
        moveFlashToRequest(request);
        forward(request, response, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (!ValidationUtil.isValidEmail(email) || ValidationUtil.isBlank(password)) {
            request.setAttribute("error", "Please enter a valid email and password.");
            request.setAttribute("email", email);
            forward(request, response, "login.jsp");
            return;
        }

        try {
            Optional<User> userOptional = userDao.findByEmail(email.trim().toLowerCase());
            if (userOptional.isEmpty() || !PasswordUtil.verifyPassword(password, userOptional.get().getPassword())) {
                request.setAttribute("error", "Invalid credentials.");
                request.setAttribute("email", email);
                forward(request, response, "login.jsp");
                return;
            }

            User user = userOptional.get();
            HttpSession existingSession = request.getSession(false);
            Object activeLanguage = null;
            if (existingSession != null) {
                activeLanguage = existingSession.getAttribute("lang");
                existingSession.invalidate();
            }

            HttpSession session = request.getSession(true);
            if (activeLanguage != null) {
                session.setAttribute("lang", activeLanguage);
            }
            session.setAttribute("currentUser",
                    new SessionUser(user.getUserId(), user.getName(), user.getEmail(), user.getRole()));
            session.setMaxInactiveInterval(30 * 60);

            setFlash(request, "success", "Welcome back, " + user.getName() + ".");
            redirect(request, response, "/dashboard");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Login failed due to server error.", ex);
            request.setAttribute("error", "We could not process your login right now. Please try again.");
            forward(request, response, "login.jsp");
        }
    }
}
