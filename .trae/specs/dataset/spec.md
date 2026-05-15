# 高校课堂考勤系统数据集 - 产品需求文档

## Overview
- **Summary**: 为高校课堂考勤系统创建测试数据集，包含院系、用户、课程、考勤记录等核心数据，用于系统功能验证和演示。
- **Purpose**: 提供完整、真实的测试数据，确保系统在各种场景下稳定运行，同时为前端展示提供丰富的示例数据。
- **Target Users**: 系统开发者、测试人员、演示人员、答辩评审。

## Goals
- 创建完整的院系层级结构数据
- 生成管理员、教师、学生三种角色的用户数据
- 建立课程和选课关联数据
- 生成包含多种状态的考勤记录
- 创建请假申请与审批流程数据
- 配置RFID设备关联数据
- 确保数据之间的关联关系正确无误

## Non-Goals (Out of Scope)
- 不创建实时数据同步机制
- 不包含生产环境的真实用户信息
- 不处理数据迁移或备份方案

## Background & Context
- 系统基于Spring Boot和Vue开发，使用MySQL数据库
- 数据库包含8个核心表：departments、sys_users、teacher、course、student、attendance、leave_apply、rfid_devices
- 数据集需要覆盖系统的所有功能模块，支持登录、课程管理、考勤记录、请假审批等核心流程

## Functional Requirements
- **FR-1**: 创建院系数据，包含学院和专业的层级结构
- **FR-2**: 创建用户数据，包含管理员、教师和学生角色
- **FR-3**: 创建教师详细信息，关联用户和院系
- **FR-4**: 创建课程数据，关联授课教师
- **FR-5**: 创建学生选课数据，建立课程与学生的关联
- **FR-6**: 创建考勤记录，包含正常、迟到、请假、缺席等状态
- **FR-7**: 创建请假申请，包含待审批、已批准、已拒绝状态
- **FR-8**: 创建RFID设备数据，关联到具体教室

## Non-Functional Requirements
- **NFR-1**: 数据真实合理，符合高校实际场景
- **NFR-2**: 数据关联关系正确，外键约束完整
- **NFR-3**: 数据量足够支撑系统测试和演示
- **NFR-4**: 包含各种边界情况和典型场景

## Constraints
- **Technical**: MySQL 8.0+，使用SQL语句插入数据
- **Dependencies**: 依赖于已创建的数据库表结构（schema.sql）

## Assumptions
- 数据库表结构已通过schema.sql创建
- 密码使用BCrypt加密，默认密码统一为123456
- 所有表的外键约束已正确设置

## Acceptance Criteria

### AC-1: 院系数据创建
- **Given**: 数据库表结构已创建
- **When**: 执行院系数据插入脚本
- **Then**: departments表中包含3个学院，每个学院包含2个专业
- **Verification**: `programmatic`

### AC-2: 用户数据创建
- **Given**: 院系数据已创建
- **When**: 执行用户数据插入脚本
- **Then**: sys_users表中包含1个管理员、5个教师、20个学生
- **Verification**: `programmatic`

### AC-3: 教师信息创建
- **Given**: 用户数据已创建
- **When**: 执行教师信息插入脚本
- **Then**: teacher表中包含5个教师，关联到正确的用户和院系
- **Verification**: `programmatic`

### AC-4: 课程数据创建
- **Given**: 教师数据已创建
- **When**: 执行课程数据插入脚本
- **Then**: course表中包含10门课程，关联到正确的教师
- **Verification**: `programmatic`

### AC-5: 学生选课数据创建
- **Given**: 课程和学生数据已创建
- **When**: 执行学生选课数据插入脚本
- **Then**: student表中每个学生至少选修2门课程
- **Verification**: `programmatic`

### AC-6: 考勤记录数据创建
- **Given**: 课程和学生选课数据已创建
- **When**: 执行考勤记录插入脚本
- **Then**: attendance表包含正常、迟到、请假、缺席等状态
- **Verification**: `programmatic`

### AC-7: 请假申请数据创建
- **Given**: 课程和学生数据已创建
- **When**: 执行请假申请插入脚本
- **Then**: leave_apply表包含待审批、已批准、已拒绝状态
- **Verification**: `programmatic`

### AC-8: RFID设备数据创建
- **Given**: 数据库表结构已创建
- **When**: 执行RFID设备数据插入脚本
- **Then**: rfid_devices表包含至少5个设备，关联到教室
- **Verification**: `programmatic`

## Open Questions
- [ ] 是否需要包含特定的测试场景数据？
- [ ] 考勤记录的时间范围应该设置为多久？
- [ ] 是否需要创建特定的异常情况数据？