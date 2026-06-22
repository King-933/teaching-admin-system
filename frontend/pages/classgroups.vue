<template>
  <div>
    <PageHeader title="班级管理">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 添加班级</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索班级名称..." />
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
            <th>班级名称</th>
            <th>入学年份</th>
            <th>所属专业</th>
            <th>所属学院</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in filteredList" :key="c.id">
            <td class="num-col">{{ c.id }}</td>
            <td>{{ c.name }}</td>
            <td class="num-col">{{ c.year }}</td>
            <td>{{ c.specialityName }}</td>
            <td>{{ c.collegeName }}</td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm" @click="openEdit(c)">编辑</button>
              <button class="btn btn-delete btn-sm" @click="confirmDelete(c)">删除</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="6" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <AppModal v-model="showModal" :title="isEdit ? '编辑班级' : '添加班级'">
      <template #default>
        <div class="form-group">
          <label>班级名称 <span class="required">*</span></label>
          <input v-model="form.name" type="text" required />
        </div>
        <div class="form-group">
          <label>入学年份</label>
          <input v-model.number="form.year" type="number" />
        </div>
        <div class="form-group">
          <label>所属专业 <span class="required">*</span></label>
          <select v-model="form.specialityId" required>
            <option :value="0" disabled>请选择专业</option>
            <option v-for="s in specialities" :key="s.id" :value="s.id">{{ s.name }} ({{ s.collegeName }})</option>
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
        <p>确定要删除班级「{{ deleteTarget?.name }}」吗？</p>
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

interface Classgroup { id: number; name: string; year: number; specialityId: number; specialityName: string; collegeName: string }
interface Speciality { id: number; name: string; collegeId: number; collegeName: string }
interface College { id: number; name: string }

const list = ref<Classgroup[]>([])
const specialities = ref<Speciality[]>([])
const colleges = ref<College[]>([])
const search = ref('')
const filterCollege = ref(0)
const showModal = ref(false)
const showDelete = ref(false)
const isEdit = ref(false)
const deleteTarget = ref<Classgroup | null>(null)
const editId = ref<number | null>(null)
const form = reactive({ name: '', year: new Date().getFullYear(), specialityId: 0 as number })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(c => {
    if (filterCollege.value) {
      const spec = specialities.value.find(s => s.id === c.specialityId)
      if (!spec || spec.collegeId !== filterCollege.value) return false
    }
    return c.name.toLowerCase().includes(q)
  })
})

async function loadList() {
  try {
    const [cgRes, sRes, cRes] = await Promise.all([
      api.get<ApiResponse<Classgroup[]>>('/api/classgroups'),
      api.get<ApiResponse<Speciality[]>>('/api/specialities'),
      api.get<ApiResponse<College[]>>('/api/colleges'),
    ])
    list.value = cgRes.data.data || []
    specialities.value = sRes.data.data || []
    colleges.value = cRes.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() { isEdit.value = false; editId.value = null; form.name = ''; form.year = new Date().getFullYear(); form.specialityId = 0; showModal.value = true }
function openEdit(item: Classgroup) { isEdit.value = true; editId.value = item.id; form.name = item.name; form.year = item.year; form.specialityId = item.specialityId; showModal.value = true }

async function handleSave() {
  if (!form.name.trim()) { toast.error('班级名称不能为空'); return }
  if (!form.specialityId) { toast.error('请选择所属专业'); return }
  try {
    if (isEdit.value && editId.value) {
      await api.put(`/api/classgroups/${editId.value}`, form)
      toast.success('班级更新成功')
    } else {
      await api.post('/api/classgroups', form)
      toast.success('班级添加成功')
    }
    showModal.value = false; await loadList()
  } catch (e: any) { toast.error(e.message || '保存失败') }
}

function confirmDelete(item: Classgroup) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  try { await api.delete(`/api/classgroups/${deleteTarget.value.id}`); toast.success('班级已删除'); showDelete.value = false; await loadList() } catch (e: any) { toast.error(e.message || '删除失败') }
}

onMounted(() => loadList())
</script>
