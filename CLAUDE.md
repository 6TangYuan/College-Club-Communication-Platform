# 修仙社团 (Cultivation Club)

大学社团 Web 管理系统，现代国潮修仙主题。

## 技术栈

- **后端**: Spring Boot 3.2.6 + Java 17 + MyBatis-Plus 3.5.6 + MySQL 8.0 + Redis + JJWT 0.12.5
- **前端**: Vue 3 + Vant UI + Vite + TypeScript
- **构建**: Maven (后端), npm (前端)
- **测试**: JUnit 5 + Mockito 5 (spring-boot-starter-test)
- **API 文档**: Knife4j (springdoc-openapi) → http://localhost:8080/doc.html

## 启动命令

- 后端: `mvn spring-boot:run -Dspring-boot.run.profiles=dev` (端口 8080)
- 前端: `cd frontend && npm run dev` (端口 5173)

## 目录结构

```
src/main/java/com/example/
├── CultivationClubApplication.java    # 启动类
├── common/                             # 通用组件
│   ├── R.java                          # 统一响应封装
│   ├── config/
│   │   ├── MybatisPlusConfig.java      # 分页插件
│   │   ├── RedisConfig.java            # Redis JSON 序列化
│   │   └── WebMvcConfig.java           # 拦截器 + CORS
│   ├── context/UserContext.java        # ThreadLocal 用户上下文
│   ├── dto/PageParams.java             # 分页参数
│   ├── exception/
│   │   ├── BusinessException.java      # 自定义业务异常
│   │   └── GlobalExceptionHandler.java # 全局异常处理
│   ├── interceptor/JwtInterceptor.java # JWT 鉴权拦截器
│   └── utils/JwtUtils.java             # JWT 令牌工具
├── module/
│   ├── auth/                           # 认证模块（微信登录、学号绑定、退出）
│   ├── club/                           # 宗门模块（列表/详情/更新）
│   ├── activity/                       # 历练模块（发布/列表/详情）
│   └── user/                           # 用户实体
```

## 重要约定

- 配置文件敏感信息（DB密码、JWT secret）通过 `${ENV_VAR:}` 从环境变量注入
- 本地开发用 `application-dev.yml`（已加入 .gitignore）
- 数据库密码在本地 dev profile 中
- 宗门状态: `0 = 运营中`, `1 = 封山修养`
