-- 插入院系数据
-- 学院数据（parent_id为NULL）
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('CS', 'Computer Science and Technology', NULL),
('EE', 'Electronic Engineering', NULL),
('BA', 'Business Administration', NULL);

-- 专业数据（parent_id为对应学院的id）
-- 计算机科学与技术学院的专业
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('CS-01', 'Computer Science', 1),
('CS-02', 'Software Engineering', 1);

-- 电子工程学院的专业
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('EE-01', 'Electronic Information Engineering', 2),
('EE-02', 'Communication Engineering', 2);

-- 工商管理学院的专业
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('BA-01', 'Business Administration', 3),
('BA-02', 'Marketing', 3);