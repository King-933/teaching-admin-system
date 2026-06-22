<template>
  <div>
    <div class="page-header">
      <h1>学院管理</h1>
      <button class="btn btn-primary" @click="openAdd">+ 新增学院</button>
    </div>

    <div class="card">
      <div class="card-header">
        <h3>学院列表</h3>
        <div class="search-bar"><input v-model="search" type="text" placeholder="搜索学院..." /></div>
      </div>
      <table class="data-table" v-if="filteredList.length">
        <thead><tr><th>ID</th><th>学院名称</th><th>所在位置</th><th style="width:120px">操作</th></tr></thead>
        <tbody>
          <tr v-for="item in filteredList" :key="item.id">
            <td class="num-col">{{ item.id }}</td><td><strong>{{ item.name }}</strong></td><td>{{ item.location || '—' }}</td>
            <td class="actions-col">
              <button class="btn btn-sm btn-edit" @click="openEdit(item)">编辑</button>
              <button class="btn btn-sm btn-delete" @click="confirmDelete(item)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div class="empty-state" v-else><p>{{ search ? '未找到匹配的学院' : '暂无学院数据，点击上方按钮新增' }}</p></div>
    </div>

    <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
      <div class="modal-box">
        <h3>{{ isEdit ? '编辑学院' : '新增学院' }}</h3>
        <div class="form-group"><label>学院名称 <span class="required">*</span></label><input v-model="form.name" type="text" placeholder="例如：计算机科学与技术学院" /></div>
        <div class="form-group"><label>所在位置</label><input v-model="form.location" type="text" placeholder="例如：理工楼A座3层" /></div>
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="closeModal" :disabled="saving">取消</button>
          <button class="btn btn-primary" @click="handleSave" :disabled="saving">{{ saving ? '保存中...' : (isEdit ? '保存修改' : '确认新增') }}</button>
        </div>
      </div>
    </div>

    <div class="modal-overlay" v-if="showDelete" @click.self="showDelete=false">
      <div class="modal-box" style="max-width:400px">
        <h3>确认删除</h3><p style="color:var(--muted)">确定要删除学院「{{ deleteTarget?.name }}」吗？若存在关联教师或专业将无法删除。</p>
        <div class="modal-actions">
          <button class="btn btn-secondary" @click="showDelete=false" :disabled="saving">取消</button>
          <button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger)" @click="handleDelete" :disabled="saving">{{ saving ? '删除中...' : '确认删除' }}</button>
        </div>
      </div>
    </div>

    <div class="toast toast-success" v-if="toastVisible && toastType==='success'">{{ toastMessage }}</div>
    <div class="toast toast-error" v-if="toastVisible && toastType==='error'">{{ toastMessage }}</div>
  </div>
</template>

<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'

interface College { id: number; name: string; location: string }
const list = ref<College[]>([])
const search = ref('')
const showModal = ref(false); const showDelete = ref(false); const isEdit = ref(false); const saving = ref(false)
const deleteTarget = ref<College | null>(null); const editId = ref<number | null>(null)
const form = reactive({ name: '', location: '' })
const toastVisible = ref(false); const toastType = ref<'success'|'error'>('success'); const toastMessage = ref('')
let toastTimer: ReturnType<typeof setTimeout> | null = null
function showToast(type: 'success'|'error', msg: string) { if (toastTimer) clearTimeout(toastTimer); toastType.value = type; toastMessage.value = msg; toastVisible.value = true; toastTimer = setTimeout(() => { toastVisible.value = false }, 3000) }

const filteredList = computed(() => { const q = search.value.toLowerCase(); return list.value.filter(c => c.name.toLowerCase().includes(q) || (c.location || '').toLowerCase().includes(q)) })

async function refresh() { try { const res = await api.get<ApiResponse<College[]>>('/api/colleges'); list.value = res.data.data || [] } catch (e: any) { showToast('error', e.message) } }
function openAdd() { isEdit.value = false; editId.value = null; form.name = ''; form.location = ''; showModal.value = true }
function openEdit(item: College) { isEdit.value = true; editId.value = item.id; form.name = item.name; form.location = item.location || ''; showModal.value = true }
function closeModal() { showModal.value = false }

async function handleSave() {
  if (!form.name.trim()) { showToast('error', '学院名称不能为空'); return }
  saving.value = true
  try {
    if (isEdit.value && editId.value) { await api.put(`/api/colleges/${editId.value}`, form); showToast('success', '学院已更新') }
    else { await api.post('/api/colleges', form); showToast('success', '学院已新增') }
    closeModal(); await refresh()
  } catch (e: any) { showToast('error', e.message) } finally { saving.value = false }
}

function confirmDelete(item: College) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  saving.value = true
  try { await api.delete(`/api/colleges/${deleteTarget.value.id}`); showToast('success', '学院已删除'); showDelete.value = false; await refresh() } catch (e: any) { showToast('error', e.message) } finally { saving.value = false }
}

onMounted(() => refresh())
</script>
