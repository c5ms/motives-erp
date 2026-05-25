# 报关补充信息设计方案

## 一、需求分析

### 业务目标

让用户在报关受理页面补充款式/物料的报关信息（HS编码、申报要素等），且**只补充一次**，保存到款式/物料主数据中，后续报关自动使用。

### 核心问题

| 问题    | 说明                                                             |
| ----- | -------------------------------------------------------------- |
| 数据存哪里 | 款式/物料主数据已有报关字段（hsCode、gdsModelDesc、customsUnit、domesticSource） |
| 何时补充  | 报关受理生成报关单据前，检测缺失信息并提示补充                                        |
| 补充一次  | 补充后保存到主数据，后续报关自动填充                                             |

### 现有数据结构

**款式报关字段**（Style）：

* `hsCode` - HS编码

* `gdsModelDesc` - 规格型号描述（申报要素）

* `customsUnit` - 报关单位

* `domesticSource` - 境内货源地

**物料报关字段**（Material）：

* `hsCode` - HS编码

* `gdsModelDesc` - 规格型号描述（申报要素）

* `customsUnit` - 报关单位

* `domesticSource` - 境内货源地

***

## 二、UI设计方案

### 方案对比

| 方案            | 优点           | 缺点             |
| ------------- | ------------ | -------------- |
| **A. 弹窗编辑**   | 不离开当前页面，操作流畅 | 弹窗空间有限，不适合复杂表单 |
| **B. 侧边抽屉**   | 空间充足，可展示完整信息 | 需要额外组件开发       |
| **C. 内嵌表格编辑** | 直观，批量操作方便    | 表格列数多，横向滚动     |

**推荐方案：A. 弹窗编辑**（简单直接，复用现有组件）

### UI流程

```
报关受理页面
    │
    ├─► 点击"生成报关单据"
    │       │
    │       ├─► 检测缺失信息
    │       │       │
    │       │       ├─► 无缺失 → 直接生成
    │       │       │
    │       │       └─► 有缺失 → 弹窗提示
    │       │                   │
    │       │                   ├─► 显示缺失列表（按款式/物料分组）
    │       │                   │
    │       │                   ├─► 用户逐个补充
    │       │                   │
    │       │                   └─► 保存到主数据 → 继续生成
    │       │
    │       └─► 生成完成
    │
    └─► 报关单据预览
```

### 弹窗设计

```
┌─────────────────────────────────────────────────────────────────┐
│ 补充报关信息                                           [×]      │
├─────────────────────────────────────────────────────────────────┤
│ 以下款式/物料缺少报关信息，请补充后继续生成：                      │
│                                                                  │
│ ┌─────────────────────────────────────────────────────────────┐ │
│ │ 款式：S2024-001 (测试款式A)                                  │ │
│ │ ┌─────────────────────────────────────────────────────────┐ │ │
│ │ │ HS编码*     [______________]  (10位)                    │ │ │
│ │ │ 申报要素*   [________________________]  (规格型号描述)   │ │ │
│ │ │ 报关单位    [__________]                                │ │ │
│ │ │ 境内货源地  [__________________]                        │ │ │
│ │ └─────────────────────────────────────────────────────────┘ │ │
│ ├─────────────────────────────────────────────────────────────┤ │
│ │ 物料：M001 (测试面料)                                        │ │
│ │ ┌─────────────────────────────────────────────────────────┐ │ │
│ │ │ HS编码*     [______________]                            │ │ │
│ │ │ 申报要素*   [________________________]                  │ │ │
│ │ │ 报关单位    [__________]                                │ │ │
│ │ │ 境内货源地  [__________________]                        │ │ │
│ │ └─────────────────────────────────────────────────────────┘ │ │
│ └─────────────────────────────────────────────────────────────┘ │
│                                                                  │
│ 提示：补充的信息将保存到款式/物料主数据，后续报关自动使用。        │
├─────────────────────────────────────────────────────────────────┤
│                              [取消]  [保存并继续生成]            │
└─────────────────────────────────────────────────────────────────┘
```

***

## 三、后台设计方案

### 新增API

| API                                               | 方法   | 说明               |
| ------------------------------------------------- | ---- | ---------------- |
| `/api/customs-declarations/{id}/missing-elements` | GET  | 获取缺失报关信息的款式/物料列表 |
| `/api/customs-declarations/{id}/fill-elements`    | POST | 批量补充报关信息并生成报关单据  |

### 数据流

```
1. 用户点击"生成报关单据"
        │
        ▼
2. 前端调用 GET /missing-elements
        │
        ▼
3. 后端检测：
   - 遍历所有出运明细
   - 收集涉及的款式ID和物料ID
   - 查询款式/物料的报关字段
   - 返回缺失列表
        │
        ▼
4. 前端判断：
   - 无缺失 → 直接调用生成API
   - 有缺失 → 弹窗让用户补充
        │
        ▼
5. 用户补充后调用 POST /fill-elements
        │
        ▼
6. 后端处理：
   - 更新款式/物料主数据的报关字段
   - 生成报关单据
   - 返回结果
```

### DTO设计

**MissingDeclarationElementDto**（缺失列表）：

```java
public class MissingDeclarationElementDto {
    private DeliveryGoodType type;  // BULK / MATERIAL
    private Long entityId;          // 款式ID或物料ID
    private String entityCode;      // 款式编号或物料编码
    private String entityName;      // 款式名称或物料名称
    private String hsCode;          // 当前HS编码（可能为空）
    private String gdsModelDesc;    // 当前申报要素（可能为空）
    private String customsUnit;     // 当前报关单位
    private String domesticSource;  // 当前境内货源地
}
```

**FillDeclarationElementCommand**（补充命令）：

```java
public class FillDeclarationElementCommand {
    private DeliveryGoodType type;
    private Long entityId;
    private String hsCode;
    private String gdsModelDesc;
    private String customsUnit;
    private String domesticSource;
}
```

***

## 四、实现步骤

### 后端实现

| 步骤 | 任务               | 文件                                                                        |
| -- | ---------------- | ------------------------------------------------------------------------- |
| 1  | 创建 DTO 和 Command | `MissingDeclarationElementDto.java`, `FillDeclarationElementCommand.java` |
| 2  | 添加 Controller 接口 | `CustomsDeclarationController.java`                                       |
| 3  | 实现 Service 逻辑    | `CustomsDeclarationService.java`                                          |
| 4  | 更新款式/物料主数据       | `StyleRepository`, `MaterialRepository`                                   |

### 前端实现

| 步骤 | 任务        | 文件                                 |
| -- | --------- | ---------------------------------- |
| 1  | 创建弹窗组件    | `DeclarationElementFillDialog.vue` |
| 2  | 添加 API 方法 | `customsDeclarationApi.ts`         |
| 3  | 修改生成逻辑    | `CustomsDeclarationDocuments.vue`  |

***

## 五、关键代码示例

### 后端 Service

```java
// CustomsDeclarationService.java

public List<MissingDeclarationElementDto> getMissingElements(Long declarationId) {
    CustomsDeclaration declaration = repository.getById(declarationId);
    List<MissingDeclarationElementDto> missing = new ArrayList<>();
    
    if (declaration.getGoodType() == DeliveryGoodType.BULK) {
        // 大货：收集款式
        Set<Long> styleIds = bulkShipmentRepository.findByDeclarationId(declarationId)
            .stream()
            .map(s -> s.getStyle().getId())
            .collect(Collectors.toSet());
        
        for (Style style : styleRepository.findAllById(styleIds)) {
            if (StringUtils.isBlank(style.getHsCode()) || StringUtils.isBlank(style.getGdsModelDesc())) {
                missing.add(toMissingDto(style));
            }
        }
    } else {
        // 物料：收集物料
        Set<Long> materialIds = materialShipmentRepository.findByDeclarationId(declarationId)
            .stream()
            .map(s -> s.getMaterial().getId())
            .collect(Collectors.toSet());
        
        for (Material material : materialRepository.findAllById(materialIds)) {
            if (StringUtils.isBlank(material.getHsCode()) || StringUtils.isBlank(material.getGdsModelDesc())) {
                missing.add(toMissingDto(material));
            }
        }
    }
    
    return missing;
}

@Transactional
public void fillElementsAndGenerate(Long declarationId, List<FillDeclarationElementCommand> commands) {
    // 1. 更新主数据
    for (FillDeclarationElementCommand cmd : commands) {
        if (cmd.getType() == DeliveryGoodType.BULK) {
            Style style = styleRepository.getById(cmd.getEntityId());
            style.setHsCode(cmd.getHsCode());
            style.setGdsModelDesc(cmd.getGdsModelDesc());
            style.setCustomsUnit(cmd.getCustomsUnit());
            style.setDomesticSource(cmd.getDomesticSource());
        } else {
            Material material = materialRepository.getById(cmd.getEntityId());
            material.setHsCode(cmd.getHsCode());
            material.setGdsModelDesc(cmd.getGdsModelDesc());
            material.setCustomsUnit(cmd.getCustomsUnit());
            material.setDomesticSource(cmd.getDomesticSource());
        }
    }
    
    // 2. 生成报关单据
    generateDocuments(declarationId);
}
```

### 前端组件

```vue
<!-- DeclarationElementFillDialog.vue -->
<template>
  <el-dialog v-model="visible" title="补充报关信息" width="700px">
    <el-alert type="warning" :closable="false" class="mb-4">
      以下款式/物料缺少报关信息，请补充后继续生成。补充的信息将保存到主数据，后续报关自动使用。
    </el-alert>
    
    <el-collapse v-model="activeNames">
      <el-collapse-item 
        v-for="item in missingElements" 
        :key="`${item.type}-${item.entityId}`"
        :name="`${item.type}-${item.entityId}`"
      >
        <template #title>
          <span class="font-medium">{{ item.type === 'BULK' ? '款式' : '物料' }}：{{ item.entityCode }} ({{ item.entityName }})</span>
          <el-tag v-if="!item.hsCode || !item.gdsModelDesc" type="danger" size="small" class="ml-2">信息缺失</el-tag>
        </template>
        
        <el-form :model="item" label-width="90px" class="mt-2">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="HS编码" required>
                <el-input v-model="item.hsCode" maxlength="10" show-word-limit placeholder="请输入HS编码" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="报关单位">
                <el-input v-model="item.customsUnit" placeholder="请输入报关单位" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="申报要素" required>
            <el-input v-model="item.gdsModelDesc" type="textarea" :rows="2" placeholder="请输入申报要素" />
          </el-form-item>
          <el-form-item label="境内货源地">
            <el-input v-model="item.domesticSource" placeholder="请输入境内货源地" />
          </el-form-item>
        </el-form>
      </el-collapse-item>
    </el-collapse>
    
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">保存并继续生成</el-button>
    </template>
  </el-dialog>
</template>
```

***

## 六、用户体验优化

### 1. 智能提示

* 缺失信息用红色标签标记

* 必填字段（HS编码、申报要素）用 `*` 标记

### 2. 批量操作

* 支持展开/折叠所有项

* 同一款式/物料只显示一次

### 3. 数据验证

* HS编码：10位数字校验

* 申报要素：非空校验

### 4. 操作反馈

* 保存成功后自动关闭弹窗

* 生成成功后刷新报关单据列表

