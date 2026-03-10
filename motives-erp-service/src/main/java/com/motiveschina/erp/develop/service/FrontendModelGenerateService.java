package com.motiveschina.erp.develop.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.framework.core.action.Allow;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Service
public class FrontendModelGenerateService {

    private static final Map<String, String> JAVA_TO_TS = Map.ofEntries(
        Map.entry("java.lang.String", "string"),
        Map.entry("java.lang.Integer", "number"),
        Map.entry("int", "number"),
        Map.entry("java.lang.Long", "number"),
        Map.entry("long", "number"),
        Map.entry("java.lang.Double", "number"),
        Map.entry("double", "number"),
        Map.entry("java.lang.Float", "number"),
        Map.entry("float", "number"),
        Map.entry("java.lang.Boolean", "boolean"),
        Map.entry("boolean", "boolean"),
        Map.entry("java.math.BigDecimal", "number"),
        Map.entry("java.time.LocalDate", "string"),
        Map.entry("java.time.LocalDateTime", "string"),
        Map.entry("java.util.Date", "string"),
        Map.entry("java.time.Instant", "string"),
        Map.entry("java.time.ZonedDateTime", "string"),
        Map.entry("java.util.List", "Array"),
        Map.entry("java.util.Set", "Array"),
        Map.entry("java.util.Map", "Record<string, any>"),
        Map.entry("java.util.Optional", "any"),
        Map.entry("java.util.UUID", "string"),
        Map.entry("com.motiveschina.erp.domain.shared.no.OrderNo", "string")
    );

    private static final String MODEL_PACKAGE = "com.motiveschina.erp.application.model";
    private static final List<String> MODEL_SUBPACKAGES = List.of("dto", "query", "command");

    public FrontendModelGenerateResult generate(Path outputDir) {
        var resolver = new PathMatchingResourcePatternResolver();
        var result = new FrontendModelGenerateResult();
        var generated = new HashSet<String>();
        var toProcess = new LinkedHashMap<Class<?>, String>();

        for (var sub : MODEL_SUBPACKAGES) {
            try {
                var resources = resolver.getResources(
                    "classpath*:" + MODEL_PACKAGE.replace('.', '/') + "/" + sub + "/*.class");
                for (Resource r : resources) {
                    var cls = loadClassFromResource(r, MODEL_PACKAGE + "." + sub);
                    if (cls != null && !cls.isInterface() && !cls.isEnum()) {
                        collectClasses(cls, sub, toProcess);
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        var processed = new HashSet<Class<?>>();
        for (var e : toProcess.entrySet()) {
            generateTsForClass(e.getKey(), e.getValue(), outputDir, generated, toProcess, processed);
        }
        result.setGenerated(new ArrayList<>(generated));
        return result;
    }

    private void collectClasses(Class<?> cls, String subDir, Map<Class<?>, String> out) {
        if (out.containsKey(cls)) return;
        out.put(cls, subDir);
        for (Field f : cls.getDeclaredFields()) {
            var ref = resolveReferencedClass(f.getGenericType());
            if (ref != null && !ref.getPackageName().startsWith("java.") && !ref.isPrimitive()
                && !out.containsKey(ref) && !ref.getName().endsWith("Vo")) {
                if (ref.getName().endsWith("Dto") || ref.getPackageName().contains("application.model")) {
                    var pkg = ref.getPackageName();
                    if (pkg.contains(".dto")) out.put(ref, "dto");
                    else if (pkg.contains(".query")) out.put(ref, "query");
                    else if (pkg.contains(".command")) out.put(ref, "command");
                    else if (ref.getPackageName().contains("application.model")) out.put(ref, "dto");
                }
            }
        }
        for (var inner : cls.getDeclaredClasses()) {
            if (inner.getEnclosingClass() == cls) collectClasses(inner, subDir, out);
        }
    }

    private Class<?> loadClassFromResource(Resource r, String packagePrefix) {
        try {
            var url = r.getURL().toString();
            var path = url.contains("!") ? url.substring(url.indexOf("!") + 2) : url;
            var pkgPath = packagePrefix.replace('.', '/');
            var idx = path.indexOf(pkgPath);
            if (idx < 0) return null;
            var name = path.substring(idx).replace(".class", "").replace('/', '.');
            return Class.forName(name, false, Thread.currentThread().getContextClassLoader());
        } catch (Exception ignored) {
            return null;
        }
    }

    private void generateTsForClass(Class<?> cls, String subDir, Path outputDir,
                                    Set<String> generated, Map<Class<?>, String> allClasses,
                                    Set<Class<?>> processed) {
        if (processed.contains(cls)) return;
        var importMap = new TreeMap<String, String>();

        var fields = new ArrayList<String>();
        for (Field f : cls.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            var tsType = toTsType(f.getGenericType(), importMap, allClasses);
            var jsonProperty = f.getAnnotation(JsonProperty.class);
            if (null != jsonProperty && StringUtils.isNotBlank(jsonProperty.value())) {
                fields.add("  " + jsonProperty.value() + "?: " + tsType + ";");
            } else {
                fields.add("  " + f.getName() + "?: " + tsType + ";");
            }
        }

        var sb = new StringBuilder();
        for (var e : importMap.entrySet())
            sb.append("import type { ").append(e.getKey()).append(" } from '@/application/model/").append(e.getValue()).append("/").append(e.getKey()).append(".ts';\n");
        if (!sb.isEmpty()) sb.append("\n");
        sb.append("export interface ").append(cls.getSimpleName()).append(" {\n");
        sb.append(String.join("\n", fields)).append("\n");
        sb.append("}");

        var outFile = outputDir.resolve(subDir).resolve(cls.getSimpleName() + ".ts");
        try {
            Files.createDirectories(outFile.getParent());
            Files.writeString(outFile, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        processed.add(cls);
        generated.add(subDir + "/" + cls.getSimpleName());
    }

    private String toTsType(Type type, Map<String, String> importMap, Map<Class<?>, String> allClasses) {
        if (type instanceof ParameterizedType pt) {
            var raw = (Class<?>) pt.getRawType();
            var args = pt.getActualTypeArguments();
            if (raw == List.class || raw == Set.class) {
                var elem = args[0];
                if (elem instanceof Class<?> c) {
                    var inner = resolveSimpleTsType(c, importMap, allClasses, true);
                    return "Array<" + inner + ">";
                }
                if (elem instanceof ParameterizedType ept) {
                    var inner = toTsType(ept, importMap, allClasses);
                    return "Array<" + inner + ">";
                }
                return "Array<any>";
            }
            if (raw == Map.class) {
                var k = args.length > 0 ? toTsType(args[0], importMap, allClasses) : "string";
                var v = args.length > 1 ? toTsType(args[1], importMap, allClasses) : "any";
                return "Record<" + k + ", " + v + ">";
            }
        }
        if (type instanceof Class<?> c) {
            if (c.getInterfaces().length > 0 &&
                Arrays.stream(c.getInterfaces()).anyMatch(i -> i.getName().equals("com.motiveschina.erp.framework.core.action.Action"))) {
                return generateActionTsType(c);
            }
            return resolveSimpleTsType(c, importMap, allClasses, false);
        }
        return "any";
    }

    /**
     * 为 Permission 实现类生成 TypeScript 类型
     * 将 Permit 字段转换为 {canXxx: boolean} 形式
     */
    private String generateActionTsType(Class<?> permissionClass) {
        var fields = new ArrayList<String>();
        for (Field f : permissionClass.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType().getName().equals(Allow.class.getName())) {
                // 将字段名从驼峰转为 canXxx 形式（如果还不是以 can 开头）
                var fieldName = f.getName();
                fields.add(fieldName + ": boolean");
            }
        }
        if (fields.isEmpty()) {
            return "Record<string, any>";
        }
        return "{\n    " + String.join(";\n    ", fields) + ";\n  }";
    }

    private String resolveSimpleTsType(Class<?> c, Map<String, String> importMap, Map<Class<?>, String> allClasses, boolean inCollection) {
        var full = c.getName();
        var mapped = JAVA_TO_TS.get(full);
        if (mapped != null) return mapped;
        if (c == byte[].class || c == Byte[].class) return "string";
        if (full.startsWith("java.")) return "any";

        var simple = c.getSimpleName();
        if (simple.endsWith("Vo")) {
            var dto = simple.replace("Vo", "Dto");
            importMap.put(dto, resolveSubDir(c, dto, allClasses));
            return "Partial<" + dto + ">";
        }
        if (simple.endsWith("Dto") || simple.endsWith("Query") || simple.endsWith("Command")) {
            importMap.put(simple, resolveSubDir(c, simple, allClasses));
            return simple;
        }
        if (c.isEnum()) return "string";
        if (isEnumOrDomainType(simple)) {
            if (inCollection) {
                var dtoName = simple + "Dto";
                importMap.put(dtoName, "dto");
                return dtoName;
            }
            return "string";
        }
        var dtoName = simple + "Dto";
        importMap.put(dtoName, "dto");
        return dtoName;
    }

    private String resolveSubDir(Class<?> c, String typeName, Map<Class<?>, String> allClasses) {
        return allClasses.entrySet().stream()
            .filter(e -> e.getKey().getSimpleName().equals(typeName))
            .findFirst()
            .map(Map.Entry::getValue)
            .orElse("dto");
    }

    private boolean isEnumOrDomainType(String simple) {
        return !JAVA_TO_TS.containsKey("java.lang." + simple) && !simple.endsWith("Dto") && !simple.endsWith("Vo");
    }

    private Class<?> resolveReferencedClass(Type type) {
        if (type instanceof Class<?> c) return c;
        if (type instanceof ParameterizedType pt) {
            var raw = pt.getRawType();
            if (raw instanceof Class<?> rc && (rc == List.class || rc == Set.class)) {
                var arg = pt.getActualTypeArguments()[0];
                return arg instanceof Class<?> ac ? ac : null;
            }
        }
        return null;
    }

    public static class FrontendModelGenerateResult {
        private List<String> generated = List.of();

        public List<String> getGenerated() {
            return generated;
        }

        public void setGenerated(List<String> generated) {
            this.generated = generated;
        }
    }
}
