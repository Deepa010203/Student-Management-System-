package com.jsa.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.jsa.studentmanagement.model.Students;

public interface StudentRepository extends JpaRepository<Students, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Students> findByActiveTrue();

    Page<Students> findByActiveTrue(Pageable pageable);

    // ✅ FIX 1: enrolled students list
    @Query("""
        SELECT DISTINCT s FROM Students s
        JOIN s.enrollments e
    """)
    Page<Students> findEnrolledStudents(Pageable pageable);

    // ✅ FIX 2: single student details
    @Query("""
        SELECT s FROM Students s
        LEFT JOIN FETCH s.enrollments e
        LEFT JOIN FETCH e.course
        WHERE s.id = :studentId
    """)
    Optional<Students> findEnrolledStudentCourseDetails(Long studentId);
}