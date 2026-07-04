import axios from 'axios'

const instance = axios.create({
    baseURL: '/CookiesMarket',
    timeout: 5000
})

instance.interceptors.request.use(config => {
    const token = localStorage.getItem('adminToken')
    if (token) {
        config.headers.Authorization = token
    }
    return config
}, error => {
    return Promise.reject(error)
})

instance.interceptors.response.use(response => {
    return response
}, error => {
    if (error.response && error.response.status === 401) {
        localStorage.removeItem('adminToken')
        localStorage.removeItem('admin')
        window.location.href = '/#/login'
    }
    return Promise.reject(error)
})

export default instance
