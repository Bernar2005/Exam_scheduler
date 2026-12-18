package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.SubjectDao;
import org.example.exam_schedule.model.SessionUser;
import org.example.exam_schedule.model.Subject;
import org.example.exam_schedule.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/subjects")
public class SubjectServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(SubjectServlet.class.getName());
    private final SubjectDao subjectDao = new SubjectDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SessionUser currentUser = getSessionUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return;
        }

        moveFlashToRequest(request);
        request.setAttribute("currentPath", "/subjects");
        request.setAttribute("subjects", subjectDao.findByUserId(currentUser.getUserId()));

        Integer editId = ValidationUtil.parsePositiveInteger(request.getParameter("editId"));
        if (editId != null) {
            Optional<Subject> editSubject = subjectDao.findByIdAndUserId(editId, currentUser.getUserId());
            editSubject.ifPresent(subject -> request.setAttribute("editSubject", subject));
        }

        forward(request, response, "subjects.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUser currentUser = getSessionUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return;
        }

        String action = request.getParameter("action");
        try {
            if ("create".equalsIgnoreCase(action)) {
                createSubject(request, currentUser);
            } else if ("update".equalsIgnoreCase(action)) {
                updateSubject(request, currentUser);
            } else if ("delete".equalsIgnoreCase(action)) {
                deleteSubject(request, currentUser);
            } else {
                setFlash(request, "error", "Unsupported subject action.");
            }
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Subject action failed.", ex);
            setFlash(request, "error", "Could not complete the subject operation.");
        }
        redirect(request, response, "/subjects");
    }

    private void createSubject(HttpServletRequest request, SessionUser currentUser) {
        String subjectName = request.getParameter("subjectName");
        if (ValidationUtil.isBlank(subjectName) || subjectName.trim().length() < 2) {
            setFlash(request, "error", "Subject name must contain at least 2 characters.");
            return;
        }

        Subject subject = new Subject();
        subject.setUserId(currentUser.getUserId());
        subject.setSubjectName(subjectName.trim());
        subjectDao.create(subject);
        setFlash(request, "success", "Subject added successfully.");
    }

    private void updateSubject(HttpServletRequest request, SessionUser currentUser) {
        Integer subjectId = ValidationUtil.parsePositiveInteger(request.getParameter("subjectId"));
        String subjectName = request.getParameter("subjectName");
        if (subjectId == null || ValidationUtil.isBlank(subjectName) || subjectName.trim().length() < 2) {
            setFlash(request, "error", "Please provide valid subject details.");
            return;
        }

        Subject subject = new Subject();
        subject.setSubjectId(subjectId);
        subject.setUserId(currentUser.getUserId());
        subject.setSubjectName(subjectName.trim());
        boolean updated = subjectDao.update(subject);
        setFlash(request, updated ? "success" : "error",
                updated ? "Subject updated successfully." : "Subject not found.");
    }

    private void deleteSubject(HttpServletRequest request, SessionUser currentUser) {
        Integer subjectId = ValidationUtil.parsePositiveInteger(request.getParameter("subjectId"));
        if (subjectId == null) {
            setFlash(request, "error", "Invalid subject id.");
            return;
        }
        boolean deleted = subjectDao.delete(subjectId, currentUser.getUserId());
        setFlash(request, deleted ? "success" : "error",
                deleted ? "Subject deleted." : "Subject not found.");
    }
}
