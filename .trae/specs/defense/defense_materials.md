# 高校课堂考勤系统 - 答辩资料

---

## 一、项目概述

### 1.1 项目背景

随着高校规模的不断扩大，传统的课堂考勤方式（如点名、签到表）已无法满足高效、准确的考勤需求。本项目旨在开发一套基于RFID技术的高校课堂考勤系统，实现学生身份的自动识别和考勤记录功能。

### 1.2 项目目标

| 目标 | 描述 |
|------|------|
| 自动化考勤 | 通过RFID设备自动识别学生身份，无需人工干预 |
| 实时记录 | 实时记录学生考勤信息，支持多种考勤状态 |
| 权限管理 | 支持教师、学生、管理员三种角色的权限管理 |
| 数据统计 | 提供考勤数据统计、查询和报表导出功能 |
| 请假管理 | 实现请假申请和审批流程 |

### 1.3 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| 前端框架 | Vue.js | 3.x |
| 前端构建 | Vite | 6.x |
| UI组件库 | Element Plus | 2.x |
| 后端框架 | Spring Boot | 3.x |
| 数据库 | MySQL | 8.x |
| ORM框架 | MyBatis | 3.x |
| 认证方式 | JWT | - |

---

## 二、系统架构

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                      前端展示层                            │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐   │
│  │ 登录页面 │  │ 仪表盘   │  │ 课程管理 │  │ 考勤管理 │   │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘   │
└───────────────────────────┬─────────────────────────────────┘
                            │ HTTP/HTTPS
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                      后端服务层                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │ 认证服务     │  │ 课程服务     │  │ 考勤服务     │     │
│  │ AuthService  │  │ CourseService│  │ Attendance   │     │
│  └──────────────┘  └──────────────┘  └─────Service──┘     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │ 用户服务     │  │ 请假服务     │  │ 设备服务     │     │
│  │ UserService  │  │ LeaveService │  │ DeviceService│     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└───────────────────────────┬─────────────────────────────────┘
                            │ JDBC
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                      数据存储层                            │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              MySQL 数据库                            │   │
│  │  sys_users | course | attendance | leave_apply     │   │
│  │  departments | teacher | student | rfid_devices    │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 核心流程图

#### 登录流程
```mermaid
sequenceDiagram
    participant User as 用户
    participant Frontend as 前端
    participant Backend as 后端
    participant DB as 数据库

    User->>Frontend: 输入用户名密码
    Frontend->>Backend: POST /api/auth/login
    Backend->>DB: 查询用户信息
    DB-->>Backend: 返回用户记录
    Backend->>Backend: 验证密码
    alt 验证成功
        Backend->>Backend: 生成JWT Token
        Backend-->>Frontend: 返回Token和用户信息
        Frontend->>Frontend: 存储Token到localStorage
        Frontend-->>User: 跳转到仪表盘
    else 验证失败
        Backend-->>Frontend: 返回错误信息
        Frontend-->>User: 显示密码错误
    end
```

#### 考勤流程
```mermaid
sequenceDiagram
    participant RFID as RFID设备
    participant Backend as 后端
    participant DB as 数据库

    RFID->>Backend: POST /api/attendance/record
    Note right of RFID: {rfid_card, course_id}
    Backend->>DB: 查询学生信息
    DB-->>Backend: 返回学生记录
    Backend->>DB: 查询课程信息
    DB-->>Backend: 返回课程记录
    Backend->>Backend: 判断考勤状态(正常/迟到)
    Backend->>DB: 插入考勤记录
    DB-->>Backend: 返回成功
    Backend-->>RFID: 返回考勤结果
```

---

## 三、数据库设计

### 3.1 核心表结构

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `sys_users` | 用户表 | id, username, password, role, status |
| `departments` | 院系表 | id, dept_code, dept_name, parent_id |
| `teacher` | 教师表 | id, user_id, teacher_code, department_id |
| `course` | 课程表 | id, course_code, course_name, teacher_id |
| `student` | 选课表 | id, course_id, student_id |
| `attendance` | 考勤表 | id, course_id, student_id, status |
| `leave_apply` | 请假表 | id, student_id, course_id, status |
| `rfid_devices` | 设备表 | id, device_code, location, status |

### 3.2 表关系图

```mermaid
erDiagram
    sys_users ||--o{ teacher : "关联"
    sys_users ||--o{ student : "关联"
    departments ||--o{ sys_users : "所属"
    departments ||--o{ teacher : "所属"
    teacher ||--o{ course : "授课"
    course ||--o{ student : "选课"
    course ||--o{ attendance : "考勤"
    student ||--o{ attendance : "记录"
    student ||--o{ leave_apply : "申请"
    course ||--o{ leave_apply : "关联"
    teacher ||--o{ leave_apply : "审批"
```

---

## 四、核心功能模块

### 4.1 用户认证模块

| 功能 | 描述 | API接口 |
|------|------|----------|
| 用户登录 | 验证用户名密码，生成Token | `POST /api/auth/login` |
| 用户登出 | 清除Token | `POST /api/auth/logout` |
| Token验证 | 验证Token有效性 | `GET /api/auth/validate` |

### 4.2 课程管理模块

| 功能 | 描述 | API接口 |
|------|------|----------|
| 课程列表 | 查询所有课程 | `GET /api/courses` |
| 添加课程 | 创建新课程 | `POST /api/courses` |
| 修改课程 | 更新课程信息 | `PUT /api/courses/{id}` |
| 删除课程 | 删除指定课程 | `DELETE /api/courses/{id}` |

### 4.3 考勤管理模块

| 功能 | 描述 | API接口 |
|------|------|----------|
| 刷卡考勤 | RFID刷卡记录考勤 | `POST /api/attendance/record` |
| 考勤查询 | 查询考勤记录 | `GET /api/attendance` |
| 统计分析 | 统计考勤数据 | `GET /api/attendance/statistics` |

### 4.4 请假管理模块

| 功能 | 描述 | API接口 |
|------|------|----------|
| 申请请假 | 学生提交请假申请 | `POST /api/leave/apply` |
| 审批请假 | 教师审批请假 | `PUT /api/leave/approve/{id}` |
| 请假列表 | 查询请假记录 | `GET /api/leave` |

---

## 五、安全设计

### 5.1 认证机制

- **JWT Token认证**：无状态认证，Token存储在客户端
- **密码加密**：使用BCrypt算法加密存储密码
- **Token过期**：Token有效期2小时，自动刷新机制

### 5.2 权限控制

| 角色 | 权限 |
|------|------|
| **管理员** | 系统设置、用户管理、数据统计 |
| **教师** | 课程管理、考勤查看、请假审批 |
| **学生** | 查看课程、查看考勤、申请请假 |

### 5.3 安全措施

- **CORS配置**：限制允许的跨域请求来源
- **SQL注入防护**：使用MyBatis参数化查询
- **XSS防护**：前端输入过滤，后端数据验证
- **CSRF防护**：无状态认证天然防护CSRF

---

## 六、部署与运行

### 6.1 环境要求

| 环境 | 版本要求 |
|------|----------|
| JDK | 21+ |
| Node.js | 20+ |
| MySQL | 8.0+ |
| Maven | 3.8+ |

### 6.2 启动步骤

**后端启动：**
```bash
cd kaoqin-backend
mvn spring-boot:run
```

**前端启动：**
```bash
cd kaoqin-frontend
npm install
npm run dev
```

### 6.3 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | http://localhost:5173 |
| 后端API | http://localhost:8080 |

---

## 七、测试数据

### 7.1 登录账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 教师 | teacher1 | 123456 |
| 学生 | student1 | 123456 |
| 学生 | student2 | 123456 |

### 7.2 测试场景

| 场景 | 描述 |
|------|------|
| 正常登录 | 使用admin账号登录系统 |
| 教师授课 | 使用teacher1查看课程和考勤 |
| 学生考勤 | 使用student1查看个人考勤 |
| 请假申请 | 学生提交请假申请 |
| 请假审批 | 教师审批请假申请 |

---

## 八、项目亮点

### 8.1 技术亮点

1. **前后端分离架构**：Vue + Spring Boot微服务架构
2. **JWT无状态认证**：安全高效的身份验证机制
3. **RESTful API设计**：规范的接口设计标准
4. **响应式前端设计**：Element Plus组件库

### 8.2 功能亮点

1. **RFID自动考勤**：无需人工干预，提高考勤效率
2. **智能状态判断**：自动判断正常/迟到/缺席状态
3. **完整权限体系**：三种角色的精细化权限管理
4. **数据可视化**：考勤统计图表展示

### 8.3 扩展性

1. **模块化设计**：易于添加新功能模块
2. **API标准化**：便于第三方系统对接
3. **设备集成**：支持多种RFID设备接入

---

## 九、总结与展望

### 9.1 完成内容

- ✅ 用户认证与权限管理
- ✅ 课程管理功能
- ✅ RFID考勤记录
- ✅ 请假申请与审批
- ✅ 数据统计与报表

### 9.2 待优化内容

- ⬜ 移动端适配
- ⬜ 实时消息推送
- ⬜ 更多设备支持
- ⬜ 数据分析预测

---

**答辩人：** [你的姓名]  
**指导教师：** [指导教师姓名]  
**日期：** [答辩日期]