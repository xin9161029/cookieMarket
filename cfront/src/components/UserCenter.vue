<template>
  <div class="user-page">
    <div class="user-card">
      <div class="avatar">👤</div>
      <h2>{{ user?.userName || '个人中心' }}</h2>

      <el-descriptions title="个人信息" :column="1" border v-if="!editing">
        <el-descriptions-item label="用户名">{{ user?.userName }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ user?.email || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ user?.phone || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ user?.name || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ user?.address || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="生日">{{ user?.birthday || '未设置' }}</el-descriptions-item>
      </el-descriptions>

      <el-form :model="form" label-width="80px" v-else>
        <el-form-item label="用户名">
          <el-input v-model="form.userName" disabled />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.name" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker v-model="form.birthday" type="date" placeholder="请选择生日" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" @click="handleSave">保存</el-button>
          <el-button @click="cancelEdit">取消</el-button>
        </el-form-item>
      </el-form>

      <el-button type="warning" style="margin-top: 20px" @click="editing = true" v-if="!editing">编辑个人信息</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import axios from '../axios'

const storedUser = JSON.parse(localStorage.getItem('user') || '{}')
const user = ref(storedUser)
const editing = ref(false)

const form = reactive({
  userName: storedUser.userName || '',
  email: storedUser.email || '',
  phone: storedUser.phone || '',
  name: storedUser.name || '',
  address: storedUser.address || '',
  birthday: storedUser.birthday || ''
})

const handleSave = () => {
  axios.post('/user/update', form).then(res => {
    if (res.data.code === 200) {
      const updated = { ...storedUser, ...form }
      localStorage.setItem('user', JSON.stringify(updated))
      user.value = updated
      editing.value = false
      alert('个人信息保存成功！')
    } else {
      alert(res.data.msg || '保存失败')
    }
  }).catch(() => {
    alert('网络错误，请稍后重试')
  })
}

const cancelEdit = () => {
  form.userName = storedUser.userName || ''
  form.email = storedUser.email || ''
  form.phone = storedUser.phone || ''
  form.name = storedUser.name || ''
  form.address = storedUser.address || ''
  form.birthday = storedUser.birthday || ''
  editing.value = false
}
</script>

<style scoped lang="less">
.user-page {
  display: flex;
  justify-content: center;

  .user-card {
    background: #fff;
    padding: 40px;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    width: 500px;
    text-align: center;

    .avatar {
      font-size: 64px;
      margin-bottom: 12px;
    }

    h2 {
      color: #D2691E;
      margin-bottom: 24px;
    }
  }
}
</style>
