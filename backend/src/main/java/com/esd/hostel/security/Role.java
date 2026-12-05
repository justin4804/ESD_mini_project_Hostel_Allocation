package com.esd.hostel.security;

public enum Role {
    ADMIN,   // Estate department employee
    USER;    // Student (read-only: own room)

    public String authority() {
        return "ROLE_" + name();
    }
}
