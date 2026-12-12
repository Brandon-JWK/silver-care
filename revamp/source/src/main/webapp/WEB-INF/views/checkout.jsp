<%@ page pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<fmt:setLocale value="en_SG"/>
<c:set var="bookingPage" value="${true}" scope="request"/>
<c:set var="bookingStep" value="2"/>
<%@ include file="../../includes/header.jsp" %>
<%@ include file="../../includes/navbar.jsp" %>

<main class="booking-flow">
    <%@ include file="bookingSteps.jspf" %>
    <header class="booking-heading">
        <h1>Checkout</h1>
        <p>Review the total and add a preferred visit time.</p>
    </header>
    <c:if test="${not empty checkoutError}">
        <div class="booking-notice is-error" id="checkout-error" role="alert" tabindex="-1" data-focus-on-load>
            <strong>Check your booking</strong>
            <p><c:out value="${checkoutError}"/></p>
        </div>
    </c:if>

    <div class="booking-grid checkout-grid">
        <section class="booking-panel booking-summary">
            <h2>Booking summary</h2>
            <ul class="checkout-services">
                <c:forEach var="item" items="${items}">
                    <li><c:out value="${item.serviceName}"/></li>
                </c:forEach>
            </ul>
            <dl class="booking-totals">
                <div><dt>Subtotal</dt><dd>S$<fmt:formatNumber value="${subtotal}" pattern="#,##0.00"/></dd></div>
                <div><dt>Discount</dt><dd><c:if test="${discount > 0}">&minus;</c:if>S$<fmt:formatNumber value="${discount}" pattern="#,##0.00"/></dd></div>
                <div><dt>GST (9%)</dt><dd>S$<fmt:formatNumber value="${gst}" pattern="#,##0.00"/></dd></div>
                <div class="booking-total"><dt>Total</dt><dd id="checkout-total">S$<fmt:formatNumber value="${total}" pattern="#,##0.00"/></dd></div>
            </dl>

            <form class="booking-promo" method="post" action="<c:url value='/booking/applyPromo'/>">
                <label for="promo-code">Promo code <span>(optional)</span></label>
                <div>
                    <input id="promo-code" name="promoCode" maxlength="30" autocomplete="off"
                           value="<c:out value='${sessionScope.promoCode}'/>"/>
                    <button class="booking-button" type="submit">Apply</button>
                </div>
            </form>
            <c:if test="${not empty promoError}">
                <p class="booking-notice is-error" role="alert"><c:out value="${promoError}"/></p>
            </c:if>
            <c:if test="${not empty promo}">
                <p class="booking-notice is-success" role="status">Applied <strong><c:out value="${promo.promoCode}"/></strong></p>
            </c:if>
        </section>

        <section class="booking-panel booking-details">
            <h2>Visit details</h2>
            <form method="post" action="<c:url value='/booking/checkout'/>" data-booking-form>
                <input type="hidden" name="bookingId" value="<c:out value='${bookingId}'/>"/>
                <p id="visit-help">Enter a date and time in Singapore time, or leave both blank to arrange later.</p>
                <div class="booking-fields">
                    <div>
                        <label for="visit-date">Visit date</label>
                        <input id="visit-date" type="date" name="scheduledDate" min="${earliestDate}"
                               aria-describedby="visit-help" value="<c:out value='${draftDate}'/>"/>
                    </div>
                    <div>
                        <label for="visit-time">Visit time</label>
                        <input id="visit-time" type="time" name="scheduledTime"
                               aria-describedby="visit-help" value="<c:out value='${draftTime}'/>"/>
                    </div>
                    <div class="booking-remarks">
                        <label for="visit-remarks">Remarks <span>(optional)</span></label>
                        <textarea id="visit-remarks" name="remarks" rows="3" maxlength="255"><c:out value="${draftRemarks}"/></textarea>
                    </div>
                </div>

                <div class="booking-actions">
                    <button type="submit" class="booking-button is-primary" data-confirm>Confirm booking and pay later</button>
                    <button type="submit" class="booking-button" formaction="<c:url value='/booking/payStripe'/>">Pay by card with Stripe</button>
                    <a class="booking-link" href="<c:url value='/booking/viewCart.jsp'/>">Back to cart</a>
                </div>
            </form>
        </section>
    </div>
</main>
<script defer src="<c:url value='/assets/js/booking.js'/>"></script>

<%@ include file="../../includes/footer.jsp" %>
