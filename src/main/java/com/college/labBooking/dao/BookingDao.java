package com.college.labBooking.dao;

import com.college.labBooking.model.Booking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public class BookingDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Save Booking
    private static final String INSERT_BOOKING_SQL =
            "INSERT INTO bookings(user_id,equipment_id,booking_date,start_time,end_time,status,remarks) VALUES(?,?,?,?,?,?,?)";

    // Student Bookings
    private static final String SELECT_BOOKINGS_BY_USER_SQL =
            "SELECT b.booking_id,b.equipment_id,e.equipment_name," +
                    "b.booking_date,b.start_time,b.end_time," +
                    "b.status,b.remarks,b.submitted_at," +
                    "b.notification_seen " +
                    "FROM bookings b " +
                    "JOIN equipment e ON b.equipment_id=e.equipment_id " +
                    "WHERE b.user_id=? " +
                    "ORDER BY b.booking_id DESC";
    // Admin Bookings
    private static final String SELECT_ALL_BOOKINGS_SQL =
            "SELECT b.booking_id,b.user_id,b.equipment_id,u.name," +
                    "e.equipment_name,b.booking_date,b.start_time,b.end_time," +
                    "b.status,b.remarks,b.submitted_at " +
                    "FROM bookings b " +
                    "JOIN users u ON b.user_id=u.user_id " +
                    "JOIN equipment e ON b.equipment_id=e.equipment_id " +
                    "ORDER BY b.booking_id DESC";

    // Approve / Reject
    private static final String APPROVE_BOOKING_SQL =
            "UPDATE bookings SET status='Approved', remarks='Approved by Admin' WHERE booking_id=?";

    private static final String REJECT_BOOKING_SQL =
            "UPDATE bookings SET status='Rejected', remarks='Rejected by Admin' WHERE booking_id=?";
   private static final String SUBMIT_BOOKING_SQL =
            "UPDATE bookings SET status='Submitted', submitted_at=NOW() WHERE booking_id=?";

    private static final String COMPLETE_BOOKING_SQL =
            "UPDATE bookings SET status='Completed', remarks='Equipment Returned Successfully' WHERE booking_id=?";
    private static final String GET_BOOKING_BY_ID_SQL =
            "SELECT * FROM bookings WHERE booking_id=?";
    private static final String COUNT_OVERLAPPING_BOOKINGS_SQL =
            "SELECT COUNT(*) FROM bookings " +
                    "WHERE equipment_id=? " +
                    "AND booking_date=? " +
                    "AND status IN ('Approved','Submitted') " +
                    "AND start_time < ? " +
                    "AND end_time > ?";
    private static final String UPDATE_OVERDUE_BOOKINGS_SQL =
            "UPDATE bookings " +
                    "SET status='Overdue' " +
                    "WHERE status='Approved' " +
                    "AND (" +
                    "booking_date < CURDATE() " +
                    "OR (booking_date = CURDATE() AND end_time < CURTIME())" +
                    ")";
    private static final String CANCEL_BOOKING_SQL =
            "UPDATE bookings SET status='Cancelled', remarks='Cancelled by Student' WHERE booking_id=?";
    private static final String GET_BOOKING_RECEIPT_SQL =
            "SELECT b.booking_id, b.user_id, b.equipment_id, " +
                    "b.booking_date, b.start_time, b.end_time, " +
                    "b.status, b.remarks, " +
                    "u.name, " +
                    "e.equipment_name, e.category " +
                    "FROM bookings b " +
                    "JOIN users u ON b.user_id = u.user_id " +
                    "JOIN equipment e ON b.equipment_id = e.equipment_id " +
                    "WHERE b.booking_id=?";
    private static final String GET_APPROVED_BOOKINGS_BY_USER_SQL =
            "SELECT b.booking_id, b.equipment_id, e.equipment_name," +
                    " b.booking_date,b.start_time,b.end_time," +
                    " b.status,b.remarks,b.submitted_at," +
                    " b.notification_seen " +
                    "FROM bookings b " +
                    "JOIN equipment e ON b.equipment_id=e.equipment_id " +
                    "WHERE b.user_id=? " +
                    "AND b.status='Approved' " +
                    "ORDER BY b.booking_date DESC,b.start_time DESC";
    private static final String SELECT_UNREAD_APPROVED_BOOKINGS_SQL =
            "SELECT b.booking_id, b.equipment_id, e.equipment_name," +
                    " b.booking_date,b.start_time,b.end_time," +
                    " b.status,b.remarks,b.submitted_at," +
                    " b.notification_seen " +
                    "FROM bookings b " +
                    "JOIN equipment e ON b.equipment_id=e.equipment_id " +
                    "WHERE b.user_id=? " +
                    "AND b.status='Approved' " +
                    "AND b.notification_seen=FALSE " +
                    "ORDER BY b.booking_id DESC";
    private static final String MARK_NOTIFICATION_READ_SQL =
            "UPDATE bookings SET notification_seen=TRUE WHERE booking_id=?";
    private static final String GET_OVERDUE_BOOKINGS_BY_USER_SQL =
            "SELECT b.booking_id,b.equipment_id,e.equipment_name," +
                    "b.booking_date,b.start_time,b.end_time," +
                    "b.status,b.remarks,b.submitted_at,b.notification_seen " +
                    "FROM bookings b " +
                    "JOIN equipment e ON b.equipment_id=e.equipment_id " +
                    "WHERE b.user_id=? " +
                    "AND b.status='Overdue' " +
                    "ORDER BY b.booking_date DESC";

    // Save Booking
    public int saveBooking(Booking booking) {

        return jdbcTemplate.update(
                INSERT_BOOKING_SQL,
                booking.getUserId(),
                booking.getEquipmentId(),
                java.sql.Date.valueOf(booking.getBookingDate()),
                java.sql.Time.valueOf(booking.getStartTime()),
                java.sql.Time.valueOf(booking.getEndTime()),
                booking.getStatus(),
                booking.getRemarks()
        );
    }

    // Student Bookings
    public List<Booking> getBookingsByUser(int userId) {

        return jdbcTemplate.query(
                SELECT_BOOKINGS_BY_USER_SQL,
                new BookingRowMapper(),
                userId
        );
    }


    private static class BookingRowMapper implements RowMapper<Booking> {

        @Override
        public Booking mapRow(ResultSet rs, int rowNum) throws SQLException {

            Booking booking = new Booking();

            booking.setBookingId(rs.getInt("booking_id"));
            booking.setEquipmentId(rs.getInt("equipment_id"));
            booking.setEquipmentName(rs.getString("equipment_name"));

            booking.setBookingDate(rs.getDate("booking_date").toLocalDate());
            booking.setStartTime(rs.getTime("start_time").toLocalTime());
            booking.setEndTime(rs.getTime("end_time").toLocalTime());

            booking.setStatus(rs.getString("status"));
            booking.setRemarks(rs.getString("remarks"));
            booking.setSubmittedAt(rs.getTimestamp("submitted_at"));
            booking.setNotificationSeen(
                    rs.getBoolean("notification_seen"));

            return booking;
        }
    }

    // Admin Bookings
    public List<Booking> getAllBookings() {

        return jdbcTemplate.query(
                SELECT_ALL_BOOKINGS_SQL,
                new BookingRowMapperForAdmin()
        );
    }

    private static class BookingRowMapperForAdmin implements RowMapper<Booking> {

        @Override
        public Booking mapRow(ResultSet rs, int rowNum) throws SQLException {

            Booking booking = new Booking();

            booking.setBookingId(rs.getInt("booking_id"));
            booking.setUserId(rs.getInt("user_id"));
            booking.setEquipmentId(rs.getInt("equipment_id"));

            booking.setStudentName(rs.getString("name"));
            booking.setEquipmentName(rs.getString("equipment_name"));

            booking.setBookingDate(rs.getDate("booking_date").toLocalDate());
            booking.setStartTime(rs.getTime("start_time").toLocalTime());
            booking.setEndTime(rs.getTime("end_time").toLocalTime());

            booking.setStatus(rs.getString("status"));
            booking.setRemarks(rs.getString("remarks"));
            booking.setSubmittedAt(rs.getTimestamp("submitted_at"));

            return booking;
        }
    }

    // Approve Booking
    public int approveBooking(int bookingId) {
        return jdbcTemplate.update(APPROVE_BOOKING_SQL, bookingId);
    }

    // Reject Booking
    public int rejectBooking(int bookingId) {
        return jdbcTemplate.update(REJECT_BOOKING_SQL, bookingId);
    }
    public int getEquipmentIdByBooking(int bookingId) {

        String sql = "SELECT equipment_id FROM bookings WHERE booking_id=?";

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                bookingId
        );
    }
    // Student submits equipment
    public int submitEquipment(int bookingId) {

        return jdbcTemplate.update(
                SUBMIT_BOOKING_SQL,
                bookingId
        );
    }


    // Admin verifies return
    public int completeBooking(int bookingId) {

        return jdbcTemplate.update(
                COMPLETE_BOOKING_SQL,
                bookingId
        );
    }

    public int getPendingBookings() {

        String sql = "SELECT COUNT(*) FROM bookings WHERE status='Pending'";

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public int getApprovedBookings() {

        String sql = "SELECT COUNT(*) FROM bookings WHERE status='Approved'";

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public int getCompletedBookings() {

        String sql = "SELECT COUNT(*) FROM bookings WHERE status='Completed'";

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
    public Booking getBookingById(int bookingId) {

        return jdbcTemplate.queryForObject(
                GET_BOOKING_BY_ID_SQL,
                (rs, rowNum) -> {

                    Booking booking = new Booking();

                    booking.setBookingId(rs.getInt("booking_id"));
                    booking.setUserId(rs.getInt("user_id"));
                    booking.setEquipmentId(rs.getInt("equipment_id"));

                    booking.setBookingDate(rs.getDate("booking_date").toLocalDate());
                    booking.setStartTime(rs.getTime("start_time").toLocalTime());
                    booking.setEndTime(rs.getTime("end_time").toLocalTime());

                    booking.setStatus(rs.getString("status"));
                    booking.setRemarks(rs.getString("remarks"));

                    return booking;
                },
                bookingId
        );

    }
    public int countOverlappingBookings(int equipmentId,
                                        java.time.LocalDate bookingDate,
                                        java.time.LocalTime startTime,
                                        java.time.LocalTime endTime) {

        Integer count = jdbcTemplate.queryForObject(
                COUNT_OVERLAPPING_BOOKINGS_SQL,
                Integer.class,
                equipmentId,
                bookingDate,
                java.sql.Time.valueOf(endTime),
                java.sql.Time.valueOf(startTime)
        );

        return count == null ? 0 : count;
    }
    public void updateOverdueBookings() {

        jdbcTemplate.update(
                UPDATE_OVERDUE_BOOKINGS_SQL
        );
    }
    public int cancelBooking(int bookingId) {

        return jdbcTemplate.update(
                CANCEL_BOOKING_SQL,
                bookingId
        );
    }
    public Booking getBookingReceipt(int bookingId) {

        return jdbcTemplate.queryForObject(
                GET_BOOKING_RECEIPT_SQL,
                (rs, rowNum) -> {

                    Booking booking = new Booking();

                    booking.setBookingId(rs.getInt("booking_id"));
                    booking.setUserId(rs.getInt("user_id"));
                    booking.setEquipmentId(rs.getInt("equipment_id"));                    booking.setBookingDate(
                            rs.getDate("booking_date").toLocalDate());

                    booking.setStartTime(
                            rs.getTime("start_time").toLocalTime());

                    booking.setEndTime(
                            rs.getTime("end_time").toLocalTime());

                    booking.setStatus(rs.getString("status"));

                    booking.setRemarks(rs.getString("remarks"));

                    booking.setStudentName(rs.getString("name"));



                    booking.setEquipmentName(
                            rs.getString("equipment_name"));

                    booking.setCategory(
                            rs.getString("category"));

                    return booking;
                },
                bookingId
        );
    }
    public int cancelByAdmin(int bookingId) {

        String sql =
                "UPDATE bookings " +
                        "SET status='Cancelled by Admin', " +
                        "remarks='Requested time slot is already reserved. Please choose another available time slot.' " +
                        "WHERE booking_id=?";

        return jdbcTemplate.update(sql, bookingId);
    }
    public int checkDuplicateBooking(int userId,
                                     int equipmentId,
                                     LocalDate bookingDate,
                                     LocalTime startTime) {

        String sql = """
            SELECT COUNT(*)
            FROM bookings
            WHERE user_id = ?
            AND equipment_id = ?
            AND booking_date = ?
            AND start_time = ?
            AND status IN ('Pending','Waiting List','Approved')
            """;

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                userId,
                equipmentId,
                bookingDate,
                startTime
        );

        return count == null ? 0 : count;
    }
    public List<Booking> getApprovedBookingsByUser(int userId) {

        return jdbcTemplate.query(
                GET_APPROVED_BOOKINGS_BY_USER_SQL,
                new BookingRowMapper(),
                userId
        );
    }
    public List<Booking> getUnreadApprovedBookings(int userId) {

        return jdbcTemplate.query(
                SELECT_UNREAD_APPROVED_BOOKINGS_SQL,
                new BookingRowMapper(),
                userId
        );

    }
    public int markNotificationRead(int bookingId){

        return jdbcTemplate.update(
                MARK_NOTIFICATION_READ_SQL,
                bookingId
        );

    }
    public List<Booking> getOverdueBookingsByUser(int userId) {

        return jdbcTemplate.query(
                GET_OVERDUE_BOOKINGS_BY_USER_SQL,
                new BookingRowMapper(),
                userId
        );
    }
    public int getVerifyRequests() {

        String sql = "SELECT COUNT(*) FROM bookings WHERE status='Submitted'";

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }


}