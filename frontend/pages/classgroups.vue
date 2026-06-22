<template>
  <div>
    <div class="page-header"><h1>班级管理</h1><button class="btn btn-primary" @click="openAdd">+ 新增班级</button></div>
    <div class="card">
      <div class="card-header"><h3>班级列表</h3>
        <div class="search-bar">
          <input v-model="search" type="text" placeholder="搜索班级名称..." />
          <select v-model="filterCollege" style="width:160px"><option :value="0">全部学院</option><option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</option></select>
        </div>
      </div>
      <table class="data-table" v-if="filteredList.length">
        <thead><tr><th>ID</th><th>班级名称</th><th>入学年份</th><th>所属专业</th><th>所属学院</th><th style="width:120px">操作</th></tr></thead>
        <tbody><tr v-for="item in filteredList" :key="item.id"><td class="num-col">{{ item.id }}</td><td><strong>{{ item.name }}</strong></td><td class="num-col">{{ item.year }}</td><td>{{ item.specialityName }}</td><td>{{ item.collegeName }}</td><td class="actions-col"><button class="btn btn-sm btn-edit" @click="openEdit(item)">编辑</button><button class="btn btn-sm btn-delete" @click="confirmDelete(item)">删除</button></td></tr></tbody>
      </table>
      <div class="empty-state" v-else><p>{{ search||filterCollege?'未找到匹配的班级':'暂无班级数据，点击上方按钮新增' }}</p></div>
    </div>
    <div class="modal-overlay" v-if="showModal" @click.self="closeModal"><div class="modal-box"><h3>{{ isEdit?'编辑班级':'新增班级' }}</h3>
      <div class="form-group"><label>班级名称 <span class="required">*</span></label><input v-model="form.name" type="text" placeholder="例如：计科2101" /></div>
      <div class="form-group"><label>入学年份</label><input v-model.number="form.year" type="number" /></div>
      <div class="form-group"><label>所属专业 <span class="required">*</span></label><select v-model="form.specialityId"><option :value="0" disabled>— 请选择专业 —</option><option v-for="s in specialities" :key="s.id" :value="s.id">{{ s.name }} ({{ s.collegeName }})</option></select></div>
      <div class="modal-actions"><button class="btn btn-secondary" @click="closeModal" :disabled="saving">取消</button><button class="btn btn-primary" @click="handleSave" :disabled="saving">{{ saving?'保存中...':(isEdit?'保存修改':'确认新增') }}</button></div>
    </div></div>
    <div class="modal-overlay" v-if="showDelete" @click.self="showDelete=false"><div class="modal-box" style="max-width:400px"><h3>确认删除</h3><p style="color:var(--muted)">确定要删除班级「{{ deleteTarget?.name }}」吗？若存在关联学生或课程子任务将无法删除。</p>
      <div class="modal-actions"><button class="btn btn-secondary" @click="showDelete=false" :disabled="saving">取消</button><button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger)" @click="handleDelete" :disabled="saving">{{ saving?'删除中...':'确认删除' }}</button></div>
    </div></div>
    <div class="toast toast-success" v-if="toastVisible&&toastType==='success'">{{ toastMessage }}</div><div class="toast toast-error" v-if="toastVisible&&toastType==='error'">{{ toastMessage }}</div>
  </div>
</template>
<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'
interface Classgroup { id: number; name: string; year: number; specialityId: number; specialityName: string; collegeName: string }
interface Speciality { id: number; name: string; collegeId: number; collegeName: string }
interface College { id: number; name: string }
const list = ref<Classgroup[]>([]); const specialities = ref<Speciality[]>([]); const colleges = ref<College[]>([])
const search = ref(''); const filterCollege = ref(0)
const showModal = ref(false); const showDelete = ref(false); const isEdit = ref(false); const saving = ref(false)
const deleteTarget = ref<Classgroup|null>(null); const editId = ref<number|null>(null)
const form = reactive({ name: '', year: new Date().getFullYear(), specialityId: 0 as number })
const toastVisible = ref(false); const toastType = ref<'success'|'error'>('success'); const toastMessage = ref('')
let toastTimer: ReturnType<typeof setTimeout>|null = null
function showToast(type:'success'|'error',msg:string){if(toastTimer)clearTimeout(toastTimer);toastType.value=type;toastMessage.value=msg;toastVisible.value=true;toastTimer=setTimeout(()=>{toastVisible.value=false},3000)}
const filteredList = computed(()=>{const q=search.value.toLowerCase();return list.value.filter(c=>{if(filterCollege.value){const spec=specialities.value.find(s=>s.id===c.specialityId);if(!spec||spec.collegeId!==filterCollege.value)return false}return c.name.toLowerCase().includes(q)})})
async function refresh(){try{const[cgRes,sRes,cRes]=await Promise.all([api.get<ApiResponse<Classgroup[]>>('/api/classgroups'),api.get<ApiResponse<Speciality[]>>('/api/specialities'),api.get<ApiResponse<College[]>>('/api/colleges')]);list.value=cgRes.data.data||[];specialities.value=sRes.data.data||[];colleges.value=cRes.data.data||[]}catch(e:any){showToast('error',e.message)}}
function openAdd(){isEdit.value=false;editId.value=null;form.name='';form.year=new Date().getFullYear();form.specialityId=0;showModal.value=true}
function openEdit(item:Classgroup){isEdit.value=true;editId.value=item.id;form.name=item.name;form.year=item.year;form.specialityId=item.specialityId;showModal.value=true}
function closeModal(){showModal.value=false}
async function handleSave(){if(!form.name.trim()){showToast('error','班级名称不能为空');return}if(!form.specialityId){showToast('error','请选择所属专业');return}saving.value=true;try{if(isEdit.value&&editId.value){await api.put(`/api/classgroups/${editId.value}`,form);showToast('success','班级已更新')}else{await api.post('/api/classgroups',form);showToast('success','班级已新增')}closeModal();await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
function confirmDelete(item:Classgroup){deleteTarget.value=item;showDelete.value=true}
async function handleDelete(){if(!deleteTarget.value)return;saving.value=true;try{await api.delete(`/api/classgroups/${deleteTarget.value.id}`);showToast('success','班级已删除');showDelete.value=false;await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
onMounted(()=>refresh())
</script>
