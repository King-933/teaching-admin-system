<template>
  <div>
    <div class="page-header"><h1>选修课程管理</h1><button class="btn btn-primary" @click="openAdd">+ 学生选课</button></div>
    <div class="card">
      <div class="card-header"><h3>选修列表</h3>
        <div class="search-bar">
          <input v-model="search" type="text" placeholder="搜索学生或课程..." />
          <select v-model="filterStudent" style="width:180px"><option :value="0">全部学生</option><option v-for="s in students" :key="s.id" :value="s.id">{{ s.name }} ({{ s.studentNo }})</option></select>
        </div>
      </div>
      <table class="data-table" v-if="filteredList.length">
        <thead><tr><th>ID</th><th>学生</th><th>课程</th><th>教师</th><th>时间安排</th><th style="width:100px">操作</th></tr></thead>
        <tbody><tr v-for="item in filteredList" :key="item.id"><td class="num-col">{{ item.id }}</td><td><strong>{{ item.studentName }}</strong></td><td>{{ item.courseName }}</td><td>{{ item.teacherName }}</td><td><template v-if="item.subtaskInfo?.length"><div v-for="(si,i) in item.subtaskInfo" :key="i" style="margin-bottom:2px;">{{ si.semester }} · {{ dayLabel(si.dayOfWeek) }} {{ si.startPeriod }}-{{ si.endPeriod }}节 {{ si.location }}</div></template><span v-else>—</span></td><td class="actions-col"><button class="btn btn-sm btn-delete" @click="confirmDelete(item)">退选</button></td></tr></tbody>
      </table>
      <div class="empty-state" v-else><p>{{ search||filterStudent?'未找到匹配的选修记录':'暂无选修记录' }}</p></div>
    </div>
    <div class="modal-overlay" v-if="showModal" @click.self="closeModal"><div class="modal-box"><h3>学生选课</h3>
      <div class="form-group"><label>选择学生 <span class="required">*</span></label><select v-model="form.studentId"><option :value="0" disabled>— 请选择学生 —</option><option v-for="s in students" :key="s.id" :value="s.id">{{ s.name }} ({{ s.studentNo }}) — {{ s.className }}</option></select></div>
      <div class="form-group"><label>选择课程任务 <span class="required">*</span></label><select v-model="form.courseTaskId"><option :value="0" disabled>— 请选择课程任务 —</option><option v-for="t in courseTasks" :key="t.id" :value="t.id">{{ t.courseName }} — {{ t.teacherName }} ({{ t.teacherTitle }})</option></select></div>
      <div class="modal-actions"><button class="btn btn-secondary" @click="closeModal" :disabled="saving">取消</button><button class="btn btn-primary" @click="handleSave" :disabled="saving">{{ saving?'选课中...':'确认选课' }}</button></div>
    </div></div>
    <div class="modal-overlay" v-if="showDelete" @click.self="showDelete=false"><div class="modal-box" style="max-width:400px"><h3>确认退选</h3><p style="color:var(--muted)">确定要让学生「{{ deleteTarget?.studentName }}」退出「{{ deleteTarget?.courseName }}」吗？</p>
      <div class="modal-actions"><button class="btn btn-secondary" @click="showDelete=false" :disabled="saving">取消</button><button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger)" @click="handleDelete" :disabled="saving">{{ saving?'退选中...':'确认退选' }}</button></div>
    </div></div>
    <div class="toast toast-success" v-if="toastVisible&&toastType==='success'">{{ toastMessage }}</div><div class="toast toast-error" v-if="toastVisible&&toastType==='error'">{{ toastMessage }}</div>
  </div>
</template>
<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'
interface SubTaskInfo { semester: string; dayOfWeek: number; startPeriod: number; endPeriod: number; location: string }
interface Election { id: number; studentId: number; courseTaskId: number; studentName: string; courseName: string; teacherName: string; subtaskInfo: SubTaskInfo[] }
interface Student { id: number; name: string; studentNo: string; className: string }
interface CourseTask { id: number; courseName: string; teacherName: string; teacherTitle: string }
const dayLabels: Record<number,string> = {1:'周一',2:'周二',3:'周三',4:'周四',5:'周五',6:'周六',7:'周日'}
function dayLabel(d:number){return dayLabels[d]||String(d)}
const list = ref<Election[]>([]); const students = ref<Student[]>([]); const courseTasks = ref<CourseTask[]>([])
const search = ref(''); const filterStudent = ref(0)
const showModal = ref(false); const showDelete = ref(false); const saving = ref(false)
const deleteTarget = ref<Election|null>(null)
const form = reactive({ studentId: 0 as number, courseTaskId: 0 as number })
const toastVisible = ref(false); const toastType = ref<'success'|'error'>('success'); const toastMessage = ref('')
let toastTimer: ReturnType<typeof setTimeout>|null = null
function showToast(type:'success'|'error',msg:string){if(toastTimer)clearTimeout(toastTimer);toastType.value=type;toastMessage.value=msg;toastVisible.value=true;toastTimer=setTimeout(()=>{toastVisible.value=false},3000)}
const filteredList = computed(()=>{const q=search.value.toLowerCase();return list.value.filter(e=>{if(filterStudent.value&&e.studentId!==filterStudent.value)return false;return e.studentName.toLowerCase().includes(q)||e.courseName.toLowerCase().includes(q)||e.teacherName.toLowerCase().includes(q)})})
async function refresh(){try{const params=filterStudent.value?`?studentId=${filterStudent.value}`:'';const[eRes,sRes,ctRes]=await Promise.all([api.get<ApiResponse<Election[]>>(`/api/course-elections${params}`),api.get<ApiResponse<Student[]>>('/api/students'),api.get<ApiResponse<CourseTask[]>>('/api/course-tasks')]);list.value=eRes.data.data||[];students.value=sRes.data.data||[];courseTasks.value=ctRes.data.data||[]}catch(e:any){showToast('error',e.message)}}
function openAdd(){form.studentId=0;form.courseTaskId=0;showModal.value=true}
function closeModal(){showModal.value=false}
async function handleSave(){if(!form.studentId||!form.courseTaskId){showToast('error','请选择学生和课程任务');return}saving.value=true;try{await api.post('/api/course-elections',form);showToast('success','选课成功');closeModal();await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
function confirmDelete(item:Election){deleteTarget.value=item;showDelete.value=true}
async function handleDelete(){if(!deleteTarget.value)return;saving.value=true;try{await api.delete(`/api/course-elections/${deleteTarget.value.id}`);showToast('success','退选成功');showDelete.value=false;await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
watch(filterStudent,()=>refresh())
onMounted(()=>refresh())
</script>
