# teaching-admin-system

教务管理系统，基于 Java Web + Nuxt 3 全栈实现。

## 技术栈

| 层 | 技术 |
|----|------|
| 前端 | Nuxt 3 / Vue 3 + Axios + Pico.css v2 |
| 后端 | Java 17 · Servlet 5.0 · Jackson · HikariCP · Apache Commons DBUtils |
| 数据库 | MySQL 8.x · utf8mb4 |

## 功能模块

学院管理 · 教师管理 · 专业管理 · 班级管理 · 学生管理 · 课程管理 · 课程任务指派 · 课程子任务管理 · 选修管理 · 课表查看 · 统计汇总

## 快速启动

### 数据库

```bash
mysql -u root -p < database/init.sql
```

### 后端

IDEA 打开 `backend/` → Maven 面板 → Plugins → jetty → jetty:run  
默认端口 `8088`，上下文路径 `/edu-system`

### 前端

```bash
cd frontend && npm install && npm run dev
```

默认端口 `3000`

### 生产部署

```bash
cd frontend && npm run generate
```

将 `.output/public` 部署到 NGINX 或其他静态服务器，API 代理到后端即可。

## 项目结构

```
├── database/                # 数据库脚本
├── backend/                 # Java Web 后端 (MVC)
│   └── src/main/java/com/edu/
│       ├── config/          # 数据库连接池
│       ├── model/           # 实体类
│       ├── dao/             # 数据访问层
│       ├── service/         # 业务逻辑层
│       └── servlet/         # 控制器层
├── frontend/                # Nuxt 3 前端
│   ├── pages/               # 页面路由
│   ├── components/          # 全局组件
│   └── composables/         # 公共逻辑
└── docs/                    # 开发文档
```
