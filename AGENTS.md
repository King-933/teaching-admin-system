# 教务管理系统 — 开发文档 (AGENTS.md)

> 基于 Java Web 的教务系统 · 全栈项目  
> 版本 2.0 · 2026-06-23

---

## 一、项目介绍

本项目是「计算与软件工程II」结课作业，采用 **Java Web 后端 + Nuxt.js 3 前端** 构建教务管理系统。涵盖学院、教师、专业、班级、学生、课程、课程任务、课程子任务、选修记录的管理 CRUD，以及课表查看和统计汇总功能。

### 1.1 需求文档

完整需求规格说明书见项目根目录 `javaweb.txt`，本文档为开发层面补充。

---

## 二、技术栈

### 2.1 前端（已实现）

| 类别 | 技术 | 版本 |
|------|------|------|
| 框架 | Nuxt.js 3 / Vue.js 3 | ^3.17 / ^3.5 |
| 语言 | TypeScript | — |
| HTTP 客户端 | Axios | ^1.18 |
| 样式基底 | Pico.css v2 | ^2.1 |
| 动画增强 | @vueuse/motion | ^3.0 |
| 色彩空间 | OKLCH (CSS 变量) | — |

### 2.2 后端（待实现，严格遵循需求文档 2.2 节）

| 类别 | 技术 | 版本约束 |
|------|------|---------|
| JDK | Java 17 | **必须** |
| 构建工具 | Maven | 3.8+ |
| Web 容器 | Apache Tomcat | 9+ (Servlet 5.0) |
| 数据库 | MySQL | 8.x |
| 数据库名 | `edu_system` | 字符集 `utf8mb4` |
| JSON 序列化 | Jackson | 2.x |
| 连接池 | HikariCP | 兼容 JDK 17 |
| DB 工具 | Apache Commons DBUtils | — |
| 架构分层 | Servlet → Service → DAO | MVC |

### 2.3 后端 API 约定

- **Base URL**：`http://localhost:8080`（前端通过 `VITE_API_BASE_URL` 环境变量配置）
- **响应格式**：
  - 成功：`{ "code": 200, "data": ... }`
  - 失败：`{ "code": 400, "message": "错误描述" }`
- **鉴权**：预留 Bearer Token，当前阶段无需登录
- **外键约束**：后端接收的外键 ID 必须对应已存在的实体，否则返回 400 错误

---

## 三、项目目录结构

```
JavaWeb-finishClass/
├── AGENTS.md                       # 本文件 — 开发文档
├── javaweb.txt                     # 需求规格说明书
│
├── frontend/                       # Nuxt 3 前端（已实现）
│   ├── app.vue                     # 根组件：AppSidebar + NuxtPage
│   ├── nuxt.config.ts              # Nuxt 配置（Pico.css + main.css + pageTransition）
│   ├── tsconfig.json
│   ├── package.json                # 依赖：nuxt, axios, @picocss/pico, @vueuse/motion
│   │
│   ├── assets/
│   │   └── css/
│   │       └── main.css            # ⭐ 统一设计系统（CSS 变量 + 全局样式 + 动画）
│   │
│   ├── composables/
│   │   ├── useApi.ts               # Axios 实例：baseURL / 拦截器 / token / 错误处理
│   │   └── useToast.ts             # Toast 通知 composable
│   │
│   ├── components/                 # 全局组件（Nuxt 自动导入）
│   │   ├── AppSidebar.vue          # 侧边栏导航
│   │   ├── PageHeader.vue          # 页面标题+操作栏（备用）
│   │   ├── AppModal.vue            # 通用对话框（备用）
│   │   ├── AppBadge.vue            # 徽章（备用）
│   │   └── AppToast.vue            # Toast 容器（备用）
│   │
│   └── pages/                      # 自动路由
│       ├── index.vue               # 仪表盘：统计+图表+快捷入口+模块分组
│       ├── colleges.vue            # 学院 CRUD
│       ├── teachers.vue            # 教师 CRUD
│       ├── specialities.vue        # 专业 CRUD
│       ├── classgroups.vue         # 班级 CRUD
│       ├── students.vue            # 学生 CRUD
│       ├── courses.vue             # 课程 CRUD
│       ├── course-tasks.vue        # 课程任务指派
│       ├── course-subtasks.vue     # 课程子任务（时间/地点安排）
│       ├── course-elections.vue    # 选修管理
│       ├── schedules.vue           # 课表查看
│       ├── statistics.vue          # 统计汇总
│       └── preview/
│           └── index.vue           # 设计系统预览
│
└── backend/                        # Java Web 后端（待实现）
    ├── pom.xml                     # Maven：Servlet/Jackson/HikariCP/DBUtils/MySQL
    └── src/
        └── main/
            ├── java/
            │   ├── servlet/        # Servlet 控制器层
            │   ├── service/        # 业务逻辑层
            │   ├── dao/            # 数据访问层
            │   ├── model/          # 实体类（POJO）
            │   └── util/           # 工具类（JSON/DB 连接池）
            └── webapp/
                └── WEB-INF/
                    └── web.xml     # Servlet 映射 + CORS 配置
```

---

## 四、设计系统架构

### 4.1 色彩系统（OKLCH）

所有色彩通过 CSS 变量定义：

| 变量 | 色值 | 用途 |
|------|------|------|
| `--bg` | `oklch(97.5% 0.005 245)` | 页面背景 |
| `--surface` | `oklch(100% 0 0)` | 卡片/表格/输入框 |
| `--fg` | `oklch(23% 0.018 258)` | 正文文字 |
| `--muted` | `oklch(48% 0.018 250)` | 次要文字 |
| `--border` | `oklch(90% 0.01 248)` | 边框 |
| `--accent` | `oklch(52% 0.16 255)` | 主强调色（蓝） |
| `--success` / `--warning` / `--danger` | 绿/黄/红 | 状态色 |

### 4.2 字体系统

| 变量 | 栈（优先→备用） |
|------|-----------------|
| `--font-display` | SF Pro Display → PingFang SC → Microsoft YaHei |
| `--font-body` | SF Pro Text → PingFang SC → Microsoft YaHei |
| `--font-mono` | SF Mono → JetBrains Mono → Cascadia Code |

### 4.3 间距 · 圆角 · 阴影

| 变量 | 值 | 用途 |
|------|-----|------|
| `--radius` / `--radius-sm` | 14px / 9px | 卡片/按钮圆角 |
| `--gap` / `--gap-lg` | 18px / 26px | 常规/大间距 |
| `--shadow-sm/md/lg` | 三重阴影 | 卡片/hover/对话框 |

### 4.4 响应式

| 断点 | 行为 |
|------|------|
| ≤920px | 侧边栏→顶栏、表格字号缩小、双栏变单栏 |
| ≤768px | 仪表盘双栏→单栏 |
| ≤540px | 统计卡单列、模块卡单列、页头竖向 |

---

## 五、组件复用规范（⚠️ 强制规则）

1. **开发页面优先复用现有组件**：AppSidebar、AppModal、AppBadge、useToast
2. **优先通过 props / variant / className 扩展已有组件**，不重复创建同类组件
   - 按钮：CSS class `btn btn-primary / btn-secondary / btn-edit / btn-delete / btn-sm`
   - 表单：CSS class `form-group / search-bar / data-table / modal-overlay`
3. **仅现有组件无法满足需求时**，才允许新增自定义组件
4. **禁止 `<style scoped>`** 重复定义 `main.css` 已有样式；色彩/字体/间距必须用 CSS 变量

---

## 六、页面开发模式

每个 CRUD 页面遵循统一结构：
```
1. <div class="page-header"><h1>标题</h1><button>新增</button></div>
2. <div class="card">
3.   <div class="card-header"><h3>列表</h3><search-bar /></div>
4.   <table class="data-table">…</table>
5.   <div class="empty-state">…</div>
6. </div>
7. <div class="modal-overlay" v-if="showModal">…</div>   (添加/编辑)
8. <div class="modal-overlay" v-if="showDelete">…</div>   (删除确认)
9. <div class="toast toast-success/error">…</div>          (内联 toast)
```
- `refresh()` → `Promise.all` 并行加载本实体 + 外键下拉源
- `handleSave()` → 判断 `isEdit` 切换 POST/PUT，`saving` 防重复提交
- `handleDelete()` → DELETE 后 toast 反馈 + refresh
- `filteredList` → computed 搜索 + 下拉筛选

---

## 七、API 接口映射（前端 ↔ 后端）

| # | 侧边栏 | 页面 | 后端接口 |
|---|--------|------|---------|
| 1 | 学院管理 | `colleges.vue` | `CRUD /api/colleges` |
| 2 | 教师管理 | `teachers.vue` | `CRUD /api/teachers` + `GET /api/colleges` |
| 3 | 专业管理 | `specialities.vue` | `CRUD /api/specialities` + `GET /api/colleges` |
| 4 | 班级管理 | `classgroups.vue` | `CRUD /api/classgroups` + `specialities` + `colleges` |
| 5 | 学生管理 | `students.vue` | `CRUD /api/students` + `GET /api/classgroups` |
| 6 | 课程管理 | `courses.vue` | `CRUD /api/courses` |
| 7 | 课程任务 | `course-tasks.vue` | `GET/POST/DELETE /api/course-tasks` + 4 下拉源 |
| 8 | 课程子任务 | `course-subtasks.vue` | `CRUD /api/course-subtasks` + 3 下拉源 |
| 9 | 选修管理 | `course-elections.vue` | `GET/POST/DELETE /api/course-elections?studentId=` + 下拉 |
| 10 | 课表查看 | `schedules.vue` | `GET /api/classgroups/{id}/schedule` + `students/{id}/schedule` |
| 11 | 统计汇总 | `statistics.vue` | `GET /api/statistics/students-by-speciality-year` 等 3 个 |
| — | 首页 | `index.vue` | `GET /api/colleges/teachers/students/courses/course-tasks/course-elections` |

共 **30+ 接口**，全部对照需求文档 3.1～3.12 节逐一实现。

---

## 八、后续开发注意

1. **后端 API 就绪后**：仅需配置 `VITE_API_BASE_URL` 指向后端，前端无需改动。
2. **Token 鉴权**：`useApi.ts` 已注入 `Authorization: Bearer`，`localStorage.setItem('auth_token', token)` 自动生效。
3. **外键下拉**：所有 FK 均通过 `<select>` 加载对应列表接口，显示名称绑定 ID，**不出现手工输入 ID 的字段**。
4. **后端外键校验**：接收的 FK 必须对应已存在实体，否则返回 `{"code":400,"message":"..."}` 。
5. **删除约束**：存在关联数据时阻止删除，返回明确提示信息。
6. **后端分层**：Servlet（路由+参数解析）→ Service（业务校验）→ DAO（DBUtils 操作）→ MySQL。
7. **数据库初始化**：提供 `schema.sql` 建表 + `seed.sql` 初始数据，方便评审部署。
