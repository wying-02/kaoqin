-- 数据库创建
DROP DATABASE IF EXISTS rfid_attendance;
CREATE DATABASE rfid_attendance DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE rfid_attendance;

-- 1. 院系表
CREATE TABLE IF NOT EXISTS departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dept_code VARCHAR(50) NOT NULL COMMENT '院系代码',
    dept_name VARCHAR(100) NOT NULL COMMENT '院系名称',
    parent_id BIGINT DEFAULT NULL COMMENT '上级院系',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_dept_code (dept_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院系表';

-- 2. 用户表（包含学生、教师、管理员）
CREATE TABLE IF NOT EXISTS sys_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL COMMENT '用户名/学号',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(255) NOT NULL COMMENT '真实姓名',
    role VARCHAR(50) NOT NULL COMMENT '角色：student/teacher/admin',
    rfid_card VARCHAR(100) DEFAULT NULL COMMENT 'RFID卡号',
    student_no VARCHAR(50) DEFAULT NULL COMMENT '学号',
    class_name VARCHAR(100) DEFAULT NULL COMMENT '班级',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    department_id BIGINT DEFAULT NULL COMMENT '所属院系',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_rfid_card (rfid_card),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_department_id (department_id),
    KEY idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3. 教师表
CREATE TABLE IF NOT EXISTS teacher (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    teacher_code VARCHAR(50) NOT NULL COMMENT '教师工号',
    department_id BIGINT DEFAULT NULL COMMENT '所属院系',
    title VARCHAR(50) DEFAULT NULL COMMENT '职称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_teacher_code (teacher_code),
    UNIQUE KEY uk_user_id (user_id),
    KEY idx_department_id (department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- 4. 课程表
CREATE TABLE IF NOT EXISTS course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(50) NOT NULL COMMENT '课程代码',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    teacher_id BIGINT NOT NULL COMMENT '授课教师ID',
    classroom VARCHAR(100) DEFAULT NULL COMMENT '教室',
    week_day TINYINT DEFAULT NULL COMMENT '星期几(1-7)',
    start_time TIME DEFAULT NULL COMMENT '开始时间',
    end_time TIME DEFAULT NULL COMMENT '结束时间',
    semester VARCHAR(20) DEFAULT NULL COMMENT '学期',
    weeks VARCHAR(100) DEFAULT NULL COMMENT '上课周次',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_course_code (course_code),
    KEY idx_teacher_id (teacher_id),
    KEY idx_semester (semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 5. 课程学生关联表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL COMMENT '课程ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_course_student (course_id, student_id),
    KEY idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程学生关联表';

-- 6. 考勤记录表
CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL COMMENT '课程ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    rfid_card VARCHAR(100) DEFAULT NULL COMMENT 'RFID卡号',
    week_no INT DEFAULT NULL COMMENT '周次',
    attendance_date DATE DEFAULT NULL COMMENT '考勤日期',
    attendance_time DATETIME DEFAULT NULL COMMENT '考勤时间',
    attendance_type VARCHAR(50) DEFAULT NULL COMMENT '考勤类型：sign_in/sign_out',
    status VARCHAR(50) DEFAULT NULL COMMENT '状态：normal/late/leave/absent',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_course_id (course_id),
    KEY idx_student_id (student_id),
    KEY idx_attendance_date (attendance_date),
    KEY idx_course_date (course_id, attendance_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- 7. 请假申请表
CREATE TABLE IF NOT EXISTS leave_apply (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '申请人ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    leave_type VARCHAR(50) DEFAULT NULL COMMENT '请假类型：sick/personal',
    start_date DATE DEFAULT NULL COMMENT '开始日期',
    end_date DATE DEFAULT NULL COMMENT '结束日期',
    reason TEXT DEFAULT NULL COMMENT '请假原因',
    status VARCHAR(50) DEFAULT 'pending' COMMENT '状态：pending/approved/rejected',
    teacher_id BIGINT DEFAULT NULL COMMENT '审批教师ID',
    approve_time DATETIME DEFAULT NULL COMMENT '审批时间',
    approve_comment TEXT DEFAULT NULL COMMENT '审批意见',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    KEY idx_student_id (student_id),
    KEY idx_course_id (course_id),
    KEY idx_status (status),
    KEY idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';

-- 8. RFID设备表
CREATE TABLE IF NOT EXISTS rfid_devices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_code VARCHAR(50) NOT NULL COMMENT '设备编码',
    device_name VARCHAR(100) DEFAULT NULL COMMENT '设备名称',
    device_type VARCHAR(50) DEFAULT NULL COMMENT '设备类型',
    location VARCHAR(100) DEFAULT NULL COMMENT '安装位置',
    classroom VARCHAR(100) DEFAULT NULL COMMENT '关联教室',
    api_url VARCHAR(255) DEFAULT NULL COMMENT '对接API地址',
    status TINYINT DEFAULT 0 COMMENT '状态：0离线 1在线',
    last_heartbeat DATETIME DEFAULT NULL COMMENT '最后心跳时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_device_code (device_code),
    KEY idx_classroom (classroom)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RFID设备表';

-- 初始化管理员账号 (密码: admin123)
INSERT INTO sys_users (username, password, real_name, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 'admin', 1);