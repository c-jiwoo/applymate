<script setup>
import { formatPeriod, getTypeLabel } from '@/constants/experience'

defineProps({
  experience: {
    type: Object,
    required: true,
  },
  selected: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['select'])
</script>

<template>
  <button
    class="experience-card"
    :class="{ active: selected }"
    type="button"
    @click="$emit('select', experience)"
  >
    <span class="type-badge">
      {{ getTypeLabel(experience.experienceType) }}
    </span>
    <strong>{{ experience.title }}</strong>
    <span>{{ experience.organization }}</span>
    <small>{{ formatPeriod(experience) }}</small>
    <span v-if="experience.tags?.length" class="tag-count">
      태그 {{ experience.tags.length }}개
    </span>
  </button>
</template>

<style scoped>
.experience-card {
  display: flex;
  min-height: 170px;
  flex-direction: column;
  align-items: flex-start;
  justify-content: flex-start;
  gap: 8px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  color: inherit;
  padding: 16px;
  text-align: left;
}

.experience-card.active {
  border-color: #2563eb;
  background: #eff6ff;
}

.experience-card strong {
  font-size: 18px;
  line-height: 1.35;
}

.experience-card span,
.experience-card small {
  color: #6b7280;
}

.type-badge,
.tag-count {
  border-radius: 999px;
  background: #e0f2fe;
  color: #0369a1;
  font-size: 13px;
  font-weight: 700;
  padding: 4px 8px;
}

.tag-count {
  margin-top: auto;
}
</style>
