<template>
  <div class="layout-container">
    <aside class="sidebar">
      <div class="logo">
        <span>🍰</span>
        <span>蛋糕商城</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="menu"
        router
      >
        <el-menu-item index="/goods">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><ShoppingCart /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/reviews">
          <el-icon><Message /></el-icon>
          <span>评价管理</span>
        </el-menu-item>
      </el-menu>
    </aside>

    <main class="main-content">
      <header class="header">
        <span class="title">{{ currentTitle }}</span>
        <el-button type="link" @click="handleLogout">退出登录</el-button>
      </header>
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Goods, ShoppingCart, User, Message } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => {
  const titles = {
    '/goods': '商品管理',
    '/orders': '订单管理',
    '/users': '用户管理',
    '/reviews': '评价管理'
  }
  return titles[route.path] || '管理后台'
})

const handleLogout = () => {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('admin')
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  display: flex;
  min-height: 100vh;
  background: #f5f5f5;
}

.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #333 0%, #222 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
}

.logo {
  padding: 20px;
  text-align: center;
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid #444;
}

.menu {
  flex: 1;
  border-right: none;
  background: transparent;
}

.menu :deep(.el-menu-item) {
  color: #fff;
  background: transparent;
}

.menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1);
}

.menu :deep(.el-menu-item.is-active) {
  background: #D2691E;
  color: #fff;
}

.menu :deep(.el-menu-item .el-icon) {
  color: #fff;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #eee;
}

.header .title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}
</style>