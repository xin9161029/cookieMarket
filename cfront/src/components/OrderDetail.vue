<template>
  <div class="order-detail-page">
    <el-button @click="goBack" class="back-btn">← 返回订单列表</el-button>

    <div class="detail-card" v-if="order">
      <div class="card-header">
        <h2>📋 订单详情</h2>
        <el-tag :type="statusTagType">{{ order.status }}</el-tag>
      </div>

      <div class="progress-section" v-if="order.deliveryType === 'delivery'">
        <h3>🚗 配送进度</h3>
        <div class="delivery-timeline">
          <div
              v-for="(step, index) in deliveryProgressSteps"
              :key="step.value"
              class="delivery-step"
              :class="{ active: currentDeliveryStep >= index, done: currentDeliveryStep > index }"
          >
            <div class="step-icon-wrapper">
              <div class="step-icon">
                <span class="step-emoji">{{ step.emoji }}</span>
              </div>
              <div class="step-line" v-if="index < deliveryProgressSteps.length - 1"></div>
            </div>
            <div class="step-content">
              <div class="step-label">{{ step.label }}</div>
              <div class="step-desc">{{ step.desc }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="progress-section" v-else>
        <h3>🎯 订单进度</h3>
        <div class="progress-timeline">
          <div
              v-for="(step, index) in pickupProgressSteps"
              :key="step.value"
              class="progress-step"
              :class="{ active: currentPickupStep >= index, done: currentPickupStep > index }"
          >
            <div class="step-icon">
              <span v-if="currentPickupStep > index">✓</span>
              <span v-else>{{ index + 1 }}</span>
            </div>
            <div class="step-line" v-if="index < pickupProgressSteps.length - 1"></div>
            <div class="step-label">{{ step.label }}</div>
            <div class="step-time" v-if="step.time">{{ step.time }}</div>
          </div>
        </div>
      </div>

      <div class="rider-section" v-if="order.deliveryType === 'delivery' && currentDeliveryStep >= 2">
        <h3>🏍️ 骑手信息</h3>
        <div class="rider-card">
          <div class="rider-info">
            <div class="rider-avatar">👤</div>
            <div class="rider-details">
              <p><strong>{{ riderInfo.name }}</strong></p>
              <p>{{ riderInfo.phone }}</p>
            </div>
          </div>
          <div class="rider-call">
            <el-button type="primary" icon="Phone" @click="callRider">联系骑手</el-button>
          </div>
        </div>
      </div>



      <div class="info-section">
        <h3>📦 订单信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">订单编号</span>
            <span class="info-value">{{ order.orderId }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">支付方式</span>
            <span class="info-value">{{ order.payMethod }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">配送方式</span>
            <span class="info-value">{{ order.deliveryType === 'pickup' ? '🏠 到店自提' : '🚗 外卖配送' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">配送时间</span>
            <span class="info-value">{{ order.deliveryTime || '立即配送' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">下单时间</span>
            <span class="info-value">{{ order.createTime }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">订单金额</span>
            <span class="info-value total">¥{{ order.totalAmount }}</span>
          </div>
        </div>
      </div>

      <div class="items-section">
        <h3>🍰 商品明细</h3>
        <div class="items-list">
          <div v-for="item in order.items" :key="item.id" class="item-card">
            <div class="item-info">
              <span class="item-name">{{ item.goodsName }}</span>
              <span class="item-spec">单价：¥{{ item.price }} × {{ item.count }}件</span>
            </div>
            <span class="item-total">¥{{ item.totalPrice }}</span>
          </div>
        </div>
      </div>

      <div class="address-section">
        <h3>📍 收货地址</h3>
        <div class="address-card" v-if="order.address && order.address.name">
          <p><strong>{{ order.address.name }}</strong> {{ order.address.phone }}</p>
          <p>{{ order.address.detail }}</p>
        </div>
        <div v-else-if="order.deliveryType === 'delivery'" class="no-address">
          <p>暂无收货地址</p>
        </div>
        <div v-else class="no-address">
          <p>🏠 到店自提，无需收货地址</p>
        </div>
      </div>

      <div class="action-section">
        <el-button type="warning" @click="goReview" v-if="order.status === '已完成'">去评价</el-button>
      </div>
    </div>

    <div v-else class="loading">
      <el-loading-text>加载中...</el-loading-text>
    </div>
  </div>
</template>

<script setup>
// 导入Vue相关模块和工具
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'  // 路由参数和跳转
import { useStore } from 'vuex'                    // Vuex状态管理
import axios from '../axios'                       // HTTP请求工具

// 初始化路由和状态管理实例
const route = useRoute()
const router = useRouter()
const store = useStore()

// 响应式数据定义
const order = ref(null)            // 订单详情数据
const address = reactive({         // 收货地址（兼容旧版单地址格式）
  name: '',
  phone: '',
  detail: ''
})

// 骑手信息（模拟数据）
const riderInfo = reactive({
  name: '王师傅',
  phone: '138****8888'
})

// 定时刷新定时器（用于实时更新订单状态）
let refreshInterval = null

/**
 * 到店自提订单进度步骤
 */
const pickupProgressSteps = [
  { label: '已下单', value: '已支付' },
  { label: '制作中', value: '制作中' },
  { label: '已完成', value: '已完成' }
]

/**
 * 外卖配送订单进度步骤
 */
const deliveryProgressSteps = [
  { label: '商家已接单', value: '已支付', emoji: '✅', desc: '商家已收到订单' },
  { label: '蛋糕制作中', value: '制作中', emoji: '🍰', desc: '蛋糕正在精心制作' },
  { label: '骑手正在配送中', value: '配送中', emoji: '🏍️', desc: '骑手正在送货途中' },
  { label: '已送达', value: '已完成', emoji: '🎉', desc: '订单已送达' }
]

/**
 * 到店自提订单当前进度步骤索引
 * 根据订单状态返回对应的步骤索引（0-已下单，1-制作中，2-已完成）
 */
const currentPickupStep = computed(() => {
  if (!order.value) return 0
  const status = order.value.status
  if (status === '已完成') return 2
  if (status === '制作中') return 1
  return 0
})

/**
 * 外卖配送订单当前进度步骤索引
 * 根据订单状态返回对应的步骤索引（0-商家已接单，1-蛋糕制作中，2-骑手配送中，3-已送达）
 */
const currentDeliveryStep = computed(() => {
  if (!order.value) return 0
  const status = order.value.status
  if (status === '已完成') return 3
  if (status === '配送中') return 2
  if (status === '制作中') return 1
  return 0
})

/**
 * 根据订单状态返回对应的Element Plus标签类型
 */
const statusTagType = computed(() => {
  if (!order.value) return 'info'
  const status = order.value.status
  if (status === '已完成') return 'success'  // 绿色
  if (status === '配送中') return 'warning'   // 橙色
  return 'info'                               // 默认灰色
})

/**
 * 返回订单列表页
 */
const goBack = () => {
  router.push('/order')
}

/**
 * 跳转到评价页
 * 只有订单状态为"已完成"时才显示此按钮
 */
const goReview = () => {
  if (order.value && order.value.items.length > 0) {
    const goodsNames = order.value.items.map(item => item.goodsName).join(',')
    router.push(`/review?goodsNames=${encodeURIComponent(goodsNames)}`)
  }
}

/**
 * 联系骑手（模拟拨打电话）
 */
const callRider = () => {
  alert(`正在拨打骑手电话：${riderInfo.phone}`)
}

/**
 * 从后端加载订单详情
 * 用于实时更新订单状态（管理端修改状态后，前端自动同步）
 * @param {string} orderId - 订单号
 */
const loadOrderFromBackend = (orderId) => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (user.id) {
    axios.get(`/order?userId=${user.id}`).then(res => {
      if (res.data.code === 200 && res.data.data) {
        const dbOrder = res.data.data.find(o => o.orderId === orderId)
        if (dbOrder) {
          // 解析items字段（数据库存储为JSON字符串）
          let items = dbOrder.items
          if (typeof items === 'string') {
            try {
              items = JSON.parse(items)
            } catch (e) {
              items = []
            }
          }
          // 解析address字段（数据库存储为JSON字符串）
          let addr = dbOrder.address
          if (typeof addr === 'string') {
            try {
              addr = addr ? JSON.parse(addr) : null
            } catch (e) {
              addr = null
            }
          }
          order.value = {
            ...dbOrder,
            items: items,
            address: addr
          }
        }
      }
    }).catch(err => {
      console.log('从后端加载订单失败', err)
    })
  }
}

/**
 * 组件挂载时执行的初始化逻辑
 * 1. 验证订单ID
 * 2. 优先从本地加载订单
 * 3. 从后端加载最新订单数据
 * 4. 启动定时刷新（每3秒更新一次订单状态）
 */
onMounted(() => {
  const orderId = route.query.orderId
  // 验证订单ID
  if (!orderId) {
    alert('订单ID不存在')
    router.push('/order')
    return
  }

  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const localOrders = store.state.orderList || []

  // 优先从本地缓存加载订单
  const localOrder = localOrders.find(o => o.orderId === orderId)
  if (localOrder) {
    order.value = {
      ...localOrder,
      address: typeof localOrder.address === 'string' ? JSON.parse(localOrder.address) : localOrder.address
    }
  }

  // 从后端加载最新订单数据
  loadOrderFromBackend(orderId)

  // 加载收货地址（兼容旧版单地址格式）
  const saved = localStorage.getItem('address')
  if (saved) {
    Object.assign(address, JSON.parse(saved))
  }

  // 启动定时刷新，每3秒从后端获取最新订单状态
  // 这样管理端修改订单状态后，前端可以实时同步
  refreshInterval = setInterval(() => {
    loadOrderFromBackend(orderId)
  }, 3000)
})

/**
 * 组件卸载时执行的清理逻辑
 * 清除定时刷新定时器，防止内存泄漏
 */
onUnmounted(() => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
})
</script>

<style scoped lang="less">
.order-detail-page {
  background: #fff;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  .back-btn {
    margin-bottom: 20px;
    padding: 8px 20px;
  }

  .detail-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 30px;
      padding-bottom: 20px;
      border-bottom: 1px solid #f0f0f0;

      h2 {
        color: #D2691E;
        margin: 0;
      }
    }

    .progress-section {
      background: #FFF9F5;
      border-radius: 12px;
      padding: 24px;
      margin-bottom: 24px;

      h3 {
        color: #333;
        font-size: 16px;
        margin-bottom: 24px;
      }

      .progress-timeline {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        position: relative;

        .progress-step {
          display: flex;
          flex-direction: column;
          align-items: center;
          flex: 1;

          .step-icon {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            background: #e0e0e0;
            color: #999;
            font-size: 16px;
            font-weight: bold;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: all 0.3s;
            z-index: 2;
          }

          .step-line {
            position: absolute;
            top: 20px;
            left: 50%;
            width: 50%;
            height: 3px;
            background: #e0e0e0;
            z-index: 1;
            transform: translateX(-50%);
          }

          .step-label {
            margin-top: 12px;
            font-size: 14px;
            color: #999;
            transition: all 0.3s;
          }

          .step-time {
            margin-top: 4px;
            font-size: 12px;
            color: #ccc;
          }

          &.active {
            .step-icon {
              background: #D2691E;
              color: #fff;
            }

            .step-label {
              color: #D2691E;
              font-weight: bold;
            }
          }

          &.done {
            .step-icon {
              background: #67c23a;
              color: #fff;
            }

            .step-line {
              background: #67c23a;
            }

            .step-label {
              color: #67c23a;
            }
          }
        }
      }

      .delivery-timeline {
        display: flex;
        flex-direction: column;
        gap: 16px;

        .delivery-step {
          display: flex;
          align-items: center;
          gap: 16px;
          position: relative;

          .step-icon-wrapper {
            position: relative;
            display: flex;
            align-items: center;

            .step-icon {
              width: 48px;
              height: 48px;
              border-radius: 50%;
              background: #f0f0f0;
              display: flex;
              align-items: center;
              justify-content: center;
              transition: all 0.3s;
              z-index: 2;
              flex-shrink: 0;

              .step-emoji {
                font-size: 22px;
              }
            }

            .step-line {
              position: absolute;
              top: 24px;
              left: 48px;
              width: 3px;
              height: calc(100% + 16px);
              background: #e0e0e0;
              z-index: 1;
            }
          }

          .step-content {
            flex: 1;
            padding-bottom: 8px;

            .step-label {
              font-size: 15px;
              font-weight: bold;
              color: #999;
              transition: all 0.3s;
            }

            .step-desc {
              font-size: 13px;
              color: #ccc;
              margin-top: 4px;
            }
          }

          &.active {
            .step-icon {
              background: #D2691E;
              box-shadow: 0 0 12px rgba(210, 105, 30, 0.4);
            }

            .step-label {
              color: #D2691E;
            }

            .step-desc {
              color: #D2691E;
            }
          }

          &.done {
            .step-icon {
              background: #67c23a;
            }

            .step-line {
              background: #67c23a;
            }

            .step-label {
              color: #67c23a;
            }

            .step-desc {
              color: #999;
            }
          }

          &:last-child {
            .step-line {
              display: none;
            }
          }
        }
      }
    }

    .rider-section {
      background: #fff;
      border-radius: 12px;
      padding: 24px;
      margin-bottom: 24px;
      border: 1px solid #f0f0f0;

      h3 {
        color: #333;
        font-size: 16px;
        margin-bottom: 16px;
      }

      .rider-card {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px;
        background: #f8fafc;
        border-radius: 8px;

        .rider-info {
          display: flex;
          align-items: center;
          gap: 16px;

          .rider-avatar {
            width: 50px;
            height: 50px;
            border-radius: 50%;
            background: linear-gradient(135deg, #D2691E, #e8945a);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
            color: #fff;
          }

          .rider-details {
            p {
              margin: 0;
              color: #333;
              font-size: 14px;

              &:first-child {
                font-weight: bold;
                font-size: 16px;
              }
            }
          }
        }

        .rider-call {
          .el-button {
            padding: 8px 24px;
          }
        }
      }
    }

    .info-section {
      background: #fafafa;
      border-radius: 12px;
      padding: 24px;
      margin-bottom: 24px;

      h3 {
        color: #333;
        font-size: 16px;
        margin-bottom: 20px;
      }

      .info-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 16px;

        .info-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12px 16px;
          background: #fff;
          border-radius: 8px;

          .info-label {
            font-size: 14px;
            color: #999;
          }

          .info-value {
            font-size: 14px;
            color: #333;
            font-weight: bold;

            &.total {
              color: #D2691E;
              font-size: 18px;
            }
          }
        }
      }
    }

    .items-section {
      background: #fafafa;
      border-radius: 12px;
      padding: 24px;
      margin-bottom: 24px;

      h3 {
        color: #333;
        font-size: 16px;
        margin-bottom: 20px;
      }

      .items-list {
        .item-card {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 16px;
          background: #fff;
          border-radius: 8px;
          margin-bottom: 12px;

          &:last-child {
            margin-bottom: 0;
          }

          .item-info {
            display: flex;
            flex-direction: column;
            gap: 4px;

            .item-name {
              font-size: 15px;
              color: #333;
              font-weight: bold;
            }

            .item-spec {
              font-size: 13px;
              color: #999;
            }
          }

          .item-total {
            font-size: 16px;
            color: #D2691E;
            font-weight: bold;
          }
        }
      }
    }

    .address-section {
      background: #FFF9F5;
      border-radius: 12px;
      padding: 24px;
      margin-bottom: 24px;
      border: 1px dashed #D2691E;

      h3 {
        color: #333;
        font-size: 16px;
        margin-bottom: 16px;
      }

      .address-card {
        p {
          margin: 4px 0;
          color: #555;
          line-height: 1.6;
        }
      }

      .no-address {
        p {
          color: #999;
          font-size: 14px;
        }
      }
    }

    .action-section {
      display: flex;
      justify-content: center;
      padding-top: 20px;
      border-top: 1px solid #f0f0f0;

      .el-button {
        padding: 12px 40px;
        font-size: 15px;
      }
    }
  }

  .loading {
    text-align: center;
    padding: 60px 0;
    color: #ccc;
  }
}
</style>