# 医院信息管理系统

Vue 3 + Spring Boot + MySQL 的医院信息管理系统，包含医院门户首页、患者、医生、药师和管理员四类入口。

## 环境要求

- JDK 21
- Node.js 20 或更高
- MySQL 8

## 初始化数据库

```sql
CREATE DATABASE hospital_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

默认后端配置使用：

- 数据库：`hospital_management`
- 用户名：默认读取环境变量 `DB_USERNAME`，未设置时使用 `root`
- 密码：读取环境变量 `DB_PASSWORD`，不要提交到 Git

启动后端前，在 PowerShell 中设置你的本地 MySQL 密码：

```powershell
$env:DB_PASSWORD="你的MySQL密码"
```

如需修改数据库地址，可设置 `DB_URL`；如需修改数据库用户名，可设置 `DB_USERNAME`。

## 启动后端

```powershell
$env:DB_PASSWORD="你的MySQL密码"
.\mvnw.cmd -f backend\pom.xml spring-boot:run
```

后端默认地址：`http://localhost:8080`

首次启动时会自动写入初始数据；也可以手动执行 `docs/sql/schema.sql` 和 `docs/sql/seed.sql`。

## 启动前端

```powershell
npm run dev
```

前端默认地址：`http://localhost:5173`

首次启动前端前，先在项目主目录执行一次：

```powershell
npm run frontend:install
```

## 初始账号

| 身份 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 患者 | `patient` | `patient123` |
| 患者 | `patient_liu` | `patient123` |
| 患者 | `patient_wang` | `patient123` |
| 患者 | `patient_chen` | `patient123` |
| 医生 | `doctor` | `doctor123` |
| 医生 | `doctor_wang` | `doctor123` |
| 医生 | `doctor_chen` | `doctor123` |
| 医生 | `doctor_zhao` | `doctor123` |
| 医生 | `doctor_liu` | `doctor123` |
| 医生 | `doctor_sun` | `doctor123` |
| 药师 | `pharmacist` | `pharmacist123` |
| 药师 | `pharmacist_wu` | `pharmacist123` |
| 药师 | `pharmacist_sun` | `pharmacist123` |

账号密码也可以直接在 MySQL 中查看：

```sql
SELECT username, password, real_name, role, status FROM users ORDER BY role, username;
```

## 核心业务流程

1. 患者注册或使用初始患者账号登录。
2. 患者选择科室、医生和排班，提交预约挂号。
3. 患者在订单页面完成缴费。
4. 医生登录后查看接诊列表，填写诊断并开具处方。
5. 患者支付处方订单。
6. 药师登录后审核处方并发药，系统扣减药品库存。
7. 管理员维护用户审批、科室、排班、药品、新闻公告和订单统计。

## 常用验证命令

```powershell
.\mvnw.cmd -f backend\pom.xml test
npm run frontend:test
npm run frontend:build
```
## 演示门诊闭环

1. 患者登录，预约挂号，进入订单页支付挂号费。
2. 医生登录，在接诊列表筛选“待接诊”，填写诊断和医嘱。
3. 医生基于该次就诊开具一次处方；系统展示患者 ID、就诊卡号、预约 ID、病历 ID，且不允许重复开方。
4. 患者登录，支付处方订单。
5. 药师登录，审核已支付处方，再执行发药；库存不足、未审核、已发药都会被系统拦截。
6. 管理员登录，查看用户、预约、订单、处方和低库存药品摘要。
