# 报关补充信息优化方案

## 一、需求分析

| 需求 | 当前问题 | 解决方案 |
|-----|---------|---------|
| 随时查看和修改 | 只在生成时弹窗填写一次 | 在出运明细表格中显示，提供编辑入口 |
| 商品明细显示 | 补充后看不到 | 出运明细表格增加报关信息列 |
| 表格行编辑 | Collapse折叠面板浪费空间 | 改为表格行编辑模式 |

---

## 二、UI设计方案

### 2.1 出运明细表格增加报关信息列

**大货出运表格新增列：**

| 列名 | 字段 | 宽度 | 说明 |
|-----|------|------|------|
| HS编码 | style.hsCode | 110 | 款式HS编码，缺失标红 |
| 申报要素 | style.gdsModelDesc | 150 | 款式申报要素，缺失标橙 |
| 报关单位 | style.customsUnit | 80 | 款式报关单位 |

**物料出运表格新增列：**

| 列名 | 字段 | 宽度 | 说明 |
|-----|------|------|------|
| HS编码 | material.hsCode | 110 | 物料HS编码，缺失标红 |
| 申报要素 | material.gdsModelDesc | 150 | 物料申报要素，缺失标橙 |
| 报关单位 | material.customsUnit | 80 | 物料报关单位 |

### 2.2 新增"编辑报关信息"按钮

在出运明细面板的工具栏增加按钮：

```
[编辑报关信息] [刷新]
```

点击后打开表格编辑弹窗。

### 2.3 表格编辑弹窗设计

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ 编辑报关信息                                                      [×]       │
├─────────────────────────────────────────────────────────────────────────────┤
│ 提示：修改的信息将保存到款式/物料主数据，后续报关自动使用。                    │
├─────────────────────────────────────────────────────────────────────────────┤
│ ┌─────┬────────────┬──────────────┬────────┬────────────────┬───────────┐  │
│ │ 类型 │ 编号       │ 名称         │ HS编码 │ 申报要素       │ 报关单位  │  │
│ ├─────┼────────────┼──────────────┼────────┼────────────────┼───────────┤  │
│ │ 款式 │ S2024-001  │ 测试款式A    │ [____] │ [____________] │ [_____]   │  │
│ │ 款式 │ S2024-002  │ 测试款式B    │ [____] │ [____________] │ [_____]   │  │
│ │ 物料 │ M001       │ 测试面料     │ [____] │ [____________] │ [_____]   │  │
│ │ ... │ ...        │ ...          │ ...    │ ...            │ ...       │  │
│ └─────┴────────────┴──────────────┴────────┴────────────────┴───────────┘  │
├─────────────────────────────────────────────────────────────────────────────┤
│                                          [取消]  [保存]                      │
└─────────────────────────────────────────────────────────────────────────────┘
```

**特点：**
- 表格行编辑，一行一个款式/物料
- 支持滚动，适合几十个商品
- 缺失信息用颜色标记

---

## 三、后台设计方案

### 3.1 新增API

| API | 方法 | 说明 |
|-----|------|------|
| `/api/customs-declarations/{id}/declaration-elements` | GET | 获取报关受理涉及的所有款式/物料报关信息 |
| `/api/customs-declarations/{id}/declaration-elements` | PUT | 批量更新款式/物料报关信息 |

### 3.2 DTO设计

**DeclarationElementDto**（已有，复用）：
```java
public class DeclarationElementDto {
    private DeliveryGoodType type;      // BULK / MATERIAL
    private Long entityId;              // 款式ID或物料ID
    private String entityCode;          // 款式编号或物料编码
    private String entityName;          // 款式名称或物料名称
    private String hsCode;              // HS编码
    private String gdsModelDesc;        // 申报要素
    private String customsUnit;         // 报关单位
    private String domesticSource;      // 境内货源地
}
```

### 3.3 数据流

```
1. 用户打开报关受理页面
        │
        ▼
2. 出运明细表格加载，显示报关信息列
        │
        ▼
3. 用户点击"编辑报关信息"
        │
        ▼
4. 弹窗加载所有款式/物料的报关信息
        │
        ▼
5. 用户编辑后点击"保存"
        │
        ▼
6. 后端更新款式/物料主数据
        │
        ▼
7. 出运明细表格刷新，显示最新报关信息
```

---

## 四、实现步骤

### 后端实现

| 步骤 | 任务 | 文件 |
|-----|------|------|
| 1 | 复用 MissingDeclarationElementDto，改名为 DeclarationElementDto | 已有 |
| 2 | 添加 Controller 接口 | CustomsDeclarationController.java |
| 3 | 实现 Service 逻辑 | CustomsDeclarationService.java |

### 前端实现

| 步骤 | 任务 | 文件 |
|-----|------|------|
| 1 | 创建表格编辑弹窗组件 | DeclarationElementEditDialog.vue |
| 2 | 修改出运明细表格，增加报关信息列 | CustomsDeclarationShipments.vue |
| 3 | 添加"编辑报关信息"按钮 | CustomsDeclarationShipments.vue |
| 4 | 添加 API 方法 | customsDeclarationApi.ts |
| 5 | 删除旧的弹窗组件 | DeclarationElementFillDialog.vue |

---

## 五、关键代码示例

### 后端 Service

```java
// CustomsDeclarationService.java

public List<DeclarationElementDto> getDeclarationElements(Long declarationId) {
    var declaration = customsDeclarationRepository.require(declarationId);
    List<DeclarationElementDto> elements = new ArrayList<>();

    if (declaration.getGoodType() == DeliveryGoodType.BULK) {
        var bulkShipments = bulkShipmentRepository.findByCustomsDeclarationId(declarationId);
        var styleIds = bulkShipments.stream()
            .map(s -> s.getStyle() != null ? s.getStyle().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        for (var style : styleRepository.findAllById(styleIds)) {
            elements.add(toElementDto(style));
        }
    } else {
        var materialShipments = materialShipmentRepository.findByCustomsDeclarationId(declarationId);
        var materialIds = materialShipments.stream()
            .map(s -> s.getMaterial() != null ? s.getMaterial().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        for (var material : materialRepository.findAllById(materialIds)) {
            elements.add(toElementDto(material));
        }
    }

    return elements;
}

@Transactional(rollbackFor = Exception.class)
public void updateDeclarationElements(Long declarationId, List<FillDeclarationElementCommand> commands) {
    for (var cmd : commands) {
        if (cmd.getType() == DeliveryGoodType.BULK && cmd.getEntityId() != null) {
            var style = styleRepository.require(cmd.getEntityId());
            style.setHsCode(cmd.getHsCode());
            style.setGdsModelDesc(cmd.getGdsModelDesc());
            style.setCustomsUnit(cmd.getCustomsUnit());
            style.setDomesticSource(cmd.getDomesticSource());
            styleRepository.save(style);
        } else if (cmd.getType() == DeliveryGoodType.MATERIAL && cmd.getEntityId() != null) {
            var material = materialRepository.require(cmd.getEntityId());
            material.setHsCode(cmd.getHsCode());
            material.setGdsModelDesc(cmd.getGdsModelDesc());
            material.setCustomsUnit(cmd.getCustomsUnit());
            material.setDomesticSource(cmd.getDomesticSource());
            materialRepository.save(material);
        }
    }
}
```

### 前端组件

```vue
<!-- DeclarationElementEditDialog.vue -->
<template>
  <el-dialog v-model="visible" title="编辑报关信息" width="900px" :close-on-click-modal="false">
    <el-alert type="info" :closable="false" class="mb-2">
      修改的信息将保存到款式/物料主数据，后续报关自动使用。
    </el-alert>

    <el-table :data="elements" border size="small" max-height="400">
      <el-table-column label="类型" width="70" align="center">
        <template #default="{ row }">{{ row.type === 'BULK' ? '款式' : '物料' }}</template>
      </el-table-column>
      <el-table-column label="编号" prop="entityCode" width="120" show-overflow-tooltip />
      <el-table-column label="名称" prop="entityName" min-width="120" show-overflow-tooltip />
      <el-table-column label="HS编码" width="120">
        <template #default="{ row }">
          <el-input v-model="row.hsCode" maxlength="10" size="small" placeholder="HS编码" />
        </template>
      </el-table-column>
      <el-table-column label="申报要素" min-width="200">
        <template #default="{ row }">
          <el-input v-model="row.gdsModelDesc" size="small" placeholder="申报要素" />
        </template>
      </el-table-column>
      <el-table-column label="报关单位" width="100">
        <template #default="{ row }">
          <el-input v-model="row.customsUnit" size="small" placeholder="单位" />
        </template>
      </el-table-column>
    </el-table>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</template>
```

---

## 六、与生成流程的整合

### 生成流程调整

```
用户点击"生成"
    │
    ├─► 检测缺失信息
    │       │
    │       ├─► 无缺失 → 直接生成
    │       │
    │       └─► 有缺失 → 弹窗提示
    │                   │
    │                   ├─► "去补充" → 打开编辑报关信息弹窗
    │                   │
    │                   └─► "取消" → 关闭
    │
    └─► 生成完成
```

### 提示弹窗设计

```
┌─────────────────────────────────────────────┐
│ 提示                                [×]      │
├─────────────────────────────────────────────┤
│ 有 3 个款式/物料缺少报关信息，请先补充。      │
│                                             │
│ 缺失项：                                     │
│ • 款式 S2024-001 缺少HS编码                  │
│ • 款式 S2024-002 缺少申报要素                │
│ • 物料 M001 缺少HS编码                       │
├─────────────────────────────────────────────┤
│              [取消]  [去补充]                │
└─────────────────────────────────────────────┘
```

---

## 七、用户体验优化

### 1. 出运明细表格
- 报关信息列放在表格右侧
- 缺失信息用颜色标记（HS编码红色，申报要素橙色）
- 鼠标悬停显示完整内容

### 2. 编辑弹窗
- 表格支持排序、筛选
- 必填字段（HS编码、申报要素）用浅色背景标记
- 保存时校验必填字段

### 3. 操作反馈
- 保存成功后自动刷新出运明细表格
- 显示成功提示
