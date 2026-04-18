package com.jsa.studentmanagement.service.impl;

import com.jsa.studentmanagement.dto.CourseDTO;
import com.jsa.studentmanagement.model.Courses;
import com.jsa.studentmanagement.repository.CourseRepository;
import com.jsa.studentmanagement.service.CourseService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final ModelMapper mapper;

    public CourseServiceImpl(CourseRepository courseRepository, ModelMapper mapper) {
        this.courseRepository = courseRepository;
        this.mapper = mapper;
    }

    @Override
    public CourseDTO createCourse(CourseDTO dto) {

        Courses course = mapper.map(dto, Courses.class);

        // ✅ IMPORTANT FIX
        course.setActive(true);

        return mapper.map(courseRepository.save(course), CourseDTO.class);
    }

    @Override
    public boolean existsByCourseCode(String code) {
        return courseRepository.existsByCourseCodeIgnoreCase(code);
    }

    // ✅ FIXED
    @Override
    public Page<CourseDTO> getCourses(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

        return courseRepository.findAll(pageable)
                .map(course -> mapper.map(course, CourseDTO.class));
    }

    @Override
    public CourseDTO getCourseById(Long id) {
        Courses course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        return mapper.map(course, CourseDTO.class);
    }

    @Override
    public CourseDTO updateCourse(Long id, CourseDTO dto) {

        Courses course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        mapper.map(dto, course);

        return mapper.map(courseRepository.save(course), CourseDTO.class);
    }

    @Override
    public boolean existsByCourseCodeAndIdNot(String code, Long id) {
        return courseRepository.existsByCourseCodeIgnoreCaseAndIdNot(code, id);
    }

    // ✅ FIXED
    @Override
    public List<CourseDTO> getAllCourses() {

        return courseRepository.findAll(Sort.by("courseName"))
                .stream()
                .map(course -> mapper.map(course, CourseDTO.class))
                .collect(Collectors.toList());
    }
}