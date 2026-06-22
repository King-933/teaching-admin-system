<template>
  <div>
    <PageHeader title="课程管理">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 添加课程</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索课程名称..." />
        <select v-model="filterType">
          <option value="">全部类型</option>
          <option value="必修">必修</option>
          <option value="选修">选修</option>
        </select>
      </div>
    </div>

    <div class="card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>课程名称</th>
            <th>学分</th>
            <th>类型</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in filteredList" :key="c.id">
            <td class="num-col">{{ c.id }}</td>
            <td>{{ c.name }}</td>
            <td class="num-col">{{ c.credit }}</td>
            <td>
              <AppBadge :variant="c.type === '选修' ? 'elective' : 'required'">{{ c.type }}</AppBadge>
            </td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm" @click="openEdit(c)">编辑</button>
              <button class="btn btn-delete btn-sm" @click="confirmDelete(c)">删除</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="5" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <AppModal v-model="showModal" :title="isEdit ? '编辑课程' : '添加课程'">
      <template #default>
        <div class="form-group">
          <label>课程名称 <span class="required">*</span></label>
          <input v-model="form.name" type="text" required placeholder="课程名称唯一" />
        </div>
        <div class="form-group">
          <label>学分</label>
          <input v-model.number="form.credit" type="number" min="0" max="10" step="0.5" />
        </div>
        <div class="form-group">
          <label>课程类型</label>
          <select v-model="form.type">
            <option value="必修">必修</option>
            <option value="选修">选修</option>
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
        <p>确定要删除课程「{{ deleteTarget?.name }}」吗？</p>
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

interface Course { id: number; name: string; credit: number; type: string }

const list = ref<Course[]>([])
const search = ref('')
const filterType = ref('')
const showModal = ref(false)
const showDelete = ref(false)
const isEdit = ref(false)
const deleteTarget = ref<Course | null>(null)
const editId = ref<number | null>(null)
const form = reactive({ name: '', credit: 3, type: '必修' })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(c => {
    if (filterType.value && c.type !== filterType.value) return false
    return c.name.toLowerCase().includes(q)
  })
})

async function loadList() {
  try {
    const res = await api.get<ApiResponse<Course[]>>('/api/courses')
    list.value = res.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() { isEdit.value = false; editId.value = null; form.name = ''; form.credit = 3; form.type = '必修'; showModal.value = true }
function openEdit(item: Course) { isEdit.value = true; editId.value = item.id; form.name = item.name; form.credit = item.credit; form.type = item.type; showModal.value = true }

async function handleSave() {
  if (!form.name.trim()) { toast.error('课程名称不能为空'); return }
  try {
    if (isEdit.value && editId.value) {
      await api.put(`/api/courses/${editId.value}`, form)
      toast.success('课程更新成功')
    } else {
      await api.post('/api/courses', form)
      toast.success('课程添加成功')
    }
    showModal.value = false; await loadList()
  } catch (e: any) { toast.error(e.message || '保存失败') }
}

function confirmDelete(item: Course) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  try { await api.delete(`/api/courses/${deleteTarget.value.id}`); toast.success('课程已删除'); showDelete.value = false; await loadList() } catch (e: any) { toast.error(e.message || '删除失败') }
}

onMounted(() => loadList())
</script>
