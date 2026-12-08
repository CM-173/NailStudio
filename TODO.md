# 上线前必须完成

- [ ] 把 application.properties 里的 jwt.secret 换成环境变量 JWT_SECRET
- [ ] 把数据库密码改成环境变量
- [ ] 关闭 Swagger 文档
- [ ] 关闭 SQL 日志（logging.level...=DEBUG）
- [ ] 把 server.port 改成 80 或反向代理