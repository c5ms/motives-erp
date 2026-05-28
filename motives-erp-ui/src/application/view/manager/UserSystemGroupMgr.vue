<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="用户姓名">
          <el-input v-model="params.query.name" clearable placeholder="请输入用户姓名" />
        </app-grid-param>
        <app-grid-param label="工号">
          <el-input v-model="params.query.jobNumber" clearable placeholder="请输入工号" />
        </app-grid-param>
        <app-grid-param label="是否启用">
          <el-select v-model="params.query.active" clearable placeholder="全部">
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
          </el-select>
        </app-grid-param>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <el-table-column label="#" prop="id" width="80" />
          <el-table-column label="姓名" prop="name" width="120" />
          <el-table-column label="工号" prop="jobNumber" width="100" />
          <el-table-column label="部门" prop="departmentName" min-width="150" />
          <el-table-column label="职位" prop="position" width="150" />
          <el-table-column label="系统组织架构" min-width="200">
            <template #default="{ row }">
              <span v-if="row.systemGroupNames">
                {{ row.systemGroupNames }}
              </span>
              <el-tag v-else type="info" size="small">未授权</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="授权有效期" min-width="150">
            <template #default="{ row }">
              <span v-if="row.systemGroupValidFrom">
                {{ row.systemGroupValidFrom }} ~ {{ row.systemGroupValidTo || '长期' }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="是否启用" prop="active" align="center" width="80" :formatter="appGridFormatter.yesOrNo()" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="100">
            <el-button :icon="Key" @click="handleSetSystemGroup(row)" />
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" title="设置系统组织架构授权" width="600px">
      <app-editor-view :editor="editor" @save="save">
        <template #buttons>
          <el-button :loading="editor.isLoading" type="primary" @click="save">保存</el-button>
          <el-button :loading="editor.isLoading" @click="editor.close()">取消</el-button>
          <el-button v-if="(editor.data?.systemGroupIds?.length ?? 0) > 0" :loading="editor.isLoading" type="danger" @click="handleDeleteAuth">取消授权</el-button>
        </template>
        <template #default>
          <el-form ref="formRef" :model="editor.data" label-width="10em" @submit.prevent>
            <div class="space-y-1 pr-24">
              <el-divider content-position="left">用户信息</el-divider>
              <el-form-item label="用户姓名">
                <el-input :value="editor.data?.name" disabled />
              </el-form-item>
              <el-form-item label="部门">
                <el-input :value="editor.data?.departmentName" disabled />
              </el-form-item>
              <el-divider content-position="left">授权设置</el-divider>
              <el-form-item :rules="[{ required: true, message: '请选择系统组织架构' }]" label="系统组织架构" prop="systemGroupIds">
                <el-select
                  v-model="editor.data.systemGroupIds"
                  multiple
                  clearable
                  filterable
                  collapse-tags
                  collapse-tags-tooltip
                  placeholder="请选择系统组织架构（可多选）"
                  style="width: 100%"
                >
                  <el-option v-for="group in systemGroupList" :key="group.id" :label="group.name" :value="group.id">
                    <span>[{{ group.code }}] {{ group.name }}</span>
                    <span style="color: #8492a6; font-size: 12px; margin-left: 8px">
                      ({{ group.dept?.name || '无部门' }})
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="有效起始日期" prop="systemGroupValidFrom">
                <el-date-picker v-model="editor.data.systemGroupValidFrom" type="date" placeholder="选择起始日期" value-format="YYYY-MM-DD" style="width: 100%" />
              </el-form-item>
              <el-form-item label="有效结束日期" prop="systemGroupValidTo">
                <el-date-picker v-model="editor.data.systemGroupValidTo" type="date" placeholder="留空表示长期有效" value-format="YYYY-MM-DD" style="width: 100%" />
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
import { Search, RefreshLeft, Key } from '@element-plus/icons-vue'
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
import dingUserApi from '@/application/api/dingUserApi'
import systemGroupApi from '@/application/api/systemGroupApi'
import userSystemGroupApi from '@/application/api/userSystemGroupApi'
import type { DingUserDto } from '@/application/model/dto/DingUserDto'
import type { DingUserQuery } from '@/application/model/query/DingUserQuery'
import type { SystemGroupDto } from '@/application/model/dto/SystemGroupDto'
import type { UserSystemGroupDto } from '@/application/model/dto/UserSystemGroupDto'

const formRef = useTemplateRef<FormInstance>('formRef')
const grid = useDataGrid<DingUserDto>()
const editor = useDataEditor<DingUserDto>()
const params = useDataGridParams<DingUserQuery>({})
const systemGroupList = ref<SystemGroupDto[]>([])

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await dingUserApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const loadSystemGroupList = async () => {
  try {
    systemGroupList.value = await systemGroupApi.listAllActive()
  } catch (e) {
    console.error('加载系统组织架构列表失败', e)
  }
}

const handleSetSystemGroup = async (row: DingUserDto) => {
  editor.edit({
    id: row.id,
    name: row.name,
    departmentName: row.departmentName,
    systemGroupIds: row.systemGroupIds || [],
    systemGroupNames: row.systemGroupNames,
    systemGroupValidFrom: row.systemGroupValidFrom,
    systemGroupValidTo: row.systemGroupValidTo,
  })
}

const save = async () => {
  await formRef.value?.validate()
  try {
    editor.startWriting()
    const dto: UserSystemGroupDto = {
      userId: editor.data!.id,
      systemGroupIds: editor.data!.systemGroupIds,
      validFrom: editor.data!.systemGroupValidFrom,
      validTo: editor.data!.systemGroupValidTo,
    }
    await userSystemGroupApi.set(dto)
    editor.addSuccess('已保存')
    await query()
    editor.close()
  } finally {
    editor.finishWriting()
  }
}

const handleDeleteAuth = async () => {
  await Notifier.messageConfirm('确定取消该用户的系统组织架构授权？')
  try {
    editor.startWriting()
    await userSystemGroupApi.delete(editor.data!.id!.toString())
    editor.addSuccess('已取消授权')
    await query()
    editor.close()
  } finally {
    editor.finishWriting()
  }
}

onMounted(async () => {
  await loadSystemGroupList()
  await query()
})
</script>