<template>
  <div>
    <div class="page-header"><h1>课程子任务管理</h1><button class="btn btn-primary" @click="openAdd">+ 新增子任务</button></div>
    <div class="card">
      <div class="card-header"><h3>子任务列表（班级必修课表安排）</h3>
        <div class="search-bar"><input v-model="search" type="text" placeholder="搜索课程..." /></div>
      </div>
      <table class="data-table" v-if="filteredList.length">
        <thead><tr><th>ID</th><th>课程</th><th>教师</th><th>班级</th><th>学期</th><th>上课日</th><th>节次</th><th>地点</th><th style="width:120px">操作</th></tr></thead>
        <tbody><tr v-for="item in filteredList" :key="item.id"><td class="num-col">{{ item.id }}</td><td><strong>{{ item.courseName }}</strong></td><td>{{ item.teacherName }}</td><td>{{ item.className }}</td><td>{{ fmtSemester(item.semester) }}</td><td class="num-col">{{ dayLabel(item.dayOfWeek) }}</td><td class="num-col">{{ item.startPeriod }}-{{ item.endPeriod }}节</td><td>{{ item.location }}</td><td class="actions-col"><button class="btn btn-sm btn-edit" @click="openEdit(item)">编辑</button><button class="btn btn-sm btn-delete" @click="confirmDelete(item)">删除</button></td></tr></tbody>
      </table>
      <div class="empty-state" v-else><p>{{ search?'未找到匹配的子任务':'暂无课程子任务' }}</p></div>
    </div>
    <div class="modal-overlay" v-if="showModal" @click.self="closeModal"><div class="modal-box"><h3>{{ isEdit?'编辑子任务':'新增课程子任务' }}</h3>
      <div class="form-group"><label>课程任务 <span class="required">*</span></label><select v-model="form.courseTaskId"><option :value="0" disabled>— 请选择 —</option><option v-for="t in tasks" :key="t.id" :value="t.id">{{ t.courseName }} — {{ t.teacherName }}</option></select></div>
      <div class="form-group"><label>班级 <span class="required">*</span></label><select v-model="form.classgroupId"><option :value="0" disabled>— 请选择班级 —</option><option v-for="c in classgroups" :key="c.id" :value="c.id">{{ c.name }} ({{ c.specialityName }} — {{ c.collegeName }})</option></select></div>
      <div class="form-row"><div class="form-group"><label>学期</label><input v-model="form.semester" type="text" placeholder="2025-2026-1" /></div><div class="form-group"><label>上课日</label><select v-model="form.dayOfWeek"><option v-for="d in days" :key="d.v" :value="d.v">{{ d.label }}</option></select></div></div>
      <div class="form-row"><div class="form-group"><label>起始节次</label><input v-model.number="form.startPeriod" type="number" min="1" max="12" /></div><div class="form-group"><label>结束节次</label><input v-model.number="form.endPeriod" type="number" min="1" max="12" /></div></div>
      <div class="form-group"><label>上课地点</label><input v-model="form.location" type="text" placeholder="例如：理A301" /></div>
      <div class="modal-actions"><button class="btn btn-secondary" @click="closeModal" :disabled="saving">取消</button><button class="btn btn-primary" @click="handleSave" :disabled="saving">{{ saving?'保存中...':(isEdit?'保存修改':'确认新增') }}</button></div>
    </div></div>
    <div class="modal-overlay" v-if="showDelete" @click.self="showDelete=false"><div class="modal-box" style="max-width:400px"><h3>确认删除</h3><p style="color:var(--muted)">确定删除「{{ deleteTarget?.courseName }}」的子任务安排？</p>
      <div class="modal-actions"><button class="btn btn-secondary" @click="showDelete=false" :disabled="saving">取消</button><button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger)" @click="handleDelete" :disabled="saving">{{ saving?'删除中...':'确认删除' }}</button></div>
    </div></div>
    <div class="toast toast-success" v-if="toastVisible&&toastType==='success'">{{ toastMessage }}</div><div class="toast toast-error" v-if="toastVisible&&toastType==='error'">{{ toastMessage }}</div>
  </div>
</template>
<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'
interface SubTask { id: number; courseTaskId: number; classgroupId: number; semester: string; dayOfWeek: number; startPeriod: number; endPeriod: number; location: string; courseName: string; teacherName: string; className: string }
interface CourseTask { id: number; courseName: string; teacherName: string }
interface Classgroup { id: number; name: string; specialityName: string; collegeName: string }
const days = [{v:1,label:'周一'},{v:2,label:'周二'},{v:3,label:'周三'},{v:4,label:'周四'},{v:5,label:'周五'},{v:6,label:'周六'},{v:7,label:'周日'}]
const list = ref<SubTask[]>([]); const tasks = ref<CourseTask[]>([]); const classgroups = ref<Classgroup[]>([])
const search = ref('')
const showModal = ref(false); const showDelete = ref(false); const isEdit = ref(false); const saving = ref(false)
const deleteTarget = ref<SubTask|null>(null); const editId = ref<number|null>(null)
const form = reactive({ courseTaskId: 0 as number, classgroupId: 0 as number, semester: '2025-2026-1', dayOfWeek: 1, startPeriod: 1, endPeriod: 2, location: '' })
const toastVisible = ref(false); const toastType = ref<'success'|'error'>('success'); const toastMessage = ref('')
let toastTimer: ReturnType<typeof setTimeout>|null = null
function showToast(type:'success'|'error',msg:string){if(toastTimer)clearTimeout(toastTimer);toastType.value=type;toastMessage.value=msg;toastVisible.value=true;toastTimer=setTimeout(()=>{toastVisible.value=false},3000)}
function dayLabel(d:number){const m:Record<number,string>={1:'周一',2:'周二',3:'周三',4:'周四',5:'周五',6:'周六',7:'周日'};return m[d]||String(d)}
function fmtSemester(s:string):string{if(!s)return'';const m=s.match(/^(\d{4})-(\d{4})-(\d)$/);return m?`${m[1]}-${m[2]}学年 第${m[3]==='1'?'一':'二'}学期`:s}
const filteredList = computed(()=>{const q=search.value.toLowerCase();return q?list.value.filter(s=>s.courseName.toLowerCase().includes(q)||s.teacherName.toLowerCase().includes(q)||s.className.toLowerCase().includes(q)):list.value})
async function refresh(){try{const[sRes,ctRes,cRes]=await Promise.all([api.get<ApiResponse<SubTask[]>>('/api/course-subtasks'),api.get<ApiResponse<CourseTask[]>>('/api/course-tasks'),api.get<ApiResponse<Classgroup[]>>('/api/classgroups')]);list.value=sRes.data.data||[];tasks.value=ctRes.data.data||[];classgroups.value=cRes.data.data||[]}catch(e:any){showToast('error',e.message)}}
function openAdd(){isEdit.value=false;editId.value=null;form.courseTaskId=0;form.classgroupId=0;form.semester='2025-2026-1';form.dayOfWeek=1;form.startPeriod=1;form.endPeriod=2;form.location='';showModal.value=true}
function openEdit(item:SubTask){isEdit.value=true;editId.value=item.id;form.courseTaskId=item.courseTaskId;form.classgroupId=item.classgroupId;form.semester=item.semester;form.dayOfWeek=item.dayOfWeek;form.startPeriod=item.startPeriod;form.endPeriod=item.endPeriod;form.location=item.location;showModal.value=true}
function closeModal(){showModal.value=false}
async function handleSave(){if(!form.courseTaskId||!form.classgroupId){showToast('error','请选择课程任务和班级');return}saving.value=true;try{if(isEdit.value&&editId.value){await api.put(`/api/course-subtasks/${editId.value}`,form);showToast('success','子任务已更新')}else{await api.post('/api/course-subtasks',form);showToast('success','子任务已创建')}closeModal();await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
function confirmDelete(item:SubTask){deleteTarget.value=item;showDelete.value=true}
async function handleDelete(){if(!deleteTarget.value)return;saving.value=true;try{await api.delete(`/api/course-subtasks/${deleteTarget.value.id}`);showToast('success','子任务已删除');showDelete.value=false;await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
onMounted(()=>refresh())
</script>
