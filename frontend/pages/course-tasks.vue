<template>
  <div>
    <div class="page-header"><h1>课程任务指派</h1><button class="btn btn-primary" @click="openAdd">+ 创建任务</button></div>
    <div class="card">
      <div class="card-header"><h3>课程任务列表</h3>
        <div class="search-bar">
          <input v-model="search" type="text" placeholder="搜索课程或教师..." />
          <select v-model="filterCollege" style="width:160px"><option :value="0">全部学院</option><option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</option></select>
        </div>
      </div>
      <table class="data-table" v-if="filteredList.length">
        <thead><tr><th>ID</th><th>课程名称</th><th>授课教师</th><th>职称</th><th>所属学院</th><th style="width:100px">操作</th></tr></thead>
        <tbody><tr v-for="item in filteredList" :key="item.id"><td class="num-col">{{ item.id }}</td><td><strong>{{ item.courseName }}</strong></td><td>{{ item.teacherName }}</td><td>{{ item.teacherTitle||'—' }}</td><td>{{ item.collegeName }}</td><td class="actions-col"><button class="btn btn-sm btn-delete" @click="confirmDelete(item)">删除</button></td></tr></tbody>
      </table>
      <div class="empty-state" v-else><p>{{ search||filterCollege?'未找到匹配的课程任务':'暂无课程任务，点击上方按钮创建' }}</p></div>
    </div>
    <div class="modal-overlay" v-if="showModal" @click.self="closeModal"><div class="modal-box"><h3>创建课程任务</h3>
      <div class="form-group"><label>选择课程 <span class="required">*</span></label><select v-model="form.courseId"><option :value="0" disabled>— 请选择课程 —</option><option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }} [{{ c.type }}] {{ c.credit }}学分</option></select></div>
      <div class="form-group"><label>指派教师 <span class="required">*</span></label><select v-model="form.teacherId"><option :value="0" disabled>— 请选择教师 —</option><option v-for="t in teachers" :key="t.id" :value="t.id">{{ t.name }} ({{ t.title }}) — {{ t.collegeName }}</option></select></div>
      <div class="modal-actions"><button class="btn btn-secondary" @click="closeModal" :disabled="saving">取消</button><button class="btn btn-primary" @click="handleSave" :disabled="saving">{{ saving?'创建中...':'确认创建' }}</button></div>
    </div></div>
    <div class="modal-overlay" v-if="showDelete" @click.self="showDelete=false"><div class="modal-box" style="max-width:400px"><h3>确认删除</h3><p style="color:var(--muted)">确定要删除课程任务「{{ deleteTarget?.courseName }} — {{ deleteTarget?.teacherName }}」吗？若存在关联子任务或选课记录将无法删除。</p>
      <div class="modal-actions"><button class="btn btn-secondary" @click="showDelete=false" :disabled="saving">取消</button><button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger)" @click="handleDelete" :disabled="saving">{{ saving?'删除中...':'确认删除' }}</button></div>
    </div></div>
    <div class="toast toast-success" v-if="toastVisible&&toastType==='success'">{{ toastMessage }}</div><div class="toast toast-error" v-if="toastVisible&&toastType==='error'">{{ toastMessage }}</div>
  </div>
</template>
<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'
interface CourseTask { id: number; courseId: number; teacherId: number; courseName: string; teacherName: string; teacherTitle: string; collegeName: string }
interface Course { id: number; name: string; type: string; credit: number }
interface Teacher { id: number; name: string; title: string; collegeName: string }
interface College { id: number; name: string }
const list = ref<CourseTask[]>([]); const courses = ref<Course[]>([]); const teachers = ref<Teacher[]>([]); const colleges = ref<College[]>([])
const search = ref(''); const filterCollege = ref(0)
const showModal = ref(false); const showDelete = ref(false); const saving = ref(false)
const deleteTarget = ref<CourseTask|null>(null)
const form = reactive({ courseId: 0 as number, teacherId: 0 as number })
const toastVisible = ref(false); const toastType = ref<'success'|'error'>('success'); const toastMessage = ref('')
let toastTimer: ReturnType<typeof setTimeout>|null = null
function showToast(type:'success'|'error',msg:string){if(toastTimer)clearTimeout(toastTimer);toastType.value=type;toastMessage.value=msg;toastVisible.value=true;toastTimer=setTimeout(()=>{toastVisible.value=false},3000)}
const filteredList = computed(()=>{const q=search.value.toLowerCase();return list.value.filter(t=>{if(filterCollege.value){const teacher=teachers.value.find(x=>x.id===t.teacherId);if(!teacher||!colleges.value.find(c=>c.name===teacher.collegeName&&c.id===filterCollege.value))return false}return t.courseName.toLowerCase().includes(q)||t.teacherName.toLowerCase().includes(q)})})
async function refresh(){try{const[ctRes,cRes,tRes,colRes]=await Promise.all([api.get<ApiResponse<CourseTask[]>>('/api/course-tasks'),api.get<ApiResponse<Course[]>>('/api/courses'),api.get<ApiResponse<Teacher[]>>('/api/teachers'),api.get<ApiResponse<College[]>>('/api/colleges')]);list.value=ctRes.data.data||[];courses.value=cRes.data.data||[];teachers.value=tRes.data.data||[];colleges.value=colRes.data.data||[]}catch(e:any){showToast('error',e.message)}}
function openAdd(){form.courseId=0;form.teacherId=0;showModal.value=true}
function closeModal(){showModal.value=false}
async function handleSave(){if(!form.courseId||!form.teacherId){showToast('error','请选择课程和教师');return}saving.value=true;try{await api.post('/api/course-tasks',form);showToast('success','课程任务已创建');closeModal();await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
function confirmDelete(item:CourseTask){deleteTarget.value=item;showDelete.value=true}
async function handleDelete(){if(!deleteTarget.value)return;saving.value=true;try{await api.delete(`/api/course-tasks/${deleteTarget.value.id}`);showToast('success','课程任务已删除');showDelete.value=false;await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
onMounted(()=>refresh())
</script>
