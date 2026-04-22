package com.jsa.studentmanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.jsa.studentmanagement.dto.EnrollmentDTO;
import com.jsa.studentmanagement.dto.EnrollmentSummaryDTO;



public interface EnrollmentService {
	public EnrollmentSummaryDTO getEnrollmentDetails(Long id);
	void enrollStudentToCourses(EnrollmentDTO enrollmentDTO);
	
	Page<EnrollmentSummaryDTO> getEnrolledStudents(int page, int size);
	
	EnrollmentSummaryDTO findEnrolledStudentCourseDetails(Long studentId);
	
	List<EnrollmentSummaryDTO> getRecentlyEnrolledStudents();

}
