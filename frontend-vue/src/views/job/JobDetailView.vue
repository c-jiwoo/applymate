<script setup>
const props = defineProps({
  jobId: {
    type: String,
    required: true,
  },
})

const job = {
  companyName: 'LG CNS',
  title: 'DX Engineer 신입 채용',
  location: '서울',
  deadline: '2026-07-05',
  description: '금융, 공공, 클라우드, AI 기반의 DX 프로젝트를 수행합니다.',
}
</script>

<template>
  <section>
    <RouterLink to="/jobs">← 목록으로</RouterLink>

    <h1>{{ job.title }}</h1>
    <p>공고 ID: {{ props.jobId }}</p>

    <div class="info">
      <p><strong>기업명</strong> {{ job.companyName }}</p>
      <p><strong>근무지</strong> {{ job.location }}</p>
      <p><strong>마감일</strong> {{ job.deadline }}</p>
    </div>

    <hr />

    <p>{{ job.description }}</p>
  </section>
</template>

<style scoped>
.info {
  margin: 24px 0;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 12px;
}
</style>
