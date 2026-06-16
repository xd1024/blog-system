# 个人博客系统

基于 **Spring Boot 3 + Vue 3** 的全栈个人博客系统，支持用户注册/登录、博客文章的增删改查与标题搜索，前后端分离架构。

> 项目成员：肖冬、聂奇宇

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.1.2 (JDK 17) |
| 持久层 | Spring Data JPA + MyBatis-Plus |
| 数据库 | MySQL 8.0 |
| 前端框架 | Vue 3 (Composition API) |
| 构建工具 | Vite |
| UI 组件库 | Element Plus |
| 状态管理 | Pinia |
| 路由 | Vue Router 4 |
| HTTP 客户端 | Axios |

---

## 功能

- 用户注册 / 登录（Token 鉴权）
- 用户名查重
- 博客文章列表（支持按标题模糊搜索）
- 博客详情查看
- 新增 / 编辑 / 删除博客
- 路由守卫（未登录重定向到登录页）
- 登录状态持久化（localStorage）

---

## 项目结构

```
├── blog-backend                 # 后端 Spring Boot 项目
│   ├── pom.xml
│   └── src/main/java/org/example/
│       ├── App.java                     # 启动类
│       ├── controller/
│       │   ├── BlogController.java      # 博客接口
│       │   └── UserController.java      # 用户接口
│       ├── entity/
│       │   ├── Blog.java                # 博客实体
│       │   └── User.java                # 用户实体
│       └── repository/
│           ├── BlogRepository.java      # 博客数据层
│           └── UserRepository.java      # 用户数据层
│
├── blog-frontend                # 前端 Vue 3 项目
│   ├── src/
│   │   ├── views/
│   │   │   ├── Login.vue                # 登录页
│   │   │   ├── Register.vue             # 注册页
│   │   │   ├── BlogList.vue             # 博客列表页
│   │   │   ├── AddBlog.vue              # 新增博客页
│   │   │   └── EditBlog.vue             # 编辑博客页
│   │   ├── router/index.js              # 路由配置 & 守卫
│   │   ├── stores/user.js               # Pinia 用户状态管理
│   │   └── utils/request.js             # Axios 封装
│   └── index.html
│
└── README.md
```

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 18+

### 1. 数据库初始化

```sql
CREATE DATABASE IF NOT EXISTS mysql_01 DEFAULT CHARSET utf8mb4;
```

启动项目后 JPA 会自动建表。

### 2. 修改后端数据库配置

编辑 `blog-backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mysql_01?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root        # 改为你的 MySQL 用户名
    password: root        # 改为你的 MySQL 密码
```

### 3. 启动后端

```bash
cd blog-backend
mvn spring-boot:run
```

后端运行在 http://localhost:80

### 4. 启动前端

```bash
cd blog-frontend
npm install
npm run dev
```

前端运行在 http://localhost:5173（Vite 默认端口）

### 5. 访问

浏览器打开 http://localhost:5173 ，注册账号后即可使用。

---

## API 接口

### 用户

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/user/check-username?username=xx` | 检查用户名是否存在 |
| POST | `/api/user/register` | 注册 |
| POST | `/api/user/login` | 登录 |

### 博客

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/blog` | 获取博客列表（可选 `?title=xx` 搜索） |
| GET | `/api/blog/{id}` | 获取博客详情 |
| POST | `/api/blog` | 新增博客 |
| PUT | `/api/blog/{id}` | 编辑博客 |
| DELETE | `/api/blog/{id}` | 删除博客 |

所有接口统一返回格式：

```json
{
  "code": 200,
  "msg": "操作说明",
  "data": { ... }
}
```

---

## 跨域处理

后端通过 `@CrossOrigin` 注解允许前端跨域访问，开发环境下前端通过 Axios 的 `baseURL` 指向 `http://localhost:80/api`。
