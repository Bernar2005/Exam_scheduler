<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Login"/>
<!DOCTYPE html>
<html lang="${sessionScope.lang}">
<head>
    <%@ include file="fragments/head.jspf" %>
</head>
<body class="auth-body">
<main class="auth-container">
    <section class="auth-card">
        <h1><fmt:message key="auth.login.title"/></h1>
        <p class="muted"><fmt:message key="app.subtitle"/></p>

        <%@ include file="fragments/flash.jspf" %>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post" class="form-grid">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <label><fmt:message key="auth.email"/></label>
            <input type="email" name="email" value="${email}" required maxlength="190">

            <label><fmt:message key="auth.password"/></label>
            <input type="password" name="password" required minlength="8">

            <button class="btn btn-primary" type="submit"><fmt:message key="auth.loginButton"/></button>
        </form>
        <a class="auth-link" href="${pageContext.request.contextPath}/register">
            <fmt:message key="auth.switchToRegister"/>
        </a>
        <a class="auth-link" href="${pageContext.request.contextPath}/docs/index.html">Swagger API Explorer</a>
    </section>
</main>
</body>
</html>
