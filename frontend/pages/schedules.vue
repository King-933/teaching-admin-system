<template>
  <div>
    <div class="page-header">
      <h1>课表查看</h1>
    </div>

    <div class="tab-bar">
      <button :class="{ active: tab === 'class' }" @click="tab = 'class'">班级必修课表</button>
      <button :class="{ active: tab === 'student' }" @click="tab = 'student'">个人选修课表</button>
    </div>

    <!-- 班级必修课表 -->
    <template v-if="tab === 'class'">
      <div class="card">
        <div class="card-header">
          <h3>班级必修课表</h3>
          <div>
            <select v-model="selectedClass" @change="loadClassSchedule" style="width:auto;">
              <option :value="0">— 请选择班级 —</option>
              <option v-for="c in classgroups" :key="c.id" :value="c.id">{{ c.name }} ({{ c.specialityName }})</option>
            </select>
          </div>
        </div>
        <div v-if="selectedClass && classSchedule.length" style="margin-bottom:12px;font-size:13px;color:var(--muted);font-weight:500;">
          📅 {{ fmtSemester(classSchedule[0].semester) }}
        </div>
        <div v-if="selectedClass && classSchedule.length" class="schedule-grid">
          <div class="sg-header"></div>
          <div v-for="d in weekDays" :key="d" class="sg-header">{{ d }}</div>
          <template v-for="p in 8" :key="p">
            <div class="sg-period">第{{ p }}节</div>
            <div v-for="d in 7" :key="d" :class="['sg-cell', getCell(d, p) ? 'has-course' : '']">
              <template v-if="getCell(d, p)">
                <div class="course-name">{{ getCell(d, p)!.courseName }}</div>
                <div class="course-info">{{ getCell(d, p)!.teacherName }} · {{ getCell(d, p)!.location }}</div>
              </template>
            </div>
          </template>
        </div>
        <div v-else-if="selectedClass" class="empty-state"><p>该班级暂无课程安排</p></div>
      </div>
    </template>

    <!-- 个人选修课表 -->
    <template v-if="tab === 'student'">
      <div class="card">
        <div class="card-header">
          <h3>个人选修课表</h3>
          <div>
            <select v-model="selectedStudent" @change="loadStudentSchedule" style="width:auto;">
              <option :value="0">— 请选择学生 —</option>
              <option v-for="s in students" :key="s.id" :value="s.id">{{ s.name }} ({{ s.studentNo }})</option>
            </select>
          </div>
        </div>
        <div v-if="selectedStudent && studentSchedule.length" style="margin-bottom:12px;font-size:13px;color:var(--muted);font-weight:500;">
          📅 {{ fmtSemester(studentSchedule[0].semester) }}
        </div>
        <div v-if="selectedStudent && studentSchedule.length" class="schedule-grid">
          <div class="sg-header"></div>
          <div v-for="d in weekDays" :key="d" class="sg-header">{{ d }}</div>
          <template v-for="p in 8" :key="p">
            <div class="sg-period">第{{ p }}节</div>
            <div v-for="d in 7" :key="d" :class="['sg-cell', getStudentCell(d, p) ? 'has-course' : '']">
              <template v-if="getStudentCell(d, p)">
                <div class="course-name">{{ getStudentCell(d, p)!.courseName }}</div>
                <div class="course-info">{{ getStudentCell(d, p)!.teacherName }} · {{ getStudentCell(d, p)!.location }}</div>
              </template>
            </div>
          </template>
        </div>
        <div v-else-if="selectedStudent" class="empty-state"><p>该学生暂无选修课程</p></div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

const weekDays = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

function fmtSemester(s?: string): string {
  if (!s) return ''
  const m = s.match(/^(\d{4})-(\d{4})-(\d)$/)
  if (m) return `${m[1]}-${m[2]}学年 第${m[3] === '1' ? '一' : '二'}学期`
  return s
}

interface ScheduleItem { semester?: string; dayOfWeek: number; startPeriod: number; endPeriod: number; courseName: string; teacherName: string; location: string }
interface Classgroup { id: number; name: string; specialityName: string; collegeName: string }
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
  try { const res = await api.get<ApiResponse<ScheduleItem[]>>(`/api/schedule/classgroup/${selectedClass.value}`); classSchedule.value = res.data.data || [] } catch { /* silent */ }
}
async function loadStudentSchedule() {
  if (!selectedStudent.value) return
  try { const res = await api.get<ApiResponse<ScheduleItem[]>>(`/api/schedule/student/${selectedStudent.value}`); studentSchedule.value = res.data.data || [] } catch { /* silent */ }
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
