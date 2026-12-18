package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.SessionDao;
import org.example.exam_schedule.dao.SubjectDao;
import org.example.exam_schedule.dao.TopicDao;
import org.example.exam_schedule.model.SessionUser;
import org.example.exam_schedule.model.StudySession;
import org.example.exam_schedule.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/sessions")
public class SessionServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(SessionServlet.class.getName());
    private final SessionDao sessionDao = new SessionDao();
    private final SubjectDao subjectDao = new SubjectDao();
    private final TopicDao topicDao = new TopicDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SessionUser currentUser = getSessionUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return;
        }

        moveFlashToRequest(request);
        request.setAttribute("currentPath", "/sessions");
        request.setAttribute("sessions", sessionDao.findByUserId(currentUser.getUserId()));
        request.setAttribute("subjects", subjectDao.findByUserId(currentUser.getUserId()));
        request.setAttribute("topics", topicDao.findByUserId(currentUser.getUserId()));

        Integer editId = ValidationUtil.parsePositiveInteger(request.getParameter("editId"));
        if (editId != null) {
            Optional<StudySession> editSession = sessionDao.findByIdAndUserId(editId, currentUser.getUserId());
            editSession.ifPresent(session -> request.setAttribute("editSession", session));
        }

        forward(request, response, "sessions.jsp");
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
                createSession(request, currentUser);
            } else if ("update".equalsIgnoreCase(action)) {
                updateSession(request, currentUser);
            } else if ("delete".equalsIgnoreCase(action)) {
                deleteSession(request, currentUser);
            } else if ("complete".equalsIgnoreCase(action)) {
                completeSession(request, currentUser);
            } else {
                setFlash(request, "error", "Unsupported session action.");
            }
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Session action failed.", ex);
            setFlash(request, "error", "Could not complete the session operation.");
        }
        redirect(request, response, "/sessions");
    }

    private void createSession(HttpServletRequest request, SessionUser currentUser) {
        StudySession session = parseSessionInput(request, null);
        if (session == null) {
            return;
        }
        if (topicDao.findByIdAndUserId(session.getTopicId(), currentUser.getUserId()).isEmpty()) {
            setFlash(request, "error", "Selected topic is invalid.");
            return;
        }
        session.setStatus("planned");
        int createdId = sessionDao.create(session, currentUser.getUserId());
        setFlash(request, createdId > 0 ? "success" : "error",
                createdId > 0 ? "Session scheduled successfully." : "Session could not be created.");
    }

    private void updateSession(HttpServletRequest request, SessionUser currentUser) {
        Integer sessionId = ValidationUtil.parsePositiveInteger(request.getParameter("sessionId"));
        if (sessionId == null) {
            setFlash(request, "error", "Invalid session id.");
            return;
        }

        StudySession session = parseSessionInput(request, sessionId);
        if (session == null) {
            return;
        }
        String status = request.getParameter("status");
        if (!"planned".equalsIgnoreCase(status) && !"completed".equalsIgnoreCase(status)) {
            setFlash(request, "error", "Session status must be planned or completed.");
            return;
        }
        if (topicDao.findByIdAndUserId(session.getTopicId(), currentUser.getUserId()).isEmpty()) {
            setFlash(request, "error", "Selected topic is invalid.");
            return;
        }
        session.setStatus(status.toLowerCase());
        boolean updated = sessionDao.update(session, currentUser.getUserId());
        setFlash(request, updated ? "success" : "error",
                updated ? "Session updated." : "Session not found.");
    }

    private void deleteSession(HttpServletRequest request, SessionUser currentUser) {
        Integer sessionId = ValidationUtil.parsePositiveInteger(request.getParameter("sessionId"));
        if (sessionId == null) {
            setFlash(request, "error", "Invalid session id.");
            return;
        }
        boolean deleted = sessionDao.delete(sessionId, currentUser.getUserId());
        setFlash(request, deleted ? "success" : "error",
                deleted ? "Session deleted." : "Session not found.");
    }

    private void completeSession(HttpServletRequest request, SessionUser currentUser) {
        Integer sessionId = ValidationUtil.parsePositiveInteger(request.getParameter("sessionId"));
        if (sessionId == null) {
            setFlash(request, "error", "Invalid session id.");
            return;
        }
        boolean completed = sessionDao.markCompleted(sessionId, currentUser.getUserId());
        setFlash(request, completed ? "success" : "error",
                completed ? "Session marked as completed." : "Session not found.");
    }

    private StudySession parseSessionInput(HttpServletRequest request, Integer sessionId) {
        Integer topicId = ValidationUtil.parsePositiveInteger(request.getParameter("topicId"));
        LocalDate scheduledDate = ValidationUtil.parseDate(request.getParameter("scheduledDate"));
        LocalTime scheduledTime = ValidationUtil.parseTime(request.getParameter("scheduledTime"));
        Integer duration = ValidationUtil.parsePositiveInteger(request.getParameter("duration"));

        if (topicId == null || scheduledDate == null || scheduledTime == null || duration == null) {
            setFlash(request, "error", "Please provide valid topic, date, time, and duration.");
            return null;
        }
        if (scheduledDate.isBefore(LocalDate.now().minusDays(1))) {
            setFlash(request, "error", "Scheduled date is not valid.");
            return null;
        }

        StudySession session = new StudySession();
        if (sessionId != null) {
            session.setSessionId(sessionId);
        }
        session.setTopicId(topicId);
        session.setScheduledDate(scheduledDate);
        session.setScheduledTime(scheduledTime);
        session.setDuration(duration);
        return session;
    }
}
