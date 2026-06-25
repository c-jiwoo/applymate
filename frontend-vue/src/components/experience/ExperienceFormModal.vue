<script setup>
import { experienceTypes } from '@/constants/experience'

defineProps({
  open: {
    type: Boolean,
    default: false,
  },
  isEditing: {
    type: Boolean,
    default: false,
  },
  form: {
    type: Object,
    required: true,
  },
  tags: {
    type: Array,
    default: () => [],
  },
  isSaving: {
    type: Boolean,
    default: false,
  },
  embedded: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['close', 'submit'])
</script>

<template>
  <form
    v-if="open && embedded"
    class="modal-panel embedded-panel"
    @submit.prevent="$emit('submit')"
  >
    <div class="modal-header">
      <div>
        <p class="eyebrow">Experience Form</p>
        <h2>{{ isEditing ? '경험 수정' : '경험 등록' }}</h2>
      </div>
    </div>

    <div class="form-grid">
      <label>
        제목
        <input
          v-model.trim="form.title"
          type="text"
          required
          placeholder="SSAFY 관통 프로젝트"
        />
      </label>

      <label>
        기관/회사
        <input
          v-model.trim="form.organization"
          type="text"
          required
          placeholder="SSAFY"
        />
      </label>

      <label>
        경험 유형
        <select v-model="form.experienceType" required>
          <option
            v-for="option in experienceTypes"
            :key="option.value"
            :value="option.value"
          >
            {{ option.label }}
          </option>
        </select>
      </label>

      <label>
        역할
        <input
          v-model.trim="form.role"
          type="text"
          placeholder="Backend Developer"
        />
      </label>

      <label>
        시작일
        <input v-model="form.startDate" type="date" required />
      </label>

      <label>
        종료일
        <input
          v-model="form.endDate"
          type="date"
          :disabled="form.ongoing"
        />
      </label>

      <label class="check-field">
        <input v-model="form.ongoing" type="checkbox" />
        진행 중
      </label>

      <label class="full-field">
        설명
        <textarea
          v-model.trim="form.description"
          rows="4"
          placeholder="경험의 배경, 맡은 일, 사용한 방법을 작성하세요."
        />
      </label>

      <label class="full-field">
        성과
        <textarea
          v-model.trim="form.achievement"
          rows="3"
          placeholder="정량/정성 성과와 배운 점을 작성하세요."
        />
      </label>

      <label class="full-field">
        기술 스택
        <input
          v-model.trim="form.techStack"
          type="text"
          placeholder="Java, Spring Boot, Vue"
        />
      </label>
    </div>

    <fieldset class="tag-picker">
      <legend>연결 태그</legend>

      <p v-if="!tags.length" class="empty-message">
        먼저 태그를 등록해 주세요.
      </p>

      <label
        v-for="tag in tags"
        :key="tag.tagId"
        class="tag-option"
      >
        <input
          v-model="form.tagIds"
          type="checkbox"
          :value="tag.tagId"
        />
        {{ tag.tagName }}
      </label>
    </fieldset>

    <div class="actions">
      <button
        type="button"
        class="secondary-button"
        @click="$emit('close')"
      >
        취소
      </button>
      <button type="submit" :disabled="isSaving">
        {{ isSaving ? '저장 중...' : '저장' }}
      </button>
    </div>
  </form>

  <div
    v-else-if="open"
    class="modal-backdrop"
    role="presentation"
    @click.self="$emit('close')"
  >
    <form class="modal-panel" @submit.prevent="$emit('submit')">
      <div class="modal-header">
        <div>
          <p class="eyebrow">Experience Form</p>
          <h2>{{ isEditing ? '경험 수정' : '경험 등록' }}</h2>
        </div>
        <button
          class="icon-button"
          type="button"
          aria-label="닫기"
          @click="$emit('close')"
        >
          ×
        </button>
      </div>

      <div class="form-grid">
        <label>
          제목
          <input
            v-model.trim="form.title"
            type="text"
            required
            placeholder="SSAFY 관통 프로젝트"
          />
        </label>

        <label>
          기관/회사
          <input
            v-model.trim="form.organization"
            type="text"
            required
            placeholder="SSAFY"
          />
        </label>

        <label>
          경험 유형
          <select v-model="form.experienceType" required>
            <option
              v-for="option in experienceTypes"
              :key="option.value"
              :value="option.value"
            >
              {{ option.label }}
            </option>
          </select>
        </label>

        <label>
          역할
          <input
            v-model.trim="form.role"
            type="text"
            placeholder="Backend Developer"
          />
        </label>

        <label>
          시작일
          <input v-model="form.startDate" type="date" required />
        </label>

        <label>
          종료일
          <input
            v-model="form.endDate"
            type="date"
            :disabled="form.ongoing"
          />
        </label>

        <label class="check-field">
          <input v-model="form.ongoing" type="checkbox" />
          진행 중
        </label>

        <label class="full-field">
          설명
          <textarea
            v-model.trim="form.description"
            rows="4"
            placeholder="경험의 배경, 맡은 일, 사용한 방법을 작성하세요."
          />
        </label>

        <label class="full-field">
          성과
          <textarea
            v-model.trim="form.achievement"
            rows="3"
            placeholder="정량/정성 성과나 배운 점을 작성하세요."
          />
        </label>

        <label class="full-field">
          기술 스택
          <input
            v-model.trim="form.techStack"
            type="text"
            placeholder="Java, Spring Boot, Vue"
          />
        </label>
      </div>

      <fieldset class="tag-picker">
        <legend>연결 태그</legend>

        <p v-if="!tags.length" class="empty-message">
          먼저 태그를 등록해 주세요.
        </p>

        <label
          v-for="tag in tags"
          :key="tag.tagId"
          class="tag-option"
        >
          <input
            v-model="form.tagIds"
            type="checkbox"
            :value="tag.tagId"
          />
          {{ tag.tagName }}
        </label>
      </fieldset>

      <div class="actions">
        <button
          type="button"
          class="secondary-button"
          @click="$emit('close')"
        >
          취소
        </button>
        <button type="submit" :disabled="isSaving">
          {{ isSaving ? '저장 중...' : '저장' }}
        </button>
      </div>
    </form>
  </div>
</template>

<style scoped>
.modal-backdrop {
  position: fixed;
  z-index: 20;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 55%);
  padding: 24px;
}

.modal-panel {
  width: min(860px, 100%);
  max-height: min(92vh, 920px);
  overflow: auto;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  padding: 24px;
}

.embedded-panel {
  width: 100%;
  max-height: none;
  box-sizing: border-box;
  overflow: visible;
  border: 0;
  border-radius: 0;
  padding: 58px 22px 22px;
}

.modal-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.modal-header h2 {
  margin: 0;
}

.eyebrow {
  margin: 0 0 6px;
  color: var(--color-primary);
  font-size: 13px;
  font-weight: 700;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

label {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 8px;
  font-weight: 700;
}

.full-field,
.check-field {
  grid-column: 1 / -1;
}

.check-field,
.tag-option {
  flex-direction: row;
  align-items: center;
  font-weight: 700;
}

input,
select,
textarea {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  padding: 11px 12px;
  color: #111827;
  font: inherit;
}

input[type='checkbox'] {
  display: grid;
  width: 18px;
  height: 18px;
  place-content: center;
  flex: 0 0 auto;
  appearance: none;
  border-color: var(--color-primary-border);
  border-radius: 5px;
  background: #fff;
  padding: 0;
  cursor: pointer;
}

input[type='checkbox']::before {
  width: 10px;
  height: 10px;
  border-radius: 3px;
  background: var(--color-primary);
  content: '';
  transform: scale(0);
  transition: transform 120ms ease;
}

input[type='checkbox']:checked {
  border-color: var(--color-primary);
  background: var(--color-primary-soft);
}

input[type='checkbox']:checked::before {
  transform: scale(1);
}

textarea {
  resize: vertical;
}

input:focus,
select:focus,
textarea:focus {
  outline: 2px solid var(--color-primary-border);
  border-color: var(--color-primary);
}

.tag-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 18px 0 0;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 14px;
}

.tag-picker legend {
  padding: 0 6px;
  font-weight: 800;
}

.tag-option {
  width: auto;
  border: 1px solid #d1d5db;
  border-radius: 999px;
  padding: 8px 10px;
}

.empty-message {
  color: #6b7280;
}

.actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

button {
  border: 0;
  border-radius: 6px;
  background: var(--color-primary);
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

.icon-button {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  padding: 0;
  font-size: 24px;
  line-height: 1;
}

@media (max-width: 980px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .actions {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
