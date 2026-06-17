<script setup>
const experiences = [
  {
    experienceId: 1,
    title: 'ApplyMate 최종 프로젝트',
    organization: 'SSAFY',
    type: 'PROJECT',
    period: '2026.05 ~ 진행중',
  },
]
</script>

<template>
  <section>
    <div class="page-header">
      <h1>경험 관리</h1>
      <button type="button">경험 추가</button>
    </div>

    <div class="experience-list">
      <article
        v-for="experience in experiences"
        :key="experience.experienceId"
        class="experience-card"
      >
        <strong>{{ experience.type }}</strong>
        <h2>{{ experience.title }}</h2>
        <p>{{ experience.organization }}</p>
        <p>{{ experience.period }}</p>
      </article>
    </div>
  </section>
</template>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.experience-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.experience-card {
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 12px;
}
</style>
