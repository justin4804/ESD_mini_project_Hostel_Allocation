package com.esd.hostel.exception;

import org.springframework.http.HttpStatus;

public class StudentNotFoundException extends ApiException {
    public StudentNotFoundException(Long studentId) {
        super(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student with id " + studentId + " was not found.");
    }
    public StudentNotFoundException(String email) {
        super(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "No student found with email " + email + ".");
    }
}
