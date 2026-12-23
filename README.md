# NailStudio 后端

美甲店管理系统的后端服务：Spring Boot 4.1.2 + MyBatis + MySQL。

## 功能

- 登录认证：JWT + BCrypt 密码，登录失败尝试次数限制
- 预约/订单管理：新增、修改、取消、完成，按状态/美甲师/日期范围/顾客关键字查询
- 员工账号管理：停用/激活、修改信息（仅老板）
- 文件上传：本地存储（`/uploads/**` 静态映射）

## 技术栈

- Java 21
- Spring Boot 4.1.2（Web MVC、Validation、Security/BCrypt）
- MyBatis（XML 映射）
- MySQL
- springdoc OpenAPI（`/swagger-ui.html`）

## 目录结构

```
src/main/java/com/example/nailstudio/
├── annotation/    自定义注解
├── common/        统一返回 Result
├── config/        WebMvc 配置、拦截器注册
├── constant/      常量
├── controller/    AuthController、OrderController、StaffController、FileController
├── dto/           请求参数对象
├── entity/        数据库实体
├── exception/     业务异常、全局异常处理
├── interceptor/   JWT 登录拦截器
├── mapper/        MyBatis Mapper 接口
├── service/       业务逻辑层
├── storage/       文件存储（LocalFileStorage）
├── util/          JwtUtil 等工具
└── vo/            返回视图对象
```

## 本地运行

1. 建库：`nail_studio`，导入 `src/main/resources/db/schema.sql`（如有）
2. 配置数据库连接（默认值见 `application.properties`：`localhost:3306` / `root` / `123456`）
3. 启动：

```powershell
mvn spring-boot:run
```

或打包：

```powershell
mvn package -DskipTests
java -jar target/NailStudio-1.0-SNAPSHOT.jar
```

默认端口 `8082`。

## 配置项（环境变量可覆盖）

| 环境变量 | 说明 | 本地默认 |
|---|---|---|
| `SERVER_PORT` | 服务端口 | `8082` |
| `DB_URL` | JDBC 连接串 | `jdbc:mysql://localhost:3306/nail_studio?...` |
| `DB_USER` / `DB_PASSWORD` | 数据库账号密码 | `root` / `123456` |
| `JWT_SECRET` | JWT 密钥（生产必须覆盖） | 本地开发默认值 |
| `STORAGE_UPLOAD_DIR` | 上传文件保存目录 | `D:/java/NailStudio/uploads` |
| `STORAGE_BASE_URL` | 文件对外访问基础 URL | `http://localhost:8082/uploads/` |
| `LOG_LEVEL` | 日志级别 | `DEBUG` |
| `SWAGGER_ENABLED` | 是否开启接口文档 | `true` |

## 部署要点

- 服务器上用 `/etc/nailstudio.env` 提供环境变量，systemd 托管
- Nginx 把 `/api/` 转发到 `127.0.0.1:8082/`（去掉 `/api` 前缀）
- 因此 `STORAGE_BASE_URL` 要写成 `http://<域名或IP>/api/uploads/`
