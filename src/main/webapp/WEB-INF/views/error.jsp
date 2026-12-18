<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Error"/>
<!DOCTYPE html>
<html lang="${sessionScope.lang}">
<head>
    <%@ include file="fragments/head.jspf" %>
</head>
<body>
<main class="page-shell">
    <section class="section-card error-card">
        <h1><fmt:message key="error.title"/></h1>
        <p>${not empty errorMessage ? errorMessage : ''}</p>
        <p><fmt:message key="error.message"/></p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/dashboard">
            <fmt:message key="error.back"/>
        </a>
    </section>
</main>
</body>
</html>
