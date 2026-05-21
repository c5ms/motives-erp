# 报关信息Tab页设计方案

## 一、改造方案

**直接在 `CustomsDeclarationShipments.vue` 里面改造，用 Tab 包裹原有内容。**

```
改造前：
CustomsDeclarationShipments.vue
└── AppPanel
    └── el-table（出运明细 + HS编码列 + 申报要素列）

改造后：
CustomsDeclarationShipments.vue
└── AppPanel
    └── el-tabs
        ├── Tab1: 出运明细（原表格，移除HS编码、申报要素列）
        └── Tab2: 报关信息（可编辑表格）
```

---

## 二、具体改造内容

### 修改 `CustomsDeclarationShipments.vue`

| 改造项 | 内容 |
|-------|------|
| 添加 Tab | 用 `el-tabs` 包裹原有内容 |
| Tab1 | 出运明细（移除HS编码、申报要素列） |
| Tab2 | 报关信息（新增，可编辑表格） |
| 移除 | "编辑报关信息" 按钮、弹窗相关代码 |

### 删除组件

| 组件 | 原因 |
|-----|------|
| `DeclarationElementEditDialog.vue` | 不再需要弹窗 |

---

## 三、实现步骤

| 步骤 | 任务 |
|-----|------|
| 1 | 在 `CustomsDeclarationShipments.vue` 中添加 `el-tabs` |
| 2 | 将原有表格移到 Tab1 |
| 3 | 新增 Tab2 报关信息表格 |
| 4 | 移除 HS编码、申报要素列 |
| 5 | 移除弹窗相关代码 |
| 6 | 删除 `DeclarationElementEditDialog.vue` |

---

## 四、代码示例

```vue
<template>
  <app-panel :icon="Box" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>{{ isMaterial ? '物料出运' : '大货出运' }}</span>
    </template>
    <template #buttons>
      <!-- Tab1 的按钮 -->
      <template v-if="activeTab === 'shipments'">
        <template v-if="isEditing">
          <el-button :icon="Check" :loading="saving" type="success" @click="handleSave">保存</el-button>
          <el-button :icon="Back" :disabled="saving" @click="handleCancelEdit">取消</el-button>
        </template>
        <template v-else>
          <el-button :icon="Edit" @click="handleStartEdit">编辑</el-button>
        </template>
        <el-button :icon="Refresh" :disabled="saving" @click="loadShipments()">刷新</el-button>
      </template>
      <!-- Tab2 的按钮 -->
      <template v-else>
        <el-button type="primary" :loading="elementSaving" @click="handleElementSave">保存</el-button>
        <el-button :icon="Refresh" @click="loadElements()">刷新</el-button>
      </template>
    </template>

    <el-tabs v-model="activeTab" type="border-card">
      <!-- Tab1: 出运明细 -->
      <el-tab-pane label="出运明细" name="shipments">
        <el-table v-if="!isMaterial" :data="bulkShipments" ...>
          <!-- 移除 HS编码、申报要素 列 -->
        </el-table>
        <el-table v-else :data="materialShipments" ...>
          <!-- 移除 HS编码、申报要素 列 -->
        </el-table>
      </el-tab-pane>

      <!-- Tab2: 报关信息 -->
      <el-tab-pane label="报关信息" name="elements">
        <el-alert type="info" :closable="false" class="mb-2">
          修改的信息将保存到款式/物料主数据，后续报关自动使用。
        </el-alert>
        <el-table :data="declarationElements" border size="small" max-height="500">
          <el-table-column label="类型" width="70" align="center">
            <template #default="{ row }">{{ row.type === 'BULK' ? '款式' : '物料' }}</template>
          </el-table-column>
          <el-table-column label="编号" prop="entityCode" width="120" />
          <el-table-column label="名称" prop="entityName" min-width="120" />
          <el-table-column label="HS编码" width="130">
            <template #default="{ row }">
              <el-input v-model="row.hsCode" maxlength="10" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="申报要素" min-width="200">
            <template #default="{ row }">
              <el-input v-model="row.gdsModelDesc" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="报关单位" width="100">
            <template #default="{ row }">
              <el-input v-model="row.customsUnit" size="small" />
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </app-panel>
</template>
```

---

## 五、优点

| 优点 | 说明 |
|-----|------|
| 简单 | 不需要新建文件，直接改造现有组件 |
| 简洁 | 不需要弹窗，直接在Tab页编辑 |
| 直观 | 出运明细和报关信息分离，各司其职 |
| 高效 | 表格可编辑，适合批量操作 |
