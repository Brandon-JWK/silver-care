package services;

import dao.BookingDao;
import dao.PromotionDao;
import models.BookingSchedule;
import models.PriceSummary;
import models.Promotion;
import util.DB;
import util.PricingUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;

public class PayLaterCheckout {
    public static final BigDecimal GST_RATE = new BigDecimal("0.09");

    public enum Result {
        CONFIRMED, ALREADY_CONFIRMED, CART_CHANGED, PROMO_CHANGED
    }

    private final BookingDao bookings = new BookingDao();
    private final PromotionDao promotions = new PromotionDao();

    public Result confirm(int clientId, int bookingId, BookingSchedule schedule, String promoCode)
            throws SQLException {
        try (Connection connection = DB.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Result result = confirm(connection, clientId, bookingId, schedule, promoCode);
                if (result == Result.CONFIRMED) {
                    connection.commit();
                } else {
                    connection.rollback();
                }
                return result;
            } catch (SQLException | RuntimeException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }

    private Result confirm(Connection connection, int clientId, int bookingId, BookingSchedule schedule,
                           String promoCode) throws SQLException {
        String status = bookings.lockBookingStatus(connection, clientId, bookingId);
        if ("Confirmed".equals(status)) {
            return Result.ALREADY_CONFIRMED;
        }
        if (!"Pending".equals(status) || !bookings.hasBookableItem(connection, bookingId)) {
            return Result.CART_CHANGED;
        }

        bookings.fillBookingDetailsPricing(connection, bookingId);
        BigDecimal subtotal = bookings.calculateSubtotal(connection, bookingId);
        Promotion promotion = null;
        if (promoCode != null && !promoCode.isBlank()) {
            promotion = promotions.getValidPromoByCode(connection, promoCode, subtotal);
            if (promotion == null) {
                return Result.PROMO_CHANGED;
            }
        }

        PriceSummary price = PricingUtil.compute(subtotal, GST_RATE, promotion);
        Date date = schedule.date() == null ? null : Date.valueOf(schedule.date());
        Time time = schedule.time() == null ? null : Time.valueOf(schedule.time());
        bookings.confirmBooking(connection, bookingId, date, time, GST_RATE.doubleValue(), schedule.remarks());
        bookings.updateBookingAmountsAndPromo(connection, bookingId, promotion == null ? null : promotion.getPromoId(),
                price.getSubtotal(), price.getDiscount(), price.getGst(), price.getTotal());
        return Result.CONFIRMED;
    }
}
