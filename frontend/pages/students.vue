<template>
  <div>
    <PageHeader title="学生管理">
      <template #actions>
        <button class="btn btn-primary btn-sm" @click="openAdd">+ 添加学生</button>
      </template>
    </PageHeader>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" type="text" placeholder="搜索姓名或学号..." />
        <select v-model="filterClass">
          <option :value="0">全部班级</option>
          <option v-for="c in classgroups" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
      </div>
    </div>

    <div class="card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>学号</th>
            <th>姓名</th>
            <th>性别</th>
            <th>班级</th>
            <th>专业</th>
            <th>学院</th>
            <th class="actions-col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="s in filteredList" :key="s.id">
            <td class="num-col">{{ s.id }}</td>
            <td>{{ s.studentNo }}</td>
            <td>{{ s.name }}</td>
            <td>
              <AppBadge :variant="s.gender === '女' ? 'female' : 'male'">{{ s.gender }}</AppBadge>
            </td>
            <td>{{ s.className }}</td>
            <td>{{ s.specialityName }}</td>
            <td>{{ s.collegeName }}</td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm" @click="openEdit(s)">编辑</button>
              <button class="btn btn-delete btn-sm" @click="confirmDelete(s)">删除</button>
            </td>
          </tr>
          <tr v-if="!filteredList.length">
            <td colspan="8" style="text-align:center;padding:32px;color:var(--muted);">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <AppModal v-model="showModal" :title="isEdit ? '编辑学生' : '添加学生'">
      <template #default>
        <div class="form-group">
          <label>姓名 <span class="required">*</span></label>
          <input v-model="form.name" type="text" required />
        </div>
        <div class="form-group">
          <label>学号 <span class="required">*</span></label>
          <input v-model="form.studentNo" type="text" required placeholder="学号全局唯一" />
        </div>
        <div class="form-group">
          <label>性别</label>
          <select v-model="form.gender">
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
        </div>
        <div class="form-group">
          <label>所属班级 <span class="required">*</span></label>
          <select v-model="form.classgroupId" required>
            <option :value="0" disabled>请选择班级</option>
            <option v-for="c in classgroups" :key="c.id" :value="c.id">{{ c.name }} ({{ c.specialityName }} — {{ c.collegeName }})</option>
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
        <p>确定要删除学生「{{ deleteTarget?.name }}」({{ deleteTarget?.studentNo }}) 吗？选课记录也将同步删除。</p>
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

interface Student { id: number; name: string; studentNo: string; gender: string; classgroupId: number; className: string; specialityName: string; collegeName: string }
interface Classgroup { id: number; name: string; specialityName: string; collegeName: string }

const list = ref<Student[]>([])
const classgroups = ref<Classgroup[]>([])
const search = ref('')
const filterClass = ref(0)
const showModal = ref(false)
const showDelete = ref(false)
const isEdit = ref(false)
const deleteTarget = ref<Student | null>(null)
const editId = ref<number | null>(null)
const form = reactive({ name: '', studentNo: '', gender: '男', classgroupId: 0 as number })

const filteredList = computed(() => {
  const q = search.value.toLowerCase()
  return list.value.filter(s => {
    if (filterClass.value && s.classgroupId !== filterClass.value) return false
    return s.name.toLowerCase().includes(q) || s.studentNo.toLowerCase().includes(q)
  })
})

async function loadList() {
  try {
    const [sRes, cRes] = await Promise.all([
      api.get<ApiResponse<Student[]>>('/api/students'),
      api.get<ApiResponse<Classgroup[]>>('/api/classgroups'),
    ])
    list.value = sRes.data.data || []
    classgroups.value = cRes.data.data || []
  } catch (e: any) { toast.error(e.message) }
}

function openAdd() { isEdit.value = false; editId.value = null; form.name = ''; form.studentNo = ''; form.gender = '男'; form.classgroupId = 0; showModal.value = true }
function openEdit(item: Student) { isEdit.value = true; editId.value = item.id; form.name = item.name; form.studentNo = item.studentNo; form.gender = item.gender; form.classgroupId = item.classgroupId; showModal.value = true }

async function handleSave() {
  if (!form.name.trim()) { toast.error('学生姓名不能为空'); return }
  if (!form.studentNo.trim()) { toast.error('学号不能为空'); return }
  if (!form.classgroupId) { toast.error('请选择所属班级'); return }
  try {
    if (isEdit.value && editId.value) {
      await api.put(`/api/students/${editId.value}`, form)
      toast.success('学生更新成功')
    } else {
      await api.post('/api/students', form)
      toast.success('学生添加成功')
    }
    showModal.value = false; await loadList()
  } catch (e: any) { toast.error(e.message || '保存失败') }
}

function confirmDelete(item: Student) { deleteTarget.value = item; showDelete.value = true }
async function handleDelete() {
  if (!deleteTarget.value) return
  try { await api.delete(`/api/students/${deleteTarget.value.id}`); toast.success('学生已删除'); showDelete.value = false; await loadList() } catch (e: any) { toast.error(e.message || '删除失败') }
}

onMounted(() => loadList())
</script>
