<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Calendar"/>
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
        <div class="calendar-nav">
            <a class="btn btn-secondary"
               href="${pageContext.request.contextPath}/calendar?year=${prevYear}&month=${prevMonth}">
                <fmt:message key="calendar.prev"/>
            </a>
            <h2>${currentMonthLabel}</h2>
            <a class="btn btn-secondary"
               href="${pageContext.request.contextPath}/calendar?year=${nextYear}&month=${nextMonth}">
                <fmt:message key="calendar.next"/>
            </a>
        </div>

        <table class="calendar-table">
            <thead>
            <tr>
                <th><fmt:message key="calendar.sun"/></th>
                <th><fmt:message key="calendar.mon"/></th>
                <th><fmt:message key="calendar.tue"/></th>
                <th><fmt:message key="calendar.wed"/></th>
                <th><fmt:message key="calendar.thu"/></th>
                <th><fmt:message key="calendar.fri"/></th>
                <th><fmt:message key="calendar.sat"/></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${calendarDays}" var="day" varStatus="loop">
                <c:if test="${loop.index % 7 == 0}">
                    <tr>
                </c:if>
                <td class="calendar-cell ${day.inCurrentMonth ? '' : 'muted-day'}">
                    <div class="calendar-date">${day.date.dayOfMonth}</div>
                    <c:forEach items="${day.sessions}" var="session">
                        <div class="calendar-event ${session.status == 'completed' ? 'event-completed' : 'event-planned'}">
                                ${session.scheduledTime} ${session.topicName}
                        </div>
                    </c:forEach>
                </td>
                <c:if test="${loop.index % 7 == 6}">
                    </tr>
                </c:if>
            </c:forEach>
            </tbody>
        </table>
    </section>
</main>
</body>
</html>
