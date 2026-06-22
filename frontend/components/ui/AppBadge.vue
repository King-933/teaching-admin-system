<template>
  <span :class="['badge', badgeClass]">
    <slot />
  </span>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  variant?: 'required' | 'elective' | 'male' | 'female'
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'required',
})

const badgeClass = computed(() => {
  const map: Record<string, string> = {
    required: 'badge-required',
    elective: 'badge-elective',
    male: 'badge-male',
    female: 'badge-female',
  }
  return map[props.variant] || 'badge-required'
})
</script>
