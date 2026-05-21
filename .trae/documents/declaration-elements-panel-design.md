# 报关信息独立面板设计方案

## 一、改造方案

**创建一个新的独立面板 `CustomsDeclarationElements.vue`，放在出运明细和报关单据之间。**

```
CustomsDeclarationEdit.vue
├── 报关受理基本信息
├── 出运委托
├── 出运明细
├── 报关信息（新建面板）← 插入位置
└── 报关单据
```

---

## 二、实现步骤

| 步骤 | 任务 | 文件 |
|-----|------|------|
| 1 | 创建报关信息面板组件 | `CustomsDeclarationElements.vue` |
| 2 | 在编辑页面中挂载新组件 | `CustomsDeclarationEdit.vue` |
| 3 | 从出运明细中移除报关信息相关代码 | `CustomsDeclarationShipments.vue` |
| 4 | 删除弹窗组件 | `DeclarationElementEditDialog.vue` |

---

## 三、代码示例

### CustomsDeclarationElements.vue

```vue
<template>
  <app-panel :icon="Document" title="报关信息">
    <template #buttons>
      <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </template>

    <el-alert type="info" :closable="false" class="mb-2">
      修改的信息将保存到款式/物料主数据，后续报关自动使用。
    </el-alert>

    <el-table :data="elements" border size="small" max-height="400">
      <el-table-column label="类型" width="70" align="center">
        <template #default="{ row }">{{ row.type === 'BULK' ? '款式' : '物料' }}</template>
      </el-table-column>
      <el-table-column label="编号" prop="entityCode" width="120" show-overflow-tooltip />
      <el-table-column label="名称" prop="entityName" min-width="120" show-overflow-tooltip />
      <el-table-column label="HS编码" width="130">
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
  </app-panel>
</template>
```

### CustomsDeclarationEdit.vue 改造

```vue
<!-- 原来 -->
<customs-declaration-requests :declaration="detail.data!" @requests-changed="loadDetail"/>
<customs-declaration-shipments :declaration="detail.data" @saved="loadDetail"/>
<customs-declaration-documents :declaration-id="detail.data?.id" />

<!-- 改为 -->
<customs-declaration-requests :declaration="detail.data!" @requests-changed="loadDetail"/>
<customs-declaration-shipments :declaration="detail.data" @saved="loadDetail"/>
<customs-declaration-elements :declaration="detail.data" @saved="loadDetail"/>
<customs-declaration-documents :declaration-id="detail.data?.id" />
```

### CustomsDeclarationShipments.vue 改造

- 移除 HS编码、申报要素 列
- 移除 "编辑报关信息" 按钮
- 移除弹窗相关代码

---

## 四、优点

| 优点 | 说明 |
|-----|------|
| 独立 | 报关信息独立面板，职责清晰 |
| 简洁 | 不需要弹窗，直接编辑 |
| 高效 | 表格可编辑，适合批量操作 |
| 不影响原组件 | 出运明细保持原有功能 |
