-- 高校课堂考勤系统简化数据集
-- 适用于手动搭建数据库，包含2个学生和1个老师

-- 1. 院系数据
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('CS', 'Computer Science and Technology', NULL),
('CS-01', 'Computer Science', 1);

-- 2. 用户数据
-- 管理员 (密码: admin123)
INSERT INTO sys_users (username, password, real_name, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Admin', 'admin', 1);

-- 老师 (密码: 123456)
INSERT INTO sys_users (username, password, real_name, role, department_id, status) VALUES
('teacher1', '$2a$10$8K1p/a0dR1xqM8K.QhZP4OQIvIN/Ch0z0aOkJH8p2RQ4yZrQmMXu', 'John Teacher', 'teacher', 1, 1);

-- 学生1 (密码: 123456)
INSERT INTO sys_users (username, password, real_name, role, student_no, class_name, department_id, status) VALUES
('student1', '$2a$10$8K1p/a0dR1xqM8K.QhZP4OQIvIN/Ch0z0aOkJH8p2RQ4yZrQmMXu', 'Alice Student', 'student', '2021001', 'Class A', 2, 1);

-- 学生2 (密码: 123456)
INSERT INTO sys_users (username, password, real_name, role, student_no, class_name, department_id, status) VALUES
('student2', '$2a$10$8K1p/a0dR1xqM8K.QhZP4OQIvIN/Ch0z0aOkJH8p2RQ4yZrQmMXu', 'Bob Student', 'student', '2021002', 'Class A', 2, 1);

-- 3. 教师信息
INSERT INTO teacher (user_id, teacher_code, department_id, title) VALUES
(2, 'T001', 1, 'Professor');

-- 4. 课程数据
INSERT INTO course (course_code, course_name, teacher_id, classroom, week_day, start_time, end_time, semester, weeks, status) VALUES
('CS101', 'Introduction to Computer Science', 1, 'Room 101', 1, '09:00:00', '10:40:00', '2026 Spring', '1-16', 1);

-- 5. 学生选课数据
INSERT INTO student (course_id, student_id) VALUES
(1, 3),  -- student1 选 CS101
(1, 4);  -- student2 选 CS101

-- 6. 考勤记录数据
-- 为每个学生创建一条考勤记录
INSERT INTO attendance (course_id, student_id, week_no, attendance_date, attendance_time, attendance_type, status) VALUES
(1, 3, 1, '2026-03-01', '2026-03-01 08:55:00', 'sign_in', 'normal'),  -- student1 正常
(1, 4, 1, '2026-03-01', '2026-03-01 09:10:00', 'sign_in', 'late');   -- student2 迟到

-- 7. 请假申请数据
INSERT INTO leave_apply (student_id, course_id, leave_type, start_date, end_date, reason, status, teacher_id) VALUES
(3, 1, 'sick', '2026-03-08', '2026-03-08', 'Flu', 'approved', 1);  -- student1 请假已批准

-- 8. RFID设备数据
INSERT INTO rfid_devices (device_code, device_name, device_type, location, classroom, status) VALUES
('RFID001', 'Classroom 101 Reader', 'Reader', 'Building A', 'Room 101', 1);