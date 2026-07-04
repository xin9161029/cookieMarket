const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 8082,
    proxy: {
      '/CookiesMarket': {
        target: 'http://localhost:8087',
        changeOrigin: true,
      }
    }
  },
  lintOnSave: false
})
