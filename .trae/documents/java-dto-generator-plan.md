# Java DTO 生成器实现计划

## 一、背景与目标

### 问题
当前前端DTO手动维护，存在以下问题：
1. 前后端类型不一致导致运行时错误
2. 新增/修改字段时需要同步修改两处
3. 类型映射容易出错

### 目标
创建一个独立的Java工具，自动扫描后端DTO并生成前端TypeScript类型定义。

## 二、技术方案

### 2.1 项目结构

```
motives-erp-service/src/main/java/com/motiveschina/erp/
└── develop/                          # 新增开发工具包
    ├── DtoGenerator.java             # 主入口（main方法）
    ├── JavaToTsTypeMapper.java       # Java→TS类型映射
    ├── TsFileWriter.java             # TS文件写入器
    ├── DtoClassScanner.java          # DTO类扫描器
    └── model/                        # 内部模型
        ├── TsField.java              # TS字段定义
        ├── TsInterface.java          # TS接口定义
        └── ImportInfo.java           # import信息
```

### 2.2 类型映射规则

| Java类型 | TypeScript类型 | 说明 |
|---------|---------------|------|
| `Long`, `Integer`, `BigDecimal`, `Double` | `number` | 数值类型 |
| `String`, `LocalDate`, `LocalDateTime` | `string` | 字符串/日期 |
| `Boolean` | `boolean` | 布尔 |
| `List<T>` | `Array<T>` | 数组 |
| `Map<K,V>` | `Record<K,V>` | 映射 |
| 枚举类型 | `string` | 枚举转字符串 |
| 值对象(OrderNo等) | `string` | 值对象转字符串 |
| Vo/Dto对象 | `Partial<XxxDto>` 或内联 | 嵌套对象 |

### 2.3 处理策略

#### 扫描范围
- **DTO**: `application/model/dto/*.java`
- **VO**: `application/model/vo/*.java`（作为嵌套对象处理）

#### 字段处理
1. 读取 `@Schema` 注解获取描述
2. 忽略 `@JsonProperty(access = READ_ONLY)` 的特殊字段（如 `$action`）
3. 处理泛型集合 `List<T>`
4. 处理嵌套对象（Vo引用Dto，或内联定义）

#### 输出格式
```typescript
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';

export interface BulkOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  // ...其他字段
  style?: Partial<StyleDto>;
  customer?: Partial<CustomerDto>;
  items?: Array<BulkOrderItemDto>;
}
```

## 三、实现步骤

### 步骤1：创建基础框架
- 创建 `develop` 包
- 创建主入口 `DtoGenerator.java`（main方法）
- 创建基本目录结构

### 步骤2：实现类型映射器
- 创建 `JavaToTsTypeMapper.java`
- 实现基础类型映射
- 实现枚举检测与映射
- 实现值对象检测与映射
- 实现泛型解析（List<T>）

### 步骤3：实现DTO扫描器
- 创建 `DtoClassScanner.java`
- 使用反射扫描DTO类
- 提取字段信息（名称、类型、注解）
- 处理继承关系

### 步骤4：实现TS文件生成器
- 创建 `TsFileWriter.java`
- 生成import语句
- 生成interface定义
- 格式化输出

### 步骤5：实现主流程
- 整合各组件
- 扫描所有DTO文件
- 生成对应的TS文件
- 输出到前端目录

### 步骤6：测试与验证
- 运行生成器
- 对比现有TS文件
- 修复差异
- 运行前端类型检查

## 四、关键实现细节

### 4.1 类型判断逻辑

```java
// 枚举判断
boolean isEnum = type.isEnum() || 
    (type instanceof Class && DomainEnum.class.isAssignableFrom((Class<?>) type));

// 值对象判断（基于包名或特定接口）
boolean isValueObject = type.getPackage().getName().contains(".core.model") ||
    type.getSimpleName().endsWith("No");

// Vo/Dto判断
boolean isVo = type.getSimpleName().endsWith("Vo");
boolean isDto = type.getSimpleName().endsWith("Dto");
```

### 4.2 嵌套对象处理

对于Vo类型字段，有两种处理方式：
1. **引用方式**：生成 `import type { XxxDto }` 并使用 `Partial<XxxDto>`
2. **内联方式**：直接在当前接口中定义嵌套结构

优先使用引用方式，保持类型复用。

### 4.3 Action类型特殊处理

`$action` 字段需要特殊处理，根据Action类生成对应的结构：
```typescript
$action?: {
  edit: boolean;
  submit: boolean;
  delete: boolean;
  // ...根据Action类定义
};
```

## 五、执行命令

```bash
# 在 motives-erp-service 目录下执行
cd motives-erp-service
./mvnw compile exec:java -Dexec.mainClass="com.motiveschina.erp.develop.DtoGenerator"
```

## 六、输出目录

- **前端DTO**: `../motives-erp-ui/src/application/model/dto/`
- **前端VO**: `../motives-erp-ui/src/application/model/vo/`（如需要）

## 七、预期成果

1. **自动化**：一键生成所有前端DTO
2. **类型安全**：前后端类型一致
3. **可维护**：后端修改后重新生成即可同步
4. **增量更新**：支持只生成修改过的文件

## 八、后续优化

1. 支持增量生成（比对文件修改时间）
2. 支持自定义类型映射配置
3. 支持生成JSDoc注释
4. 支持Command/Query类生成
