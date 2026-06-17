<template>
  <section>
    <h1>취업 준비 데이터를 한 곳에서 관리하세요</h1>
    <p>ApplyMate는 채용공고, 경험, 자기소개서, 지원 일정 관리를 도와주는 서비스입니다.</p>

    <div class="actions">
      <RouterLink to="/jobs">채용공고 보러가기</RouterLink>
      <RouterLink to="/experiences">내 경험 관리하기</RouterLink>
    </div>
  </section>
</template>

<style scoped>
h1 {
  font-size: 36px;
  margin-bottom: 16px;
}

p {
  color: #555;
  margin-bottom: 24px;
}

.actions {
  display: flex;
  gap: 12px;
}
</style>
