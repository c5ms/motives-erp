<template>
  <app-page>
    <app-grid-view :grid="menuGrid" @query="queryMenu">
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建菜单</el-button>
      </template>
      <template #buttons></template>
      <template #data>
        <el-table
          :data="menuGrid.rows"
          :tree-props="{ children: 'children' }"
          :default-expand-all="true"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          show-overflow-tooltip
        >
          <el-table-column label="菜单名称" min-width="180" prop="name">
            <template #default="{ row }">
              <el-link type="primary" @click="handleEdit(row)">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="100" prop="type" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.type === 'MENU' && !row.path" type="primary">目录</app-tag>
              <app-tag v-else-if="row.type === 'MENU'" type="success">菜单</app-tag>
              <app-tag v-else-if="row.type === 'BUTTON'" type="warning">按钮</app-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80" prop="status" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.status === 'ACTIVE'" type="success">启用</app-tag>
              <app-tag v-else-if="row.status === 'DISABLED'" type="danger">禁用</app-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="子菜单数" width="90" align="center">
            <template #default="{ row }">
              <span :class="row.children?.length ? 'text-blue-600 font-medium' : 'text-gray-400'">
                {{ row.children?.length ?? 0 }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="路径" min-width="150" prop="path">
            <template #default="{ row }">
              {{ row.path || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="排序" width="80" prop="sortOrder" align="right">
            <template #default="{ row }">
              <span :class="row.sortOrder >= 100 ? 'text-red-500' : ''">{{ row.sortOrder }}</span>
            </template>
          </el-table-column>
          <el-table-column label="权限标识" min-width="150" prop="perms">
            <template #default="{ row }">
              {{ row.perms || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right" align="center">
            <template #default="{ row }">
              <el-button-group>
                <el-tooltip content="新建子菜单" placement="top">
                  <el-button :icon="Plus" @click="handleCreateChild(row)" />
                </el-tooltip>
                <el-tooltip content="编辑" placement="top">
                  <el-button :icon="Edit" @click="handleEdit(row)" />
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
                  <el-button :icon="Delete" @click="handleDelete(row)" />
                </el-tooltip>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="menuEditor" height="700px" title="菜单编辑" width="600px">
      <app-editor-view :editor="menuEditor" show-logs @save="saveMenu">
        <template #buttons>
          <el-button :icon="Check" :loading="menuEditor.isLoading" @click="saveMenu">保存</el-button>
          <el-button :disabled="!menuEditor.data?.id" :icon="Delete" :loading="menuEditor.isLoading" @click="handleDelete(menuEditor.data)">删除</el-button>
        </template>
        <template #default>
          <el-form ref="menuFormRef" :model="menuEditor.data" label-width="8em" @submit.prevent>
            <el-divider content-position="left">基础信息</el-divider>
            <el-form-item label="父菜单" prop="parentId">
              <el-tree-select
                v-model="menuEditor.data.parentId"
                :data="parentMenuOptions"
                :props="{ label: 'name', value: 'id', children: 'children' }"
                check-strictly
                clearable
                placeholder="选择父菜单（不选则为顶级菜单）"
              />
            </el-form-item>
            <el-form-item label="菜单名称" prop="name" :rules="[{ required: true, message: '菜单名称必填' }]">
              <el-input v-model.trim="menuEditor.data.name" clearable maxlength="50" placeholder="菜单名称" />
            </el-form-item>
            <el-form-item label="类型" prop="type" :rules="[{ required: true, message: '菜单类型必填' }]">
              <el-select v-model="menuEditor.data.type" placeholder="选择菜单类型">
                <el-option value="MENU" label="菜单" />
                <el-option value="BUTTON" label="按钮" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="menuEditor.data.status" placeholder="选择状态">
                <el-option value="ACTIVE" label="启用" />
                <el-option value="DISABLED" label="禁用" />
              </el-select>
            </el-form-item>

            <el-divider content-position="left">路由配置</el-divider>
            <el-form-item label="路径" prop="path">
              <el-input v-model.trim="menuEditor.data.path" clearable maxlength="200" placeholder="路由路径，如 /system/menu" class="w-full" />
            </el-form-item>
            <el-form-item label="组件" prop="component">
              <el-input v-model.trim="menuEditor.data.component" clearable maxlength="200" placeholder="组件路径，如 system/MenuMgr" class="w-full" />
            </el-form-item>
            <el-form-item label="权限标识" prop="perms">
              <el-input v-model.trim="menuEditor.data.perms" clearable maxlength="100" placeholder="格式：模块:页面:操作，如 system:menu:list" class="w-full" />
            </el-form-item>

            <el-divider content-position="left">其他</el-divider>
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number v-model="menuEditor.data.sortOrder" :min="0" :max="9999" placeholder="排序号" />
              <span class="text-xs text-gray-400 ml-2">当前同级最大：{{ maxSortOrderInSameLevel }}</span>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model.trim="menuEditor.data.remark" :rows="2" clearable placeholder="备注" type="textarea" />
            </el-form-item>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef, computed } from 'vue';
import { Check, Delete, Edit, Plus } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import menuApi from '@/application/api/menuApi.ts';
import type { MenuDto } from '@/application/model/dto/MenuDto.ts';
import Notifier from '@/framework/util/Notifier.ts';

const menuFormRef = useTemplateRef<FormInstance>('menuFormRef');
const menuGrid = useDataGrid<MenuDto>();
const menuEditor = useDataEditor<MenuDto>();

const parentMenuOptions = computed(() => {
  return menuGrid.rows;
});

const maxSortOrderInSameLevel = computed(() => {
  const parentId = menuEditor.data?.parentId;
  const siblings = findSiblings(menuGrid.rows, parentId);
  const maxOrder = siblings.reduce((max, m) => Math.max(max, m.sortOrder ?? 0), 0);
  return maxOrder;
});

function findSiblings(menus: MenuDto[], parentId?: number): MenuDto[] {
  if (!parentId) {
    return menus.filter(m => !m.parentId);
  }
  for (const menu of menus) {
    if (menu.id === parentId) {
      return menu.children ?? [];
    }
    if (menu.children?.length) {
      const found = findSiblings(menu.children, parentId);
      if (found.length) return found;
    }
  }
  return [];
}

function countChildren(menu: MenuDto): number {
  if (!menu.children?.length) return 0;
  return menu.children.length + menu.children.reduce((sum, child) => sum + countChildren(child), 0);
}

const queryMenu = async () => {
  try {
    menuGrid.startLoading();
    const result = await menuApi.tree();
    menuGrid.updateRows(result);
  } finally {
    menuGrid.finishLoading();
  }
};

const handleCreate = () => {
  menuEditor.edit({
    parentId: undefined,
    name: '',
    path: '',
    component: '',
    sortOrder: maxSortOrderInSameLevel.value + 10,
    type: 'MENU',
    status: 'ACTIVE',
    perms: '',
    remark: ''
  });
};

const handleCreateChild = (parent: MenuDto) => {
  menuEditor.edit({
    parentId: parent.id,
    name: '',
    path: '',
    component: '',
    sortOrder: (parent.sortOrder ?? 0) + 10,
    type: 'MENU',
    status: 'ACTIVE',
    perms: '',
    remark: ''
  });
};

const handleEdit = async (row: MenuDto) => {
  try {
    const detail = await menuApi.getById(row.id!);
    if (!detail) {
      menuEditor.addError(new Error('菜单不存在'));
      return;
    }
    menuEditor.edit(detail);
  } catch (e) {
    menuEditor.addError(e as Error);
  }
};

const saveMenu = async () => {
  await menuFormRef.value?.validate();
  try {
    menuEditor.startWriting();
    const resp = await menuApi.save(menuEditor.data);
    menuEditor.merge(resp);
    menuEditor.addSuccess('已保存');
    await queryMenu();
  } catch (e) {
    menuEditor.addError(e as Error);
  } finally {
    menuEditor.finishWriting();
  }
};

const handleDelete = async (menu: MenuDto) => {
  if (!menu.id) return;
  const childCount = countChildren(menu);
  const message = childCount > 0 
    ? `确定要删除该菜单吗？将同时删除 ${childCount} 个子菜单。` 
    : '确定要删除该菜单吗？';
  await Notifier.messageConfirm(message);
  try {
    menuEditor.startWriting();
    await menuApi.delete(menu.id);
    menuEditor.addWarning('菜单已删除');
    menuEditor.close();
    await queryMenu();
  } catch (e) {
    menuEditor.addError(e as Error);
  } finally {
    menuEditor.finishWriting();
  }
};

onMounted(queryMenu);
</script>