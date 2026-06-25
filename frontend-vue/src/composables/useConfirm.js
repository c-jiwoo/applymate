import { reactive } from 'vue'

export const useConfirm = () => {
  let resolveConfirm = null

  const confirmation = reactive({
    open: false,
    title: '확인',
    message: '',
    confirmText: '확인',
    cancelText: '취소',
    danger: false,
  })

  const confirm = ({
    title = '확인',
    message,
    confirmText = '확인',
    cancelText = '취소',
    danger = false,
  }) =>
    new Promise((resolve) => {
      resolveConfirm = resolve
      confirmation.title = title
      confirmation.message = message
      confirmation.confirmText = confirmText
      confirmation.cancelText = cancelText
      confirmation.danger = danger
      confirmation.open = true
    })

  const closeConfirm = (result = false) => {
    confirmation.open = false
    confirmation.title = '확인'
    confirmation.message = ''
    confirmation.confirmText = '확인'
    confirmation.cancelText = '취소'
    confirmation.danger = false

    if (resolveConfirm) {
      resolveConfirm(result)
      resolveConfirm = null
    }
  }

  return {
    confirmation,
    confirm,
    confirmAction: () => closeConfirm(true),
    cancelConfirm: () => closeConfirm(false),
  }
}

export default useConfirm
