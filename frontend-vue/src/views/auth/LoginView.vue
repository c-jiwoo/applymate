<script setup>
import { reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  loginId: '',
  password: '',
})

const handleSubmit = () => {
  // 지금은 API 연결 전이라 임시 로그인 처리
  authStore.login()

  const redirectPath = route.query.redirect || '/'
  router.push(redirectPath)
}
</script>

<template>
  <section class="login-page">
    <h1>로그인</h1>

    <form class="form" @submit.prevent="handleSubmit">
      <label>
        아이디
        <input v-model="form.loginId" type="text" placeholder="아이디를 입력하세요" />
      </label>

      <label>
        비밀번호
        <input v-model="form.password" type="password" placeholder="비밀번호를 입력하세요" />
      </label>

      <button type="submit">로그인</button>
    </form>
  </section>
</template>

<style scoped>
.login-page {
  max-width: 400px;
  margin: 0 auto;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

label {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

input {
  padding: 10px;
}

button {
  padding: 10px;
  cursor: pointer;
}
</style>
