<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="类型">
          <el-select v-model="params.query.type" clearable placeholder="全部">
            <el-option label="大货" value="BULK"/>
            <el-option label="物料" value="MATERIAL"/>
          </el-select>
        </app-grid-param>
        <app-grid-param label="关键词">
          <el-input v-model="params.query.keyword" clearable placeholder="款式名称/物料名称"/>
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
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeclarationElementType)" label="类型" prop="type" width="100"/>
          <el-table-column label="款式名称/物料名称" min-width="200">
            <template #default="{ row }">
              {{ row.style?.styleName || row.material?.invoiceName || '' }}
            </template>
          </el-table-column>
          <el-table-column label="HS编码" prop="hsCode" min-width="120"/>
          <el-table-column label="报关品名" prop="declarationName" min-width="150"/>
          <el-table-column label="申报要素" prop="declarationElement" min-width="300"/>
          <el-table-column label="单位" prop="unit" min-width="80"/>
          <el-table-column label="境内货源地" prop="domesticSource" min-width="120"/>
          <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_datetime)" label="创建时间" prop="createAt" width="160"/>

          <el-table-column v-slot="{ row }" align="center" fixed="right" label="操作" width="130">
            <el-button-group>
              <el-button :icon="Edit" @click="handleEdit(row)"/>
              <el-button :icon="Delete" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" title="申报要素模板" width="800px">
      <app-editor-view :editor="editor" @save="save">
        <template #buttons>
          <el-button :icon="Check" :loading="editor.isLoading" type="primary" @click="save">保存</el-button>
        </template>

        <template #default>
          <el-form ref="formRef" :model="editor.data" label-width="12em" @submit.prevent>
            <div class="space-y-1 pr-24">
              <el-divider content-position="left">基本信息</el-divider>
              <div class="grid grid-cols-2">
                <el-form-item :rules="[{ required: true, message: '类型必填' }]" label="类型" prop="type">
                  <el-select v-model="editor.data.type" @change="handleTypeChange">
                    <el-option label="大货" value="BULK"/>
                    <el-option label="物料" value="MATERIAL"/>
                  </el-select>
                </el-form-item>
              </div>
              <div v-if="editor.data.type === 'BULK'" class="grid grid-cols-2">
                <el-form-item :rules="[{ required: true, message: '款式必填' }]" label="款式" prop="styleId">
                  <style-select v-model="editor.data.styleId" clearable @select="handleStyleSelect"/>
                </el-form-item>
              </div>
              <div v-if="editor.data.type === 'MATERIAL'" class="grid grid-cols-2">
                <el-form-item :rules="[{ required: true, message: '物料必填' }]" label="物料" prop="materialId">
                  <material-select v-model="editor.data.materialId" clearable @select="handleMaterialSelect"/>
                </el-form-item>
              </div>
            </div>

            <el-divider content-position="left">申报要素</el-divider>
            <div class="space-y-1 pr-24">
              <div class="grid grid-cols-2">
                <el-form-item label="HS编码" prop="hsCode">
                  <el-input v-model="editor.data.hsCode" clearable maxlength="20"/>
                </el-form-item>
                <el-form-item label="报关品名" prop="declarationName">
                  <el-input v-model="editor.data.declarationName" clearable maxlength="500"/>
                </el-form-item>
              </div>
              <el-form-item label="申报要素" prop="declarationElement">
                <el-input v-model="editor.data.declarationElement" clearable maxlength="1000" type="textarea" :rows="3"/>
              </el-form-item>
              <div class="grid grid-cols-2">
                <el-form-item label="单位" prop="unit">
                  <el-input v-model="editor.data.unit" clearable maxlength="20"/>
                </el-form-item>
                <el-form-item label="境内货源地" prop="domesticSource">
                  <el-input v-model="editor.data.domesticSource" clearable maxlength="200"/>
                </el-form-item>
              </div>
              <el-form-item label="备注" prop="remark">
                <el-input v-model="editor.data.remark" clearable maxlength="500" type="textarea"/>
              </el-form-item>
            </div>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue'
import { Plus, Check, Delete, Edit, Search, RefreshLeft } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue'
import AppEditorView from '@/framework/component/AppEditorView.vue'
import useDataGrid from '@/framework/util/useDataGrid'
import useDataGridParams from '@/framework/util/useDataGridParams'
import useDataEditor from '@/framework/util/useDataEditor'
import Notifier from '@/framework/util/Notifier'
import appGridFormatter from '@/framework/component/AppGridFormatter'
import SysDictionary from '@/application/dictionary/SysDictionary'
import declarationElementTemplateApi from '@/application/api/declarationElementTemplateApi'
import type { DeclarationElementTemplateDto } from '@/application/model/dto/DeclarationElementTemplateDto'
import StyleSelect from '@/application/view/support/select/StyleSelectV2.vue'
import MaterialSelect from '@/application/view/support/select/MaterialSelectV2.vue'
import { SystemConsts } from "@/application/common/const.ts";


const formRef = useTemplateRef<FormInstance>('formRef')
const editor = useDataEditor<DeclarationElementTemplateDto>()
const grid = useDataGrid<DeclarationElementTemplateDto>()
const params = useDataGridParams<{ type?: string; keyword?: string }>({})

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await declarationElementTemplateApi.query(
      params.query.type as any,
      params.query.keyword || '',
      grid.pagination
    )
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const handleCreate = () => {
  editor.edit({ type: 'BULK' })
}

const handleEdit = async (row: DeclarationElementTemplateDto) => {
  if (!row?.id) return
  editor.open()
  try {
    const detail = await declarationElementTemplateApi.getById(row.id)
    editor.edit(detail)
  } catch (e) {
    editor.addError(e as Error)
    editor.close()
  }
}

const handleTypeChange = () => {
  if (editor.data) {
    editor.data.styleId = undefined
    editor.data.materialId = undefined
  }
}

const handleStyleSelect = async (style: { styleName?: string, id?: number } | null) => {
  if (!editor.data) return
  
  if (style?.styleName && !editor.data.declarationName) {
    editor.data.declarationName = style.styleName
  }

  if (!editor.data.id && style?.id && editor.data.type === 'BULK') {
    try {
      const defaultElement = await declarationElementTemplateApi.buildDefault('BULK', style.id, undefined)
      if (defaultElement && !editor.data.declarationElement) {
        editor.data.declarationElement = defaultElement
      }
    } catch (e) {
      console.error('获取默认申报要素失败', e)
    }
  }
}

const handleMaterialSelect = async (material: { invoiceName?: string, id?: number } | null) => {
  if (!editor.data) return
  
  if (material?.invoiceName && !editor.data.declarationName) {
    editor.data.declarationName = material.invoiceName
  }

  if (!editor.data.id && material?.id && editor.data.type === 'MATERIAL') {
    try {
      const defaultElement = await declarationElementTemplateApi.buildDefault('MATERIAL', undefined, material.id)
      if (defaultElement && !editor.data.declarationElement) {
        editor.data.declarationElement = defaultElement
      }
    } catch (e) {
      console.error('获取默认申报要素失败', e)
    }
  }
}

const save = async () => {
  await formRef.value?.validate()
  try {
    editor.startWriting()
    const res = await declarationElementTemplateApi.save(editor.data!)
    editor.merge(res)
    editor.addSuccess('已保存')
    await query()
    editor.close()
  } catch (e) {
    editor.addError(e as Error)
  } finally {
    editor.finishWriting()
  }
}

const handleDelete = async (row: DeclarationElementTemplateDto) => {
  await Notifier.messageConfirm('确定删除？')
  try {
    editor.startWriting()
    await declarationElementTemplateApi.delete(row.id!)
    await query()
    editor.addWarning('已删除')
    editor.close()
  } finally {
    editor.finishWriting()
  }
}

onMounted(query)
</script>
