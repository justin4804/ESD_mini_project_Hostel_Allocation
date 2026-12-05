-- insert_hostel.sql
-- !! Replace every *@example.com email with a REAL Google account you can log in with !!
USE hostel_db;

INSERT INTO Departments (name, capacity) VALUES
    ('Estate',   10),
    ('Accounts', 10);

-- Estate employees => ADMIN role. Accounts employee => should be denied (not Estate).
INSERT INTO Employees (first_name, last_name, email, title, department_id) VALUES
    ('Ravi',   'Kumar', 'jdgt.js.0408@gmail.com', 'Estate Officer',
        (SELECT department_id FROM Departments WHERE name = 'Estate')),
    ('Suresh', 'Rao',   '21csjus011@ldce.ac.in', 'Accountant',
        (SELECT department_id FROM Departments WHERE name = 'Accounts'));

-- Student #1 is your NORMAL USER test account (has a room allocated below).
INSERT INTO Students (roll_number, first_name, last_name, email) VALUES
    ('IMT2026001', 'Aarav',  'Sharma', 'justinrocks4804@gmail.com'),
    ('IMT2026002', 'Diya',   'Patel',  'justinsaj04@gmail.com'),
    ('MT2026001',  'Kabir',  'Nair',   'photosa1002@gmail.com'),
    ('MT2026002',  'Isha',   'Reddy',  'carolssjyc@gmail.com'),
    ('IMT2026003', 'Rohan',  'Gupta',  'justinphotos60@gmail.com'),
    ('MT2026003',  'Sneha',  'Menon',  'photosupload4804@gmail.com');

-- 3 hostels x 3 floors x 4 rooms = 36 rooms. 5 allocated, 31 available.
-- Students 6, 7, 8 have no room (use them to demo allocation).
INSERT INTO Hostel (name, floor, room_number, student_id) VALUES
    ('CV Raman Hostel', 1, '101', (SELECT student_id FROM Students WHERE roll_number = 'IMT2026001')),
    ('CV Raman Hostel', 1, '102', NULL),
    ('CV Raman Hostel', 1, '103', NULL),
    ('CV Raman Hostel', 1, '104', NULL),
    ('CV Raman Hostel', 2, '201', (SELECT student_id FROM Students WHERE roll_number = 'MT2026001')),
    ('CV Raman Hostel', 2, '202', NULL),
    ('CV Raman Hostel', 2, '203', NULL),
    ('CV Raman Hostel', 2, '204', NULL),
    ('CV Raman Hostel', 3, '301', NULL),
    ('CV Raman Hostel', 3, '302', NULL),
    ('CV Raman Hostel', 3, '303', NULL),
    ('CV Raman Hostel', 3, '304', NULL),
    ('Gargi Hostel', 1, '101', (SELECT student_id FROM Students WHERE roll_number = 'MT2026002')),
    ('Gargi Hostel', 1, '102', (SELECT student_id FROM Students WHERE roll_number = 'MT2026003')),
    ('Gargi Hostel', 1, '103', NULL),
    ('Gargi Hostel', 1, '104', NULL),
    ('Gargi Hostel', 2, '201', NULL),
    ('Gargi Hostel', 2, '202', (SELECT student_id FROM Students WHERE roll_number = 'IMT2026002')),
    ('Gargi Hostel', 2, '203', NULL),
    ('Gargi Hostel', 2, '204', NULL),
    ('Gargi Hostel', 3, '301', NULL),
    ('Gargi Hostel', 3, '302', NULL),
    ('Gargi Hostel', 3, '303', NULL),
    ('Gargi Hostel', 3, '304', NULL),
    ('Sarabhai Hostel', 1, '101', (SELECT student_id FROM Students WHERE roll_number = 'IMT2026003')),
    ('Sarabhai Hostel', 1, '102', NULL),
    ('Sarabhai Hostel', 1, '103', NULL),
    ('Sarabhai Hostel', 1, '104', NULL),
    ('Sarabhai Hostel', 2, '201', NULL),
    ('Sarabhai Hostel', 2, '202', NULL),
    ('Sarabhai Hostel', 2, '203', NULL),
    ('Sarabhai Hostel', 2, '204', NULL),
    ('Sarabhai Hostel', 3, '301', NULL),
    ('Sarabhai Hostel', 3, '302', NULL),
    ('Sarabhai Hostel', 3, '303', NULL),
    ('Sarabhai Hostel', 3, '304', NULL);
