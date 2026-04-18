package com.jsa.studentmanagement.service;

import java.util.List;
import org.springframework.data.domain.Page;
import com.jsa.studentmanagement.dto.StudentDTO;

public interface StudentService {

    StudentDTO createStudent(StudentDTO studentDTO);

    Page<StudentDTO> getStudents(int page, int size);

    StudentDTO getStudentById(Long id);

    StudentDTO updateStudent(Long id, StudentDTO studentDTO);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // ✅ ADD THIS
    List<StudentDTO> getAllStudents();
}