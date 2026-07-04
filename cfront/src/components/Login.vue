<template>
  <div class="login-page">
    <div class="login-card">
      <h2>🎂 用户登录</h2>
      <el-form :model="form" label-width="0">
        <el-form-item>
          <el-input v-model="form.userName" placeholder="请输入用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" size="large" style="width: 100%" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>
      <p class="register-link">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import axios from '../axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const form = reactive({
  userName: '',
  password: ''
})

const handleLogin = () => {
  axios.post('/login', form).then(res => {
    if (res.data.code === 200) {
      localStorage.setItem('token', res.data.data.token)
      localStorage.setItem('user', JSON.stringify(res.data.data))
      alert('登录成功！')
      router.push('/')
    } else {
      alert(res.data.msg)
    }
  })
}
</script>


<style scoped lang="less">
.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;

  .login-card {
    background: #fff;
    padding: 40px;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    width: 400px;

    h2 {
      text-align: center;
      color: #D2691E;
      margin-bottom: 30px;
      font-size: 24px;
    }

    .register-link {
      text-align: center;
      color: #999;
      font-size: 14px;

      a {
        color: #D2691E;
        text-decoration: none;
        font-weight: bold;
      }
    }
  }
}
</style>
