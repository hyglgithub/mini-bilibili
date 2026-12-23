# BiLike 视频平台

前端：`frontend/`（Next.js 16 + React 19 + Tailwind v4，基于 MIT 项目 KVideo 的 Liquid Glass 视觉体系改造，接入 `/api/v1`）；后端：Java 17 / Spring Boot 3.2.3 / MyBatis-Plus / PostgreSQL / Redis / RabbitMQ / MinIO。

## 模块

`model` · `common` · `web`（主应用 8081）· `admin`（管理端 8080）· `task`；包根 `com.bilike.*`，根坐标 `com.bilike:bilike`。

## 本地启动

```bash
docker compose up -d                                   # PostgreSQL / Redis / RabbitMQ / MinIO
cp web/src/main/resources/application-dev.yml.example web/src/main/resources/application-dev.yml
cp web/src/main/resources/application-dev.yml.example admin/src/main/resources/application-dev.yml
# 按实际环境填写两份 application-dev.yml（均被 .gitignore 排除）

mvn clean install                                      # 构建 + 23 个单测与契约测试
mvn -pl web spring-boot:run -Dspring-boot.run.profiles=dev
mvn -pl admin spring-boot:run -Dspring-boot.run.profiles=dev
cd frontend && npm install && npx next dev -H 0.0.0.0 -p 3000
bash scripts/verify.sh                                 # 5 步门禁；SKIP_BUILD=1 仅验证已启动服务
```

默认账号 `admin / 123456`；**前端 `http://127.0.0.1:3000/`**（登录、个性化推荐/热门/分页、点赞/投币/收藏/分享、评论发布与删除、投稿、收藏夹）；后端文档 `http://127.0.0.1:8081/doc.html`。前端通过 `next.config.ts` rewrites 把 `/api/v1/**` 代理到 `BILIKE_BACKEND`（默认 `http://127.0.0.1:8081`）。
连接信息见 `docs/连接信息.md`（含凭据，勿外泄）；CI 配置见 `.github/workflows/ci.yml`。

## 可执行规范

规范由代码与门禁强制执行，不维护描述性规范文档：

- `web/src/test/java/com/bilike/web/ArchitectureTest.java` — 包名/类名、唯一 `/api/v1` 路由、Service 命名、`@TableName` 与 `db/schema.sql` 一致、唯一认证头与响应体、无高危依赖/硬编码凭据、参数校验与写操作事务
- `scripts/verify.sh` — 构建与单测 + 冒烟 + 唯一路由契约 + 核心接口 + 管理端权限
