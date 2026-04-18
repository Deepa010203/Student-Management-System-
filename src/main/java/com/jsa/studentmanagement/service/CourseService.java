package com.jsa.studentmanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.jsa.studentmanagement.dto.CourseDTO;

public interface CourseService {

    CourseDTO createCourse(CourseDTO courseDTO);

    boolean existsByCourseCode(String code);

    Page<CourseDTO> getCourses(int page, int size);   // ✅ ADD THIS

    CourseDTO getCourseById(Long id);

    CourseDTO updateCourse(Long id, CourseDTO courseDTO);

    boolean existsByCourseCodeAndIdNot(String code, Long id);

    List<CourseDTO> getAllCourses();
}