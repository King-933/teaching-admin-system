<template>
  <div>
    <PageHeader title="课程任务指派">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 创建任务</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索课程或教师..." />
        <select v-model="filterCollege">
          <option :value="0">全部学院</option>
          <option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
      </div>
    </div>

    <div class="card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>课程名称</th>
            <th>授课教师</th>
            <th>职称</th>
            <th>所属学院</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="t in filteredList" :key="t.id">
            <td class="num-col">{{ t.id }}</td>
            <td>{{ t.courseName }}</td>
            <td>{{ t.teacherName }}</td>
            <td>{{ t.teacherTitle || '—' }}</td>
            <td>{{ t.collegeName }}</td>
            <td class="actions-col">
              <button class="btn btn-delete btn-sm" @click="confirmDelete(t)">删除</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="6" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <AppModal v-model="showModal" title="创建课程任务">
      <template #default>
        <div class="form-group">
          <label>选择课程 <span class="required">*</span></label>
          <select v-model="form.courseId" required>
            <option :value="0" disabled>请选择课程</option>
            <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }} [{{ c.type }}] {{ c.credit }}学分</option>
          </select>
        </div>
        <div class="form-group">
          <label>指派教师 <span class="required">*</span></label>
          <select v-model="form.teacherId" required>
            <option :value="0" disabled>请选择教师</option>
            <option v-for="t in teachers" :key="t.id" :value="t.id">{{ t.name }} ({{ t.title }}) — {{ t.collegeName }}</option>
          </select>
        </div>
      </template>
      <template #actions>
        <button class="btn btn-secondary" @click="showModal = false">取消</button>
        <button class="btn btn-primary" @click="handleSave">保存</button>
      </template>
    </AppModal>

    <AppModal v-model="showDelete" title="确认删除">
      <template #default>
        <p>确定要删除课程任务「{{ deleteTarget?.courseName }} — {{ deleteTarget?.teacherName }}」吗？</p>
      </template>
      <template #actions>
        <button class="btn btn-secondary" @click="showDelete = false">取消</button>
        <button class="btn btn-delete" @click="handleDelete">确认删除</button>
      </template>
    </AppModal>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

const toast = useToast()

interface CourseTask { id: number; courseId: number; teacherId: number; courseName: string; teacherName: string; teacherTitle: string; collegeName: string }
interface Course { id: number; name: string; type: string; credit: number }
interface Teacher { id: number; name: string; title: string; collegeName: string }
interface College { id: number; name: string }

const list = ref<CourseTask[]>([])
const courses = ref<Course[]>([])
const teachers = ref<Teacher[]>([])
const colleges = ref<College[]>([])
const search = ref('')
const filterCollege = ref(0)
const showModal = ref(false)
const showDelete = ref(false)
const deleteTarget = ref<CourseTask | null>(null)
const form = reactive({ courseId: 0 as number, teacherId: 0 as number })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(t => {
    if (filterCollege.value) {
      const teacher = teachers.value.find(x => x.id === t.teacherId)
      if (!teacher || !colleges.value.find(c => c.name === teacher.collegeName && c.id === filterCollege.value)) return false
    }
    return t.courseName.toLowerCase().includes(q) || t.teacherName.toLowerCase().includes(q)
  })
})

async function loadList() {
  try {
    const [ctRes, cRes, tRes, colRes] = await Promise.all([
      api.get<ApiResponse<CourseTask[]>>('/api/course-tasks'),
      api.get<ApiResponse<Course[]>>('/api/courses'),
      api.get<ApiResponse<Teacher[]>>('/api/teachers'),
      api.get<ApiResponse<College[]>>('/api/colleges'),
    ])
    list.value = ctRes.data.data || []
    courses.value = cRes.data.data || []
    teachers.value = tRes.data.data || []
    colleges.value = colRes.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() { form.courseId = 0; form.teacherId = 0; showModal.value = true }

async function handleSave() {
  if (!form.courseId || !form.teacherId) { toast.error('请选择课程和教师'); return }
  try {
    await api.post('/api/course-tasks', form)
    toast.success('课程任务创建成功')
    showModal.value = false; await loadList()
  } catch (e: any) { toast.error(e.message || '创建失败') }
}

function confirmDelete(item: CourseTask) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  try { await api.delete(`/api/course-tasks/${deleteTarget.value.id}`); toast.success('课程任务已删除'); showDelete.value = false; await loadList() } catch (e: any) { toast.error(e.message || '删除失败') }
}

onMounted(() => loadList())
</script>
