package com.college.labBooking.controller;

import com.college.labBooking.dao.EquipmentDao;
import com.college.labBooking.model.Equipment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import com.college.labBooking.model.User;

@Controller
public class EquipmentController {

    @Autowired
    private EquipmentDao equipmentDao;

    @GetMapping("/equipment/add")
    public String showAddEquipmentForm(Model model) {

        model.addAttribute("equipment", new Equipment());

        return "add-equipment";
    }

    @PostMapping("/equipment/save")
    public String saveEquipment(@ModelAttribute Equipment equipment,
                                HttpSession session) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        equipment.setAvailableQuantity(equipment.getTotalQuantity());

        // Every new equipment is Active by default
        equipment.setStatus("Active");

        equipmentDao.saveEquipment(equipment);

        return "redirect:/equipment/view";
    }
    @GetMapping("/equipment/view")
    public String viewEquipment(HttpSession session, Model model) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        model.addAttribute("equipmentList", equipmentDao.getAllEquipment());

        return "equipment-list";
    }
    @GetMapping("/equipment/edit/{id}")
    public String showEditForm(@PathVariable("id") int id, Model model) {

        Equipment equipment = equipmentDao.getEquipmentById(id);

        model.addAttribute("equipment", equipment);

        return "edit-equipment";
    }
    @PostMapping("/equipment/update")
    public String updateEquipment(@ModelAttribute Equipment equipment,
                                  Model model) {

        int issuedQuantity =
                equipmentDao.getIssuedQuantity(
                        equipment.getEquipmentId());

        if (equipment.getTotalQuantity() < issuedQuantity) {

            model.addAttribute(
                    "equipment",
                    equipmentDao.getEquipmentById(
                            equipment.getEquipmentId()));

            model.addAttribute(
                    "error",
                    "Total quantity cannot be less than the number of equipment currently issued (" +
                            issuedQuantity + ").");

            return "edit-equipment";
        }

        equipmentDao.updateEquipment(equipment);

        return "redirect:/equipment/view?success=Equipment updated successfully";
    }
    @GetMapping("/equipment/delete/{id}")
    public String deleteEquipment(@PathVariable("id") int id,
                                  HttpSession session) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        if (equipmentDao.getBookingCount(id) > 0) {

            equipmentDao.deactivateEquipment(id);

            return "redirect:/equipment/view?success=Equipment has been deactivated.";
        }

        equipmentDao.deleteEquipment(id);

        return "redirect:/equipment/view?success=Equipment deleted successfully.";
    }
    @GetMapping("/equipment/activate/{id}")
    public String activateEquipment(@PathVariable("id") int id,
                                    HttpSession session) {

        Boolean adminLoggedIn =
                (Boolean) session.getAttribute("adminLoggedIn");

        if (adminLoggedIn == null || !adminLoggedIn) {
            return "redirect:/admin/login";
        }

        equipmentDao.activateEquipment(id);

        return "redirect:/equipment/view?success=Equipment activated successfully.";
    }
    @GetMapping("/student/equipment")
    public String studentEquipment(HttpSession session,
                                   Model model) {

        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/student/login";
        }

        model.addAttribute("equipmentList",
                equipmentDao.getActiveEquipment());

        return "student-equipment";
    }

}