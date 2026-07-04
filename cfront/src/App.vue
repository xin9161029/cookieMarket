<template>
  <div class="common-layout">
    <el-container>
      <el-header>
        <Header />
      </el-header>
      <el-main>
        <router-view></router-view>
      </el-main>
      <el-footer>
        <Footer />
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import Header from "./components/Header.vue"
import Footer from "./components/Footer.vue"
</script>

<style scoped lang="less">
.el-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  position: relative;
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.el-header {
  padding: 0;
  height: 60px;
}

.el-footer {
  padding: 0;
  height: 90px;
}

.el-main {
  flex: 1;
  overflow-y: auto;
}
</style>
