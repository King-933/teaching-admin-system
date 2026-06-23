<template>
  <div>
    <div class="page-header">
      <div>
        <h1>教务管理系统</h1>
        <p style="color:var(--muted);font-size:14px;margin:4px 0 0;">欢迎回来，今天也是高效的一天</p>
      </div>
    </div>

    <!-- Stats row -->
    <div class="stats-row">
      <div v-for="(s, i) in statsCards" :key="s.label" :class="['stat-card', 'anim-fade-in-up', `stagger-${i + 1}`]">
        <div class="stat-num">{{ s.value }}</div>
        <div class="stat-label">{{ s.label }}</div>
        <div class="stat-bar">
          <div class="stat-bar-fill" :style="{ width: s.pct + '%', background: s.color }"></div>
        </div>
      </div>
    </div>

    <!-- Dashboard grid: charts + quick actions -->
    <div class="dash-grid">
      <!-- 左：学院-课程分布图表 -->
      <div class="card anim-fade-in-up stagger-1">
        <div class="card-header"><h3>数据概览</h3></div>
        <div class="chart-bars">
          <div v-for="b in barData" :key="b.label" class="chart-bar-row">
            <span class="chart-bar-label">{{ b.label }}</span>
            <div class="chart-bar-track">
              <div class="chart-bar-fill" :style="{ width: b.pct + '%', background: b.color }"></div>
            </div>
            <span class="chart-bar-val">{{ b.value }}</span>
          </div>
        </div>
      </div>

      <!-- 右：快捷入口 -->
      <div class="card anim-fade-in-up stagger-2">
        <div class="card-header"><h3>快捷操作</h3></div>
        <div class="quick-actions">
          <NuxtLink v-for="q in quickActions" :key="q.to" :to="q.to" class="quick-action-item">
            <span class="quick-dot" :style="{ background: q.color }"></span>
            <span class="quick-label">{{ q.label }}</span>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 18l6-6-6-6"/></svg>
          </NuxtLink>
        </div>
      </div>
    </div>

    <!-- Module sections - grouped nicely -->
    <div class="card anim-fade-in-up stagger-3" style="margin-top:var(--gap);">
      <div class="card-header"><h3>全部功能模块</h3></div>
      <div class="module-sections">
        <div v-for="group in moduleGroups" :key="group.label" class="module-section">
          <h4 class="module-section-title">{{ group.label }}</h4>
          <div class="module-mini-grid">
            <NuxtLink v-for="m in group.items" :key="m.to" :to="m.to" class="module-mini-card">
              <span class="module-mini-icon" v-html="m.icon" :style="{ color: m.color }"></span>
              <span class="module-mini-text">{{ m.title }}</span>
            </NuxtLink>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

const stats = reactive({ colleges: 0, teachers: 0, students: 0, courses: 0, courseTasks: 0, elections: 0 })

const maxVal = computed(() => Math.max(stats.colleges, stats.teachers, stats.students, stats.courses, stats.courseTasks, stats.elections, 1))

const statsCards = computed(() => [
  { label: '学院', value: stats.colleges, pct: (stats.colleges / maxVal.value) * 100, color: 'var(--accent)' },
  { label: '教师', value: stats.teachers, pct: (stats.teachers / maxVal.value) * 100, color: 'var(--accent-sky)' },
  { label: '学生', value: stats.students, pct: (stats.students / maxVal.value) * 100, color: 'var(--accent-indigo)' },
  { label: '课程', value: stats.courses, pct: (stats.courses / maxVal.value) * 100, color: 'var(--accent-mint)' },
  { label: '课程任务', value: stats.courseTasks, pct: (stats.courseTasks / maxVal.value) * 100, color: 'var(--accent-teal)' },
  { label: '选修记录', value: stats.elections, pct: (stats.elections / maxVal.value) * 100, color: 'var(--accent-rose)' },
])

const barData = computed(() => [
  { label: '学院', value: stats.colleges, pct: (stats.colleges / maxVal.value) * 100, color: 'var(--accent)' },
  { label: '教师', value: stats.teachers, pct: (stats.teachers / maxVal.value) * 100, color: 'var(--accent-sky)' },
  { label: '学生', value: stats.students, pct: (stats.students / maxVal.value) * 100, color: 'var(--accent-indigo)' },
  { label: '课程', value: stats.courses, pct: (stats.courses / maxVal.value) * 100, color: 'var(--accent-mint)' },
  { label: '课程任务', value: stats.courseTasks, pct: (stats.courseTasks / maxVal.value) * 100, color: 'var(--accent-teal)' },
  { label: '选修记录', value: stats.elections, pct: (stats.elections / maxVal.value) * 100, color: 'var(--accent-rose)' },
])

const quickActions = [
  { to: '/students', label: '添加学生', color: 'var(--accent-indigo)' },
  { to: '/teachers', label: '添加教师', color: 'var(--accent-sky)' },
  { to: '/courses', label: '添加课程', color: 'var(--accent-mint)' },
  { to: '/course-elections', label: '学生选课', color: 'var(--accent-rose)' },
  { to: '/schedules', label: '查看课表', color: 'var(--accent-teal)' },
  { to: '/statistics', label: '统计汇总', color: 'var(--accent-amber)' },
]

const moduleGroups = [
  {
    label: '基础数据',
    items: [
      { to: '/colleges', title: '学院管理', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="3" y1="9" x2="21" y2="9"/></svg>', color: 'var(--accent)' },
      { to: '/teachers', title: '教师管理', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 4-7 8-7s8 3 8 7"/></svg>', color: 'var(--accent-sky)' },
      { to: '/specialities', title: '专业管理', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="2" y="3" width="20" height="14" rx="2"/></svg>', color: 'var(--accent-teal)' },
      { to: '/classgroups', title: '班级管理', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="18" height="18" rx="2"/></svg>', color: 'var(--accent-indigo)' },
      { to: '/students', title: '学生管理', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="7" r="4"/><path d="M5.5 21c0-4 3-7 6.5-7s6.5 3 6.5 7"/></svg>', color: 'var(--accent-mint)' },
    ],
  },
  {
    label: '课程与教学',
    items: [
      { to: '/courses', title: '课程管理', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 19.5A2.5 2.5 0 016.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 014 19.5v-15A2.5 2.5 0 016.5 2z"/></svg>', color: 'var(--accent-rose)' },
      { to: '/course-tasks', title: '课程任务', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M16 4h2a2 2 0 012 2v14a2 2 0 01-2 2H6a2 2 0 01-2-2V6a2 2 0 012-2h2"/></svg>', color: 'var(--accent-amber)' },
      { to: '/course-subtasks', title: '课程子任务', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="4" width="18" height="18" rx="2"/></svg>', color: 'var(--accent-sky)' },
      { to: '/course-elections', title: '选修管理', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2"/></svg>', color: 'var(--accent-mint)' },
    ],
  },
  {
    label: '查询与统计',
    items: [
      { to: '/schedules', title: '课表查看', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="4" width="18" height="18" rx="2"/></svg>', color: 'var(--accent-teal)' },
      { to: '/statistics', title: '统计汇总', icon: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><line x1="18" y1="20" x2="18" y2="10"/></svg>', color: 'var(--accent-amber)' },
    ],
  },
]

async function refreshStats() {
  try {
    const [colRes, teaRes, stuRes, couRes, ctRes, ceRes] = await Promise.all([
      api.get<ApiResponse>('/api/colleges'),
      api.get<ApiResponse>('/api/teachers'),
      api.get<ApiResponse>('/api/students'),
      api.get<ApiResponse>('/api/courses'),
      api.get<ApiResponse>('/api/course-tasks'),
      api.get<ApiResponse>('/api/course-elections'),
    ])
    stats.colleges = colRes.data.data?.length || 0
    stats.teachers = teaRes.data.data?.length || 0
    stats.students = stuRes.data.data?.length || 0
    stats.courses = couRes.data.data?.length || 0
    stats.courseTasks = ctRes.data.data?.length || 0
    stats.elections = ceRes.data.data?.length || 0
  } catch { /* silent */ }
}

onMounted(() => refreshStats())
</script>
