<template>
  <div class="toast-container">
    <div
      v-for="t in toasts"
      :key="t.id"
      :class="['toast', `toast-${t.type}`]"
    >
      {{ t.message }}
    </div>
  </div>
</template>

<script setup lang="ts">
const { toasts } = useToast()
</script>
