<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Register"/>
<!DOCTYPE html>
<html lang="${sessionScope.lang}">
<head>
    <%@ include file="fragments/head.jspf" %>
</head>
<body class="auth-body">
<main class="auth-container">
    <section class="auth-card">
        <h1><fmt:message key="auth.register.title"/></h1>
        <p class="muted"><fmt:message key="app.subtitle"/></p>

        <%@ include file="fragments/flash.jspf" %>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/register" method="post" class="form-grid">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <label><fmt:message key="auth.name"/></label>
            <input type="text" name="name" value="${name}" required maxlength="120" minlength="2">

            <label><fmt:message key="auth.email"/></label>
            <input type="email" name="email" value="${email}" required maxlength="190">

            <label><fmt:message key="auth.password"/></label>
            <input type="password" name="password" required minlength="8"
                   pattern="(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}">

            <label><fmt:message key="auth.confirmPassword"/></label>
            <input type="password" name="confirmPassword" required minlength="8">
            <p class="muted"><fmt:message key="auth.defaultRoleHint"/></p>

            <button class="btn btn-primary" type="submit"><fmt:message key="auth.registerButton"/></button>
        </form>
        <a class="auth-link" href="${pageContext.request.contextPath}/login">
            <fmt:message key="auth.switchToLogin"/>
        </a>
    </section>
</main>
</body>
</html>
