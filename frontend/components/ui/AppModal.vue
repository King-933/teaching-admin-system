<template>
  <Teleport to="body">
    <div v-if="modelValue" class="modal-overlay" @click.self="$emit('update:modelValue', false)">
      <div class="modal-box" :style="{ maxWidth }">
        <h3 v-if="title">{{ title }}</h3>
        <slot />
        <div v-if="$slots.actions" class="modal-actions">
          <slot name="actions" />
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
interface Props {
  modelValue: boolean
  title?: string
  maxWidth?: string
}

withDefaults(defineProps<Props>(), {
  maxWidth: '520px',
})

defineEmits<{
  'update:modelValue': [value: boolean]
}>()
</script>
