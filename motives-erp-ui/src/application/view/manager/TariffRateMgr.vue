<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="国家" label-width="4em">
          <app-dict-select v-model="params.query.country" :dictionary="BizDictionary.Country" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="税种" label-width="4em">
          <el-input v-model="params.query.taxType" clearable placeholder="请输入税种" />
        </app-grid-param>
        <app-grid-param label="生效日期" label-width="4em">
          <el-date-picker
            v-model="effectiveDateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            class="w-full"
            clearable
          />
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
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="国家" prop="country" min-width="120" :formatter="appGridFormatter.link(handleEdit)" />
          <el-table-column label="生效日期" prop="effectiveDate" width="120" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="失效日期" prop="expiryDate" width="120" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="税种" prop="taxType" min-width="120" />
          <el-table-column label="税率" prop="rate" width="100" align="right">
            <template #default="{ row }">
              <span v-if="row.rate != null">{{ (row.rate * 100).toFixed(2) }}%</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="100">
            <el-button-group>
              <el-button :icon="Delete" type="danger" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" title="税率管理" width="600px" height="500px">
      <app-editor-view :editor="editor" @save="save">
        <template #buttons>
          <el-button-group>
            <el-button :loading="editor.isLoading" type="primary" @click="save">保存</el-button>
            <el-button v-if="editor.data.id" :loading="editor.isLoading" type="danger" @click="handleDelete(editor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <el-form ref="formRef" :model="editor.data" label-width="8em" @submit.prevent>
            <div class="space-y-1 pr-24">
              <el-form-item :rules="[{ required: true, message: '国家必填' }]" label="国家" prop="country">
                <el-input v-model.trim="editor.data.country" clearable maxlength="100" placeholder="请输入国家" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '生效日期必填' }]" label="生效日期" prop="effectiveDate">
                <el-date-picker
                  v-model="editor.data.effectiveDate"
                  type="date"
                  placeholder="请选择生效日期"
                  value-format="YYYY-MM-DD"
                  class="w-full"
                />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '失效日期必填' }]" label="失效日期" prop="expiryDate">
                <el-date-picker
                  v-model="editor.data.expiryDate"
                  type="date"
                  placeholder="请选择失效日期"
                  value-format="YYYY-MM-DD"
                  class="w-full"
                />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '税种必填' }]" label="税种" prop="taxType">
                <el-input v-model.trim="editor.data.taxType" clearable maxlength="50" placeholder="请输入税种" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '税率必填' }]" label="税率" prop="rate">
                <el-input type="number" v-model="editor.data.rate" />
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input v-model.trim="editor.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea" placeholder="请输入备注" />
              </el-form-item>
            </div>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import { computed, onMounted, useTemplateRef } from "vue"
import { Delete, Plus, RefreshLeft, Search } from "@element-plus/icons-vue"
import type { FormInstance } from "element-plus"
import AppPage from "@/framework/layout/AppPage.vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppGridParam from "@/framework/component/AppGridParam.vue"
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue"
import AppEditorView from "@/framework/component/AppEditorView.vue"
import useDataGrid from "@/framework/util/useDataGrid"
import useDataGridParams from "@/framework/util/useDataGridParams"
import useDataEditor from "@/framework/util/useDataEditor"
import Notifier from "@/framework/util/Notifier"
import appGridFormatter from "@/framework/component/AppGridFormatter"
import { SystemConsts } from "@/application/common/SystemConsts"
import BizDictionary from "@/application/dictionary/BizDictionary.ts"
import tariffRateApi from "@/application/api/tariffRateApi"
import type { TariffRateDto } from "@/application/model/dto/TariffRateDto"
import type { TariffRateQuery } from "@/application/model/query/TariffRateQuery"
import AppDictSelect from '@/framework/component/AppDictSelect.vue';

const formRef = useTemplateRef<FormInstance>("formRef")
const grid = useDataGrid<TariffRateDto>()
const editor = useDataEditor<TariffRateDto>()
const params = useDataGridParams<TariffRateQuery>({})

const effectiveDateRange = computed({
  get: () => {
    if (params.query.effectiveDateFrom && params.query.effectiveDateTo) {
      return [params.query.effectiveDateFrom, params.query.effectiveDateTo]
    }
    return null
  },
  set: (val: string[] | null) => {
    if (val) {
      params.query.effectiveDateFrom = val[0]
      params.query.effectiveDateTo = val[1]
    } else {
      params.query.effectiveDateFrom = undefined
      params.query.effectiveDateTo = undefined
    }
  },
})

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await tariffRateApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const handleCreate = () => {
  editor.edit({})
}

const handleEdit = async (row: TariffRateDto) => {
  if (!row?.id) return
  editor.open()
  try {
    const detail = await tariffRateApi.getById(row.id)
    editor.edit(detail)
  } catch (e) {
    editor.addError(e as Error)
    editor.close()
  }
}

const save = async () => {
  await formRef.value?.validate()
  try {
    editor.startWriting()
    const res = await tariffRateApi.save(editor.data!)
    editor.merge(res)
    editor.addSuccess("已保存")
    await query()
  } finally {
    editor.finishWriting()
  }
}

const handleDelete = async (row: TariffRateDto) => {
  if (!row?.id) return
  await Notifier.messageConfirm("确定删除？")
  try {
    editor.startWriting()
    await tariffRateApi.delete(row.id)
    await query()
    editor.addWarning("已删除")
    editor.close()
  } finally {
    editor.finishWriting()
  }
}

onMounted(query)
</script>
