<template>
  <div>
    <PageHeader title="教师管理">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 添加教师</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索教师姓名..." />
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
            <th>姓名</th>
            <th>职称</th>
            <th>所属学院</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="t in filteredList" :key="t.id">
            <td class="num-col">{{ t.id }}</td>
            <td>{{ t.name }}</td>
            <td>{{ t.title || '—' }}</td>
            <td>{{ t.collegeName }}</td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm" @click="openEdit(t)">编辑</button>
              <button class="btn btn-delete btn-sm" @click="confirmDelete(t)">删除</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="5" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <AppModal v-model="showModal" :title="isEdit ? '编辑教师' : '添加教师'">
      <template #default>
        <div class="form-group">
          <label>姓名 <span class="required">*</span></label>
          <input v-model="form.name" type="text" required />
        </div>
        <div class="form-group">
          <label>职称</label>
          <input v-model="form.title" type="text" placeholder="教授 / 副教授 / 讲师" />
        </div>
        <div class="form-group">
          <label>所属学院 <span class="required">*</span></label>
          <select v-model="form.collegeId" required>
            <option :value="0" disabled>请选择学院</option>
            <option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</option>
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
        <p>确定要删除教师「{{ deleteTarget?.name }}」吗？</p>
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

interface Teacher { id: number; name: string; title: string; collegeId: number; collegeName: string }
interface College { id: number; name: string }

const list = ref<Teacher[]>([])
const colleges = ref<College[]>([])
const search = ref('')
const filterCollege = ref(0)
const showModal = ref(false)
const showDelete = ref(false)
const isEdit = ref(false)
const deleteTarget = ref<Teacher | null>(null)
const editId = ref<number | null>(null)

const form = reactive({ name: '', title: '', collegeId: 0 as number })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(t => {
    if (filterCollege.value && t.collegeId !== filterCollege.value) return false
    return t.name.toLowerCase().includes(q) || (t.title || '').toLowerCase().includes(q)
  })
})

async function loadList() {
  try {
    const [tRes, cRes] = await Promise.all([
      api.get<ApiResponse<Teacher[]>>('/api/teachers'),
      api.get<ApiResponse<College[]>>('/api/colleges'),
    ])
    list.value = tRes.data.data || []
    colleges.value = cRes.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() {
  isEdit.value = false; editId.value = null
  form.name = ''; form.title = ''; form.collegeId = 0
  showModal.value = true
}

function openEdit(item: Teacher) {
  isEdit.value = true; editId.value = item.id
  form.name = item.name; form.title = item.title || ''; form.collegeId = item.collegeId
  showModal.value = true
}

async function handleSave() {
  if (!form.name.trim()) { toast.error('教师姓名不能为空'); return }
  if (!form.collegeId) { toast.error('请选择所属学院'); return }
  try {
    if (isEdit.value && editId.value) {
      await api.put(`/api/teachers/${editId.value}`, form)
      toast.success('教师更新成功')
    } else {
      await api.post('/api/teachers', form)
      toast.success('教师添加成功')
    }
    showModal.value = false
    await loadList()
  } catch (e: any) { toast.error(e.message || '保存失败') }
}

function confirmDelete(item: Teacher) { deleteTarget.value = item; showDelete.value = true }

async function handleDelete() {
  if (!deleteTarget.value) return
  try {
    await api.delete(`/api/teachers/${deleteTarget.value.id}`)
    toast.success('教师已删除'); showDelete.value = false; await loadList()
  } catch (e: any) { toast.error(e.message || '删除失败') }
}

onMounted(() => loadList())
</script>
