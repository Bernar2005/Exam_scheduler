<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Sessions"/>
<!DOCTYPE html>
<html lang="${sessionScope.lang}">
<head>
    <%@ include file="fragments/head.jspf" %>
</head>
<body>
<%@ include file="fragments/navbar.jspf" %>
<main class="page-shell">
    <%@ include file="fragments/flash.jspf" %>

    <section class="section-card">
        <h2>
            <c:choose>
                <c:when test="${not empty editSession}"><fmt:message key="session.form.edit"/></c:when>
                <c:otherwise><fmt:message key="session.form.add"/></c:otherwise>
            </c:choose>
        </h2>
        <form action="${pageContext.request.contextPath}/sessions" method="post" class="inline-form">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <input type="hidden" name="action" value="${not empty editSession ? 'update' : 'create'}">
            <c:if test="${not empty editSession}">
                <input type="hidden" name="sessionId" value="${editSession.sessionId}">
            </c:if>
            <div>
                <label for="topicId"><fmt:message key="session.topic"/></label>
                <select id="topicId" name="topicId" required>
                    <option value="">--</option>
                    <c:forEach items="${topics}" var="topic">
                        <option value="${topic.topicId}"
                            ${not empty editSession && editSession.topicId == topic.topicId ? 'selected' : ''}>
                                ${topic.topicName} (${topic.subjectName})
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label for="scheduledDate"><fmt:message key="session.date"/></label>
                <input id="scheduledDate" type="date" name="scheduledDate" required
                       value="${not empty editSession ? editSession.scheduledDate : ''}">
            </div>
            <div>
                <label for="scheduledTime"><fmt:message key="session.time"/></label>
                <input id="scheduledTime" type="time" name="scheduledTime" required
                       value="${not empty editSession ? editSession.scheduledTime : ''}">
            </div>
            <div>
                <label for="duration"><fmt:message key="session.duration"/></label>
                <input id="duration" type="number" name="duration" min="10" max="480" required
                       value="${not empty editSession ? editSession.duration : 60}">
            </div>
            <c:if test="${not empty editSession}">
                <div>
                    <label for="status"><fmt:message key="session.status"/></label>
                    <select id="status" name="status">
                        <option value="planned" ${editSession.status == 'planned' ? 'selected' : ''}>
                            <fmt:message key="session.status.planned"/>
                        </option>
                        <option value="completed" ${editSession.status == 'completed' ? 'selected' : ''}>
                            <fmt:message key="session.status.completed"/>
                        </option>
                    </select>
                </div>
            </c:if>
            <button type="submit" class="btn btn-primary">
                <c:choose>
                    <c:when test="${not empty editSession}"><fmt:message key="common.update"/></c:when>
                    <c:otherwise><fmt:message key="common.save"/></c:otherwise>
                </c:choose>
            </button>
            <c:if test="${not empty editSession}">
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/sessions">
                    <fmt:message key="common.cancel"/>
                </a>
            </c:if>
        </form>
    </section>

    <section class="section-card">
        <h2><fmt:message key="session.list.title"/></h2>
        <c:choose>
            <c:when test="${empty sessions}">
                <p class="muted"><fmt:message key="common.noData"/></p>
            </c:when>
            <c:otherwise>
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th><fmt:message key="topic.subject"/></th>
                        <th><fmt:message key="session.topic"/></th>
                        <th><fmt:message key="session.date"/></th>
                        <th><fmt:message key="session.time"/></th>
                        <th><fmt:message key="session.duration"/></th>
                        <th><fmt:message key="session.status"/></th>
                        <th><fmt:message key="common.actions"/></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${sessions}" var="session">
                        <tr>
                            <td>${session.sessionId}</td>
                            <td>${session.subjectName}</td>
                            <td>${session.topicName}</td>
                            <td>${session.scheduledDate}</td>
                            <td>${session.scheduledTime}</td>
                            <td>${session.duration}</td>
                            <td>
                                <span class="status-pill ${session.status == 'completed' ? 'status-completed' : 'status-planned'}">
                                    ${session.status}
                                </span>
                            </td>
                            <td class="actions">
                                <a class="btn btn-small btn-secondary"
                                   href="${pageContext.request.contextPath}/sessions?editId=${session.sessionId}">
                                    <fmt:message key="common.edit"/>
                                </a>
                                <form action="${pageContext.request.contextPath}/sessions" method="post"
                                      onsubmit="return confirm('Delete this session?')">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="sessionId" value="${session.sessionId}">
                                    <button type="submit" class="btn btn-small btn-danger">
                                        <fmt:message key="common.delete"/>
                                    </button>
                                </form>
                                <c:if test="${session.status == 'planned'}">
                                    <form action="${pageContext.request.contextPath}/sessions" method="post">
                                        <input type="hidden" name="_csrf" value="${csrfToken}">
                                        <input type="hidden" name="action" value="complete">
                                        <input type="hidden" name="sessionId" value="${session.sessionId}">
                                        <button type="submit" class="btn btn-small btn-success">
                                            <fmt:message key="session.markCompleted"/>
                                        </button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
