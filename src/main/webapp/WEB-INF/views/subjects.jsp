<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Subjects"/>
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
                <c:when test="${not empty editSubject}"><fmt:message key="subject.form.edit"/></c:when>
                <c:otherwise><fmt:message key="subject.form.add"/></c:otherwise>
            </c:choose>
        </h2>
        <form action="${pageContext.request.contextPath}/subjects" method="post" class="inline-form">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <input type="hidden" name="action" value="${not empty editSubject ? 'update' : 'create'}">
            <c:if test="${not empty editSubject}">
                <input type="hidden" name="subjectId" value="${editSubject.subjectId}">
            </c:if>
            <div class="field-grow">
                <label for="subjectName"><fmt:message key="subject.name"/></label>
                <input id="subjectName" type="text" name="subjectName" required minlength="2" maxlength="120"
                       value="${not empty editSubject ? editSubject.subjectName : ''}">
            </div>
            <button type="submit" class="btn btn-primary">
                <c:choose>
                    <c:when test="${not empty editSubject}"><fmt:message key="common.update"/></c:when>
                    <c:otherwise><fmt:message key="common.save"/></c:otherwise>
                </c:choose>
            </button>
            <c:if test="${not empty editSubject}">
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/subjects">
                    <fmt:message key="common.cancel"/>
                </a>
            </c:if>
        </form>
    </section>

    <section class="section-card">
        <h2><fmt:message key="subject.list.title"/></h2>
        <c:choose>
            <c:when test="${empty subjects}">
                <p class="muted"><fmt:message key="common.noData"/></p>
            </c:when>
            <c:otherwise>
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th><fmt:message key="subject.name"/></th>
                        <th><fmt:message key="common.actions"/></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${subjects}" var="subject">
                        <tr>
                            <td>${subject.subjectId}</td>
                            <td>${subject.subjectName}</td>
                            <td class="actions">
                                <a class="btn btn-small btn-secondary"
                                   href="${pageContext.request.contextPath}/subjects?editId=${subject.subjectId}">
                                    <fmt:message key="common.edit"/>
                                </a>
                                <form action="${pageContext.request.contextPath}/subjects" method="post"
                                      onsubmit="return confirm('Delete this subject?')">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="subjectId" value="${subject.subjectId}">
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
