<template>
  <main class="auth-page" lang="zh-CN">
    <section class="auth-card" aria-labelledby="auth-title">
      <div class="brand-panel">
        <div class="brand"><el-icon aria-hidden="true"><Box /></el-icon> WMS</div>
        <div class="parcel" aria-hidden="true"><i></i></div>
        <div class="brand-caption">
          <span lang="en">Smart Warehouse Management System</span>
          <strong>智慧仓储管理系统</strong>
        </div>
      </div>

      <div class="form-panel">
        <h1 id="auth-title">账号登录</h1>
        <el-form ref="loginRef" :model="loginForm" :rules="credentialRules"
                 label-position="top" size="large" novalidate @submit.prevent="handleLogin">
          <el-form-item label="用户名" prop="username" for="username">
            <el-input
              v-model="loginForm.username"
              id="username"
              name="username"
              type="text"
              autocomplete="username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              required
            />
          </el-form-item>
          <el-form-item label="密码" prop="password" for="password">
            <el-input
              v-model="loginForm.password"
              id="password"
              name="password"
              type="password"
              autocomplete="current-password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              required
            />
          </el-form-item>
          <el-button class="submit-button"
                     type="primary"
                     native-type="submit"
                     :loading="loading"
          >登录
          </el-button>
        </el-form>
        <p class="switch-page">请联系管理员开通账号及分配菜单权限</p>
      </div>
    </section>
  </main>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Box, User, Lock } from '@element-plus/icons-vue'
import { credentialRules, submitCredentials } from '@/api/auth'

const router = useRouter()
const loginRef = ref()
const loading = ref(false)
const loginForm = ref({
  username: '',
  password: '',
})

async function handleLogin() {
  if (loading.value) return
  loading.value = true
  try {
    if (!await loginRef.value.validate().catch(() => false)) return
    await submitCredentials('/sessions', loginForm.value)
    await router.replace('/index')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

</script>

<style scoped>
.auth-page {
  --ink: #182f31;
  --accent: #176958;
  box-sizing: border-box;
  min-height: 100vh;
  min-height: 100svh;
  display: grid;
  place-items: center;
  padding: 32px;
  background: #eff2ec;
  color: var(--ink);
  font-family: "DM Sans", "Microsoft YaHei", sans-serif;
}

.auth-card {
  width: min(100%, 920px);
  min-height: 540px;
  display: grid;
  grid-template-columns: 0.88fr 1fr;
  overflow: hidden;
  border: 1px solid #d7ded7;
  border-radius: 20px;
  background: white;
  box-shadow: 0 16px 52px #16362a12;
}

.brand-panel {
  position: relative;
  isolation: isolate;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 38px;
  color: #f5f9ea;
  background-color: #183e37;
  background-image: linear-gradient(#c8ddbe0d 1px, transparent 1px),
    linear-gradient(90deg, #c8ddbe0d 1px, transparent 1px);
  background-size: 30px 30px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 22px;
  font-weight: 750;
  letter-spacing: 0.06em;
}

.brand .el-icon {
  color: #dded96;
  font-size: 30px;
}

/* Three faces and a strip of tape form the carton illustration. */
.parcel {
  position: absolute;
  top: 46%;
  left: 50%;
  width: 46%;
  aspect-ratio: 1;
  transform: translate(-50%, -50%);
  background: #deeb9a;
  clip-path: polygon(50% 0, 100% 24%, 100% 75%, 50% 100%, 0 75%, 0 24%);
}

.parcel::before, .parcel::after, .parcel i {
  content: "";
  position: absolute;
  inset: 0;
}

.parcel::before {
  background: #adc877;
  clip-path: polygon(0 24%, 50% 48%, 50% 100%, 0 75%);
}

.parcel::after {
  background: #769d64;
  clip-path: polygon(50% 48%, 100% 24%, 100% 75%, 50% 100%);
}

.parcel i {
  z-index: 1;
  background: #f5f0cc;
  clip-path: polygon(17% 16%, 29% 10%, 79% 34%, 79% 52%, 67% 58%, 67% 40%);
}

.brand-caption span {
  display: block;
  margin-bottom: 8px;
  font-size: 12px;
  color: #d2dfce;
  letter-spacing: 0.06em;
}

.brand-caption strong {
  font-size: clamp(24px, 3vw, 36px);
  letter-spacing: 0.06em;
}

.form-panel {
  align-self: center;
  min-width: 0;
  padding: 48px clamp(28px, 5vw, 64px);
  --el-color-primary: var(--accent);
  --el-color-primary-light-3: #287963;
  --el-color-primary-dark-2: #125346;
}

h1 {
  margin: 0 0 32px;
  font-size: 29px;
  line-height: 1.35;
}

.form-panel :deep(.el-form-item__label) {
  color: var(--ink);
  font-weight: 600;
}

.form-panel :deep(.el-input__wrapper) {
  min-height: 44px;
  border-radius: 8px;
}

.submit-button {
  width: 100%;
  min-height: 44px;
  margin-top: 6px;
  border-radius: 8px;
  font-weight: 600;
}

.switch-page {
  margin: 24px 0 0;
  text-align: center;
  color: #596a66;
  font-size: 14px;
}

.switch-page a {
  margin-inline-start: 4px;
  color: var(--accent);
  font-weight: 600;
  text-underline-offset: 4px;
}

@media (max-width: 680px) {
  .auth-page { padding: 16px; }
  .auth-card { grid-template-columns: 1fr; min-height: auto; max-width: 440px; }
  .brand-panel { padding: 20px 24px; }
  .brand-caption { margin-top: 12px; }
  .brand-caption span { display: none; }
  .brand-caption strong { font-size: 18px; }
  .parcel { width: 64px; top: 50%; left: auto; right: 26px; transform: translateY(-50%); }
  .form-panel { padding: 28px 24px; }
  h1 { margin-bottom: 24px; font-size: 25px; }
}
</style>
