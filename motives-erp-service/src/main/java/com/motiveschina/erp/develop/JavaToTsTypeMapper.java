package com.motiveschina.erp.develop;

import com.motiveschina.erp.develop.model.ImportInfo;
import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.Getter;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Getter
public class JavaToTsTypeMapper {

    private final Set<ImportInfo> imports = new LinkedHashSet<>();
    private final List<Class<?>> nestedTypes = new ArrayList<>();
    private final String basePackage;
    private final String targetDtoPath;
    private String currentInterfaceName;
    private Set<String> nestedClassNames = new HashSet<>();

    public JavaToTsTypeMapper(String basePackage, String targetDtoPath) {
        this.basePackage = basePackage;
        this.targetDtoPath = targetDtoPath;
    }

    public void setCurrentInterfaceName(String name) {
        this.currentInterfaceName = name;
    }

    public void setNestedClassNames(Set<String> names) {
        this.nestedClassNames = names;
    }

    public String mapToTsType(Class<?> javaType, Type genericType) {
        return mapToTsType(javaType, genericType, true);
    }

    public String mapToTsType(Class<?> javaType, Type genericType, boolean usePartial) {
        if (javaType == null) {
            return "any";
        }

        if (isNumericType(javaType)) {
            return "number";
        }

        if (isStringType(javaType)) {
            return "string";
        }

        if (isBooleanType(javaType)) {
            return "boolean";
        }

        if (isDateType(javaType)) {
            return "string";
        }

        if (isEnum(javaType)) {
            return "string";
        }

        if (isValueObject(javaType)) {
            if (javaType.getSimpleName().equals("Money")) {
                return "{ currency?: string; amount?: number; }";
            }
            return "string";
        }

        if (isList(javaType)) {
            return mapListType(genericType);
        }

        if (isMap(javaType)) {
            return mapMapType(genericType);
        }

        if (isNestedClass(javaType)) {
            return javaType.getSimpleName();
        }

        if (isVoOrDto(javaType)) {
            if (isSelfReference(javaType)) {
                return currentInterfaceName;
            }
            return mapVoOrDtoType(javaType, usePartial);
        }

        if (isAction(javaType)) {
            return "any";
        }

        if (javaType.equals(Object.class)) {
            return "any";
        }

        return "any";
    }

    private boolean isNumericType(Class<?> type) {
        return type == Long.class || type == long.class ||
               type == Integer.class || type == int.class ||
               type == Double.class || type == double.class ||
               type == Float.class || type == float.class ||
               type == BigDecimal.class ||
               type == BigInteger.class ||
               type == Short.class || type == short.class ||
               type == Byte.class || type == byte.class;
    }

    private boolean isStringType(Class<?> type) {
        return type == String.class || CharSequence.class.isAssignableFrom(type);
    }

    private boolean isBooleanType(Class<?> type) {
        return type == Boolean.class || type == boolean.class;
    }

    private boolean isDateType(Class<?> type) {
        return type == LocalDate.class || 
               type == LocalDateTime.class ||
               type == java.util.Date.class ||
               type == java.sql.Date.class;
    }

    private boolean isEnum(Class<?> type) {
        return type.isEnum() || DomainEnum.class.isAssignableFrom(type);
    }

    private boolean isValueObject(Class<?> type) {
        String packageName = type.getPackage() != null ? type.getPackage().getName() : "";
        return packageName.contains(".core.no") ||
               packageName.contains(".core.model") && !isEnum(type) ||
               type.getSimpleName().endsWith("No") && !type.getSimpleName().equals("No");
    }

    private boolean isList(Class<?> type) {
        return List.class.isAssignableFrom(type) || 
               Collection.class.isAssignableFrom(type) ||
               type.isArray();
    }

    private boolean isMap(Class<?> type) {
        return Map.class.isAssignableFrom(type);
    }

    private boolean isVoOrDto(Class<?> type) {
        String simpleName = type.getSimpleName();
        return simpleName.endsWith("Vo") || 
               simpleName.endsWith("Dto") || 
               simpleName.endsWith("Query") || 
               simpleName.endsWith("Command");
    }

    private boolean isNestedClass(Class<?> type) {
        return nestedClassNames.contains(type.getSimpleName());
    }

    private boolean isAction(Class<?> type) {
        String packageName = type.getPackage() != null ? type.getPackage().getName() : "";
        return packageName.contains(".actions") && type.getSimpleName().endsWith("Action");
    }

    private boolean isSelfReference(Class<?> type) {
        if (currentInterfaceName == null) {
            return false;
        }
        String fieldTypeName = convertVoToDtoName(type.getSimpleName());
        return fieldTypeName.equals(currentInterfaceName);
    }

    private String mapListType(Type genericType) {
        if (genericType instanceof ParameterizedType pt) {
            Type[] typeArgs = pt.getActualTypeArguments();
            if (typeArgs.length > 0) {
                Type elementType = typeArgs[0];
                Class<?> elementClass = getClassFromType(elementType);
                
                if (isSelfReference(elementClass)) {
                    return "Array<" + currentInterfaceName + ">";
                }
                
                if (isNestedClass(elementClass)) {
                    return "Array<" + elementClass.getSimpleName() + ">";
                }
                
                if (isVoOrDto(elementClass)) {
                    String tsTypeName = convertVoToDtoName(elementClass.getSimpleName());
                    if (tsTypeName.equals(currentInterfaceName)) {
                        return "Array<" + currentInterfaceName + ">";
                    }
                }
                
                String elementTsType = mapToTsType(elementClass, elementType, false);
                return "Array<" + elementTsType + ">";
            }
        }
        return "Array<any>";
    }

    private String mapMapType(Type genericType) {
        if (genericType instanceof ParameterizedType pt) {
            Type[] typeArgs = pt.getActualTypeArguments();
            if (typeArgs.length >= 2) {
                Type keyType = typeArgs[0];
                Type valueType = typeArgs[1];
                Class<?> valueClass = getClassFromType(valueType);
                String valueTsType = mapToTsType(valueClass, valueType, false);
                return "Record<string, " + valueTsType + ">";
            }
        }
        return "Record<string, any>";
    }

    private String mapVoOrDtoType(Class<?> javaType, boolean usePartial) {
        String simpleName = javaType.getSimpleName();
        String tsTypeName = convertVoToDtoName(simpleName);
        
        String modulePath = buildModulePath(javaType);
        imports.add(new ImportInfo(tsTypeName, modulePath));
        
        if (usePartial) {
            return "Partial<" + tsTypeName + ">";
        }
        return tsTypeName;
    }

    private String convertVoToDtoName(String name) {
        if (name.endsWith("Vo")) {
            return name.substring(0, name.length() - 2) + "Dto";
        }
        return name;
    }

    private String buildModulePath(Class<?> type) {
        String simpleName = type.getSimpleName();
        String tsName = convertVoToDtoName(simpleName);
        
        String basePath;
        if (simpleName.endsWith("Query")) {
            basePath = "@/application/model/query";
        } else if (simpleName.endsWith("Command")) {
            basePath = "@/application/model/command";
        } else {
            basePath = "@/application/model/dto";
        }
        
        return basePath + "/" + tsName + ".ts";
    }

    public boolean isSelfReference(Class<?> fieldType, String currentTypeName) {
        String fieldTypeName = convertVoToDtoName(fieldType.getSimpleName());
        return fieldTypeName.equals(currentTypeName);
    }

    private Class<?> getClassFromType(Type type) {
        if (type instanceof Class<?> clazz) {
            return clazz;
        }
        if (type instanceof ParameterizedType pt) {
            Type rawType = pt.getRawType();
            if (rawType instanceof Class<?> clazz) {
                return clazz;
            }
        }
        return Object.class;
    }

    public String generateActionType(Class<?> actionClass) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        
        Field[] fields = actionClass.getDeclaredFields();
        for (Field field : fields) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            String fieldName = field.getName();
            Class<?> fieldType = field.getType();
            
            if (fieldType.getSimpleName().equals("Allow")) {
                sb.append("    ").append(fieldName).append("?: boolean;\n");
            }
        }
        
        sb.append("  }");
        return sb.toString();
    }

    public void clear() {
        imports.clear();
        nestedTypes.clear();
        currentInterfaceName = null;
        nestedClassNames.clear();
    }
}
