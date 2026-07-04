<template>
  <el-menu
      :default-active="activeIndex2"
      class="el-menu-demo"
      mode="horizontal"
      background-color="#D2691E"
      text-color="#fff"
      active-text-color="#FFD700"
      @select="handleSelect"
      :menu-align-right="true"
  >
    <el-menu-item index="0">
      <span class="logo-text">🎂 Sweet Cake</span>
    </el-menu-item>
    <el-menu-item index="1">
      <router-link to="/" style="text-decoration: none">首页</router-link>
    </el-menu-item>
    <el-menu-item index="2">
      <router-link to="/groupbuy" style="text-decoration: none">🎁 蛋糕拼团</router-link>
    </el-menu-item>
    <el-menu-item index="custom">
      <router-link to="/cakecustom" style="text-decoration: none">🎂 蛋糕定制</router-link>
    </el-menu-item>

    <el-menu-item index="7" class="cart" @click="toCart()">🛒 购物车</el-menu-item>
    <el-menu-item index="8" class="cart" @click="toOrder()">📋 我的订单</el-menu-item>
    <el-menu-item index="9">
      <router-link to="/review" style="text-decoration: none">⭐ 商品评价</router-link>
    </el-menu-item>
    <el-menu-item index="6" class="personal" @click="toPersonal()">👤 个人中心</el-menu-item>

    <el-menu-item index="4" class="reg" v-if="!token">
      <router-link to="/register" style="text-decoration: none">注册</router-link>
    </el-menu-item>
    <el-menu-item index="5" class="login" v-if="!token">
      <router-link to="/login" style="text-decoration: none">登录</router-link>
    </el-menu-item>

    <el-sub-menu index="10" class="login" v-if="token">
      <template #title>{{ userName }}，欢迎你</template>
      <el-menu-item index="logout" @click="logout">退出登录</el-menu-item>
    </el-sub-menu>
  </el-menu>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from "vue-router"

const activeIndex2 = ref('1')
const router = useRouter()
const userName = ref(JSON.parse(localStorage.getItem('user'))?.userName)
const userId = ref(JSON.parse(localStorage.getItem('user'))?.id)
const token = ref(localStorage.getItem('token'))

const handleSelect = (index) => {
  console.log(index)
}

const toCart = () => {
  if (userName.value == null) {
    alert("请先登录！")
  } else {
    router.push({ path: '/cart' })
  }
}

const toOrder = () => {
  if (userName.value == null) {
    alert("请先登录！")
  } else {
    router.push({ path: '/order' })
  }
}

const logout = () => {
  location.reload()
  window.localStorage.clear()
  router.push({ path: '/' })
}

const toPersonal = () => {
  router.push({ path: '/usercenter', query: { userId: userId.value } })
}
</script>

<style scoped>
.el-menu-demo::after {
  content: "";
  display: table;
  clear: both;
}
* {
  margin: 0;
  padding: 0;
}
.logo-text {
  font-size: 22px;
  font-weight: bold;
  color: #fff;
  white-space: nowrap;
}
.menu-wrapper {
  display: flex;
  justify-content: flex-end;
}
</style>
