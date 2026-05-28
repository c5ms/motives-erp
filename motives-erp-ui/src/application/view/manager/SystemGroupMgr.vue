<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="架构名称">
          <el-input v-model="params.query.name" clearable placeholder="请输入架构名称" />
        </app-grid-param>
        <app-grid-param label="是否启用">
          <el-select v-model="params.query.active" clearable placeholder="全部">
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
          </el-select>
        </app-grid-param>
        <app-grid-param label="是否自动创建">
          <el-select v-model="params.query.autoCreated" clearable placeholder="全部">
            <el-option label="自动创建" :value="true" />
            <el-option label="手动创建" :value="false" />
          </el-select>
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
          <el-table-column label="#" prop="id" width="80" />
          <el-table-column label="架构编号" prop="code" width="150" />
          <el-table-column label="架构名称" prop="name" width="200" />
          <el-table-column label="包含部门" prop="deptIds" min-width="200">
            <template #default="{ row }">
              <span v-if="row.depts && row.depts.length > 0">
                {{ row.depts.map((d: any) => d.name).join(', ') }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="是否自动创建" prop="autoCreated" align="center" width="100" :formatter="appGridFormatter.onTrue('自动创建', 'info')" />
          <el-table-column label="是否启用" prop="active" align="center" width="80" :formatter="appGridFormatter.yesOrNo()" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button :icon="Edit" @click="handleEdit(row)" />
              <el-button :icon="Delete" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" title="系统内组织架构" width="600px">
      <app-editor-view :editor="editor" @save="save">
        <template #buttons>
          <el-button :loading="editor.isLoading" type="primary" @click="save">保存</el-button>
          <el-button :disabled="!editor.data?.id" :loading="editor.isLoading" type="danger" @click="handleDelete(editor.data)">删除</el-button>
        </template>
        <template #default>
          <el-form ref="formRef" :model="editor.data" label-width="12em" @submit.prevent>
            <div class="space-y-1 pr-24">
              <el-divider content-position="left">基本信息</el-divider>
              <el-form-item :rules="[{ required: true, message: '架构编号必填' }]" label="架构编号" prop="code">
                <el-input v-model.trim="editor.data.code" clearable maxlength="50" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '架构名称必填' }]" label="架构名称" prop="name">
                <el-input v-model.trim="editor.data.name" clearable maxlength="100" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '部门列表必填' }]" label="包含部门" prop="deptIds">
                <el-tree-select
                  v-model="editor.data.deptIds"
                  :data="dingDeptTree"
                  multiple
                  clearable
                  collapse-tags
                  collapse-tags-tooltip
                  max-collapse-tags="3"
                  placeholder="请选择部门"
                  check-strictly
                  :props="{ label: 'name', value: 'deptId', children: 'children' }"
                />
              </el-form-item>
              <el-form-item label="是否启用" prop="active">
                <el-switch v-model="editor.data.active" />
              </el-form-item>
            </div>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import { onMounted, ref, useTemplateRef } from 'vue'
import { Plus, Delete, Search, RefreshLeft, Edit } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue'
import AppEditorView from '@/framework/component/AppEditorView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import useDataGrid from '@/framework/util/useDataGrid'
import useDataGridParams from '@/framework/util/useDataGridParams'
import useDataEditor from '@/framework/util/useDataEditor'
import Notifier from '@/framework/util/Notifier'
import appGridFormatter from '@/framework/component/AppGridFormatter'
import systemGroupApi from '@/application/api/systemGroupApi'
import dingDeptApi from '@/application/api/dingDeptApi'
import type { SystemGroupDto } from '@/application/model/dto/SystemGroupDto'
import type { SystemGroupQuery } from '@/application/model/query/SystemGroupQuery'

import type { DingDeptDto } from '@/application/model/dto/DingDeptDto'

const formRef = useTemplateRef<FormInstance>('formRef')
const grid = useDataGrid<SystemGroupDto>()
const editor = useDataEditor<SystemGroupDto>()
const params = useDataGridParams<SystemGroupQuery>({})
const dingDeptTree = ref<DingDeptDto[]>([])

const flattenDepts = (depts: DingDeptDto[]): DingDeptDto[] => {
  const result: DingDeptDto[] = []
  for (const dept of depts) {
    if (!dept.children || dept.children.length === 0) {
      result.push(dept)
    } else {
      result.push(...flattenDepts(dept.children))
    }
  }
  return result
}

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await systemGroupApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const loadDingDeptList = async () => {
  try {
    dingDeptTree.value = await dingDeptApi.list()
  } catch (e) {
    console.error('加载钉钉部门列表失败', e)
  }
}

const handleCreate = () => {
  editor.edit({ active: true, autoCreated: false, deptIds: [], code: '' })
}

const handleEdit = async (row: SystemGroupDto) => {
  try {
    const detail = await systemGroupApi.getById(row.id!)
    if (detail) {
      detail.deptIds = detail.deptIds || []
      editor.edit(detail)
    } else {
      Notifier.messageError('获取详情失败')
    }
  } catch (e) {
    editor.addError(e as Error)
  }
}

const save = async () => {
  await formRef.value?.validate()
  try {
    editor.startWriting()
    const res = await systemGroupApi.save(editor.data!)
    editor.merge(res)
    editor.addSuccess('已保存')
    await query()
    editor.close()
  } finally {
    editor.finishWriting()
  }
}

const handleDelete = async (row: SystemGroupDto) => {
  if (!row?.id) return
  await Notifier.messageConfirm('确定删除该系统内组织架构？')
  try {
    editor.startWriting()
    await systemGroupApi.delete(row.id!)
    await query()
    editor.addWarning('已删除')
    editor.close()
  } finally {
    editor.finishWriting()
  }
}

onMounted(async () => {
  await loadDingDeptList()
  await query()
})
</script>