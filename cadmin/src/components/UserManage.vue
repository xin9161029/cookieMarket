<template>
  <div class="manage-page">
    <div class="search-bar">
      <el-input v-model="searchName" placeholder="搜索用户名" style="width: 200px" />
      <el-button type="primary" @click="loadUsers">搜索</el-button>
    </div>

    <el-table :data="userList" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="address" label="地址" width="250">
        <template #default="scope">
          <div v-if="scope.row.address" class="address-list">
            <template v-if="parseAddress(scope.row.address).length > 0">
              <div v-for="(addr, idx) in parseAddress(scope.row.address)" :key="idx" class="address-item">
                <span>{{ addr.name }} {{ addr.phone }}</span>
                <span class="address-detail">{{ addr.detail }}</span>
              </div>
            </template>
            <span v-else class="empty-address">{{ scope.row.address }}</span>
          </div>
          <span v-else class="empty-address">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="isadmin" label="管理员" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.isadmin ? 'danger' : 'info'">{{ scope.row.isadmin ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isvalidate" label="已验证" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.isvalidate ? 'success' : 'warning'">{{ scope.row.isvalidate ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" size="small" @click="toggleAdmin(scope.row)">
            {{ scope.row.isadmin ? '取消管理员' : '设为管理员' }}
          </el-button>
          <el-button type="danger" size="small" @click="deleteUser(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
/**
 * 用户管理组件 - UserManage.vue
 * 功能：管理用户列表，支持搜索、切换管理员身份、删除用户
 */
import { ref, onMounted } from 'vue'
import axios from '../axios'

// 用户列表
const userList = ref([])
// 搜索关键词（支持用户名和姓名）
const searchName = ref('')

/**
 * 解析用户地址数据
 * 兼容JSON数组格式和普通字符串格式
 * @param {string} address - 地址数据
 * @returns {Array} 地址对象数组
 */
const parseAddress = (address) => {
  if (!address) return []
  try {
    const parsed = JSON.parse(address)
    if (Array.isArray(parsed)) {
      return parsed
    }
    return [{ detail: address }]
  } catch (e) {
    return [{ detail: address }]
  }
}

/**
 * 加载用户列表
 * 支持按用户名或姓名搜索
 */
const loadUsers = () => {
  axios.get('/admin/users').then(res => {
    if (res.data.code === 200) {
      let users = res.data.data || []
      if (searchName.value) {
        users = users.filter(u => u.username.includes(searchName.value) || u.name.includes(searchName.value))
      }
      userList.value = users
    }
  }).catch(err => {
    console.log(err)
  })
}

/**
 * 切换用户管理员身份
 * @param {object} row - 用户行数据
 */
const toggleAdmin = (row) => {
  axios.post('/admin/toggleAdmin', { id: row.id }).then(res => {
    if (res.data.code === 200) {
      alert('操作成功')
      loadUsers()
    } else {
      alert(res.data.msg)
    }
  }).catch(err => {
    console.log(err)
    alert('操作失败')
  })
}

/**
 * 删除用户
 * 确认后调用后端接口删除用户
 * @param {object} row - 用户行数据
 */
const deleteUser = (row) => {
  if (confirm(`确定删除用户 "${row.username}" 吗？`)) {
    axios.post('/admin/deleteUser', { id: row.id }).then(res => {
      if (res.data.code === 200) {
        alert('删除成功')
        loadUsers()
      } else {
        alert(res.data.msg)
      }
    }).catch(err => {
      console.log(err)
      alert('删除失败')
    })
  }
}

/**
 * 组件挂载时加载用户列表
 */
onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.manage-page {
  padding: 20px;
}

.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.address-item {
  font-size: 12px;
  line-height: 1.4;
}

.address-detail {
  display: block;
  color: #999;
  font-size: 11px;
}

.empty-address {
  color: #999;
  font-size: 12px;
}
</style>