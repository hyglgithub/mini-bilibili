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
 * 覆盖包/类命名、唯一 /api/v1 路由、Service 命名、表名与 schema 一致、唯一认证头与响应体。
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

    private static List<Path> javaSources(Path root) throws IOException {
        try (Stream<Path> walk = Files.walk(root)) {
            return walk.filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> p.toString().contains("/src/main/java/") || p.toString().contains("\\src\\main\\java\\"))
                    .sorted().toList();
        }
    }

    private static String read(Path p) throws IOException {
        return Files.readString(p, StandardCharsets.UTF_8);
    }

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

    @Test
    void everyRouteIsSingleCanonicalApiV1Path() throws IOException {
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
            assertTrue(rel.startsWith("web/src/main/java/com/bilike/web/controller/"),
                    "controller must live in web.controller: " + rel);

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
                    assertTrue(path.startsWith("/api/v1/"), "class route must start with /api/v1/: " + rel);
                } else {
                    assertNotNull(classPath, "method mapping without class-level /api/v1 route: " + rel);
                    assertFalse(path.startsWith("/api/v1"), "method route must be relative to class route: " + rel);
                    for (String seg : path.split("/")) {
                        if (!seg.isEmpty()) {
                            assertTrue(PATH_SEGMENT.matcher(seg).matches(),
                                    "path segment must be kebab-case or {var}: " + path + " in " + rel);
                        }
                    }
                    String full = classPath + (path.equals("/") ? "" : path);
                    assertTrue(routes.add(verb + " " + full), "duplicate route: " + verb + " " + full);
                }
            }
            assertNotNull(classPath, "controller missing class-level /api/v1 route: " + rel);
        }
        assertTrue(controllers >= 15, "unexpected controller count: " + controllers);
    }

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
    }
}
