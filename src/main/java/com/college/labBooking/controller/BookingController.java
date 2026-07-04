package com.college.labBooking.controller;

import com.college.labBooking.dao.BookingDao;
import com.college.labBooking.dao.EquipmentDao;
import com.college.labBooking.model.Booking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.college.labBooking.model.User;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.time.LocalTime;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

@Controller
public class BookingController {

    @Autowired
    private BookingDao bookingDao;

    @Autowired
    private EquipmentDao equipmentDao;

    @GetMapping("/booking/{id}")
    public String showBookingForm(@PathVariable("id") int equipmentId,
                                  HttpSession session,
                                  Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/student/login";
        }

        Booking booking = new Booking();
        booking.setEquipmentId(equipmentId);

        model.addAttribute("booking", booking);

        return "booking-form";
    }
    @PostMapping("/booking/save")
    public String saveBooking(@ModelAttribute Booking booking,
                              @RequestParam("duration") int duration,
                              HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/student/login";
        }

        booking.setUserId(user.getUserId());
        int duplicate =
                bookingDao.checkDuplicateBooking(
                        user.getUserId(),
                        booking.getEquipmentId(),
                        booking.getBookingDate(),
                        booking.getStartTime()
                );

        if (duplicate > 0) {

            return "redirect:/booking/" + booking.getEquipmentId()
                    + "?error=You already have a booking request for this equipment at the selected time.";

        }

        // Booking date cannot be in the past
        if (booking.getBookingDate().isBefore(LocalDate.now())) {
            return "redirect:/booking/" + booking.getEquipmentId()
                    + "?error=Past dates are not allowed";
        }

        // If booking is for today, start time must be in the future
        if (booking.getBookingDate().isEqual(LocalDate.now())) {

            if (!booking.getStartTime().isAfter(LocalTime.now())) {
                return "redirect:/booking/" + booking.getEquipmentId()
                        + "?error=Start time must be later than the current time";
            }
        }

        // Maximum booking duration
        if (duration < 1 || duration > 3) {
            return "redirect:/booking/" + booking.getEquipmentId()
                    + "?error=Booking duration must be between 1 and 3 hours";
        }

        LocalTime start = booking.getStartTime();
        LocalTime end = start.plusHours(duration);

        // Lab timings (9 AM - 5 PM)
        if (start.isBefore(LocalTime.of(9, 0))
                || end.isAfter(LocalTime.of(17, 0))) {

            return "redirect:/booking/" + booking.getEquipmentId()
                    + "?error=Bookings are allowed only between 9:00 AM and 5:00 PM";
        }

        booking.setEndTime(end);

        int availableQuantity = equipmentDao.getAvailableQuantity(
                booking.getEquipmentId());

        if (availableQuantity == 0) {

            booking.setStatus("Waiting List");
            booking.setRemarks(
                    "All equipment is currently issued. Waiting for administrator verification."
            );

        } else {

            booking.setStatus("Pending");
            booking.setRemarks("Waiting for Approval");

        }

        bookingDao.saveBooking(booking);

        return "redirect:/student/equipment?success=Booking Submitted Successfully";
    }
    @GetMapping("/student/bookings")
    public String myBookings(HttpSession session, Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/student/login";
        }
        bookingDao.updateOverdueBookings();
        List<Booking> bookings = bookingDao.getBookingsByUser(user.getUserId());

        model.addAttribute("bookings", bookings);

        return "my-bookings";
    }
    @GetMapping("/student/submit/{id}")
    public String submitEquipment(@PathVariable("id") int bookingId) {

        bookingDao.submitEquipment(bookingId);

        return "redirect:/student/bookings";
    }@GetMapping("/student/receipt/{id}")
    public void downloadReceipt(@PathVariable("id") int bookingId,
                                HttpServletResponse response,
                                HttpSession session) throws IOException {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            response.sendRedirect("/student/login");
            return;
        }

        Booking booking = bookingDao.getBookingReceipt(bookingId);

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=BookingReceipt_" + bookingId + ".pdf"
        );

        Document document = new Document();

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font normalFont = new Font(Font.HELVETICA, 12);

        Paragraph title = new Paragraph(
                "LAB EQUIPMENT BOOKING RECEIPT",
                titleFont
        );

        title.setAlignment(Element.ALIGN_CENTER);

        document.add(title);

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Booking ID : " + booking.getBookingId(), normalFont));
        document.add(new Paragraph("Student Name : " + booking.getStudentName(), normalFont));
        document.add(new Paragraph("User ID : " + booking.getUserId(), normalFont));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Equipment : " + booking.getEquipmentName(), normalFont));
        document.add(new Paragraph("Category : " + booking.getCategory(), normalFont));

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Booking Date : " + booking.getBookingDate(), normalFont));
        document.add(new Paragraph("Start Time : " + booking.getStartTime(), normalFont));
        document.add(new Paragraph("End Time : " + booking.getEndTime(), normalFont));

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Status : " + booking.getStatus(), normalFont));
        document.add(new Paragraph("Remarks : " + booking.getRemarks(), normalFont));

        document.add(new Paragraph(" "));
        document.add(new Paragraph(
                "Generated On : " + LocalDateTime.now(),
                normalFont));

        document.add(new Paragraph(" "));
        document.add(new Paragraph(
                "Thank you for using the College Lab Equipment Booking System.",
                normalFont));

        document.close();
    }
    @GetMapping("/student/booking/cancel/{id}")
    public String cancelBooking(@PathVariable("id") int bookingId,
                                HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/student/login";
        }

        bookingDao.cancelBooking(bookingId);

        return "redirect:/student/bookings?success=Booking cancelled successfully";
    }
}