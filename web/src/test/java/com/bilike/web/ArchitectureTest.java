package com.bilike.web;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 可执行工程规范：违反约定即构建失败，无需人工或文档复核。
 */
class ArchitectureTest {

    private static final Set<String> MODULES = Set.of("admin", "common", "model", "task", "web");
    private static final Pattern PACKAGE = Pattern.compile("(?m)^package\\s+com\\.bilike\\.([a-z]+)(\\.[a-z][a-z0-9.]*)?;");
    private static final Pattern REST_CONTROLLER = Pattern.compile("@RestController(?!Advice)");
    private static final Pattern MAPPING = Pattern.compile("@(Request|Get|Post|Put|Delete|Patch)Mapping\\(([^)]*)\\)");
    private static final Pattern PATH_LITERAL = Pattern.compile("\"([^\"]+)\"");
    private static final Pattern PATH_SEGMENT = Pattern.compile("^[a-z0-9-]+$|^\\{[a-zA-Z][a-zA-Z0-9]*\\}$");
    private static final Pattern TABLE_NAME = Pattern.compile("@TableName\\(\"([^\"]+)\"\\)");
    private static final Pattern CREATE_TABLE = Pattern.compile("(?i)CREATE\\s+TABLE\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?([a-z_][a-z0-9_]*)");

    /**
     * 定位项目根目录。
     *
     * @return 项目根目录路径
     */
    private static Path repoRoot() {
        Path dir = Path.of("").toAbsolutePath().normalize();
        while (dir != null) {
            if (Files.isRegularFile(dir.resolve("pom.xml")) && Files.isDirectory(dir.resolve("web"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("repo root not found");
    }

    /**
     * 枚举项目内所有 Java 主源码文件。
     *
     * @param root 根目录
     * @return 源码文件列表
     */
    private static List<Path> javaSources(Path root) throws IOException {
        try (Stream<Path> walk = Files.walk(root)) {
            return walk.filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> p.toString().contains("/src/main/java/") || p.toString().contains("\\src\\main\\java\\"))
                    .sorted().toList();
        }
    }

    /**
     * 按 UTF-8 编码读取文件内容。
     *
     * @param p 文件路径
     * @return 文件内容字符串
     */
    private static String read(Path p) throws IOException {
        return Files.readString(p, StandardCharsets.UTF_8);
    }

    /**
     * 验证包名与类名遵循约定。
     */
    @Test
    void packageAndClassNamesFollowConvention() throws IOException {
        Path root = repoRoot();
        for (Path file : javaSources(root)) {
            String text = read(file);
            String rel = root.relativize(file).toString().replace('\\', '/');
            Matcher pkg = PACKAGE.matcher(text);
            assertTrue(pkg.find(), "missing com.bilike package: " + rel);
            assertTrue(MODULES.contains(pkg.group(1)), "unknown module in package: " + rel);
            assertTrue(rel.startsWith(pkg.group(1) + "/src/main/java/com/bilike/" + pkg.group(1) + "/"),
                    "package does not match module/directory: " + rel);

            String className = file.getFileName().toString().replace(".java", "");
            assertTrue(className.matches("^[A-Z][A-Za-z0-9]*$"), "class must be UpperCamelCase: " + rel);
            assertTrue(text.contains("class " + className) || text.contains("interface " + className)
                            || text.contains("enum " + className) || text.contains("record " + className),
                    "file name must match top-level type: " + rel);
        }
    }

    /**
     * 验证所有路由均为唯一 /api 规范路径。
     */
    @Test
    void everyRouteIsSingleCanonicalApiPath() throws IOException {
        Path root = repoRoot();
        Set<String> routes = new HashSet<>();
        int controllers = 0;

        for (Path file : javaSources(root)) {
            String text = read(file);
            String rel = root.relativize(file).toString().replace('\\', '/');
            if (!REST_CONTROLLER.matcher(text).find()) {
                continue;
            }
            controllers++;
            String className = file.getFileName().toString().replace(".java", "");
            assertTrue(className.endsWith("Controller"), "controller must end with Controller: " + rel);
            boolean isAdmin = rel.startsWith("admin/src/main/java/com/bilike/admin/controller/");
            assertTrue(isAdmin || rel.startsWith("web/src/main/java/com/bilike/web/controller/"),
                    "controller must live in admin.controller or web.controller: " + rel);

            String classPath = null;
            Matcher m = MAPPING.matcher(text);
            while (m.find()) {
                String verb = m.group(1);
                String args = m.group(2);
                List<String> literals = new ArrayList<>();
                Matcher lit = PATH_LITERAL.matcher(args);
                while (lit.find()) {
                    literals.add(lit.group(1));
                }
                assertTrue(literals.size() <= 1, "route aliases are forbidden: " + rel + " " + m.group());
                assertFalse(args.contains(",") && !args.contains("consumes"), "route aliases are forbidden: " + rel);

                String path = literals.isEmpty() ? "" : literals.get(0);
                if ("Request".equals(verb) && !args.contains("method")) {
                    assertEquals(1, literals.size(), "class route requires a path: " + rel);
                    assertNull(classPath, "duplicate class-level route: " + rel);
                    classPath = path;
                    assertTrue(path.startsWith("/api/"), "class route must start with /api/: " + rel);
                    if (isAdmin) {
                        assertTrue(path.equals("/api/admin") || path.startsWith("/api/admin/"),
                                "admin route must start with /api/admin: " + rel);
                    }
                } else {
                    assertNotNull(classPath, "method mapping without class-level /api route: " + rel);
                    assertFalse(path.startsWith("/api"), "method route must be relative to class route: " + rel);
                    for (String seg : path.split("/")) {
                        if (!seg.isEmpty()) {
                            assertTrue(PATH_SEGMENT.matcher(seg).matches(),
                                    "path segment must be kebab-case or {var}: " + path + " in " + rel);
                        }
                    }
                    String full = classPath + (path.equals("/") ? "" : path);
                    if (isAdmin) {
                        assertTrue(text.contains("@PreAuthorize"), "admin endpoints require @PreAuthorize: " + rel);
                    }
                    assertTrue(routes.add(verb + " " + full), "duplicate route: " + verb + " " + full);
                }
            }
            assertNotNull(classPath, "controller missing class-level /api route: " + rel);
        }
        assertTrue(controllers >= 15, "unexpected controller count: " + controllers);
        for (Path file : javaSources(root)) {
            String rel = root.relativize(file).toString().replace('\\', '/');
            if (rel.contains("/src/main/java/")) {
                assertFalse(read(file).contains("/api/v1"), "versioned API prefix is forbidden: " + rel);
            }
        }
    }

    /**
     * 验证 Service 接口与实现类命名一致。
     */
    @Test
    void serviceNamesAreConsistent() throws IOException {
        Path root = repoRoot();
        for (Path file : javaSources(root)) {
            String name = file.getFileName().toString().replace(".java", "");
            String text = read(file);
            String rel = root.relativize(file).toString().replace('\\', '/');
            if (rel.endsWith("/service/" + name + ".java") && text.contains("interface " + name)) {
                assertTrue(name.endsWith("Service"), "service interface must end with Service: " + rel);
                assertFalse(name.startsWith("I") && name.length() > 7 && Character.isUpperCase(name.charAt(1)),
                        "service interface must not use I-prefix: " + rel);
            }
            if (rel.endsWith("/service/impl/" + name + ".java") && text.contains("class " + name)) {
                assertTrue(name.endsWith("ServiceImpl"), "implementation must end with ServiceImpl: " + rel);
            }
        }
    }

    /**
     * 验证 @TableName 与数据库 schema 定义一致。
     */
    @Test
    void tableNameAnnotationsMatchSchema() throws IOException {
        Path root = repoRoot();
        String schema = read(root.resolve("db/schema.sql"));
        Set<String> tables = new HashSet<>();
        Matcher ct = CREATE_TABLE.matcher(schema);
        while (ct.find()) {
            tables.add(ct.group(1));
        }
        assertFalse(tables.isEmpty(), "schema.sql has no tables");

        int annotated = 0;
        for (Path file : javaSources(root)) {
            Matcher tn = TABLE_NAME.matcher(read(file));
            while (tn.find()) {
                annotated++;
                String name = tn.group(1);
                assertTrue(name.matches("^[a-z][a-z0-9]*(_[a-z0-9]+)*$"), "table name must be snake_case: " + name);
                assertFalse(name.startsWith("b_") || name.startsWith("sys_"), "legacy table prefix: " + name);
                assertTrue(tables.contains(name), "entity table missing from schema.sql: " + name);
            }
        }
        assertTrue(annotated >= 15, "unexpected @TableName count: " + annotated);
    }

    /**
     * 验证唯一认证请求头与统一响应体结构。
     */
    @Test
    void singleAuthHeaderAndSingleResponseShape() throws IOException {
        Path root = repoRoot();
        String filter = read(root.resolve("common/src/main/java/com/bilike/common/filter/JwtAuthenticationTokenFilter.java"));
        assertFalse(filter.contains("getHeader(\"token\")"), "legacy token header is forbidden");
        assertTrue(filter.contains("getHeader(\"Authorization\")"), "Bearer Authorization header is required");

        String result = read(root.resolve("common/src/main/java/com/bilike/common/utils/Result.java"));
        assertFalse(result.contains("private String message"), "duplicate message field is forbidden");
        assertFalse(result.contains("public String getMsg()"), "msg alias getter is forbidden");
        assertFalse(result.contains("Result.success"), "duplicate success factory is forbidden");
        assertTrue(result.contains("private final String msg"), "single msg field is required");

        String security = read(root.resolve("common/src/main/java/com/bilike/common/config/SecurityConfig.java"));
        assertTrue(security.contains(".requestMatchers(\"/\", \"/index.html\", \"/api/hello\""),
                "static frontend and hello endpoint must be anonymously accessible");
        assertTrue(security.contains("\"/doc.html\""), "api docs must be anonymously accessible");
        assertTrue(security.contains("\"/api/media/stream/**\""), "media stream must be anonymously accessible");
    }

    /**
     * 验证无高风险依赖与硬编码凭据。
     */
    @Test
    void noHighRiskDependenciesOrHardcodedSecrets() throws IOException {
        Path root = repoRoot();
        String pom = read(root.resolve("pom.xml"));
        assertFalse(pom.contains("<artifactId>fastjson</artifactId>"), "fastjson 1.x is forbidden");
        assertFalse(pom.contains("<artifactId>jjwt</artifactId>"), "legacy jjwt 0.9 is forbidden");

        String codeGen = read(root.resolve("common/src/main/java/com/bilike/common/utils/CodeGen.java"));
        assertTrue(codeGen.contains("SecureRandom"), "verification codes must use SecureRandom");
        String mailCode = read(root.resolve("common/src/main/java/com/bilike/common/utils/MailCodeUtil.java"));
        assertFalse(mailCode.contains("\"666666\""), "fixed verification code is forbidden");

        for (Path file : javaSources(root)) {
            String text = read(file);
            assertFalse(Pattern.compile("Long userId\\s*=\\s*\\d+L").matcher(text).find(),
                    "hardcoded userId is forbidden: " + root.relativize(file));
        }

        for (String module : MODULES) {
            Path cfgPath = root.resolve(module + "/src/main/resources/application.yml");
            if (!Files.isRegularFile(cfgPath)) {
                continue;
            }
            String cfg = read(cfgPath);
            assertFalse(cfg.contains("QFVPEjBTRQ657gXY"), "hardcoded database password in " + module);
            assertFalse(cfg.contains("password: 123456"), "hardcoded default password in " + module);
            assertFalse(cfg.contains("key: bili-dev-secret-key"), "hardcoded jwt key in " + module);
            assertFalse(cfg.contains("jdbc:mysql"), "mysql dialect in " + module);
        }
    }

    /**
     * 验证请求参数校验已启用。
     */
    @Test
    void requestValidationIsEnforced() throws IOException {
        Path root = repoRoot();
        int dtoConstraints = 0;
        for (Path file : javaSources(root)) {
            String text = read(file);
            String rel = root.relativize(file).toString().replace('\\', '/');
            if (REST_CONTROLLER.matcher(text).find()) {
                assertTrue(text.contains("@Validated"), "controller requires @Validated: " + rel);
                Matcher body = Pattern.compile("@RequestBody").matcher(text);
                while (body.find()) {
                    String before = text.substring(Math.max(0, body.start() - 100), body.start());
                    assertTrue(before.contains("@Valid ") || before.contains("@Validated("),
                            "@RequestBody requires @Valid or grouped @Validated: " + rel);
                }
            }
            if (rel.contains("/model/dto/")) {
                Matcher c = Pattern.compile("@(NotNull|NotBlank|NotEmpty|Min|Max|Size|Positive)\\b").matcher(text);
                while (c.find()) {
                    dtoConstraints++;
                }
            }
        }
        assertTrue(dtoConstraints >= 8, "DTO validation constraints are too sparse: " + dtoConstraints);
    }

    /**
     * 验证写操作方法已声明事务。
     */
    /**
     * 验证 PostgreSQL 字符串计数列自增必须显式转换类型。
     */
    @Test
    void postgresVarcharCountersUseExplicitCast() throws IOException {
        Path root = repoRoot();
        String service = read(root.resolve("web/src/main/java/com/bilike/web/service/impl/VideoServiceImpl.java"));
        for (String column : new String[]{"likes", "coins", "shares"}) {
            assertFalse(service.contains("setSql(\"" + column + " = " + column + " +"),
                    "varchar counter must use CAST(... AS INTEGER): " + column);
            assertFalse(service.contains("setSql(\"" + column + " = " + column + " -"),
                    "varchar counter must use CAST(... AS INTEGER): " + column);
        }
    }

    @Test
    void writeServiceMethodsAreTransactional() throws IOException {
        Path root = repoRoot();
        Pattern method = Pattern.compile("(?m)^[ \\t]*(?:@\\w+(?:\\([^)]*\\))?[ \\t]*\\r?\\n[ \\t]*)*public\\s+[\\w<>?, \\[\\]]+\\s+(\\w+)\\s*\\([^)]*\\)\\s*\\{");
        Pattern writeCall = Pattern.compile("\\.(insert|insertBatch|updateById|update\\(|deleteById|deleteBatchIds|delete\\()");
        for (Path file : javaSources(root)) {
            String rel = root.relativize(file).toString().replace('\\', '/');
            if (!rel.contains("/service/impl/") || !rel.endsWith("ServiceImpl.java")) {
                continue;
            }
            String text = read(file);
            Matcher m = method.matcher(text);
            while (m.find()) {
                int end = text.indexOf("\n    }", m.end());
                String body = text.substring(m.end(), end < 0 ? text.length() : end);
                if (writeCall.matcher(body).find()) {
                    assertTrue(m.group().contains("@Transactional"),
                            "write method must be @Transactional: " + m.group(1) + " in " + rel);
                }
            }
        }
    }
}
