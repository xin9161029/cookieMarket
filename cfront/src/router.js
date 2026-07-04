import { createRouter, createWebHashHistory } from 'vue-router'
import Index from '@/components/index.vue'
import GoodsCart from '@/components/GoodsCart.vue'
import Register from './components/Register.vue'
import Login from './components/Login.vue'
import UserCenter from './components/UserCenter.vue'
import Order from './components/Order.vue'
import GoodsDetails from '@/components/GoodsDetails.vue'
import GoodsReview from '@/components/GoodsReview.vue'
import Groupbuy from '@/components/Groupbuy.vue'
import CakeCustom from '@/components/CakeCustom.vue'
import OrderDetail from '@/components/OrderDetail.vue'

const router = createRouter({
    history: createWebHashHistory(),
    routes: [
        {
            path: '/',
            name: '首页',
            meta: { title: '首页' },
            component: Index
        },
        {
            path: '/goodsdetails',
            name: '服装详情',
            meta: { title: '服装详情' },
            component: GoodsDetails
        },
        {
            path: '/register',
            name: '注册',
            meta: { title: '注册' },
            component: Register
        },
        {
            path: '/login',
            name: '登录',
            meta: { title: '登录' },
            component: Login
        },
        {
            path: '/Cart',
            name: '购物车',
            meta: { title: '购物车', requiresAuth: true },
            component: GoodsCart
        },
        {
            path: '/order',
            name: '订单',
            meta: { title: '订单', requiresAuth: true },
            component: Order
        },
        {
            path: '/usercenter',
            name: '个人中心',
            meta: { title: '个人中心', requiresAuth: true },
            component: UserCenter
        },
        {
            path: '/review',
            name: '商品评价',
            meta: { title: '商品评价' },
            component: GoodsReview
        },
        {
            path: '/groupbuy',
            name: '蛋糕拼团',
            meta: { title: '蛋糕拼团' },
            component: Groupbuy
        },
        {
            path: '/cakecustom',
            name: '蛋糕定制',
            meta: { title: '蛋糕定制', requiresAuth: true },
            component: CakeCustom
        },
        {
            path: '/orderdetail',
            name: '订单详情',
            meta: { title: '订单详情', requiresAuth: true },
            component: OrderDetail
        }


    ]
})

router.beforeEach((to, from, next) => {
    if (to.matched.some(record => record.meta.requiresAuth)) {
        const token = localStorage.getItem('token')
        if (!token) {
            alert("请先登录！")
            next('/login')
        } else {
            next()
        }
    } else {
        next()
    }
})

export default router
