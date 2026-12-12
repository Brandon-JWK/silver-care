package controllers;

import dao.BookingDao;
import dao.CartDao;
import dao.PromotionDao;
import models.BookingSchedule;
import models.Client;
import models.PriceSummary;
import models.Promotion;
import models.Service;
import services.PayLaterCheckout;
import util.PricingUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@WebServlet({"/booking/checkout", "/booking/checkout.jsp"})
public class CheckoutController extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CartDao carts = new CartDao();
    private final BookingDao bookings = new BookingDao();
    private final PromotionDao promotions = new PromotionDao();
    private final PayLaterCheckout checkout = new PayLaterCheckout();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Client client = requireClient(request, response);
        if (client == null) return;

        HttpSession session = request.getSession(false);
        request.setAttribute("promoError", session.getAttribute("promoError"));
        session.removeAttribute("promoError");
        showCheckout(request, response, client.getClientId());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Client client = requireClient(request, response);
        if (client == null) return;

        String date = value(request, "scheduledDate");
        String time = value(request, "scheduledTime");
        String remarks = value(request, "remarks");
        request.setAttribute("draftDate", date);
        request.setAttribute("draftTime", time);
        request.setAttribute("draftRemarks", remarks);

        int bookingId;
        try {
            bookingId = Integer.parseInt(value(request, "bookingId"));
        } catch (NumberFormatException ex) {
            showError(request, response, client.getClientId(), HttpServletResponse.SC_BAD_REQUEST,
                    "Refresh the checkout and review the booking before confirming.");
            return;
        }

        BookingSchedule schedule;
        try {
            schedule = BookingSchedule.parse(date, time, remarks, Clock.systemUTC());
        } catch (IllegalArgumentException ex) {
            showError(request, response, client.getClientId(), 422, ex.getMessage());
            return;
        }

        HttpSession session = request.getSession(false);
        PayLaterCheckout.Result result;
        try {
            result = checkout.confirm(client.getClientId(), bookingId, schedule, (String) session.getAttribute("promoCode"));
        } catch (SQLException ex) {
            log("Unable to confirm pay-later booking", ex);
            showError(request, response, client.getClientId(), HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "We couldn't confirm your booking. Your details are still here. Please try again.");
            return;
        }

        switch (result) {
            case CONFIRMED, ALREADY_CONFIRMED -> response.sendRedirect(
                    request.getContextPath() + "/booking/bookingSuccess.jsp?bookingId=" + bookingId);
            case CART_CHANGED -> showError(request, response, client.getClientId(), HttpServletResponse.SC_CONFLICT,
                    "Your cart changed. Review the current booking before confirming.");
            case PROMO_CHANGED -> {
                session.removeAttribute("promoCode");
                showError(request, response, client.getClientId(), HttpServletResponse.SC_CONFLICT,
                        "That promo is no longer available. Review the new total before confirming.");
            }
        }
    }

    private void showCheckout(HttpServletRequest request, HttpServletResponse response, int clientId)
            throws ServletException, IOException {
        Integer bookingId = carts.getPendingBookingId(clientId);
        if (bookingId == null) {
            response.sendRedirect(request.getContextPath() + "/booking/viewCart.jsp");
            return;
        }
        List<Service> items = carts.getCartItems(clientId).stream()
                .filter(item -> item.getBookingId() == bookingId)
                .toList();
        if (items.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/booking/viewCart.jsp");
            return;
        }

        HttpSession session = request.getSession(false);
        response.setHeader("Cache-Control", "no-store");
        try {
            BigDecimal subtotal = bookings.readCheckoutSubtotal(bookingId);
            String promoCode = (String) session.getAttribute("promoCode");
            Promotion promotion = promoCode == null || promoCode.isBlank() ? null :
                    promotions.getValidPromoByCode(promoCode, subtotal);
            if (promotion == null) session.removeAttribute("promoCode");
            PriceSummary summary = PricingUtil.compute(subtotal, PayLaterCheckout.GST_RATE, promotion);

            request.setAttribute("bookingId", bookingId);
            request.setAttribute("items", items);
            request.setAttribute("subtotal", summary.getSubtotal());
            request.setAttribute("discount", summary.getDiscount());
            request.setAttribute("gst", summary.getGst());
            request.setAttribute("total", summary.getTotal());
            request.setAttribute("promo", summary.getPromo());
            request.setAttribute("earliestDate", LocalDate.now(BookingSchedule.SINGAPORE));
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        } catch (SQLException ex) {
            log("Unable to load checkout summary", ex);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Checkout is temporarily unavailable.");
        }
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, int clientId,
                           int status, String message) throws ServletException, IOException {
        request.setAttribute("checkoutError", message);
        response.setStatus(status);
        showCheckout(request, response, clientId);
    }

    private static Client requireClient(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        Client client = session == null ? null : (Client) session.getAttribute("client");
        if (client == null) response.sendRedirect(request.getContextPath() + "/client/clientLogin.jsp");
        return client;
    }

    private static String value(HttpServletRequest request, String field) {
        String value = request.getParameter(field);
        return value == null ? "" : value;
    }
}
