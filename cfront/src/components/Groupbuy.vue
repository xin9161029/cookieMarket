<template>
  <div class="group-buy-page">
    <h2>🎂 蛋糕拼团</h2>

    <!-- 拼团说明 -->
    <div class="group-info">
      <el-alert title="拼团规则" type="warning" :closable="false">
        <p>• 2人成团：享受 <strong>9折</strong> 优惠</p>
        <p>• 3人成团：享受 <strong>8折</strong> 优惠</p>
        <p>• 4人成团：享受 <strong>7折</strong> 优惠</p>
        <p>• 拼团成功后自动发货，未成功全额退款</p>
      </el-alert>
    </div>

    <!-- 拼团商品列表 -->
    <div class="group-products">
      <div v-for="product in products" :key="product.id" class="product-card">
        <div class="product-image">
          <img :src="product.image" :alt="product.name" />
          <div class="discount-tag">{{ getDiscountTag(product.minGroupSize) }}</div>
        </div>

        <div class="product-info">
          <h3>{{ product.name }}</h3>
          <p class="description">{{ product.description }}</p>

          <div class="price-info">
            <span class="original-price">原价：¥{{ product.originalPrice }}</span>
            <span class="group-price">拼团价：<strong>¥{{ calculatePrice(product.originalPrice, product.minGroupSize) }}</strong></span>
          </div>

          <div class="group-status">
            <el-progress
                :percentage="getProgressPercentage(product)"
                :status="product.currentMembers >= product.minGroupSize ? 'success' : ''"
                :stroke-width="18"
            />
            <p class="member-count">
              已有 <strong>{{ product.currentMembers }}</strong>/{{ product.minGroupSize }} 人参与
            </p>
          </div>

          <div class="action-buttons">
            <el-select v-model="product.selectedGroupSize" placeholder="选择成团人数" style="width: 150px; margin-right: 10px;">
              <el-option
                  v-for="size in [2, 3, 4]"
                  :key="size"
                  :label="`${size}人团`"
                  :value="size"
                  :disabled="product.currentMembers >= size"
              />
            </el-select>

            <el-button
                type="warning"
                size="large"
                @click="joinGroup(product)"
                :disabled="!product.selectedGroupSize || product.currentMembers >= product.selectedGroupSize"
            >
              {{ getButtonText(product) }}
            </el-button>
          </div>

          <div class="remaining-time" v-if="product.endTime">
            ⏰ 剩余时间：{{ formatTime(product.endTime) }}
          </div>
        </div>
      </div>
    </div>

    <!-- 我的拼团 -->
    <div class="my-groups" v-if="token">
      <h3>我的拼团</h3>
      <div v-if="myGroups.length === 0" class="empty-tip">暂无参与的拼团</div>
      <div v-for="group in myGroups" :key="group.id" class="my-group-item">
        <div class="group-header">
          <span class="product-name">{{ group.productName }}</span>
          <el-tag :type="group.status === 'success' ? 'success' : group.status === 'failed' ? 'danger' : 'warning'">
            {{ getStatusText(group.status) }}
          </el-tag>
        </div>
        <div class="group-details">
          <p>成团人数：{{ group.groupSize }}人 | 当前人数：{{ group.currentMembers }}人</p>
          <p>单价：¥{{ group.unitPrice }} | 总价：¥{{ group.totalPrice }}</p>
          <p>截止时间：{{ group.endTime }}</p>
        </div>
      </div>
    </div>

    <el-dialog v-model="showDeliveryDialog" title="选择配送方式" width="500px" :close-on-click-modal="false">
      <div class="delivery-types">
        <div class="delivery-type" :class="{ active: deliveryType === 'delivery' }" @click="deliveryType = 'delivery'">
          <div class="delivery-icon">🚗</div>
          <div class="delivery-info">
            <div class="delivery-title">外卖配送</div>
            <div class="delivery-desc">送货上门，方便快捷</div>
          </div>
        </div>
        <div class="delivery-type" :class="{ active: deliveryType === 'pickup' }" @click="deliveryType = 'pickup'">
          <div class="delivery-icon">🏠</div>
          <div class="delivery-info">
            <div class="delivery-title">到店自提</div>
            <div class="delivery-desc">到店自取，立即可取</div>
          </div>
        </div>
      </div>

      <div v-if="deliveryType === 'delivery'" class="delivery-form">
        <div class="form-section">
          <h4>📍 收货地址</h4>
          <div v-if="addressList.length > 0" class="address-list">
            <div v-for="(addr, index) in addressList" :key="index" class="address-item" :class="{ active: selectedAddressIndex === index }" @click="selectAddress(index)">
              <div class="address-radio">
                <span v-if="selectedAddressIndex === index">✓</span>
              </div>
              <div class="address-content">
                <div class="address-name">{{ addr.name }} {{ addr.phone }}</div>
                <div class="address-detail">{{ addr.detail }}</div>
              </div>
            </div>
            <div class="add-new-address" @click="addNewAddress">
              <span class="add-icon">+</span>
              <span>新增收货地址</span>
            </div>
          </div>
          <el-form v-if="showNewAddressForm" :model="address" label-width="80px">
            <el-form-item label="收货人">
              <el-input v-model="address.name" placeholder="请输入收货人姓名" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="address.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="详细地址">
              <el-input v-model="address.detail" placeholder="请输入详细地址" />
            </el-form-item>
            <div class="address-actions">
              <el-button @click="cancelAddAddress">取消</el-button>
              <el-button type="primary" @click="saveNewAddress">保存地址</el-button>
            </div>
          </el-form>
          <div v-if="addressList.length === 0 && !showNewAddressForm" class="no-address-tip">
            <p>暂无收货地址，请添加一个</p>
            <el-button type="primary" @click="addNewAddress">添加收货地址</el-button>
          </div>
        </div>

        <div class="form-section">
          <h4>⏰ 配送时间</h4>
          <div class="delivery-time-options">
            <div class="time-option" :class="{ active: timeOption === 'immediate' }" @click="timeOption = 'immediate'">
              <span>立即配送</span>
              <span class="time-desc">预计30分钟内送达</span>
            </div>
            <div class="time-option" :class="{ active: timeOption === 'schedule' }" @click="timeOption = 'schedule'">
              <span>预约配送</span>
              <span class="time-desc">选择指定时间</span>
            </div>
          </div>
          <el-select v-model="selectedTime" placeholder="请选择配送时间" v-if="timeOption === 'schedule'" class="time-select">
            <el-option v-for="time in timeOptions" :key="time" :label="time" :value="time" />
          </el-select>
        </div>
      </div>

      <template v-slot:footer>
        <el-button @click="showDeliveryDialog = false">取消</el-button>
        <el-button type="warning" @click="confirmDelivery">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPayDialog" title="拼团成功 - 选择支付方式" width="500px" :close-on-click-modal="false">
      <div class="pay-info">
        <p>拼团商品：<strong>{{ payOrder.productName }}</strong></p>
        <p>应付金额：<strong class="pay-amount">¥{{ payOrder.totalPrice }}</strong></p>
        <p v-if="deliveryType === 'delivery'" class="delivery-info-text">
          🚗 外卖配送 - {{ address.name }} {{ address.phone }} {{ address.detail }}
        </p>
        <p v-if="deliveryType === 'delivery' && timeOption === 'immediate'" class="delivery-time-text">
          ⏰ 立即配送（预计30分钟内送达）
        </p>
        <p v-if="deliveryType === 'delivery' && timeOption === 'schedule'" class="delivery-time-text">
          ⏰ 预约配送：{{ selectedTime }}
        </p>
        <p v-if="deliveryType === 'pickup'" class="delivery-info-text">
          🏠 到店自提
        </p>
      </div>
      <div class="pay-methods">
        <div class="pay-method" :class="{ active: payMethod === 'wechat' }" @click="payMethod = 'wechat'">
          <img :src="wechatImg" alt="微信支付" />
          <span>微信支付</span>
        </div>
        <div class="pay-method" :class="{ active: payMethod === 'alipay' }" @click="payMethod = 'alipay'">
          <img :src="alipayImg" alt="支付宝" />
          <span>支付宝</span>
        </div>
      </div>
      <div class="pay-qrcode" v-if="payMethod">
        <img :src="payMethod === 'wechat' ? wechatImg : alipayImg" />
        <p class="pay-tip">请扫描二维码完成支付</p>
      </div>
      <template v-slot:footer>
        <el-button @click="showPayDialog = false">取消</el-button>
        <el-button type="warning" @click="confirmPay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 拼团组件 - Groupbuy.vue
 * 功能：展示拼团商品列表，支持用户选择成团人数并加入拼团，拼团成功后进行支付和配送选择
 */
import { ref, reactive, computed, onMounted, watch } from 'vue'
import axios from '../axios'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import dayjs from 'dayjs'
import wechatImg from '@/images/wechat.jpg'
import alipayImg from '@/images/alipay.jpg'

// 路由和状态管理
const router = useRouter()
const store = useStore()
const token = ref(localStorage.getItem('token'))

// 弹窗状态控制
const showDeliveryDialog = ref(false) // 配送方式选择弹窗
const showPayDialog = ref(false)      // 支付方式选择弹窗
const payMethod = ref('')             // 支付方式（wechat/alipay）
const payOrder = ref({ productName: '', totalPrice: '' }) // 待支付订单信息

// 配送相关状态
const deliveryType = ref('delivery')   // 配送类型（delivery:外卖配送, pickup:到店自提）
const timeOption = ref('immediate')   // 时间选项（immediate:立即配送, schedule:预约配送）
const selectedTime = ref('')          // 预约配送时间
const showNewAddressForm = ref(false) // 是否显示新增地址表单
const selectedAddressIndex = ref(0)   // 当前选中地址索引
const addressList = ref([])           // 地址列表

// 当前选中地址对象
const address = reactive({
  name: '',
  phone: '',
  detail: ''
})

/**
 * 加载用户地址列表
 * 优先从localStorage的addressList获取，若无则从address获取单个地址
 * 并自动选中上次保存的地址或第一个地址
 */
const loadAddresses = () => {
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
    const savedSelected = localStorage.getItem('address')
    if (savedSelected) {
      const selectedAddr = JSON.parse(savedSelected)
      const foundIndex = addressList.value.findIndex(
        addr => addr.name === selectedAddr.name && 
                addr.phone === selectedAddr.phone && 
                addr.detail === selectedAddr.detail
      )
      if (foundIndex !== -1) {
        selectedAddressIndex.value = foundIndex
        Object.assign(address, addressList.value[foundIndex])
        return
      }
    }
    Object.assign(address, addressList.value[0])
    selectedAddressIndex.value = 0
  }
}

/**
 * 监听配送弹窗打开事件，打开时自动加载地址列表
 */
watch(showDeliveryDialog, (newVal) => {
  if (newVal) {
    loadAddresses()
  }
})

/**
 * 计算预约配送时间选项
 * 从当前时间开始，每20分钟一个时间段，共24个选项
 */
const timeOptions = computed(() => {
  const options = []
  const now = new Date()
  now.setMinutes(Math.ceil(now.getMinutes() / 20) * 20)
  
  for (let i = 0; i < 24; i++) {
    const time = new Date(now.getTime() + i * 20 * 60 * 1000)
    const hours = time.getHours().toString().padStart(2, '0')
    const minutes = time.getMinutes().toString().padStart(2, '0')
    options.push(`${hours}:${minutes}`)
  }
  return options
})

/**
 * 选择收货地址
 * @param {number} index - 地址列表索引
 */
const selectAddress = (index) => {
  selectedAddressIndex.value = index
  Object.assign(address, addressList.value[index])
}

/**
 * 显示新增地址表单
 */
const addNewAddress = () => {
  showNewAddressForm.value = true
  address.name = ''
  address.phone = ''
  address.detail = ''
}

/**
 * 取消新增地址，恢复之前选中的地址
 */
const cancelAddAddress = () => {
  showNewAddressForm.value = false
  if (addressList.value.length > 0) {
    Object.assign(address, addressList.value[selectedAddressIndex.value])
  }
}

/**
 * 保存新地址
 * 验证地址完整性后添加到地址列表并持久化到localStorage
 */
const saveNewAddress = () => {
  if (!address.name || !address.phone || !address.detail) {
    alert('请填写完整的收货地址')
    return
  }
  const newAddr = { ...address }
  addressList.value.push(newAddr)
  localStorage.setItem('addressList', JSON.stringify(addressList.value))
  selectedAddressIndex.value = addressList.value.length - 1
  showNewAddressForm.value = false
  alert('地址保存成功！')
}

/**
 * 确认配送方式选择
 * 外卖配送时验证地址和时间，自提直接进入支付环节
 */
const confirmDelivery = () => {
  if (deliveryType.value === 'delivery') {
    if (!address.name || !address.phone || !address.detail) {
      alert('请填写完整的收货地址')
      return
    }
    if (timeOption.value === 'schedule' && !selectedTime.value) {
      alert('请选择预约配送时间')
      return
    }
    localStorage.setItem('address', JSON.stringify(address))
    if (addressList.value.length === 0 || !addressList.value.find(a => a.name === address.name && a.phone === address.phone)) {
      addressList.value.push({ ...address })
      localStorage.setItem('addressList', JSON.stringify(addressList.value))
    }
  }
  showDeliveryDialog.value = false
  showPayDialog.value = true
}

/**
 * 模拟拼团商品数据
 * 包含商品基本信息、拼团配置和当前参与人数
 */
const products = ref([
  {
    id: 1,
    name: '草莓小蛋糕',
    description: '新鲜草莓搭配香浓奶油，甜美可口',
    originalPrice: 68,
    image: require('@/picture/20-17.jpg'),
    minGroupSize: 2,
    currentMembers: 1,
    selectedGroupSize: null,
    endTime: dayjs().add(2, 'hour').valueOf()
  },
  {
    id: 2,
    name: '巧克力慕斯杯',
    description: '浓郁巧克力慕斯，丝滑细腻',
    originalPrice: 45,
    image: require('@/picture/20-18.jpg'),
    minGroupSize: 3,
    currentMembers: 2,
    selectedGroupSize: null,
    endTime: dayjs().add(3, 'hour').valueOf()
  },
  {
    id: 3,
    name: '提拉米苏盒子',
    description: '经典意式甜品，咖啡与可可的完美融合',
    originalPrice: 88,
    image: require('@/picture/20-19.jpg'),
    minGroupSize: 4,
    currentMembers: 3,
    selectedGroupSize: null,
    endTime: dayjs().add(5, 'hour').valueOf()
  },
  {
    id: 4,
    name: '芝士蛋糕块',
    description: '浓郁芝士香味，口感绵密',
    originalPrice: 58,
    image: require('@/picture/20-20.jpg'),
    minGroupSize: 2,
    currentMembers: 0,
    selectedGroupSize: null,
    endTime: dayjs().add(4, 'hour').valueOf()
  },
  {
    id: 5,
    name: '抹茶麻薯蛋糕',
    description: '清新抹茶搭配Q弹麻薯，口感丰富',
    originalPrice: 78,
    image: require('@/picture/20-21.jpg'),
    minGroupSize: 3,
    currentMembers: 1,
    selectedGroupSize: null,
    endTime: dayjs().add(6, 'hour').valueOf()
  },
  {
    id: 6,
    name: '巧克力熔岩蛋糕',
    description: '外酥里嫩，浓郁巧克力流心',
    originalPrice: 98,
    image: require('@/picture/20-22.jpg'),
    minGroupSize: 4,
    currentMembers: 2,
    selectedGroupSize: null,
    endTime: dayjs().add(8, 'hour').valueOf()
  }
])

// 我的拼团记录列表
const myGroups = ref([])

/**
 * 获取拼团折扣标签
 * @param {number} minGroupSize - 最小成团人数
 * @returns {string} 折扣标签（如"9折"）
 */
const getDiscountTag = (minGroupSize) => {
  const discounts = { 2: '9折', 3: '8折', 4: '7折' }
  return discounts[minGroupSize] || ''
}

/**
 * 计算拼团价格
 * @param {number} originalPrice - 原价
 * @param {number} groupSize - 成团人数
 * @returns {string} 折后价格（保留两位小数）
 */
const calculatePrice = (originalPrice, groupSize) => {
  const discounts = { 2: 0.9, 3: 0.8, 4: 0.7 }
  const discount = discounts[groupSize] || 1
  return (originalPrice * discount).toFixed(2)
}

/**
 * 获取拼团进度百分比
 * @param {object} product - 商品对象
 * @returns {number} 进度百分比（0-100）
 */
const getProgressPercentage = (product) => {
  if (!product.selectedGroupSize) {
    return Math.floor((product.currentMembers / product.minGroupSize) * 100)
  }
  return Math.floor((product.currentMembers / product.selectedGroupSize) * 100)
}

/**
 * 获取按钮显示文字
 * @param {object} product - 商品对象
 * @returns {string} 按钮文字
 */
const getButtonText = (product) => {
  if (!product.selectedGroupSize) return '选择成团人数'
  if (product.currentMembers >= product.selectedGroupSize) return '已满员'
  return `加入${product.selectedGroupSize}人团`
}

/**
 * 格式化拼团剩余时间
 * @param {number} endTime - 结束时间戳
 * @returns {string} 格式化后的剩余时间
 */
const formatTime = (endTime) => {
  const now = dayjs()
  const end = dayjs(endTime)
  const diff = end.diff(now, 'minute')

  if (diff <= 0) return '已结束'
  const hours = Math.floor(diff / 60)
  const minutes = diff % 60
  return `${hours}小时${minutes}分钟`
}

/**
 * 获取拼团状态文字
 * @param {string} status - 状态值（pending/success/failed）
 * @returns {string} 状态中文描述
 */
const getStatusText = (status) => {
  const statusMap = {
    pending: '进行中',
    success: '已成功',
    failed: '已失败'
  }
  return statusMap[status] || status
}

/**
 * 加入拼团核心逻辑
 * 验证登录状态和成团人数选择，创建拼团记录，检查是否成团成功
 * @param {object} product - 拼团商品对象
 */
const joinGroup = (product) => {
  // 登录验证
  if (!token.value) {
    alert('请先登录！')
    router.push('/login')
    return
  }

  // 成团人数选择验证
  if (!product.selectedGroupSize) {
    alert('请选择成团人数')
    return
  }

  // 计算价格
  const unitPrice = parseFloat(calculatePrice(product.originalPrice, product.selectedGroupSize))
  const totalPrice = unitPrice * product.selectedGroupSize

  // 创建拼团记录
  const newGroup = {
    id: Date.now(),
    productId: product.id,
    productName: product.name,
    groupSize: product.selectedGroupSize,
    currentMembers: product.currentMembers + 1,
    unitPrice: unitPrice,
    totalPrice: totalPrice,
    status: 'pending',
    endTime: dayjs().add(24, 'hour').format('YYYY-MM-DD HH:mm:ss'),
    createTime: dayjs().format('YYYY-MM-DD HH:mm:ss')
  }

  // 添加到我的拼团列表（置顶）
  myGroups.value.unshift(newGroup)

  // 更新商品当前参与人数
  product.currentMembers += 1

  // 检查是否成团成功
  if (product.currentMembers >= product.selectedGroupSize) {
    newGroup.status = 'success'
    payOrder.value = {
      productName: product.name,
      totalPrice: totalPrice.toFixed(2)
    }
    payMethod.value = ''
    deliveryType.value = 'delivery'
    timeOption.value = 'immediate'
    selectedTime.value = ''
    showDeliveryDialog.value = true
  } else {
    alert(`成功加入${product.selectedGroupSize}人团，还差${product.selectedGroupSize - product.currentMembers}人即可成团！`)
  }

  // 重置成团人数选择
  product.selectedGroupSize = null

  // 尝试同步到后端（失败时使用本地数据）
  axios.post('/group/join', newGroup).catch(err => {
    console.log("后端未响应，已本地保存")
  })
}

/**
 * 确认支付
 * 创建订单数据并保存到Vuex和localStorage，同时尝试同步到后端
 */
const confirmPay = () => {
  if (!payMethod.value) {
    alert('请选择支付方式')
    return
  }
  const methodName = payMethod.value === 'wechat' ? '微信支付' : '支付宝'
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const orderId = 'PT' + Date.now() // PT前缀表示拼团订单
  const deliveryTimeValue = timeOption.value === 'immediate' ? '立即配送' : selectedTime.value
  const orderAddr = deliveryType.value === 'delivery' ? { ...address } : null
  
  // 后端订单数据格式
  const orderData = {
    orderId: orderId,
    userId: user.id,
    goodsName: payOrder.value.productName,
    items: JSON.stringify([{ goodsName: payOrder.value.productName, price: payOrder.value.totalPrice, count: 1 }]),
    totalAmount: payOrder.value.totalPrice,
    payMethod: methodName,
    status: '已支付',
    deliveryType: deliveryType.value,
    address: deliveryType.value === 'delivery' ? JSON.stringify(orderAddr) : '',
    deliveryTime: deliveryTimeValue,
    createTime: dayjs().format('YYYY-MM-DD HH:mm:ss')
  }

  // 本地订单数据格式
  const localOrder = {
    orderId: orderId,
    items: [{ goodsName: payOrder.value.productName, price: payOrder.value.totalPrice, count: 1 }],
    totalAmount: payOrder.value.totalPrice,
    payMethod: methodName,
    status: '已支付',
    createTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    deliveryType: deliveryType.value,
    address: orderAddr,
    deliveryTime: deliveryTimeValue
  }

  // 保存到Vuex和localStorage
  store.state.orderList.unshift(localOrder)
  localStorage.setItem('orderList', JSON.stringify(store.state.orderList))

  // 同步到后端
  axios.post('/order', orderData).then(res => {
    console.log('拼团订单同步成功', res.data)
  }).catch(err => {
    console.error('拼团订单同步失败', err)
  })
  
  // 关闭支付弹窗，重置状态
  showPayDialog.value = false
  payMethod.value = ''
  alert(`支付成功！感谢您的购买（${methodName}）`)
  
  // 跳转：自提跳订单详情，外卖跳订单列表
  if (deliveryType.value === 'pickup') {
    router.push(`/orderdetail?orderId=${orderId}`)
  } else {
    router.push('/order')
  }
}

/**
 * 组件挂载时尝试从后端加载拼团记录
 */
onMounted(() => {
  loadGroupsFromBackend()
})

/**
 * 从后端加载我的拼团记录
 * 失败时使用本地数据
 */
const loadGroupsFromBackend = () => {
  axios.get('/group/my').then(res => {
    if (res.data && res.data.length > 0) {
      myGroups.value = res.data
    }
  }).catch(err => {
    console.log("使用本地数据")
  })
}
</script>

<style scoped lang="less">
.group-buy-page {
  padding: 20px;

  h2 {
    color: #D2691E;
    margin-bottom: 24px;
    font-size: 26px;
  }

  h3 {
    color: #333;
    margin: 30px 0 16px;
    font-size: 20px;
  }

  .group-info {
    margin-bottom: 30px;

    .el-alert p {
      margin: 8px 0;
      line-height: 1.6;
    }
  }

  .group-products {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
    gap: 24px;
    margin-bottom: 40px;

    .product-card {
      background: #fff;
      border-radius: 12px;
      overflow: hidden;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      transition: transform 0.3s, box-shadow 0.3s;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
      }

      .product-image {
        position: relative;
        width: 100%;
        height: 200px;
        overflow: hidden;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        .discount-tag {
          position: absolute;
          top: 10px;
          right: 10px;
          background: linear-gradient(135deg, #ff6b6b, #ee5a6f);
          color: #fff;
          padding: 6px 12px;
          border-radius: 20px;
          font-weight: bold;
          font-size: 14px;
        }
      }

      .product-info {
        padding: 20px;

        h3 {
          margin: 0 0 8px;
          font-size: 18px;
          color: #333;
        }

        .description {
          color: #666;
          font-size: 14px;
          margin-bottom: 16px;
          line-height: 1.6;
        }

        .price-info {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 16px;
          padding: 12px;
          background: #fff5f0;
          border-radius: 8px;

          .original-price {
            color: #999;
            text-decoration: line-through;
            font-size: 14px;
          }

          .group-price {
            color: #D2691E;
            font-size: 16px;

            strong {
              font-size: 24px;
            }
          }
        }

        .group-status {
          margin-bottom: 16px;

          .member-count {
            margin-top: 8px;
            color: #666;
            font-size: 14px;
            text-align: center;
          }
        }

        .action-buttons {
          display: flex;
          align-items: center;
          margin-bottom: 12px;
        }

        .remaining-time {
          color: #ff6b6b;
          font-size: 13px;
          font-weight: bold;
        }
      }
    }
  }

  .my-groups {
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

    .my-group-item {
      border-bottom: 1px solid #f0f0f0;
      padding: 16px 0;

      &:last-child {
        border-bottom: none;
      }

      .group-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;

        .product-name {
          font-weight: bold;
          font-size: 16px;
          color: #333;
        }
      }

      .group-details {
        p {
          margin: 6px 0;
          color: #666;
          font-size: 14px;
        }
      }
    }
  }

  .pay-info {
    text-align: center;
    margin-bottom: 20px;
    font-size: 16px;

    .pay-amount {
      color: #D2691E;
      font-size: 28px;
    }
  }

  .pay-methods {
    display: flex;
    justify-content: center;
    gap: 30px;
    margin-bottom: 20px;

    .pay-method {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      padding: 16px 24px;
      border: 2px solid #e0e0e0;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        border-color: #D2691E;
      }

      &.active {
        border-color: #D2691E;
        background: #fff5f0;
      }

      img {
        width: 50px;
        height: 50px;
        object-fit: contain;
      }

      span {
        font-size: 14px;
        color: #333;
      }
    }
  }

  .pay-qrcode {
    text-align: center;
    margin: 10px 0;

    img {
      width: 220px;
      height: 220px;
      object-fit: contain;
      border: 1px solid #eee;
      border-radius: 8px;
      padding: 10px;
    }

    .pay-tip {
      margin-top: 10px;
      color: #999;
      font-size: 14px;
    }
  }

  .delivery-types {
    display: flex;
    gap: 20px;
    margin-bottom: 24px;

    .delivery-type {
      flex: 1;
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 16px;
      border: 2px solid #e0e0e0;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        border-color: #D2691E;
      }

      &.active {
        border-color: #D2691E;
        background: #fff5f0;
      }

      .delivery-icon {
        font-size: 32px;
      }

      .delivery-info {
        flex: 1;

        .delivery-title {
          font-weight: bold;
          color: #333;
          font-size: 16px;
        }

        .delivery-desc {
          color: #999;
          font-size: 13px;
          margin-top: 4px;
        }
      }
    }
  }

  .delivery-form {
    .form-section {
      margin-bottom: 20px;

      h4 {
        margin-bottom: 12px;
        color: #333;
        font-size: 14px;
      }

      .address-list {
        display: flex;
        flex-direction: column;
        gap: 10px;

        .address-item {
          display: flex;
          align-items: flex-start;
          gap: 12px;
          padding: 12px;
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
            width: 18px;
            height: 18px;
            border-radius: 50%;
            border: 2px solid #e0e0e0;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;

            span {
              color: #D2691E;
              font-size: 12px;
              font-weight: bold;
            }
          }

          .address-content {
            flex: 1;

            .address-name {
              font-size: 14px;
              font-weight: bold;
              color: #333;
              margin-bottom: 4px;
            }

            .address-detail {
              font-size: 13px;
              color: #999;
            }
          }
        }

        .add-new-address {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 8px;
          padding: 12px;
          border: 2px dashed #D2691E;
          border-radius: 8px;
          cursor: pointer;
          color: #D2691E;
          font-size: 14px;
          margin-top: 8px;

          &:hover {
            background: #fff5f0;
          }

          .add-icon {
            font-size: 20px;
            font-weight: bold;
          }
        }
      }

      .address-actions {
        display: flex;
        gap: 10px;
        margin-top: 12px;
      }

      .no-address-tip {
        text-align: center;
        padding: 20px;
        color: #999;
      }
    }

    .delivery-time-options {
      display: flex;
      gap: 16px;
      margin-bottom: 12px;

      .time-option {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 12px;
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

        span:first-child {
          font-weight: bold;
          color: #333;
          font-size: 14px;
        }

        .time-desc {
          color: #999;
          font-size: 12px;
          margin-top: 4px;
        }
      }
    }

    .time-select {
      width: 100%;
    }
  }

  .delivery-info-text, .delivery-time-text {
    color: #666;
    font-size: 14px;
    margin-top: 8px !important;
  }
}
</style>
