package com.jsa.studentmanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jsa.studentmanagement.dto.EnrollmentDTO;
import com.jsa.studentmanagement.dto.EnrollmentSummaryDTO;
import com.jsa.studentmanagement.service.CourseService;
import com.jsa.studentmanagement.service.EnrollmentService;
import com.jsa.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/enrollments")
public class EnrollmentController {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentController.class);

    private final CourseService courseService;
    private final StudentService studentService;
    private final EnrollmentService enrollmentService;

    public EnrollmentController(CourseService courseService,
                                StudentService studentService,
                                EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
    }

    // ================= OPEN ENROLL PAGE =================
    @GetMapping("/showEnroll")
    public String showEnroll(Model model) {

        model.addAttribute("enrollmentDto", new EnrollmentDTO());
        model.addAttribute("courseList", courseService.getAllCourses());
        model.addAttribute("studentList", studentService.getAllStudents());

        return "enroll-course";
    }

    // ================= REDIRECT =================
    @GetMapping("/enroll")
    public String redirectEnroll() {
        return "redirect:/enrollments/showEnroll";
    }

    // ================= ENROLL =================
    @PostMapping("/enrollCourse")
    public String enrollCourse(@Valid @ModelAttribute("enrollmentDto") EnrollmentDTO enrollmentDTO,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("courseList", courseService.getAllCourses());
            model.addAttribute("studentList", studentService.getAllStudents());
            return "enroll-course";
        }

        if (enrollmentDTO.getCourseIds() == null || enrollmentDTO.getCourseIds().isEmpty()) {
            bindingResult.rejectValue("courseIds", null, "Select at least one course");

            model.addAttribute("courseList", courseService.getAllCourses());
            model.addAttribute("studentList", studentService.getAllStudents());
            return "enroll-course";
        }

        enrollmentService.enrollStudentToCourses(enrollmentDTO);

        redirectAttributes.addFlashAttribute("message",
                "Student enrolled successfully!");

        return "redirect:/enrollments/enrollmentList";
    }

    // ================= DETAILS (FIXED) =================
    @GetMapping("/{id}")
    public String getEnrollmentDetails(@PathVariable Long id,
                                       @RequestParam(required = false) String source,
                                       Model model) {

        EnrollmentSummaryDTO details =
                enrollmentService.getEnrollmentDetails(id); // ✅ correct method

        model.addAttribute("enrollmentSummaryDTO", details); // ✅ correct name
        model.addAttribute("source", source);

        return "enrollment-details";
    }

    // ================= LIST =================
    @GetMapping("/enrollmentList")
    public String enrollmentList(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "3") int size,
                                 Model model) {

        Page<EnrollmentSummaryDTO> students =
                enrollmentService.getEnrolledStudents(page, size);

        model.addAttribute("students", students);
        return "enrolled-students";
    }
}