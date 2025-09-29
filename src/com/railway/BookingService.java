package com.railway;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    /**
     * Books seats for a user on a train. Uses DB transaction + SELECT ... FOR UPDATE
     * to avoid race conditions on available_seats.
     * Returns generated booking_id (>0) on success or -1 on failure.
     */
    public int bookTicket(int userId, int trainId, int seatsToBook) {
        String selectSql = "SELECT available_seats FROM trains WHERE train_id = ? FOR UPDATE";
        String updateSql = "UPDATE trains SET available_seats = available_seats - ? WHERE train_id = ?";
        String insertBooking = "INSERT INTO bookings(user_id, train_id, seats_booked) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement sel = conn.prepareStatement(selectSql)) {
                sel.setInt(1, trainId);
                try (ResultSet rs = sel.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        System.out.println("Train not found.");
                        return -1;
                    }
                    int available = rs.getInt("available_seats");
                    if (available < seatsToBook) {
                        conn.rollback();
                        System.out.println("Not enough seats. Available: " + available);
                        return -1;
                    }
                }
            }

            try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                upd.setInt(1, seatsToBook);
                upd.setInt(2, trainId);
                upd.executeUpdate();
            }

            int bookingId = -1;
            try (PreparedStatement ins = conn.prepareStatement(insertBooking, Statement.RETURN_GENERATED_KEYS)) {
                ins.setInt(1, userId);
                ins.setInt(2, trainId);
                ins.setInt(3, seatsToBook);
                ins.executeUpdate();
                try (ResultSet gk = ins.getGeneratedKeys()) {
                    if (gk.next()) bookingId = gk.getInt(1);
                }
            }

            conn.commit();
            return bookingId;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Cancels a booking (refund seats to train). Returns true if canceled.
     */
    public boolean cancelBooking(int bookingId, int userId) {
        String selectBooking = "SELECT train_id, seats_booked FROM bookings WHERE booking_id = ? AND user_id = ?";
        String deleteBooking = "DELETE FROM bookings WHERE booking_id = ?";
        String updateTrain = "UPDATE trains SET available_seats = available_seats + ? WHERE train_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int trainId;
            int seatsBooked;
            try (PreparedStatement sel = conn.prepareStatement(selectBooking)) {
                sel.setInt(1, bookingId);
                sel.setInt(2, userId);
                try (ResultSet rs = sel.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        System.out.println("Booking not found or not owned by user.");
                        return false;
                    }
                    trainId = rs.getInt("train_id");
                    seatsBooked = rs.getInt("seats_booked");
                }
            }

            try (PreparedStatement del = conn.prepareStatement(deleteBooking)) {
                del.setInt(1, bookingId);
                del.executeUpdate();
            }

            try (PreparedStatement upd = conn.prepareStatement(updateTrain)) {
                upd.setInt(1, seatsBooked);
                upd.setInt(2, trainId);
                upd.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Booking> getBookingsByUser(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBooking(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapBooking(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getInt("booking_id"),
                rs.getInt("user_id"),
                rs.getInt("train_id"),
                rs.getInt("seats_booked"),
                rs.getTimestamp("booking_date")
        );
    }
}
