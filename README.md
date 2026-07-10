# 智慧医院服务平台使用说明

这是一个基于 Vue 3、Spring Boot 和 MySQL 的医院信息管理系统。系统包含医院门户首页、患者端、医生端、药师端和医院管理员端，支持在线挂号、缴费、医生接诊、诊断开方、药师审方发药、后台管理和统计看板。

本文面向使用者和部署人员，说明如何安装、启动、初始化数据库，以及如何使用系统中已经录入的演示账号。

## 一、项目目录

项目主目录：

```text
E:\java_item\hospital-management
```

主要目录说明：

```text
hospital-management
├─ backend\        Spring Boot 后端
├─ frontend\       Vue 前端
├─ docs\sql\       数据库建表和初始化数据
├─ README.md       使用和部署说明
├─ package.json    前端/后端常用启动脚本
└─ mvnw.cmd        Windows Maven Wrapper
```

## 二、环境要求

请先安装以下环境：

| 环境 | 建议版本 | 用途 |
| --- | --- | --- |
| JDK | 21 | 启动 Spring Boot 后端 |
| Node.js | 20 或更高 | 安装和启动 Vue 前端 |
| MySQL | 8.x | 保存系统业务数据 |
| Git | 2.x | 拉取和管理项目代码 |

检查命令：

```powershell
java -version
node -v
npm -v
mysql --version
git --version
```

## 三、数据库部署

### 1. 创建数据库

登录 MySQL 后执行：

```sql
CREATE DATABASE hospital_management
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### 2. 数据库连接配置

后端配置文件位置：

```text
backend\src\main\resources\application.properties
```

默认配置如下：

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/hospital_management?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
```

含义：

| 配置 | 说明 |
| --- | --- |
| `DB_URL` | 数据库连接地址，不设置时连接本机 `hospital_management` |
| `DB_USERNAME` | 数据库用户名，不设置时使用 `root` |
| `DB_PASSWORD` | 数据库密码，必须在本机环境变量中设置 |

不要把真实数据库密码写进代码或提交到 Git。启动后端前，在 PowerShell 中设置：

```powershell
$env:DB_PASSWORD="你的MySQL密码"
```

如果你的 MySQL 用户不是 `root`，同时设置：

```powershell
$env:DB_USERNAME="你的MySQL用户名"
$env:DB_PASSWORD="你的MySQL密码"
```

如果数据库不在本机，设置完整连接地址：

```powershell
$env:DB_URL="jdbc:mysql://服务器IP:3306/hospital_management?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME="你的MySQL用户名"
$env:DB_PASSWORD="你的MySQL密码"
```

### 3. 初始化数据

推荐方式：首次启动后端时，系统会自动创建表并写入基础演示数据。

如果你需要手动初始化，也可以执行 SQL 文件：

```text
docs\sql\schema.sql
docs\sql\seed.sql
docs\sql\extra-test-data.sql
```

执行示例：

```powershell
mysql --default-character-set=utf8mb4 -uroot -p hospital_management -e "source docs/sql/schema.sql"
mysql --default-character-set=utf8mb4 -uroot -p hospital_management -e "source docs/sql/seed.sql"
mysql --default-character-set=utf8mb4 -uroot -p hospital_management -e "source docs/sql/extra-test-data.sql"
```

其中 `extra-test-data.sql` 用于补充更多科室、医生、药师、患者、排班、药品和新闻公告数据。

## 四、启动系统

先进入项目主目录：

```powershell
cd E:\java_item\hospital-management
```

### 1. 安装前端依赖

首次启动前端前执行一次：

```powershell
npm run frontend:install
```

### 2. 启动后端

```powershell
$env:DB_PASSWORD="你的MySQL密码"
npm run backend:dev
```

也可以直接使用 Maven Wrapper：

```powershell
$env:DB_PASSWORD="你的MySQL密码"
.\mvnw.cmd -f backend\pom.xml spring-boot:run
```

后端默认地址：

```text
http://localhost:8080
```

### 3. 启动前端

新开一个 PowerShell 窗口，在项目主目录执行：

```powershell
npm run dev
```

前端默认地址：

```text
http://localhost:5173
```

浏览器打开：

```text
http://localhost:5173/
```

## 五、演示账号

系统已经内置以下演示账号。登录时必须选择对应身份，否则会提示账号或身份不匹配。

### 管理员账号

| 身份 | 账号 | 密码 | 姓名 | 状态 |
| --- | --- | --- | --- | --- |
| 管理员 | `admin` | `admin123` | 系统管理员 | 启用 |

### 患者账号

| 身份 | 账号 | 密码 | 姓名 | 就诊卡号 |
| --- | --- | --- | --- | --- |
| 患者 | `patient` | `patient123` | 初始病人 | `MC100001` |
| 患者 | `patient_liu` | `patient123` | 刘女士 | `MC100101` |
| 患者 | `patient_wang` | `patient123` | 王先生 | `MC100102` |
| 患者 | `patient_chen` | `patient123` | 陈同学 | `MC100103` |

### 医生账号

| 身份 | 账号 | 密码 | 姓名 | 科室 | 职称 |
| --- | --- | --- | --- | --- | --- |
| 医生 | `doctor` | `doctor123` | 张医生 | 心内科 | 主任医师 |
| 医生 | `doctor_wang` | `doctor123` | 王医生 | 呼吸科 | 副主任医师 |
| 医生 | `doctor_chen` | `doctor123` | 陈医生 | 儿科 | 主治医师 |
| 医生 | `doctor_zhao` | `doctor123` | 赵医生 | 消化内科 | 主任医师 |
| 医生 | `doctor_liu` | `doctor123` | 刘医生 | 神经内科 | 副主任医师 |
| 医生 | `doctor_sun` | `doctor123` | 孙医生 | 骨科 | 主治医师 |

### 药师账号

| 身份 | 账号 | 密码 | 姓名 | 工号 | 职称 |
| --- | --- | --- | --- | --- | --- |
| 药师 | `pharmacist` | `pharmacist123` | 李药师 | `PH1001` | 主管药师 |
| 药师 | `pharmacist_wu` | `pharmacist123` | 吴药师 | `PH1002` | 主管药师 |
| 药师 | `pharmacist_sun` | `pharmacist123` | 孙药师 | `PH1003` | 药师 |

查看数据库中所有账号：

```sql
SELECT username, password, real_name, role, status
FROM users
ORDER BY role, username;
```

## 六、各角色使用方法

### 1. 患者使用流程

患者可以完成注册、登录、预约挂号、缴费、查看预约、查看病历、查看处方和维护个人信息。

操作步骤：

1. 打开首页，点击“身份登录”。
2. 身份选择“患者”，输入患者账号和密码。
3. 登录后进入“患者中心”。
4. 点击“预约挂号”，选择科室、医生和排班时间。
5. 提交预约后进入“缴费订单”，支付挂号费。
6. 医生接诊后，患者可以在“病历记录”查看诊断和医嘱。
7. 医生开具处方后，患者在“缴费订单”支付处方费用。
8. 药师审方并发药后，患者可在“我的处方”查看状态。
9. 在右上角头像菜单中可以更换头像、进入个人信息或退出登录。

注意事项：

- 未支付挂号费的预约不会进入医生接诊列表。
- 医生完成诊断后才能开具处方。
- 同一次就诊只能开具一次处方，后续可修改医嘱，但不能重复开方。
- 处方缴费后才会进入药师审方和发药流程。

### 2. 医生使用流程

医生可以查看接诊列表、填写诊断、维护医嘱、开具处方和查看药品目录。

操作步骤：

1. 打开登录页，身份选择“医生”。
2. 输入医生账号和密码登录。
3. 进入“医生工作台”，查看今日接诊安排和统计信息。
4. 打开“接诊列表”，查看已缴费待接诊患者。
5. 点击接诊，填写主诉、诊断和医嘱。
6. 对已完成诊断且未开方的预约开具处方。
7. 开方时从药品目录中选择药品，填写数量、用法和剂量。
8. 如需调整诊断或医嘱，可回到病历记录中修改。

注意事项：

- 患者 ID、预约 ID、病历 ID 由系统关联，不需要医生随意输入。
- 已开具处方的预约不能再次开方，避免重复处方。
- 药品库存不足时，后续药师发药会被系统拦截。

### 3. 药师使用流程

药师可以审核处方、发药、查看药品库存和低库存提醒。

操作步骤：

1. 打开登录页，身份选择“药师”。
2. 输入药师账号和密码登录。
3. 进入“药师工作台”，查看待审方、待发药和低库存信息。
4. 打开“处方审核”，查看患者已缴费处方。
5. 审核处方，确认药品、数量、用法和金额。
6. 审核通过后执行发药。
7. 发药成功后，系统自动扣减库存。
8. 在“药品库存”中查看库存数量和低库存药品。

注意事项：

- 未支付的处方不会进入发药流程。
- 未审核的处方不能直接发药。
- 已发药处方不能重复发药。
- 库存不足时不能完成发药。

### 4. 管理员使用流程

管理员可以管理用户审核、科室、医生、药师、患者、排班、药品、新闻公告和订单统计。

操作步骤：

1. 打开登录页，身份选择“管理员”。
2. 使用 `admin / admin123` 登录。
3. 在“院内运营看板”查看待审核账号、未支付订单、待接诊预约和低库存药品。
4. 打开“用户审批”，审核医生和药师注册申请。
5. 打开“科室管理”，维护科室名称、位置和状态。
6. 打开“医生管理”“药师管理”“患者管理”，维护人员信息。
7. 打开“排班管理”，维护医生出诊日期、时段和号源数量。
8. 打开“药品管理”，维护药品名称、规格、价格、库存和状态。
9. 打开“新闻公告”，维护首页轮播、新闻和公告内容。
10. 打开“订单统计”，查看订单类型、支付状态和趋势统计图。

注意事项：

- 医生和药师注册后默认需要管理员审核。
- 禁用用户后，该用户无法正常登录对应端口。
- 首页新闻、公告、重点科室和专家门诊都从后端数据读取，不是前端写死内容。

## 七、完整门诊演示流程

如果需要向老师、同学或评审演示完整业务闭环，可以按下面顺序操作：

1. 使用患者账号 `patient / patient123` 登录。
2. 患者进入“预约挂号”，选择科室、医生和排班，提交预约。
3. 患者进入“缴费订单”，支付挂号费。
4. 使用对应医生账号登录，例如 `doctor / doctor123`。
5. 医生进入“接诊列表”，填写诊断和医嘱。
6. 医生对该次就诊开具处方。
7. 患者再次登录，进入“缴费订单”，支付处方费。
8. 使用药师账号 `pharmacist / pharmacist123` 登录。
9. 药师进入“处方审核”，审核处方并发药。
10. 管理员登录，查看统计看板、订单统计、药品库存和用户数据。

## 八、常用命令

### 前端

```powershell
npm run frontend:install
npm run dev
npm run frontend:test
npm run frontend:build
```

### 后端

```powershell
$env:DB_PASSWORD="你的MySQL密码"
npm run backend:dev
npm run backend:test
```

也可以直接执行：

```powershell
.\mvnw.cmd -f backend\pom.xml spring-boot:run
.\mvnw.cmd -f backend\pom.xml test
```

## 九、部署说明

### 本地演示部署

适合课程设计、毕业设计演示和本机体验。

1. 安装 JDK 21、Node.js 20、MySQL 8。
2. 创建 `hospital_management` 数据库。
3. 设置 `DB_PASSWORD` 环境变量。
4. 启动后端：`npm run backend:dev`。
5. 启动前端：`npm run dev`。
6. 浏览器访问：`http://localhost:5173/`。

### 局域网访问

前端 Vite 已配置 `--host 0.0.0.0`，同一局域网设备可通过你的电脑 IP 访问：

```text
http://你的电脑IP:5173/
```

后端接口默认：

```text
http://你的电脑IP:8080/
```

如果换成局域网部署，请确认防火墙允许 5173 和 8080 端口访问。

### 生产构建

前端构建：

```powershell
npm run frontend:build
```

构建产物在：

```text
frontend\dist
```

后端打包：

```powershell
.\mvnw.cmd -f backend\pom.xml package
```

打包产物在：

```text
backend\target
```

运行后端 Jar 前仍然需要配置数据库环境变量：

```powershell
$env:DB_URL="jdbc:mysql://服务器IP:3306/hospital_management?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME="数据库用户名"
$env:DB_PASSWORD="数据库密码"
java -jar backend\target\hospital-management-0.0.1-SNAPSHOT.jar
```

## 十、常见问题

### 1. 执行 `npm run dev` 提示找不到 `package.json`

请确认你在项目主目录执行命令：

```powershell
cd E:\java_item\hospital-management
npm run dev
```

如果在其他目录执行，会找不到项目的 `package.json`。

### 2. 后端启动失败，提示数据库连接失败

检查三件事：

1. MySQL 是否已经启动。
2. 是否已经创建 `hospital_management` 数据库。
3. 当前 PowerShell 是否已经设置 `DB_PASSWORD`。

可重新设置：

```powershell
$env:DB_PASSWORD="你的MySQL密码"
npm run backend:dev
```

### 3. 前端页面能打开，但接口请求失败

请确认后端已经启动，并且后端地址是：

```text
http://localhost:8080
```

如果后端没启动，前端登录、挂号、缴费、处方等功能都无法正常读取数据。

### 4. 登录提示账号或身份不匹配

登录时身份必须和账号角色一致：

| 账号类型 | 登录身份 |
| --- | --- |
| `patient`、`patient_liu` 等 | 患者 |
| `doctor`、`doctor_wang` 等 | 医生 |
| `pharmacist`、`pharmacist_wu` 等 | 药师 |
| `admin` | 管理员 |

### 5. 新注册医生或药师为什么不能马上登录

医生和药师注册后需要管理员审核。请使用管理员账号登录，在“用户审批”中通过审核后再登录。

### 6. 浏览器标签页图标没更新

浏览器可能缓存了旧图标。可以按：

```text
Ctrl + F5
```

强制刷新页面。

## 十一、安全说明

- 本项目内置账号密码用于本地演示和课程项目展示。
- 真实部署时请修改所有默认账号密码。
- 真实数据库密码不要写入 `application.properties`，请使用 `DB_PASSWORD` 环境变量。
- 不要提交 `.env`、日志、构建产物、数据库备份、私钥或真实 API Key。
- 当前登录 Token 是教学项目中的简化实现，不建议直接用于生产环境。

## 十二、验证命令

提交或部署前建议执行：

```powershell
npm run frontend:test
npm run frontend:build
.\mvnw.cmd -f backend\pom.xml test
```

如果三条命令都通过，说明前端测试、前端构建和后端测试均正常。
