package utils;

import db.DatabaseConnection;
import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class BookingUtils {

    /**
     * Extend checkout by 1 day for a given booking
     *
     * @param bookingId Booking ID to extend
     * @param guests    Number of guests (used for price calculation)
     * @param roomType  Type of room ("Single", "Double", "Suite")
     */
    public static void extendCheckout(int bookingId, int guests, String roomType) {
        try (Connection con = DatabaseConnection.getConnection()) {

            // 1️⃣ Get current check_out and total_amount
            PreparedStatement ps = con.prepareStatement(
                    "SELECT check_out, total_amount FROM bookings WHERE booking_id=?"
            );
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, "Booking not found for ID: " + bookingId);
                return;
            }

            LocalDate currentCheckOut = rs.getDate("check_out").toLocalDate();
            double totalAmount = rs.getDouble("total_amount");

            // 2️⃣ Add 1 day to checkout
            LocalDate newCheckOut = currentCheckOut.plusDays(1);

            // 3️⃣ Determine price per night based on room type
            double ratePerNight = switch (roomType) {
                case "Single" -> 2000;
                case "Double" -> 3500;
                case "Suite" -> 6000;
                default -> 2000;
            };

            // 4️⃣ Calculate additional cost
            double addedPrice = ratePerNight * guests;

            // 5️⃣ Update the bookings table
            PreparedStatement psUpdate = con.prepareStatement(
                    "UPDATE bookings SET check_out=?, total_amount=? WHERE booking_id=?"
            );
            psUpdate.setDate(1, java.sql.Date.valueOf(newCheckOut));
            psUpdate.setDouble(2, totalAmount + addedPrice);
            psUpdate.setInt(3, bookingId);
            psUpdate.executeUpdate();

            // 6️⃣ Notify user
            JOptionPane.showMessageDialog(null,
                    "✅ Checkout extended by 1 day.\n" +
                            "Added ₹" + addedPrice + "\n" +
                            "New checkout date: " + newCheckOut);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "❌ Failed to extend checkout: " + e.getMessage());
        }
    }
}
