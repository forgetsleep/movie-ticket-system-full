# Movie Ticket System

一个基于 Vue3 + SpringBoot 的进阶电影购票系统，包含用户会员、支付、优惠券、影评推荐等完整功能。

## 技术栈

### 后端
- SpringBoot 3.2.x
- Spring Security + JWT
- MyBatis-Plus
- MySQL 8.0+
- Redis
- Knife4j (API 文档)

### 前端
- Vue 3.x
- Vue Router 4.x
- Pinia
- Element Plus
- Axios

## 项目结构

```
movie-ticket-system-full/
├── backend/          # SpringBoot 后端
│   ├── src/
│   ├── pom.xml
│   └── src/main/resources/sql/init.sql
└── frontend/         # Vue3 前端
    ├── src/
    ├── package.json
    └── vue.config.js
```

## 快速开始

### 1. 启动数据库

```bash
mysql -u root -p < backend/src/main/resources/sql/init.sql
```

### 2. 启动后端

```bash
cd backend
# 修改 application.yml 中的数据库密码
mvn spring-boot:run
```

### 3. 启动前端

```bash
cd frontend
npm install
npm run serve
```

### 4. 访问系统

- 前端地址: http://localhost:8081
- API 文档: http://localhost:8080/api/doc.html
- 默认管理员: admin / admin123

## 功能模块

- 用户认证与授权 (JWT)
- 会员等级与积分系统
- 电影与影院管理
- 在线选座购票
- 订单与支付 (支付宝/微信)
- 优惠券系统
- 影评与推荐

## 开发计划

- [x] 项目架构搭建
- [ ] 用户注册登录
- [ ] 电影列表与详情
- [ ] 选座功能
- [ ] 订单系统
- [ ] 支付集成
- [ ] 优惠券系统
- [ ] 影评推荐

## License

MIT
