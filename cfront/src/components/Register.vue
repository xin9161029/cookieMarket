<template>
  <div class="register-page">
    <div class="register-card">
      <h2>🎂 用户注册</h2>
      <el-form :model="form" label-width="0">
        <el-form-item>
          <el-input v-model="form.userName" placeholder="请输入用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.email" placeholder="请输入邮箱" prefix-icon="Message" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.phone" placeholder="请输入手机号" prefix-icon="Phone" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" size="large" style="width: 100%" @click="handleRegister">注 册</el-button>
        </el-form-item>
      </el-form>
      <p class="login-link">
        已有账号？<router-link to="/login">去登录</router-link>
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
  password: '',
  email: '',
  phone: ''
})

const handleRegister = () => {
  console.log('注册表单数据:', JSON.stringify(form, null, 2))
  console.log('发送请求地址:', '/register')
  axios.post('/register', form, {
    headers: { 'Content-Type': 'application/json' }
  }).then(res => {
    console.log('注册响应:', res)
    if (res.data.code === 200) {
      if (res.data.data && res.data.data.token) {
        localStorage.setItem('token', res.data.data.token)
        localStorage.setItem('user', JSON.stringify(res.data.data))
      }
      alert('注册成功！请完善个人信息')
      router.push('/usercenter')
    } else {
      alert(res.data.msg)
    }
  }).catch(err => {
    console.error('注册失败:', err)
    if (err.response) {
      alert('注册失败：' + err.response.data?.msg || err.response.statusText)
    } else if (err.request) {
      alert('注册失败：无法连接服务器，请检查后端服务是否启动')
    } else {
      alert('注册失败：' + err.message)
    }
  })
}
</script>

<style scoped lang="less">
.register-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;

  .register-card {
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

    .login-link {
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
