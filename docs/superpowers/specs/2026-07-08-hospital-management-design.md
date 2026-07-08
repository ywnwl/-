# 医院信息管理系统设计规格

日期：2026-07-08

## 1. 项目目标

本项目定位为课程/毕业设计演示版医院信息管理系统。系统需要兼顾医院官网首页的展示效果和医院业务管理系统的完整流程，使用 Vue 前端、Spring Boot 后端和 MySQL 数据库实现。

核心目标：

- 首页呈现正式、美观的医院门户风格。
- 支持病人、医生、药师、管理员四类身份。
- 跑通预约挂号、模拟缴费、医生诊断、电子病历、处方开立、药师审核发药、库存扣减的闭环流程。
- 后台支持基础数据维护和费用统计，适合毕业设计展示。

## 2. 技术架构

项目采用前后端分离，并放在同一个仓库中管理。

- `backend/`：Spring Boot 后端，提供 REST API。
- `frontend/`：Vue 前端，提供官网首页、登录注册和各角色工作台。
- `docs/sql/`：MySQL 建表脚本和初始化演示数据。

推荐技术栈：

- 前端：Vue 3、Vite、Element Plus、Pinia、Vue Router、Axios。
- 后端：Spring Boot、Spring MVC、Spring Data JPA、MySQL Connector。
- 权限：JWT 简化登录认证，登录时提交账号、密码和角色。
- 数据库：MySQL，提供初始化演示账号、科室、医生、药师、病人、药品、排班、新闻公告和轮播图数据。

## 3. 角色与注册规则

系统包含四类角色：

- 病人：可自助注册，注册后可直接登录。
- 医生：可提交注册申请，默认待审核，管理员审核通过后才能登录医生工作台。
- 药师：可提交注册申请，默认待审核，管理员审核通过后才能登录药师工作台。
- 管理员：不开放公开注册。系统初始化一个超级管理员，后续管理员账号只能由管理员后台创建。

统一登录页提供账号、密码和身份选择。若账号角色与选择身份不匹配，后端拒绝登录。

## 4. 首页设计

首页采用正式医院门户风格，参考北京地区三甲医院官网的常见结构，但结合系统入口需求进行简化。

首页首屏结构：

- 顶部信息栏：服务热线、地址、门诊时间。
- 主导航：首页、医院概况、预约挂号、科室导航、医生介绍、就医指南、新闻公告。
- 右上角身份登录下拉：病人入口、医生入口、药师入口、管理员入口。
- 大图轮播：展示医院外景、门诊服务、智慧诊疗等主题。
- 首屏底部信息条：医院新闻、通知公告、快捷服务。

快捷服务包括：

- 预约挂号
- 模拟缴费
- 电子病历
- 药房发药

首页轮播图、新闻和公告由管理员后台维护。

## 5. 页面结构

### 5.1 公共页面

- `/`：医院官网首页。
- `/login`：统一登录页。
- `/register/patient`：病人注册。
- `/register/doctor`：医生申请注册。
- `/register/pharmacist`：药师申请注册。
- `/departments`：科室介绍。
- `/doctors`：医生介绍。
- `/news`：新闻公告列表。

### 5.2 病人端

根路径：`/patient`

- `/patient/dashboard`：个人首页，展示预约状态、待缴费、病历和处方状态。
- `/patient/appointments/new`：预约挂号。
- `/patient/appointments`：我的预约。
- `/patient/orders`：缴费中心。
- `/patient/records`：我的病历。
- `/patient/prescriptions`：我的处方。
- `/patient/profile`：个人资料。

### 5.3 医生端

根路径：`/doctor`

- `/doctor/dashboard`：医生工作台。
- `/doctor/appointments`：预约患者列表。
- `/doctor/diagnosis/:appointmentId`：诊断与开方。
- `/doctor/records`：历史诊断。
- `/doctor/medicines`：药品查询。

### 5.4 药师端

根路径：`/pharmacist`

- `/pharmacist/dashboard`：药师工作台。
- `/pharmacist/prescriptions`：处方审核。
- `/pharmacist/dispensing`：发药管理。
- `/pharmacist/medicines`：药品库存。

### 5.5 管理员端

根路径：`/admin`

- `/admin/dashboard`：后台首页。
- `/admin/users`：用户与审核。
- `/admin/departments`：科室管理。
- `/admin/doctors`：医生管理。
- `/admin/pharmacists`：药师管理。
- `/admin/patients`：病人管理。
- `/admin/schedules`：医生排班。
- `/admin/medicines`：药品管理。
- `/admin/news`：新闻公告和轮播管理。
- `/admin/statistics`：费用统计。

## 6. 核心业务流程

1. 病人注册并登录。
2. 病人选择科室、医生、日期和时间段，提交预约挂号。
3. 系统生成预约记录和挂号订单。
4. 病人模拟支付挂号费。
5. 医生在工作台查看已支付且有效的预约。
6. 医生录入基础病历，包括主诉、诊断结果和医嘱。
7. 医生选择药品并开具处方。
8. 系统生成处方药费订单。
9. 病人模拟支付处方药费。
10. 药师审核处方并检查库存。
11. 药师发药，系统扣减药品库存并记录库存流水。
12. 病人查看预约记录、缴费记录、病历和处方状态。
13. 管理员维护用户、审核申请、科室、医生、药师、排班、药品、新闻公告和轮播图。

## 7. 排班设计

因为系统支持预约挂号，需要保留简化排班表。排班由管理员维护，不做复杂自动排班。

排班字段：

- 医生
- 日期
- 时间段：上午、下午
- 总号源
- 剩余号源
- 状态：可预约、停诊

预约成功后扣减剩余号源；取消预约时恢复号源。

## 8. 数据库表设计

### 8.1 `users`

统一用户表。

字段：

- `id`
- `username`
- `password`
- `real_name`
- `phone`
- `role`
- `status`
- `created_at`

`role`：`ADMIN`、`DOCTOR`、`PHARMACIST`、`PATIENT`

`status`：`PENDING`、`ACTIVE`、`DISABLED`

### 8.2 `departments`

科室表。

字段：

- `id`
- `name`
- `description`
- `location`
- `status`

### 8.3 `doctors`

医生资料表。

字段：

- `id`
- `user_id`
- `department_id`
- `title`
- `specialty`
- `consultation_fee`
- `introduction`

### 8.4 `pharmacists`

药师资料表。

字段：

- `id`
- `user_id`
- `employee_no`
- `title`

### 8.5 `patients`

病人资料表。

字段：

- `id`
- `user_id`
- `gender`
- `age`
- `id_card`
- `address`
- `medical_card_no`

### 8.6 `doctor_schedules`

医生排班表。

字段：

- `id`
- `doctor_id`
- `work_date`
- `time_slot`
- `total_quota`
- `available_quota`
- `status`

### 8.7 `appointments`

预约挂号表。

字段：

- `id`
- `patient_id`
- `doctor_id`
- `schedule_id`
- `appointment_no`
- `status`
- `symptom_desc`
- `created_at`

预约状态：

- `PENDING_PAYMENT`：待支付挂号费。
- `PAID`：已支付，待就诊。
- `COMPLETED`：已完成诊断。
- `CANCELLED`：已取消。

### 8.8 `orders`

订单表。

字段：

- `id`
- `order_no`
- `patient_id`
- `order_type`
- `related_id`
- `amount`
- `status`
- `paid_at`
- `created_at`

`order_type`：`REGISTRATION`、`PRESCRIPTION`

订单状态：

- `UNPAID`
- `PAID`
- `CANCELLED`

### 8.9 `medical_records`

基础病历表。

字段：

- `id`
- `appointment_id`
- `patient_id`
- `doctor_id`
- `chief_complaint`
- `diagnosis`
- `advice`
- `created_at`

### 8.10 `prescriptions`

处方表。

字段：

- `id`
- `record_id`
- `patient_id`
- `doctor_id`
- `status`
- `total_amount`
- `created_at`
- `reviewed_by`
- `reviewed_at`

处方状态：

- `PENDING_PAYMENT`：待支付药费。
- `PAID`：已支付，待审核。
- `APPROVED`：审核通过，待发药。
- `REJECTED`：审核驳回。
- `DISPENSED`：已发药。

### 8.11 `prescription_items`

处方明细表。

字段：

- `id`
- `prescription_id`
- `medicine_id`
- `quantity`
- `usage_text`
- `dosage`
- `amount`

### 8.12 `medicines`

药品表。

字段：

- `id`
- `name`
- `specification`
- `manufacturer`
- `unit`
- `price`
- `stock`
- `status`

### 8.13 `inventory_logs`

库存流水表。

字段：

- `id`
- `medicine_id`
- `change_type`
- `quantity`
- `before_stock`
- `after_stock`
- `operator_id`
- `remark`
- `created_at`

### 8.14 `news`

新闻、公告和轮播图表。

字段：

- `id`
- `title`
- `content`
- `type`
- `image_url`
- `link_url`
- `status`
- `published_at`
- `created_at`

`type`：`NEWS`、`NOTICE`、`BANNER`

### 8.15 `operation_logs`

操作日志表，作为增强展示功能。

字段：

- `id`
- `user_id`
- `action`
- `module`
- `detail`
- `created_at`

## 9. 后端接口设计

### 9.1 认证与注册

- `POST /api/auth/login`
- `POST /api/auth/register/patient`
- `POST /api/auth/register/doctor`
- `POST /api/auth/register/pharmacist`
- `GET /api/auth/me`
- `POST /api/auth/logout`

### 9.2 首页

- `GET /api/home/banners`
- `GET /api/home/news`
- `GET /api/home/notices`
- `GET /api/home/departments`
- `GET /api/home/doctors`

### 9.3 病人端

- `GET /api/patient/profile`
- `PUT /api/patient/profile`
- `GET /api/patient/departments`
- `GET /api/patient/doctors?departmentId=`
- `GET /api/patient/schedules?doctorId=&date=`
- `POST /api/patient/appointments`
- `GET /api/patient/appointments`
- `POST /api/patient/appointments/{id}/cancel`
- `GET /api/patient/orders`
- `POST /api/patient/orders/{id}/pay`
- `GET /api/patient/medical-records`
- `GET /api/patient/prescriptions`

### 9.4 医生端

- `GET /api/doctor/dashboard`
- `GET /api/doctor/appointments?date=&status=`
- `GET /api/doctor/appointments/{id}`
- `POST /api/doctor/appointments/{id}/diagnose`
- `POST /api/doctor/prescriptions`
- `GET /api/doctor/medical-records`
- `GET /api/doctor/medicines`

### 9.5 药师端

- `GET /api/pharmacist/dashboard`
- `GET /api/pharmacist/prescriptions?status=`
- `GET /api/pharmacist/prescriptions/{id}`
- `POST /api/pharmacist/prescriptions/{id}/approve`
- `POST /api/pharmacist/prescriptions/{id}/reject`
- `POST /api/pharmacist/prescriptions/{id}/dispense`
- `GET /api/pharmacist/medicines`

### 9.6 管理员端

- `GET /api/admin/dashboard`
- `GET /api/admin/users`
- `POST /api/admin/users`
- `PUT /api/admin/users/{id}`
- `DELETE /api/admin/users/{id}`
- `POST /api/admin/users/{id}/approve`
- `GET /api/admin/departments`
- `POST /api/admin/departments`
- `PUT /api/admin/departments/{id}`
- `DELETE /api/admin/departments/{id}`
- `GET /api/admin/doctors`
- `POST /api/admin/doctors`
- `PUT /api/admin/doctors/{id}`
- `DELETE /api/admin/doctors/{id}`
- `GET /api/admin/pharmacists`
- `POST /api/admin/pharmacists`
- `PUT /api/admin/pharmacists/{id}`
- `DELETE /api/admin/pharmacists/{id}`
- `GET /api/admin/patients`
- `POST /api/admin/patients`
- `PUT /api/admin/patients/{id}`
- `DELETE /api/admin/patients/{id}`
- `GET /api/admin/schedules`
- `POST /api/admin/schedules`
- `PUT /api/admin/schedules/{id}`
- `DELETE /api/admin/schedules/{id}`
- `GET /api/admin/medicines`
- `POST /api/admin/medicines`
- `PUT /api/admin/medicines/{id}`
- `DELETE /api/admin/medicines/{id}`
- `GET /api/admin/news`
- `POST /api/admin/news`
- `PUT /api/admin/news/{id}`
- `DELETE /api/admin/news/{id}`
- `GET /api/admin/orders/statistics`

## 10. 实现优先级

第一阶段必须实现：

- 前后端项目结构。
- 首页、登录、注册、角色权限跳转。
- 管理员基础数据维护。
- 病人预约挂号和模拟缴费。
- 医生诊断和开处方。
- 病人支付药费。
- 药师审核处方和发药。
- 病历、处方、订单查询。

第二阶段增强：

- 首页轮播图后台维护。
- 管理端统计卡片。
- 表格筛选和搜索。
- 操作日志。
- 更完整的空状态、错误提示和加载状态。

## 11. 测试范围

后端测试：

- 登录和角色校验。
- 病人注册、医生/药师待审核注册。
- 预约挂号、取消预约、号源扣减和恢复。
- 模拟支付订单状态流转。
- 医生诊断和处方生成。
- 药师审核、发药和库存扣减。

前端验证：

- 首页轮播和身份登录入口显示正常。
- 四类角色登录后进入正确工作台。
- 核心表单校验完整。
- 预约、缴费、诊断、开方、审核、发药流程可以端到端完成。

## 12. 明确不做的范围

为控制毕业设计开发量，本项目不做以下内容：

- 真实在线支付。
- 住院管理。
- 检查检验报告上传。
- 药品采购、供应商、批次、退药。
- 复杂医保结算。
- 复杂自动排班和节假日规则。
- 多医院、多院区权限体系。
