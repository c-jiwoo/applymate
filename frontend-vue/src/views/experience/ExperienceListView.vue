<script setup>
import { computed, onMounted, ref } from 'vue'
import EvidenceManager from '@/components/common/EvidenceManager.vue'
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
  loadTags,
  resetTagForm,
  startTagEdit,
  saveTag,
  removeTag,
} = useExperienceTags()

const pageErrorMessage = computed(
  () => experienceErrorMessage.value || tagErrorMessage.value,
)
const pageSuccessMessage = computed(
  () => experienceSuccessMessage.value || tagSuccessMessage.value,
)

const availableFiles = ref([])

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
      <button type="button" @click="openCreateModal">경험 등록</button>
    </div>

    <p v-if="isLoading" class="status-message">경험 정보를 불러오는 중...</p>

    <div v-else class="page-stack">
      <p v-if="pageErrorMessage" class="error-message">
        {{ pageErrorMessage }}
      </p>

      <div class="experience-layout">
        <section class="list-panel">
          <div class="panel-header">
            <h2>경험 목록</h2>
            <span>{{ experiences.length }}개</span>
          </div>

          <p v-if="!experiences.length" class="empty-message">
            등록된 경험이 없습니다.
          </p>

          <div v-else class="card-grid">
            <ExperienceCard
              v-for="experience in sortedExperiences"
              :key="experience.experienceId"
              :experience="experience"
              :selected="experience.experienceId === selectedExperienceId"
              @select="selectExperience"
            />
          </div>
        </section>

        <ExperienceDetail
          :experience="selectedExperience"
          :is-deleting="isDeletingExperience"
          @edit="openEditModal"
          @delete="handleExperienceDelete"
        >
          <EvidenceManager
            v-if="selectedExperience"
            :files="selectedExperience.files || []"
            :available-files="availableFiles"
            default-file-type="EXPERIENCE_PROOF"
            @upload="handleEvidenceUpload"
            @connect="handleEvidenceConnect"
            @remove="handleEvidenceRemove"
            @download="handleEvidenceDownload"
          />
        </ExperienceDetail>
      </div>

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

.experience-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(360px, 0.85fr);
  gap: 24px;
  align-items: start;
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

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 14px;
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
  .experience-layout {
    grid-template-columns: 1fr;
  }

  .page-header {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
