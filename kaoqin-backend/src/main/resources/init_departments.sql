-- 插入院系数据
-- 学院数据（parent_id为NULL）
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('CS', '计算机科学与技术学院', NULL),
('EE', '电子工程学院', NULL),
('BA', '工商管理学院', NULL);

-- 专业数据（parent_id为对应学院的id）
-- 计算机科学与技术学院的专业
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('CS-01', '计算机科学与技术', 1),
('CS-02', '软件工程', 1);

-- 电子工程学院的专业
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('EE-01', '电子信息工程', 2),
('EE-02', '通信工程', 2);

-- 工商管理学院的专业
INSERT INTO departments (dept_code, dept_name, parent_id) VALUES
('BA-01', '工商管理', 3),
('BA-02', '市场营销', 3);