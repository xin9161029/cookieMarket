const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    proxy: {
      '/CookiesMarket': {
        target: 'http://localhost:8087',
        changeOrigin: true,
      }
    }
  },
  lintOnSave: false//关闭语法检查
})