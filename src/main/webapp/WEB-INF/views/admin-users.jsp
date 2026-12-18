<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Admin Users"/>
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
        <h2><fmt:message key="admin.users.title"/></h2>
        <p><fmt:message key="admin.totalUsers"/>: <strong>${userCount}</strong></p>

        <c:choose>
            <c:when test="${empty users}">
                <p class="muted"><fmt:message key="common.noData"/></p>
            </c:when>
            <c:otherwise>
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th><fmt:message key="auth.name"/></th>
                        <th><fmt:message key="auth.email"/></th>
                        <th><fmt:message key="admin.role"/></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${users}" var="user">
                        <tr>
                            <td>${user.userId}</td>
                            <td>${user.name}</td>
                            <td>${user.email}</td>
                            <td>${user.role}</td>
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
