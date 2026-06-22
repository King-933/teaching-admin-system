<template>
  <div>
    <div class="page-header"><h1>课程管理</h1><button class="btn btn-primary" @click="openAdd">+ 新增课程</button></div>
    <div class="card">
      <div class="card-header"><h3>课程列表</h3>
        <div class="search-bar">
          <input v-model="search" type="text" placeholder="搜索课程..." />
          <select v-model="filterType" style="width:130px"><option value="">全部类型</option><option value="必修">必修</option><option value="选修">选修</option></select>
        </div>
      </div>
      <table class="data-table" v-if="filteredList.length">
        <thead><tr><th>ID</th><th>课程名称</th><th>学分</th><th>类型</th><th style="width:120px">操作</th></tr></thead>
        <tbody><tr v-for="item in filteredList" :key="item.id"><td class="num-col">{{ item.id }}</td><td><strong>{{ item.name }}</strong></td><td class="num-col">{{ item.credit }}</td><td><span :class="'badge '+(item.type==='必修'?'badge-required':'badge-elective')">{{ item.type }}</span></td><td class="actions-col"><button class="btn btn-sm btn-edit" @click="openEdit(item)">编辑</button><button class="btn btn-sm btn-delete" @click="confirmDelete(item)">删除</button></td></tr></tbody>
      </table>
      <div class="empty-state" v-else><p>{{ search||filterType?'未找到匹配的课程':'暂无课程数据' }}</p></div>
    </div>
    <div class="modal-overlay" v-if="showModal" @click.self="closeModal"><div class="modal-box"><h3>{{ isEdit?'编辑课程':'新增课程' }}</h3>
      <div class="form-group"><label>课程名称 <span class="required">*</span></label><input v-model="form.name" type="text" placeholder="课程名称，全局唯一" /></div>
      <div class="form-row"><div class="form-group"><label>学分</label><input v-model.number="form.credit" type="number" min="0" max="10" step="0.5" placeholder="例如：4" /></div><div class="form-group"><label>课程类型</label><select v-model="form.type"><option value="必修">必修</option><option value="选修">选修</option></select></div></div>
      <div class="modal-actions"><button class="btn btn-secondary" @click="closeModal" :disabled="saving">取消</button><button class="btn btn-primary" @click="handleSave" :disabled="saving">{{ saving?'保存中...':(isEdit?'保存修改':'确认新增') }}</button></div>
    </div></div>
    <div class="modal-overlay" v-if="showDelete" @click.self="showDelete=false"><div class="modal-box" style="max-width:400px"><h3>确认删除</h3><p style="color:var(--muted)">确定删除课程「{{ deleteTarget?.name }}」？已被课程任务引用的课程无法删除。</p>
      <div class="modal-actions"><button class="btn btn-secondary" @click="showDelete=false" :disabled="saving">取消</button><button class="btn btn-primary" style="background:var(--danger);border-color:var(--danger)" @click="handleDelete" :disabled="saving">{{ saving?'删除中...':'确认删除' }}</button></div>
    </div></div>
    <div class="toast toast-success" v-if="toastVisible&&toastType==='success'">{{ toastMessage }}</div><div class="toast toast-error" v-if="toastVisible&&toastType==='error'">{{ toastMessage }}</div>
  </div>
</template>
<script setup lang="ts">
import api, { type ApiResponse } from '~/composables/useApi'
interface Course { id: number; name: string; credit: number; type: string }
const list = ref<Course[]>([])
const search = ref(''); const filterType = ref('')
const showModal = ref(false); const showDelete = ref(false); const isEdit = ref(false); const saving = ref(false)
const deleteTarget = ref<Course|null>(null); const editId = ref<number|null>(null)
const form = reactive({ name: '', credit: 3, type: '必修' })
const toastVisible = ref(false); const toastType = ref<'success'|'error'>('success'); const toastMessage = ref('')
let toastTimer: ReturnType<typeof setTimeout>|null = null
function showToast(type:'success'|'error',msg:string){if(toastTimer)clearTimeout(toastTimer);toastType.value=type;toastMessage.value=msg;toastVisible.value=true;toastTimer=setTimeout(()=>{toastVisible.value=false},3000)}
const filteredList = computed(()=>{const q=search.value.toLowerCase();return list.value.filter(c=>{if(filterType.value&&c.type!==filterType.value)return false;return c.name.toLowerCase().includes(q)})})
async function refresh(){try{const res=await api.get<ApiResponse<Course[]>>('/api/courses');list.value=res.data.data||[]}catch(e:any){showToast('error',e.message)}}
function openAdd(){isEdit.value=false;editId.value=null;form.name='';form.credit=3;form.type='必修';showModal.value=true}
function openEdit(item:Course){isEdit.value=true;editId.value=item.id;form.name=item.name;form.credit=item.credit;form.type=item.type;showModal.value=true}
function closeModal(){showModal.value=false}
async function handleSave(){if(!form.name.trim()){showToast('error','课程名称不能为空');return}saving.value=true;try{if(isEdit.value&&editId.value){await api.put(`/api/courses/${editId.value}`,form);showToast('success','课程已更新')}else{await api.post('/api/courses',form);showToast('success','课程已新增')}closeModal();await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
function confirmDelete(item:Course){deleteTarget.value=item;showDelete.value=true}
async function handleDelete(){if(!deleteTarget.value)return;saving.value=true;try{await api.delete(`/api/courses/${deleteTarget.value.id}`);showToast('success','课程已删除');showDelete.value=false;await refresh()}catch(e:any){showToast('error',e.message)}finally{saving.value=false}}
onMounted(()=>refresh())
</script>
