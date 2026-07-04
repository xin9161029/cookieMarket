<template>
  <div class="cart-page">
    <h2>🛒 我的购物车</h2>
    <el-table :data="cartList" style="width: 100%" empty-text="购物车是空的，快去选购蛋糕吧~">
      <el-table-column prop="goodsName" label="蛋糕名称" />
      <el-table-column prop="price" label="单价（元）" />
      <el-table-column label="数量" width="180">
        <template #default="scope">
          <div class="count-control">
            <el-button size="small" @click="changeCount(scope.row.id, -1)" :disabled="scope.row.count <= 1">-</el-button>
            <span class="count-num">{{ scope.row.count }}</span>
            <el-button size="small" @click="changeCount(scope.row.id, 1)">+</el-button>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="totalPrice" label="小计（元）" />
      <el-table-column label="操作">
        <template #default="scope">
          <el-button type="danger" size="small" @click="removeItem(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="cart-footer" v-if="cartList.length > 0">
      <span class="cart-total">合计：<strong>¥{{ totalAmount }}</strong></span>
      <el-button type="warning" size="large" @click="showDeliveryDialog = true">去结算</el-button>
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

      <div v-if="deliveryType === 'delivery'" class="delivery-form">//仅对外面展示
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
<!--            //220timeoption计算属性-->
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

    <el-dialog v-model="showPayDialog" title="选择支付方式" width="500px" :close-on-click-modal="false">
      <div class="pay-info">
        <p>应付金额：<strong class="pay-amount">¥{{ totalAmount }}</strong></p>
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
        <img :src="payMethod === 'wechat' ? wechatImg : alipayImg" :alt="payMethod === 'wechat' ? '微信支付二维码' : '支付宝二维码'" />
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
import { computed, ref, reactive, watch } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import wechatImg from '@/images/wechat.jpg'
import alipayImg from '@/images/alipay.jpg'

const router = useRouter()
const store = useStore()

const showDeliveryDialog = ref(false)
const showPayDialog = ref(false)
const payMethod = ref('')
const deliveryType = ref('delivery')
const timeOption = ref('immediate')
const selectedTime = ref('')
const currentOrderId = ref('')
const showNewAddressForm = ref(false)
const selectedAddressIndex = ref(0)
const addressList = ref([])

const address = reactive({
  name: '',
  phone: '',
  detail: ''
})
//加载地址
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
  //选择地址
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

watch(showDeliveryDialog, (newVal) => {
  if (newVal) {
    loadAddresses()
  }
})
//从购物车获取商品列表
const cartList = computed(() => store.state.cartList)
//计算金额
const totalAmount = computed(() => {
  return cartList.value.reduce((sum, item) => sum + parseFloat(item.totalPrice), 0).toFixed(2)
})
//计算配送时间选项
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
//修改数量方法
//修改数量
const changeCount = (id, delta) => {
  store.commit('changeCount', { id, delta })
}
//删除
const removeItem = (id) => {
  store.commit('removeFromCart', id)
}

//选择地址
const selectAddress = (index) => {
  selectedAddressIndex.value = index
  Object.assign(address, addressList.value[index])
}

//新增地址
const addNewAddress = () => {
  showNewAddressForm.value = true
  address.name = ''
  address.phone = ''
  address.detail = ''
}

//取消新增地址
const cancelAddAddress = () => {
  showNewAddressForm.value = false
  if (addressList.value.length > 0) {
    Object.assign(address, addressList.value[selectedAddressIndex.value])
  }
}

//保存新地址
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

//确认配送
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

//确认支付
const confirmPay = () => {
  if (!payMethod.value) {
    alert('请选择支付方式')
    return
  }
  const methodName = payMethod.value === 'wechat' ? '微信支付' : '支付宝'
  const deliveryTimeValue = timeOption.value === 'immediate' ? '立即配送' : selectedTime.value
  
  currentOrderId.value = store.commit('createOrder', {
    items: cartList.value,
    totalAmount: totalAmount.value,
    payMethod: methodName,
    deliveryType: deliveryType.value,
    address: deliveryType.value === 'delivery' ? address : null,
    deliveryTime: deliveryTimeValue
  })
  
  store.commit('clearCart')
  showPayDialog.value = false
  payMethod.value = ''
  alert(`支付成功！感谢您的购买（${methodName}）`)
  
  if (deliveryType.value === 'pickup') {
    router.push(`/orderdetail?orderId=${currentOrderId.value}`)
  } else {
    router.push('/order')
  }
}
</script>

<style scoped lang="less">
.cart-page {
  background: #fff;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  h2 {
    color: #D2691E;
    margin-bottom: 20px;
  }

  .count-control {
    display: flex;
    align-items: center;
    gap: 8px;

    .count-num {
      min-width: 30px;
      text-align: center;
      font-size: 16px;
      font-weight: bold;
      color: #D2691E;
    }
  }

  .cart-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 20px;

    .cart-total {
      font-size: 18px;
      color: #333;

      strong {
        color: #D2691E;
        font-size: 24px;
      }
    }
  }

  .delivery-types {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-bottom: 20px;

    .delivery-type {
      display: flex;
      align-items: center;
      gap: 16px;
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
        .delivery-title {
          font-size: 16px;
          font-weight: bold;
          color: #333;
        }

        .delivery-desc {
          font-size: 14px;
          color: #999;
          margin-top: 4px;
        }
      }
    }
  }

  .delivery-form {
    background: #fafafa;
    border-radius: 8px;
    padding: 16px;

    .form-section {
      margin-bottom: 16px;

      h4 {
        margin-bottom: 12px;
        color: #333;
      }
    }

    .delivery-time-options {
      display: flex;
      gap: 12px;
      margin-bottom: 12px;

      .time-option {
        padding: 10px 20px;
        border: 2px solid #e0e0e0;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        text-align: center;

        &:hover {
          border-color: #D2691E;
        }

        &.active {
          border-color: #D2691E;
          background: #fff5f0;
        }

        span {
          display: block;
          font-size: 14px;
        }

        .time-desc {
          font-size: 12px;
          color: #999;
          margin-top: 4px;
        }
      }
    }

    .time-select {
      width: 100%;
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
      }

      .add-new-address {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        padding: 12px;
        border: 2px dashed #e0e0e0;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        color: #999;
        font-size: 14px;

        &:hover {
          border-color: #D2691E;
          color: #D2691E;
        }

        .add-icon {
          font-size: 20px;
          font-weight: bold;
        }
      }
    }

    .address-actions {
      display: flex;
      justify-content: flex-end;
      gap: 10px;
      margin-top: 16px;
    }

    .no-address-tip {
      text-align: center;
      padding: 20px;

      p {
        color: #999;
        margin-bottom: 12px;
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

    .delivery-info-text, .delivery-time-text {
      font-size: 14px;
      color: #666;
      margin-top: 8px;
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
}
</style>