package com.jsa.studentmanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.jsa.studentmanagement.service.DashboardService;
import com.jsa.studentmanagement.service.EnrollmentService;

@Controller
public class DashboardController {

    private static final Logger log =
            LoggerFactory.getLogger(DashboardController.class);

    private final EnrollmentService enrollmentService;
    private final DashboardService dashboardService;

    public DashboardController(EnrollmentService enrollmentService,
                               DashboardService dashboardService) {
        this.enrollmentService = enrollmentService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        log.info("GET /dashboard");

        // ✅ Safe Dashboard Stats
        try {
            model.addAttribute("dashboardStats",
                    dashboardService.getDashboardStats());
        } catch (Exception e) {
            log.error("Error loading dashboard stats", e);
            model.addAttribute("dashboardStats", new com.jsa.studentmanagement.dto.DashboardStatsDTO());
        }

        // ✅ Safe Students List
        try {
            model.addAttribute("students",
                    enrollmentService.getRecentlyEnrolledStudents());
        } catch (Exception e) {
            log.error("Error loading students", e);
            model.addAttribute("students", java.util.Collections.emptyList());
        }

        return "dashboard";
    }
}