<script setup>
const jobs = [
  {
    jobId: 1,
    companyName: '삼성전자',
    title: '백엔드 개발자 채용',
    location: '서울',
    deadline: '2026-06-30',
  },
  {
    jobId: 2,
    companyName: 'LG CNS',
    title: 'DX Engineer 신입 채용',
    location: '서울',
    deadline: '2026-07-05',
  },
  {
    jobId: 3,
    companyName: '카카오페이',
    title: '서버 개발자 채용',
    location: '성남',
    deadline: '2026-07-10',
  },
]
</script>

<template>
  <section>
    <h1>채용공고</h1>

    <div class="job-list">
      <RouterLink v-for="job in jobs" :key="job.jobId" :to="`/jobs/${job.jobId}`" class="job-card">
        <strong>{{ job.companyName }}</strong>
        <h2>{{ job.title }}</h2>
        <p>{{ job.location }} · 마감일 {{ job.deadline }}</p>
      </RouterLink>
    </div>
  </section>
</template>

<style scoped>
.job-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.job-card {
  display: block;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 12px;
  text-decoration: none;
  color: #222;
}

.job-card:hover {
  background-color: #f8f8f8;
}

h2 {
  margin: 8px 0;
}
</style>
