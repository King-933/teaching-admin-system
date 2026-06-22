<template>
  <div>
    <PageHeader title="专业管理">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 添加专业</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索专业名称..." />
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
            <th>专业名称</th>
            <th>所属学院</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="s in filteredList" :key="s.id">
            <td class="num-col">{{ s.id }}</td>
            <td>{{ s.name }}</td>
            <td>{{ s.collegeName }}</td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm" @click="openEdit(s)">编辑</button>
              <button class="btn btn-delete btn-sm" @click="confirmDelete(s)">删除</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="4" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <AppModal v-model="showModal" :title="isEdit ? '编辑专业' : '添加专业'">
      <template #default>
        <div class="form-group">
          <label>专业名称 <span class="required">*</span></label>
          <input v-model="form.name" type="text" required />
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
        <p>确定要删除专业「{{ deleteTarget?.name }}」吗？</p>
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

interface Speciality { id: number; name: string; collegeId: number; collegeName: string }
interface College { id: number; name: string }

const list = ref<Speciality[]>([])
const colleges = ref<College[]>([])
const search = ref('')
const filterCollege = ref(0)
const showModal = ref(false)
const showDelete = ref(false)
const isEdit = ref(false)
const deleteTarget = ref<Speciality | null>(null)
const editId = ref<number | null>(null)
const form = reactive({ name: '', collegeId: 0 as number })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(s => {
    if (filterCollege.value && s.collegeId !== filterCollege.value) return false
    return s.name.toLowerCase().includes(q)
  })
})

async function loadList() {
  try {
    const [sRes, cRes] = await Promise.all([
      api.get<ApiResponse<Speciality[]>>('/api/specialities'),
      api.get<ApiResponse<College[]>>('/api/colleges'),
    ])
    list.value = sRes.data.data || []
    colleges.value = cRes.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() { isEdit.value = false; editId.value = null; form.name = ''; form.collegeId = 0; showModal.value = true }
function openEdit(item: Speciality) { isEdit.value = true; editId.value = item.id; form.name = item.name; form.collegeId = item.collegeId; showModal.value = true }

async function handleSave() {
  if (!form.name.trim()) { toast.error('专业名称不能为空'); return }
  if (!form.collegeId) { toast.error('请选择所属学院'); return }
  try {
    if (isEdit.value && editId.value) {
      await api.put(`/api/specialities/${editId.value}`, form)
      toast.success('专业更新成功')
    } else {
      await api.post('/api/specialities', form)
      toast.success('专业添加成功')
    }
    showModal.value = false; await loadList()
  } catch (e: any) { toast.error(e.message || '保存失败') }
}

function confirmDelete(item: Speciality) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  try { await api.delete(`/api/specialities/${deleteTarget.value.id}`); toast.success('专业已删除'); showDelete.value = false; await loadList() } catch (e: any) { toast.error(e.message || '删除失败') }
}

onMounted(() => loadList())
</script>
