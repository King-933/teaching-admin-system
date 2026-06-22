# 教务管理系统 — 前端开发文档 (AGENTS.md)

> 基于 Java Web 的教务系统 · Nuxt.js 前端  
> 版本 2.0 · 2026-06-23

---

## 一、项目介绍

本项目是「计算与软件工程II」结课作业的前端部分，采用 Nuxt.js 3 构建，为教务管理系统提供管理界面。系统涵盖学院、教师、专业、班级、学生、课程、课程任务、课程子任务、选修记录的管理 CRUD，以及课表查看和统计汇总功能。

### 技术栈

| 类别 | 技术 |
|------|------|
| 框架 | Nuxt.js 3 / Vue.js 3 |
| 语言 | TypeScript |
| HTTP 客户端 | Axios |
| 样式 | 全局 CSS 设计系统（OKLCH 色彩空间） |
| 后端 API | Java Web RESTful（独立项目） |

### 后端 API 约定

- **Base URL**：默认 `http://localhost:8080`（通过环境变量 `VITE_API_BASE_URL` 配置）
- **响应格式**：`{ "code": 200, "data": ... }` 成功；`{ "code": 400, "message": "..." }` 失败
- **鉴权**：预留 Bearer Token，当前阶段无需登录

---

## 二、Nuxt 目录结构

```
frontend/
├── app.vue                      # 根组件：AppSidebar + NuxtPage + AppToast
├── nuxt.config.ts               # Nuxt 配置（全局 CSS 引入）
├── tsconfig.json                # TypeScript 配置
├── package.json                 # 依赖声明
│
├── assets/
│   └── css/
│       └── main.css             # ⭐ 统一设计系统（所有 CSS 变量 + 全局样式）
│
├── composables/                 # 全局 composables（Nuxt 自动导入）
│   ├── useApi.ts                # Axios 实例：请求/响应拦截、token 注入、错误处理
│   └── useToast.ts              # Toast 通知：success() / error()
│
├── components/
│   ├── layout/
│   │   ├── AppSidebar.vue       # 侧边栏导航（NuxtLink + 分区 + 图标）
│   │   └── PageHeader.vue       # 页面标题 + 操作按钮插槽
│   │
│   └── ui/
│       ├── AppModal.vue         # 通用对话框（v-model + 标题 + 内容 + 操作栏）
│       ├── AppBadge.vue         # 徽章（required / elective / male / female）
│       └── AppToast.vue         # Toast 容器（自动渲染 useToast 消息）
│
└── pages/                       # 自动路由
    ├── index.vue                # 首页仪表盘（统计卡片 + 模块导航）
    ├── colleges.vue             # 学院 CRUD
    ├── teachers.vue             # 教师 CRUD
    ├── specialities.vue         # 专业 CRUD
    ├── classgroups.vue          # 班级 CRUD
    ├── students.vue             # 学生 CRUD
    ├── courses.vue              # 课程 CRUD
    ├── course-tasks.vue         # 课程任务指派
    ├── course-subtasks.vue      # 课程子任务管理
    ├── course-elections.vue     # 选修课程管理
    ├── schedules.vue            # 课表查看（班级必修 + 个人选修）
    ├── statistics.vue           # 统计汇总仪表盘
    └── preview/
        └── index.vue            # 设计系统预览（仅 dev 环境可访问）
```

---

## 三、设计系统架构

### 3.1 色彩系统（OKLCH 色彩空间）

所有色彩通过 CSS 变量定义在 `assets/css/main.css` 的 `:root` 中：

| 变量 | 用途 |
|------|------|
| `--bg` | 页面背景 |
| `--surface` | 卡片/表格/输入框背景 |
| `--fg` | 正文文字 |
| `--muted` | 次要文字/标签 |
| `--border` | 边框 |
| `--accent` | 主强调色（按钮/链接/高亮） |
| `--accent-soft` | 弱强调色（hover 背景） |
| `--success` / `--warning` / `--danger` | 状态色 |
| `--accent-teal/plum/sage/sky/amber/coral` | 模块卡片装饰色 |

### 3.2 字体系统

| 变量 | 栈 |
|------|-----|
| `--font-display` | SF Pro Display → PingFang SC → Microsoft YaHei |
| `--font-body` | SF Pro Text → PingFang SC → Microsoft YaHei |
| `--font-mono` | SF Mono → JetBrains Mono → Cascadia Code |

### 3.3 间距与圆角

| 变量 | 值 | 用途 |
|------|-----|------|
| `--radius` | 12px | 卡片、Table 圆角 |
| `--radius-sm` | 8px | 按钮、输入框圆角 |
| `--gap` | 16px | 常规间距 |
| `--gap-lg` | 24px | 大间距 |

### 3.4 阴影层级

| 变量 | 用途 |
|------|------|
| `--shadow-sm` | 卡片默认 |
| `--shadow-md` | hover 提升 |
| `--shadow-lg` | 对话框 |

### 3.5 响应式断点

| 断点 | 行为 |
|------|------|
| ≤920px | 侧边栏变顶栏，表格字号缩小 |
| ≤540px | 统计卡片/模块卡片单列，页头竖向排列 |

---

## 四、组件复用规范

### ⚠️ 强制规则

1. **开发页面优先复用现有组件**
   - 页面布局：[AppSidebar] [PageHeader]
   - 对话框：[AppModal]（统一 v-model 控制）
   - 徽章：[AppBadge]（variant 切换 required/elective/male/female）
   - 通知：[useToast]（success / error）

2. **优先通过 props / variant / className 扩展已有组件**
   - 按钮使用 CSS class `btn btn-primary / btn-secondary / btn-edit / btn-delete / btn-sm`
   - 不要另行封装按钮组件——直接使用原生 `<button class="btn ...">` 即可，保持样式一致性
   - 表单控件使用 CSS class `form-group` / `search-bar` / `data-table`，不封装额外 Vue 组件

3. **仅现有组件无法满足业务需求时，才允许新增自定义组件**
   - 新增组件放入 `components/ui/` 或 `components/layout/`
   - 新增组件必须在设计系统预览页面展示

4. **所有页面必须基于全局组件与统一设计规范开发**
   - 禁止在页面 `<style scoped>` 中重复定义已在 `main.css` 存在的样式
   - 色彩、字体、间距必须使用 CSS 变量，禁止硬编码色值

### 组件分类

| 类别 | 位置 | 说明 |
|------|------|------|
| 布局 | `components/layout/` | AppSidebar, PageHeader |
| UI | `components/ui/` | AppModal, AppBadge, AppToast |
| CSS 类（无 .vue 文件） | `main.css` | btn, card, badge, modal, form, table, tab, schedule-grid... |

### 页面开发模式

每个 CRUD 页面遵循统一模式：
```
1. PageHeader (title + actions 插槽放添加按钮)
2. search-bar (搜索框 + 筛选下拉框) → card 包裹
3. data-table (列表渲染 + filteredList computed 过滤)
4. AppModal (添加/编辑：v-model=showModal)
5. AppModal (删除确认：v-model=showDelete)
6. useToast() 统一反馈
7. onMounted 调用 loadList()
```

---

## 五、后续开发注意事项

1. **后端 API 就绪后**，只需修改 `useApi.ts` 中的 `baseURL` 环境变量，前端代码无需改动。
2. **Token 鉴权**：`useApi.ts` 已预留 `Authorization: Bearer` 注入，后端实现登录后，在 `localStorage.setItem('auth_token', token)` 即可自动生效。
3. **外键下拉**：所有 FK 字段已在页面中实现 `<select>` 下拉选择，显示名称绑定 ID，符合需求文档规范。
4. **错误处理**：后端返回 `{ code: 400, message: "..." }` 时，拦截器会统一 toast 提示；业务错误在 catch 中二次提示。
5. **设计系统预览**页面仅开发环境可访问：`pages/preview/index.vue`，包含所有组件和样式的完整展示。
6. **样式一致性**：所有页面均基于 `main.css` 的全局 class，无 scoped 重复样式。
7. **数据流**：每页独立 `loadList()`，通过 `Promise.all` 并行加载依赖数据（如学院列表用于下拉选项）。
