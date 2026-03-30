<!--
  简单模式模板：列表 + 弹窗编辑
  适用：Customer、Factory 等单表 CRUD
  参考：CustomerMgr.vue
-->
<template>
  <app-page>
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
      
      <!-- 新建按钮 -->
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      
      <!-- 查询/重置按钮 -->
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      
      <!-- 表格数据 -->
      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <el-table-column label="编码" prop="code" width="130"/>
          <el-table-column label="名称" prop="name" :formatter="appGridFormatter.link(handleEdit)"/>
          <el-table-column label="状态" prop="status" :formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"/>
          <!-- 关联对象单列文本：优先 prop 路径，与 appGridFormatter 并列使用 -->
          <!-- <el-table-column label="客户" prop="customer.shortName" width="130"/> -->
          
          <!-- 操作列 -->
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="XxxService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)"/>
              <el-button :disabled="!XxxService.canDelete(row)" :icon="Delete" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    
    <!-- 编辑弹窗 -->
    <app-editor-window :editor="editor" title="XXX 管理" width="1400px">
      <app-editor-view :editor="editor" show-logs @save="save">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!XxxService.canEdit(editor.data)" :icon="Check" :loading="editor.isLoading" @click="save">保存</el-button>
            <el-button :disabled="!XxxService.canSubmit(editor.data)" :icon="CircleCheck" :loading="editor.isLoading" @click="handleSubmit(editor.data)">提交</el-button>
            <el-button :disabled="!XxxService.canDelete(editor.data)" :icon="Delete" :loading="editor.isLoading" @click="handleDelete(editor.data)">删除</el-button>
          </el-button-group>
        </template>
        
        <template #default>
          <el-form ref="formRef" :model="editor.data" label-width="12em" @submit.prevent>
            <div class="space-y-1 pr-24">
              <el-divider content-position="left">基本信息</el-divider>
              <div class="grid grid-cols-2">
                <el-form-item :rules="[{required:true, message:'编码必填'}]" label="编码" prop="code">
                  <el-input v-model.trim="editor.data.code" clearable maxlength="64"/>
                </el-form-item>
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

<script lang="ts" setup>
import { onMounted, useTemplateRef } from "vue"
import { Plus, CircleCheck, Delete, Check, Search, RefreshLeft } from "@icon-park/vue-next"
import type { FormInstance } from "element-plus"
import AppPage from "@/framework/component/AppPage.vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppGridParam from "@/framework/component/AppGridParam.vue"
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
import { get } from "@vueuse/core"

const formRef = useTemplateRef<FormInstance>('formRef')
const editor = useDataEditor<XxxDto>()
const grid = useDataGrid<XxxDto>()
const params = useDataGridParams<XxxQuery>({})

// 查询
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

// 新建
const handleCreate = () => {
  editor.edit({ status: XxxStatus.DRAFT.name })
}

// 编辑
const handleEdit = async (row: XxxDto) => {
  editor.open()
  try {
    const detail = await xxxApi.getById(row.id!)
    editor.edit(detail)
  } finally {
    editor.close()
  }
}

// 保存
const save = async () => {
  await get(formRef)?.validate()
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

// 删除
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

// 提交
const handleSubmit = async (row: XxxDto) => {
  if (!row?.id) return
  await Notifier.messageConfirm('确定提交？')
  try {
    editor.startWriting()
    const res = await xxxApi.submit(row.id!)
    editor.merge(res)
    editor.addSuccess("已提交")
    await query()
  }finally {
    editor.finishWriting()
  }
}

onMounted(query)
</script>
