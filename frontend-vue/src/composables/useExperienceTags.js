import { reactive, ref } from 'vue'
import {
  createExperienceTag,
  deleteExperienceTag,
  fetchExperienceTags,
  updateExperienceTag,
} from '@/api/experience'
import { useConfirm } from '@/composables/useConfirm'

const getErrorMessage = (error, fallbackMessage) =>
  error.response?.data?.message || fallbackMessage

export const useExperienceTags = () => {
  const { confirmation, confirm, confirmAction, cancelConfirm } = useConfirm()
  const tags = ref([])
  const editingTagId = ref(null)
  const isSavingTag = ref(false)
  const isDeletingTag = ref(false)
  const errorMessage = ref('')
  const successMessage = ref('')

  const tagForm = reactive({
    tagName: '',
  })

  const loadTags = async () => {
    errorMessage.value = ''

    try {
      tags.value = await fetchExperienceTags()
    } catch (error) {
      errorMessage.value = getErrorMessage(
        error,
        '태그 정보를 불러오지 못했습니다.',
      )
    }
  }

  const resetTagForm = () => {
    editingTagId.value = null
    tagForm.tagName = ''
  }

  const startTagEdit = (tag) => {
    editingTagId.value = tag.tagId
    tagForm.tagName = tag.tagName
    successMessage.value = ''
    errorMessage.value = ''
  }

  const saveTag = async () => {
    errorMessage.value = ''
    successMessage.value = ''
    isSavingTag.value = true

    try {
      if (editingTagId.value) {
        await updateExperienceTag(editingTagId.value, {
          tagName: tagForm.tagName,
        })
        successMessage.value = '태그가 수정되었습니다.'
      } else {
        await createExperienceTag({
          tagName: tagForm.tagName,
        })
        successMessage.value = '태그가 등록되었습니다.'
      }

      resetTagForm()
      await loadTags()
    } catch (error) {
      errorMessage.value = getErrorMessage(
        error,
        '태그 저장에 실패했습니다.',
      )
    } finally {
      isSavingTag.value = false
    }
  }

  const removeTag = async (tagId) => {
    const confirmed = await confirm({
      title: '태그 삭제',
      message: '선택한 태그를 삭제하시겠습니까?',
      confirmText: '삭제',
      danger: true,
    })

    if (!confirmed) return false

    errorMessage.value = ''
    successMessage.value = ''
    isDeletingTag.value = true

    try {
      await deleteExperienceTag(tagId)
      await loadTags()
      successMessage.value = '태그가 삭제되었습니다.'
      return true
    } catch (error) {
      errorMessage.value = getErrorMessage(
        error,
        '태그 삭제에 실패했습니다.',
      )
      return false
    } finally {
      isDeletingTag.value = false
    }
  }

  return {
    tags,
    editingTagId,
    isSavingTag,
    isDeletingTag,
    errorMessage,
    successMessage,
    tagForm,
    confirmation,
    confirmAction,
    cancelConfirm,
    loadTags,
    resetTagForm,
    startTagEdit,
    saveTag,
    removeTag,
  }
}
