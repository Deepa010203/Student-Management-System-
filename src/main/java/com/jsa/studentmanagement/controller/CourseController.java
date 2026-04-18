package com.jsa.studentmanagement.controller;

import com.jsa.studentmanagement.dto.CourseDTO;
import com.jsa.studentmanagement.service.CourseService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/course")
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/new")
    public String showCreateCourse(Model model) {
        model.addAttribute("courseDto", new CourseDTO());
        return "add-course";
    }

    // ✅ FIXED LIST
    @GetMapping("/list")
    public String listCourses(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "3") int size,
                              Model model,
                              @RequestParam(value = "message", required = false) String message) {

        Page<CourseDTO> courses = courseService.getCourses(page, size);

        model.addAttribute("courses", courses);
        model.addAttribute("message", message);

        return "courses";
    }

    @PostMapping
    public String createCourse(@Valid @ModelAttribute("courseDto") CourseDTO courseDTO,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "add-course";
        }

        if (courseService.existsByCourseCode(courseDTO.getCourseCode())) {
            bindingResult.rejectValue("courseCode", null, "Code must be unique");
            return "add-course";
        }

        courseService.createCourse(courseDTO);

        redirectAttributes.addFlashAttribute("message", "Course created successfully!");

        return "redirect:/course/list";
    }

    @GetMapping("/{id}")
    public String viewCourse(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseService.getCourseById(id));
        return "view-course";
    }

    @GetMapping("/{id}/edit")
    public String editCourse(@PathVariable Long id, Model model) {
        model.addAttribute("courseDto", courseService.getCourseById(id));
        return "edit-course";
    }

    @PostMapping("/{id}/update")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("courseDto") CourseDTO courseDTO,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "edit-course";
        }

        if (courseService.existsByCourseCodeAndIdNot(courseDTO.getCourseCode(), id)) {
            bindingResult.rejectValue("courseCode", null, "Code must be unique");
            return "edit-course";
        }

        courseService.updateCourse(id, courseDTO);

        redirectAttributes.addFlashAttribute("message", "Course updated successfully!");

        return "redirect:/course/list";
    }
}