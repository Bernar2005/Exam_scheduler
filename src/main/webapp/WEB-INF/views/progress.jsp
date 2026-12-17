<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Progress"/>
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
        <h2><fmt:message key="progress.title"/></h2>
        <c:choose>
            <c:when test="${empty progressList}">
                <p class="muted"><fmt:message key="common.noData"/></p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${progressList}" var="progress">
                    <div class="progress-line">
                        <div class="progress-label">
                            <span>${progress.subjectName}</span>
                            <span><fmt:formatNumber value="${progress.completionPercentage}" maxFractionDigits="0"/>%</span>
                        </div>
                        <div class="progress-track">
                            <div class="progress-fill" style="width: ${progress.completionPercentage}%"></div>
                        </div>
                        <p class="muted">
                            <fmt:message key="progress.completedSessions"/>: ${progress.completedSessions}
                            |
                            <fmt:message key="progress.totalSessions"/>: ${progress.totalSessions}
                        </p>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="section-card">
        <table class="data-table">
            <thead>
            <tr>
                <th><fmt:message key="progress.subject"/></th>
                <th><fmt:message key="progress.completion"/></th>
                <th><fmt:message key="progress.completedSessions"/></th>
                <th><fmt:message key="progress.totalSessions"/></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${progressList}" var="progress">
                <tr>
                    <td>${progress.subjectName}</td>
                    <td><fmt:formatNumber value="${progress.completionPercentage}" maxFractionDigits="0"/>%</td>
                    <td>${progress.completedSessions}</td>
                    <td>${progress.totalSessions}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>
</main>
</body>
</html>
