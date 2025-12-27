# 机票系统前端

基于 Vue 3 和 Element Plus 构建的机票预订与管理系统前端。

## 环境要求

- Node.js 18+
- npm 或 yarn

## 安装说明

1. 克隆仓库
2. 安装依赖：

```bash
npm install
```

3. 启动开发服务器：

```bash
npm run dev
```

应用程序将运行在 `http://localhost:5173`

## 功能特性

### 用户功能
- 用户注册和登录
- 航班搜索和预订
- 订单管理
- 个人信息管理

### 管理员功能
- 管理航班（增删改查）
- 查看所有订单
- 管理用户和角色

## 技术栈

- Vue 3
- Vue Router 4
- Pinia 状态管理
- Element Plus UI 组件库
- Axios HTTP 客户端
- Vite 构建工具

## 项目结构

```
src/
├── assets/          # 静态资源
├── components/      # 可复用组件
├── views/           # 页面组件
│   ├── admin/       # 管理员页面
│   └── ...          # 其他页面
├── router/          # Vue Router 配置
├── store/           # Pinia 状态库
└── utils/           # 工具函数
```

## 默认账号

- 管理员：`admin / admin123`
- 普通用户：`user / admin123`