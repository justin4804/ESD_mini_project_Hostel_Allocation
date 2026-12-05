-- create_hostel.sql
-- Run order: 1) create  2) alter  3) insert
-- Only columns + PKs + NOT NULLs here. FKs, unique constraints and indexes live in alter_hostel.sql.

DROP DATABASE IF EXISTS hostel_db;
CREATE DATABASE hostel_db;
USE hostel_db;

CREATE TABLE Departments (
    department_id   BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100) NOT NULL,
    capacity        INT          NOT NULL,
    PRIMARY KEY (department_id)
);

CREATE TABLE Employees (
    employee_id     BIGINT       NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100),
    email           VARCHAR(255) NOT NULL,
    title           VARCHAR(100),
    photograph_path VARCHAR(500),
    department_id   BIGINT       NOT NULL,
    PRIMARY KEY (employee_id)
);

CREATE TABLE Students (
    student_id      BIGINT       NOT NULL AUTO_INCREMENT,
    roll_number     VARCHAR(20)  NOT NULL,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100),
    email           VARCHAR(255) NOT NULL,
    photograph_path VARCHAR(500),
    PRIMARY KEY (student_id)
);

-- One row = one room. student_id NULL means the room is available.
CREATE TABLE Hostel (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100) NOT NULL,
    floor           INT          NOT NULL,
    room_number     VARCHAR(10)  NOT NULL,
    student_id      BIGINT       NULL,
    version         BIGINT       NOT NULL DEFAULT 0,   -- optimistic locking (@Version)
    PRIMARY KEY (id)
);
