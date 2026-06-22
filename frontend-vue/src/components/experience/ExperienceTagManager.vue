<script setup>
defineProps({
  tags: {
    type: Array,
    default: () => [],
  },
  form: {
    type: Object,
    required: true,
  },
  editingTagId: {
    type: [Number, String],
    default: null,
  },
  isSaving: {
    type: Boolean,
    default: false,
  },
  isDeleting: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['submit', 'edit', 'delete', 'cancel'])
</script>

<template>
  <section class="tag-panel">
    <div class="section-title">
      <h2>태그 관리</h2>
      <p>경험을 분류할 태그를 등록하고 수정합니다.</p>
    </div>

    <form class="tag-form" @submit.prevent="$emit('submit')">
      <input
        v-model.trim="form.tagName"
        type="text"
        required
        placeholder="예: 백엔드, 협업, 문제 해결"
      />
      <button type="submit" :disabled="isSaving">
        {{
          isSaving
            ? '저장 중...'
            : editingTagId
              ? '태그 수정'
              : '태그 등록'
        }}
      </button>
      <button
        v-if="editingTagId"
        class="secondary-button"
        type="button"
        @click="$emit('cancel')"
      >
        취소
      </button>
    </form>

    <div class="tag-list">
      <span v-if="!tags.length" class="empty-message">
        등록된 태그가 없습니다.
      </span>
      <div v-for="tag in tags" :key="tag.tagId" class="tag-item">
        <span class="tag-name">{{ tag.tagName }}</span>
        <div class="tag-actions">
          <button type="button" @click="$emit('edit', tag)">수정</button>
          <button
            type="button"
            class="text-danger-button"
            :disabled="isDeleting"
            @click="$emit('delete', tag.tagId)"
          >
            삭제
          </button>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.tag-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  padding: 22px;
}

.section-title {
  margin-bottom: 6px;
}

.section-title h2 {
  margin: 0;
  font-size: 20px;
}

.section-title p,
.empty-message {
  color: #6b7280;
}

.tag-form,
.tag-item,
.tag-actions {
  display: flex;
  align-items: center;
}

.tag-form {
  gap: 8px;
}

.tag-form input {
  flex: 1;
}

input {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  padding: 11px 12px;
  color: #111827;
  font: inherit;
}

input:focus {
  outline: 2px solid #bfdbfe;
  border-color: #2563eb;
}

.tag-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 10px;
}

.tag-item {
  justify-content: space-between;
  gap: 8px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #f9fafb;
  color: #1f2937;
  padding: 10px 12px;
}

.tag-name {
  min-width: 0;
  overflow: hidden;
  font-weight: 800;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tag-actions {
  flex: 0 0 auto;
  gap: 8px;
}

button {
  border: 0;
  border-radius: 6px;
  background: #2563eb;
  color: #fff;
  padding: 10px 14px;
  font-weight: 700;
  cursor: pointer;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.secondary-button {
  background: #1f2937;
}

.tag-actions button {
  background: transparent;
  color: #0369a1;
  padding: 0;
}

.text-danger-button {
  background: transparent;
  color: #dc2626;
  padding: 0;
}

@media (max-width: 980px) {
  .tag-form {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
