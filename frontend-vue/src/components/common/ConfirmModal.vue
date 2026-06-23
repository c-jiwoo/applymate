<script setup>
defineProps({
  open: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: '확인',
  },
  message: {
    type: String,
    default: '',
  },
  confirmText: {
    type: String,
    default: '확인',
  },
  cancelText: {
    type: String,
    default: '취소',
  },
  danger: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['confirm', 'cancel'])
</script>

<template>
  <div
    v-if="open"
    class="confirm-backdrop"
    role="presentation"
    @click.self="$emit('cancel')"
  >
    <section class="confirm-panel" role="dialog" aria-modal="true">
      <div :class="['confirm-icon', { danger }]" aria-hidden="true">!</div>
      <div>
        <p class="eyebrow">{{ title }}</p>
        <h2>{{ message }}</h2>
      </div>
      <div class="actions">
        <button type="button" class="secondary-button" @click="$emit('cancel')">
          {{ cancelText }}
        </button>
        <button
          type="button"
          :class="['confirm-button', { danger }]"
          @click="$emit('confirm')"
        >
          {{ confirmText }}
        </button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.confirm-backdrop {
  position: fixed;
  z-index: 45;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 38%);
  padding: 24px;
}

.confirm-panel {
  display: grid;
  width: min(440px, 100%);
  grid-template-columns: auto minmax(0, 1fr);
  gap: 16px;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgb(15 23 42 / 24%);
  padding: 22px;
}

.confirm-icon {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 50%;
  background: #dbeafe;
  color: #1d4ed8;
  font-size: 22px;
  font-weight: 900;
}

.confirm-icon.danger {
  background: #fee2e2;
  color: #b91c1c;
}

.eyebrow {
  margin: 0 0 6px;
  color: #2563eb;
  font-size: 13px;
  font-weight: 700;
}

h2 {
  margin: 0;
  font-size: 20px;
  line-height: 1.45;
}

.actions {
  display: flex;
  grid-column: 1 / -1;
  justify-content: flex-end;
  gap: 8px;
}

button {
  border: 0;
  border-radius: 6px;
  padding: 10px 14px;
  font-weight: 700;
  cursor: pointer;
}

.secondary-button {
  background: #e5e7eb;
  color: #374151;
}

.confirm-button {
  background: #2563eb;
  color: #fff;
}

.confirm-button.danger {
  background: #dc2626;
}
</style>
