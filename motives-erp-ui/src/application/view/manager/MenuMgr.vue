<template>
  <app-page class="menu-mgr">
    <div class="flex h-full space-x-2">
      <app-panel :icon="Menu" class="w-80 menu-panel" title="菜单管理">
        <template #buttons>
          <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
          <el-button :icon="Refresh" @click="loadMenuTree">刷新</el-button>
        </template>
        <div class="menu-tree-container">
          <el-tree
            ref="menuTreeRef"
            :data="menuTree"
            :default-expanded-keys="defaultExpandedKeys"
            :expand-on-click-node="false"
            highlight-current
            node-key="id"
            @current-change="handleSelectMenu"
          >
            <template #default="{ node, data }">
              <div class="flex items-center justify-between w-full pr-2">
                <span class="menu-name" @click.stop="handleEdit(data)">{{ node.label }}</span>
                <el-button :icon="Delete" link type="danger" @click.stop="handleDelete(data)" />
              </div>
            </template>
          </el-tree>
        </div>
      </app-panel>

      <div class="grow">
        <el-empty v-if="!selectedMenu" description="请选择菜单以查看详情" />
        <app-panel v-else title="菜单详情" :icon="Document">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="ID" label-width="8em">{{ selectedMenu.id }}</el-descriptions-item>
            <el-descriptions-item label="菜单名称" label-width="8em">{{ selectedMenu.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="父菜单ID" label-width="8em">{{ selectedMenu.parentId ?? '无' }}</el-descriptions-item>
            <el-descriptions-item label="路径" label-width="8em">{{ selectedMenu.path || '-' }}</el-descriptions-item>
            <el-descriptions-item label="组件" label-width="8em">{{ selectedMenu.component || '-' }}</el-descriptions-item>
            <el-descriptions-item label="排序" label-width="8em">{{ selectedMenu.sortOrder ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="类型" label-width="8em">
              <app-tag v-if="selectedMenu.type === 'DIR'" type="primary">目录</app-tag>
              <app-tag v-else-if="selectedMenu.type === 'MENU'" type="success">菜单</app-tag>
              <app-tag v-else-if="selectedMenu.type === 'BUTTON'" type="warning">按钮</app-tag>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="状态" label-width="8em">
              <app-tag v-if="selectedMenu.status === 'ENABLED'" type="success">启用</app-tag>
              <app-tag v-else-if="selectedMenu.status === 'DISABLED'" type="info">禁用</app-tag>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="权限标识" label-width="8em" :span="2">{{ selectedMenu.perms || '-' }}</el-descriptions-item>
            <el-descriptions-item label="备注" label-width="8em" :span="2">{{ selectedMenu.remark || '-' }}</el-descriptions-item>
          </el-descriptions>
        </app-panel>
      </div>
    </div>

    <app-editor-window :editor="menuEditor" height="500px" title="菜单编辑" width="600px">
      <app-editor-view :editor="menuEditor" show-logs @save="saveMenu">
        <template #buttons>
          <el-button :icon="Check" :loading="menuEditor.isLoading" @click="saveMenu">保存</el-button>
          <el-button :disabled="!menuEditor.data?.id" :icon="Delete" :loading="menuEditor.isLoading" @click="handleDelete(menuEditor.data)">删除</el-button>
        </template>
        <template #default>
          <div class="p-4 space-y-4">
            <el-form ref="menuFormRef" :model="menuEditor.data" label-width="8em" @submit.prevent>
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
              <el-form-item label="路径" prop="path">
                <el-input v-model.trim="menuEditor.data.path" clearable maxlength="200" placeholder="路由路径" />
              </el-form-item>
              <el-form-item label="组件" prop="component">
                <el-input v-model.trim="menuEditor.data.component" clearable maxlength="200" placeholder="组件路径" />
              </el-form-item>
              <el-form-item label="排序" prop="sortOrder">
                <el-input-number v-model="menuEditor.data.sortOrder" :min="0" :max="9999" placeholder="排序号" />
              </el-form-item>
              <el-form-item label="类型" prop="type" :rules="[{ required: true, message: '菜单类型必填' }]">
                <el-select v-model="menuEditor.data.type" placeholder="选择菜单类型">
                  <el-option value="DIR" label="目录" />
                  <el-option value="MENU" label="菜单" />
                  <el-option value="BUTTON" label="按钮" />
                </el-select>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-select v-model="menuEditor.data.status" placeholder="选择状态">
                  <el-option value="ENABLED" label="启用" />
                  <el-option value="DISABLED" label="禁用" />
                </el-select>
              </el-form-item>
              <el-form-item label="权限标识" prop="perms">
                <el-input v-model.trim="menuEditor.data.perms" clearable maxlength="100" placeholder="权限标识" />
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input v-model.trim="menuEditor.data.remark" :rows="2" clearable placeholder="备注" type="textarea" />
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef, computed } from 'vue';
import { Check, Delete, Document, Menu, Plus, Refresh } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import menuApi from '@/application/api/menuApi.ts';
import type { MenuDto } from '@/application/model/dto/MenuDto.ts';
import Notifier from '@/framework/util/Notifier.ts';

declare interface MenuTreeNode {
  id: number;
  label: string;
  parentId?: number;
  name?: string;
  path?: string;
  component?: string;
  sortOrder?: number;
  type?: string;
  perms?: string;
  status?: string;
  remark?: string;
  children?: MenuTreeNode[];
}

const menuFormRef = useTemplateRef<FormInstance>('menuFormRef');
const menuTreeRef = useTemplateRef<any>('menuTreeRef');
const menuEditor = useDataEditor<MenuDto>();
const menuTree = ref<MenuTreeNode[]>([]);
const defaultExpandedKeys = ref<number[]>([]);
const selectedMenu = ref<MenuDto | null>(null);

const parentMenuOptions = computed(() => {
  const buildOptions = (nodes: MenuTreeNode[]): MenuTreeNode[] => {
    return nodes.map(node => ({
      ...node,
      children: node.children && node.children.length > 0 ? buildOptions(node.children) : undefined
    }));
  };
  return buildOptions(menuTree.value);
});

const convertToTreeNode = (menu: MenuDto): MenuTreeNode => {
  const node: MenuTreeNode = {
    id: menu.id!,
    label: menu.name || '',
    parentId: menu.parentId,
    name: menu.name,
    path: menu.path,
    component: menu.component,
    sortOrder: menu.sortOrder,
    type: menu.type,
    perms: menu.perms,
    status: menu.status,
    remark: menu.remark,
    children: menu.children && menu.children.length > 0
      ? menu.children.map(child => convertToTreeNode(child))
      : undefined
  };
  return node;
};

const collectAllIds = (nodes: MenuTreeNode[]): number[] => {
  const ids: number[] = [];
  for (const node of nodes) {
    ids.push(node.id);
    if (node.children) {
      ids.push(...collectAllIds(node.children));
    }
  }
  return ids;
};

const loadMenuTree = async () => {
  try {
    const menus = await menuApi.list();
    menuTree.value = menus.map(menu => convertToTreeNode(menu));
    defaultExpandedKeys.value = collectAllIds(menuTree.value);
  } catch (e) {
    console.error('加载菜单树失败', e);
    Notifier.messageError('加载菜单树失败');
  }
};

const handleSelectMenu = (node: MenuTreeNode) => {
  selectedMenu.value = {
    id: node.id,
    parentId: node.parentId,
    name: node.name,
    path: node.path,
    component: node.component,
    sortOrder: node.sortOrder,
    type: node.type,
    perms: node.perms,
    status: node.status,
    remark: node.remark
  };
};

const handleCreate = () => {
  menuEditor.edit({
    parentId: selectedMenu.value?.id,
    name: '',
    path: '',
    component: '',
    sortOrder: 0,
    type: 'MENU',
    status: 'ENABLED',
    perms: '',
    remark: ''
  });
};

const handleEdit = async (node: MenuTreeNode) => {
  try {
    const detail = await menuApi.getById(node.id);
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
    await loadMenuTree();
    if (resp.id) {
      defaultExpandedKeys.value = [...defaultExpandedKeys.value, resp.id];
    }
  } catch (e) {
    menuEditor.addError(e as Error);
  } finally {
    menuEditor.finishWriting();
  }
};

const handleDelete = async (menu: MenuDto) => {
  if (!menu.id) return;
  await Notifier.messageConfirm('确定要删除该菜单吗？子菜单也会一并删除。');
  try {
    menuEditor.startWriting();
    await menuApi.delete(menu.id);
    menuEditor.addWarning('菜单已删除');
    menuEditor.close();
    selectedMenu.value = null;
    await loadMenuTree();
  } catch (e) {
    menuEditor.addError(e as Error);
  } finally {
    menuEditor.finishWriting();
  }
};
</script>

<style scoped>
.menu-mgr {
  height: 100%;
}

.menu-panel {
  display: flex;
  flex-direction: column;
}

.menu-panel :deep(.app-panel-content) {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.menu-tree-container {
  flex: 1;
  overflow: auto;
}

.menu-name {
  cursor: pointer;
  color: var(--el-color-primary);
}

.menu-name:hover {
  text-decoration: underline;
}
</style>