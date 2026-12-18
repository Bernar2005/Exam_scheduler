<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Dashboard"/>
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
        <h2><fmt:message key="dashboard.welcome"/>, ${sessionScope.currentUser.name}</h2>
        <p class="muted"><fmt:message key="dashboard.overview"/></p>
        <div class="metric-grid">
            <article class="metric-card">
                <h3>${subjectCount}</h3>
                <p><fmt:message key="dashboard.subjectsCount"/></p>
            </article>
            <article class="metric-card">
                <h3>${topicCount}</h3>
                <p><fmt:message key="dashboard.topicsCount"/></p>
            </article>
            <article class="metric-card">
                <h3>${sessionCount}</h3>
                <p><fmt:message key="dashboard.sessionsCount"/></p>
            </article>
            <article class="metric-card">
                <h3>${dashboardData.streakDays}</h3>
                <p><fmt:message key="dashboard.streakDays"/></p>
            </article>
        </div>
    </section>

    <section class="section-grid section-grid-double">
        <article class="section-card">
            <h2><fmt:message key="dashboard.upcomingSessions"/></h2>
            <c:choose>
                <c:when test="${empty dashboardData.upcomingSessions}">
                    <p class="muted"><fmt:message key="dashboard.noUpcoming"/></p>
                </c:when>
                <c:otherwise>
                    <ul class="list-clean">
                        <c:forEach items="${dashboardData.upcomingSessions}" var="session">
                            <li class="list-item">
                                <div>
                                    <strong>${session.topicName}</strong>
                                    <span>${session.subjectName}</span>
                                </div>
                                <div class="right-align">
                                    <span>${session.scheduledDate}</span>
                                    <span>${session.scheduledTime} | ${session.duration} <fmt:message key="common.minutes"/></span>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </article>

        <article class="section-card">
            <h2><fmt:message key="dashboard.progressBySubject"/></h2>
            <c:choose>
                <c:when test="${empty dashboardData.progressSummaries}">
                    <p class="muted"><fmt:message key="common.noData"/></p>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${dashboardData.progressSummaries}" var="item">
                        <div class="progress-line">
                            <div class="progress-label">
                                <span>${item.subjectName}</span>
                                <span><fmt:formatNumber value="${item.completionPercentage}" maxFractionDigits="0"/>%</span>
                            </div>
                            <div class="progress-track">
                                <div class="progress-fill" style="width: ${item.completionPercentage}%"></div>
                            </div>
                        </div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </article>
    </section>

    <section class="section-grid section-grid-double">
        <article class="section-card">
            <h2><fmt:message key="dashboard.weeklySummary"/></h2>
            <div class="chart-wrap">
                <c:forEach items="${dashboardData.weeklyStudyHours}" var="hour">
                    <div class="bar-group">
                        <div class="bar"
                             style="height: ${maxWeeklyMinutes > 0 ? (hour.minutesStudied * 100 / maxWeeklyMinutes) : 0}%"></div>
                        <span class="bar-value">${hour.minutesStudied}</span>
                        <span class="bar-label">${hour.dayLabel}</span>
                    </div>
                </c:forEach>
            </div>
            <p class="muted">
                <fmt:message key="dashboard.weeklyTarget"/>: ${dashboardData.weeklyTargetMinutes}
                <fmt:message key="common.minutes"/>
            </p>
        </article>

        <article class="section-card">
            <h2><fmt:message key="dashboard.weakAreas"/></h2>
            <c:choose>
                <c:when test="${empty dashboardData.weakTopics}">
                    <p class="muted"><fmt:message key="dashboard.noWeakAreas"/></p>
                </c:when>
                <c:otherwise>
                    <ul class="list-clean">
                        <c:forEach items="${dashboardData.weakTopics}" var="weakTopic">
                            <li class="list-item">
                                <div>
                                    <strong>${weakTopic.topicName}</strong>
                                    <span>${weakTopic.subjectName}</span>
                                </div>
                                <div class="right-align">
                                    <span><fmt:formatNumber value="${weakTopic.completionPercentage}" maxFractionDigits="0"/>%</span>
                                    <span>${weakTopic.completedSessions}/${weakTopic.totalSessions}</span>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
            <h3><fmt:message key="dashboard.badges"/></h3>
            <c:choose>
                <c:when test="${empty dashboardData.badges}">
                    <p class="muted"><fmt:message key="dashboard.noBadges"/></p>
                </c:when>
                <c:otherwise>
                    <div class="badge-wrap">
                        <c:forEach items="${dashboardData.badges}" var="badge">
                            <span class="badge">${badge}</span>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </article>
    </section>
</main>
</body>
</html>
