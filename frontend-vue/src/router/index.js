import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import LoginView from '@/views/auth/LoginView.vue'
import { useAuthStore } from '@/stores/auth.js'
import SignupView from '@/views/auth/SignupView.vue'
import JobListView from '@/views/job/JobListView.vue'
import JobDetailView from '@/views/job/JobDetailView.vue'
import ExperienceListView from '@/views/experience/ExperienceListView.vue'
import CoverLetterView from '@/views/coverLetter/CoverLetterView.vue'
import ResumeView from '@/views/resume/ResumeView.vue'
import MyPageView from '@/views/user/MyPageView.vue'
import FileView from '@/views/file/FileView.vue'
import AdminUserView from '@/views/admin/AdminUserView.vue'
import AdminJobView from '@/views/admin/AdminJobView.vue'
import ApplicationListView from '@/views/application/ApplicationListView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
    },
    {
      path: '/signup',
      name: 'signup',
      component: SignupView,
    },
    {
      path: '/jobs',
      name: 'job-list',
      component: JobListView,
    },
    {
      path: '/jobs/:jobId',
      name: 'job-detail',
      component: JobDetailView,
      props: true,
    },
    {
      path: '/experiences',
      name: 'experience-list',
      component: ExperienceListView,
      meta: { requiresAuth: true },
    },
    {
      path: '/cover-letters',
      name: 'cover-letter',
      component: CoverLetterView,
      meta: { requiresAuth: true },
    },
    {
      path: '/applications',
      name: 'application-list',
      component: ApplicationListView,
      meta: { requiresAuth: true },
    },
    {
      path: '/resumes',
      name: 'resume',
      component: ResumeView,
      meta: { requiresAuth: true },
    },
    {
      path: '/files',
      name: 'file',
      component: FileView,
      meta: { requiresAuth: true },
    },
    {
      path: '/mypage',
      name: 'mypage',
      component: MyPageView,
      meta: { requiresAuth: true },
    },
    {
      path: '/admin/users',
      name: 'admin-users',
      component: AdminUserView,
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/jobs',
      name: 'admin-jobs',
      component: AdminJobView,
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/jobs/:jobId',
      name: 'admin-job-detail',
      component: AdminJobView,
      meta: { requiresAuth: true, requiresAdmin: true },
      props: true,
    },
  ],
})

router.beforeEach((to) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return {
      name: 'login',
      query: { redirect: to.fullPath },
    }
  }

  if (to.meta.requiresAdmin && authStore.role !== 'ADMIN') {
    return { name: 'home' }
  }

  if (
    authStore.isLoggedIn &&
    (to.name === 'login' || to.name === 'signup')
  ) {
    return { name: 'home' }
  }
})

export default router
