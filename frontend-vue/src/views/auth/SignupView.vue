<script setup>
import { reactive } from 'vue'

const form = reactive({
  loginId: '',
  password: '',
  name: '',
  email: '',
})

const handleSubmit = () => {
  console.log('회원가입 폼:', form)
  alert('아직 API 연결 전입니다.')
}
</script>

<template>
  <section class="signup-page">
    <h1>회원가입</h1>

    <form class="form" @submit.prevent="handleSubmit">
      <label>
        아이디
        <input v-model="form.loginId" type="text" />
      </label>

      <label>
        비밀번호
        <input v-model="form.password" type="password" />
      </label>

      <label>
        이름
        <input v-model="form.name" type="text" />
      </label>

      <label>
        이메일
        <input v-model="form.email" type="email" />
      </label>

      <button type="submit">가입하기</button>
    </form>
  </section>
</template>

<style scoped>
.signup-page {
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

input,
button {
  padding: 10px;
}
</style>
