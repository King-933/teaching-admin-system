<template>
  <div>
    <div class="page-header"><h1>学生管理</h1><button class="btn btn-primary" @click="openAdd">+ 新增学生</button></div>
    <div class="card">
      <div class="card-header"><h3>学生列表</h3>
        <div class="search-bar">
          <input v-model="search" type="text" placeholder="搜索姓名或学号..." />
          <select v-model="filterClass" style="width:160px"><option :value="0">全部班级</option><option v-for="c in classgroups" :key="c.id" :value="c.id">{{ c.name }}</option></select>
        </div>
      </div>
      <table class="data-table" v-if="filteredList.length">
        <thead><tr><th>ID</th><th>学号</th><th>姓名</th><th>性别</th><th>班级</th><th>专业</th><th>学院</th><th style="width:120px">操作</th></tr></thead>
        <tbody><tr v-for="item in filteredList" :key="item.id"><td class="num-col">{{ item.id }}</td><td>{{ item.studentNo }}</td><td><strong>{{ item.name }}</strong></td><td><span :class="'badge '+(item.gender==='女'?'badge-female':'badge-male')">{{ item.gender }}</span></td><td>{{ item.className }}</td><td>{{ item.specialityName }}</td><td>{{ item.collegeName }}</td><td class="actions-col"><button class="btn btn-sm btn-edit" @click="openEdit(item)">编辑</button><button class="btn btn-sm btn-delete" @click="confirmDelete(item)">删除</button></td></tr></tbody>
      </table>
      <div class="empty-state" v-else><p>{{ search||filterClass?'未找到匹配的学生':'暂无学生数据，点击上方按钮新增' }}</p></div>
    </div>
    <div class="modal-overlay" v-if="showModal" @click.self="closeModal"><div class="modal-box"><h3>{{ isEdit?'编辑学生':'新增学生' }}</h3>
      <div class="form-group"><label>姓名 <span class="required">*</span></label><input v-model="form.name" type="text" placeholder="请输入学生姓名" /></div>
      <div class="form-group"><label>学号 <span class="required">*</span></label><input v-model="form.studentNo" type="text" placeholder="学号全局唯一" /></div>
      <div class="form-group"><label>性别</label><select v-model="form.gender"><option value="男">男</option><option value="女">女</option></select></div>
      <div class="form-group"><label>所属班级 <span class="required">*</span></label><select v-model="form.classgroupId"><option :value="0" disabled>— 请选择班级 —</option><option v-for="c in classgroups" :key="c.id" :value="c.id">{{ c.name }} ({{ c.specialityName }} — {{ c.collegeName }})</option></select></div>
      <div class="modal-actions"><button class="btn btn-secondary" @click="closeModal" :disabled="saving">取消</button><button class="btn btn-primary" @click="handleSave" :disabled="saving">{{ saving?'保存中...':(isEdit?'保存修改':'确认新增') }}</button></div>
    </div></div>
    <div class="modal-overlay" v-if="showDelete" @click.self="showDelete=false"><div class="modal-box" style="max-width:400px"><h3>确认删除</h3><p style="color:var(--muted)">确定要删除学生「{{ deleteTarget?.name }}」({{ deleteTarget?.studentNo }}) 吗？其选课记录将同步删除。</p>
      <div class="modal-actions"><button class="btn btn-secondary" @click="showDelete=false" :disabled="saving">取消</button><button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger)" @click="handleDelete" :disabled="saving">{{ saving?'删除中...':'确认删除' }}</button></div>
    </div></div>
    <div class="toast toast-success" v-if="toastVisible&&toastType==='success'">{{ toastMessage }}</div><div class="toast toast-error" v-if="toastVisible&&toastType==='error'">{{ toastMessage }}</div>
  </div>
</template>
<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'
interface Student { id: number; name: string; studentNo: string; gender: string; classgroupId: number; className: string; specialityName: string; collegeName: string }
interface Classgroup { id: number; name: string; specialityName: string; collegeName: string }
const list = ref<Student[]>([]); const classgroups = ref<Classgroup[]>([])
const search = ref(''); const filterClass = ref(0)
const showModal = ref(false); const showDelete = ref(false); const isEdit = ref(false); const saving = ref(false)
const deleteTarget = ref<Student|null>(null); const editId = ref<number|null>(null)
const form = reactive({ name: '', studentNo: '', gender: '男', classgroupId: 0 as number })
const toastVisible = ref(false); const toastType = ref<'success'|'error'>('success'); const toastMessage = ref('')
let toastTimer: ReturnType<typeof setTimeout>|null = null
function showToast(type:'success'|'error',msg:string){if(toastTimer)clearTimeout(toastTimer);toastType.value=type;toastMessage.value=msg;toastVisible.value=true;toastTimer=setTimeout(()=>{toastVisible.value=false},3000)}
const filteredList = computed(()=>{const q=search.value.toLowerCase();return list.value.filter(s=>{if(filterClass.value&&s.classgroupId!==filterClass.value)return false;return s.name.toLowerCase().includes(q)||s.studentNo.toLowerCase().includes(q)})})
async function refresh(){try{const[sRes,cRes]=await Promise.all([api.get<ApiResponse<Student[]>>('/api/students'),api.get<ApiResponse<Classgroup[]>>('/api/classgroups')]);list.value=sRes.data.data||[];classgroups.value=cRes.data.data||[]}catch(e:any){showToast('error',e.message)}}
function openAdd(){isEdit.value=false;editId.value=null;form.name='';form.studentNo='';form.gender='男';form.classgroupId=0;showModal.value=true}
function openEdit(item:Student){isEdit.value=true;editId.value=item.id;form.name=item.name;form.studentNo=item.studentNo;form.gender=item.gender;form.classgroupId=item.classgroupId;showModal.value=true}
function closeModal(){showModal.value=false}
async function handleSave(){if(!form.name.trim()){showToast('error','学生姓名不能为空');return}if(!form.studentNo.trim()){showToast('error','学号不能为空');return}if(!form.classgroupId){showToast('error','请选择所属班级');return}saving.value=true;try{if(isEdit.value&&editId.value){await api.put(`/api/students/${editId.value}`,form);showToast('success','学生已更新')}else{await api.post('/api/students',form);showToast('success','学生已新增')}closeModal();await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
function confirmDelete(item:Student){deleteTarget.value=item;showDelete.value=true}
async function handleDelete(){if(!deleteTarget.value)return;saving.value=true;try{await api.delete(`/api/students/${deleteTarget.value.id}`);showToast('success','学生已删除');showDelete.value=false;await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
onMounted(()=>refresh())
</script>
