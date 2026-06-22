<template>
  <div>
    <PageHeader title="课程子任务管理">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 添加子任务</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索课程、教师或班级..." />
      </div>
    </div>

    <div class="card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>课程</th>
            <th>教师</th>
            <th>班级</th>
            <th>学期</th>
            <th>上课日</th>
            <th>节次</th>
            <th>地点</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="s in filteredList" :key="s.id">
            <td class="num-col">{{ s.id }}</td>
            <td>{{ s.courseName }}</td>
            <td>{{ s.teacherName }}</td>
            <td>{{ s.className }}</td>
            <td>{{ s.semester }}</td>
            <td>{{ dayLabel(s.dayOfWeek) }}</td>
            <td>{{ s.startPeriod }}-{{ s.endPeriod }}节</td>
            <td>{{ s.location || '—' }}</td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm" @click="openEdit(s)">编辑</button>
              <button class="btn btn-delete btn-sm" @click="confirmDelete(s)">删除</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="9" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <AppModal v-model="showModal" :title="isEdit ? '编辑子任务' : '添加子任务'" max-width="560px">
      <template #default>
        <div class="form-group">
          <label>课程任务 <span class="required">*</span></label>
          <select v-model="form.courseTaskId" required>
            <option :value="0" disabled>请选择课程任务</option>
            <option v-for="t in courseTasks" :key="t.id" :value="t.id">{{ t.courseName }} — {{ t.teacherName }}</option>
          </select>
        </div>
        <div class="form-group">
          <label>班级 <span class="required">*</span></label>
          <select v-model="form.classgroupId" required>
            <option :value="0" disabled>请选择班级</option>
            <option v-for="c in classgroups" :key="c.id" :value="c.id">{{ c.name }} ({{ c.specialityName }} — {{ c.collegeName }})</option>
          </select>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>学期</label>
            <input v-model="form.semester" type="text" placeholder="2025-2026-1" />
          </div>
          <div class="form-group">
            <label>上课日</label>
            <select v-model="form.dayOfWeek">
              <option v-for="(d, i) in days" :key="i" :value="i + 1">{{ d }}</option>
            </select>
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>起始节次</label>
            <input v-model.number="form.startPeriod" type="number" min="1" max="12" />
          </div>
          <div class="form-group">
            <label>结束节次</label>
            <input v-model.number="form.endPeriod" type="number" min="1" max="12" />
          </div>
        </div>
        <div class="form-group">
          <label>上课地点</label>
          <input v-model="form.location" type="text" />
        </div>
      </template>
      <template #actions>
        <button class="btn btn-secondary" @click="showModal = false">取消</button>
        <button class="btn btn-primary" @click="handleSave">保存</button>
      </template>
    </AppModal>

    <AppModal v-model="showDelete" title="确认删除">
      <template #default>
        <p>确定要删除此子任务吗？</p>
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

interface SubTask { id: number; courseTaskId: number; classgroupId: number; semester: string; dayOfWeek: number; startPeriod: number; endPeriod: number; location: string; courseName: string; teacherName: string; className: string }
interface CourseTask { id: number; courseName: string; teacherName: string }
interface Classgroup { id: number; name: string; specialityName: string; collegeName: string }

const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const list = ref<SubTask[]>([])
const courseTasks = ref<CourseTask[]>([])
const classgroups = ref<Classgroup[]>([])
const search = ref('')
const showModal = ref(false)
const showDelete = ref(false)
const isEdit = ref(false)
const deleteTarget = ref<SubTask | null>(null)
const editId = ref<number | null>(null)
const form = reactive({ courseTaskId: 0 as number, classgroupId: 0 as number, semester: '2025-2026-1', dayOfWeek: 1, startPeriod: 1, endPeriod: 2, location: '' })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(s =>
    s.courseName.toLowerCase().includes(q) ||
    s.teacherName.toLowerCase().includes(q) ||
    s.className.toLowerCase().includes(q),
  )
})

function dayLabel(d: number) { return days[d - 1] || '' }

async function loadList() {
  try {
    const [sRes, ctRes, cRes] = await Promise.all([
      api.get<ApiResponse<SubTask[]>>('/api/course-subtasks'),
      api.get<ApiResponse<CourseTask[]>>('/api/course-tasks'),
      api.get<ApiResponse<Classgroup[]>>('/api/classgroups'),
    ])
    list.value = sRes.data.data || []
    courseTasks.value = ctRes.data.data || []
    classgroups.value = cRes.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() {
  isEdit.value = false; editId.value = null
  form.courseTaskId = 0; form.classgroupId = 0; form.semester = '2025-2026-1'
  form.dayOfWeek = 1; form.startPeriod = 1; form.endPeriod = 2; form.location = ''
  showModal.value = true
}

function openEdit(item: SubTask) {
  isEdit.value = true; editId.value = item.id
  form.courseTaskId = item.courseTaskId; form.classgroupId = item.classgroupId
  form.semester = item.semester; form.dayOfWeek = item.dayOfWeek
  form.startPeriod = item.startPeriod; form.endPeriod = item.endPeriod; form.location = item.location || ''
  showModal.value = true
}

async function handleSave() {
  if (!form.courseTaskId || !form.classgroupId) { toast.error('请选择课程任务和班级'); return }
  try {
    if (isEdit.value && editId.value) {
      await api.put(`/api/course-subtasks/${editId.value}`, form)
      toast.success('子任务更新成功')
    } else {
      await api.post('/api/course-subtasks', form)
      toast.success('子任务添加成功')
    }
    showModal.value = false; await loadList()
  } catch (e: any) { toast.error(e.message || '保存失败') }
}

function confirmDelete(item: SubTask) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  try { await api.delete(`/api/course-subtasks/${deleteTarget.value.id}`); toast.success('子任务已删除'); showDelete.value = false; await loadList() } catch (e: any) { toast.error(e.message || '删除失败') }
}

onMounted(() => loadList())
</script>
