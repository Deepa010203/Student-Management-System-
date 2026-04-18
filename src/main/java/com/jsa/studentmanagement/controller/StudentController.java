package com.jsa.studentmanagement.controller;

import com.jsa.studentmanagement.dto.StudentDTO;
import com.jsa.studentmanagement.service.StudentService;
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
@RequestMapping("/students")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // =========================
    // HOME REDIRECT
    // =========================
    @GetMapping({"", "/"})
    public String home() {
        return "redirect:/students/list";
    }

    // =========================
    // LIST STUDENTS
    // =========================
    @GetMapping("/list")
    public String listStudents(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "3") int size,
                               @RequestParam(value = "message", required = false) String message,
                               Model model) {

        log.info("GET /students/list page={}", page);

        Page<StudentDTO> students = studentService.getStudents(page, size);

        model.addAttribute("students", students);
        model.addAttribute("message", message);

        return "students";
    }

    // =========================
    // SHOW CREATE FORM
    // =========================
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("studentDto", new StudentDTO());
        return "add-student";
    }

    // =========================
    // SAVE STUDENT
    // =========================
    @PostMapping("/save")
    public String saveStudent(@Valid @ModelAttribute("studentDto") StudentDTO studentDTO,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {

        log.info("POST /students/save");

        if (bindingResult.hasErrors()) {
            return "add-student";
        }

        if (studentService.existsByEmailIgnoreCase(studentDTO.getEmail())) {
            bindingResult.rejectValue("email", null, "Email must be unique");
            return "add-student";
        }

        studentService.createStudent(studentDTO);

        redirectAttributes.addFlashAttribute("message",
                "Student added successfully!");

        return "redirect:/students/list";
    }

    // =========================
    // VIEW STUDENT
    // =========================
    @GetMapping("/view/{id}")
    public String viewStudent(@PathVariable Long id, Model model) {

        StudentDTO student = studentService.getStudentById(id);
        model.addAttribute("student", student);

        return "view-student";
    }

    // =========================
    // EDIT STUDENT
    // =========================
    @GetMapping("/edit/{id}")
    public String editStudent(@PathVariable Long id, Model model) {

        StudentDTO student = studentService.getStudentById(id);
        model.addAttribute("studentDto", student);

        return "edit-student";
    }

    // =========================
    // UPDATE STUDENT
    // =========================
    @PostMapping("/update/{id}")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("studentDto") StudentDTO studentDTO,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {

        log.info("POST /students/update/{}", id);

        if (bindingResult.hasErrors()) {
            return "edit-student";
        }

        if (studentService.existsByEmailIgnoreCaseAndIdNot(studentDTO.getEmail(), id)) {
            bindingResult.rejectValue("email", null, "Email must be unique");
            return "edit-student";
        }

        studentService.updateStudent(id, studentDTO);

        redirectAttributes.addFlashAttribute("message",
                "Student updated successfully!");

        return "redirect:/students/list";
    }
}