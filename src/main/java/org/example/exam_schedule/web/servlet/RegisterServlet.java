package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.UserDao;
import org.example.exam_schedule.model.User;
import org.example.exam_schedule.util.PasswordUtil;
import org.example.exam_schedule.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/register")
public class RegisterServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(RegisterServlet.class.getName());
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
        forward(request, response, "register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        request.setAttribute("name", name);
        request.setAttribute("email", email);

        if (ValidationUtil.isBlank(name) || name.trim().length() < 2) {
            request.setAttribute("error", "Name must contain at least 2 characters.");
            forward(request, response, "register.jsp");
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("error", "Please provide a valid email address.");
            forward(request, response, "register.jsp");
            return;
        }
        if (!ValidationUtil.isValidPassword(password)) {
            request.setAttribute("error", "Password must be 8+ chars and include upper, lower, and numeric characters.");
            forward(request, response, "register.jsp");
            return;
        }
        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Password confirmation does not match.");
            forward(request, response, "register.jsp");
            return;
        }

        try {
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
            if (userDao.emailExists(normalizedEmail)) {
                request.setAttribute("error", "An account with this email already exists.");
                forward(request, response, "register.jsp");
                return;
            }

            User user = new User();
            user.setName(name.trim());
            user.setEmail(normalizedEmail);
            user.setPassword(PasswordUtil.hashPassword(password));
            user.setRole("student");

            userDao.create(user);

            setFlash(request, "success", "Registration successful. Please sign in.");
            redirect(request, response, "/login");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Registration failed due to server error.", ex);
            request.setAttribute("error", "Registration failed. Please try again.");
            forward(request, response, "register.jsp");
        }
    }
}
