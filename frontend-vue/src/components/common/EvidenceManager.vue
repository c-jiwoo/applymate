<script setup>
import { computed, ref } from 'vue'
import { fileTypes } from '@/constants/file'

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

const linkedFileIds = computed(() => new Set(props.files.map((file) => Number(file.fileId))))
const connectableFiles = computed(() =>
  props.availableFiles.filter((file) => !linkedFileIds.value.has(Number(file.fileId))),
)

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
}

const submitConnect = () => {
  if (!selectedFileId.value) return

  emit('connect', Number(selectedFileId.value))
  selectedFileId.value = ''
}

const formatSize = (size) => {
  const bytes = Number(size || 0)
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${Math.ceil(bytes / 1024)} KB`
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`
}
</script>

<template>
  <section class="evidence-panel">
    <div class="section-title">
      <h3>증빙자료</h3>
      <span>{{ files.length }}개</span>
    </div>

    <div class="evidence-actions">
      <form
        class="evidence-form"
        :class="{ 'file-only-form': !showFileType }"
        @submit.prevent="submitUpload"
      >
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
        <label>
          기존 파일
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

    <p v-if="!files.length" class="empty-message">연결된 증빙자료가 없습니다.</p>

    <div v-else class="file-list">
      <article v-for="file in files" :key="file.fileId" class="file-row">
        <div>
          <strong>{{ file.originalName }}</strong>
          <p>{{ file.fileType || 'ETC' }} / {{ formatSize(file.size) }}</p>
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
  </section>
</template>

<style scoped>
.evidence-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
  border-top: 1px solid #e5e7eb;
  padding-top: 18px;
}

.section-title,
.file-row,
.row-actions {
  display: flex;
  align-items: center;
}

.section-title {
  justify-content: space-between;
  gap: 12px;
}

.section-title h3 {
  margin: 0;
  font-size: 16px;
}

.section-title span,
.empty-message,
.file-row p {
  color: #6b7280;
}

.evidence-actions {
  display: grid;
  gap: 10px;
}

.evidence-form {
  display: grid;
  grid-template-columns: minmax(0, 150px) minmax(0, 1fr) auto;
  gap: 10px;
  align-items: end;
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
  font-weight: 700;
}

input,
select {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  color: #111827;
  font: inherit;
  padding: 9px 10px;
}

.file-list {
  display: grid;
  gap: 8px;
}

.file-row {
  justify-content: space-between;
  gap: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
}

.file-row p {
  margin: 5px 0 0;
}

.row-actions {
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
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

.secondary-button {
  background: #1f2937;
}

.danger-button {
  background: #dc2626;
}

@media (max-width: 760px) {
  .evidence-form,
  .connect-form {
    grid-template-columns: 1fr;
  }

  .file-row {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
