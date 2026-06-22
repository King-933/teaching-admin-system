<template>
  <div>
    <PageHeader title="课表查看" />

    <div class="tab-bar">
      <button :class="{ active: tab === 'class' }" @click="tab = 'class'">班级必修课表</button>
      <button :class="{ active: tab === 'student' }" @click="tab = 'student'">个人选修课表</button>
    </div>

    <!-- 班级必修课表 -->
    <template v-if="tab === 'class'">
      <div class="card">
        <div style="display:flex;align-items:center;gap:12px;">
          <label style="font-weight:500;white-space:nowrap;">选择班级：</label>
          <select v-model="selectedClass" @change="loadClassSchedule" style="width:auto;">
            <option :value="0" disabled>请选择班级</option>
            <option v-for="c in classgroups" :key="c.id" :value="c.id">{{ c.name }} ({{ c.specialityName }})</option>
          </select>
        </div>
      </div>

      <div v-if="classSchedule.length" class="schedule-grid">
        <div class="sg-header"></div>
        <div v-for="d in days" :key="d" class="sg-header">{{ d }}</div>
        <template v-for="p in 8" :key="p">
          <div class="sg-period">第{{ p }}节</div>
          <div v-for="d in 7" :key="d" :class="['sg-cell', getCell(d, p) ? 'has-course' : '']">
            <template v-if="getCell(d, p)">
              <div class="course-name">{{ getCell(d, p)!.courseName }}</div>
              <div class="course-info">{{ getCell(d, p)!.teacherName }}</div>
              <div class="course-info">{{ getCell(d, p)!.location }}</div>
            </template>
          </div>
        </template>
      </div>
      <div v-else-if="selectedClass" class="empty-state">该班级暂无课程安排</div>
    </template>

    <!-- 个人选修课表 -->
    <template v-if="tab === 'student'">
      <div class="card">
        <div style="display:flex;align-items:center;gap:12px;">
          <label style="font-weight:500;white-space:nowrap;">选择学生：</label>
          <select v-model="selectedStudent" @change="loadStudentSchedule" style="width:auto;">
            <option :value="0" disabled>请选择学生</option>
            <option v-for="s in students" :key="s.id" :value="s.id">{{ s.name }} ({{ s.studentNo }})</option>
          </select>
        </div>
      </div>

      <div v-if="studentSchedule.length" class="schedule-grid">
        <div class="sg-header"></div>
        <div v-for="d in days" :key="d" class="sg-header">{{ d }}</div>
        <template v-for="p in 8" :key="p">
          <div class="sg-period">第{{ p }}节</div>
          <div v-for="d in 7" :key="d" :class="['sg-cell', getStudentCell(d, p) ? 'has-course' : '']">
            <template v-if="getStudentCell(d, p)">
              <div class="course-name">{{ getStudentCell(d, p)!.courseName }}</div>
              <div class="course-info">{{ getStudentCell(d, p)!.teacherName }}</div>
              <div class="course-info">{{ getStudentCell(d, p)!.location }}</div>
            </template>
          </div>
        </template>
      </div>
      <div v-else-if="selectedStudent" class="empty-state">该学生暂无选修课程</div>
    </template>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

const toast = useToast()

const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

interface ScheduleItem { dayOfWeek: number; startPeriod: number; endPeriod: number; courseName: string; teacherName: string; location: string }

interface Classgroup { id: number; name: string; specialityName: string }
interface Student { id: number; name: string; studentNo: string }

const tab = ref<'class' | 'student'>('class')
const classgroups = ref<Classgroup[]>([])
const students = ref<Student[]>([])
const selectedClass = ref(0)
const selectedStudent = ref(0)
const classSchedule = ref<ScheduleItem[]>([])
const studentSchedule = ref<ScheduleItem[]>([])

function getCell(day: number, period: number) {
  return classSchedule.value.find(s => s.dayOfWeek === day && period >= s.startPeriod && period <= s.endPeriod) || null
}

function getStudentCell(day: number, period: number) {
  return studentSchedule.value.find(s => s.dayOfWeek === day && period >= s.startPeriod && period <= s.endPeriod) || null
}

async function loadClassSchedule() {
  if (!selectedClass.value) return
  try {
    const res = await api.get<ApiResponse<ScheduleItem[]>>(`/api/classgroups/${selectedClass.value}/schedule`)
    classSchedule.value = res.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

async function loadStudentSchedule() {
  if (!selectedStudent.value) return
  try {
    const res = await api.get<ApiResponse<ScheduleItem[]>>(`/api/students/${selectedStudent.value}/schedule`)
    studentSchedule.value = res.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

onMounted(async () => {
  try {
    const [cgRes, sRes] = await Promise.all([
      api.get<ApiResponse<Classgroup[]>>('/api/classgroups'),
      api.get<ApiResponse<Student[]>>('/api/students'),
    ])
    classgroups.value = cgRes.data.data || []
    students.value = sRes.data.data || []
  } catch { /* silent */ }
})
</script>
