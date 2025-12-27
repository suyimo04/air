# 机票预订及管理系统

一个完整的机票预订与管理系统，采用 Spring Boot 后端和 Vue 3 前端。

## 概述

本项目是一个全栈 Web 应用程序，允许用户搜索、预订和管理机票。同时包含管理员后台，用于管理航班、订单和用户。

## 功能特性

### 用户功能
- 用户注册和身份验证
- 航班搜索与筛选
- 机票预订和支付模拟
- 订单管理（查看、取消）
- 个人信息管理

### 管理员功能
- 航班管理（增删改查）
- 订单管理（查看所有订单）
- 用户管理（查看、修改角色、删除）
- 仪表盘与统计数据

## 技术栈

### 后端
- Spring Boot 3.2.x
- Java 17
- Spring Security + JWT
- Spring Data JPA (Hibernate)
- MySQL 8.0+
- Lombok

### 前端
- Vue 3 + Vite
- Vue Router 4
- Pinia 状态管理
- Element Plus UI 组件库
- Axios HTTP 客户端

## 环境要求

- JDK 17
- MySQL 8.0+
- Node.js 18+
- Maven 3.8+

## 安装说明

### 后端设置
1. 进入 `server` 目录
2. 创建名为 `airticket_db` 的 MySQL 数据库
3. 如需修改数据库配置，请编辑 `src/main/resources/application.yml`
4. 运行应用程序：

```bash
cd server
mvn spring-boot:run
```

后端将运行在 `http://localhost:8080`

### 前端设置
1. 进入 `web` 目录
2. 安装依赖并启动开发服务器：

```bash
cd web
npm install
npm run dev
```

前端将运行在 `http://localhost:5173`

## 默认账号

- 管理员：`admin / admin123`
- 普通用户：`user / admin123`

## API 文档

后端提供基于 JWT 认证的 RESTful API。详细的 API 端点请参阅服务器 README。

## 项目结构

```
project-root/
├── server/                # Spring Boot 后端
│   ├── src/main/java/com/example/airticket/
│   │   ├── config/        # 配置类
│   │   ├── controller/    # REST 控制器
│   │   ├── service/       # 业务逻辑
│   │   ├── repository/    # 数据访问层
│   │   ├── entity/        # JPA 实体
│   │   ├── dto/           # 数据传输对象
│   │   └── exception/     # 异常处理器
│   └── src/main/resources/
│       ├── application.yml
│       ├── schema.sql
│       └── data.sql
└── web/                   # Vue 3 前端
    ├── src/
    │   ├── assets/
    │   ├── components/
    │   ├── views/
    │   │   └── admin/     # 管理员页面
    │   ├── router/
    │   ├── store/
    │   └── utils/
    ├── package.json
    └── vite.config.js
```

## CORS 配置

后端已配置允许来自 `http://localhost:5173`（默认前端端口）的请求。

## 安全性

- 基于 JWT 的身份验证
- 基于角色的授权（USER、ADMIN）
- 密码使用 BCrypt 哈希存储
- 输入验证与过滤