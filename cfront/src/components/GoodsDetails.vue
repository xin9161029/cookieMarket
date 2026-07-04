<template>
  <div class="detail-page">
    <div class="detail-card" v-if="goods">
      <div class="detail-img">
        <img :src="goods.img" :alt="goods.goodsName" />
      </div>
      <div class="detail-info">
        <h2>{{ goods.goodsName }}</h2>
        <p class="price">¥ {{ goods.price }}</p>
        <p class="desc">{{ goods.description }}</p>
        <el-button type="warning" size="large" @click="addToCart">🛒 加入购物车</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from '../axios'

const route = useRoute()
const router = useRouter()
const goods = ref(null)

onMounted(() => {
  const id = route.query.id
  axios.get('/goods/' + id).then(res => {
    goods.value = res.data
  })
})

const addToCart = () => {
  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录！')
    router.push('/login')
    return
  }
  axios.post('/cart/add', { goodsId: goods.value.id, count: 1 }).then(res => {
    if (res.data.code === 200) {
      alert('已加入购物车！')
    }
  })
}
</script>

<style scoped lang="less">
.detail-page {
  .detail-card {
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    display: flex;
    overflow: hidden;

    .detail-img {
      width: 400px;
      min-height: 400px;
      background: #FFF5EE;
      display: flex;
      align-items: center;
      justify-content: center;

      img {
        max-width: 100%;
        max-height: 100%;
      }
    }

    .detail-info {
      flex: 1;
      padding: 40px;

      h2 {
        font-size: 28px;
        color: #333;
        margin-bottom: 16px;
      }

      .price {
        font-size: 32px;
        color: #D2691E;
        font-weight: bold;
        margin-bottom: 20px;
      }

      .desc {
        color: #666;
        line-height: 1.8;
        margin-bottom: 30px;
        font-size: 15px;
      }
    }
  }
}
</style>
