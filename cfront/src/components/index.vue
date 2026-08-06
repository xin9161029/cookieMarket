<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import axios from '../axios'

const router = useRouter()
const store = useStore()

const goodsList = ref([])

//addToCart方法直接调用 Vuex：
const addToCart = (goods) => {
  store.commit('addToCart', goods)//把整个商品对象传给 store
  alert('您的蛋糕已在购物车等您~')
}

const loadGoods = () => {
  axios.get('/allGoods').then(res => {
    if (res.data && res.data.length > 0) {
      goodsList.value = res.data.map(item => ({
        ...item,
        image: `/CookiesMarket/picture/${item.image}`
      }))
    } else {
      goodsList.value = [
        { id: 1, name: '缤纷芭乐提拉米苏', price: 128, description: '芭乐与提拉米苏的创意融合，果香浓郁层次丰富', image: '/CookiesMarket/picture/20-1.jpg' },
        { id: 2, name: '巧克力星星千层碗', price: 98, description: '酥脆千层搭配浓郁巧克力，星星造型精致可爱', image: '/CookiesMarket/picture/20-2.jpg' },
        { id: 3, name: '伯牙绝弦抹茶慕斯', price: 108, description: '清新抹茶慕斯，茶香悠长，口感丝滑细腻', image: '/CookiesMarket/picture/20-3.jpg' },
        { id: 4, name: '开心果巴斯克草莓慕斯', price: 138, description: '开心果巴斯克搭配草莓慕斯，坚果与果香的完美碰撞', image: '/CookiesMarket/picture/20-4.jpg' },
        { id: 5, name: '双莓奶酪慕斯', price: 118, description: '双重莓果搭配奶酪慕斯，酸甜交织回味无穷', image: '/CookiesMarket/picture/20-5.jpg' },
        { id: 6, name: '蓝莓奶冻可可', price: 88, description: '蓝莓奶冻与可可的甜蜜组合，清新不腻', image: '/CookiesMarket/picture/20-6.jpg' },
        { id: 7, name: '五福盒子', price: 158, description: '五种口味一次满足，精美礼盒装，送礼佳品', image: '/CookiesMarket/picture/20-7.jpg' },
        { id: 8, name: '肉松小贝', price: 68, description: '松软蛋糕包裹肉松沙拉酱，咸甜交织经典口味', image: '/CookiesMarket/picture/20-8.jpg' },
        { id: 9, name: '杨梅荔枝便当盒子', price: 98, description: '杨梅与荔枝的夏日风味，清爽果香满满', image: '/CookiesMarket/picture/20-9.jpg' },
        { id: 10, name: '青青草原', price: 108, description: '清新绿色系甜品，仿佛置身草原般自然清爽', image: '/CookiesMarket/picture/20-10.jpg' },
        { id: 11, name: '芋泥芒果盒子', price: 88, description: '绵密芋泥搭配香甜芒果，双重口感层次分明', image: '/CookiesMarket/picture/20-11.jpg' },
        { id: 12, name: '奥利奥便当盒子', price: 78, description: '经典奥利奥风味，便当造型趣味十足', image: '/CookiesMarket/picture/20-12.jpg' },
        { id: 13, name: '星星巴斯克', price: 118, description: '巴斯克芝士蛋糕，星星造型外焦里嫩', image: '/CookiesMarket/picture/20-13.jpg' },
        { id: 14, name: '莓果小熊派对', price: 148, description: '多种莓果搭配可爱小熊造型，派对必备甜品', image: '/CookiesMarket/picture/20-14.jpg' },
        { id: 15, name: '樱雾赴甜', price: 128, description: '樱花风味甜品，粉嫩浪漫如赴一场甜蜜之约', image: '/CookiesMarket/picture/20-15.jpg' },
        { id: 16, name: '格纹甜心小方', price: 98, description: '格纹造型精致小方蛋糕，甜而不腻小巧可爱', image: '/CookiesMarket/picture/20-16.jpg' }
      ]
    }
  }).catch(() => {
    goodsList.value = [
      { id: 1, name: '缤纷芭乐提拉米苏', price: 128, description: '芭乐与提拉米苏的创意融合，果香浓郁层次丰富', image: '/CookiesMarket/picture/20-1.jpg' },
      { id: 2, name: '巧克力星星千层碗', price: 98, description: '酥脆千层搭配浓郁巧克力，星星造型精致可爱', image: '/CookiesMarket/picture/20-2.jpg' },
      { id: 3, name: '伯牙绝弦抹茶慕斯', price: 108, description: '清新抹茶慕斯，茶香悠长，口感丝滑细腻', image: '/CookiesMarket/picture/20-3.jpg' },
      { id: 4, name: '开心果巴斯克草莓慕斯', price: 138, description: '开心果巴斯克搭配草莓慕斯，坚果与果香的完美碰撞', image: '/CookiesMarket/picture/20-4.jpg' },
      { id: 5, name: '双莓奶酪慕斯', price: 118, description: '双重莓果搭配奶酪慕斯，酸甜交织回味无穷', image: '/CookiesMarket/picture/20-5.jpg' },
      { id: 6, name: '蓝莓奶冻可可', price: 88, description: '蓝莓奶冻与可可的甜蜜组合，清新不腻', image: '/CookiesMarket/picture/20-6.jpg' },
      { id: 7, name: '五福盒子', price: 158, description: '五种口味一次满足，精美礼盒装，送礼佳品', image: '/CookiesMarket/picture/20-7.jpg' },
      { id: 8, name: '肉松小贝', price: 68, description: '松软蛋糕包裹肉松沙拉酱，咸甜交织经典口味', image: '/CookiesMarket/picture/20-8.jpg' },
      { id: 9, name: '杨梅荔枝便当盒子', price: 98, description: '杨梅与荔枝的夏日风味，清爽果香满满', image: '/CookiesMarket/picture/20-9.jpg' },
      { id: 10, name: '青青草原', price: 108, description: '清新绿色系甜品，仿佛置身草原般自然清爽', image: '/CookiesMarket/picture/20-10.jpg' },
      { id: 11, name: '芋泥芒果盒子', price: 88, description: '绵密芋泥搭配香甜芒果，双重口感层次分明', image: '/CookiesMarket/picture/20-11.jpg' },
      { id: 12, name: '奥利奥便当盒子', price: 78, description: '经典奥利奥风味，便当造型趣味十足', image: '/CookiesMarket/picture/20-12.jpg' },
      { id: 13, name: '星星巴斯克', price: 118, description: '巴斯克芝士蛋糕，星星造型外焦里嫩', image: '/CookiesMarket/picture/20-13.jpg' },
      { id: 14, name: '莓果小熊派对', price: 148, description: '多种莓果搭配可爱小熊造型，派对必备甜品', image: '/CookiesMarket/picture/20-14.jpg' },
      { id: 15, name: '樱雾赴甜', price: 128, description: '樱花风味甜品，粉嫩浪漫如赴一场甜蜜之约', image: '/CookiesMarket/picture/20-15.jpg' },
      { id: 16, name: '格纹甜心小方', price: 98, description: '格纹造型精致小方蛋糕，甜而不腻小巧可爱', image: '/CookiesMarket/picture/20-16.jpg' }
    ]
    console.log('使用本地商品数据')
  })
}

onMounted(() => {
  loadGoods()
})
</script>

<template>
  <div class="index-page">
    <div class="banner">
      <h1> Sweet Cake 蛋糕商城</h1>
      <p>每一口都是甜蜜的享受，精选优质原料，纯手工制作</p>
      <div class="banner-tags">
        <span>生日蛋糕</span>
        <span>慕斯蛋糕</span>
        <span>芝士蛋糕</span>
        <span>提拉米苏</span>
      </div>
    </div>

    <div class="features">
      <div class="feature-item">
        <div class="feature-icon">🍰</div>
        <h3>新鲜制作</h3>
        <p>每日现做，保证新鲜口感</p>
      </div>
      <div class="feature-item">
        <div class="feature-icon">🚚</div>
        <h3>快速配送</h3>
        <p>下单后2小时内送达</p>
      </div>
      <div class="feature-item">
        <div class="feature-icon">🎁</div>
        <h3>精美包装</h3>
        <p>高端包装，送礼有面子</p>
      </div>
      <div class="feature-item">
        <div class="feature-icon">💯</div>
        <h3>品质保证</h3>
        <p>优质原料，安全放心</p>
      </div>
    </div>

    <div class="goods-section">
      <h2 class="section-title">🍰 人气商品推荐</h2>
      <div class="goods-grid">
        <div class="goods-card" v-for="item in goodsList" :key="item.id">
          <div class="goods-img">
            <img :src="item.image" :alt="item.name" />
          </div>
          <div class="goods-info">
            <h3>{{ item.name }}</h3>
            <p class="goods-desc">{{ item.description }}</p>
            <div class="goods-bottom">
              <span class="goods-price">¥{{ item.price }}</span>
              <button class="add-cart-btn" @click="addToCart(item)">加入购物车</button>
<!--             点击时，整个商品对象 item 被传入（包含 id、name、price、description、image 等字段）。-->
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.index-page {
  .banner {
    background: linear-gradient(135deg, #D2691E, #E8A87C);
    color: #fff;
    text-align: center;
    padding: 80px 20px;
    border-radius: 12px;
    margin-bottom: 40px;

    h1 {
      font-size: 40px;
      margin-bottom: 16px;
    }

    p {
      font-size: 18px;
      opacity: 0.9;
      margin-bottom: 24px;
    }

    .banner-tags {
      display: flex;
      justify-content: center;
      gap: 12px;
      flex-wrap: wrap;

      span {
        background: rgba(255, 255, 255, 0.25);
        padding: 6px 18px;
        border-radius: 20px;
        font-size: 14px;
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(255, 255, 255, 0.45);
        }
      }
    }
  }

  .features {
    display: flex;
    justify-content: space-around;
    gap: 20px;
    flex-wrap: wrap;
    margin-bottom: 50px;

    .feature-item {
      background: #fff;
      border-radius: 12px;
      padding: 30px 20px;
      text-align: center;
      flex: 1;
      min-width: 200px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      transition: transform 0.3s;

      &:hover {
        transform: translateY(-4px);
      }

      .feature-icon {
        font-size: 48px;
        margin-bottom: 12px;
      }

      h3 {
        color: #D2691E;
        margin-bottom: 8px;
        font-size: 18px;
      }

      p {
        color: #888;
        font-size: 14px;
      }
    }
  }

  .goods-section {
    .section-title {
      text-align: center;
      font-size: 28px;
      color: #D2691E;
      margin-bottom: 30px;
    }

    .goods-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
      gap: 24px;

      .goods-card {
        background: #fff;
        border-radius: 12px;
        overflow: hidden;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
        transition: transform 0.3s, box-shadow 0.3s;

        &:hover {
          transform: translateY(-6px);
          box-shadow: 0 6px 24px rgba(0, 0, 0, 0.15);

          .goods-img img {
            transform: scale(1.05);
          }
        }

        .goods-img {
          width: 100%;
          height: 200px;
          overflow: hidden;

          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            transition: transform 0.4s;
          }
        }

        .goods-info {
          padding: 16px;

          h3 {
            font-size: 17px;
            color: #333;
            margin: 0 0 8px;
          }

          .goods-desc {
            color: #999;
            font-size: 13px;
            line-height: 1.5;
            margin: 0 0 14px;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
          }

          .goods-bottom {
            display: flex;
            justify-content: space-between;
            align-items: center;

            .goods-price {
              color: #D2691E;
              font-size: 22px;
              font-weight: bold;
            }

            .add-cart-btn {
              background: linear-gradient(135deg, #D2691E, #E8A87C);
              color: #fff;
              border: none;
              padding: 6px 14px;
              border-radius: 20px;
              font-size: 13px;
              cursor: pointer;
              transition: opacity 0.3s;

              &:hover {
                opacity: 0.85;
              }
            }
          }
        }
      }
    }
  }
}
</style>
