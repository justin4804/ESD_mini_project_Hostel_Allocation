package com.esd.hostel.exception;

import org.springframework.http.HttpStatus;

public class StudentAlreadyAllocatedException extends ApiException {
    public StudentAlreadyAllocatedException(String rollNumber, String hostelName, String roomNumber) {
        super(HttpStatus.CONFLICT, "STUDENT_ALREADY_ALLOCATED",
                "Student " + rollNumber + " already has room " + roomNumber + " in " + hostelName + ".");
    }
}
