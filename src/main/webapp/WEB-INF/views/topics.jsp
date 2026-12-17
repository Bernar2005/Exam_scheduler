<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Topics"/>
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
                <c:when test="${not empty editTopic}"><fmt:message key="topic.form.edit"/></c:when>
                <c:otherwise><fmt:message key="topic.form.add"/></c:otherwise>
            </c:choose>
        </h2>
        <form action="${pageContext.request.contextPath}/topics" method="post" class="inline-form">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <input type="hidden" name="action" value="${not empty editTopic ? 'update' : 'create'}">
            <c:if test="${not empty editTopic}">
                <input type="hidden" name="topicId" value="${editTopic.topicId}">
            </c:if>
            <div class="field-grow">
                <label for="topicName"><fmt:message key="topic.name"/></label>
                <input id="topicName" type="text" name="topicName" required minlength="2" maxlength="160"
                       value="${not empty editTopic ? editTopic.topicName : ''}">
            </div>
            <div>
                <label for="subjectId"><fmt:message key="topic.subject"/></label>
                <select id="subjectId" name="subjectId" required>
                    <option value="">--</option>
                    <c:forEach items="${subjects}" var="subject">
                        <option value="${subject.subjectId}"
                            ${not empty editTopic && editTopic.subjectId == subject.subjectId ? 'selected' : ''}>
                                ${subject.subjectName}
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label for="estimatedTime"><fmt:message key="topic.estimatedTime"/></label>
                <input id="estimatedTime" type="number" name="estimatedTime" min="5" max="600" required
                       value="${not empty editTopic ? editTopic.estimatedTime : 30}">
            </div>
            <button type="submit" class="btn btn-primary">
                <c:choose>
                    <c:when test="${not empty editTopic}"><fmt:message key="common.update"/></c:when>
                    <c:otherwise><fmt:message key="common.save"/></c:otherwise>
                </c:choose>
            </button>
            <c:if test="${not empty editTopic}">
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/topics">
                    <fmt:message key="common.cancel"/>
                </a>
            </c:if>
        </form>
    </section>

    <section class="section-card">
        <h2><fmt:message key="topic.list.title"/></h2>
        <c:choose>
            <c:when test="${empty topics}">
                <p class="muted"><fmt:message key="common.noData"/></p>
            </c:when>
            <c:otherwise>
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th><fmt:message key="topic.subject"/></th>
                        <th><fmt:message key="topic.name"/></th>
                        <th><fmt:message key="topic.estimatedTime"/></th>
                        <th><fmt:message key="common.actions"/></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${topics}" var="topic">
                        <tr>
                            <td>${topic.topicId}</td>
                            <td>${topic.subjectName}</td>
                            <td>${topic.topicName}</td>
                            <td>${topic.estimatedTime}</td>
                            <td class="actions">
                                <a class="btn btn-small btn-secondary"
                                   href="${pageContext.request.contextPath}/topics?editId=${topic.topicId}">
                                    <fmt:message key="common.edit"/>
                                </a>
                                <form action="${pageContext.request.contextPath}/topics" method="post"
                                      onsubmit="return confirm('Delete this topic?')">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="topicId" value="${topic.topicId}">
                                    <button type="submit" class="btn btn-small btn-danger">
                                        <fmt:message key="common.delete"/>
                                    </button>
                                </form>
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
