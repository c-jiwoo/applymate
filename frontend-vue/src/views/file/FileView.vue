<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import {
  deleteFile,
  downloadFileBlob,
  fetchFileBlob,
  fetchFiles,
  uploadFile,
  updateFileType,
} from '@/api/file'
import ConfirmModal from '@/components/common/ConfirmModal.vue'
import NotificationModal from '@/components/common/NotificationModal.vue'
import { fileTypeLabelMap, fileTypes } from '@/constants/file'
import { useConfirm } from '@/composables/useConfirm'
import { useNotification } from '@/composables/useNotification'

const files = ref([])
const selectedFile = ref(null)
const selectedFileType = ref('RESUME')
const isUploadTypeMenuOpen = ref(false)
const openFileTypeMenuId = ref(null)
const isLoading = ref(true)
const isUploading = ref(false)
const isDeleting = ref(false)
const activeActionId = ref(null)
const errorMessage = ref('')
const successMessage = ref('')
const fileInput = ref(null)
const previewUrl = ref('')
const previewFileName = ref('')
const previewMimeType = ref('')
const { confirmation, confirm, confirmAction, cancelConfirm } = useConfirm()
const { notification, notify, closeNotification } = useNotification()

const sortedFiles = computed(() =>
  [...files.value].sort((a, b) => {
    const aTime = new Date(a.updatedAt || a.createdAt).getTime()
    const bTime = new Date(b.updatedAt || b.createdAt).getTime()
    return bTime - aTime
  }),
)

const totalSize = computed(() =>
  files.value.reduce((sum, file) => sum + Number(file.size || 0), 0),
)
const isPreviewOpen = computed(() => Boolean(previewUrl.value))
const isImagePreview = computed(() => previewMimeType.value.startsWith('image/'))
const isPdfPreview = computed(() => previewMimeType.value === 'application/pdf')
const isTextPreview = computed(() => previewMimeType.value.startsWith('text/'))
const canPreviewInline = computed(
  () => isImagePreview.value || isPdfPreview.value || isTextPreview.value,
)
const previewSourceUrl = computed(() => {
  if (!previewUrl.value) return ''
  if (isPdfPreview.value) return `${previewUrl.value}#toolbar=1&navpanes=0&scrollbar=1&view=FitH`
  return previewUrl.value
})

const getErrorMessage = (error, fallbackMessage) => {
  const data = error.response?.data

  if (data instanceof Blob) return fallbackMessage
  if (typeof data === 'string') return data
  if (data?.message) return data.message
  if (data?.error) return data.error
  if (Array.isArray(data?.errors)) {
    return data.errors
      .map((item) => item.defaultMessage || item.message || item)
      .filter(Boolean)
      .join('\n')
  }

  if (error.message) return error.message
  return fallbackMessage
}

const formatFileSize = (size) => {
  const bytes = Number(size || 0)
  if (bytes < 1024) return `${bytes} B`

  const units = ['KB', 'MB', 'GB']
  let value = bytes / 1024
  let unitIndex = 0

  while (value >= 1024 && unitIndex < units.length - 1) {
    value /= 1024
    unitIndex += 1
  }

  return `${value.toFixed(value >= 10 ? 0 : 1)} ${units[unitIndex]}`
}

const formatDateTime = (value) => {
  if (!value) return '-'

  return new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value))
}

const getDownloadName = (contentDisposition, fallbackName) => {
  const encodedName = contentDisposition?.match(/filename\*=UTF-8''([^;]+)/)?.[1]
  if (encodedName) return decodeURIComponent(encodedName)

  const plainName = contentDisposition?.match(/filename="?([^"]+)"?/)?.[1]
  return plainName || fallbackName || 'download'
}

const getLinkedItems = (file) => file.linkedItems || []

const getLinkedItemLabel = (item) =>
  [item.itemType, item.itemTitle].filter(Boolean).join(': ') || '연결 항목'

const getLinkedItemDetail = (item) =>
  [getLinkedItemLabel(item), item.itemSubtitle].filter(Boolean).join(' · ')

const getFileTypeLabel = (fileType) => fileTypeLabelMap[fileType] || '기타'
const selectedFileTypeLabel = computed(() =>
  getFileTypeLabel(selectedFileType.value),
)

const toggleUploadTypeMenu = () => {
  isUploadTypeMenuOpen.value = !isUploadTypeMenuOpen.value
  openFileTypeMenuId.value = null
}

const selectUploadFileType = (fileType) => {
  selectedFileType.value = fileType
  isUploadTypeMenuOpen.value = false
}

const toggleFileTypeMenu = (file) => {
  if (activeActionId.value === file.fileId) return

  openFileTypeMenuId.value =
    Number(openFileTypeMenuId.value) === Number(file.fileId)
      ? null
      : file.fileId
  isUploadTypeMenuOpen.value = false
}

const selectListFileType = async (file, fileType) => {
  openFileTypeMenuId.value = null
  await changeFileType(file, fileType)
}

const closeMenus = () => {
  isUploadTypeMenuOpen.value = false
  openFileTypeMenuId.value = null
}

const handleDocumentClick = (event) => {
  if (!isUploadTypeMenuOpen.value && !openFileTypeMenuId.value) return
  if (event.target.closest('.custom-menu-wrap, .file-type-menu-wrap')) return

  closeMenus()
}

const getDeleteMessage = (file) => {
  const linkedItems = getLinkedItems(file)

  if (!linkedItems.length) {
    return `${file.originalName} 파일을 삭제할까요?`
  }

  const linkedSummary = linkedItems
    .slice(0, 4)
    .map(getLinkedItemDetail)
    .join('\n')
  const extraCount = linkedItems.length > 4 ? `\n외 ${linkedItems.length - 4}개` : ''

  return `${file.originalName} 파일은 아래 항목과 연결되어 있습니다.\n\n${linkedSummary}${extraCount}\n\n삭제하면 연결된 항목의 증빙자료에서도 함께 사라집니다. 파일을 삭제할까요?`
}

const closePreview = () => {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }

  previewUrl.value = ''
  previewFileName.value = ''
  previewMimeType.value = ''
}

const openPreview = (file, blob) => {
  closePreview()
  previewUrl.value = URL.createObjectURL(blob)
  previewFileName.value = file.originalName
  previewMimeType.value = blob.type || 'application/octet-stream'
}

const saveBlob = (blob, fileName) => {
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = fileName
  document.body.append(anchor)
  anchor.click()
  anchor.remove()
  URL.revokeObjectURL(url)
}

const loadFiles = async () => {
  errorMessage.value = ''
  isLoading.value = true

  try {
    files.value = await fetchFiles()
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '파일 목록을 불러오지 못했습니다.',
    )
  } finally {
    isLoading.value = false
  }
}

const handleFileChange = (event) => {
  selectedFile.value = event.target.files?.[0] || null
  successMessage.value = ''
  errorMessage.value = ''
}

const submitUpload = async () => {
  if (!selectedFile.value) {
    errorMessage.value = '업로드할 파일을 선택해 주세요.'
    return
  }

  errorMessage.value = ''
  successMessage.value = ''
  isUploading.value = true

  try {
    await uploadFile({
      file: selectedFile.value,
      fileType: selectedFileType.value,
    })

    successMessage.value = '파일을 업로드했습니다.'
    selectedFile.value = null
    if (fileInput.value) fileInput.value.value = ''
    await loadFiles()
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '파일 업로드에 실패했습니다.')
  } finally {
    isUploading.value = false
  }
}

const previewFile = async (file) => {
  errorMessage.value = ''
  successMessage.value = ''
  activeActionId.value = file.fileId

  try {
    const blob = await fetchFileBlob(file.fileId)
    openPreview(file, blob)
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '파일을 열 수 없습니다.')
  } finally {
    activeActionId.value = null
  }
}

const downloadFile = async (file) => {
  errorMessage.value = ''
  successMessage.value = ''
  activeActionId.value = file.fileId

  try {
    const { blob, contentDisposition } = await downloadFileBlob(file.fileId)
    saveBlob(blob, getDownloadName(contentDisposition, file.originalName))
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '파일 다운로드에 실패했습니다.')
  } finally {
    activeActionId.value = null
  }
}

const removeFile = async (file) => {
  const confirmed = await confirm({
    title: '파일 삭제',
    message: getDeleteMessage(file),
    confirmText: '삭제',
    danger: true,
  })
  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''
  isDeleting.value = true
  activeActionId.value = file.fileId

  try {
    await deleteFile(file.fileId)
    successMessage.value = '파일을 삭제했습니다.'
    await loadFiles()
  } catch (error) {
    errorMessage.value = getErrorMessage(error, '파일 삭제에 실패했습니다.')
  } finally {
    isDeleting.value = false
    activeActionId.value = null
  }
}

const changeFileType = async (file, fileType) => {
  if (file.fileType === fileType) return

  const previousFileType = file.fileType

  errorMessage.value = ''
  successMessage.value = ''
  activeActionId.value = file.fileId

  try {
    await updateFileType(file.fileId, fileType)
    file.fileType = fileType
    successMessage.value = '파일 유형이 수정되었습니다.'
  } catch (error) {
    file.fileType = previousFileType
    errorMessage.value = getErrorMessage(
      error,
      '파일 유형 수정에 실패했습니다.',
    )
  } finally {
    activeActionId.value = null
  }
}

onMounted(() => {
  document.addEventListener('click', handleDocumentClick)
  loadFiles()
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleDocumentClick)
  closePreview()
})

watch(successMessage, (message) => {
  if (message) notify(message)
})
</script>

<template>
  <section class="file-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Files</p>
        <h1>파일 관리</h1>
      </div>
      <button type="button" class="secondary-button" @click="loadFiles">
        새로고침
      </button>
    </div>

    <div class="summary-grid">
      <div class="summary-item">
        <span>등록 파일</span>
        <strong>{{ files.length }}</strong>
      </div>
      <div class="summary-item">
        <span>전체 용량</span>
        <strong>{{ formatFileSize(totalSize) }}</strong>
      </div>
      <div class="summary-item">
        <span>파일 1개당 제한</span>
        <strong>20 MB</strong>
      </div>
    </div>

    <form class="upload-panel" @submit.prevent="submitUpload">
      <div class="upload-type-field">
        <span>파일 유형</span>
        <div class="custom-menu-wrap">
          <button
            type="button"
            class="custom-menu-trigger"
            :aria-expanded="isUploadTypeMenuOpen"
            aria-haspopup="listbox"
            @click="toggleUploadTypeMenu"
          >
            {{ selectedFileTypeLabel }}
          </button>
          <div v-if="isUploadTypeMenuOpen" class="custom-menu" role="listbox">
            <button
              v-for="fileType in fileTypes"
              :key="fileType.value"
              type="button"
              role="option"
              :aria-selected="selectedFileType === fileType.value"
              :class="{ active: selectedFileType === fileType.value }"
              @click="selectUploadFileType(fileType.value)"
            >
              {{ fileType.label }}
            </button>
          </div>
        </div>
      </div>

      <label class="file-field">
        파일 선택
        <span class="file-picker">
          <input ref="fileInput" type="file" @change="handleFileChange" />
          <span class="file-picker-button">파일 선택</span>
          <span class="file-picker-name">
            {{ selectedFile?.name || '선택된 파일 없음' }}
          </span>
        </span>
      </label>

      <button type="submit" :disabled="isUploading || !selectedFile">
        {{ isUploading ? '업로드 중...' : '업로드' }}
      </button>
    </form>

    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
    <p v-if="isLoading" class="status-message">파일 목록을 불러오는 중...</p>

    <section v-else class="list-panel">
      <div class="panel-header">
        <h2>파일 목록</h2>
        <span>최근 수정순</span>
      </div>

      <p v-if="!sortedFiles.length" class="empty-message">
        등록된 파일이 없습니다.
      </p>

      <div v-else class="file-list">
        <article v-for="file in sortedFiles" :key="file.fileId" class="file-card">
          <div class="file-card-top">
            <div class="file-main">
              <strong>{{ file.originalName }}</strong>
              <div class="file-meta">
                <div class="file-type-menu-wrap">
                  <button
                    type="button"
                    class="file-type-trigger"
                    :disabled="activeActionId === file.fileId"
                    :aria-expanded="
                      Number(openFileTypeMenuId) === Number(file.fileId)
                    "
                    aria-haspopup="listbox"
                    @click="toggleFileTypeMenu(file)"
                  >
                    {{ getFileTypeLabel(file.fileType) }}
                  </button>
                  <div
                    v-if="Number(openFileTypeMenuId) === Number(file.fileId)"
                    class="custom-menu file-type-menu"
                    role="listbox"
                  >
                    <button
                      v-for="fileType in fileTypes"
                      :key="fileType.value"
                      type="button"
                      role="option"
                      :aria-selected="file.fileType === fileType.value"
                      :class="{ active: file.fileType === fileType.value }"
                      @click="selectListFileType(file, fileType.value)"
                    >
                      {{ fileType.label }}
                    </button>
                  </div>
                </div>
                <span>{{ formatFileSize(file.size) }}</span>
                <span>{{ formatDateTime(file.updatedAt || file.createdAt) }}</span>
              </div>
            </div>

            <div class="file-actions">
              <button
                type="button"
                class="secondary-button"
                :disabled="activeActionId === file.fileId"
                @click="previewFile(file)"
              >
                보기
              </button>
              <button
                type="button"
                class="secondary-button"
                :disabled="activeActionId === file.fileId"
                @click="downloadFile(file)"
              >
                다운로드
              </button>
              <button
                type="button"
                class="danger-button"
                :disabled="isDeleting || activeActionId === file.fileId"
                @click="removeFile(file)"
              >
                삭제
              </button>
            </div>
          </div>

          <div
            v-if="getLinkedItems(file).length"
            class="linked-items"
            aria-label="파일 연결 항목"
          >
            <span class="linked-count">연결됨 {{ getLinkedItems(file).length }}개</span>
            <span
              v-for="(item, index) in getLinkedItems(file)"
              :key="`${item.itemType}-${item.itemTitle}-${item.itemSubtitle}-${index}`"
              class="linked-chip"
              :title="getLinkedItemDetail(item)"
            >
              {{ getLinkedItemLabel(item) }}
            </span>
          </div>
          <p v-else class="linked-empty">연결된 항목 없음</p>
        </article>
      </div>
    </section>

    <div
      v-if="isPreviewOpen"
      class="preview-backdrop"
      role="presentation"
      @click.self="closePreview"
    >
      <section class="preview-panel" aria-modal="true" role="dialog">
        <div class="preview-header">
          <div>
            <p class="eyebrow">Preview</p>
            <h2>{{ previewFileName }}</h2>
          </div>
          <button
            type="button"
            class="icon-button"
            aria-label="미리보기 닫기"
            @click="closePreview"
          >
            x
          </button>
        </div>

        <div class="preview-body">
          <img
            v-if="isImagePreview"
            class="image-preview"
            :src="previewSourceUrl"
            :alt="previewFileName"
          />
          <iframe
            v-else-if="isPdfPreview || isTextPreview"
            :class="['document-preview', { 'pdf-preview': isPdfPreview }]"
            :src="previewSourceUrl"
            title="파일 미리보기"
          />
          <div v-else class="unsupported-preview">
            <strong>이 파일은 브라우저에서 바로 보기 어렵습니다.</strong>
            <p>다운로드해서 확인해 주세요.</p>
          </div>
        </div>

        <div class="preview-actions">
          <a
            v-if="canPreviewInline"
            class="open-link"
            :href="previewUrl"
            :download="previewFileName"
          >
            다운로드
          </a>
          <button type="button" class="secondary-button" @click="closePreview">
            닫기
          </button>
        </div>
      </section>
    </div>

    <NotificationModal
      :open="notification.open"
      :title="notification.title"
      :message="notification.message"
      @close="closeNotification"
    />
    <ConfirmModal
      :open="confirmation.open"
      :title="confirmation.title"
      :message="confirmation.message"
      :confirm-text="confirmation.confirmText"
      :cancel-text="confirmation.cancelText"
      :danger="confirmation.danger"
      @confirm="confirmAction"
      @cancel="cancelConfirm"
    />
  </section>
</template>

<style scoped>
.file-page {
  color: #1f2937;
}

.page-header,
.panel-header,
.upload-panel,
.file-card-top,
.file-actions {
  display: flex;
  align-items: center;
}

.page-header {
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 24px;
}

.eyebrow {
  margin: 0 0 6px;
  color: #2563eb;
  font-size: 13px;
  font-weight: 700;
}

h1,
h2,
p {
  margin-top: 0;
}

h1 {
  margin-bottom: 0;
  font-size: 32px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.summary-item,
.upload-panel,
.list-panel,
.file-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}

.summary-item {
  padding: 18px;
}

.summary-item span,
.panel-header span,
.file-meta,
.status-message,
.empty-message {
  color: #6b7280;
}

.summary-item strong {
  display: block;
  margin-top: 8px;
  font-size: 24px;
}

.upload-panel {
  align-items: flex-end;
  gap: 14px;
  margin-bottom: 18px;
  padding: 18px;
}

label,
.upload-type-field {
  display: flex;
  min-width: 0;
  flex: 0 0 220px;
  flex-direction: column;
  gap: 8px;
  font-weight: 700;
}

.file-field {
  flex: 1 1 280px;
}

input {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  padding: 10px 12px;
  color: #111827;
  font: inherit;
}

.custom-menu-wrap,
.file-type-menu-wrap {
  position: relative;
}

.custom-menu-trigger,
.file-type-trigger {
  position: relative;
  display: inline-flex;
  align-items: center;
  width: 100%;
  justify-content: flex-start;
  border: 1px solid var(--color-primary-border);
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
  padding-right: 30px;
  text-align: left;
}

.custom-menu-trigger {
  min-height: 42px;
}

.file-type-trigger {
  min-height: 30px;
  border-radius: 999px;
  font-size: 13px;
  padding: 5px 28px 5px 10px;
}

.custom-menu-trigger::after,
.file-type-trigger::after {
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
  z-index: 10;
  top: calc(100% + 6px);
  left: 0;
  display: grid;
  width: 100%;
  min-width: 220px;
  max-height: 260px;
  overflow: auto;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 14px 28px rgb(15 23 42 / 14%);
  padding: 4px;
}

.custom-menu button {
  justify-content: flex-start;
  border-radius: 6px;
  background: transparent;
  color: #374151;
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
  gap: 10px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: #fff;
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
  padding: 7px 10px;
}

.file-picker-name {
  min-width: 0;
  overflow: hidden;
  color: #6b7280;
  font-size: 14px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-picker:focus-within {
  outline: 2px solid var(--color-primary-border);
  border-color: var(--color-primary);
}

input:focus {
  outline: 2px solid #bfdbfe;
  border-color: #2563eb;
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

.danger-button {
  background: #dc2626;
}

.error-message,
.success-message {
  margin-bottom: 12px;
  font-weight: 700;
}

.error-message {
  color: #dc2626;
  white-space: pre-line;
}

.success-message {
  color: #047857;
}

.list-panel {
  padding: 22px;
}

.panel-header {
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.panel-header h2 {
  margin-bottom: 0;
  font-size: 20px;
}

.file-list {
  display: grid;
  gap: 12px;
}

.file-card {
  display: grid;
  gap: 14px;
  padding: 16px;
}

.file-card-top {
  justify-content: space-between;
  gap: 18px;
}

.file-main {
  min-width: 0;
}

.file-main strong {
  display: block;
  overflow: hidden;
  margin-bottom: 8px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 14px;
  font-size: 14px;
}

.file-type-menu-wrap {
  flex: 0 0 auto;
}

.file-type-menu {
  width: max-content;
  min-width: 180px;
  max-width: min(280px, 80vw);
}

.file-actions {
  flex: 0 0 auto;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.linked-items {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 7px;
  border-top: 1px solid #e5e7eb;
  padding-top: 12px;
}

.linked-count,
.linked-chip {
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
  line-height: 1.2;
  padding: 6px 9px;
}

.linked-count {
  background: var(--color-primary-soft);
  color: var(--color-primary-hover);
}

.linked-chip {
  max-width: 240px;
  overflow: hidden;
  background: #f3f4f6;
  color: #374151;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.linked-empty {
  margin: 0;
  border-top: 1px solid #e5e7eb;
  color: #9ca3af;
  font-size: 13px;
  padding-top: 12px;
}

.preview-backdrop {
  position: fixed;
  z-index: 20;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 55%);
  padding: 24px;
}

.preview-panel {
  display: flex;
  width: min(1180px, 100%);
  height: min(92vh, 920px);
  min-height: 520px;
  flex-direction: column;
  border-radius: 8px;
  background: #fff;
  overflow: hidden;
}

.preview-header,
.preview-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 20px;
}

.preview-header {
  border-bottom: 1px solid #e5e7eb;
}

.preview-header h2 {
  overflow-wrap: anywhere;
  margin-bottom: 0;
  font-size: 20px;
}

.preview-body {
  display: grid;
  min-height: 0;
  flex: 1;
  place-items: center;
  background: #374151;
}

.image-preview {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.document-preview {
  width: 100%;
  height: 100%;
  border: 0;
  background: #fff;
}

.pdf-preview {
  background: #52525b;
}

.unsupported-preview {
  padding: 24px;
  text-align: center;
}

.unsupported-preview p {
  margin: 8px 0 0;
  color: #6b7280;
}

.preview-actions {
  justify-content: flex-end;
  border-top: 1px solid #e5e7eb;
}

.open-link {
  border-radius: 6px;
  background: #2563eb;
  color: #fff;
  padding: 10px 14px;
  font-weight: 700;
  text-decoration: none;
}

.icon-button {
  width: 36px;
  height: 36px;
  flex: 0 0 auto;
  padding: 0;
}

@media (max-width: 820px) {
  .page-header,
  .upload-panel,
  .file-card-top {
    align-items: stretch;
    flex-direction: column;
  }

  .summary-grid {
    grid-template-columns: 1fr;
  }

  label {
    flex-basis: auto;
  }

  .file-actions {
    justify-content: flex-start;
  }

  .preview-panel {
    height: 90vh;
  }

  .preview-header,
  .preview-actions {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
