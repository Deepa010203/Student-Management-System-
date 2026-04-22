package com.jsa.studentmanagement.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jsa.studentmanagement.dto.CourseDTO;
import com.jsa.studentmanagement.dto.EnrollmentDTO;
import com.jsa.studentmanagement.dto.EnrollmentSummaryDTO;
import com.jsa.studentmanagement.model.Courses;
import com.jsa.studentmanagement.model.Enrollment;
import com.jsa.studentmanagement.model.Students;
import com.jsa.studentmanagement.repository.CourseRepository;
import com.jsa.studentmanagement.repository.EnrollmentRepository;
import com.jsa.studentmanagement.repository.StudentRepository;
import com.jsa.studentmanagement.service.EnrollmentService;

@Service
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final Logger log =
            LoggerFactory.getLogger(EnrollmentServiceImpl.class);

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final ModelMapper mapper;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
                                 StudentRepository studentRepository,
                                 CourseRepository courseRepository,
                                 ModelMapper mapper) {

        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.mapper = mapper;
    }

    // ================= ENROLL =================
    @Override
    public void enrollStudentToCourses(EnrollmentDTO dto) {

        Students student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        for (Long courseId : dto.getCourseIds()) {

            Courses course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            boolean exists = enrollmentRepository
                    .existsByStudent_IdAndCourse_Id(student.getId(), course.getId());

            if (exists) continue;

            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(student);
            enrollment.setCourse(course);

            enrollmentRepository.save(enrollment);
        }
    }

    // ================= LIST =================
    @Override
    public Page<EnrollmentSummaryDTO> getEnrolledStudents(int page, int size) {

        PageRequest pr = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "id"));

        return studentRepository.findEnrolledStudents(pr)
                .map(this::mapToDTO);
    }

    // ================= DETAILS BY STUDENT =================
    @Override
    public EnrollmentSummaryDTO findEnrolledStudentCourseDetails(Long studentId) {

        Students student = studentRepository.findEnrolledStudentCourseDetails(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        EnrollmentSummaryDTO dto = mapToDTO(student);

        List<CourseDTO> courses = student.getEnrollments()
                .stream()
                .map(Enrollment::getCourse)
                .map(c -> mapper.map(c, CourseDTO.class))
                .collect(Collectors.toList());

        dto.setCourseList(courses);

        return dto;
    }

    // ================= RECENT =================
    @Override
    public List<EnrollmentSummaryDTO> getRecentlyEnrolledStudents() {

        PageRequest pr = PageRequest.of(0, 5,
                Sort.by(Sort.Direction.DESC, "id"));

        return studentRepository.findEnrolledStudents(pr)
                .map(this::mapToDTO)
                .getContent();
    }

    // ================= SINGLE ENROLLMENT DETAILS =================
    @Override
    public EnrollmentSummaryDTO getEnrollmentDetails(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        EnrollmentSummaryDTO dto = new EnrollmentSummaryDTO();

        Students student = enrollment.getStudent();

        dto.setStudentId(student.getId());
        dto.setStudentName(student.getFirstName() + " " + student.getLastName());
        dto.setEmail(student.getEmail());

        Courses course = enrollment.getCourse();

        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setId(course.getId());
        courseDTO.setCourseName(course.getCourseName());   // ✅ FIXED
        courseDTO.setDescription(course.getDescription()); // ✅ FIXED
        courseDTO.setFee(course.getFee());

        List<CourseDTO> list = new ArrayList<>();
        list.add(courseDTO);

        dto.setCourseList(list);
        dto.setCourseCount(1);
        dto.setTotalFee(course.getFee());

        return dto;
    }

    // ================= MAPPER =================
    private EnrollmentSummaryDTO mapToDTO(Students student) {

        EnrollmentSummaryDTO dto = new EnrollmentSummaryDTO();

        dto.setStudentId(student.getId());
        dto.setStudentName(student.getFirstName() + " " + student.getLastName());
        dto.setEmail(student.getEmail());

        int count = (student.getEnrollments() != null)
                ? student.getEnrollments().size()
                : 0;

        dto.setCourseCount(count);

        BigDecimal total = (student.getEnrollments() == null)
                ? BigDecimal.ZERO
                : student.getEnrollments()
                .stream()
                .map(e -> e.getCourse().getFee())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dto.setTotalFee(total);

        return dto;
    }
}