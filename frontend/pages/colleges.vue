<template>
  <div>
    <PageHeader title="学院管理">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 添加学院</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索学院名称或位置..." />
      </div>
    </div>

    <div class="card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>学院名称</th>
            <th>所在位置</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in filteredList" :key="c.id">
            <td class="num-col">{{ c.id }}</td>
            <td>{{ c.name }}</td>
            <td>{{ c.location || '—' }}</td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm" @click="openEdit(c)">编辑</button>
              <button class="btn btn-delete btn-sm" @click="confirmDelete(c)">删除</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="4" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Add/Edit Modal -->
    <AppModal v-model="showModal" :title="isEdit ? '编辑学院' : '添加学院'">
      <template #default>
        <div class="form-group">
          <label>学院名称 <span class="required">*</span></label>
          <input v-model="form.name" type="text" required />
        </div>
        <div class="form-group">
          <label>所在位置</label>
          <input v-model="form.location" type="text" />
        </div>
      </template>
      <template #actions>
        <button class="btn btn-secondary" @click="showModal = false">取消</button>
        <button class="btn btn-primary" @click="handleSave">保存</button>
      </template>
    </AppModal>

    <!-- Delete Confirm Modal -->
    <AppModal v-model="showDelete" title="确认删除">
      <template #default>
        <p>确定要删除学院「{{ deleteTarget?.name }}」吗？此操作不可撤销。</p>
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

interface College { id: number; name: string; location: string }

const list = ref<College[]>([])
const search = ref('')
const showModal = ref(false)
const showDelete = ref(false)
const isEdit = ref(false)
const deleteTarget = ref<College | null>(null)
const editId = ref<number | null>(null)

const form = reactive({ name: '', location: '' })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(c =>
    c.name.toLowerCase().includes(q) ||
    (c.location || '').toLowerCase().includes(q),
  )
})

async function loadList() {
  try {
    const res = await api.get<ApiResponse<College[]>>('/api/colleges')
    list.value = res.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() {
  isEdit.value = false
  editId.value = null
  form.name = ''
  form.location = ''
  showModal.value = true
}

function openEdit(item: College) {
  isEdit.value = true
  editId.value = item.id
  form.name = item.name
  form.location = item.location || ''
  showModal.value = true
}

async function handleSave() {
  if (!form.name.trim()) { toast.error('学院名称不能为空'); return }
  try {
    if (isEdit.value && editId.value) {
      await api.put(`/api/colleges/${editId.value}`, form)
      toast.success('学院更新成功')
    } else {
      await api.post('/api/colleges', form)
      toast.success('学院添加成功')
    }
    showModal.value = false
    await loadList()
  } catch (e: any) { toast.error(e.message || '保存失败') }
}

function confirmDelete(item: College) {
  deleteTarget.value = item
  showDelete.value = true
}

async function handleDelete() {
  if (!deleteTarget.value) return
  try {
    await api.delete(`/api/colleges/${deleteTarget.value.id}`)
    toast.success('学院已删除')
    showDelete.value = false
    await loadList()
  } catch (e: any) { toast.error(e.message || '删除失败') }
}

onMounted(() => loadList())
</script>
