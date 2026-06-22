<template>
  <div>
    <div class="page-header">
      <h1>教师管理</h1>
      <button class="btn btn-primary" @click="openAdd">+ 新增教师</button>
    </div>

    <div class="card">
      <div class="card-header">
        <h3>教师列表</h3>
        <div class="search-bar">
          <input v-model="search" type="text" placeholder="搜索教师姓名..." />
          <select v-model="filterCollege" style="width:160px">
            <option :value="0">全部学院</option>
            <option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>
      </div>
      <table class="data-table" v-if="filteredList.length">
        <thead>
          <tr><th>ID</th><th>姓名</th><th>职称</th><th>所属学院</th><th style="width:120px">操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="item in filteredList" :key="item.id">
            <td class="num-col">{{ item.id }}</td>
            <td><strong>{{ item.name }}</strong></td>
            <td>{{ item.title || '—' }}</td>
            <td>{{ item.collegeName }}</td>
            <td class="actions-col">
              <button class="btn btn-sm btn-edit" @click="openEdit(item)">编辑</button>
              <button class="btn btn-sm btn-delete" @click="confirmDelete(item)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div class="empty-state" v-else>
        <p>{{ search || filterCollege ? '未找到匹配的教师' : '暂无教师数据，点击上方按钮新增' }}</p>
      </div>
    </div>

    <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
      <div class="modal-box">
        <h3>{{ isEdit ? '编辑教师' : '新增教师' }}</h3>
        <div class="form-group"><label>姓名 <span class="required">*</span></label><input v-model="form.name" type="text" placeholder="请输入教师姓名" /></div>
        <div class="form-group"><label>职称</label><input v-model="form.title" type="text" placeholder="教授 / 副教授 / 讲师" /></div>
        <div class="form-group"><label>所属学院 <span class="required">*</span></label>
          <select v-model="form.collegeId"><option :value="0" disabled>— 请选择学院 —</option><option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</option></select>
        </div>
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="closeModal" :disabled="saving">取消</button>
          <button class="btn btn-primary" @click="handleSave" :disabled="saving">{{ saving ? '保存中...' : (isEdit ? '保存修改' : '确认新增') }}</button>
        </div>
      </div>
    </div>

    <div class="modal-overlay" v-if="showDelete" @click.self="showDelete = false">
      <div class="modal-box" style="max-width:400px">
        <h3>确认删除</h3>
        <p style="color:var(--muted)">确定要删除教师「{{ deleteTarget?.name }}」吗？若已关联课程任务将无法删除。</p>
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="showDelete = false" :disabled="saving">取消</button>
          <button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger)" @click="handleDelete" :disabled="saving">{{ saving ? '删除中...' : '确认删除' }}</button>
        </div>
      </div>
    </div>

    <div class="toast toast-success" v-if="toastVisible && toastType === 'success'">{{ toastMessage }}</div>
    <div class="toast toast-error" v-if="toastVisible && toastType === 'error'">{{ toastMessage }}</div>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

interface Teacher { id: number; name: string; title: string; collegeId: number; collegeName: string }
interface College { id: number; name: string }

const list = ref<Teacher[]>([])
const colleges = ref<College[]>([])
const search = ref('')
const filterCollege = ref(0)
const showModal = ref(false)
const showDelete = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const deleteTarget = ref<Teacher | null>(null)
const editId = ref<number | null>(null)
const form = reactive({ name: '', title: '', collegeId: 0 as number })

const toastVisible = ref(false)
const toastType = ref<'success' | 'error'>('success')
const toastMessage = ref('')
let toastTimer: ReturnType<typeof setTimeout> | null = null
function showToast(type: 'success' | 'error', msg: string) {
  if (toastTimer) clearTimeout(toastTimer)
  toastType.value = type; toastMessage.value = msg; toastVisible.value = true
  toastTimer = setTimeout(() => { toastVisible.value = false }, 3000)
}

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(t => {
    if (filterCollege.value && t.collegeId !== filterCollege.value) return false
    return t.name.toLowerCase().includes(q) || (t.title || '').toLowerCase().includes(q)
  })
})

async function refresh() {
  try {
    const [tRes, cRes] = await Promise.all([
      api.get<ApiResponse<Teacher[]>>('/api/teachers'),
      api.get<ApiResponse<College[]>>('/api/colleges'),
    ])
    list.value = tRes.data.data || []; colleges.value = cRes.data.data || []
  } catch (e: any) { showToast('error', e.message) }
}

function openAdd() { isEdit.value = false; editId.value = null; form.name = ''; form.title = ''; form.collegeId = 0; showModal.value = true }
function openEdit(item: Teacher) { isEdit.value = true; editId.value = item.id; form.name = item.name; form.title = item.title || ''; form.collegeId = item.collegeId; showModal.value = true }
function closeModal() { showModal.value = false }

async function handleSave() {
  if (!form.name.trim()) { showToast('error', '教师姓名不能为空'); return }
  if (!form.collegeId) { showToast('error', '请选择所属学院'); return }
  saving.value = true
  try {
    if (isEdit.value && editId.value) { await api.put(`/api/teachers/${editId.value}`, form); showToast('success', '教师已更新') }
    else { await api.post('/api/teachers', form); showToast('success', '教师已新增') }
    closeModal(); await refresh()
  } catch (e: any) { showToast('error', e.message) } finally { saving.value = false }
}

function confirmDelete(item: Teacher) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  saving.value = true
  try { await api.delete(`/api/teachers/${deleteTarget.value.id}`); showToast('success', '教师已删除'); showDelete.value = false; await refresh() } catch (e: any) { showToast('error', e.message) } finally { saving.value = false }
}

onMounted(() => refresh())
</script>
