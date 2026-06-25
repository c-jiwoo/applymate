<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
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

const emit = defineEmits(['upload', 'connect', 'remove', 'download', 'preview'])

const uploadFile = ref(null)
const uploadFileType = ref(props.defaultFileType)
const selectedFileId = ref('')
const isFileModalOpen = ref(false)
const isFileTypeMenuOpen = ref(false)
const isConnectFileMenuOpen = ref(false)
const fileTypeMenuRef = ref(null)
const connectFileMenuRef = ref(null)
const getFileTypeLabel = (fileType) => fileTypeLabelMap[fileType] || '기타'

const linkedFileIds = computed(
  () => new Set(props.files.map((file) => Number(file.fileId))),
)
const connectableFiles = computed(() =>
  props.availableFiles.filter((file) => {
    const isUnlinked = !linkedFileIds.value.has(Number(file.fileId))

    return isUnlinked
  }),
)
const selectedUploadFileTypeLabel = computed(() =>
  getFileTypeLabel(uploadFileType.value),
)
const selectedConnectFileLabel = computed(() => {
  const selectedFile = connectableFiles.value.find(
    (file) => Number(file.fileId) === Number(selectedFileId.value),
  )

  return selectedFile?.originalName || '파일 선택'
})

const openFileModal = () => {
  if (props.disabled) return
  isFileModalOpen.value = true
}

const closeFileModal = () => {
  isFileModalOpen.value = false
  isFileTypeMenuOpen.value = false
  isConnectFileMenuOpen.value = false
}

const toggleFileTypeMenu = () => {
  if (props.disabled) return
  isFileTypeMenuOpen.value = !isFileTypeMenuOpen.value
  isConnectFileMenuOpen.value = false
}

const selectUploadFileType = (fileType) => {
  uploadFileType.value = fileType
  isFileTypeMenuOpen.value = false
}

const toggleConnectFileMenu = () => {
  if (props.disabled || !connectableFiles.value.length) return
  isConnectFileMenuOpen.value = !isConnectFileMenuOpen.value
  isFileTypeMenuOpen.value = false
}

const selectConnectFile = (fileId) => {
  selectedFileId.value = fileId
  isConnectFileMenuOpen.value = false
}

const closeMenus = () => {
  isFileTypeMenuOpen.value = false
  isConnectFileMenuOpen.value = false
}

const handleDocumentClick = (event) => {
  if (!isFileTypeMenuOpen.value && !isConnectFileMenuOpen.value) return

  const target = event.target
  const isInsideFileTypeMenu = fileTypeMenuRef.value?.contains(target)
  const isInsideConnectFileMenu = connectFileMenuRef.value?.contains(target)

  if (!isInsideFileTypeMenu && !isInsideConnectFileMenu) {
    closeMenus()
  }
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
  isConnectFileMenuOpen.value = false
  closeFileModal()
}

const formatSize = (size) => {
  const bytes = Number(size || 0)
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${Math.ceil(bytes / 1024)} KB`
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`
}

onMounted(() => {
  document.addEventListener('click', handleDocumentClick)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleDocumentClick)
})
</script>

<template>
  <section class="evidence-panel">
    <div class="section-title">
      <div>
        <h3>증빙자료</h3>
      </div>
      <div class="section-actions">
        <span>{{ files.length }}개</span>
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
        <span class="file-icon" aria-hidden="true"></span>
        <div class="file-info">
          <strong :title="file.originalName">{{ file.originalName }}</strong>
          <div class="file-meta">
            <span>{{ getFileTypeLabel(file.fileType) }}</span>
            <span>{{ formatSize(file.size) }}</span>
          </div>
        </div>
        <div class="row-actions">
          <button type="button" class="secondary-button" @click="$emit('preview', file)">
            보기
          </button>
          <button type="button" class="secondary-button" @click="$emit('download', file)">
            <span aria-hidden="true">↓</span>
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
            ×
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
          <div v-if="showFileType" class="form-field">
            <span>파일 유형</span>
            <div ref="fileTypeMenuRef" class="custom-menu-wrap">
              <button
                type="button"
                class="custom-menu-trigger"
                :disabled="disabled"
                :aria-expanded="isFileTypeMenuOpen"
                aria-haspopup="listbox"
                @click="toggleFileTypeMenu"
              >
                {{ selectedUploadFileTypeLabel }}
              </button>
              <div v-if="isFileTypeMenuOpen" class="custom-menu" role="listbox">
                <button
                  v-for="fileType in fileTypes"
                  :key="fileType.value"
                  type="button"
                  role="option"
                  :aria-selected="uploadFileType === fileType.value"
                  :class="{ active: uploadFileType === fileType.value }"
                  @click="selectUploadFileType(fileType.value)"
                >
                  {{ fileType.label }}
                </button>
              </div>
            </div>
          </div>
          <label>
            새 파일
            <span class="file-picker">
              <input type="file" :disabled="disabled" @change="handleFileChange" />
              <span class="file-picker-button">파일 선택</span>
              <span class="file-picker-name">
                {{ uploadFile?.name || '선택된 파일 없음' }}
              </span>
            </span>
          </label>
          <button type="submit" :disabled="disabled || !uploadFile">업로드</button>
        </form>

        <form class="evidence-form connect-form" @submit.prevent="submitConnect">
          <div class="form-title">
            <strong>기존 파일 연결</strong>
            <p>이미 업로드된 파일을 선택해 연결합니다.</p>
          </div>
          <div class="form-field">
            <span>파일 선택</span>
            <div ref="connectFileMenuRef" class="custom-menu-wrap">
              <button
                type="button"
                class="custom-menu-trigger"
                :disabled="disabled || !connectableFiles.length"
                :aria-expanded="isConnectFileMenuOpen"
                aria-haspopup="listbox"
                @click="toggleConnectFileMenu"
              >
                {{
                  connectableFiles.length
                    ? selectedConnectFileLabel
                    : '연결 가능한 파일 없음'
                }}
              </button>
              <div v-if="isConnectFileMenuOpen" class="custom-menu" role="listbox">
                <button
                  v-for="file in connectableFiles"
                  :key="file.fileId"
                  type="button"
                  role="option"
                  :aria-selected="Number(selectedFileId) === Number(file.fileId)"
                  :class="{ active: Number(selectedFileId) === Number(file.fileId) }"
                  @click="selectConnectFile(file.fileId)"
                >
                  {{ file.originalName }}
                </button>
              </div>
            </div>
          </div>
          <button type="submit" :disabled="disabled || !selectedFileId">연결</button>
        </form>
      </div>
    </div>
  </section>
</template>

<style scoped>
.evidence-panel {
  display: grid;
  gap: 10px;
  margin-top: 18px;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: var(--color-page);
  padding: 12px;
}

.section-title,
.section-actions,
.row-actions,
.modal-header {
  display: flex;
  align-items: center;
}

.section-title {
  align-items: flex-start;
  flex-direction: column;
  gap: 10px;
}

.modal-header {
  justify-content: space-between;
  gap: 16px;
  width: 100%;
}

.modal-header p {
  margin: 0 0 4px;
  color: var(--color-primary);
  font-size: 12px;
  font-weight: 800;
}

.section-title h3,
.modal-header h3 {
  margin: 0;
  font-size: 16px;
}

.section-actions {
  width: 100%;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 8px;
}

.section-actions button {
  padding: 7px 10px;
}

.section-actions span {
  border-radius: 999px;
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
}

.empty-message,
.form-title p {
  color: var(--color-muted);
}

.empty-message {
  margin: 0;
  border: 1px dashed var(--color-primary-border);
  border-radius: 8px;
  background: var(--color-surface);
  font-size: 13px;
  padding: 12px;
}

.file-list {
  display: grid;
  gap: 6px;
}

.file-row {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  align-items: start;
  gap: 10px 8px;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: var(--color-surface);
  padding: 10px;
}

.file-icon {
  position: relative;
  display: block;
  width: 30px;
  height: 34px;
  border: 1px solid var(--color-primary-border);
  border-radius: 7px;
  background: var(--color-primary-soft);
}

.file-icon::before {
  position: absolute;
  top: 7px;
  left: 7px;
  width: 14px;
  height: 2px;
  border-radius: 999px;
  background: var(--color-primary);
  box-shadow:
    0 7px 0 rgb(37 99 235 / 45%),
    0 14px 0 rgb(37 99 235 / 28%);
  content: '';
}

.file-info {
  min-width: 0;
}

.file-info strong {
  display: block;
  overflow: hidden;
  color: var(--color-text);
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 6px;
}

.file-meta span {
  border-radius: 999px;
  background: #f3f4f6;
  color: var(--color-muted);
  font-size: 12px;
  font-weight: 700;
  padding: 3px 7px;
}

.row-actions {
  grid-column: 2;
  flex-wrap: wrap;
  justify-content: flex-start;
  gap: 6px;
}

.row-actions button {
  min-width: 48px;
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
  background: var(--color-surface);
  padding: 22px;
}

.evidence-form {
  display: grid;
  grid-template-columns: minmax(0, 150px) minmax(0, 1fr) auto;
  gap: 10px;
  align-items: end;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: var(--color-page);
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

label,
.form-field {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 6px;
  color: var(--color-text-soft);
  font-size: 13px;
  font-weight: 800;
}

input {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: var(--color-surface);
  color: var(--color-text);
  font: inherit;
  padding: 9px 10px;
}

.custom-menu-wrap {
  position: relative;
}

.custom-menu-trigger {
  position: relative;
  width: 100%;
  min-height: 38px;
  justify-content: flex-start;
  border: 1px solid var(--color-primary-border);
  border-radius: 6px;
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
  padding: 8px 30px 8px 10px;
  text-align: left;
}

.custom-menu-trigger::after {
  position: absolute;
  right: 12px;
  width: 7px;
  height: 7px;
  border-right: 2px solid currentColor;
  border-bottom: 2px solid currentColor;
  content: '';
  transform: rotate(45deg) translateY(-3px);
}

.custom-menu {
  position: absolute;
  z-index: 6;
  top: calc(100% + 6px);
  left: 0;
  display: grid;
  width: 100%;
  max-height: 240px;
  overflow: auto;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: var(--color-surface);
  box-shadow: 0 14px 28px rgb(15 23 42 / 14%);
  padding: 4px;
}

.custom-menu button {
  justify-content: flex-start;
  border-radius: 6px;
  background: transparent;
  color: var(--color-text);
  padding: 9px 10px;
  text-align: left;
}

.custom-menu button:hover,
.custom-menu button.active {
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
}

.file-picker {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 8px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: var(--color-surface);
  padding: 5px;
}

.file-picker input {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
}

.file-picker-button {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  border-radius: 5px;
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
  font-size: 13px;
  font-weight: 800;
  padding: 6px 9px;
}

.file-picker-name {
  min-width: 0;
  overflow: hidden;
  color: var(--color-muted);
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-picker:focus-within {
  outline: 2px solid var(--color-primary-border);
  border-color: var(--color-primary);
}

button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  border: 0;
  border-radius: 6px;
  background: var(--color-primary);
  color: #fff;
  padding: 8px 10px;
  font-size: 13px;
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
  background: var(--color-surface);
  color: var(--color-text);
  padding: 0;
}

.secondary-button {
  border: 1px solid var(--color-primary-border);
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
}

.danger-button {
  background: var(--color-danger-soft);
  color: var(--color-danger);
}

@media (max-width: 760px) {
  .section-title,
  .file-row {
    align-items: stretch;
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
