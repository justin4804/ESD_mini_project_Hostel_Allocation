-- alter_hostel.sql
USE hostel_db;

-- Departments
ALTER TABLE Departments
    ADD CONSTRAINT uq_department_name UNIQUE (name),
    ADD CONSTRAINT chk_department_capacity CHECK (capacity > 0);

-- Employees
ALTER TABLE Employees
    ADD CONSTRAINT uq_employee_email UNIQUE (email),
    ADD CONSTRAINT fk_employee_department FOREIGN KEY (department_id)
        REFERENCES Departments (department_id);

-- Students
ALTER TABLE Students
    ADD CONSTRAINT uq_student_roll_number UNIQUE (roll_number),
    ADD CONSTRAINT uq_student_email UNIQUE (email);

-- Hostel
ALTER TABLE Hostel
    ADD CONSTRAINT uq_hostel_name_room UNIQUE (name, room_number),   -- no duplicate rooms
    ADD CONSTRAINT uq_hostel_student UNIQUE (student_id),            -- one room per student (NULLs allowed many times)
    ADD CONSTRAINT chk_hostel_floor CHECK (floor >= 0),
    ADD CONSTRAINT fk_hostel_student FOREIGN KEY (student_id)
        REFERENCES Students (student_id) ON DELETE SET NULL;

-- Indexes (the unique constraint on student_id already creates an index for it)
CREATE INDEX idx_hostel_floor         ON Hostel (floor);
CREATE INDEX idx_hostel_name          ON Hostel (name);
CREATE INDEX idx_employee_department  ON Employees (department_id);
