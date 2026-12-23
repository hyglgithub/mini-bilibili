# AGENTS.md

本仓库 agent 文件规范，2026-12-22 生效。

**禁止在根目录新增日志、JSON、ZIP、截图、临时文本、一次性脚本。**

- **长期结论** → `docs/<file>`，扁平，不建子目录。
- **本次任务过程文件** → `workspace/<task>/<file>`，一个任务一个目录，目录内禁止子目录。
- **根目录只保留 `AGENTS.md`；源码模块和 `.workbuddy/` 下不写 agent 文件。**
- 已有文件就更新，不新建副本；任务结束后过程文件清理或随任务归档。
- 不复制凭据，连接信息只引用 `docs/连接信息.md`。
- `.workbuddy/memory/` 是系统固定路径，保持不动。

工程规范以代码与门禁为准，不维护描述性规范文档：
`web/src/test/java/com/bilike/web/ArchitectureTest.java` 与 `scripts/verify.sh`。

`workspace/` 已在 `.gitignore` 中忽略。
