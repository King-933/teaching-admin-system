<template>
  <div>
    <PageHeader title="设计系统预览">
      <template #actions>
        <span style="font-size:12px;color:var(--muted);">仅开发环境可访问</span>
      </template>
    </PageHeader>

    <!-- 🎨 Colors -->
    <div class="section-title">色彩令牌 (Design Tokens)</div>
    <div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:12px;margin-bottom:24px;">
      <div v-for="c in colorSwatches" :key="c.name" class="card" style="padding:16px;text-align:center;">
        <div :style="{width:'48px',height:'48px',borderRadius:'10px',background:c.value,margin:'0 auto 8px',border:'1px solid var(--border)'}" />
        <div style="font-size:13px;font-weight:600;">{{ c.name }}</div>
        <div style="font-size:11px;color:var(--muted);font-family:var(--font-mono);">{{ c.desc }}</div>
      </div>
    </div>

    <!-- 📝 Typography -->
    <div class="section-title">字体系统</div>
    <div class="card">
      <table class="data-table">
        <thead>
          <tr><th>类型</th><th>预览</th><th>font-family</th></tr>
        </thead>
        <tbody>
          <tr>
            <td>Display</td>
            <td style="font-family:var(--font-display);font-size:20px;font-weight:700;">教务管理系统</td>
            <td style="font-family:var(--font-mono);font-size:12px;">SF Pro Display / PingFang SC</td>
          </tr>
          <tr>
            <td>Body</td>
            <td style="font-family:var(--font-body);font-size:15px;">系统正文文本排版示例</td>
            <td style="font-family:var(--font-mono);font-size:12px;">SF Pro Text / PingFang SC</td>
          </tr>
          <tr>
            <td>Mono</td>
            <td style="font-family:var(--font-mono);font-size:14px;">Monospaced 0123456789</td>
            <td style="font-family:var(--font-mono);font-size:12px;">SF Mono / JetBrains Mono</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 🔘 Buttons -->
    <div class="section-title">按钮 (Button)</div>
    <div class="card">
      <div style="display:flex;gap:12px;flex-wrap:wrap;align-items:center;">
        <button class="btn btn-primary">btn-primary</button>
        <button class="btn btn-secondary">btn-secondary</button>
        <button class="btn btn-edit">btn-edit</button>
        <button class="btn btn-delete">btn-delete</button>
        <button class="btn btn-primary btn-sm">btn-sm</button>
        <button class="btn btn-secondary btn-sm">btn-sm</button>
      </div>
    </div>

    <!-- 🏷️ Badges -->
    <div class="section-title">徽章 (Badge)</div>
    <div class="card">
      <div style="display:flex;gap:12px;flex-wrap:wrap;">
        <AppBadge variant="required">必修</AppBadge>
        <AppBadge variant="elective">选修</AppBadge>
        <AppBadge variant="male">男</AppBadge>
        <AppBadge variant="female">女</AppBadge>
      </div>
    </div>

    <!-- 📊 Stats Cards -->
    <div class="section-title">统计卡片</div>
    <div class="stats-row" style="margin-bottom:0;">
      <div class="stat-card">
        <div class="stat-num">128</div>
        <div class="stat-label">示例数据</div>
      </div>
      <div class="stat-card">
        <div class="stat-num">45</div>
        <div class="stat-label">示例数据</div>
      </div>
    </div>

    <!-- 📋 Table -->
    <div class="section-title" style="margin-top:24px;">数据表格</div>
    <div class="card">
      <table class="data-table">
        <thead>
          <tr><th>ID</th><th>名称</th><th>状态</th><th class="actions-col">操作</th></tr>
        </thead>
        <tbody>
          <tr>
            <td class="num-col">1</td><td>示例数据 A</td><td><AppBadge variant="required">启用</AppBadge></td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm">编辑</button>
              <button class="btn btn-delete btn-sm">删除</button>
            </td>
          </tr>
          <tr>
            <td class="num-col">2</td><td>示例数据 B</td><td><AppBadge variant="elective">禁用</AppBadge></td>
            <td class="actions-col">
              <button class="btn btn-edit btn-sm">编辑</button>
              <button class="btn btn-delete btn-sm">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 🖼️ Search Bar -->
    <div class="section-title">搜索栏</div>
    <div class="card">
      <div class="search-bar">
        <input type="text" placeholder="搜索..." />
        <select><option>全部</option><option>选项1</option></select>
      </div>
    </div>

    <!-- 📑 Form Elements -->
    <div class="section-title">表单元素</div>
    <div class="card" style="max-width:480px;">
      <div class="form-group">
        <label>文本输入 <span class="required">*</span></label>
        <input type="text" placeholder="请输入内容" />
      </div>
      <div class="form-group">
        <label>下拉选择</label>
        <select><option>选项一</option><option>选项二</option></select>
      </div>
      <div class="form-row">
        <div class="form-group">
          <label>左侧字段</label>
          <input type="text" />
        </div>
        <div class="form-group">
          <label>右侧字段</label>
          <input type="text" />
        </div>
      </div>
    </div>

    <!-- 📐 Tabs -->
    <div class="section-title">标签页</div>
    <div class="tab-bar">
      <button class="active">标签一</button>
      <button>标签二</button>
    </div>

    <!-- 📏 Spacing -->
    <div class="section-title" style="margin-top:24px;">间距量表</div>
    <div class="card">
      <div style="display:flex;gap:24px;flex-wrap:wrap;">
        <div style="text-align:center;">
          <div style="width:var(--gap);height:var(--gap);background:var(--accent-soft);border-radius:4px;margin:0 auto 4px;" />
          <span style="font-size:12px;color:var(--muted);">gap 16px</span>
        </div>
        <div style="text-align:center;">
          <div style="width:var(--gap-lg);height:var(--gap-lg);background:var(--accent-soft);border-radius:4px;margin:0 auto 4px;" />
          <span style="font-size:12px;color:var(--muted);">gap-lg 24px</span>
        </div>
        <div style="text-align:center;">
          <div style="width:var(--radius);height:var(--radius);background:var(--accent-soft);border-radius:50%;margin:0 auto 4px;" />
          <span style="font-size:12px;color:var(--muted);">radius 12px</span>
        </div>
        <div style="text-align:center;">
          <div style="width:var(--radius-sm);height:var(--radius-sm);background:var(--accent-soft);border-radius:50%;margin:0 auto 4px;" />
          <span style="font-size:12px;color:var(--muted);">radius-sm 8px</span>
        </div>
      </div>
    </div>

    <!-- 🧩 Module Cards -->
    <div class="section-title">模块卡片</div>
    <div class="module-grid" style="margin-bottom:24px;">
      <a class="module-card" style="cursor:default;">
        <div class="module-icon"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="3" y1="9" x2="21" y2="9"/></svg></div>
        <h3>示例模块</h3>
        <p>模块描述文本，展示卡片样式</p>
      </a>
    </div>

    <!-- 🗺️ Schedule Grid -->
    <div class="section-title">课表网格</div>
    <div class="schedule-grid">
      <div class="sg-header"></div>
      <div v-for="d in ['周一','周二','周三','周四','周五','周六','周日']" :key="d" class="sg-header">{{ d }}</div>
      <template v-for="p in 4" :key="p">
        <div class="sg-period">第{{ p }}节</div>
        <div v-for="d in 7" :key="d" :class="['sg-cell', p === 2 && d === 2 ? 'has-course' : '']">
          <template v-if="p === 2 && d === 2">
            <div class="course-name">数据结构</div>
            <div class="course-info">张伟 · 理A301</div>
          </template>
        </div>
      </template>
    </div>

    <!-- 📦 Modal (trigger) -->
    <div class="section-title" style="margin-top:24px;">对话框</div>
    <div class="card">
      <button class="btn btn-secondary" @click="showModal = true">打开对话框</button>
    </div>
    <AppModal v-model="showModal" title="示例对话框">
      <template #default>
        <div class="form-group">
          <label>字段名 <span class="required">*</span></label>
          <input type="text" placeholder="请输入" />
        </div>
      </template>
      <template #actions>
        <button class="btn btn-secondary" @click="showModal = false">取消</button>
        <button class="btn btn-primary" @click="showModal = false">确认</button>
      </template>
    </AppModal>

    <!-- 🍞 Toast trigger -->
    <div class="section-title">Toast 通知</div>
    <div class="card">
      <div style="display:flex;gap:12px;">
        <button class="btn btn-primary btn-sm" @click="toast.success('操作成功提示')">成功提示</button>
        <button class="btn btn-delete btn-sm" @click="toast.error('操作失败提示')">失败提示</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const toast = useToast()
const showModal = ref(false)

const colorSwatches = [
  { name: 'bg', value: 'oklch(97.2% 0.006 82)', desc: '页面背景' },
  { name: 'surface', value: 'oklch(100% 0 0)', desc: '卡片表面' },
  { name: 'fg', value: 'oklch(20% 0.018 68)', desc: '正文文字' },
  { name: 'muted', value: 'oklch(44% 0.024 62)', desc: '次要文字' },
  { name: 'border', value: 'oklch(87% 0.014 78)', desc: '边框线' },
  { name: 'accent', value: 'oklch(52% 0.15 44)', desc: '主强调色' },
  { name: 'success', value: 'oklch(54% 0.13 150)', desc: '成功绿' },
  { name: 'danger', value: 'oklch(48% 0.18 18)', desc: '危险红' },
]
</script>
