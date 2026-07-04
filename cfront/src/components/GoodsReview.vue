<template>
  <div class="review-page">
    <h2>🎂 商品评价</h2>

    <!-- 评分统计 -->
    <div class="review-summary">
      <div class="summary-score">
        <span class="score">{{ avgScore.toFixed(1) }}</span>
        <el-rate v-model="avgScore" disabled show-score text-color="#D2691E" />
        <span class="total">共 {{ reviews.length }} 条评价</span>
      </div>
    </div>

    <!-- 发表评价表单（仅登录用户可见） -->
    <div class="review-form" v-if="token">
      <h3>发表评价</h3>
      <div v-if="purchasedGoods.length === 0" class="no-purchase-tip">
        <p>您还没有购买过商品，先去 <router-link to="/">首页</router-link> 选购蛋糕吧~</p>
      </div>
      <el-form v-else :model="newReview" label-width="80px">
        <el-form-item v-if="!isFromOrder" label="选择商品">
          <el-select v-model="newReview.goodsId" placeholder="请选择已购买的商品进行评价" style="width: 100%">
            <el-option v-for="item in purchasedGoods" :key="item.goodsId" :label="item.goodsName" :value="item.goodsId" />
          </el-select>
        </el-form-item>
        <div v-else class="selected-goods" style="margin-bottom: 20px;">
          <span style="color: #666;">评价商品：</span>
          <span style="color: #D2691E; font-weight: bold; font-size: 16px;">{{ currentReviewGoods }}</span>
        </div>
        <el-form-item label="评分">
          <el-rate v-model="newReview.score" :colors="['#F56C6C', '#E6A23C', '#409EFF']" show-text />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="newReview.content" type="textarea" :rows="4" placeholder="请分享您的品尝体验~" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="添加图片">
          <el-upload
              :auto-upload="false"
              :file-list="imageList"
              list-type="picture-card"
              :on-change="handleImageChange"
              :on-remove="handleImageRemove"
              accept="image/*"
              :limit="5"
          >
            <div class="upload-trigger">
              <span style="font-size: 28px;">+</span>
              <span style="font-size: 12px; color: #999;">最多5张</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item>
          <el-button type="warning" @click="submitReview">提交评价</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div v-else class="login-tip">
      <p>请先 <router-link to="/login">登录</router-link> 后发表评价</p>
    </div>

    <!-- 评价列表 -->
    <div class="review-list">
      <h3>全部评价</h3>
      <div v-if="reviews.length === 0" class="empty-tip">暂无评价，快来抢先评价吧~</div>
      <div v-for="review in reviews" :key="review.id" class="review-item">
        <div class="review-header">
          <div class="user-info">
            <span class="user-avatar">👤</span>
            <span class="user-name">{{ review.userName }}</span>
          </div>
          <el-rate v-model="review.score" disabled :colors="['#F56C6C', '#E6A23C', '#409EFF']" />
        </div>
        <div class="review-goods">{{ review.goodsName }}</div>
        <div class="review-content">{{ review.content }}</div>
        <div class="review-images" v-if="review.images && review.images.length > 0">
          <el-image
              v-for="(img, index) in review.images"
              :key="index"
              :src="img"
              :preview-src-list="review.images"
              :initial-index="index"
              fit="cover"
              class="review-img"
          />
        </div>
        <div class="review-footer">
          <span class="review-time">{{ review.createTime }}</span>
          <el-button type="link" size="small" @click="likeReview(review)">
            👍 {{ review.likeCount || 0 }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>import { ref, reactive, computed, onMounted } from 'vue'
import axios from '../axios'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const token = ref(localStorage.getItem('token'))
const reviews = ref([])
const purchasedGoods = ref([])
const imageList = ref([])
const imageBase64List = ref([])
const isFromOrder = ref(false)
const currentReviewGoods = ref('')

const newReview = reactive({
  goodsId: '',
  score: 5,
  content: ''
})

const mockReviews = [
  { id: 1, userName: '蛋糕爱好者', goodsName: '草莓奶油蛋糕', score: 5, content: '太好吃了！奶油非常细腻，草莓也很新鲜，强烈推荐！', createTime: '2024-06-28 14:30', likeCount: 12, images: [] },
  { id: 2, userName: '甜品控', goodsName: '巧克力慕斯', score: 4, content: '巧克力味道很浓郁，就是稍微有点甜，整体不错。', createTime: '2024-06-27 10:15', likeCount: 8, images: [] },
  { id: 3, userName: '吃货小王', goodsName: '提拉米苏', score: 5, content: '入口即化，咖啡味和可可味完美融合，太棒了！', createTime: '2024-06-26 16:45', likeCount: 15, images: [] },
  { id: 4, userName: '美食家', goodsName: '芝士蛋糕', score: 4, content: '芝士味很足，口感绵密，下次还会再买。', createTime: '2024-06-25 09:20', likeCount: 5, images: [] },
  { id: 5, userName: '甜点达人', goodsName: '抹茶千层', score: 5, content: '抹茶味道浓郁纯正，层次分明，每一口都是享受！', createTime: '2024-06-24 15:20', likeCount: 22, images: [] },
  { id: 6, userName: '烘焙新手', goodsName: '芒果慕斯', score: 4, content: '芒果很新鲜，慕斯口感顺滑，就是分量有点少。', createTime: '2024-06-23 09:45', likeCount: 9, images: [] },
  { id: 7, userName: '下午茶爱好者', goodsName: '蓝莓芝士', score: 5, content: '芝士浓郁搭配蓝莓酸甜，完美的下午茶选择！', createTime: '2024-06-22 14:00', likeCount: 18, images: [] },
  { id: 8, userName: '蛋糕狂热粉', goodsName: '榴莲蛋糕', score: 5, content: '榴莲控必选！真材实料，味道超级浓郁，爱了爱了！', createTime: '2024-06-21 11:30', likeCount: 35, images: [] },
  { id: 9, userName: '生日派对策划', goodsName: '彩虹蛋糕', score: 4, content: '颜值很高，适合拍照，味道也不错，小朋友很喜欢！', createTime: '2024-06-20 16:00', likeCount: 14, images: [] },
  { id: 10, userName: '婚礼蛋糕定制', goodsName: '白巧克力蛋糕', score: 5, content: '高端大气，口感细腻，婚礼当天宾客都赞不绝口！', createTime: '2024-06-19 10:20', likeCount: 28, images: [] },
  { id: 11, userName: '办公室甜点', goodsName: '焦糖布丁', score: 4, content: '焦糖层脆脆的很好吃，布丁嫩滑，下午茶首选。', createTime: '2024-06-18 13:15', likeCount: 11, images: [] },
  { id: 12, userName: '周末下午茶', goodsName: '柠檬蛋糕', score: 5, content: '清新爽口，酸甜适中，夏日必备甜点！', createTime: '2024-06-17 15:45', likeCount: 17, images: [] }
]

const avgScore = computed(() => {
  if (reviews.value.length === 0) return 0
  const total = reviews.value.reduce((sum, r) => sum + r.score, 0)
  return total / reviews.value.length
})

onMounted(() => {
  reviews.value = mockReviews
  loadReviewsFromBackend()

  const goodsNamesParam = route.query.goodsNames
  if (goodsNamesParam) {
    isFromOrder.value = true
    const names = goodsNamesParam.split(',').filter(n => n)
    purchasedGoods.value = names.map(name => ({ goodsId: name, goodsName: name }))
    currentReviewGoods.value = names.join('、')
    if (purchasedGoods.value.length > 0) {
      newReview.goodsId = purchasedGoods.value[0].goodsId
    }
  } else {
    loadPurchasedGoods()
  }
})

const loadPurchasedGoods = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (!user.id) return

  axios.get(`/order?userId=${user.id}`).then(res => {
    if (res.data.code === 200 && res.data.data) {
      const goodsMap = new Map()
      res.data.data.forEach(order => {
        let items = order.items
        if (typeof items === 'string') {
          items = JSON.parse(items)
        }
        if (Array.isArray(items)) {
          items.forEach(item => {
            if (!goodsMap.has(item.goodsName)) {
              goodsMap.set(item.goodsName, {
                goodsId: item.goodsName,
                goodsName: item.goodsName
              })
            }
          })
        }
      })
      purchasedGoods.value = Array.from(goodsMap.values())
    }
  }).catch(err => {
    console.log('从后端加载订单失败，尝试本地数据')
    const localOrders = JSON.parse(localStorage.getItem('orderList') || '[]')
    const goodsMap = new Map()
    localOrders.forEach(order => {
      if (Array.isArray(order.items)) {
        order.items.forEach(item => {
          if (!goodsMap.has(item.goodsName)) {
            goodsMap.set(item.goodsName, {
              goodsId: item.goodsName,
              goodsName: item.goodsName
            })
          }
        })
      }
    })
    purchasedGoods.value = Array.from(goodsMap.values())
  })
}

const loadReviewsFromBackend = () => {
  axios.get('/review/list').then(res => {
    if (res.data && res.data.length > 0) {
      reviews.value = res.data.map(r => ({
        ...r,
        images: typeof r.images === 'string' ? JSON.parse(r.images) : (r.images || [])
      }))
    }
  }).catch(err => {
    console.log("使用模拟数据")
  })
}

const handleImageChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    imageBase64List.value.push(e.target.result)
  }
  reader.readAsDataURL(file.raw)
}

const handleImageRemove = (file, fileList) => {
  const removedUrl = file.url || (file.response && file.response.url)
  imageBase64List.value = imageBase64List.value.filter(img => img !== removedUrl)
  if (imageBase64List.value.length > fileList.length) {
    imageBase64List.value.pop()
  }
}

const submitReview = () => {
  if (!newReview.goodsId) {
    alert('请选择商品')
    return
  }
  if (!newReview.content.trim()) {
    alert('请输入评价内容')
    return
  }

  const selectedGoods = purchasedGoods.value.find(g => g.goodsId === newReview.goodsId)
  const user = JSON.parse(localStorage.getItem('user') || '{}')

  const newReviewItem = {
    id: Date.now(),
    userName: user.userName || '匿名用户',
    goodsName: selectedGoods ? selectedGoods.goodsName : '未知商品',
    score: newReview.score,
    content: newReview.content,
    createTime: new Date().toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-'),
    likeCount: 0,
    images: [...imageBase64List.value]
  }

  reviews.value.unshift(newReviewItem)

  axios.post('/review/add', {
    userId: user.id,
    userName: newReviewItem.userName,
    goodsId: newReview.goodsId,
    goodsName: newReviewItem.goodsName,
    score: newReview.score,
    content: newReview.content,
    images: JSON.stringify(imageBase64List.value),
    createTime: newReviewItem.createTime
  }).then(res => {
    if (res.data && res.data.code === 200) {
      console.log('评价成功写入数据库')
    } else {
      console.log('评价写入数据库失败:', res.data?.msg || '未知错误')
    }
  }).catch(err => {
    console.error('评价提交失败:', err)
    console.log("后端未响应，已本地保存")
  })

  newReview.goodsId = ''
  newReview.score = 5
  newReview.content = ''
  imageList.value = []
  imageBase64List.value = []

  alert('评价成功！')
}

const likeReview = (review) => {
  review.likeCount = (review.likeCount || 0) + 1
}
</script>

<style scoped lang="less">
.review-page {
  padding: 20px;
  h2 {
    color: #D2691E;
    margin-bottom: 24px;
    font-size: 26px;
  }

  h3 {
    color: #333;
    margin-bottom: 16px;
    font-size: 18px;
  }

  .review-summary {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    text-align: center;

    .summary-score {
      .score {
        font-size: 48px;
        font-weight: bold;
        color: #D2691E;
        display: block;
        margin-bottom: 8px;
      }

      .total {
        color: #999;
        font-size: 14px;
        margin-top: 8px;
        display: block;
      }
    }
  }

  .review-form {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

    .no-purchase-tip {
      text-align: center;
      padding: 30px 0;
      color: #999;

      a {
        color: #D2691E;
        font-weight: bold;
      }
    }

    .upload-trigger {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #999;
    }
  }

  .login-tip {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
    text-align: center;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

    a {
      color: #D2691E;
      font-weight: bold;
    }
  }

  .review-list {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

    .empty-tip {
      text-align: center;
      color: #ccc;
      padding: 40px 0;
      font-size: 16px;
    }

    .review-item {
      border-bottom: 1px solid #f0f0f0;
      padding: 20px 0;

      &:last-child {
        border-bottom: none;
      }

      .review-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .user-info {
          display: flex;
          align-items: center;
          gap: 8px;

          .user-avatar {
            font-size: 24px;
          }

          .user-name {
            font-weight: bold;
            color: #333;
          }
        }
      }

      .review-goods {
        color: #D2691E;
        font-size: 14px;
        margin-bottom: 6px;
      }

      .review-content {
        color: #555;
        line-height: 1.6;
        margin-bottom: 10px;
        font-size: 15px;
      }

      .review-images {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        margin-bottom: 10px;

        .review-img {
          width: 100px;
          height: 100px;
          border-radius: 8px;
          border: 1px solid #eee;
          cursor: pointer;
        }
      }

      .review-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .review-time {
          color: #ccc;
          font-size: 13px;
        }
      }
    }
  }
}
</style>
