# 基于RFID的高校课堂考勤系统 - 实现计划

## 一、项目概述

### 1.1 系统目标
开发一套基于RFID技术的高校课堂考勤系统，实现学生身份的自动识别、考勤记录、权限管理、数据统计、请假审批等功能。

### 1.2 技术架构
- **后端框架**: Spring Boot 3.x + Java 17
- **前端框架**: Vue 3 + Element Plus
- **数据库**: MySQL 8.0
- **RFID接口**: HTTP API（模拟一卡通接口）
- **身份认证**: JWT + Spring Security
- **报表导出**: Apache POI (Excel)

---

## 二、RFID方案设计

### 2.1 方案说明
由于课程设计阶段不购买实际RFID设备，系统采用**模拟+接口预留**的方式实现：

1. **一卡通对接接口**: 预留HTTP接口，可对接学校一卡通系统的学生RFID卡号数据
2. **无卡学生支持**: 为新学期学生、系统升级等场景提供**学号登录考勤**作为备用方案
3. **模拟RFID服务**: 提供模拟RFID数据接口，用于开发调试

### 2.2 RFID卡号管理策略
- 学生注册时需绑定RFID卡号（对一卡通系统开放接口）
- 无一卡通的学生可使用学号+密码方式验证身份
- 支持批量导入/更新学生RFID卡号
- 系统自动检测卡号有效性

---

## 三、功能模块规划

### 3.1 权限认证模块
- 用户登录/登出（JWT Token）
- 角色权限控制（Spring Security + 动态权限）
- 密码修改与安全

### 3.2 用户管理模块
- 用户CRUD（学生、教师、管理员）
- 批量导入/导出用户（支持Excel）
- 学生RFID卡号批量绑定
- 个人信息管理
- 密码重置

### 3.3 课程管理模块
- 课程CRUD
- 课程与教师关联
- 课程学生名单管理
- 课程表管理（按星期、时间安排）

### 3.4 考勤管理模块
- **自动考勤**: RFID读取学生卡 → 自动签到/签退
- **学号考勤**: 无卡学生使用学号+密码验证考勤
- **手动考勤**: 教师手动点名考勤
- **考勤规则**: 设置考勤时间段（上课前/后多久内有效）
- **考勤状态**:
  - ✓ 正常（normal）- 上课时间前刷卡
  - 迟到（late）- 超过上课时间但尚在迟到时限内
  - 请假（leave）- 已通过请假审批
  - ✗ 缺勤（absent）- 未刷卡且无请假

### 3.5 请假管理模块
- 学生提交请假申请（事假、病假等）
- 请假时间范围设置
- 教师审批请假
- 请假状态：待审批、已批准、已拒绝

### 3.6 数据统计与报表模块
- 个人考勤统计
- 课程考勤统计
- 班级考勤统计
- **考勤报表导出（Excel）**

---

## 四、考勤报表格式

### 4.1 报表要求
- **周期**: 每门课程一张表，贯穿整个学期
- **格式**: Excel表格，便于打印和存档

### 4.2 报表内容
| 班级 | 学号 | 姓名 | 第1周 | 第2周 | 第3周 | ... | 第16周 |
|------|------|------|-------|-------|-------|-----|--------|

**考勤状态标注**:
- **✓** - 正常出勤
- **假** - 请假（已审批）
- **✗** - 缺勤

### 4.3 导出功能
- 按课程导出学期考勤表
- 支持选定周次范围
- 自动标记请假学生

---

## 五、数据库设计

### 5.1 核心表结构（数据库名：rfid_attendance）
```
sys_users        # 用户表（包含学生、教师、管理员）
course           # 课程表
student          # 课程学生关联表
attendance       # 考勤记录表
leave_apply      # 请假申请表
rfid_devices     # RFID设备表
teacher          # 教师表
departments      # 院系表
```

### 5.2 表结构详细设计

#### sys_users (用户表)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| username | VARCHAR(50) | 用户名/学号 |
| password | VARCHAR(100) | 密码（加密存储） |
| real_name | VARCHAR(50) | 真实姓名 |
| role | VARCHAR(20) | 角色：student/teacher/admin |
| rfid_card | VARCHAR(50) | RFID卡号 |
| student_no | VARCHAR(50) | 学号（学生专属） |
| class_name | VARCHAR(100) | 班级 |
| phone | VARCHAR(20) | 联系电话 |
| email | VARCHAR(100) | 邮箱 |
| department_id | BIGINT | 所属院系 |
| status | TINYINT | 状态：0禁用 1启用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### course (课程表)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| course_code | VARCHAR(50) | 课程代码 |
| course_name | VARCHAR(100) | 课程名称 |
| teacher_id | BIGINT | 授课教师ID |
| classroom | VARCHAR(100) | 教室 |
| week_day | TINYINT | 星期几(1-7) |
| start_time | TIME | 开始时间 |
| end_time | TIME | 结束时间 |
| semester | VARCHAR(20) | 学期(如2024-1) |
| weeks | VARCHAR(100) | 上课周次(如1-16周) |
| status | TINYINT | 状态 |
| create_time | DATETIME | 创建时间 |

#### student (课程学生关联表)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| course_id | BIGINT | 课程ID |
| student_id | BIGINT | 学生ID |
| create_time | DATETIME | 创建时间 |

#### attendance (考勤记录表)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| course_id | BIGINT | 课程ID |
| student_id | BIGINT | 学生ID |
| rfid_card | VARCHAR(50) | RFID卡号 |
| week_no | INT | 周次(1-16) |
| attendance_date | DATE | 考勤日期 |
| attendance_time | DATETIME | 考勤时间 |
| attendance_type | VARCHAR(20) | 考勤类型：sign_in/sign_out |
| status | VARCHAR(20) | 状态：normal/late/leave/absent |
| create_time | DATETIME | 创建时间 |

#### leave_apply (请假申请表)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| student_id | BIGINT | 申请人ID |
| course_id | BIGINT | 课程ID |
| leave_type | VARCHAR(20) | 请假类型：sick/personal |
| start_date | DATE | 开始日期 |
| end_date | DATE | 结束日期 |
| reason | TEXT | 请假原因 |
| status | VARCHAR(20) | 状态：pending/approved/rejected |
| teacher_id | BIGINT | 审批教师ID |
| approve_time | DATETIME | 审批时间 |
| approve_comment | TEXT | 审批意见 |
| create_time | DATETIME | 申请时间 |

#### rfid_devices (RFID设备表)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| device_code | VARCHAR(50) | 设备编码 |
| device_name | VARCHAR(100) | 设备名称 |
| device_type | VARCHAR(20) | 设备类型 |
| location | VARCHAR(100) | 安装位置 |
| classroom | VARCHAR(100) | 关联教室 |
| api_url | VARCHAR(255) | 对接API地址 |
| status | TINYINT | 状态：0离线 1在线 |
| last_heartbeat | DATETIME | 最后心跳时间 |
| create_time | DATETIME | 创建时间 |

#### teacher (教师表)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| user_id | BIGINT | 用户ID |
| teacher_code | VARCHAR(50) | 教师工号 |
| department_id | BIGINT | 所属院系 |
| title | VARCHAR(50) | 职称 |
| create_time | DATETIME | 创建时间 |

#### departments (院系表)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| dept_code | VARCHAR(50) | 院系代码 |
| dept_name | VARCHAR(100) | 院系名称 |
| parent_id | BIGINT | 上级院系 |
| create_time | DATETIME | 创建时间 |

---

## 六、前端页面规划

### 6.1 登录页
- 用户名/密码登录
- 角色展示（学生、教师、管理员）

### 6.2 学生端
- 个人考勤查询（按课程、按周次筛选）
- 请假申请（选择课程、日期、类型、原因）
- 我的请假记录（状态跟踪）

### 6.3 教师端
- 我的课程列表
- 课程考勤管理（查看/手动录入）
- 请假审批（批量审批）
- 考勤报表导出（Excel格式）

### 6.4 管理员端
- 用户管理（学生、教师、管理员CRUD）
- 课程管理
- RFID设备管理
- 院系管理
- 数据统计看板
- 系统设置

---

## 七、实现步骤

### 第一阶段：基础架构搭建
1. 创建Spring Boot项目，配置pom.xml依赖
2. 配置MySQL数据库连接（数据库名：rfid_attendance）
3. 创建数据库表结构（8张表）
4. 配置Spring Security + JWT
5. 创建Vue 3项目，配置Element Plus

### 第二阶段：核心功能开发
6. 实现用户管理（含RFID卡号绑定）
7. 实现课程管理
8. 实现考勤管理（含学号考勤备用方案）
9. 实现请假申请与审批流程

### 第三阶段：报表功能开发
10. 实现考勤数据统计
11. 实现考勤报表Excel导出功能
12. 前端界面优化

### 第四阶段：测试与完善
13. 单元测试与集成测试
14. 系统优化与bug修复
15. 完成文档

---

## 八、项目目录结构

### 后端 (Spring Boot)
```
kaoqin-backend/
├── src/main/java/com/kaoqin/
│   ├── config/          # 配置类
│   ├── controller/      # 控制器
│   ├── service/        # 服务层
│   ├── mapper/         # 数据访问层
│   ├── entity/         # 实体类
│   ├── dto/             # 数据传输对象
│   ├── security/       # 安全相关
│   ├── rfid/           # RFID对接服务
│   └── KaoqinApplication.java
├── src/main/resources/
│   ├── mapper/         # MyBatis映射文件
│   ├── application.yml
│   └── schema.sql
└── pom.xml
```

### 前端 (Vue 3)
```
kaoqin-frontend/
├── src/
│   ├── api/            # API接口
│   ├── components/     # 公共组件
│   ├── views/         # 页面
│   ├── router/        # 路由
│   ├── store/         # 状态管理
│   ├── utils/         # 工具函数
│   └── App.vue
├── public/
└── package.json
```

---

## 九、关键技术点

1. **RFID卡号对接**: HTTP接口对接一卡通系统，模拟服务用于开发测试
2. **无卡学生考勤**: 学号+密码验证方式作为备用考勤手段
3. **考勤状态判定**: 根据刷卡时间与课程时间自动判定考勤状态
4. **请假联动**: 请假审批通过后自动标记对应时段考勤状态为"请假"
5. **报表生成**: 使用Apache POI生成Excel格式考勤报表
6. **数据安全**: 密码加密存储，JWT Token认证

---

## 十、待确认事项

以下事项已根据您的描述确定：
- ✓ RFID方案：模拟接口 + 一卡通预留接口
- ✓ 无卡学生支持：学号考勤备用方案
- ✓ 考勤报表格式：班级/学号/姓名/周次，✓正常/假请假/✗缺勤
- ✓ 通知功能：无需实现
