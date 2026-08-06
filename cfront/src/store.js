import {createStore} from  "vuex";
import axios from "./axios"

const store = createStore({
    state:{
        user:null,
        cartList:[],
        orderList: JSON.parse(localStorage.getItem('orderList') || '[]')
    },
    mutations:{
        setUser(state, user) {
            state.user = user
        },
        loadCart(state) {
            state.cartList = JSON.parse(localStorage.getItem('cartList') || '[]')
        },
        addToCart(state, goods) {
            const exist = state.cartList.find(item => item.id === goods.id)
            if (exist) {
                // 已存在
                exist.count++
                exist.totalPrice = (exist.price * exist.count).toFixed(2)
            } else {
                // 不存在 → 新增一条购物车记录
                state.cartList.push({
                    id: goods.id,
                    goodsName: goods.name,  //name 映射成了 goodsName
                    price: goods.price,
                    count: 1,
                    totalPrice: goods.price.toFixed(2)
                })
            }
            //此时购物车数据保存在 state.cartList 和 localStorage 中。 然后购物车页面读取商品（GoodsCart.vue）
            localStorage.setItem('cartList', JSON.stringify(state.cartList))
        },
        // 修改购物车商品数量
        changeCount(state, { id, delta }) {
            const item = state.cartList.find(item => item.id === id)
            if (item) {
                item.count += delta
                if (item.count < 1) item.count = 1
                item.totalPrice = (item.price * item.count).toFixed(2)
                localStorage.setItem('cartList', JSON.stringify(state.cartList))
            }
        },
        // 从购物车移除商品
        removeFromCart(state, id) {
            state.cartList = state.cartList.filter(item => item.id !== id)
            localStorage.setItem('cartList', JSON.stringify(state.cartList))
        // 清空购物车
        },
        clearCart(state) {
            state.cartList = []
            localStorage.setItem('cartList', '[]')
        // 创建订单
        },
        createOrder(state, { items, totalAmount, payMethod, deliveryType, address, deliveryTime }) {
            const order = {
                orderId: 'CK' + Date.now(),
                items: JSON.parse(JSON.stringify(items)),
                totalAmount: totalAmount,
                payMethod: payMethod,
                status: '已支付',
                createTime: new Date().toLocaleString('zh-CN'),
                deliveryType: deliveryType || 'delivery',
                address: address || null,
                deliveryTime: deliveryTime || null
            }
            state.orderList.unshift(order)
            localStorage.setItem('orderList', JSON.stringify(state.orderList))

            const goodsName = items.map(item => item.goodsName).join('、')
            const user = JSON.parse(localStorage.getItem('user') || '{}')
            axios.post('/order', {//发送到orderservlet
                orderId: order.orderId,
                userId: user.id,
                goodsName: goodsName,
                items: JSON.stringify(order.items),
                totalAmount: order.totalAmount,
                payMethod: order.payMethod,
                status: order.status,
                createTime: order.createTime,
                deliveryType: order.deliveryType,
                address: JSON.stringify(order.address),
                deliveryTime: order.deliveryTime
            }).then(res => {
                console.log('订单同步成功', res.data)
            }).catch(err => {
                console.error('订单同步失败', err)
            })
            return order.orderId
        }
    }
})

store.commit('loadCart')

export default store
