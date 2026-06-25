<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import ConfirmModal from '@/components/common/ConfirmModal.vue'
import EvidenceManager from '@/components/common/EvidenceManager.vue'
import NotificationModal from '@/components/common/NotificationModal.vue'
import {
  connectResumeItemFile,
  createResumeItem,
  deleteResumeItemFile,
  deleteResumeItem,
  fetchResume,
  fetchResumeSkillOptions,
  updateResumeItem,
  uploadResumeItemFile,
} from '@/api/resume'
import { downloadFileBlob, fetchFiles } from '@/api/file'
import { useConfirm } from '@/composables/useConfirm'
import { useNotification } from '@/composables/useNotification'
import { formatDateRange, resumeSections } from '@/constants/resume'

const resume = ref({})
const skillOptions = ref([])
const activeSectionKey = ref('educations')
const editingItem = ref(null)
const isFormModalOpen = ref(false)
const isLoading = ref(true)
const isSaving = ref(false)
const isDeleting = ref(false)
const errorMessage = ref('')
const formErrorMessage = ref('')
const successMessage = ref('')
const availableFiles = ref([])
const { confirmation, confirm, confirmAction, cancelConfirm } = useConfirm()
const { notification, notify, closeNotification } = useNotification()

const form = reactive({})

const activeSection = computed(() =>
  resumeSections.find((section) => section.key === activeSectionKey.value),
)
const activeItems = computed(() => resume.value[activeSectionKey.value] || [])
const activeTitle = computed(() => activeSection.value?.title || '')
const isEditing = computed(() => Boolean(editingItem.value))
const fileEnabledEndpoints = [
  'educations',
  'trainings',
  'careers',
  'activities',
  'awards',
  'certifications',
  'language-scores',
]
const defaultFileTypeByEndpoint = {
  educations: 'EDUCATION_PROOF',
  trainings: 'TRAINING_PROOF',
  careers: 'CAREER_PROOF',
  activities: 'ACTIVITY_PROOF',
  awards: 'AWARD_PROOF',
  certifications: 'CERTIFICATION_PROOF',
  'language-scores': 'LANGUAGE_SCORE_PROOF',
}

const canManageFiles = (section) =>
  Boolean(section && fileEnabledEndpoints.includes(section.endpoint))

const getErrorMessage = (error, fallbackMessage) => {
  const data = error.response?.data

  if (typeof data === 'string') return data
  if (data?.message) return data.message
  if (data?.error) return data.error
  if (Array.isArray(data?.errors)) {
    return data.errors
      .map((item) => item.defaultMessage || item.message || item)
      .filter(Boolean)
      .join('\n')
  }

  if (data && typeof data === 'object') {
    const fieldMessages = Object.values(data)
      .flat()
      .filter((value) => typeof value === 'string')

    if (fieldMessages.length) return fieldMessages.join('\n')
  }

  if (error.message) return error.message
  return fallbackMessage
}

const getSkillName = (skillId) =>
  skillOptions.value.find((skill) => Number(skill.skillId) === Number(skillId))
    ?.name || `기술 #${skillId}`

const getItemTitle = (section, item) => {
  if (section.key === 'skills') {
    return getSkillName(item.skillId)
  }

  return item[section.titleField] || '-'
}

const getItemSubtitles = (section, item) =>
  section.subtitleFields
    .map((field) => {
      if (field === 'skillName') return getSkillName(item.skillId)
      const fieldConfig = section.fields.find((itemField) => itemField.name === field)
      if (fieldConfig?.options) {
        return (
          fieldConfig.options.find((option) => option.value === item[field])?.label ||
          item[field]
        )
      }
      return item[field]
    })
    .filter(Boolean)

const getItemDetails = (section, item) => {
  const hiddenFields = new Set([
    section.titleField,
    ...(section.subtitleFields || []),
    ...(section.dateFields || []),
    'gpa',
    'maxGpa',
  ])

  const details = []

  if (section.key === 'educations' && item.gpa != null) {
    details.push({
      label: '학점',
      value: item.maxGpa ? `${item.gpa}/${item.maxGpa}` : item.gpa,
    })
  }

  details.push(
    ...section.fields
      .filter((field) => !hiddenFields.has(field.name))
      .map((field) => {
        const value = item[field.name]

        if (value === null || value === undefined || value === '') return null

        if (field.type === 'checkbox') {
          return {
            label: field.label,
            value: value ? '예' : '아니오',
          }
        }

        if (field.type === 'select' && field.options) {
          return {
            label: field.label,
            value:
              field.options.find((option) => option.value === value)?.label ||
              value,
          }
        }

        if (field.type === 'skillSelect') {
          return {
            label: field.label,
            value: getSkillName(value),
          }
        }

        return {
          label: field.label,
          value,
        }
      })
      .filter(Boolean),
  )

  return details
}

const resetForm = () => {
  Object.keys(form).forEach((key) => {
    delete form[key]
  })

  activeSection.value.fields.forEach((field) => {
    if (field.type === 'checkbox') {
      form[field.name] = false
    } else {
      form[field.name] = ''
    }
  })
}

const fillForm = (item) => {
  resetForm()
  activeSection.value.fields.forEach((field) => {
    if (field.type === 'checkbox') {
      form[field.name] = Boolean(item[field.name])
    } else {
      form[field.name] = item[field.name] ?? ''
    }
  })
}

const buildPayload = () => {
  const payload = {}

  activeSection.value.fields.forEach((field) => {
    const value = form[field.name]

    if (field.type === 'checkbox') {
      payload[field.name] = Boolean(value)
      return
    }

    if (field.type === 'number') {
      payload[field.name] = value === '' ? null : Number(value)
      return
    }

    if (field.type === 'skillSelect') {
      payload[field.name] = value === '' ? null : Number(value)
      return
    }

    payload[field.name] = value === '' ? null : value
  })

  return payload
}

const loadResume = async () => {
  errorMessage.value = ''
  isLoading.value = true

  try {
    const [resumeData, skills] = await Promise.all([
      fetchResume(),
      fetchResumeSkillOptions(),
    ])

    resume.value = resumeData
    skillOptions.value = skills
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      '이력 정보를 불러오지 못했습니다.',
    )
  } finally {
    isLoading.value = false
  }
}

const loadFiles = async () => {
  try {
    availableFiles.value = await fetchFiles()
  } catch {
    availableFiles.value = []
  }
}

const scrollToSection = (sectionKey) => {
  activeSectionKey.value = sectionKey

  const target = document.getElementById(`resume-section-${sectionKey}`)
  if (!target) return

  target.scrollIntoView({
    behavior: 'smooth',
    block: 'start',
  })
}

const changeSection = (sectionKey) => {
  scrollToSection(sectionKey)
}

const openCreateModal = (section) => {
  activeSectionKey.value = section.key
  editingItem.value = null
  resetForm()
  successMessage.value = ''
  errorMessage.value = ''
  formErrorMessage.value = ''
  isFormModalOpen.value = true
}

const openEditModal = (section, item) => {
  activeSectionKey.value = section.key
  editingItem.value = item
  fillForm(item)
  successMessage.value = ''
  errorMessage.value = ''
  formErrorMessage.value = ''
  isFormModalOpen.value = true
}

const closeModal = () => {
  isFormModalOpen.value = false
  editingItem.value = null
  formErrorMessage.value = ''
  resetForm()
}

const saveItem = async () => {
  errorMessage.value = ''
  formErrorMessage.value = ''
  successMessage.value = ''
  isSaving.value = true

  try {
    const payload = buildPayload()

    if (isEditing.value) {
      await updateResumeItem(
        activeSection.value.endpoint,
        editingItem.value[activeSection.value.idKey],
        payload,
      )
      successMessage.value = `${activeTitle.value} 항목이 수정되었습니다.`
    } else {
      await createResumeItem(activeSection.value.endpoint, payload)
      successMessage.value = `${activeTitle.value} 항목이 등록되었습니다.`
    }

    closeModal()
    await loadResume()
  } catch (error) {
    formErrorMessage.value = getErrorMessage(
      error,
      `${activeTitle.value} 저장에 실패했습니다.`,
    )
  } finally {
    isSaving.value = false
  }
}

const removeItem = async (section, item) => {
  activeSectionKey.value = section.key
  const confirmed = await confirm({
    title: `${activeTitle.value} 삭제`,
    message: `${activeTitle.value} 항목을 삭제하시겠습니까?`,
    confirmText: '삭제',
    danger: true,
  })

  if (!confirmed) return

  errorMessage.value = ''
  successMessage.value = ''
  isDeleting.value = true

  try {
    await deleteResumeItem(
      activeSection.value.endpoint,
      item[activeSection.value.idKey],
    )
    successMessage.value = `${activeTitle.value} 항목이 삭제되었습니다.`
    await loadResume()
  } catch (error) {
    errorMessage.value = getErrorMessage(
      error,
      `${activeTitle.value} 삭제에 실패했습니다.`,
    )
  } finally {
    isDeleting.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadResume(), loadFiles()])
})

const refreshResumeFiles = async () => {
  await Promise.all([loadResume(), loadFiles()])
}

const handleEvidenceUpload = async (section, item, { file }) => {
  activeSectionKey.value = section.key
  await uploadResumeItemFile(
    activeSection.value.endpoint,
    item[activeSection.value.idKey],
    file,
  )
  notify('증빙자료가 업로드되었습니다.')
  await refreshResumeFiles()
}

const handleEvidenceConnect = async (section, item, fileId) => {
  activeSectionKey.value = section.key
  await connectResumeItemFile(
    activeSection.value.endpoint,
    item[activeSection.value.idKey],
    fileId,
  )
  notify('증빙자료가 연결되었습니다.')
  await refreshResumeFiles()
}

const handleEvidenceRemove = async (section, item, fileId) => {
  activeSectionKey.value = section.key
  await deleteResumeItemFile(
    activeSection.value.endpoint,
    item[activeSection.value.idKey],
    fileId,
  )
  notify('증빙자료 연결이 해제되었습니다.')
  await refreshResumeFiles()
}

const handleEvidenceDownload = async (file) => {
  const { blob } = await downloadFileBlob(file.fileId)
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = file.originalName || `file-${file.fileId}`
  anchor.click()
  URL.revokeObjectURL(url)
}

watch(successMessage, (message) => {
  if (message) notify(message)
})
</script>

<template>
  <section class="resume-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Resume</p>
        <h1>이력관리</h1>
      </div>
    </div>

    <p v-if="isLoading" class="status-message">이력 정보를 불러오는 중...</p>

    <div v-else class="resume-layout">
      <aside class="section-nav">
        <button
          v-for="section in resumeSections"
          :key="section.key"
          type="button"
          :class="{ active: activeSectionKey === section.key }"
          @click="changeSection(section.key)"
        >
          <span>{{ section.title }}</span>
          <strong>{{ (resume[section.key] || []).length }}</strong>
        </button>
      </aside>

      <div class="content-panel">
        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

        <section
          v-for="section in resumeSections"
          :id="`resume-section-${section.key}`"
          :key="section.key"
          class="resume-section-block"
        >
          <div class="section-header">
            <div>
              <h2>{{ section.title }}</h2>
              <p>{{ (resume[section.key] || []).length }}개의 항목이 등록되어 있습니다.</p>
            </div>
            <button type="button" @click="openCreateModal(section)">
              추가
            </button>
          </div>

          <p v-if="!(resume[section.key] || []).length" class="empty-message">
            {{ section.emptyText }}
          </p>

          <div v-else class="item-grid">
            <article
              v-for="item in resume[section.key] || []"
              :key="item[section.idKey]"
              class="resume-card"
            >
              <div>
                <strong>{{ getItemTitle(section, item) }}</strong>
                <p v-if="getItemSubtitles(section, item).length">
                  {{ getItemSubtitles(section, item).join(' · ') }}
                </p>
                <p v-if="formatDateRange(item, section.dateFields)">
                  {{ formatDateRange(item, section.dateFields) }}
                </p>
                <dl
                  v-if="getItemDetails(section, item).length"
                  class="item-detail-list"
                >
                  <div
                    v-for="detail in getItemDetails(section, item)"
                    :key="detail.label"
                  >
                    <dt>{{ detail.label }}</dt>
                    <dd>{{ detail.value }}</dd>
                  </div>
                </dl>
              </div>

              <div class="card-actions">
                <button type="button" @click="openEditModal(section, item)">
                  수정
                </button>
                <button
                  class="danger-button"
                  type="button"
                  :disabled="isDeleting"
                  @click="removeItem(section, item)"
                >
                  삭제
                </button>
              </div>

              <EvidenceManager
                v-if="canManageFiles(section)"
                :files="item.files || []"
                :available-files="availableFiles"
                :default-file-type="defaultFileTypeByEndpoint[section.endpoint]"
                :show-file-type="false"
                @upload="(payload) => handleEvidenceUpload(section, item, payload)"
                @connect="(fileId) => handleEvidenceConnect(section, item, fileId)"
                @remove="(fileId) => handleEvidenceRemove(section, item, fileId)"
                @download="handleEvidenceDownload"
              />
            </article>
          </div>
        </section>
      </div>
    </div>

    <div
      v-if="isFormModalOpen"
      class="modal-backdrop"
      role="presentation"
      @click.self="closeModal"
    >
      <form class="modal-panel" @submit.prevent="saveItem">
        <div class="modal-header">
          <div>
            <p class="eyebrow">Resume Form</p>
            <h2>{{ isEditing ? `${activeTitle} 수정` : `${activeTitle} 추가` }}</h2>
          </div>
          <button
            class="icon-button"
            type="button"
            aria-label="닫기"
            @click="closeModal"
          >
            ×
          </button>
        </div>

        <p v-if="formErrorMessage" class="error-message form-error">
          {{ formErrorMessage }}
        </p>

        <div class="form-grid">
          <label
            v-for="field in activeSection.fields"
            :key="field.name"
            :class="{ 'full-field': field.full || field.type === 'checkbox' }"
          >
            <template v-if="field.type === 'checkbox'">
              <span class="checkbox-label">
                <input v-model="form[field.name]" type="checkbox" />
                {{ field.label }}
              </span>
            </template>

            <template v-else>
              {{ field.label }}

              <textarea
                v-if="field.type === 'textarea'"
                v-model.trim="form[field.name]"
                rows="4"
                :required="field.required"
                :placeholder="field.placeholder"
              />

              <select
                v-else-if="field.type === 'skillSelect'"
                v-model="form[field.name]"
                :required="field.required"
              >
                <option value="">기술 선택</option>
                <option
                  v-for="skill in skillOptions"
                  :key="skill.skillId"
                  :value="skill.skillId"
                >
                  {{ skill.name }}
                </option>
              </select>

              <select
                v-else-if="field.type === 'select'"
                v-model="form[field.name]"
                :required="field.required"
              >
                <option value="">선택</option>
                <option
                  v-for="option in field.options"
                  :key="option.value"
                  :value="option.value"
                >
                  {{ option.label }}
                </option>
              </select>

              <input
                v-else
                v-model.trim="form[field.name]"
                :type="field.type || 'text'"
                :step="field.step"
                :required="field.required"
                :placeholder="field.placeholder"
              />
            </template>
          </label>
        </div>

        <div class="actions">
          <button type="button" class="secondary-button" @click="closeModal">
            취소
          </button>
          <button type="submit" :disabled="isSaving">
            {{ isSaving ? '저장 중...' : '저장' }}
          </button>
        </div>
      </form>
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
.resume-page {
  color: #1f2937;
}

.page-header,
.section-header,
.modal-header,
.actions,
.card-actions {
  display: flex;
  align-items: center;
}

.page-header {
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 28px;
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

.resume-layout {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  gap: 24px;
}

.section-nav,
.content-panel,
.modal-panel,
.resume-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}

.section-nav {
  align-self: start;
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 12px;
  position: sticky;
  top: 24px;
  max-height: calc(100vh - 48px);
  overflow: auto;
}

.section-nav button {
  display: flex;
  justify-content: space-between;
  border-radius: 6px;
  background: transparent;
  color: #374151;
}

.section-nav button.active {
  background: #2563eb;
  color: #fff;
}

.content-panel {
  padding: 24px;
}

.resume-section-block {
  scroll-margin-top: 24px;
}

.resume-section-block + .resume-section-block {
  margin-top: 32px;
  padding-top: 28px;
  border-top: 1px solid #e5e7eb;
}

.section-header {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.section-header h2 {
  margin-bottom: 6px;
  font-size: 22px;
}

.section-header p,
.status-message,
.empty-message,
.resume-card p {
  color: #6b7280;
}

.item-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
}

.resume-card {
  display: flex;
  min-height: 160px;
  flex-direction: column;
  justify-content: space-between;
  gap: 18px;
  padding: 18px;
}

.resume-card strong {
  display: block;
  margin-bottom: 8px;
  font-size: 18px;
}

.resume-card p {
  margin-bottom: 6px;
  line-height: 1.5;
}

.item-detail-list {
  display: grid;
  gap: 6px;
  margin: 10px 0 0;
}

.item-detail-list div {
  display: grid;
  grid-template-columns: 90px minmax(0, 1fr);
  gap: 8px;
}

.item-detail-list dt {
  color: #6b7280;
  font-size: 13px;
}

.item-detail-list dd {
  margin: 0;
  color: #374151;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.card-actions {
  justify-content: flex-end;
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

.form-error {
  border-radius: 6px;
  background: #fef2f2;
  padding: 12px;
}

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
  width: min(820px, 100%);
  max-height: min(92vh, 900px);
  overflow: auto;
  padding: 24px;
}

.modal-header {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.modal-header h2 {
  margin-bottom: 0;
}

.icon-button {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  padding: 0;
  font-size: 24px;
  line-height: 1;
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

.full-field {
  grid-column: 1 / -1;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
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
  border-color: #bfdbfe;
  border-radius: 5px;
  background: #fff;
  padding: 0;
  cursor: pointer;
}

input[type='checkbox']::before {
  width: 10px;
  height: 10px;
  border-radius: 3px;
  background: #2563eb;
  content: '';
  transform: scale(0);
  transition: transform 120ms ease;
}

input[type='checkbox']:checked {
  border-color: #2563eb;
  background: #eff6ff;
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
  outline: 2px solid #bfdbfe;
  border-color: #2563eb;
}

.actions {
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

@media (max-width: 840px) {
  .resume-layout,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .page-header,
  .section-header,
  .actions {
    align-items: stretch;
    flex-direction: column;
  }

  .section-nav {
    position: static;
    max-height: none;
    overflow: visible;
  }
}
</style>
