<!--
  高级模式模板：Mgr 入口
  适用：BulkOrder、MaterialPurchaseContract 等需要详情页的业务
  参考：BulkOrderMgr.vue
-->
<template>
  <!-- 列表页：有 id 时隐藏，显示详情页 -->
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="params.query.no" clearable placeholder="请输入编号"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select v-model="params.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.XxxStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>
      
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      
      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <el-table-column label="编号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpen)"/>
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"/>
          <!-- 关联对象单列文本：优先 prop 路径 -->
          <el-table-column label="客户" prop="customer.shortName" width="130"/>
          
          <!-- 操作列 -->
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="150">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)"/>
              <el-button :disabled="row.$action?.delete" :icon="Delete" @click="handleDelete(row)"/>
              <el-button :disabled="!row.$action?.revoke" :icon="RefreshLeft" type="warning" @click="handleRevoke(row)">撤销</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    
    <!-- 新建弹窗（可选） -->
    <app-editor-window :editor="creator" title="创建 XXX">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="createForm" :model="creator.data" label-width="10em">
          <el-form-item :rules="[{required:true}]" label="客户" prop="customerId">
            <customer-select v-model="creator.data.customerId"/>
          </el-form-item>
        </el-form>
      </app-editor-view>
    </app-editor-window>
  </app-page>
  
  <!-- 详情页 -->
  <xxx-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import { onMounted } from "vue"
import { Plus, CopyDocument, Delete, RefreshLeft, Search } from "@icon-park/vue-next"
import AppPage from "@/framework/component/AppPage.vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppGridParam from "@/framework/component/AppGridParam.vue"
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue"
import AppEditorView from "@/framework/component/AppEditorView.vue"
import useDataGrid from "@/framework/util/useDataGrid"
import useDataGridParams from "@/framework/util/useDataGridParams"
import useDataEditor from "@/framework/util/useDataEditor"
import useOpenById from "@/framework/util/useOpenById"
import Notifier from "@/framework/util/Notifier"
import appGridFormatter from "@/framework/component/AppGridFormatter"
import SysDictionary from "@/application/dictionary/SysDictionary"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import type { XxxQuery } from "@/application/model/query/XxxQuery"
import XxxEdit from './XxxEdit.vue'

const { id, backToList, openById } = useOpenById()
const creator = useDataEditor<XxxDto>()
const grid = useDataGrid<XxxDto>()
const params = useDataGridParams<XxxQuery>({})

const handleOpen = (row: XxxDto) => openById(row.id)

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

const handleCreate = () => {
  creator.edit({ status: XxxStatus.DRAFT.name })
}

const handleCopy = (row: XxxDto) => {
  // 复制逻辑
}

const handleDelete = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定删除？')
  try {
    await xxxApi.delete(row.id!)
    await query()
  } catch (e) {
    Notifier.showError(e as Error)
  }
}

const handleRevoke = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定撤销？')
  try {
    await xxxApi.revoke(row.id!)
    await query()
  } catch (e) {
    Notifier.showError(e as Error)
  }
}

const save = async () => {
  try {
    creator.startWriting()
    await xxxApi.save(creator.data!)
    creator.close()
    await query()
  } finally {
    creator.finishWriting()
  }
}

onMounted(query)
</script>
