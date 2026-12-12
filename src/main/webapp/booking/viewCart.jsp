<%@ page pageEncoding="UTF-8" import="dao.CartDao, models.Service, models.Client, java.math.BigDecimal, java.util.List" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%
    Client loggedInClient = (Client) session.getAttribute("client");
    if (loggedInClient == null) {
        response.sendRedirect(request.getContextPath() + "/client/clientLogin.jsp");
        return;
    }
    List<Service> cart = new CartDao().getCartItems(loggedInClient.getClientId());
    BigDecimal cartSubtotal = cart.stream().map(item -> BigDecimal.valueOf(item.getPrice()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    request.setAttribute("cart", cart);
    request.setAttribute("cartSubtotal", cartSubtotal);
    request.setAttribute("bookingPage", true);
%>
<fmt:setLocale value="en_SG"/>
<c:set var="bookingStep" value="1"/>
<%@ include file="../includes/header.jsp" %>
<%@ include file="../includes/navbar.jsp" %>

<main class="booking-flow">
    <%@ include file="../WEB-INF/views/bookingSteps.jspf" %>
    <header class="booking-heading">
        <h1>Your cart</h1>
    </header>
    <c:choose>
        <c:when test="${empty cart}">
            <section class="booking-panel booking-empty">
                <h2>Your cart is empty</h2>
                <p>Browse care services to add a visit.</p>
                <a class="booking-button is-primary" href="<c:url value='/public/serviceCategories.jsp'/>">Browse services</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="booking-grid">
                <section class="booking-panel">
                    <h2>Selected services</h2>
                    <ul class="booking-items">
                        <c:forEach var="item" items="${cart}">
                            <c:url var="removeItem" value="/CartController">
                                <c:param name="action" value="remove"/>
                                <c:param name="detailId" value="${item.detailId}"/>
                            </c:url>
                            <li class="booking-item">
                                <div>
                                    <h3><c:out value="${item.serviceName}"/></h3>
                                    <c:if test="${not empty item.serviceDesc}"><p><c:out value="${item.serviceDesc}"/></p></c:if>
                                </div>
                                <div class="booking-item-action">
                                    <strong>S$<fmt:formatNumber value="${item.price}" pattern="#,##0.00"/></strong>
                                    <a class="booking-button is-danger" href="<c:out value='${removeItem}'/>"
                                       aria-label="Remove <c:out value='${item.serviceName}'/>">Remove</a>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                    <a class="booking-link" href="<c:url value='/public/serviceCategories.jsp'/>">Browse more services</a>
                </section>
                <section class="booking-panel booking-summary">
                    <h2>Booking summary</h2>
                    <dl class="booking-totals">
                        <div class="booking-total">
                            <dt>Subtotal before GST</dt>
                            <dd>S$<fmt:formatNumber value="${cartSubtotal}" pattern="#,##0.00"/></dd>
                        </div>
                    </dl>
                    <p>GST and any discount are shown at checkout.</p>
                    <a class="booking-button is-primary" href="<c:url value='/booking/checkout'/>">Continue to checkout</a>
                </section>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="../includes/footer.jsp" %>
