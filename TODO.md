# 上线前必须完成

- [ ] 把 application.properties 里的 jwt.secret 换成环境变量 JWT_SECRET
- [ ] 把数据库密码改成环境变量
- [ ] 关闭 Swagger 文档
- [ ] 关闭 SQL 日志（logging.level...=DEBUG）
- [ ] 把 server.port 改成 80 或反向代理
- [ ] 防止停用或降级最后一个 boss（需并发安全，Day55）
- [ ] 上线前所有测试账号改密（当前 boss 和 employee 都是 123456）
- [ ] GlobalExceptionHandler 的 @ExceptionHandler(Exception.class) 吞掉所有 4xx 异常，需加具体 handler 区分 404/405/415（Day55）
- [ ] 业务异常与校验失败目前返回 HTTP 200 + body code，长期应改为对应 HTTP 状态码（Day55 评估）

## 已完成

- [x] LoginInterceptor 解析 token 后查库校验 status=1，解决停用不即时生效（Day54 完成）