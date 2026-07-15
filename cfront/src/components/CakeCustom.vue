<template>
  <div class="cake-custom-page">
    <div class="page-header">
      <h2>🎂 蛋糕定制</h2>
      <p class="header-desc">打造专属于您的甜蜜时刻</p>
    </div>

    <div class="custom-layout">
      <div class="custom-left">
        <div class="preview-area">
          <div class="preview-image-box">
            <img v-if="cakeForm.image" :src="cakeForm.image" alt="上传照片" class="preview-img uploaded" />
            <img v-else :src="currentStyleImage" alt="蛋糕预览" class="preview-img" />
          </div>
          <div class="preview-info">
            <p class="preview-label">{{ cakeForm.styleName || '请选择蛋糕款式' }}</p>
            <p class="preview-specs" v-if="cakeForm.size">
              {{ cakeForm.size }} / {{ cakeForm.flavor || '未选择口味' }} / {{ cakeForm.cream || '未选择奶油' }}
            </p>
          </div>
        </div>

        <div class="price-box">
          <p class="price-label">实时总价</p>
          <p class="price-value">¥ {{ totalPrice.toFixed(2) }}</p>
          <div class="price-breakdown">
            <div v-if="sizePrice > 0" class="breakdown-item">
              <span>基础价格</span>
              <span>¥{{ sizePrice.toFixed(2) }}</span>
            </div>
            <div v-if="creamPrice !== 0" class="breakdown-item" :class="{ discount: creamPrice < 0 }">
              <span>{{ cakeForm.cream }}</span>
              <span>{{ creamPrice > 0 ? '+' : '' }}¥{{ creamPrice.toFixed(2) }}</span>
            </div>
            <div v-for="acc in accessoryPrices" :key="acc.name" class="breakdown-item">
              <span>{{ acc.name }}</span>
              <span>+¥{{ acc.price.toFixed(2) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="custom-right">
        <el-form label-width="100px" size="large">
          <el-divider content-position="left">📐 基础参数</el-divider>

          <el-form-item label="蛋糕尺寸">
            <div class="size-grid">
              <div
                  v-for="s in sizeOptions"
                  :key="s.value"
                  class="size-card"
                  :class="{ active: cakeForm.size === s.value }"
                  @click="cakeForm.size = s.value"
              >
                <div class="size-icon">{{ s.icon }}</div>
                <div class="size-name">{{ s.label }}</div>
                <div class="size-price">¥{{ s.price }}</div>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="蛋糕胚口味">
            <div class="flavor-grid">
              <div
                  v-for="f in flavorOptions"
                  :key="f.value"
                  class="flavor-card"
                  :class="{ active: cakeForm.flavor === f.value }"
                  @click="cakeForm.flavor = f.value"
              >
                <span>{{ f.label }}</span>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="奶油类型">
            <el-radio-group v-model="cakeForm.cream">
              <el-radio v-for="c in creamOptions" :key="c.value" :value="c.value">
                <span class="cream-label">{{ c.label }}</span>
                <span class="cream-price" :class="{ discount: c.price < 0 }">
                  {{ c.price === 0 ? '默认' : (c.price > 0 ? '+' : '') }}¥{{ c.price }}
                </span>
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="夹心馅料">
            <div class="filling-grid">
              <div
                  v-for="f in fillingOptions"
                  :key="f"
                  class="filling-card"
                  :class="{ active: cakeForm.filling === f }"
                  @click="cakeForm.filling = f"
              >
                <span>{{ f }}</span>
              </div>
            </div>
          </el-form-item>

          <el-divider content-position="left">🎨 外观自定义</el-divider>

          <el-form-item label="蛋糕款式">
            <div class="style-cards">
              <div
                  v-for="s in styleOptions"
                  :key="s.value"
                  class="style-card"
                  :class="{ active: cakeForm.styleName === s.value }"
                  @click="cakeForm.styleName = s.value"
              >
                <img :src="s.image" :alt="s.label" />
                <div class="style-info">
                  <p>{{ s.label }}</p>
                  <p class="style-desc">{{ s.desc }}</p>
                </div>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="祝福语">
            <el-input v-model="cakeForm.blessing" placeholder="请输入祝福语，如：生日快乐！" maxlength="50" show-word-limit />
          </el-form-item>

          <el-form-item label="上传照片">
            <el-upload
                action=""
                :auto-upload="false"
                :on-change="handleImageChange"
                :file-list="fileList"
                list-type="picture-card"
                :limit="1"
                accept="image/*"
            >
              <div class="upload-icon">
                <el-icon><Plus /></el-icon>
                <span>上传照片</span>
              </div>
            </el-upload>
            <p class="upload-tip">支持 jpg/png 格式，可在蛋糕上打印您的照片</p>
          </el-form-item>

          <el-divider content-position="left">🕯️ 配件选购</el-divider>

          <el-form-item label="配件">
            <div class="accessory-grid">
              <div
                  v-for="a in accessoryOptions"
                  :key="a.value"
                  class="accessory-card"
                  :class="{ active: cakeForm.accessories.includes(a.value) }"
                  @click="toggleAccessory(a.value)"
              >
                <span class="accessory-icon">{{ a.icon }}</span>
                <span class="accessory-name">{{ a.label }}</span>
                <span class="accessory-price">¥{{ a.price }}</span>
                <div class="check-mark" v-if="cakeForm.accessories.includes(a.value)">✓</div>
              </div>
            </div>
          </el-form-item>
        </el-form>

        <div class="action-buttons">
          <el-button type="warning" size="large" @click="addToCart">🛒 加入购物车</el-button>
          <el-button type="danger" size="large" @click="buyNow">⚡ 立即下单</el-button>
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

    <el-dialog v-model="showPayDialog" title="选择支付方式" width="500px" :close-on-click-modal="false">
      <div class="pay-info">
        <p>应付金额：<strong class="pay-amount">¥{{ totalPrice.toFixed(2) }}</strong></p>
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
import { ref, reactive, computed, watch } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import wechatImg from '../../../../red/radmin/src/images/wechat.jpg'
import alipayImg from '../../../../red/radmin/src/images/alipay.jpg'

const router = useRouter()
const store = useStore()
const fileList = ref([])
const showPayDialog = ref(false)
const showDeliveryDialog = ref(false)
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

const sizeOptions = [
  { label: '4寸', value: '4寸', price: 68, icon: '4"' },
  { label: '6寸', value: '6寸', price: 98, icon: '6"' },
  { label: '8寸', value: '8寸', price: 138, icon: '8"' },
  { label: '10寸', value: '10寸', price: 188, icon: '10"' }
]
const flavorOptions = [
  { label: '原味戚风', value: '原味戚风' },
  { label: '巧克力', value: '巧克力' },
  { label: '抹茶', value: '抹茶' },
  { label: '红丝绒', value: '红丝绒' }
]
const creamOptions = [
  { label: '动物奶油', value: '动物奶油', price: 0 },
  { label: '植物奶油', value: '植物奶油', price: -20 }
]
const fillingOptions = ['芒果', '草莓', '奥利奥', '榴莲']
const styleOptions = [
  { label: '简约款', value: '简约款', desc: '优雅简约，百搭之选', image: require('@/picture/20-23.jpg') },
  { label: '祝寿款', value: '祝寿款', desc: '寿桃装饰，福如东海', image: require('@/picture/20-24.jpg') },
  { label: '儿童款', value: '儿童款', desc: '卡通造型，童趣满满', image: require('@/picture/20-25.jpg') },
  { label: '纪念日款', value: '纪念日款', desc: '浪漫唯美，甜蜜回忆', image: require('@/picture/20-26.jpg') }
]
const accessoryOptions = [
  { label: '生日蜡烛', value: '蜡烛', price: 10, icon: '🕯️' },
  { label: '精美贺卡', value: '贺卡', price: 15, icon: '💌' },
  { label: '玩偶摆件', value: '玩偶摆件', price: 30, icon: '🧸' }
]

const cakeForm = reactive({
  size: '',
  flavor: '',
  cream: '',
  filling: '',
  styleName: '',
  blessing: '',
  accessories: [],
  image: ''
})

const currentStyleImage = computed(() => {
  const found = styleOptions.find(s => s.value === cakeForm.styleName)
  return found ? found.image : require('@/picture/20-1.jpg')
})

const sizePrice = computed(() => {
  const sizeItem = sizeOptions.find(s => s.value === cakeForm.size)
  return sizeItem ? sizeItem.price : 0
})

const creamPrice = computed(() => {
  const creamItem = creamOptions.find(c => c.value === cakeForm.cream)
  return creamItem ? creamItem.price : 0
})

const accessoryPrices = computed(() => {
  return cakeForm.accessories.map(a => {
    const acc = accessoryOptions.find(x => x.value === a)
    return { name: acc?.label || a, price: acc?.price || 0 }
  })
})

const totalPrice = computed(() => {
  let price = sizePrice.value + creamPrice.value
  cakeForm.accessories.forEach(a => {
    const acc = accessoryOptions.find(x => x.value === a)
    if (acc) price += acc.price
  })
  return Math.max(price, 0)
})

const toggleAccessory = (value) => {
  const index = cakeForm.accessories.indexOf(value)
  if (index > -1) {
    cakeForm.accessories.splice(index, 1)
  } else {
    cakeForm.accessories.push(value)
  }
}

const handleImageChange = (file) => {
  fileList.value = [file]
  const reader = new FileReader()
  reader.onload = (e) => {
    cakeForm.image = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

const checkLogin = () => {
  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录！')
    router.push('/login')
    return false
  }
  return true
}

const validateForm = () => {
  if (!cakeForm.size) { alert('请选择蛋糕尺寸'); return false }
  if (!cakeForm.flavor) { alert('请选择蛋糕胚口味'); return false }
  if (!cakeForm.cream) { alert('请选择奶油类型'); return false }
  if (!cakeForm.filling) { alert('请选择夹心馅料'); return false }
  if (!cakeForm.styleName) { alert('请选择蛋糕款式'); return false }
  return true
}

const addToCart = () => {
  if (!checkLogin()) return
  if (!validateForm()) return
  const goodsName = `${cakeForm.size}${cakeForm.flavor}${cakeForm.styleName}蛋糕`
  store.commit('addToCart', {
    id: Date.now(),
    name: goodsName,
    price: totalPrice.value
  })
  router.push('/Cart')
}

const buyNow = () => {
  if (!checkLogin()) return
  if (!validateForm()) return
  showDeliveryDialog.value = true
}

watch(showDeliveryDialog, (newVal) => {
  if (newVal) {
    loadAddresses()
  }
})

const selectAddress = (index) => {
  selectedAddressIndex.value = index
  Object.assign(address, addressList.value[index])
}

const addNewAddress = () => {
  showNewAddressForm.value = true
  address.name = ''
  address.phone = ''
  address.detail = ''
}

const cancelAddAddress = () => {
  showNewAddressForm.value = false
  if (addressList.value.length > 0) {
    Object.assign(address, addressList.value[selectedAddressIndex.value])
  }
}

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

const confirmPay = () => {
  if (!payMethod.value) {
    alert('请选择支付方式')
    return
  }
  const goodsName = `${cakeForm.size}${cakeForm.flavor}${cakeForm.styleName}蛋糕`
  const methodName = payMethod.value === 'wechat' ? '微信支付' : '支付宝'
  const deliveryTimeValue = timeOption.value === 'immediate' ? '立即配送' : selectedTime.value

  currentOrderId.value = store.commit('createOrder', {
    items: [{
      id: Date.now(),
      goodsName: goodsName,
      price: totalPrice.value,
      count: 1,
      totalPrice: totalPrice.value.toFixed(2)
    }],
    totalAmount: totalPrice.value.toFixed(2),
    payMethod: methodName,
    deliveryType: deliveryType.value,
    address: deliveryType.value === 'delivery' ? address : null,
    deliveryTime: deliveryTimeValue
  })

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
.cake-custom-page {
  padding: 20px 30px;

  .page-header {
    text-align: center;
    margin-bottom: 30px;

    h2 {
      color: #D2691E;
      margin-bottom: 8px;
      font-size: 32px;
    }

    .header-desc {
      color: #999;
      font-size: 16px;
    }
  }

  .custom-layout {
    display: flex;
    gap: 40px;
    max-width: 1200px;
    margin: 0 auto;

    .custom-left {
      width: 380px;
      flex-shrink: 0;

      .preview-area {
        background: #fff;
        border-radius: 16px;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
        overflow: hidden;

        .preview-image-box {
          position: relative;
          padding-top: 75%;

          .preview-img {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            object-fit: cover;

            &.uploaded {
              object-fit: contain;
              background: #f8f8f8;
            }
          }
        }

        .preview-info {
          padding: 20px;
          text-align: center;

          .preview-label {
            color: #D2691E;
            font-size: 20px;
            font-weight: bold;
            margin-bottom: 8px;
          }

          .preview-specs {
            color: #999;
            font-size: 14px;
          }
        }
      }

      .price-box {
        background: linear-gradient(135deg, #D2691E, #e8945a);
        border-radius: 16px;
        padding: 28px;
        margin-top: 20px;
        color: #fff;

        .price-label {
          font-size: 14px;
          opacity: 0.85;
          margin-bottom: 12px;
        }

        .price-value {
          font-size: 42px;
          font-weight: bold;
          margin-bottom: 20px;
        }

        .price-breakdown {
          border-top: 1px solid rgba(255, 255, 255, 0.3);
          padding-top: 16px;

          .breakdown-item {
            display: flex;
            justify-content: space-between;
            font-size: 13px;
            opacity: 0.9;
            margin-bottom: 8px;

            &.discount {
              color: #ffd700;
            }
          }
        }
      }
    }

    .custom-right {
      flex: 1;
      background: #fff;
      border-radius: 16px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
      padding: 35px;

      .size-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 12px;

        .size-card {
          text-align: center;
          border: 2px solid #eee;
          border-radius: 12px;
          padding: 16px 10px;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            border-color: #D2691E;
          }

          &.active {
            border-color: #D2691E;
            background: rgba(210, 105, 30, 0.08);
          }

          .size-icon {
            font-size: 28px;
            font-weight: bold;
            color: #D2691E;
            margin-bottom: 6px;
          }

          .size-name {
            font-size: 14px;
            color: #333;
            margin-bottom: 4px;
          }

          .size-price {
            font-size: 13px;
            color: #D2691E;
            font-weight: bold;
          }
        }
      }

      .flavor-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 12px;

        .flavor-card {
          text-align: center;
          border: 2px solid #eee;
          border-radius: 12px;
          padding: 12px;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            border-color: #D2691E;
          }

          &.active {
            border-color: #D2691E;
            background: rgba(210, 105, 30, 0.08);
          }

          img {
            width: 100%;
            height: 70px;
            object-fit: cover;
            border-radius: 8px;
            margin-bottom: 8px;
          }

          span {
            font-size: 13px;
            color: #333;
          }
        }
      }

      .cream-label {
        margin-right: 8px;
      }

      .cream-price {
        font-size: 13px;
        color: #D2691E;

        &.discount {
          color: #67c23a;
        }
      }

      .filling-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 10px;

        .filling-card {
          text-align: center;
          border: 2px solid #eee;
          border-radius: 20px;
          padding: 12px;
          cursor: pointer;
          transition: all 0.3s;
          font-size: 14px;
          color: #333;

          &:hover {
            border-color: #D2691E;
          }

          &.active {
            border-color: #D2691E;
            background: rgba(210, 105, 30, 0.08);
            color: #D2691E;
          }
        }
      }

      .style-cards {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;

        .style-card {
          border: 2px solid #eee;
          border-radius: 12px;
          overflow: hidden;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            border-color: #D2691E;
          }

          &.active {
            border-color: #D2691E;
            box-shadow: 0 0 12px rgba(210, 105, 30, 0.3);
          }

          img {
            width: 100%;
            height: 120px;
            object-fit: cover;
          }

          .style-info {
            padding: 12px;

            p {
              margin: 0;
              font-size: 14px;
              color: #333;
              font-weight: bold;
            }

            .style-desc {
              font-size: 12px;
              color: #999;
              font-weight: normal;
              margin-top: 4px;
            }
          }
        }
      }

      .upload-icon {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 30px;

        span {
          margin-top: 8px;
          font-size: 14px;
          color: #999;
        }
      }

      .upload-tip {
        color: #999;
        font-size: 12px;
        margin-top: 8px;
      }

      .accessory-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 12px;

        .accessory-card {
          position: relative;
          text-align: center;
          border: 2px solid #eee;
          border-radius: 12px;
          padding: 20px 12px;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            border-color: #D2691E;
          }

          &.active {
            border-color: #D2691E;
            background: rgba(210, 105, 30, 0.08);
          }

          .accessory-icon {
            font-size: 32px;
            margin-bottom: 8px;
          }

          .accessory-name {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 4px;
          }

          .accessory-price {
            font-size: 13px;
            color: #D2691E;
            font-weight: bold;
          }

          .check-mark {
            position: absolute;
            top: 8px;
            right: 8px;
            width: 20px;
            height: 20px;
            background: #D2691E;
            color: #fff;
            border-radius: 50%;
            font-size: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
          }
        }
      }

      .action-buttons {
        display: flex;
        justify-content: center;
        gap: 30px;
        margin-top: 35px;
        padding-top: 25px;
        border-top: 1px solid #f0f0f0;

        .el-button {
          padding: 14px 40px;
          font-size: 16px;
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

  .delivery-info-text, .delivery-time-text {
    font-size: 14px;
    color: #666;
    margin-top: 8px;
  }
}
</style>