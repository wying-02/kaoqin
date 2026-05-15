# 高校课堂考勤系统数据集 - 实现计划

## [x] Task 1: 创建院系数据
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 创建3个学院：计算机科学与技术学院、电子工程学院、工商管理学院
  - 每个学院创建2个专业
  - 建立学院-专业的层级关系（parent_id字段）
- **Acceptance Criteria Addressed**: AC-1
- **Test Requirements**:
  - `programmatic` TR-1.1: departments表包含至少6条记录
  - `programmatic` TR-1.2: 学院parent_id为NULL，专业parent_id为对应学院ID
- **Notes**: 使用SQL INSERT语句，确保dept_code唯一

## [x] Task 2: 创建用户数据
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 创建1个管理员（admin，密码admin123）
  - 创建5个教师，分配到各学院
  - 创建20个学生，分配到各专业
  - 密码使用BCrypt加密
- **Acceptance Criteria Addressed**: AC-2
- **Test Requirements**:
  - `programmatic` TR-2.1: sys_users表包含26条记录
  - `programmatic` TR-2.2: 包含admin、teacher、student三种角色
- **Notes**: 使用预生成的BCrypt哈希值，确保密码可验证

## [x] Task 3: 创建教师信息数据
- **Priority**: P0
- **Depends On**: Task 2
- **Description**: 
  - 为5个教师创建详细信息
  - 包含教师工号、所属院系、职称
  - 关联到对应的用户ID
- **Acceptance Criteria Addressed**: AC-3
- **Test Requirements**:
  - `programmatic` TR-3.1: teacher表包含5条记录
  - `programmatic` TR-3.2: 教师记录关联正确的user_id和department_id
- **Notes**: 确保教师工号唯一

## [x] Task 4: 创建课程数据
- **Priority**: P0
- **Depends On**: Task 3
- **Description**: 
  - 创建10门课程，关联到各教师
  - 包含课程代码、名称、教室、上课时间
  - 分布在不同学院和教师
- **Acceptance Criteria Addressed**: AC-4
- **Test Requirements**:
  - `programmatic` TR-4.1: course表包含10条记录
  - `programmatic` TR-4.2: 每门课程关联正确的teacher_id
- **Notes**: 课程时间安排合理，避免冲突

## [x] Task 5: 创建学生选课数据
- **Priority**: P0
- **Depends On**: Task 4
- **Description**: 
  - 为每个学生分配至少2门课程
  - 确保选课记录唯一（course_id + student_id）
  - 关联到正确的课程和学生
- **Acceptance Criteria Addressed**: AC-5
- **Test Requirements**:
  - `programmatic` TR-5.1: student表包含至少40条记录
  - `programmatic` TR-5.2: 每个学生至少有2条选课记录
- **Notes**: 避免重复的选课记录

## [x] Task 6: 创建考勤记录数据
- **Priority**: P1
- **Depends On**: Task 5
- **Description**: 
  - 为每个学生每门课程创建考勤记录
  - 包含正常、迟到、请假、缺席等状态
  - 覆盖不同周次和日期
- **Acceptance Criteria Addressed**: AC-6
- **Test Requirements**:
  - `programmatic` TR-6.1: attendance表包含足够记录
  - `programmatic` TR-6.2: 包含多种考勤状态
- **Notes**: 考勤时间符合课程安排

## [x] Task 7: 创建请假申请数据
- **Priority**: P1
- **Depends On**: Task 4, Task 5
- **Description**: 
  - 创建至少5个请假申请
  - 包含待审批、已批准、已拒绝状态
  - 关联到学生、课程和教师
- **Acceptance Criteria Addressed**: AC-7
- **Test Requirements**:
  - `programmatic` TR-7.1: leave_apply表包含至少5条记录
  - `programmatic` TR-7.2: 包含不同请假状态
- **Notes**: 请假原因合理

## [x] Task 8: 创建RFID设备数据
- **Priority**: P1
- **Depends On**: None
- **Description**: 
  - 创建至少5个RFID设备
  - 包含设备编码、名称、类型、位置
  - 关联到对应的教室
- **Acceptance Criteria Addressed**: AC-8
- **Test Requirements**:
  - `programmatic` TR-8.1: rfid_devices表包含至少5条记录
  - `programmatic` TR-8.2: 设备关联正确的教室
- **Notes**: 设备状态设置为在线

## [x] Task 9: 验证数据完整性
- **Priority**: P0
- **Depends On**: Task 1-8
- **Description**: 
  - 验证所有表的数据完整性
  - 检查外键关联是否正确
  - 确保数据逻辑关系正确
- **Acceptance Criteria Addressed**: All
- **Test Requirements**:
  - `programmatic` TR-9.1: 所有表数据量符合要求
  - `programmatic` TR-9.2: 无违反外键约束的记录
- **Notes**: 使用SQL查询验证数据完整性