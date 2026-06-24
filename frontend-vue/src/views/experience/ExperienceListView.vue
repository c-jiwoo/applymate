<script setup>
import { computed, onMounted, ref } from 'vue'
import EvidenceManager from '@/components/common/EvidenceManager.vue'
import ConfirmModal from '@/components/common/ConfirmModal.vue'
import ExperienceCard from '@/components/experience/ExperienceCard.vue'
import ExperienceDetail from '@/components/experience/ExperienceDetail.vue'
import ExperienceFormModal from '@/components/experience/ExperienceFormModal.vue'
import ExperienceTagManager from '@/components/experience/ExperienceTagManager.vue'
import NotificationModal from '@/components/common/NotificationModal.vue'
import {
  connectExperienceFile,
  deleteExperienceFile,
  uploadExperienceFile,
} from '@/api/experience'
import { downloadFileBlob, fetchFiles } from '@/api/file'
import { experienceTypes } from '@/constants/experience'
import { useExperiences } from '@/composables/useExperiences'
import { useExperienceTags } from '@/composables/useExperienceTags'
import { useNotification } from '@/composables/useNotification'

const {
  experiences,
  selectedExperienceId,
  isLoading,
  isExperienceModalOpen,
  isSavingExperience,
  isDeletingExperience,
  errorMessage: experienceErrorMessage,
  successMessage: experienceSuccessMessage,
  experienceForm,
  selectedExperience,
  isEditingExperience,
  sortedExperiences,
  confirmation: experienceConfirmation,
  confirmAction: confirmExperienceAction,
  cancelConfirm: cancelExperienceConfirm,
  loadExperiences,
  selectExperience,
  openCreateModal,
  openEditModal,
  closeExperienceModal,
  saveExperience,
  removeExperience,
} = useExperiences()

const { notification, notify, closeNotification } = useNotification()

const {
  tags,
  editingTagId,
  isSavingTag,
  isDeletingTag,
  errorMessage: tagErrorMessage,
  successMessage: tagSuccessMessage,
  tagForm,
  confirmation: tagConfirmation,
  confirmAction: confirmTagAction,
  cancelConfirm: cancelTagConfirm,
  loadTags,
  resetTagForm,
  startTagEdit,
  saveTag,
  removeTag,
} = useExperienceTags()

const pageErrorMessage = computed(
  () => experienceErrorMessage.value || tagErrorMessage.value,
)
const availableFiles = ref([])
const isTagModalOpen = ref(false)
const isEditingInDetail = ref(false)

const groupedExperiences = computed(() => {
  const groups = experienceTypes
    .map((type) => ({
      value: type.value,
      label: type.label,
      items: sortedExperiences.value.filter(
        (experience) => experience.experienceType === type.value,
      ),
    }))
    .filter((group) => group.items.length)

  const knownTypes = new Set(experienceTypes.map((type) => type.value))
  const unknownItems = sortedExperiences.value.filter(
    (experience) => !knownTypes.has(experience.experienceType),
  )

  if (unknownItems.length) {
    groups.push({
      value: 'UNKNOWN',
      label: '기타',
      items: unknownItems,
    })
  }

  return groups
})

const loadFiles = async () => {
  try {
    availableFiles.value = await fetchFiles()
  } catch {
    availableFiles.value = []
  }
}

const loadExperiencePage = async () => {
  await Promise.all([loadExperiences(), loadTags(), loadFiles()])
}

const handleExperienceSubmit = async () => {
  await saveExperience()
  if (experienceSuccessMessage.value) notify(experienceSuccessMessage.value)
}

const handleExperienceDelete = async (experienceId) => {
  await removeExperience(experienceId)
  if (experienceSuccessMessage.value) notify(experienceSuccessMessage.value)
}

const closeDetailModal = () => {
  if (isEditingInDetail.value) {
    closeExperienceModal()
    isEditingInDetail.value = false
  }
  selectedExperienceId.value = null
}

const openEditFromDetail = (experience) => {
  openEditModal(experience)
  isExperienceModalOpen.value = false
  isEditingInDetail.value = true
}

const cancelDetailEdit = () => {
  closeExperienceModal()
  isEditingInDetail.value = false
}

const handleDetailEditSubmit = async () => {
  await handleExperienceSubmit()
  isEditingInDetail.value = false
}

const openTagModal = () => {
  isTagModalOpen.value = true
}

const closeTagModal = () => {
  isTagModalOpen.value = false
  resetTagForm()
}

const handleTagSubmit = async () => {
  await saveTag()
  if (tagSuccessMessage.value) notify(tagSuccessMessage.value)
  await loadExperiences({ useLoading: false })
}

const handleTagDelete = async (tagId) => {
  const deleted = await removeTag(tagId)

  if (deleted) {
    if (tagSuccessMessage.value) notify(tagSuccessMessage.value)
    await loadExperiences({ useLoading: false })
  }
}

const refreshExperienceFiles = async () => {
  await Promise.all([loadExperiences({ useLoading: false }), loadFiles()])
}

const handleEvidenceUpload = async ({ file, fileType }) => {
  if (!selectedExperience.value) return

  await uploadExperienceFile(selectedExperience.value.experienceId, file, fileType)
  notify('증빙자료가 업로드되었습니다.')
  await refreshExperienceFiles()
}

const handleEvidenceConnect = async (fileId) => {
  if (!selectedExperience.value) return

  await connectExperienceFile(selectedExperience.value.experienceId, fileId)
  notify('증빙자료가 연결되었습니다.')
  await refreshExperienceFiles()
}

const handleEvidenceRemove = async (fileId) => {
  if (!selectedExperience.value) return

  await deleteExperienceFile(selectedExperience.value.experienceId, fileId)
  notify('증빙자료 연결이 해제되었습니다.')
  await refreshExperienceFiles()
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

onMounted(loadExperiencePage)
</script>

<template>
  <section class="experience-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">Experience</p>
        <h1>경험 관리</h1>
      </div>
      <div class="page-actions">
        <button type="button" class="secondary-button" @click="openTagModal">
          태그 관리
        </button>
        <button type="button" @click="openCreateModal">경험 등록</button>
      </div>
    </div>

    <p v-if="isLoading" class="status-message">경험 정보를 불러오는 중...</p>

    <div v-else class="page-stack">
      <p v-if="pageErrorMessage" class="error-message">
        {{ pageErrorMessage }}
      </p>

      <section class="list-panel">
        <div class="panel-header">
          <h2>경험 목록</h2>
          <span>{{ experiences.length }}개</span>
        </div>

        <p v-if="!experiences.length" class="empty-message">
          등록된 경험이 없습니다.
        </p>

        <div v-else class="experience-groups">
          <section
            v-for="group in groupedExperiences"
            :key="group.value"
            class="experience-group"
          >
            <div class="group-header">
              <h3>#{{ group.label }}</h3>
              <span>{{ group.items.length }}개</span>
            </div>

            <div class="card-grid">
              <ExperienceCard
                v-for="experience in group.items"
                :key="experience.experienceId"
                :experience="experience"
                :selected="experience.experienceId === selectedExperienceId"
                @select="selectExperience"
              />
            </div>
          </section>
        </div>
      </section>

      <div
        v-if="selectedExperience"
        class="detail-drawer-backdrop"
        role="presentation"
        @click.self="closeDetailModal"
      >
        <aside class="detail-drawer" role="dialog" aria-modal="true">
          <button
            type="button"
            class="detail-close-button"
            aria-label="경험 상세 닫기"
            @click="closeDetailModal"
          >
            x
          </button>
          <ExperienceFormModal
            v-if="isEditingInDetail"
            :open="isEditingInDetail"
            embedded
            :is-editing="isEditingExperience"
            :form="experienceForm"
            :tags="tags"
            :is-saving="isSavingExperience"
            @close="cancelDetailEdit"
            @submit="handleDetailEditSubmit"
          />
          <ExperienceDetail
            v-else
            :experience="selectedExperience"
            :is-deleting="isDeletingExperience"
            @edit="openEditFromDetail"
            @delete="handleExperienceDelete"
          >
            <EvidenceManager
              :files="selectedExperience.files || []"
              :available-files="availableFiles"
              default-file-type="EXPERIENCE_PROOF"
              @upload="handleEvidenceUpload"
              @connect="handleEvidenceConnect"
              @remove="handleEvidenceRemove"
              @download="handleEvidenceDownload"
            />
          </ExperienceDetail>
        </aside>
      </div>

      <div
        v-if="isTagModalOpen"
        class="tag-modal-backdrop"
        role="presentation"
        @click.self="closeTagModal"
      >
        <div class="tag-modal" role="dialog" aria-modal="true">
          <button
            type="button"
            class="tag-close-button"
            aria-label="태그 관리 닫기"
            @click="closeTagModal"
          >
            x
          </button>
          <ExperienceTagManager
            :tags="tags"
            :form="tagForm"
            :editing-tag-id="editingTagId"
            :is-saving="isSavingTag"
            :is-deleting="isDeletingTag"
            @submit="handleTagSubmit"
            @edit="startTagEdit"
            @delete="handleTagDelete"
            @cancel="resetTagForm"
          />
        </div>
      </div>
    </div>

    <ExperienceFormModal
      :open="isExperienceModalOpen"
      :is-editing="isEditingExperience"
      :form="experienceForm"
      :tags="tags"
      :is-saving="isSavingExperience"
      @close="closeExperienceModal"
      @submit="handleExperienceSubmit"
    />

    <NotificationModal
      :open="notification.open"
      :title="notification.title"
      :message="notification.message"
      @close="closeNotification"
    />
    <ConfirmModal
      :open="experienceConfirmation.open"
      :title="experienceConfirmation.title"
      :message="experienceConfirmation.message"
      :confirm-text="experienceConfirmation.confirmText"
      :cancel-text="experienceConfirmation.cancelText"
      :danger="experienceConfirmation.danger"
      @confirm="confirmExperienceAction"
      @cancel="cancelExperienceConfirm"
    />
    <ConfirmModal
      :open="tagConfirmation.open"
      :title="tagConfirmation.title"
      :message="tagConfirmation.message"
      :confirm-text="tagConfirmation.confirmText"
      :cancel-text="tagConfirmation.cancelText"
      :danger="tagConfirmation.danger"
      @confirm="confirmTagAction"
      @cancel="cancelTagConfirm"
    />
  </section>
</template>

<style scoped>
.experience-page {
  color: #1f2937;
}

.page-stack {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.page-header,
.panel-header {
  display: flex;
  align-items: center;
}

.page-header {
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 28px;
}

.page-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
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

.list-panel {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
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

.panel-header span,
.empty-message,
.status-message {
  color: #6b7280;
}

.experience-groups {
  display: grid;
  gap: 24px;
}

.experience-group {
  display: grid;
  gap: 12px;
}

.group-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 8px;
}

.group-header h3 {
  margin: 0;
  color: #111827;
  font-size: 17px;
}

.group-header span {
  border-radius: 999px;
  background: #eef2ff;
  color: #3730a3;
  font-size: 12px;
  font-weight: 800;
  padding: 4px 8px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 14px;
}

.detail-drawer-backdrop {
  position: fixed;
  z-index: 20;
  inset: 0;
  display: flex;
  justify-content: flex-end;
  background: rgb(17 24 39 / 28%);
}

.detail-drawer {
  position: relative;
  width: min(620px, 100%);
  height: 100%;
  overflow: auto;
  background: #fff;
  box-shadow: -24px 0 55px rgb(15 23 42 / 20%);
  animation: drawer-in 180ms ease-out;
}

.detail-drawer :deep(.detail-panel) {
  position: static;
  min-height: 100%;
  box-sizing: border-box;
  border: 0;
  border-radius: 0;
  padding-top: 58px;
}

.detail-close-button {
  position: absolute;
  z-index: 1;
  top: 14px;
  right: 14px;
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  border: 1px solid #d1d5db;
  border-radius: 999px;
  background: #fff;
  color: #111827;
  padding: 0;
}

.tag-modal-backdrop {
  position: fixed;
  z-index: 20;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgb(17 24 39 / 55%);
  padding: 24px;
}

.tag-modal {
  position: relative;
  width: min(860px, 100%);
  max-height: min(92vh, 860px);
  overflow: auto;
}

.tag-modal :deep(.tag-panel) {
  padding-top: 58px;
}

.tag-close-button {
  position: absolute;
  z-index: 1;
  top: 14px;
  right: 14px;
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  border: 1px solid #d1d5db;
  border-radius: 999px;
  background: #fff;
  color: #111827;
  padding: 0;
}

@keyframes drawer-in {
  from {
    transform: translateX(32px);
  }

  to {
    transform: translateX(0);
  }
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

.secondary-button {
  background: #1f2937;
}

.error-message,
.success-message {
  margin-bottom: 0;
  font-weight: 700;
}

.error-message {
  color: #dc2626;
}

.success-message {
  color: #047857;
}

@media (max-width: 980px) {
  .page-header {
    align-items: stretch;
    flex-direction: column;
  }

  .page-actions {
    justify-content: flex-start;
  }
}
</style>
