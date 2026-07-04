package com.college.labBooking.controller;

import com.college.labBooking.dao.UserDao;
import com.college.labBooking.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.college.labBooking.dao.BookingDao;

@Controller
public class StudentController {
    @Autowired
    private BookingDao bookingDao;

    @Autowired
    private UserDao userDao;

    @GetMapping("/student/login")
    public String studentLogin() {
        return "student-login";
    }

    @PostMapping("/student/login")
    public String validateStudentLogin(@RequestParam("usn") String usn,
                                       @RequestParam("password") String password,
                                       HttpSession session,
                                       Model model) {

        User user = userDao.getStudent(usn, password);

        if (user != null) {

            session.setAttribute("loggedInUser", user);

            System.out.println("Session User = " + user.getUsername());

            return "redirect:/student/dashboard";
        }

        model.addAttribute("error", "Invalid USN or Password");

        return "student-login";
    }
    @GetMapping("/student/dashboard")
    public String studentDashboard(HttpSession session,
                                   Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/student/login";
        }

        // Update overdue bookings
        model.addAttribute("student", user);

        model.addAttribute(
                "approvedBookings",
                bookingDao.getUnreadApprovedBookings(user.getUserId())
        );
        model.addAttribute(
                "overdueBookings",
                bookingDao.getOverdueBookingsByUser(user.getUserId())
        );

        return "student-dashboard";
    }

    @GetMapping("/student/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/student/login";
    }
    @GetMapping("/student/notification/read/{id}")
    public String markNotificationRead(@PathVariable("id") int bookingId,
                                       HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/student/login";
        }

        bookingDao.markNotificationRead(bookingId);

        return "redirect:/student/dashboard";
    }

}