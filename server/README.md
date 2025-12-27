# 机票系统后端

基于 Spring Boot 构建的机票预订与管理系统后端。

## 环境要求

- JDK 17
- MySQL 8.0+
- Maven 3.8+

## 安装说明

1. 克隆仓库
2. 创建名为 `airticket_db` 的 MySQL 数据库
3. 在 `src/main/resources/application.yml` 中更新数据库配置
4. 使用 Maven 运行应用程序：

```bash
mvn spring-boot:run
```

## 默认账号

- 管理员：`admin / admin123`
- 普通用户：`user / admin123`

## API 端点

### 身份验证
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册

### 航班
- `GET /api/flights` - 获取所有航班（带分页和筛选）
- `GET /api/flights/{id}` - 根据 ID 获取航班
- `POST /api/flights` - 创建航班（仅管理员）
- `PUT /api/flights/{id}` - 更新航班（仅管理员）
- `DELETE /api/flights/{id}` - 删除航班（仅管理员）

### 订单
- `GET /api/orders` - 获取用户订单
- `POST /api/orders` - 创建订单
- `DELETE /api/orders/{id}` - 取消订单
- `GET /api/orders/admin` - 获取所有订单（仅管理员）

### 用户
- `GET /api/users/me` - 获取当前用户信息
- `PUT /api/users/me` - 更新用户资料

### 管理员
- `GET /api/admin/users` - 获取所有用户（仅管理员）
- `PUT /api/admin/users/{id}` - 更新用户角色（仅管理员）
- `DELETE /api/admin/users/{id}` - 删除用户（仅管理员）

## 安全性

- 基于 JWT 的身份验证
- 基于角色的授权（USER、ADMIN）
- 密码使用 BCrypt 哈希存储