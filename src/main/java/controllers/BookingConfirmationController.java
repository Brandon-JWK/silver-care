package controllers;

import dao.BookingDao;
import models.Client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@WebServlet("/booking/bookingSuccess.jsp")
public class BookingConfirmationController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, d MMM uuuu", Locale.ENGLISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private final BookingDao bookings = new BookingDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Client client = session == null ? null : (Client) session.getAttribute("client");
        if (client == null) {
            response.sendRedirect(request.getContextPath() + "/client/clientLogin.jsp");
            return;
        }

        int bookingId;
        try {
            bookingId = Integer.parseInt(request.getParameter("bookingId"));
        } catch (NumberFormatException ex) {
            response.sendRedirect(request.getContextPath() + "/client/clientBookings.jsp");
            return;
        }

        BookingDao.Confirmation confirmation;
        try {
            confirmation = bookings.findConfirmation(client.getClientId(), bookingId);
        } catch (SQLException ex) {
            log("Unable to load booking confirmation", ex);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Booking confirmation is temporarily unavailable.");
            return;
        }
        if (confirmation == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Booking confirmation not found.");
            return;
        }

        response.setHeader("Cache-Control", "no-store");
        request.setAttribute("bookingId", bookingId);
        request.setAttribute("total", confirmation.total());
        if (confirmation.date() != null && confirmation.time() != null) {
            request.setAttribute("visitDate", DATE.format(confirmation.date().toLocalDate()));
            request.setAttribute("visitTime", TIME.format(confirmation.time().toLocalTime()));
        }
        request.getRequestDispatcher("/WEB-INF/views/bookingSuccess.jsp").forward(request, response);
    }
}
