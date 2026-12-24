<script setup>
import { toasts, dismissToast } from '../stores/toast'
</script>

<template>
  <div class="toast-host" aria-live="polite">
    <TransitionGroup name="toast">
      <button
        v-for="toast in toasts"
        :key="toast.id"
        type="button"
        class="toast-item"
        :class="`toast-${toast.type}`"
        @click="dismissToast(toast.id)"
      >
        <span class="toast-mark">{{ toast.type === 'error' ? '!' : '✓' }}</span>
        <span>{{ toast.message }}</span>
      </button>
    </TransitionGroup>
  </div>
</template>
