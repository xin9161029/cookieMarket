import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
    {
        path: '/login',
        name: '登录',
        component: () => import('./components/AdminLogin.vue')
    },
    {
        path: '/',
        name: '首页',
        component: () => import('./components/AdminLayout.vue'),
        redirect: '/goods',
        children: [
            {
                path: 'goods',
                name: '商品管理',
                component: () => import('./components/GoodsManage.vue')
            },
            {
                path: 'orders',
                name: '订单管理',
                component: () => import('./components/OrderManage.vue')
            },
            {
                path: 'users',
                name: '用户管理',
                component: () => import('./components/UserManage.vue')
            },
            {
                path: 'reviews',
                name: '评价管理',
                component: () => import('./components/ReviewManage.vue')
            }
        ]
    }
]

const router = createRouter({
    history: createWebHashHistory(),
    routes
})

router.beforeEach((to) => {
    if (to.path !== '/login') {
        const token = localStorage.getItem('adminToken')
        if (!token) {
            return '/login'
        }
    }
})

export default router