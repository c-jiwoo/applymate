import { computed, reactive, ref } from 'vue'
import {
  addExperienceTag,
  createExperience,
  deleteExperience,
  fetchExperiences,
  removeExperienceTag,
  updateExperience,
} from '@/api/experience'
import { useConfirm } from '@/composables/useConfirm'
import { getExperienceTagIds } from '@/constants/experience'

const getErrorMessage = (error, fallbackMessage) =>
  error.response?.data?.message || fallbackMessage

export const useExperiences = () => {
  const { confirmation, confirm, confirmAction, cancelConfirm } = useConfirm()
  const experiences = ref([])
  const selectedExperienceId = ref(null)
  const editingExperienceId = ref(null)
  const isLoading = ref(true)
  const isExperienceModalOpen = ref(false)
  const isSavingExperience = ref(false)
  const isDeletingExperience = ref(false)
  const errorMessage = ref('')
  const successMessage = ref('')

  const experienceForm = reactive({
    title: '',
    organization: '',
    experienceType: 'PROJECT',
    role: '',
    startDate: '',
    endDate: '',
    ongoing: false,
    description: '',
    achievement: '',
    techStack: '',
    tagIds: [],
  })

  const selectedExperience = computed(() =>
    experiences.value.find(
      (experience) => experience.experienceId === selectedExperienceId.value,
    ),
  )
  const isEditingExperience = computed(() => Boolean(editingExperienceId.value))
  const sortedExperiences = computed(() =>
    [...experiences.value].sort((a, b) => {
      const aDate = a.startDate || ''
      const bDate = b.startDate || ''

      return bDate.localeCompare(aDate)
    }),
  )

  const buildExperiencePayload = () => ({
    title: experienceForm.title,
    organization: experienceForm.organization,
    experienceType: experienceForm.experienceType,
    role: experienceForm.role || null,
    startDate: experienceForm.startDate || null,
    endDate: experienceForm.ongoing ? null : experienceForm.endDate || null,
    ongoing: experienceForm.ongoing,
    description: experienceForm.description || null,
    achievement: experienceForm.achievement || null,
    techStack: experienceForm.techStack || null,
  })

  const loadExperiences = async ({ useLoading = true } = {}) => {
    errorMessage.value = ''
    if (useLoading) isLoading.value = true

    try {
      experiences.value = await fetchExperiences()
    } catch (error) {
      errorMessage.value = getErrorMessage(
        error,
        '경험 관리 정보를 불러오지 못했습니다.',
      )
    } finally {
      if (useLoading) isLoading.value = false
    }
  }

  const resetExperienceForm = () => {
    editingExperienceId.value = null
    experienceForm.title = ''
    experienceForm.organization = ''
    experienceForm.experienceType = 'PROJECT'
    experienceForm.role = ''
    experienceForm.startDate = ''
    experienceForm.endDate = ''
    experienceForm.ongoing = false
    experienceForm.description = ''
    experienceForm.achievement = ''
    experienceForm.techStack = ''
    experienceForm.tagIds = []
  }

  const fillExperienceForm = (experience) => {
    editingExperienceId.value = experience.experienceId
    experienceForm.title = experience.title || ''
    experienceForm.organization = experience.organization || ''
    experienceForm.experienceType = experience.experienceType || 'PROJECT'
    experienceForm.role = experience.role || ''
    experienceForm.startDate = experience.startDate || ''
    experienceForm.endDate = experience.endDate || ''
    experienceForm.ongoing = Boolean(experience.ongoing)
    experienceForm.description = experience.description || ''
    experienceForm.achievement = experience.achievement || ''
    experienceForm.techStack = experience.techStack || ''
    experienceForm.tagIds = getExperienceTagIds(experience)
  }

  const selectExperience = (experience) => {
    selectedExperienceId.value = experience.experienceId
    errorMessage.value = ''
    successMessage.value = ''
  }

  const openCreateModal = () => {
    resetExperienceForm()
    errorMessage.value = ''
    successMessage.value = ''
    isExperienceModalOpen.value = true
  }

  const openEditModal = (experience) => {
    if (!experience) return

    fillExperienceForm(experience)
    errorMessage.value = ''
    successMessage.value = ''
    isExperienceModalOpen.value = true
  }

  const closeExperienceModal = () => {
    isExperienceModalOpen.value = false
    resetExperienceForm()
  }

  const syncExperienceTags = async (experienceId, previousTagIds = []) => {
    const nextTagIds = experienceForm.tagIds.map(Number)
    const tagsToAdd = nextTagIds.filter(
      (tagId) => !previousTagIds.includes(tagId),
    )
    const tagsToRemove = previousTagIds.filter(
      (tagId) => !nextTagIds.includes(tagId),
    )

    await Promise.all([
      ...tagsToAdd.map((tagId) => addExperienceTag(experienceId, tagId)),
      ...tagsToRemove.map((tagId) => removeExperienceTag(experienceId, tagId)),
    ])
  }

  const saveExperience = async () => {
    errorMessage.value = ''
    successMessage.value = ''
    isSavingExperience.value = true

    try {
      const payload = buildExperiencePayload()

      if (isEditingExperience.value) {
        const originalExperience = experiences.value.find(
          (experience) => experience.experienceId === editingExperienceId.value,
        )

        await updateExperience(editingExperienceId.value, payload)
        await syncExperienceTags(
          editingExperienceId.value,
          getExperienceTagIds(originalExperience),
        )
        selectedExperienceId.value = editingExperienceId.value
        successMessage.value = '경험이 수정되었습니다.'
      } else {
        const response = await createExperience(payload)
        const experienceId = Number(
          response?.experienceId ?? response?.id ?? response,
        )

        await syncExperienceTags(experienceId)
        selectedExperienceId.value = experienceId
        successMessage.value = '경험이 등록되었습니다.'
      }

      await loadExperiences({ useLoading: false })
      closeExperienceModal()
    } catch (error) {
      errorMessage.value = getErrorMessage(
        error,
        '경험 저장에 실패했습니다.',
      )
    } finally {
      isSavingExperience.value = false
    }
  }

  const removeExperience = async (experienceId) => {
    const confirmed = await confirm({
      title: '경험 삭제',
      message: '선택한 경험을 삭제하시겠습니까?',
      confirmText: '삭제',
      danger: true,
    })

    if (!confirmed) return

    errorMessage.value = ''
    successMessage.value = ''
    isDeletingExperience.value = true

    try {
      await deleteExperience(experienceId)
      await loadExperiences({ useLoading: false })

      selectedExperienceId.value = null
      successMessage.value = '경험이 삭제되었습니다.'
    } catch (error) {
      errorMessage.value = getErrorMessage(
        error,
        '경험 삭제에 실패했습니다.',
      )
    } finally {
      isDeletingExperience.value = false
    }
  }

  return {
    experiences,
    selectedExperienceId,
    editingExperienceId,
    isLoading,
    isExperienceModalOpen,
    isSavingExperience,
    isDeletingExperience,
    errorMessage,
    successMessage,
    experienceForm,
    selectedExperience,
    isEditingExperience,
    sortedExperiences,
    confirmation,
    confirmAction,
    cancelConfirm,
    loadExperiences,
    selectExperience,
    openCreateModal,
    openEditModal,
    closeExperienceModal,
    saveExperience,
    removeExperience,
  }
}
