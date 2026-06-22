<template>
  <div>
    <div class="page-header">
      <h1>统计汇总</h1>
    </div>

    <!-- Stats overview -->
    <div class="stats-row">
      <div class="stat-card"><div class="stat-num">{{ overview.colleges }}</div><div class="stat-label">学院总数</div></div>
      <div class="stat-card"><div class="stat-num">{{ overview.teachers }}</div><div class="stat-label">教师总数</div></div>
      <div class="stat-card"><div class="stat-num">{{ overview.students }}</div><div class="stat-label">学生总数</div></div>
      <div class="stat-card"><div class="stat-num">{{ overview.courses }}</div><div class="stat-label">课程总数</div></div>
    </div>

    <!-- 各专业年级学生人数 -->
    <div class="section-title">各专业年级学生人数</div>
    <div class="card">
      <table class="data-table" v-if="statSpecialityYear.length">
        <thead><tr><th>专业名称</th><th>入学年份</th><th class="num-col">学生人数</th></tr></thead>
        <tbody>
          <tr v-for="(r, i) in statSpecialityYear" :key="i">
            <td><strong>{{ r.specialityName }}</strong></td><td class="num-col">{{ r.year }}</td><td class="num-col">{{ r.count }}</td>
          </tr>
        </tbody>
      </table>
      <div class="empty-state" v-else><p>暂无数据</p></div>
    </div>

    <!-- 教师承担课程任务数量 -->
    <div class="section-title">教师承担课程任务数量</div>
    <div class="card">
      <table class="data-table" v-if="statTeacherCourse.length">
        <thead><tr><th>教师姓名</th><th>职称</th><th class="num-col">课程任务数</th></tr></thead>
        <tbody>
          <tr v-for="(r, i) in statTeacherCourse" :key="i">
            <td><strong>{{ r.teacherName }}</strong></td><td>{{ r.title || '—' }}</td><td class="num-col">{{ r.count }}</td>
          </tr>
        </tbody>
      </table>
      <div class="empty-state" v-else><p>暂无数据</p></div>
    </div>

    <!-- 各学院开设课程总数 -->
    <div class="section-title">各学院开设课程总数</div>
    <div class="card">
      <table class="data-table" v-if="statCollegeCourse.length">
        <thead><tr><th>学院名称</th><th class="num-col">课程总数</th></tr></thead>
        <tbody>
          <tr v-for="(r, i) in statCollegeCourse" :key="i">
            <td><strong>{{ r.collegeName }}</strong></td><td class="num-col">{{ r.count }}</td>
          </tr>
        </tbody>
      </table>
      <div class="empty-state" v-else><p>暂无数据</p></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

const overview = reactive({ colleges: 0, teachers: 0, students: 0, courses: 0 })

interface SpecStat { specialityName: string; year: number; count: number }
interface TeacherStat { teacherName: string; title: string; count: number }
interface CollegeStat { collegeName: string; count: number }

const statSpecialityYear = ref<SpecStat[]>([])
const statTeacherCourse = ref<TeacherStat[]>([])
const statCollegeCourse = ref<CollegeStat[]>([])

onMounted(async () => {
  try {
    const [colR, teaR, stuR, couR, spyR, tccR, cccR] = await Promise.all([
      api.get<ApiResponse>('/api/colleges'),
      api.get<ApiResponse>('/api/teachers'),
      api.get<ApiResponse>('/api/students'),
      api.get<ApiResponse>('/api/courses'),
      api.get<ApiResponse<SpecStat[]>>('/api/statistics/students-by-speciality-year'),
      api.get<ApiResponse<TeacherStat[]>>('/api/statistics/teacher-course-count'),
      api.get<ApiResponse<CollegeStat[]>>('/api/statistics/college-course-count'),
    ])
    overview.colleges = colR.data.data?.length || 0
    overview.teachers = teaR.data.data?.length || 0
    overview.students = stuR.data.data?.length || 0
    overview.courses = couR.data.data?.length || 0
    statSpecialityYear.value = spyR.data.data || []
    statTeacherCourse.value = tccR.data.data || []
    statCollegeCourse.value = cccR.data.data || []
  } catch { /* silent */ }
})
</script>
