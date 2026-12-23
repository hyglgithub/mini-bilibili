# BiLike 视频平台 · 后端服务

Java 17 / Spring Boot 3.2.3 / MyBatis-Plus / PostgreSQL(Supabase) / Redis / RabbitMQ / MinIO。

## 模块

`model` · `common` · `web`（主应用 8081）· `admin`（8080）· `task`；包根 `com.bilike.*`，根坐标 `com.bilike:bilike`。

## 启动与验证

```bash
mvn -s workspace/refactor/settings-public.xml clean install
mvn -pl web spring-boot:run -Dspring-boot.run.profiles=dev \
  "-Dspring-boot.run.jvmArguments=-Dspring.data.redis.host=127.0.0.1 -Dspring.rabbitmq.host=127.0.0.1 -Dminio.endpoint=http://127.0.0.1:9000"
bash scripts/verify.sh               # 全量门禁：构建 + 契约测试 + 接口验证
SKIP_BUILD=1 bash scripts/verify.sh  # 仅验证已启动服务
```

默认账号 `admin / 123456`；文档 `http://127.0.0.1:8081/doc.html`；前端 `http://127.0.0.1:8081/`。
连接信息见 `docs/连接信息.md`（含凭据，勿外泄）。

## 可执行规范

规范由代码与门禁强制执行，不维护描述性规范文档：

- `web/src/test/java/com/bilike/web/ArchitectureTest.java` — 包名/类名、唯一 `/api/v1` 路由、Service 命名、`@TableName` 与 `db/schema.sql` 一致、唯一认证头与响应体
- `scripts/verify.sh` — 构建 + 单测 + 冒烟 + 唯一路由契约 + 核心接口
