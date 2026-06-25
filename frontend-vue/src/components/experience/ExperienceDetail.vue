<script setup>
import { formatPeriod, getTypeLabel } from '@/constants/experience'

defineProps({
  experience: {
    type: Object,
    default: null,
  },
  isDeleting: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['edit', 'delete'])
</script>

<template>
  <aside class="detail-panel">
    <template v-if="experience">
      <div class="detail-header">
        <div>
          <span class="type-badge">
            {{ getTypeLabel(experience.experienceType) }}
          </span>
          <h2>{{ experience.title }}</h2>
          <p>{{ experience.organization }}</p>
        </div>
        <div class="detail-actions">
          <button
            type="button"
            class="detail-edit-button"
            aria-label="경험 수정"
            title="경험 수정"
            @click="$emit('edit', experience)"
          >
            ✎
          </button>
          <button
            class="detail-delete-button"
            type="button"
            :disabled="isDeleting"
            aria-label="경험 삭제"
            title="경험 삭제"
            @click="$emit('delete', experience.experienceId)"
          >
            {{ isDeleting ? '...' : '×' }}
          </button>
        </div>
      </div>

      <dl class="detail-list">
        <div>
          <dt>기간</dt>
          <dd>{{ formatPeriod(experience) }}</dd>
        </div>
        <div>
          <dt>역할</dt>
          <dd>{{ experience.role || '-' }}</dd>
        </div>
        <div>
          <dt>기술 스택</dt>
          <dd>{{ experience.techStack || '-' }}</dd>
        </div>
      </dl>

      <section class="detail-section">
        <h3>설명</h3>
        <p>{{ experience.description || '작성된 설명이 없습니다.' }}</p>
      </section>

      <section class="detail-section">
        <h3>성과</h3>
        <p>{{ experience.achievement || '작성된 성과가 없습니다.' }}</p>
      </section>

      <section class="detail-section">
        <h3>태그</h3>
        <div v-if="experience.tags?.length" class="tag-row">
          <span
            v-for="tag in experience.tags"
            :key="tag.tagId"
            class="tag-chip"
          >
            {{ tag.tagName }}
          </span>
        </div>
        <p v-else class="empty-message">연결된 태그가 없습니다.</p>
      </section>

      <slot />
    </template>

    <div v-else class="empty-detail">
      <h2>경험을 선택해 주세요</h2>
      <p>카드를 클릭하면 상세 정보가 이곳에 표시됩니다.</p>
    </div>
  </aside>
</template>

<style scoped>
.detail-panel,
.detail-section {
  display: flex;
  flex-direction: column;
}

.detail-panel {
  gap: 18px;
  position: sticky;
  top: 20px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  padding: 22px;
}

.detail-header,
.detail-actions {
  display: flex;
  align-items: center;
}

.detail-header {
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
}

.detail-header h2 {
  margin: 0;
  font-size: 20px;
}

.detail-header p,
.empty-message,
.detail-list dt {
  color: #6b7280;
}

.detail-actions {
  flex: 0 0 auto;
  gap: 8px;
}

.detail-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin: 0;
}

.detail-list div {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
}

.detail-list dt {
  margin-bottom: 4px;
  font-size: 13px;
}

.detail-list dd {
  margin: 0;
  font-weight: 700;
}

.detail-section {
  gap: 8px;
}

.detail-section h3 {
  margin: 0;
  font-size: 16px;
}

.detail-section p {
  margin: 0;
  color: #374151;
  line-height: 1.6;
  white-space: pre-wrap;
}

.type-badge,
.tag-chip {
  border-radius: 999px;
  background: #e0f2fe;
  color: #0369a1;
  font-size: 13px;
  font-weight: 700;
  padding: 4px 8px;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.empty-detail {
  display: grid;
  min-height: 240px;
  place-content: center;
  text-align: center;
}

.empty-detail h2 {
  margin-bottom: 8px;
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

.detail-edit-button,
.detail-delete-button {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border: 1px solid #bfdbfe;
  border-radius: 50%;
  background: #eff6ff;
  color: #1d4ed8;
  font-size: 18px;
  line-height: 1;
  padding: 0;
}

.detail-edit-button:hover {
  background: #dbeafe;
}

.detail-delete-button {
  border-color: #fecaca;
  background: #fef2f2;
  color: #dc2626;
  font-size: 24px;
}

.detail-delete-button:hover {
  background: #fee2e2;
}

@media (max-width: 980px) {
  .detail-list {
    grid-template-columns: 1fr;
  }

  .detail-panel {
    position: static;
  }

  .detail-header {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
