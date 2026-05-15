# 基于RFID的高校课堂考勤系统

---

## 📋 项目简介

基于RFID（射频识别）技术的高校课堂考勤管理系统，解决传统点名方式效率低、易出错、统计困难等问题。通过RFID刷卡和学号考勤两种方式，实现学生出勤的自动化记录与管理，提高课堂教学管理效率。

### ✨ 系统特点

- 🎯 **自动化考勤**：支持RFID刷卡和学号两种考勤方式
- 📊 **数据统计**：完善的考勤数据统计与报表导出功能
- 📝 **请假流程**：便捷的请假申请与审批流程
- 🔐 **权限管理**：区分学生、教师、管理员三种角色权限
- 📱 **响应式设计**：基于Vue3和Element Plus的现代化UI

---

## 🛠️ 技术栈

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.0 | 核心框架 |
| Spring Security | 3.2.0 | 安全框架 |
| MyBatis | 3.0.3 | 数据访问层 |
| MySQL | 8.0 | 关系型数据库 |
| JWT | 0.12.3 | 身份认证 |
| Apache POI | 5.2.5 | Excel报表导出 |
| JDK | 17+ | Java开发环境 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.0 | 前端框架 |
| Vue Router | 4.2.5 | 路由管理 |
| Pinia | 2.1.7 | 状态管理 |
| Element Plus | 2.5.0 | UI组件库 |
| Axios | 1.6.0 | HTTP客户端 |
| Vite | 5.0.0 | 构建工具 |
| Node.js | 18+ | JavaScript运行时 |

---

## 🎯 功能特性

### 1. 用户管理模块
- 用户登录（支持学生、教师、管理员三种角色）
- 学生管理（添加、修改、删除学生信息）
- 教师管理（添加、修改、删除教师信息）
- 密码修改与重置

### 2. 课程管理模块
- 课程CRUD操作
- 教师授课分配
- 学生选课管理
- 课程信息查询

### 3. 考勤管理模块
- **RFID刷卡考勤**：学生持RFID卡在设备上刷卡自动记录
- **学号考勤**：教师输入学生学号进行考勤
- **手动考勤**：教师手动添加考勤记录
- 考勤状态：正常、迟到、请假、缺勤

### 4. 请假管理模块
- 学生提交请假申请
- 教师审批请假（批准/拒绝）
- 请假记录查询与统计

### 5. 设备管理模块
- RFID设备注册
- 设备信息配置
- 设备状态监控

### 6. 报表导出模块
- 考勤数据统计
- Excel报表导出
- 按课程/学生/时间范围查询

---

## 🚀 快速开始

### 环境要求

- **JDK**: 17+
- **Node.js**: 18+
- **MySQL**: 8.0
- **Maven**: 3.6+

### 后端启动

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd kaoqin
   ```

2. **创建数据库**
   ```sql
   CREATE DATABASE rfid_attendance CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

3. **执行初始化脚本**
   - 位置: `kaoqin-backend/src/main/resources/schema.sql`
   - 执行该脚本创建数据表

4. **配置数据库连接**
   - 修改 `kaoqin-backend/src/main/resources/application.yml`
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/rfid_attendance
       username: root
       password: your_password
   ```

5. **启动后端服务**
   ```bash
   cd kaoqin-backend
   mvn spring-boot:run
   ```
   服务地址: http://localhost:8080

### 前端启动

1. **安装依赖**
   ```bash
   cd kaoqin-frontend
   npm install
   ```

2. **启动开发服务器**
   ```bash
   npm run dev
   ```
   访问地址: http://localhost:5173

### 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员 |
| 教师 | teacher1 | 123456 | 授课教师 |
| 学生 | stu001 | 123456 | 选课学生 |

---

## 📁 项目结构

```
kaoqin/
├── kaoqin-backend/                    # 后端项目
│   ├── src/main/java/com/kaoqin/
│   │   ├── config/                    # 配置类
│   │   │   └── SecurityConfig.java   # 安全配置
│   │   ├── controller/                # 控制器层
│   │   │   ├── AuthController.java    # 认证控制器
│   │   │   ├── UserController.java   # 用户管理
│   │   │   ├── CourseController.java # 课程管理
│   │   │   ├── AttendanceController.java  # 考勤管理
│   │   │   ├── LeaveController.java  # 请假管理
│   │   │   ├── DeviceController.java # 设备管理
│   │   │   ├── DepartmentController.java  # 院系管理
│   │   │   └── ReportController.java # 报表管理
│   │   ├── service/                   # 服务层
│   │   │   ├── AuthService.java
│   │   │   ├── UserService.java
│   │   │   ├── CourseService.java
│   │   │   ├── AttendanceService.java
│   │   │   ├── LeaveService.java
│   │   │   └── ReportService.java
│   │   ├── mapper/                    # 数据访问层
│   │   │   ├── SysUserMapper.java
│   │   │   ├── CourseMapper.java
│   │   │   ├── AttendanceMapper.java
│   │   │   ├── LeaveApplyMapper.java
│   │   │   └── ...
│   │   ├── entity/                    # 实体类
│   │   │   ├── SysUser.java
│   │   │   ├── Course.java
│   │   │   ├── Attendance.java
│   │   │   ├── LeaveApply.java
│   │   │   └── ...
│   │   ├── dto/                       # 数据传输对象
│   │   │   ├── ApiResponse.java
│   │   │   ├── LoginRequest.java
│   │   │   └── LoginResponse.java
│   │   ├── security/                  # 安全模块
│   │   │   ├── JwtTokenProvider.java
│   │   │   └── JwtAuthenticationFilter.java
│   │   └── KaoqinApplication.java    # 启动类
│   └── src/main/resources/
│       ├── mapper/                    # MyBatis XML映射文件
│       ├── application.yml            # 应用配置文件
│       ├── schema.sql                 # 数据库初始化脚本
│       └── init_simple_dataset.sql    # 测试数据脚本
│
└── kaoqin-frontend/                   # 前端项目
    ├── src/
    │   ├── api/                       # API接口封装
    │   │   ├── request.js
    │   │   ├── auth.js
    │   │   ├── user.js
    │   │   ├── course.js
    │   │   ├── attendance.js
    │   │   ├── leave.js
    │   │   └── report.js
    │   ├── router/                    # 路由配置
    │   │   └── index.js
    │   ├── views/                     # 页面组件
    │   │   ├── Login.vue
    │   │   ├── Layout.vue
    │   │   ├── Dashboard.vue
    │   │   ├── StudentManage.vue
    │   │   ├── TeacherManage.vue
    │   │   ├── CourseManage.vue
    │   │   ├── AttendanceManage.vue
    │   │   ├── LeaveManage.vue
    │   │   ├── DeviceManage.vue
    │   │   ├── ReportManage.vue
    │   │   ├── MyAttendance.vue
    │   │   └── MyLeave.vue
    │   ├── App.vue
    │   └── main.js
    ├── index.html
    ├── package.json
    └── vite.config.js
```

---

## 👥 角色权限说明

### 管理员 (admin)
- ✅ 用户管理（学生、教师）
- ✅ 课程管理
- ✅ 考勤管理与查询
- ✅ 请假审批
- ✅ 设备管理
- ✅ 报表导出
- ✅ 系统配置

### 教师 (teacher)
- ✅ 课程管理（所授课程）
- ✅ 考勤管理（所授课程）
- ✅ 请假审批（所授课程）
- ✅ 考勤查询
- ✅ 报表导出
- ❌ 用户管理
- ❌ 设备管理

### 学生 (student)
- ✅ 查看个人考勤记录
- ✅ 提交请假申请
- ✅ 查看个人请假记录
- ✅ 查看课程信息
- ❌ 用户管理
- ❌ 课程管理
- ❌ 设备管理

---

## 🔒 安全机制

### 身份认证
- 采用 **JWT (JSON Web Token)** 实现无状态身份认证
- Token有效期：24小时
- 密码使用 **BCrypt** 算法加密存储

### 权限控制
- 基于角色的访问控制 (RBAC)
- 路由级权限验证
- 接口级权限拦截

---

## 📚 相关文档

- [项目说明文档](./项目说明文档.md)
- [项目详细解释文档](./项目详细解释文档.md)
- [UI设计文档](./UI设计文档.md)

---

## 📄 许可证

本项目仅供学习和研究使用。

---

## 👨‍💻 开发团队

高校课堂考勤系统开发组

---

*文档更新时间：2026-05-15*
