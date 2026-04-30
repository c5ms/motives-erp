<template>
  <app-page>
    <app-grid-view :grid="roleGrid" pagination query-form-label-width="5em" show-query-form use-auto-height @query="queryRole">
      <template #form>
        <app-grid-param label="名称">
          <el-input v-model="roleGridParams.query.name" clearable placeholder="包含">
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRole()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryRole(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="roleGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="right" width="70" />
          <el-table-column label="名称" prop="name" width="120" :formatter="appGridFormatter.link(handleEdit)" />
          <el-table-column label="权限" min-width="280">
            <template #default="{ row }">
              <app-tag v-for="p in permissionLabelList(row.permissions)" plain :key="p.code" class="mr-1 mb-1">{{ p.label }}</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" fixed="right" width="100">
            <template #default="{ row }">
              <el-button :icon="Delete" @click="deleteRole(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="roleEditor" height="900px" title="功能角色" width="800px">
      <app-editor-view :editor="roleEditor" show-logs @save="saveRole">
        <template #buttons>
          <el-button :icon="Check" :loading="roleEditor.isLoading" @click="saveRole">保存</el-button>
          <el-button :disabled="!roleEditor.data?.id" :icon="Delete" :loading="roleEditor.isLoading" @click="deleteRole(roleEditor.data)">删除</el-button>
        </template>
        <template #default>
          <div class="p-4 space-y-4">
            <el-form ref="roleFormRef" :model="roleEditor.data" label-width="5em" @submit.prevent>
              <el-form-item label="名称" prop="name" :rules="[{ required: true, message: '名称必填' }]">
                <el-input v-model.trim="roleEditor.data.name" clearable maxlength="100" placeholder="角色显示名称" />
              </el-form-item>
              <el-form-item label="权限" prop="permissions">
                <RolePermissionSelector
                  :model-value="roleEditor.data?.permissions ?? []"
                  @update:model-value="
                    v => {
                      if (roleEditor.data) roleEditor.data.permissions = v;
                    }
                  "
                />
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import Notifier from '@/framework/util/Notifier.ts';
import roleApi from '@/application/api/roleApi.ts';
import type { RoleDto } from '@/application/model/dto/RoleDto.ts';
import type { RoleQuery } from '@/application/model/query/RoleQuery.ts';
import AppTag from '@/framework/component/AppTag.vue';

import RolePermissionSelector from '@/application/view/domain/user/RolePermissionSelector.vue';
import permissions from '@/application/common/permissions';

const roleFormRef = useTemplateRef<FormInstance>('roleFormRef');
const roleEditor = useDataEditor<RoleDto>();
const roleGrid = useDataGrid<RoleDto>();
const roleGridParams = useDataGridParams<RoleQuery>({});

const permissionByCode = new Map(Object.values(permissions).map(p => [p.code, p]));

function permissionLabelList(codes?: string[]): { code: string; label: string }[] {
  if (!codes?.length) return [];
  return codes.map(code => {
    const p = permissionByCode.get(code);
    return { code, label: p ? `${p.group}/${p.label}` : code };
  });
}

const queryRole = async (reset = false) => {
  try {
    if (reset) roleGridParams.reset();
    roleGrid.startLoading();
    const result = await roleApi.query(roleGridParams.query, roleGrid.pagination);
    roleGrid.updatePage(result);
  } finally {
    roleGrid.finishLoading();
  }
};

const handleCreate = () => {
  roleEditor.edit({ name: '', permissions: [] });
};

const handleEdit = async (row: RoleDto) => {
  try {
    const detail = await roleApi.getById(row.id!);
    if (!detail) {
      roleEditor.addError(new Error('角色不存在'));
      return;
    }
    roleEditor.edit({ ...detail, permissions: detail.permissions ?? [] });
  } catch (e) {
    roleEditor.addError(e as Error);
  }
};

const saveRole = async () => {
  await roleFormRef.value?.validate();
  try {
    roleEditor.startWriting();
    const resp = await roleApi.save(roleEditor.data);
    roleEditor.merge(resp);
    roleEditor.addSuccess('已保存');
    await queryRole();
  } catch (e) {
    roleEditor.addError(e as Error);
  } finally {
    roleEditor.finishWriting();
  }
};

const deleteRole = async (row: RoleDto) => {
  await Notifier.messageConfirm('确定要删除该角色吗？');
  try {
    roleEditor.startWriting();
    await roleApi.delete(row.id!);
    await queryRole();
    roleEditor.addWarning('角色已删除');
    roleEditor.close();
  } catch (e) {
    roleEditor.addError(e as Error);
  } finally {
    roleEditor.finishWriting();
  }
};

onMounted(queryRole);
</script>
