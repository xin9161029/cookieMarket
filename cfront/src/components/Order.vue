<template>
  <div class="order-page">
    <h2>📋 我的订单</h2>

    <div class="address-section" v-if="!showAddressForm">
      <div class="address-header">
        <h3>📍 收货地址</h3>
        <el-button type="warning" size="small" @click="addNewAddress">+ 新增地址</el-button>
      </div>
      <div v-if="addressList.length > 0" class="address-list">
        <div v-for="(addr, index) in addressList" :key="index" class="address-item" :class="{ active: selectedAddressIndex === index }" @click="selectAddress(index)">
          <div class="address-radio">
            <span v-if="selectedAddressIndex === index">✓</span>
          </div>
          <div class="address-content">
            <div class="address-name">{{ addr.name }} {{ addr.phone }}</div>
            <div class="address-detail">{{ addr.detail }}</div>
          </div>
          <div class="address-actions">
            <el-button type="link" size="small" @click.stop="editAddress(index)">编辑</el-button>
            <el-button type="link" size="small" @click.stop="deleteAddress(index)">删除</el-button>
          </div>
        </div>
      </div>
      <div v-else class="no-address">
        <p>暂无收货地址</p>
        <el-button type="warning" size="small" @click="addNewAddress">添加收货地址</el-button>
      </div>
    </div>

    <div class="address-form" v-else>
      <h3>{{ editingIndex === -1 ? '📍 新增收货地址' : '📍 编辑收货地址' }}</h3>
      <el-form :model="address" label-width="80px" size="default">
        <el-form-item label="收货人">
          <el-input v-model="address.name" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="address.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="address.detail" type="textarea" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" @click="saveAddress">保存地址</el-button>
          <el-button @click="cancelAddress">取消</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="order-list">
      <div v-for="order in orderList" :key="order.orderId" class="order-card" @click="goDetail(order.orderId)">
        <div class="order-header">
          <span class="order-id">订单号：{{ order.orderId }}</span>
          <el-tag :type="getStatusTagType(order.status)">{{ order.status }}</el-tag>
        </div>

        <div class="order-items">
          <div v-for="item in order.items" :key="item.id" class="order-item">
            <span class="item-name">{{ item.goodsName }}</span>
            <span class="item-price">¥{{ item.price }}</span>
            <span class="item-count">×{{ item.count }}</span>
            <span class="item-total">¥{{ item.totalPrice }}</span>
            <el-button type="warning" size="small" @click.stop="goReview(order, item)" v-if="order.status === '已完成'">去评价</el-button>
          </div>
        </div>

        <div class="order-footer">
          <div class="order-meta">
            <span>{{ order.deliveryType === 'pickup' ? '🏠' : '🚗' }} {{ order.deliveryType === 'pickup' ? '到店自提' : '外卖配送' }}</span>
            <span>⏰ {{ order.deliveryTime || '立即配送' }}</span>
            <span>支付方式：{{ order.payMethod }}</span>
            <span>下单时间：{{ order.createTime }}</span>
          </div>
          <div class="order-actions">
            <div class="order-total">
              合计：<strong>¥{{ order.totalAmount }}</strong>
            </div>
          </div>
        </div>
      </div>

      <div v-if="orderList.length === 0" class="empty-tip">暂无订单</div>
    </div>
  </div>
</template>

<script setup>
// 导入Vue相关模块和工具
import { ref, reactive, onMounted } from 'vue'
import { useStore } from 'vuex'      // Vuex状态管理，用于获取订单列表
import { useRouter } from 'vue-router' // 路由跳转
import axios from '../axios'         // HTTP请求工具

// 初始化路由和状态管理实例
const router = useRouter()
const store = useStore()

// 响应式数据定义
const orderList = ref([])            // 订单列表数据
const showAddressForm = ref(false)   // 是否显示地址表单
const addressList = ref([])          // 收货地址列表
const selectedAddressIndex = ref(0)  // 当前选中的地址索引
const editingIndex = ref(-1)         // 正在编辑的地址索引，-1表示新增

// 地址表单数据
const address = reactive({
  name: '',    // 收货人姓名
  phone: '',   // 手机号
  detail: ''   // 详细地址
})

/**
 * 将地址列表保存到后端数据库
 * 调用 /address/save 接口，将用户的收货地址同步到数据库
 */
const saveAddressesToBackend = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (user.id && addressList.value.length > 0) {
    axios.post('/address/save', { userId: user.id, addresses: addressList.value }).then(res => {
      if (res.data.code !== 200) {
        console.log('保存地址到后端失败', res.data.msg)
      }
    }).catch(err => {
      console.log('保存地址到后端失败', err)
    })
  }
}

/**
 * 加载用户收货地址
 * 优先从后端数据库加载，失败则从localStorage加载，并同步到后端
 */
const loadAddresses = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (user.id) {
    // 已登录用户：从后端接口加载地址
    axios.get(`/address/list?userId=${user.id}`).then(res => {
      if (res.data.code === 200 && res.data.data) {
        addressList.value = res.data.data
      } else {
        // 后端无数据：从localStorage加载并同步到后端
        const saved = localStorage.getItem('addressList')
        if (saved) {
          addressList.value = JSON.parse(saved)
          saveAddressesToBackend()
        } else {
          // 兼容旧版单地址格式
          const singleAddress = localStorage.getItem('address')
          if (singleAddress) {
            const addr = JSON.parse(singleAddress)
            if (addr.name && addr.phone && addr.detail) {
              addressList.value = [addr]
              saveAddressesToBackend()
            }
          }
        }
      }
      if (addressList.value.length > 0) {
        selectedAddressIndex.value = 0
      }
    }).catch(err => {
      console.log('从后端加载地址失败', err)
      const saved = localStorage.getItem('addressList')
      if (saved) {
        addressList.value = JSON.parse(saved)
      }
      if (addressList.value.length > 0) {
        selectedAddressIndex.value = 0
      }
    })
  } else {
    // 未登录用户：仅从localStorage加载
    const saved = localStorage.getItem('addressList')
    if (saved) {
      addressList.value = JSON.parse(saved)
    } else {
      const singleAddress = localStorage.getItem('address')
      if (singleAddress) {
        const addr = JSON.parse(singleAddress)
        if (addr.name && addr.phone && addr.detail) {
          addressList.value = [addr]
        }
      }
    }
    if (addressList.value.length > 0) {
      selectedAddressIndex.value = 0
    }
  }
}

/**
 * 订单按时间逆序排序
 * 优先根据订单号中的数字排序（订单号包含时间戳），其次根据创建时间排序
 * @param {Array} orders - 订单列表
 * @returns {Array} 排序后的订单列表
 */
const sortOrders = (orders) => {
  return [...orders].sort((a, b) => {
    let timeA = 0
    let timeB = 0

    // 从订单号中提取数字（支持CK、PT等前缀）
    if (a.orderId) {
      const num = parseInt(a.orderId.replace(/[^0-9]/g, ''))
      if (!isNaN(num)) {
        timeA = num
      }
    } else if (a.id) {
      timeA = parseInt(a.id) || 0
    }

    if (b.orderId) {
      const num = parseInt(b.orderId.replace(/[^0-9]/g, ''))
      if (!isNaN(num)) {
        timeB = num
      }
    } else if (b.id) {
      timeB = parseInt(b.id) || 0
    }

    // 如果订单号中没有数字，使用创建时间排序
    if (timeA === 0 && timeB === 0) {
      if (a.createTime && b.createTime) {
        return new Date(b.createTime) - new Date(a.createTime)
      }
    }

    // 逆序排序，最新的订单排在前面
    return timeB - timeA
  })
}

/**
 * 组件挂载时执行的初始化逻辑
 * 加载订单列表和收货地址
 */
onMounted(() => {
  // 获取本地存储的订单列表
  const localOrders = store.state.orderList || []
  const user = JSON.parse(localStorage.getItem('user') || '{}')

  if (user.id) {
    // 已登录用户：从后端接口加载订单，合并本地订单去重
    axios.get(`/order?userId=${user.id}`).then(res => {
      if (res.data.code === 200 && res.data.data) {
        // 将items字段从JSON字符串解析为对象
        const dbOrders = res.data.data.map(order => ({
          ...order,
          items: typeof order.items === 'string' ? JSON.parse(order.items) : order.items
        }))
        // 合并本地订单和后端订单，去重（后端订单优先）
        const localIds = new Set(localOrders.map(o => o.orderId))
        const newOrders = dbOrders.filter(o => !localIds.has(o.orderId))
        orderList.value = sortOrders([...newOrders, ...localOrders])
      } else {
        orderList.value = sortOrders(localOrders)
      }
    }).catch(err => {
      console.log('从后端加载订单失败', err)
      orderList.value = sortOrders(localOrders)
    })
  } else {
    // 未登录用户：仅显示本地订单
    orderList.value = sortOrders(localOrders)
  }

  // 加载收货地址
  loadAddresses()
})

/**
 * 选择收货地址
 * @param {number} index - 地址索引
 */
const selectAddress = (index) => {
  selectedAddressIndex.value = index
  Object.assign(address, addressList.value[index])
  localStorage.setItem('address', JSON.stringify(address))
}

/**
 * 新增收货地址
 * 清空表单，设置为新增模式
 */
const addNewAddress = () => {
  editingIndex.value = -1  // -1表示新增模式
  address.name = ''
  address.phone = ''
  address.detail = ''
  showAddressForm.value = true
}

/**
 * 编辑收货地址
 * @param {number} index - 要编辑的地址索引
 */
const editAddress = (index) => {
  editingIndex.value = index
  Object.assign(address, addressList.value[index])
  showAddressForm.value = true
}

/**
 * 删除收货地址
 * @param {number} index - 要删除的地址索引
 */
const deleteAddress = (index) => {
  if (confirm('确定要删除这个地址吗？')) {
    addressList.value.splice(index, 1)
    localStorage.setItem('addressList', JSON.stringify(addressList.value))
    saveAddressesToBackend()  // 同步到后端
    // 更新选中的地址索引
    if (selectedAddressIndex.value >= addressList.value.length) {
      selectedAddressIndex.value = Math.max(0, addressList.value.length - 1)
    }
    alert('地址删除成功！')
  }
}

/**
 * 取消编辑地址
 */
const cancelAddress = () => {
  showAddressForm.value = false
  editingIndex.value = -1
}

/**
 * 保存收货地址
 * 支持新增和编辑两种模式
 */
const saveAddress = () => {
  // 表单验证
  if (!address.name || !address.phone || !address.detail) {
    alert('请填写完整的收货信息')
    return
  }
  // 根据editingIndex判断是新增还是编辑
  if (editingIndex.value === -1) {
    addressList.value.push({ ...address })  // 新增
  } else {
    addressList.value[editingIndex.value] = { ...address }  // 编辑
  }
  // 保存到localStorage和后端
  localStorage.setItem('addressList', JSON.stringify(addressList.value))
  localStorage.setItem('address', JSON.stringify(address))
  saveAddressesToBackend()
  // 关闭表单
  showAddressForm.value = false
  editingIndex.value = -1
  alert('地址保存成功！')
}

/**
 * 根据订单状态返回对应的Element Plus标签类型
 * @param {string} status - 订单状态
 * @returns {string} Element Plus标签类型
 */
const getStatusTagType = (status) => {
  if (status === '已完成') return 'success'  // 绿色
  if (status === '配送中') return 'warning'   // 橙色
  if (status === '制作中') return 'warning'   // 橙色
  if (status === '已支付') return 'primary'   // 蓝色
  return 'info'                               // 默认灰色
}

/**
 * 跳转到订单详情页
 * @param {string} orderId - 订单号
 */
const goDetail = (orderId) => {
  router.push(`/orderdetail?orderId=${orderId}`)
}

/**
 * 跳转到商品评价页
 * 只有订单状态为"已完成"时才能评价
 * @param {object} order - 订单对象
 * @param {object} item - 订单项对象
 */
const goReview = (order, item) => {
  router.push(`/review?goodsNames=${encodeURIComponent(item.goodsName)}`)
}
</script>

<style scoped lang="less">
.order-page {
  background: #fff;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  h2 {
    color: #D2691E;
    margin-bottom: 20px;
  }

  h3 {
    color: #333;
    font-size: 16px;
    margin-bottom: 12px;
  }

  .address-section, .address-form {
    margin-bottom: 24px;
    padding: 16px;
    background: #FFF9F5;
    border-radius: 8px;
    border: 1px dashed #D2691E;

    .address-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
    }

    .address-list {
      display: flex;
      flex-direction: column;
      gap: 10px;

      .address-item {
          display: flex;
          align-items: flex-start;
          gap: 12px;
          padding: 14px;
          border: 2px solid #e0e0e0;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            border-color: #D2691E;
          }

          &.active {
            border-color: #D2691E;
            background: #fff5f0;
          }

        .address-radio {
          width: 20px;
          height: 20px;
          border-radius: 50%;
          border: 2px solid #e0e0e0;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
          margin-top: 2px;

          span {
            color: #D2691E;
            font-size: 14px;
            font-weight: bold;
          }
        }

        .address-content {
          flex: 1;

          .address-name {
            font-size: 15px;
            font-weight: bold;
            color: #333;
            margin-bottom: 4px;
          }

          .address-detail {
            font-size: 13px;
            color: #999;
            line-height: 1.5;
          }
        }

        .address-actions {
          display: flex;
          flex-direction: column;
          gap: 4px;

          .el-button {
            padding: 4px 8px;
            font-size: 12px;
          }
        }
      }
    }

    .no-address {
      text-align: center;
      padding: 20px;

      p {
        color: #999;
        margin-bottom: 12px;
      }
    }
  }

  .order-list {
    .order-card {
        border: 1px solid #f0f0f0;
        border-radius: 10px;
        margin-bottom: 16px;
        overflow: hidden;
        transition: box-shadow 0.3s;
        cursor: pointer;

        &:hover {
          box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
          border-color: #D2691E;
        }

      .order-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 14px 20px;
        background: #fafafa;
        border-bottom: 1px solid #f0f0f0;

        .order-id {
          font-size: 14px;
          color: #666;
        }
      }

      .order-items {
        padding: 12px 20px;

        .order-item {
          display: flex;
          align-items: center;
          padding: 10px 0;
          border-bottom: 1px dashed #f5f5f5;
          font-size: 14px;

          &:last-child {
            border-bottom: none;
          }

          .item-name {
            flex: 1;
            color: #333;
          }

          .item-price {
            width: 80px;
            color: #999;
            text-align: center;
          }

          .item-count {
            width: 60px;
            color: #999;
            text-align: center;
          }

          .item-total {
            width: 80px;
            color: #D2691E;
            font-weight: bold;
            text-align: right;
          }
        }
      }

      .order-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 14px 20px;
        background: #fafafa;
        border-top: 1px solid #f0f0f0;

        .order-meta {
          display: flex;
          flex-direction: column;
          gap: 4px;
          font-size: 13px;
          color: #999;
        }

        .order-actions {
          display: flex;
          align-items: center;
          gap: 16px;

          .order-total {
            font-size: 15px;
            color: #333;

            strong {
              color: #D2691E;
              font-size: 22px;
            }
          }
        }
      }
    }

    .empty-tip {
      text-align: center;
      color: #ccc;
      padding: 60px 0;
      font-size: 16px;
    }
  }
}
</style>
