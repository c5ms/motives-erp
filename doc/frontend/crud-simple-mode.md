# CRUD 简单模式

> **应用场景**：单表 CRUD，列表 + 弹窗编辑

**核心特征**：
- 单文件：`XxxMgr.vue`（列表+弹窗）
- Hooks：`useDataGrid` + `useDataEditor` + `useDataGridParams`
- 适用：主数据管理、字段适中、无复杂子表

---

## 完整代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`
>
> 直接复制改业务字段名即可使用，关键点已用 `===` 注释标记。

```vue
<script setup lang="ts">
// === 1. 引入依赖 ===
import { onMounted, useTemplateRef } from "vue"
import { Plus, Delete, Search, RefreshLeft } from "@element-plus/icons-vue"
import type { FormInstance } from "element-plus"
import AppPage from "@/framework/component/AppPage.vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue"
import AppEditorView from "@/framework/component/AppEditorView.vue"
import useDataGrid from "@/framework/util/useDataGrid"
import useDataGridParams from "@/framework/util/useDataGridParams"
import useDataEditor from "@/framework/util/useDataEditor"
import Notifier from "@/framework/util/Notifier"
import appGridFormatter from "@/framework/component/AppGridFormatter"
import SysDictionary from "@/application/dictionary/SysDictionary"
import XxxService from "@/application/service/XxxService"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import type { XxxQuery } from "@/application/model/query/XxxQuery"
import XxxStatus from "@/application/model/enums/XxxStatus"

// === 2. 核心状态 ===
const formRef = useTemplateRef<FormInstance>('formRef')
const grid = useDataGrid<XxxDto>()
const editor = useDataEditor<XxxDto>()
const params = useDataGridParams<XxxQuery>({})

// === 3. 查询逻辑 ===
const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await xxxApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

// === 4. CRUD 操作 ===
const handleCreate = () => {
  editor.edit({ status: XxxStatus.DRAFT.name })
}

const handleEdit = async (row: XxxDto) => {
  editor.open()
  try {
    const detail = await xxxApi.getById(row.id!)
    editor.edit(detail)
  } finally {
    editor.close()
  }
}

const save = async () => {
  await formRef.value?.validate()
  try {
    editor.startWriting()
    const res = await xxxApi.save(editor.data!)
    editor.merge(res)
    editor.addSuccess("已保存")
    await query()
  } finally {
    editor.finishWriting()
  }
}

const handleDelete = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定删除？')
  try {
    editor.startWriting()
    await xxxApi.delete(row.id!)
    await query()
    editor.addWarning("已删除")
    editor.close()
  } finally {
    editor.finishWriting()
  }
}

onMounted(query)
</script>

<template>
  <app-page>
    <!-- === 5. 列表区 === -->
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <!-- 查询表单 -->
      <template #form>
        <app-grid-param label="名称">
          <el-input v-model="params.query.name" clearable/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.XxxStatus" placeholder="全部"/>
        </app-grid-param>
      </template>
      
      <!-- 工具栏 -->
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      
      <!-- 表格 -->
      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <!-- 编号列 -->
          <el-table-column label="编号" prop="code" width="130"/>
          <!-- 名称：可点击链接 -->
          <el-table-column label="名称" prop="name" :formatter="appGridFormatter.link(handleEdit)"/>
          <!-- 状态：字典列 -->
          <el-table-column label="状态" prop="status" :formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"/>
          
          <!-- 操作列 -->
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button :disabled="!XxxService.canDelete(row)" :icon="Delete" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    
    <!-- === 6. 弹窗编辑区 === -->
    <app-editor-window :editor="editor" title="XXX 管理" width="1400px">
      <app-editor-view :editor="editor" show-logs @save="save">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!XxxService.canEdit(editor.data)" :loading="editor.isLoading" type="primary" @click="save">保存</el-button>
            <el-button :disabled="!XxxService.canDelete(editor.data)" :loading="editor.isLoading" type="danger" @click="handleDelete(editor.data)">删除</el-button>
          </el-button-group>
        </template>
        
        <template #default>
          <el-form ref="formRef" :model="editor.data" label-width="12em" @submit.prevent>
            <div class="space-y-1 pr-24">
              <el-divider content-position="left">基本信息</el-divider>
              <div class="grid grid-cols-2">
                <!-- 编码：必填 -->
                <el-form-item :rules="[{required:true, message:'编码必填'}]" label="编码" prop="code">
                  <el-input v-model.trim="editor.data.code" clearable maxlength="64"/>
                </el-form-item>
                <!-- 名称：必填 -->
                <el-form-item :rules="[{required:true, message:'名称必填'}]" label="名称" prop="name">
                  <el-input v-model.trim="editor.data.name" clearable maxlength="200"/>
                </el-form-item>
              </div>
            </div>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>
```

---

## 核心规则（精简）

- ✅ 状态管理用 `useDataGrid` + `useDataEditor` + `useDataGridParams`
- ✅ 表格列格式化用 `appGridFormatter`，禁止手写 formatter
- ✅ 关联对象用 `prop="customer.shortName"`，无需 formatter
- ✅ 状态判断用 `XxxService.canEdit(row)` 或 `row.$action?.edit`，禁止魔法值
- ❌ 禁止手写格式化函数（如 `row => row.status === 'DRAFT' ? '草稿' : '已生效'`）
- ❌ 禁止批量加 `-` 占位符（空值默认留空）

---

## 常见问题（精简）

**Q: 如何添加查询条件？**
在 `#form` slot 加 `<app-grid-param>`，参考代码注释 `=== 5. 列表区 ===`。

**Q: 如何添加表格列？**
在 `el-table` 加 `el-table-column`，格式化方法见 `table-column-formatting.md`。

**Q: 如何添加表单字段？**
在 `el-form` 加 `el-form-item`，参考代码注释 `=== 6. 弹窗编辑区 ===`。

**Q: Hooks API 如何使用？**
详见 `framework-tools.md`。

---

## 典型案例

- `application/view/manager/SupplierMgr.vue`（供应商管理）
- `application/view/manager/WarehouseMgr.vue`（仓库管理）
- `application/view/manager/CustomerMgr.vue`（客户管理）