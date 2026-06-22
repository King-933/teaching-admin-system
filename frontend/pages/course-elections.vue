<template>
  <div>
    <PageHeader title="选修课程管理">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 学生选课</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索学生或课程..." />
        <select v-model="filterStudent">
          <option :value="0">全部学生</option>
          <option v-for="s in students" :key="s.id" :value="s.id">{{ s.name }} ({{ s.studentNo }})</option>
        </select>
      </div>
    </div>

    <div class="card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>学生</th>
            <th>课程</th>
            <th>教师</th>
            <th>时间安排</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="e in filteredList" :key="e.id">
            <td class="num-col">{{ e.id }}</td>
            <td>{{ e.studentName }}</td>
            <td>{{ e.courseName }}</td>
            <td>{{ e.teacherName }}</td>
            <td>
              <template v-if="e.subtaskInfo?.length">
                <div v-for="(si, i) in e.subtaskInfo" :key="i" style="margin-bottom:2px;">
                  {{ si.semester }} · {{ dayLabel(si.dayOfWeek) }} {{ si.startPeriod }}-{{ si.endPeriod }}节 {{ si.location }}
                </div>
              </template>
              <span v-else>—</span>
            </td>
            <td class="actions-col">
              <button class="btn btn-delete btn-sm" @click="confirmDelete(e)">退选</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="6" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <AppModal v-model="showModal" title="学生选课">
      <template #default>
        <div class="form-group">
          <label>选择学生 <span class="required">*</span></label>
          <select v-model="form.studentId" required>
            <option :value="0" disabled>请选择学生</option>
            <option v-for="s in students" :key="s.id" :value="s.id">{{ s.name }} ({{ s.studentNo }}) — {{ s.className }}</option>
          </select>
        </div>
        <div class="form-group">
          <label>选择课程任务 <span class="required">*</span></label>
          <select v-model="form.courseTaskId" required>
            <option :value="0" disabled>请选择课程任务</option>
            <option v-for="t in courseTasks" :key="t.id" :value="t.id">{{ t.courseName }} — {{ t.teacherName }} ({{ t.teacherTitle }})</option>
          </select>
        </div>
      </template>
      <template #actions>
        <button class="btn btn-secondary" @click="showModal = false">取消</button>
        <button class="btn btn-primary" @click="handleSave">确认选课</button>
      </template>
    </AppModal>

    <AppModal v-model="showDelete" title="确认退选">
      <template #default>
        <p>确定要让学生「{{ deleteTarget?.studentName }}」退出「{{ deleteTarget?.courseName }}」吗？</p>
      </template>
      <template #actions>
        <button class="btn btn-secondary" @click="showDelete = false">取消</button>
        <button class="btn btn-delete" @click="handleDelete">确认退选</button>
      </template>
    </AppModal>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

const toast = useToast()

interface SubTaskInfo { semester: string; dayOfWeek: number; startPeriod: number; endPeriod: number; location: string }
interface Election { id: number; studentId: number; courseTaskId: number; studentName: string; courseName: string; teacherName: string; subtaskInfo: SubTaskInfo[] }
interface Student { id: number; name: string; studentNo: string; className: string }
interface CourseTask { id: number; courseName: string; teacherName: string; teacherTitle: string }

const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const list = ref<Election[]>([])
const students = ref<Student[]>([])
const courseTasks = ref<CourseTask[]>([])
const search = ref('')
const filterStudent = ref(0)
const showModal = ref(false)
const showDelete = ref(false)
const deleteTarget = ref<Election | null>(null)
const form = reactive({ studentId: 0 as number, courseTaskId: 0 as number })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(e => {
    if (filterStudent.value && e.studentId !== filterStudent.value) return false
    return e.studentName.toLowerCase().includes(q) || e.courseName.toLowerCase().includes(q) || e.teacherName.toLowerCase().includes(q)
  })
})

function dayLabel(d: number) { return days[d - 1] || '' }

async function loadList() {
  try {
    const [eRes, sRes, ctRes] = await Promise.all([
      api.get<ApiResponse<Election[]>>('/api/course-elections'),
      api.get<ApiResponse<Student[]>>('/api/students'),
      api.get<ApiResponse<CourseTask[]>>('/api/course-tasks'),
    ])
    list.value = eRes.data.data || []
    students.value = sRes.data.data || []
    courseTasks.value = ctRes.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() { form.studentId = 0; form.courseTaskId = 0; showModal.value = true }

async function handleSave() {
  if (!form.studentId || !form.courseTaskId) { toast.error('请选择学生和课程任务'); return }
  try {
    await api.post('/api/course-elections', form)
    toast.success('选课成功')
    showModal.value = false; await loadList()
  } catch (e: any) { toast.error(e.message || '选课失败') }
}

function confirmDelete(item: Election) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  try { await api.delete(`/api/course-elections/${deleteTarget.value.id}`); toast.success('退选成功'); showDelete.value = false; await loadList() } catch (e: any) { toast.error(e.message || '退选失败') }
}

onMounted(() => loadList())
</script>
