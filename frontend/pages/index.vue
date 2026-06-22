<template>
  <div>
    <PageHeader title="教务管理系统">
      <template #actions>
        <button class="btn btn-secondary btn-sm" @click="resetData">重置数据</button>
      </template>
    </PageHeader>

    <!-- Stats overview -->
    <div class="stats-row">
      <div v-for="s in statsCards" :key="s.label" class="stat-card">
        <div class="stat-num">{{ s.value }}</div>
        <div class="stat-label">{{ s.label }}</div>
      </div>
    </div>

    <!-- Module cards -->
    <h3 style="margin-bottom:16px;font-weight:600;">功能模块</h3>
    <div class="module-grid">
      <NuxtLink v-for="m in modules" :key="m.to" :to="m.to" class="module-card">
        <div class="module-icon" v-html="m.icon"></div>
        <h3>{{ m.title }}</h3>
        <p>{{ m.desc }}</p>
      </NuxtLink>
    </div>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

const toast = useToast()

interface Stats {
  colleges: number
  teachers: number
  students: number
  courses: number
  courseTasks: number
  elections: number
}

const stats = reactive<Stats>({
  colleges: 0, teachers: 0, students: 0,
  courses: 0, courseTasks: 0, elections: 0,
})

const statsCards = computed(() => [
  { label: '学院', value: stats.colleges },
  { label: '教师', value: stats.teachers },
  { label: '学生', value: stats.students },
  { label: '课程', value: stats.courses },
  { label: '课程任务', value: stats.courseTasks },
  { label: '选修记录', value: stats.elections },
])

const modules = [
  { to: '/colleges', title: '学院管理', desc: '管理学院基本信息，包括名称和所在位置', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="3" y1="9" x2="21" y2="9"/><line x1="9" y1="21" x2="9" y2="9"/></svg>' },
  { to: '/teachers', title: '教师管理', desc: '管理教师信息，支持归属学院和职称设定', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 4-7 8-7s8 3 8 7"/></svg>' },
  { to: '/specialities', title: '专业管理', desc: '管理专业信息，每个专业归属一个学院', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="2" y="3" width="20" height="14" rx="2"/><line x1="8" y1="21" x2="16" y2="21"/><line x1="12" y1="17" x2="12" y2="21"/></svg>' },
  { to: '/classgroups', title: '班级管理', desc: '管理班级信息，含入学年份和专业归属', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="3" y1="9" x2="21" y2="9"/></svg>' },
  { to: '/students', title: '学生管理', desc: '管理学生信息，学号全局唯一', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="7" r="4"/><path d="M5.5 21c0-4 3-7 6.5-7s6.5 3 6.5 7"/></svg>' },
  { to: '/courses', title: '课程管理', desc: '管理课程信息，含学分和必修/选修类型', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 19.5A2.5 2.5 0 016.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 014 19.5v-15A2.5 2.5 0 016.5 2z"/></svg>' },
  { to: '/course-tasks', title: '课程任务指派', desc: '将课程指派给教师，支持多对多关联', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M16 4h2a2 2 0 012 2v14a2 2 0 01-2 2H6a2 2 0 01-2-2V6a2 2 0 012-2h2"/><rect x="8" y="2" width="8" height="4" rx="1"/></svg>' },
  { to: '/course-subtasks', title: '课程子任务管理', desc: '设定课程任务的上课时间、地点和班级', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>' },
  { to: '/course-elections', title: '选修课程管理', desc: '学生选修课程任务，支持查询选修记录', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2"/><rect x="9" y="3" width="6" height="4" rx="1"/><path d="M9 14l2 2 4-4"/></svg>' },
  { to: '/schedules', title: '课表查看', desc: '查看班级必修课表和个人选修课表', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><path d="M9 14l2 2 4-4"/></svg>' },
  { to: '/statistics', title: '统计汇总', desc: '按专业、教师、学院维度进行数据统计', icon: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>' },
]

async function loadStats() {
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
  } catch { /* 后端不可用时静默 */ }
}

async function resetData() {
  if (!confirm('确认重置所有数据为初始状态？此操作不可撤销。')) return
  try {
    await api.post('/api/reset')
    toast.success('数据已重置')
    await loadStats()
  } catch (e: any) {
    toast.error(e.message || '重置失败')
  }
}

onMounted(() => loadStats())
</script>
