<template>
  <div class="manage-page">
    <div class="search-bar">
      <el-input v-model="searchGoods" placeholder="搜索商品名称" style="width: 200px" />
      <el-button type="primary" @click="loadReviews">搜索</el-button>
    </div>

    <el-table :data="reviewList" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="userName" label="用户名" />
      <el-table-column prop="goodsName" label="商品名称" />
      <el-table-column prop="score" label="评分" width="80">
        <template #default="scope">
          <el-rate v-model="scope.row.score" disabled :colors="['#F56C6C', '#E6A23C', '#409EFF']" />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
      <el-table-column prop="createTime" label="评价时间" width="160" />
      <el-table-column prop="likeCount" label="点赞数" width="80" />
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button type="danger" size="small" @click="deleteReview(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from '../axios'

const reviewList = ref([])
const searchGoods = ref('')

const loadReviews = () => {
  axios.get('/review/list').then(res => {
    let reviews = res.data || []
    if (searchGoods.value) {
      reviews = reviews.filter(r => r.goodsName.includes(searchGoods.value))
    }
    reviewList.value = reviews
  }).catch(err => {
    console.log(err)
  })
}

const deleteReview = (row) => {
  if (confirm(`确定删除评价吗？`)) {
    axios.post('/review/delete', { id: row.id }).then(res => {
      if (res.data.code === 200) {
        alert('删除成功')
        loadReviews()
      } else {
        alert(res.data.msg)
      }
    }).catch(err => {
      console.log(err)
      alert('删除失败')
    })
  }
}

onMounted(() => {
  loadReviews()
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
</style>