package com.motiveschina.erp.develop;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.develop.model.ImportInfo;
import com.motiveschina.erp.develop.model.TsField;
import com.motiveschina.erp.develop.model.TsInterface;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

@Getter
public class DtoClassScanner {

    private final JavaToTsTypeMapper typeMapper;
    private final String basePackage;
    private final String dtoPath;
    private final String voPath;
    private String currentInterfaceName;

    public DtoClassScanner(String basePackage, String dtoPath, String voPath, String targetDtoPath) {
        this.basePackage = basePackage;
        this.dtoPath = dtoPath;
        this.voPath = voPath;
        this.typeMapper = new JavaToTsTypeMapper(basePackage, targetDtoPath);
    }

    public List<Class<?>> scanDtoClasses() throws Exception {
        return scanClasses(dtoPath);
    }

    public List<Class<?>> scanVoClasses() throws Exception {
        return scanClasses(voPath);
    }

    private List<Class<?>> scanClasses(String path) throws Exception {
        List<Class<?>> classes = new ArrayList<>();
        File dir = new File(path);
        
        if (!dir.exists() || !dir.isDirectory()) {
            return classes;
        }

        try (Stream<Path> paths = Files.walk(dir.toPath())) {
            paths.filter(Files::isRegularFile)
                 .filter(p -> p.toString().endsWith(".java"))
                 .forEach(p -> {
                     try {
                         Class<?> clazz = loadClass(p);
                         if (clazz != null) {
                             classes.add(clazz);
                         }
                     } catch (Exception e) {
                         System.err.println("Failed to load class from " + p + ": " + e.getMessage());
                     }
                 });
        }

        return classes;
    }

    private Class<?> loadClass(Path javaFile) throws Exception {
        String filePath = javaFile.toString();
        String className = extractClassName(filePath);
        
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private String extractClassName(String filePath) {
        String normalized = filePath.replace(File.separatorChar, '/');
        int srcIndex = normalized.indexOf("/src/main/java/");
        if (srcIndex < 0) {
            return null;
        }
        String classPath = normalized.substring(srcIndex + "/src/main/java/".length());
        return classPath.replace(".java", "").replace('/', '.');
    }

    public TsInterface convertToTsInterface(Class<?> javaClass) {
        typeMapper.clear();
        
        String interfaceName = convertToTsName(javaClass.getSimpleName());
        this.currentInterfaceName = interfaceName;
        typeMapper.setCurrentInterfaceName(interfaceName);
        
        Set<String> nestedClassNames = collectNestedClassNames(javaClass);
        typeMapper.setNestedClassNames(nestedClassNames);
        
        TsInterface tsInterface = new TsInterface(interfaceName);

        List<Field> allFields = getAllFields(javaClass);
        
        for (Field field : allFields) {
            if (shouldSkipField(field)) {
                continue;
            }

            TsField tsField = convertField(field, interfaceName);
            if (tsField != null) {
                tsInterface.addField(tsField);
            }
        }

        for (ImportInfo imp : typeMapper.getImports()) {
            if (!imp.getTypeName().equals(interfaceName)) {
                tsInterface.addImport(imp);
            }
        }

        processNestedClasses(javaClass, tsInterface);

        return tsInterface;
    }

    private Set<String> collectNestedClassNames(Class<?> javaClass) {
        Set<String> names = new HashSet<>();
        for (Class<?> nestedClass : javaClass.getDeclaredClasses()) {
            if (Modifier.isStatic(nestedClass.getModifiers()) && !nestedClass.isEnum()) {
                names.add(nestedClass.getSimpleName());
            }
        }
        return names;
    }

    private void processNestedClasses(Class<?> javaClass, TsInterface parentInterface) {
        for (Class<?> nestedClass : javaClass.getDeclaredClasses()) {
            if (Modifier.isStatic(nestedClass.getModifiers()) && !nestedClass.isEnum()) {
                TsInterface nestedInterface = convertNestedClass(nestedClass, parentInterface);
                parentInterface.addNestedInterface(nestedInterface);
            }
        }
    }

    private TsInterface convertNestedClass(Class<?> nestedClass, TsInterface parentInterface) {
        String interfaceName = nestedClass.getSimpleName();
        TsInterface tsInterface = new TsInterface(interfaceName);

        List<Field> allFields = getAllFields(nestedClass);
        
        for (Field field : allFields) {
            if (shouldSkipField(field)) {
                continue;
            }

            TsField tsField = convertField(field, interfaceName);
            if (tsField != null) {
                tsInterface.addField(tsField);
            }
        }

        for (ImportInfo imp : typeMapper.getImports()) {
            if (!imp.getTypeName().equals(currentInterfaceName)) {
                parentInterface.addImport(imp);
            }
        }
        typeMapper.getImports().clear();

        return tsInterface;
    }

    private List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = clazz;
        
        while (current != null && current != Object.class) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
            current = current.getSuperclass();
        }
        
        return fields;
    }

    private boolean shouldSkipField(Field field) {
        int modifiers = field.getModifiers();
        
        if (Modifier.isStatic(modifiers)) {
            return true;
        }
        
        if (Modifier.isTransient(modifiers)) {
            return true;
        }

        JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
        if (jsonProperty != null && jsonProperty.access() == JsonProperty.Access.WRITE_ONLY) {
            return true;
        }

        return false;
    }

    private TsField convertField(Field field, String currentInterfaceName) {
        String fieldName = getFieldName(field);
        String description = getFieldDescription(field);
        
        Class<?> fieldType = field.getType();
        Type genericType = field.getGenericType();

        if (isActionField(field)) {
            String actionType = typeMapper.generateActionType(fieldType);
            return new TsField(fieldName, actionType, true, description);
        }

        String tsType = typeMapper.mapToTsType(fieldType, genericType);
        
        return new TsField(fieldName, tsType, true, description);
    }

    private boolean isActionField(Field field) {
        String fieldName = field.getName();
        Class<?> fieldType = field.getType();
        String packageName = fieldType.getPackage() != null ? fieldType.getPackage().getName() : "";
        return fieldName.equals("$action") || packageName.contains(".actions");
    }

    private String getFieldName(Field field) {
        JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
        if (jsonProperty != null && !jsonProperty.value().isEmpty()) {
            return jsonProperty.value();
        }
        return field.getName();
    }

    private String getFieldDescription(Field field) {
        Schema schema = field.getAnnotation(Schema.class);
        if (schema != null && !schema.description().isEmpty()) {
            return schema.description();
        }
        return null;
    }

    private String convertToTsName(String javaName) {
        if (javaName.endsWith("Vo")) {
            return javaName.substring(0, javaName.length() - 2) + "Dto";
        }
        return javaName;
    }
}
