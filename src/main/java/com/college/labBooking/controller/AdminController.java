package com.college.labBooking.controller;

import com.college.labBooking.dao.BookingDao;
import com.college.labBooking.dao.EquipmentDao;
import com.college.labBooking.dao.UserDao;
import com.college.labBooking.model.Booking;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminController {

    @Autowired
    private BookingDao bookingDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private EquipmentDao equipmentDao;

    @GetMapping("/admin/login")
    public String adminLogin() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String validateAdmin(@RequestParam("username") String username,
                                @RequestParam("password") String password,
                                HttpSession session,
                                Model model) {

        if (userDao.validateAdmin(username, password)) {

            session.setAttribute("adminLoggedIn", true);

            return "redirect:/admin/dashboard";
        }

        model.addAttribute("error", "Invalid Username or Password");

        return "admin-login";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session,
                                 Model model) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        model.addAttribute("totalEquipment",
                equipmentDao.getTotalEquipment());

        model.addAttribute("availableEquipment",
                equipmentDao.getAvailableEquipment());

        model.addAttribute("pendingBookings",
                bookingDao.getPendingBookings());

        model.addAttribute("approvedBookings",
                bookingDao.getApprovedBookings());
        model.addAttribute("verifyRequests",
                bookingDao.getVerifyRequests());

        return "admin-dashboard";
    }

    @GetMapping("/admin/bookings")
    public String adminBookings(HttpSession session,
                                Model model) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        bookingDao.updateOverdueBookings();

        model.addAttribute("bookings",
                bookingDao.getAllBookings());

        return "admin-bookings";
    }

    @GetMapping("/admin/booking/approve/{id}")
    public String approveBooking(@PathVariable("id") int bookingId,
                                 HttpSession session) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        Booking booking = bookingDao.getBookingById(bookingId);
        if ("Cancelled".equals(booking.getStatus())) {
            return "redirect:/admin/bookings?error=This booking was cancelled by the student.";
        }
        int overlappingBookings =
                bookingDao.countOverlappingBookings(
                        booking.getEquipmentId(),
                        booking.getBookingDate(),
                        booking.getStartTime(),
                        booking.getEndTime());

        int totalQuantity =
                equipmentDao.getTotalQuantity(
                        booking.getEquipmentId());

        if (overlappingBookings >= totalQuantity) {

            return "redirect:/admin/bookings?error=Cannot approve. This time slot is already fully booked. You may cancel this waiting list request.";
        }
        bookingDao.approveBooking(bookingId);

        equipmentDao.decreaseAvailableQuantity(
                booking.getEquipmentId());

        return "redirect:/admin/bookings?success=Booking Approved Successfully";
    }

    @GetMapping("/admin/booking/reject/{id}")
    public String rejectBooking(@PathVariable("id") int bookingId,
                                HttpSession session) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        bookingDao.rejectBooking(bookingId);

        return "redirect:/admin/bookings";
    }

    @GetMapping("/admin/booking/complete/{id}")
    public String completeBooking(@PathVariable("id") int bookingId,
                                  HttpSession session) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        int equipmentId =
                bookingDao.getEquipmentIdByBooking(bookingId);

        equipmentDao.increaseAvailableQuantity(equipmentId);

        bookingDao.completeBooking(bookingId);

        return "redirect:/admin/bookings";
    }

    @GetMapping("/admin/logout")
    public String adminLogout(HttpSession session) {

        session.invalidate();

        return "redirect:/admin/login";
    }
    @GetMapping("/admin/booking/cancel/{id}")
    public String cancelWaitingRequest(@PathVariable("id") int bookingId,
                                       HttpSession session) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        bookingDao.cancelByAdmin(bookingId);

        return "redirect:/admin/bookings?success=Waiting list request cancelled successfully";
    }
}