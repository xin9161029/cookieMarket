# 🍪 CookiesMarket 蛋糕电商商城

> 基于 Vue3 + Servlet 的全栈烘焙电商系统，包含用户端与管理端双端，支持蛋糕定制、拼团购买、订单全流程管理（自提/外卖配送）、商品评价等核心功能。

## 📖 项目简介

本项目是一个完整的烘焙电商商城系统，采用前后端分离架构，分为**用户端（cfront）**和**管理端（cadmin）**两套前端应用，统一由 Java Servlet 后端提供服务。

### 核心功能

#### 🛒 用户端（cfront）
- **用户系统**：注册 / 登录 / 个人信息管理 / 修改密码
- **商品浏览**：首页展示 / 分类筛选 / 商品详情 / 搜索
- **蛋糕定制**：支持选择尺寸、口味、奶油、夹心、款式，实时计算价格
- **购物车**：商品加入购物车 / 批量结算
- **拼团购买**：参与拼团 / 自动成团 / 拼团订单管理
- **订单系统**：下单流程（选配送方式 → 选地址 → 支付）/ 订单详情进度追踪 / 历史订单
- **配送管理**：支持到店自提和外卖配送（含预约配送时间段选择）
- **地址管理**：收货地址增删改查 / 默认地址设置
- **商品评价**：订单完成后评价 / 评价列表展示 / 点赞互动

#### 🛠 管理端（cadmin）
- **管理员登录**：独立登录入口
- **商品管理**：商品上架 / 下架 / 编辑 / 图片上传 / 库存管理
- **订单管理**：查看所有订单 / 订单状态流转（开始制作 → 开始配送 → 已送达）
- **用户管理**：查看所有用户 / 切换管理员权限 / 用户地址查看
- **评价管理**：审核 / 删除用户评价

### 项目亮点

1. **前后端分离架构**：Vue3 + Servlet，通过 Axios + JSON 通信
2. **双端系统设计**：用户端与管理端独立部署，共享后端 API
3. **订单状态机**：完整的订单状态流转（已支付 → 制作中 → 配送中 → 已送达），前后端实时同步
4. **蛋糕定制实时计价**：根据用户选择动态计算价格
5. **拼团功能**：完整的拼团流程（加入拼团 → 自动成团 → 创建订单）
6. **CORS 跨域处理**：Filter 统一处理跨域请求
7. **Druid 连接池**：数据库连接池管理，提升性能
8. **Token 认证**：JWT Token 实现用户身份验证

---

## 🛠 技术栈

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue.js | 3.2.13 | 前端框架 |
| Vue Router | 4.6.4 (cfront) / 5.1.0 (cadmin) | 路由管理 |
| Vuex | 4.1.0 | 状态管理（用户端） |
| Element Plus | 2.14.2 | UI 组件库 |
| Axios | 1.18.1 | HTTP 请求 |
| Less | 4.6.7 | CSS 预处理器 |
| Vue CLI | 5.0.0 | 构建工具 |

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 1.8 | 编程语言 |
| Servlet | 4.0.1 | Web 框架 |
| JSP | 2.3.3 | 视图模板 |
| MySQL | 5.1.49 (驱动) | 数据库 |
| Druid | 1.2.20 | 数据库连接池 |
| commons-dbutils | 1.7 | JDBC 工具 |
| Jackson | 2.15.2 | JSON 序列化 |
| java-jwt | 4.4.0 | Token 认证 |
| Log4j | 1.2.17 | 日志记录 |

### 服务器与工具

| 技术 | 版本 | 用途 |
|------|------|------|
| Tomcat | 9.0.86 | Web 服务器 |
| Maven | 3.9.10 | 项目构建 |
| IntelliJ IDEA | 2024.3 | 开发工具 |

---

## 📁 项目结构

```
CookiesMarket/
├── cfront/                      # 用户端前端
│   ├── src/
│   │   ├── components/          # Vue 组件
│   │   │   ├── index.vue        # 首页
│   │   │   ├── CakeCustom.vue   # 蛋糕定制
│   │   │   ├── GoodsDetails.vue # 商品详情
│   │   │   ├── GoodsCart.vue    # 购物车
│   │   │   ├── GoodsReview.vue  # 商品评价
│   │   │   ├── Groupbuy.vue     # 拼团
│   │   │   ├── Order.vue        # 我的订单
│   │   │   ├── OrderDetail.vue  # 订单详情
│   │   │   ├── Login.vue        # 登录
│   │   │   ├── Register.vue     # 注册
│   │   │   ├── UserCenter.vue   # 个人中心
│   │   │   ├── Header.vue       # 头部导航
│   │   │   └── Footer.vue       # 底部
│   │   ├── axios.js             # Axios 配置
│   │   ├── store.js             # Vuex 状态管理
│   │   └── router.js            # 路由配置
│   └── package.json
│
├── cadmin/                      # 管理端前端
│   ├── src/
│   │   ├── components/
│   │   │   ├── AdminLogin.vue   # 管理员登录
│   │   │   ├── AdminLayout.vue  # 管理端布局
│   │   │   ├── GoodsManage.vue  # 商品管理
│   │   │   ├── OrderManage.vue  # 订单管理
│   │   │   ├── UserManage.vue   # 用户管理
│   │   │   └── ReviewManage.vue # 评价管理
│   └── package.json
│
├── src/main/                    # 后端
│   ├── java/com/xxxy/zjx/
│   │   ├── dao/                 # 数据访问层
│   │   │   ├── BaseDao.java     # DAO 接口
│   │   │   ├── UserDao.java     # 用户 DAO
│   │   │   ├── GoodsDao.java    # 商品 DAO
│   │   │   ├── OrderDao.java    # 订单 DAO
│   │   │   └── TypeDao.java     # 类型 DAO
│   │   ├── model/               # 实体类
│   │   │   ├── User.java
│   │   │   ├── Goods.java
│   │   │   ├── Order.java
│   │   │   ├── Type.java
│   │   │   └── Page.java
│   │   ├── servlet/             # Servlet 控制层
│   │   │   ├── userServlet.java     # 用户登录注册
│   │   │   ├── GoodsServlet.java    # 商品列表
│   │   │   ├── OrderServlet.java    # 订单创建查询
│   │   │   ├── OrderStatusServlet.java # 订单状态更新
│   │   │   ├── AdminOrdersServlet.java # 管理端订单
│   │   │   ├── AddressServlet.java  # 地址管理
│   │   │   ├── ReviewServlet.java   # 评价管理
│   │   │   ├── ImageUploadServlet.java # 图片上传
│   │   │   └── CorsFilter.java      # 跨域过滤器
│   │   └── utils/
│   │       ├── DruidUtils.java      # 连接池工具
│   │       └── TokenUtils.java      # Token 工具
│   ├── resources/
│   │   └── druid.properties.example # 数据库配置模板
│   └── webapp/
│       └── WEB-INF/
│           └── web.xml             # Servlet 注册
│
├── src/test/                    # 测试代码
├── pom.xml                      # Maven 配置
└── README.md
```

---

## 🚀 本地运行

### 环境要求

- **JDK** 1.8+
- **Maven** 3.6+
- **Node.js** 16+ (推荐 18 LTS)
- **MySQL** 5.7+ 或 8.0
- **Tomcat** 9.0+
- **IntelliJ IDEA**（推荐）

### 步骤一：数据库准备

1. 创建数据库并导入数据

```sql
CREATE DATABASE cookieshop CHARACTER SET utf8mb4;
USE cookieshop;
-- 导入项目提供的 SQL 脚本（如有）
```

2. 配置数据库连接

复制配置模板并修改：

```bash
cp src/main/resources/druid.properties.example src/main/resources/druid.properties
```

编辑 `src/main/resources/druid.properties`，填入你的 MySQL 信息：

```properties
driverClassName=com.mysql.jdbc.Driver
url=jdbc:mysql://localhost:3306/cookieshop?useSSL=false&characterEncoding=utf8
username=root
password=你的MySQL密码
```

### 步骤二：后端启动

1. 使用 Maven 编译打包

```bash
mvn clean package
```

2. 将生成的 `target/CookiesMarket.war` 部署到 Tomcat

   - **方式一**：复制 war 包到 Tomcat 的 `webapps/` 目录
   - **方式二**：在 IntelliJ IDEA 中配置 Tomcat 运行，部署 war exploded

3. 启动 Tomcat，访问 `http://localhost:8087/CookiesMarket/` 验证后端启动成功

### 步骤三：前端启动

**用户端（cfront）：**

```bash
cd cfront
npm install
npm run serve
# 访问 http://localhost:8080
```

**管理端（cadmin）：**

```bash
cd cadmin
npm install
npm run serve
# 访问 http://localhost:8081
```

### 步骤四：访问系统

| 端 | 地址 | 默认账号 |
|----|------|----------|
| 用户端 | http://localhost:8081 | 自行注册 |
| 管理端 | http://localhost:8082 | admin / admin |

> 💡 前端默认通过 `http://localhost:8087/CookiesMarket` 访问后端 API，如后端端口不同，请修改 `cfront/src/axios.js` 和 `cadmin/src/axios.js` 中的 `baseURL`。

---

## 🎬 演示视频

点击下方图片观看完整项目演示视频（Bilibili）：

[![项目演示视频](docs/images/home.png)](https://www.bilibili.com/video/BV1sTut6yEgX)

> 📺 视频内容：用户端首页浏览 → 蛋糕定制实时计价 → 拼团购买 → 下单支付流程 → 订单详情进度追踪 → 管理端订单状态流转

---

## 📸 项目截图

| 用户端首页 | 蛋糕定制 |
|-----------|---------|
| ![首页](docs/images/home.png) | ![蛋糕定制](docs/images/cake-custom.png) |

| 蛋糕拼团 | 我的订单 |
|---------|---------|
| ![拼团](docs/images/groupbuy.png) | ![订单](docs/images/order-list.png) |

| 管理端-商品管理 | 管理端-订单管理 |
|----------------|---------------|
| ![商品管理](docs/images/admin-goods.png) | ![订单管理](docs/images/admin-order.png) |

---

## 🔧 核心功能说明

### 订单状态流转

系统支持两种配送方式，订单状态流转如下：

**到店自提：**
```
已支付 → 制作中 → 已完成
```

**外卖配送：**
```
已支付 → 制作中 → 配送中 → 已完成
```

管理端通过按钮控制状态流转，前端订单详情页 3 秒自动刷新同步状态。

### 蛋糕定制实时计价

用户在 [CakeCustom.vue](cfront/src/components/CakeCustom.vue) 选择尺寸、口味、奶油、夹心、款式后，系统根据配置项实时计算总价，支持加入购物车或立即下单。

### 拼团功能

用户在 [Groupbuy.vue](cfront/src/components/Groupbuy.vue) 选择拼团人数参与拼团，达到人数自动成团并创建订单，进入支付流程。

---

## 📝 开发说明

### 代码规范

- 后端 Dao 层实现 [BaseDao](src/main/java/com/xxxy/zjx/dao/BaseDao.java) 接口，统一 CRUD 方法
- 使用 Druid 连接池管理数据库连接（[DruidUtils](src/main/java/com/xxxy/zjx/utils/DruidUtils.java)）
- Servlet 通过 `web.xml` 显式注册（Servlet 3.1 规范）
- 前端采用 Vue3 Composition API + Element Plus 组件库

### 常见问题

1. **端口被占用**：使用 `netstat -ano | findstr ":8087"` 查找占用进程，`taskkill /F /PID <PID>` 终止
2. **数据库连接失败**：检查 `druid.properties` 配置，确认 MySQL 服务已启动
3. **跨域问题**：后端已配置 [CorsFilter](src/main/java/com/xxxy/zjx/servlet/CorsFilter.java) 统一处理
4. **前端依赖安装失败**：尝试删除 `node_modules` 后重新 `npm install`

---

## 📄 License

本项目仅用于学习交流目的。

---

## 👤 作者

- GitHub: [@xin9161029](https://github.com/xin9161029)
- Gitee: [@xinxinxin-1029](https://gitee.com/xinxinxin-1029)
