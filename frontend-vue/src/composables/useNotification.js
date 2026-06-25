import { reactive } from 'vue'

export const useNotification = () => {
  const notification = reactive({
    open: false,
    title: '알림',
    message: '',
  })

  const notify = (message, title = '알림') => {
    notification.title = title
    notification.message = message
    notification.open = true
  }

  const closeNotification = () => {
    notification.open = false
    notification.title = '알림'
    notification.message = ''
  }

  return {
    notification,
    notify,
    closeNotification,
  }
}

export default useNotification
