<script setup>
import { computed, ref } from 'vue'
import { fileTypeLabelMap, fileTypes } from '@/constants/file'

const props = defineProps({
  files: {
    type: Array,
    default: () => [],
  },
  availableFiles: {
    type: Array,
    default: () => [],
  },
  defaultFileType: {
    type: String,
    default: 'ETC',
  },
  showFileType: {
    type: Boolean,
    default: true,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['upload', 'connect', 'remove', 'download'])

const uploadFile = ref(null)
const uploadFileType = ref(props.defaultFileType)
const selectedFileId = ref('')
const isFileModalOpen = ref(false)

const linkedFileIds = computed(
  () => new Set(props.files.map((file) => Number(file.fileId))),
)
const connectableFiles = computed(() =>
  props.availableFiles.filter((file) => {
    const isUnlinked = !linkedFileIds.value.has(Number(file.fileId))

    return isUnlinked
  }),
)

const openFileModal = () => {
  if (props.disabled) return
  isFileModalOpen.value = true
}

const closeFileModal = () => {
  isFileModalOpen.value = false
}

const handleFileChange = (event) => {
  uploadFile.value = event.target.files?.[0] || null
}

const submitUpload = () => {
  if (!uploadFile.value) return

  emit('upload', {
    file: uploadFile.value,
    fileType: uploadFileType.value,
  })
  uploadFile.value = null
  closeFileModal()
}

const submitConnect = () => {
  if (!selectedFileId.value) return

  emit('connect', Number(selectedFileId.value))
  selectedFileId.value = ''
  closeFileModal()
}

const formatSize = (size) => {
  const bytes = Number(size || 0)
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${Math.ceil(bytes / 1024)} KB`
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`
}

const getFileTypeLabel = (fileType) => fileTypeLabelMap[fileType] || '기타'
</script>

<template>
  <section class="evidence-panel">
    <div class="section-title">
      <div>
        <p>File</p>
        <h3>증빙자료</h3>
      </div>
      <div class="section-actions">
        <span>{{ files.length }}개 연결됨</span>
        <button type="button" :disabled="disabled" @click="openFileModal">
          파일 추가
        </button>
      </div>
    </div>

    <p v-if="!files.length" class="empty-message">
      연결된 증빙자료가 없습니다.
    </p>

    <div v-else class="file-list">
      <article v-for="file in files" :key="file.fileId" class="file-row">
        <div class="file-info">
          <strong>{{ file.originalName }}</strong>
          <p>{{ getFileTypeLabel(file.fileType) }} · {{ formatSize(file.size) }}</p>
        </div>
        <div class="row-actions">
          <button type="button" class="secondary-button" @click="$emit('download', file)">
            다운로드
          </button>
          <button type="button" class="danger-button" @click="$emit('remove', file.fileId)">
            해제
          </button>
        </div>
      </article>
    </div>

    <div
      v-if="isFileModalOpen"
      class="file-modal-backdrop"
      role="presentation"
      @click.self="closeFileModal"
    >
      <div class="file-modal" role="dialog" aria-modal="true" aria-labelledby="file-modal-title">
        <div class="modal-header">
          <div>
            <p>File</p>
            <h3 id="file-modal-title">증빙자료 추가</h3>
          </div>
          <button
            type="button"
            class="icon-button"
            aria-label="닫기"
            @click="closeFileModal"
          >
            x
          </button>
        </div>

        <form
          class="evidence-form upload-form"
          :class="{ 'file-only-form': !showFileType }"
          @submit.prevent="submitUpload"
        >
          <div class="form-title">
            <strong>새 파일 업로드</strong>
            <p>새 증빙자료를 업로드하고 바로 연결합니다.</p>
          </div>
          <label v-if="showFileType">
            파일 유형
            <select v-model="uploadFileType" :disabled="disabled">
              <option
                v-for="fileType in fileTypes"
                :key="fileType.value"
                :value="fileType.value"
              >
                {{ fileType.label }}
              </option>
            </select>
          </label>
          <label>
            새 파일
            <input type="file" :disabled="disabled" @change="handleFileChange" />
          </label>
          <button type="submit" :disabled="disabled || !uploadFile">업로드</button>
        </form>

        <form class="evidence-form connect-form" @submit.prevent="submitConnect">
          <div class="form-title">
            <strong>기존 파일 연결</strong>
            <p>이미 업로드된 파일을 선택해 연결합니다.</p>
          </div>
          <label>
            파일 선택
            <select v-model="selectedFileId" :disabled="disabled">
              <option value="">파일 선택</option>
              <option
                v-for="file in connectableFiles"
                :key="file.fileId"
                :value="file.fileId"
              >
                {{ file.originalName }}
              </option>
            </select>
          </label>
          <button type="submit" :disabled="disabled || !selectedFileId">연결</button>
        </form>
      </div>
    </div>
  </section>
</template>

<style scoped>
.evidence-panel {
  display: grid;
  gap: 16px;
  margin-top: 22px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fbfdff;
  padding: 18px;
}

.section-title,
.section-actions,
.file-row,
.row-actions,
.modal-header {
  display: flex;
  align-items: center;
}

.section-title,
.modal-header {
  justify-content: space-between;
  gap: 12px;
}

.section-title p,
.modal-header p {
  margin: 0 0 4px;
  color: #2563eb;
  font-size: 12px;
  font-weight: 800;
}

.section-title h3,
.modal-header h3 {
  margin: 0;
  font-size: 18px;
}

.section-actions {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
}

.section-actions span {
  border-radius: 999px;
  background: #eef2ff;
  color: #3730a3;
  font-size: 12px;
  font-weight: 800;
  padding: 5px 9px;
}

.empty-message,
.file-row p,
.form-title p {
  color: #6b7280;
}

.file-list {
  display: grid;
  gap: 8px;
}

.file-row {
  justify-content: space-between;
  gap: 12px;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #fff;
  padding: 12px;
}

.file-info {
  min-width: 0;
}

.file-info strong {
  display: block;
  overflow: hidden;
  color: #111827;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-row p {
  margin: 5px 0 0;
}

.row-actions {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.file-modal-backdrop {
  position: fixed;
  z-index: 30;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 55%);
  padding: 24px;
}

.file-modal {
  display: grid;
  gap: 14px;
  width: min(720px, 100%);
  max-height: min(92vh, 820px);
  overflow: auto;
  border-radius: 8px;
  background: #fff;
  padding: 22px;
}

.evidence-form {
  display: grid;
  grid-template-columns: minmax(0, 150px) minmax(0, 1fr) auto;
  gap: 10px;
  align-items: end;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #f9fafb;
  padding: 14px;
}

.form-title {
  grid-column: 1 / -1;
}

.form-title strong {
  display: block;
  margin-bottom: 4px;
}

.form-title p {
  margin: 0;
  font-size: 13px;
  line-height: 1.5;
}

.file-only-form {
  grid-template-columns: minmax(0, 1fr) auto;
}

.connect-form {
  grid-template-columns: minmax(0, 1fr) auto;
}

label {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 6px;
  color: #374151;
  font-size: 13px;
  font-weight: 800;
}

input,
select {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: #fff;
  color: #111827;
  font: inherit;
  padding: 9px 10px;
}

button {
  border: 0;
  border-radius: 6px;
  background: #2563eb;
  color: #fff;
  padding: 9px 12px;
  font-weight: 700;
  cursor: pointer;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.icon-button {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border: 1px solid #d1d5db;
  background: #fff;
  color: #111827;
  padding: 0;
}

.secondary-button {
  background: #1f2937;
}

.danger-button {
  background: #dc2626;
}

@media (max-width: 760px) {
  .section-title,
  .file-row {
    align-items: stretch;
    flex-direction: column;
  }

  .section-actions,
  .row-actions {
    justify-content: flex-start;
  }

  .evidence-form,
  .connect-form {
    grid-template-columns: 1fr;
  }
}
</style>
