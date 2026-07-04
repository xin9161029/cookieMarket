<template>
  <div class="manage-page">
    <div class="search-bar">
      <el-input v-model="searchName" placeholder="搜索商品名称" style="width: 200px" />
      <el-button type="primary" @click="loadGoods">搜索</el-button>
      <el-button type="success" @click="showAddDialog = true">添加商品</el-button>
    </div>

    <el-table :data="goodsList" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="商品名称" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="scope">¥{{ scope.row.price }}</template>
      </el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="image" label="图片" width="100">
        <template #default="scope">
          <el-image v-if="scope.row.image" :src="'/CookiesMarket/picture/' + scope.row.image" style="width: 50px; height: 50px" />
          <span v-else>无</span>
        </template>
      </el-table-column>
      <el-table-column prop="typeId" label="分类ID" width="80" />
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="editGoods(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteGoods(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAddDialog" :title="editGoodsData.id ? '编辑商品' : '添加商品'" width="500px">
      <el-form :model="editGoodsData" label-width="80px">
        <el-form-item label="商品名称">
          <el-input v-model="editGoodsData.name" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input v-model="editGoodsData.price" type="number" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editGoodsData.description" type="textarea" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            class="upload-demo"
            :action="'/CookiesMarket/upload/image'"
            :on-success="handleImageUpload"
            :on-error="handleImageError"
            :file-list="imageFileList"
            accept="image/jpeg,image/png,image/gif"
            :show-file-list="false"
          >
            <el-button size="small" type="primary">点击上传图片</el-button>
          </el-upload>
          <el-image 
            v-if="editGoodsData.image" 
            :src="'/CookiesMarket/picture/' + editGoodsData.image" 
            style="width: 100px; height: 100px; margin-top: 10px" 
          />
          <span v-else-if="uploading" style="margin-left: 10px">上传中...</span>
          <span v-else style="margin-left: 10px; color: #999">请上传图片</span>
        </el-form-item>
        <el-form-item label="分类ID">
          <el-input v-model="editGoodsData.typeId" type="number" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveGoods">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 商品管理组件 - GoodsManage.vue
 * 功能：管理商品列表，支持搜索、添加、编辑、删除商品，以及商品图片上传
 */
import { ref, reactive, onMounted } from 'vue'
import axios from '../axios'

// 商品列表
const goodsList = ref([])
// 搜索关键词
const searchName = ref('')
// 是否显示添加/编辑弹窗
const showAddDialog = ref(false)
// 图片上传状态
const uploading = ref(false)
// 上传文件列表
const imageFileList = ref([])

/**
 * 商品编辑表单数据
 * id为空时为添加商品，有值时为编辑商品
 */
const editGoodsData = reactive({
  id: '',
  name: '',
  price: '',
  description: '',
  image: '',
  typeId: 1
})

/**
 * 加载商品列表
 * 支持按商品名称搜索
 */
const loadGoods = () => {
  axios.get('/allGoods', {
    params: { name: searchName.value }
  }).then(res => {
    goodsList.value = res.data || []
  }).catch(err => {
    console.log(err)
  })
}

/**
 * 编辑商品
 * 将选中商品数据填充到表单并打开编辑弹窗
 * @param {object} row - 商品行数据
 */
const editGoods = (row) => {
  Object.assign(editGoodsData, row)
  imageFileList.value = []
  showAddDialog.value = true
}

/**
 * 删除商品
 * 确认后调用后端接口删除商品
 * @param {object} row - 商品行数据
 */
const deleteGoods = (row) => {
  if (confirm(`确定删除商品 "${row.name}" 吗？`)) {
    axios.post('/goods/delete', { id: row.id }).then(res => {
      if (res.data.code === 200) {
        alert('删除成功')
        loadGoods()
      } else {
        alert(res.data.msg)
      }
    }).catch(err => {
      console.log(err)
      alert('删除失败')
    })
  }
}

/**
 * 图片上传成功回调
 * @param {object} response - 上传响应数据
 */
const handleImageUpload = (response) => {
  uploading.value = false
  if (response.code === 200) {
    editGoodsData.image = response.data
    alert('图片上传成功')
  } else {
    alert(response.msg || '图片上传失败')
  }
}

/**
 * 图片上传失败回调
 */
const handleImageError = () => {
  uploading.value = false
  alert('图片上传失败，请重试')
}

/**
 * 保存商品
 * 根据id判断是添加还是更新，验证表单后调用对应接口
 */
const saveGoods = () => {
  if (!editGoodsData.name || !editGoodsData.price) {
    alert('请填写商品名称和价格')
    return
  }
  if (!editGoodsData.image) {
    alert('请上传商品图片')
    return
  }
  const url = editGoodsData.id ? '/goods/update' : '/goods/add'
  axios.post(url, editGoodsData).then(res => {
    if (res.data.code === 200) {
      alert('保存成功')
      showAddDialog.value = false
      loadGoods()
      Object.assign(editGoodsData, { id: '', name: '', price: '', description: '', image: '', typeId: 1 })
      imageFileList.value = []
    } else {
      alert(res.data.msg)
    }
  }).catch(err => {
    console.log(err)
    alert('保存失败')
  })
}

/**
 * 组件挂载时加载商品列表
 */
onMounted(() => {
  loadGoods()
})
</script>

<style scoped>
.manage-page {
  padding: 20px;
}

.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.upload-demo {
  margin-bottom: 10px;
}
</style>
