<%@ page pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<fmt:setLocale value="en_SG"/>
<c:set var="bookingPage" value="${true}" scope="request"/>
<c:set var="bookingStep" value="3"/>
<%@ include file="../../includes/header.jsp" %>
<%@ include file="../../includes/navbar.jsp" %>

<main class="booking-flow booking-confirmation">
    <%@ include file="bookingSteps.jspf" %>
    <section class="booking-panel confirmation-panel">
        <span class="confirmation-mark" aria-hidden="true">&#10003;</span>
        <h1>Booking confirmed</h1>
        <dl class="booking-totals">
            <div><dt>Booking reference</dt><dd>#<c:out value="${bookingId}"/></dd></div>
            <div>
                <dt>Visit</dt>
                <dd>
                    <c:choose>
                        <c:when test="${not empty visitDate}"><c:out value="${visitDate}"/><br><c:out value="${visitTime}"/> (SGT)</c:when>
                        <c:otherwise>To be arranged</c:otherwise>
                    </c:choose>
                </dd>
            </div>
            <c:if test="${total ne null}">
                <div class="booking-total"><dt>Booking total</dt><dd>S$<fmt:formatNumber value="${total}" pattern="#,##0.00"/></dd></div>
            </c:if>
        </dl>
        <div class="booking-actions">
            <a class="booking-button is-primary" href="<c:url value='/client/clientBookings.jsp'/>">View my bookings</a>
            <a class="booking-link" href="<c:url value='/client/clientDashboard.jsp'/>">Return to dashboard</a>
        </div>
    </section>
</main>

<%@ include file="../../includes/footer.jsp" %>
