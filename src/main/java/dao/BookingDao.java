package dao;

import models.Booking;
import models.BookingDetail;
import util.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class BookingDao {

    /**
     * Create booking. If Assignment 2 columns exist, it will write schedule + gst_rate + remarks.
     * If not, fallback to old schema (client_id, status).
     */
    public int createBooking(int clientId, Date scheduledDate, Time scheduledTime, double gstRate, String remarks)
            throws SQLException {

        // Try new schema insert first
        String sqlNew = "INSERT INTO booking (client_id, status, scheduled_date, scheduled_time, gst_rate, remarks) " +
                        "VALUES (?, 'Confirmed', ?, ?, ?, ?)";

        // Old schema insert fallback (your current dump)
        String sqlOld = "INSERT INTO booking (client_id, status) VALUES (?, 'Confirmed')";

        try (Connection conn = DB.getConnection()) {
            // Try new
            try (PreparedStatement ps = conn.prepareStatement(sqlNew, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, clientId);
                ps.setDate(2, scheduledDate);
                ps.setTime(3, scheduledTime);
                ps.setDouble(4, gstRate);
                ps.setString(5, remarks);
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            } catch (SQLException schemaMismatch) {
                // Fallback old schema
                try (PreparedStatement ps2 = conn.prepareStatement(sqlOld, Statement.RETURN_GENERATED_KEYS)) {
                    ps2.setInt(1, clientId);
                    ps2.executeUpdate();

                    try (ResultSet rs = ps2.getGeneratedKeys()) {
                        if (rs.next()) return rs.getInt(1);
                    }
                }
            }
        }
        throw new SQLException("Failed to create booking (no generated key).");
    }

    /**
     * Add booking detail.
     * If quantity/unit_price columns exist, it writes them.
     * If not, fallback to old schema (booking_id, service_id).
     */
    public void addBookingDetail(int bookingId, int serviceId, int quantity, double unitPrice) throws SQLException {
        String sqlNew = "INSERT INTO booking_details (booking_id, service_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        String sqlOld = "INSERT INTO booking_details (booking_id, service_id) VALUES (?, ?)";

        try (Connection conn = DB.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlNew)) {
                ps.setInt(1, bookingId);
                ps.setInt(2, serviceId);
                ps.setInt(3, quantity);
                ps.setDouble(4, unitPrice);
                ps.executeUpdate();
            } catch (SQLException schemaMismatch) {
                try (PreparedStatement ps2 = conn.prepareStatement(sqlOld)) {
                    ps2.setInt(1, bookingId);
                    ps2.setInt(2, serviceId);
                    ps2.executeUpdate();
                }
            }
        }
    }

    public List<Booking> getBookingsByClientId(int clientId) throws SQLException {
        List<Booking> list = new ArrayList<>();

        // Try selecting schedule fields + payment_status; fallback if not exist
        String sqlNew = "SELECT booking_id, client_id, created_at, status, scheduled_date, scheduled_time, gst_rate, remarks, payment_status " +
                        "FROM booking WHERE client_id=? ORDER BY created_at DESC";

        String sqlOld = "SELECT booking_id, client_id, created_at, status FROM booking WHERE client_id=? ORDER BY created_at DESC";

        try (Connection conn = DB.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlNew)) {
                ps.setInt(1, clientId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Booking b = new Booking(
                                rs.getInt("booking_id"),
                                rs.getInt("client_id"),
                                rs.getTimestamp("created_at"),
                                rs.getString("status")
                        );
                        b.setScheduledDate(rs.getDate("scheduled_date"));
                        b.setScheduledTime(rs.getTime("scheduled_time"));
                        b.setGstRate(rs.getDouble("gst_rate"));
                        b.setRemarks(rs.getString("remarks"));
                        b.setPaymentStatus(rs.getString("payment_status")); // NEW
                        list.add(b);
                    }
                }
            } catch (SQLException schemaMismatch) {
                try (PreparedStatement ps2 = conn.prepareStatement(sqlOld)) {
                    ps2.setInt(1, clientId);
                    try (ResultSet rs = ps2.executeQuery()) {
                        while (rs.next()) {
                            Booking b = new Booking(
                                    rs.getInt("booking_id"),
                                    rs.getInt("client_id"),
                                    rs.getTimestamp("created_at"),
                                    rs.getString("status")
                            );
                            b.setPaymentStatus("PENDING"); // Default for old schema
                            list.add(b);
                        }
                    }
                }
            }
        }
        return list;
    }

    public Booking getBookingByBookingId(int bookingId) {
        Booking bookingObj = null;

        String sql = "SELECT booking_id, client_id, created_at, status, scheduled_date, scheduled_time, gst_rate, remarks, payment_status " +
                     "FROM booking WHERE booking_id=?";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    bookingObj = new Booking(
                            rs.getInt("booking_id"),
                            rs.getInt("client_id"),
                            rs.getTimestamp("created_at"),
                            rs.getString("status")
                    );
                    bookingObj.setScheduledDate(rs.getDate("scheduled_date"));
                    bookingObj.setScheduledTime(rs.getTime("scheduled_time"));
                    bookingObj.setGstRate(rs.getDouble("gst_rate"));
                    bookingObj.setRemarks(rs.getString("remarks"));
                    bookingObj.setPaymentStatus(rs.getString("payment_status")); // NEW
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookingObj;
    }

    public List<BookingDetail> getBookingDetailsWithServiceName(int bookingId) throws SQLException {
        List<BookingDetail> list = new ArrayList<>();

        String sqlNew = "SELECT bd.detail_id, bd.booking_id, bd.service_id, bd.quantity, bd.unit_price, s.service_name " +
                        "FROM booking_details bd JOIN service s ON s.service_id = bd.service_id " +
                        "WHERE bd.booking_id=? ORDER BY bd.detail_id ASC";

        String sqlOld = "SELECT bd.detail_id, bd.booking_id, bd.service_id, s.service_name " +
                        "FROM booking_details bd JOIN service s ON s.service_id = bd.service_id " +
                        "WHERE bd.booking_id=? ORDER BY bd.detail_id ASC";

        try (Connection conn = DB.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlNew)) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        BookingDetail d = new BookingDetail();
                        d.setDetailId(rs.getInt("detail_id"));
                        d.setBookingId(rs.getInt("booking_id"));
                        d.setServiceId(rs.getInt("service_id"));
                        d.setQuantity(rs.getInt("quantity"));
                        d.setUnitPrice(rs.getDouble("unit_price"));
                        d.setServiceName(rs.getString("service_name"));
                        list.add(d);
                    }
                }
            } catch (SQLException schemaMismatch) {
                try (PreparedStatement ps2 = conn.prepareStatement(sqlOld)) {
                    ps2.setInt(1, bookingId);
                    try (ResultSet rs = ps2.executeQuery()) {
                        while (rs.next()) {
                            BookingDetail d = new BookingDetail();
                            d.setDetailId(rs.getInt("detail_id"));
                            d.setBookingId(rs.getInt("booking_id"));
                            d.setServiceId(rs.getInt("service_id"));
                            d.setQuantity(1);
                            d.setUnitPrice(0.0);
                            d.setServiceName(rs.getString("service_name"));
                            list.add(d);
                        }
                    }
                }
            }
        }
        return list;
    }

    public String lockBookingStatus(Connection connection, int clientId, int bookingId) throws SQLException {
        String sql = "SELECT status FROM booking WHERE booking_id = ? AND client_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            statement.setInt(2, clientId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getString("status") : null;
            }
        }
    }

    public boolean hasBookableItem(Connection connection, int bookingId) throws SQLException {
        String sql = """
                SELECT bd.detail_id
                FROM booking_details bd JOIN service s ON s.service_id = bd.service_id
                WHERE bd.booking_id = ?
                LIMIT 1 FOR UPDATE
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    public void fillBookingDetailsPricing(int bookingId) throws SQLException {
        try (Connection connection = DB.getConnection()) {
            fillBookingDetailsPricing(connection, bookingId);
        }
    }

    public void fillBookingDetailsPricing(Connection connection, int bookingId) throws SQLException {
        String sql = """
                UPDATE booking_details bd
                JOIN service s ON bd.service_id = s.service_id
                SET bd.quantity = COALESCE(NULLIF(bd.quantity, 0), 1),
                    bd.unit_price = COALESCE(NULLIF(bd.unit_price, 0), s.price)
                WHERE bd.booking_id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            statement.executeUpdate();
        }
    }

    public BigDecimal readCheckoutSubtotal(int bookingId) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(COALESCE(NULLIF(bd.quantity, 0), 1) *
                       COALESCE(NULLIF(bd.unit_price, 0), s.price)), 0)
                FROM booking_details bd JOIN service s ON bd.service_id = s.service_id
                WHERE bd.booking_id = ?
                """;
        try (Connection connection = DB.getConnection()) {
            return subtotal(connection, sql, bookingId);
        }
    }

    public BigDecimal calculateSubtotal(int bookingId) throws SQLException {
        try (Connection connection = DB.getConnection()) {
            return calculateSubtotal(connection, bookingId);
        }
    }

    public BigDecimal calculateSubtotal(Connection connection, int bookingId) throws SQLException {
        return subtotal(connection,
                "SELECT COALESCE(SUM(quantity * unit_price), 0) FROM booking_details WHERE booking_id = ?", bookingId);
    }

    private BigDecimal subtotal(Connection connection, String sql, int bookingId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    public void confirmBooking(int bookingId, Date date, Time time, double gstRate, String remarks)
            throws SQLException {
        try (Connection connection = DB.getConnection()) {
            confirmBooking(connection, bookingId, date, time, gstRate, remarks);
        }
    }

    public void confirmBooking(Connection connection, int bookingId, Date date, Time time,
                               double gstRate, String remarks) throws SQLException {
        int caregiverId;
        String caregiverSql = "SELECT caregiver_id FROM caregiver ORDER BY caregiver_id LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(caregiverSql);
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) throw new SQLException("No caregiver available to assign.");
            caregiverId = rows.getInt("caregiver_id");
        }

        String bookingSql = """
                UPDATE booking SET status = 'Confirmed', scheduled_date = ?, scheduled_time = ?,
                       gst_rate = ?, remarks = ?, caregiver_id = ? WHERE booking_id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(bookingSql)) {
            statement.setDate(1, date);
            statement.setTime(2, time);
            statement.setDouble(3, gstRate);
            statement.setString(4, remarks);
            statement.setInt(5, caregiverId);
            statement.setInt(6, bookingId);
            statement.executeUpdate();
        }

        String statusSql = """
                INSERT INTO service_status (booking_id, status, updated_at) VALUES (?, 'Scheduled', NOW())
                ON DUPLICATE KEY UPDATE status = 'Scheduled', updated_at = NOW()
                """;
        try (PreparedStatement statement = connection.prepareStatement(statusSql)) {
            statement.setInt(1, bookingId);
            statement.executeUpdate();
        }
    }

    public void updateBookingAmountsAndPromo(int bookingId, Integer promoId, BigDecimal subtotal,
                                             BigDecimal discount, BigDecimal gst, BigDecimal total)
            throws SQLException {
        try (Connection connection = DB.getConnection()) {
            updateBookingAmountsAndPromo(connection, bookingId, promoId, subtotal, discount, gst, total);
        }
    }

    public void updateBookingAmountsAndPromo(Connection connection, int bookingId, Integer promoId,
                                             BigDecimal subtotal, BigDecimal discount, BigDecimal gst,
                                             BigDecimal total) throws SQLException {
        String sql = """
                UPDATE booking SET promo_id = ?, subtotal = ?, discount_amount = ?, gst_amount = ?,
                       total_amount = ? WHERE booking_id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, promoId, Types.INTEGER);
            statement.setBigDecimal(2, subtotal);
            statement.setBigDecimal(3, discount);
            statement.setBigDecimal(4, gst);
            statement.setBigDecimal(5, total);
            statement.setInt(6, bookingId);
            statement.executeUpdate();
        }
    }

    public record Confirmation(Date date, Time time, BigDecimal total) {}

    public Confirmation findConfirmation(int clientId, int bookingId) throws SQLException {
        String sql = """
                SELECT scheduled_date, scheduled_time, total_amount
                FROM booking WHERE booking_id = ? AND client_id = ? AND status = 'Confirmed'
                """;
        try (Connection connection = DB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            statement.setInt(2, clientId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? new Confirmation(rows.getDate(1), rows.getTime(2), rows.getBigDecimal(3)) : null;
            }
        }
    }

    public void updatePaymentStatus(int bookingId, String status, String ref) throws SQLException {
        String sql = "UPDATE booking SET payment_status=?, payment_ref=?, paid_at = CASE WHEN ?='PAID' THEN NOW() ELSE paid_at END WHERE booking_id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, ref);
            ps.setString(3, status);
            ps.setInt(4, bookingId);
            ps.executeUpdate();
        }
    }

    public void insertPaymentTxn(int bookingId, String provider, String providerRef, BigDecimal amount, String currency, String status)
            throws SQLException {

        String sql = "INSERT INTO payment_transaction (booking_id, provider, provider_ref, amount, currency, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setString(2, provider);
            ps.setString(3, providerRef);
            ps.setBigDecimal(4, amount);
            ps.setString(5, currency);
            ps.setString(6, status);
            ps.executeUpdate();
        }
    }

    public void updatePaymentTxnStatusByRef(String providerRef, String status) throws SQLException {
        String sql = "UPDATE payment_transaction SET status=? WHERE provider_ref=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, providerRef);
            ps.executeUpdate();
        }
    }
    public boolean checkPaymentTxnExistsForBookingAndStatus(int bookingId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM payment_transaction WHERE booking_id=? AND status=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

}
