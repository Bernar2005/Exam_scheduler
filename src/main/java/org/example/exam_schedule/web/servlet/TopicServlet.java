package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.SubjectDao;
import org.example.exam_schedule.dao.TopicDao;
import org.example.exam_schedule.model.SessionUser;
import org.example.exam_schedule.model.Topic;
import org.example.exam_schedule.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/topics")
public class TopicServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(TopicServlet.class.getName());
    private final TopicDao topicDao = new TopicDao();
    private final SubjectDao subjectDao = new SubjectDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SessionUser currentUser = getSessionUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return;
        }

        moveFlashToRequest(request);
        request.setAttribute("currentPath", "/topics");
        request.setAttribute("topics", topicDao.findByUserId(currentUser.getUserId()));
        request.setAttribute("subjects", subjectDao.findByUserId(currentUser.getUserId()));

        Integer editId = ValidationUtil.parsePositiveInteger(request.getParameter("editId"));
        if (editId != null) {
            Optional<Topic> editTopic = topicDao.findByIdAndUserId(editId, currentUser.getUserId());
            editTopic.ifPresent(topic -> request.setAttribute("editTopic", topic));
        }

        forward(request, response, "topics.jsp");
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
                createTopic(request, currentUser);
            } else if ("update".equalsIgnoreCase(action)) {
                updateTopic(request, currentUser);
            } else if ("delete".equalsIgnoreCase(action)) {
                deleteTopic(request, currentUser);
            } else {
                setFlash(request, "error", "Unsupported topic action.");
            }
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Topic action failed.", ex);
            setFlash(request, "error", "Could not complete the topic operation.");
        }
        redirect(request, response, "/topics");
    }

    private void createTopic(HttpServletRequest request, SessionUser currentUser) {
        Integer subjectId = ValidationUtil.parsePositiveInteger(request.getParameter("subjectId"));
        String topicName = request.getParameter("topicName");
        Integer estimatedTime = ValidationUtil.parsePositiveInteger(request.getParameter("estimatedTime"));

        if (subjectId == null || estimatedTime == null || ValidationUtil.isBlank(topicName) || topicName.trim().length() < 2) {
            setFlash(request, "error", "Please provide valid topic details.");
            return;
        }
        if (subjectDao.findByIdAndUserId(subjectId, currentUser.getUserId()).isEmpty()) {
            setFlash(request, "error", "Selected subject is invalid.");
            return;
        }

        Topic topic = new Topic();
        topic.setSubjectId(subjectId);
        topic.setTopicName(topicName.trim());
        topic.setEstimatedTime(estimatedTime);
        int createdId = topicDao.create(topic, currentUser.getUserId());
        setFlash(request, createdId > 0 ? "success" : "error",
                createdId > 0 ? "Topic added successfully." : "Topic could not be created.");
    }

    private void updateTopic(HttpServletRequest request, SessionUser currentUser) {
        Integer topicId = ValidationUtil.parsePositiveInteger(request.getParameter("topicId"));
        Integer subjectId = ValidationUtil.parsePositiveInteger(request.getParameter("subjectId"));
        String topicName = request.getParameter("topicName");
        Integer estimatedTime = ValidationUtil.parsePositiveInteger(request.getParameter("estimatedTime"));

        if (topicId == null || subjectId == null || estimatedTime == null
                || ValidationUtil.isBlank(topicName) || topicName.trim().length() < 2) {
            setFlash(request, "error", "Please provide valid topic details.");
            return;
        }
        if (subjectDao.findByIdAndUserId(subjectId, currentUser.getUserId()).isEmpty()) {
            setFlash(request, "error", "Selected subject is invalid.");
            return;
        }

        Topic topic = new Topic();
        topic.setTopicId(topicId);
        topic.setSubjectId(subjectId);
        topic.setTopicName(topicName.trim());
        topic.setEstimatedTime(estimatedTime);

        boolean updated = topicDao.update(topic, currentUser.getUserId());
        setFlash(request, updated ? "success" : "error",
                updated ? "Topic updated successfully." : "Topic not found.");
    }

    private void deleteTopic(HttpServletRequest request, SessionUser currentUser) {
        Integer topicId = ValidationUtil.parsePositiveInteger(request.getParameter("topicId"));
        if (topicId == null) {
            setFlash(request, "error", "Invalid topic id.");
            return;
        }
        boolean deleted = topicDao.delete(topicId, currentUser.getUserId());
        setFlash(request, deleted ? "success" : "error",
                deleted ? "Topic deleted." : "Topic not found.");
    }
}
