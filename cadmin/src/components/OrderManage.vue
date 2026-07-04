<template>
  <div class="manage-page">
    <div class="search-bar">
      <el-select v-model="searchStatus" placeholder="选择状态">
        <el-option label="全部" value="" />
        <el-option label="已支付" value="已支付" />
        <el-option label="制作中" value="制作中" />
        <el-option label="配送中" value="配送中" />
        <el-option label="已完成" value="已完成" />
      </el-select>
      <el-input v-model="searchOrderId" placeholder="搜索订单号" style="width: 200px" />
      <el-button type="primary" @click="loadOrders">搜索</el-button>
    </div>

    <el-table :data="orderList" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderId" label="订单号" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="goodsName" label="商品名称" />
      <el-table-column prop="totalAmount" label="订单金额" width="100">
        <template #default="scope">¥{{ scope.row.totalAmount }}</template>
      </el-table-column>
      <el-table-column prop="payMethod" label="支付方式" width="100" />
      <el-table-column prop="deliveryType" label="配送方式" width="100">
        <template #default="scope">
          {{ scope.row.deliveryType === 'pickup' ? '到店自提' : '外卖配送' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <el-button type="primary" size="small" @click="viewOrder(scope.row)">查看详情</el-button>
          <el-button 
            :type="getStatusButtonType(scope.row.status, scope.row.deliveryType)" 
            size="small" 
            :disabled="scope.row.status === '已完成'"
            @click="updateStatus(scope.row)"
          >{{ getStatusButtonText(scope.row.status, scope.row.deliveryType) }}</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDetailDialog" title="订单详情">
      <div v-if="currentOrder">
        <p><strong>订单号：</strong>{{ currentOrder.orderId }}</p>
        <p><strong>用户ID：</strong>{{ currentOrder.userId }}</p>
        <p><strong>状态：</strong><el-tag :type="getStatusTagType(currentOrder.status)">{{ currentOrder.status }}</el-tag></p>
        <p><strong>支付方式：</strong>{{ currentOrder.payMethod }}</p>
        <p><strong>配送方式：</strong>{{ currentOrder.deliveryType === 'pickup' ? '到店自提' : '外卖配送' }}</p>
        <p><strong>订单金额：</strong>¥{{ currentOrder.totalAmount }}</p>
        <p><strong>下单时间：</strong>{{ currentOrder.createTime }}</p>
        <div v-if="currentOrder.address" style="margin-top: 10px;">
          <strong>收货地址：</strong>
          <div style="margin-top: 5px; padding: 5px; background: #f9f9f9;">
            {{ currentOrder.address.name }} {{ currentOrder.address.phone }}<br/>
            {{ currentOrder.address.detail }}
          </div>
        </div>
        <div style="margin-top: 10px;">
          <strong>商品列表：</strong>
          <div v-if="orderItems.length > 0">
            <div v-for="item in orderItems" :key="item.id" style="margin-top: 5px; padding: 5px; background: #f9f9f9;">
              {{ item.goodsName }} × {{ item.count }} = ¥{{ item.totalPrice }}
            </div>
          </div>
          <div v-else>{{ currentOrder.goodsName }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 订单管理组件 - OrderManage.vue
 * 功能：管理订单列表，支持搜索、查看详情、状态流转操作
 * 状态流转：到店自提(已支付→制作中→已完成)，外卖配送(已支付→制作中→配送中→已完成)
 */
import { ref, onMounted } from 'vue'
import axios from '../axios'

// 订单列表
const orderList = ref([])
// 状态筛选条件
const searchStatus = ref('')
// 订单号搜索关键词
const searchOrderId = ref('')
// 是否显示订单详情弹窗
const showDetailDialog = ref(false)
// 当前选中订单
const currentOrder = ref(null)
// 订单商品列表（解析后）
const orderItems = ref([])

/**
 * 获取状态按钮显示文字
 * 根据配送方式和当前状态返回对应的按钮文字
 * @param {string} status - 当前状态
 * @param {string} deliveryType - 配送类型（pickup:到店自提, delivery:外卖配送）
 * @returns {string} 按钮文字
 */
const getStatusButtonText = (status, deliveryType) => {
  if (deliveryType === 'pickup') {
    const map = {
      '已支付': '开始制作',
      '制作中': '制作完成',
      '已完成': '制作完成'
    }
    return map[status] || '操作'
  } else {
    const map = {
      '已支付': '开始制作',
      '制作中': '开始配送',
      '配送中': '已送达',
      '已完成': '已送达'
    }
    return map[status] || '操作'
  }
}

/**
 * 获取状态按钮类型
 * 根据配送方式和当前状态返回Element Plus按钮类型
 * @param {string} status - 当前状态
 * @param {string} deliveryType - 配送类型
 * @returns {string} 按钮类型
 */
const getStatusButtonType = (status, deliveryType) => {
  if (deliveryType === 'pickup') {
    const map = {
      '已支付': 'success',
      '制作中': 'warning',
      '已完成': 'info'
    }
    return map[status] || 'info'
  } else {
    const map = {
      '已支付': 'success',
      '制作中': 'warning',
      '配送中': 'primary',
      '已完成': 'info'
    }
    return map[status] || 'info'
  }
}

/**
 * 获取状态标签类型
 * 根据状态返回Element Plus标签类型
 * @param {string} status - 当前状态
 * @returns {string} 标签类型
 */
const getStatusTagType = (status) => {
  const map = {
    '已支付': 'success',
    '制作中': 'warning',
    '配送中': 'primary',
    '已完成': 'info'
  }
  return map[status] || 'info'
}

/**
 * 获取下一状态
 * 根据当前状态和配送方式计算下一状态
 * @param {string} status - 当前状态
 * @param {string} deliveryType - 配送类型
 * @returns {string} 下一状态
 */
const getNextStatus = (status, deliveryType) => {
  if (deliveryType === 'pickup') {
    const map = {
      '已支付': '制作中',
      '制作中': '已完成',
      '已完成': '已完成'
    }
    return map[status] || status
  } else {
    const map = {
      '已支付': '制作中',
      '制作中': '配送中',
      '配送中': '已完成',
      '已完成': '已完成'
    }
    return map[status] || status
  }
}

/**
 * 加载订单列表
 * 支持按状态和订单号筛选，自动解析JSON格式的地址和商品数据
 */
const loadOrders = () => {
  axios.get('/admin/orders').then(res => {
    if (res.data.code === 200) {
      let orders = res.data.data || []
      // 状态筛选
      if (searchStatus.value) {
        orders = orders.filter(o => o.status === searchStatus.value)
      }
      // 订单号搜索
      if (searchOrderId.value) {
        orders = orders.filter(o => o.orderId.includes(searchOrderId.value))
      }
      // 解析地址JSON
      orders.forEach(order => {
        if (order.address && typeof order.address === 'string') {
          try {
            order.address = JSON.parse(order.address)
          } catch {
            order.address = null
          }
        }
      })
      orderList.value = orders
    }
  }).catch(err => {
    console.log(err)
  })
}

/**
 * 更新订单状态
 * 获取下一状态后调用后端接口更新
 * @param {object} row - 订单行数据
 */
const updateStatus = (row) => {
  const newStatus = getNextStatus(row.status, row.deliveryType)
  if (!newStatus || newStatus === row.status) return

  axios.post('/order/status', { orderId: row.orderId, status: newStatus }).then(res => {
    if (res.data.code === 200) {
      alert('状态更新成功')
      loadOrders()
    } else {
      alert(res.data.msg)
    }
  }).catch(err => {
    console.log(err)
    alert('状态更新失败')
  })
}

/**
 * 查看订单详情
 * 解析商品列表JSON并打开详情弹窗
 * @param {object} row - 订单行数据
 */
const viewOrder = (row) => {
  currentOrder.value = row
  // 解析商品列表JSON
  if (row.items && typeof row.items === 'string') {
    try {
      orderItems.value = JSON.parse(row.items)
    } catch {
      orderItems.value = []
    }
  } else {
    orderItems.value = row.items || []
  }
  showDetailDialog.value = true
}

/**
 * 组件挂载时加载订单列表
 */
onMounted(() => {
  loadOrders()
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
