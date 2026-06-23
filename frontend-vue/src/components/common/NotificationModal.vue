<script setup>
defineProps({
  open: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: '알림',
  },
  message: {
    type: String,
    default: '',
  },
})

defineEmits(['close'])
</script>

<template>
  <div
    v-if="open"
    class="notification-backdrop"
    role="presentation"
    @click.self="$emit('close')"
  >
    <section class="notification-panel" role="dialog" aria-modal="true">
      <div class="notification-icon" aria-hidden="true">✓</div>
      <div>
        <p class="eyebrow">{{ title }}</p>
        <h2>{{ message }}</h2>
      </div>
      <button type="button" @click="$emit('close')">확인</button>
    </section>
  </div>
</template>

<style scoped>
.notification-backdrop {
  position: fixed;
  z-index: 40;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 35%);
  padding: 24px;
}

.notification-panel {
  display: grid;
  width: min(420px, 100%);
  grid-template-columns: auto minmax(0, 1fr);
  gap: 16px;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgb(15 23 42 / 24%);
  padding: 22px;
}

.notification-icon {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 50%;
  background: #dcfce7;
  color: #166534;
  font-size: 22px;
  font-weight: 900;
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

button {
  grid-column: 1 / -1;
  justify-self: end;
  border: 0;
  border-radius: 6px;
  background: #2563eb;
  color: #fff;
  padding: 10px 14px;
  font-weight: 700;
  cursor: pointer;
}
</style>
