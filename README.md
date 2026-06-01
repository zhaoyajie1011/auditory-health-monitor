# 听觉健康监测系统（Auditory Health Monitor）

> 版本：v3.9.2 | 授权：MIT

一个面向耳鼻喉科的患者听力健康管理平台，支持患者档案管理、纯音听力测试记录、噪声暴露问卷调查及动态表单设计，提供完整的 Web 管理界面与 RESTful API。

---

## 目录

- [系统架构](#系统架构)
- [技术栈](#技术栈)
- [功能模块](#功能模块)
- [快速开始](#快速开始)
- [项目结构](#项目结构)
- [数据库说明](#数据库说明)
- [配置说明](#配置说明)
- [部署指南](#部署指南)
- [API 文档](#api-文档)

---

## 系统架构

```
┌─────────────────────────────────────────┐
│              前端（ahm-ui）              │
│         Vue 2 + Element-UI              │
└──────────────────┬──────────────────────┘
                   │ HTTP / REST API
┌──────────────────▼──────────────────────┐
│            后端（ahm-admin）             │
│         Spring Boot 4.0.3               │
├──────────┬──────────────┬───────────────┤
│ahm-system│ahm-framework │  ahm-common   │
│ 业务模块  │  框架核心     │  通用工具      │
└──────────┴──────┬───────┴───────────────┘
                  │
           ┌──────▼──────┐
           │   MySQL /   │
           │   MariaDB   │
           └─────────────┘
```

---

## 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 4.0.3 | 主框架 |
| MyBatis | 4.0.1 | ORM 框架 |
| MySQL / MariaDB | 5.7+ | 关系型数据库 |
| Druid | 1.2.28 | 数据库连接池 |
| JWT (jjwt) | 0.9.1 | 认证 Token |
| PageHelper | 2.1.1 | 分页插件 |
| SpringDoc OpenAPI | 3.0.2 | API 文档 |
| Apache POI | 4.1.2 | Excel 导出 |
| FastJSON2 | 2.0.61 | JSON 解析 |
| Kaptcha | 2.3.3 | 图形验证码 |
| OSHI | 6.10.0 | 服务器监控 |
| Java | 17 | 运行时 |

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 2.6.12 | 前端框架 |
| Element-UI | 2.15.14 | UI 组件库 |
| Vue Router | 3.4.9 | 前端路由 |
| Vuex | 3.6.0 | 状态管理 |
| Axios | 0.30.3 | HTTP 请求 |
| ECharts | 5.4.0 | 数据可视化 |
| Quill | 2.0.2 | 富文本编辑器 |

---

## 功能模块

### 🏥 患者管理
- 患者基础信息档案（姓名、性别、年龄、民族、职业、兵种等）
- 患者列表查询、分页、导出 Excel

### 🔊 听力测试
- 纯音测听数据录入（250Hz ~ 8000Hz，左右耳各8个频率）
- 自动计算言语频率平均听阈（PTA）
- 听力分级（正常 / 轻度 / 中度 / 中重度 / 重度 / 极重度）
- 历史测试记录查询与趋势分析

### 📋 问卷调查
- 噪声暴露问卷（职业噪声、生活噪声、个人防护等）
- 动态表单设计器，支持自定义问卷结构
- 问卷结果统计与导出

### 🖥️ 系统管理
- 用户与角色管理（RBAC 权限控制）
- 菜单与部门管理
- 数据字典维护
- 操作日志与登录日志
- 定时任务管理
- 通知公告

### 📊 系统监控
- 服务器性能监控（CPU、内存、磁盘）
- 在线用户管理
- 缓存监控

---

## 快速开始

### 环境要求

- JDK 17+
- Node.js 14+（建议 16.x）
- MySQL 5.7+ / MariaDB 10.5+
- Maven 3.6+

### 1. 克隆项目

```bash
git clone <repository-url>
cd auditory-health-monitor
```

### 2. 初始化数据库

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE auditory_health DEFAULT CHARACTER SET utf8mb4;"

# 导入初始化脚本
mysql -u root -p auditory_health < sql/auditory_health.sql
```

### 3. 配置数据库连接

编辑 `ahm-admin/src/main/resources/application-druid.yml`：

```yaml
spring:
  datasource:
    druid:
      master:
        url: jdbc:mysql://localhost:3306/auditory_health?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
        username: your_username
        password: your_password
```

### 4. 启动后端

```bash
mvn clean package -DskipTests
java -jar ahm-admin/target/ahm-admin.jar
```

后端默认运行在 `http://localhost:8080`

### 5. 启动前端

```bash
cd ahm-ui
npm install
npm run dev
```

前端默认运行在 `http://localhost:80`（或根据 vue.config.js 配置的端口）

### 6. 访问系统

打开浏览器访问前端地址，默认管理员账号：
- 用户名：`admin`
- 密码：`admin123`

---

## 项目结构

```
auditory-health-monitor/
├── ahm-admin/              # Web 入口模块（Spring Boot 启动类、Controller）
│   └── src/main/java/com/xzhk/
│       ├── AhmApplication.java     # 启动类
│       └── web/controller/
│           ├── auditory/           # 听力业务接口
│           │   ├── patient/        # 患者管理
│           │   ├── hearingtest/    # 听力测试
│           │   ├── questionnaire/  # 问卷管理
│           │   └── form/           # 动态表单
│           ├── system/             # 系统管理接口
│           └── monitor/            # 监控接口
├── ahm-framework/          # 框架核心（安全、AOP、Token、权限）
├── ahm-system/             # 业务系统（Service、Mapper、Domain）
├── ahm-common/             # 通用工具（异常处理、常量、工具类）
├── ahm-ui/                 # 前端（Vue 2 + Element-UI）
│   └── src/
│       ├── views/          # 页面视图
│       ├── api/            # API 接口定义
│       ├── store/          # Vuex 状态管理
│       └── router/         # 路由配置
├── sql/                    # 数据库脚本
│   ├── auditory_health.sql # 完整初始化脚本
│   └── migrations/         # 增量迁移脚本
├── deploy/                 # 部署相关脚本与资源
│   └── docs/               # 运维手册
└── doc/                    # 项目文档
```

---

## 数据库说明

### 核心业务表

| 表名 | 说明 |
|------|------|
| `ahm_patient` | 患者基础信息 |
| `ahm_hearing_test` | 纯音听力测试记录（含250Hz~8000Hz全频段数据） |
| `ahm_questionnaire` | 问卷调查数据 |
| `sys_user` | 系统用户 |
| `sys_role` | 角色权限 |
| `sys_menu` | 菜单配置 |
| `sys_dict_type` | 数据字典类型 |
| `sys_dict_data` | 数据字典数据 |

### 数据库迁移

项目使用增量 SQL 脚本管理数据库版本，位于 `sql/migrations/` 目录：

```
V001__baseline.sql                          # 基础表结构
V002__dict_questionnaire_options.sql        # 问卷选项字典
V003__add_questionnaire_noise_q18_other_desc.sql
V004__questionnaire_new_fields.sql
```

---

## 配置说明

### 关键配置项（application.yml）

```yaml
# 应用端口
server:
  port: 8080

# JWT Token
token:
  header: Authorization
  secret: abcdefghijklmnopqrstuvwxyz  # 生产环境请修改
  expireTime: 480   # 分钟，8小时

# 文件上传目录
ahm:
  profile: ./uploadPath

# 验证码类型：math（数字计算）或 char（字符）
  captchaType: math
```

> ⚠️ **生产环境注意**：请务必修改 `token.secret` 为高强度随机字符串，并配置对应的数据库密码。

---

## 部署指南

### Linux 部署

```bash
# 一键打包（后端 + 前端）
bash build.sh

# 使用 deploy 目录下的脚本部署
cd deploy
bash package.sh
```

### Windows 部署

项目内置 WinSW 服务支持，详见 `deploy/README.md` 及相关 `.bat` 脚本。

### Docker 部署

（计划支持，敬请期待）

---

## API 文档

后端集成了 SpringDoc OpenAPI，启动后访问：

```
http://localhost:8080/swagger-ui.html
```

---

## License

本项目基于 [MIT License](LICENSE) 开源。

