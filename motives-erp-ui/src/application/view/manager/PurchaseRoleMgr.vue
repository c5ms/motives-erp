<template>
  <app-page>
    <app-grid-view :grid="purchaseRoleGrid" pagination query-form-label-width="5em" show-query-form use-auto-height @query="queryPurchaseRole">
      <template #form>
        <app-grid-param label="角色编码">
          <el-input v-model="purchaseRoleGridParams.query.code" clearable placeholder="精确匹配">
            <template #prepend>等于</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="角色名称">
          <el-input v-model="purchaseRoleGridParams.query.name" clearable placeholder="包含">
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryPurchaseRole()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryPurchaseRole(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="purchaseRoleGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="right" width="70"/>
          <el-table-column label="角色编码" prop="code" width="120"/>
          <el-table-column label="角色名称" prop="name" width="150" :formatter="appGridFormatter.link(handleEdit)"/>
          <el-table-column label="描述" prop="description" min-width="200"/>
          <el-table-column label="状态" prop="status" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.status === 'DRAFT'" type="info">草稿</app-tag>
              <app-tag v-else-if="row.status === 'ENABLED'" type="success">启用</app-tag>
              <app-tag v-else type="warning">禁用</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" fixed="right" width="120">
            <template #default="{ row }">
              <el-button-group>
                <el-button v-if="row.status === 'DRAFT' || row.status === 'DISABLED'" :icon="CircleCheck" @click="handleEnable(row)"/>
                <el-button v-if="row.status === 'ENABLED'" :icon="CircleClose" @click="handleDisable(row)"/>
                <el-button :icon="Delete" @click="deletePurchaseRole(row)"/>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="purchaseRoleEditor" height="400px" title="采购角色" width="600px">
      <app-editor-view :editor="purchaseRoleEditor" show-logs @save="savePurchaseRole">
        <template #buttons>
          <el-button-group>
            <el-button :icon="Check" :loading="purchaseRoleEditor.isLoading" @click="savePurchaseRole">保存</el-button>
            <el-button v-if="purchaseRoleEditor.data?.status === 'DRAFT' || purchaseRoleEditor.data?.status === 'DISABLED'" :icon="CircleCheck" :loading="purchaseRoleEditor.isLoading" @click="handleEnable(purchaseRoleEditor.data)">启用</el-button>
            <el-button v-if="purchaseRoleEditor.data?.status === 'ENABLED'" :icon="CircleClose" :loading="purchaseRoleEditor.isLoading" @click="handleDisable(purchaseRoleEditor.data)">禁用</el-button>
            <el-button :disabled="!purchaseRoleEditor.data?.id" :icon="Delete" :loading="purchaseRoleEditor.isLoading" @click="deletePurchaseRole(purchaseRoleEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="p-4 space-y-4">
            <el-form ref="purchaseRoleFormRef" :model="purchaseRoleEditor.data" label-width="6em" @submit.prevent>
              <el-form-item label="角色编码" prop="code" :rules="[{ required: true, message: '角色编码必填' }]">
                <el-input v-model.trim="purchaseRoleEditor.data.code" clearable maxlength="50" placeholder="角色编码（唯一标识）"/>
              </el-form-item>
              <el-form-item label="角色名称" prop="name" :rules="[{ required: true, message: '角色名称必填' }]">
                <el-input v-model.trim="purchaseRoleEditor.data.name" clearable maxlength="100" placeholder="角色显示名称"/>
              </el-form-item>
              <el-form-item label="描述" prop="description">
                <el-input v-model.trim="purchaseRoleEditor.data.description" clearable maxlength="500" placeholder="角色描述" type="textarea" :rows="3"/>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>

    <el-dialog v-model="replacementDialogVisible" title="选择替代采购角色" width="500px">
      <div class="space-y-4">
        <div class="text-orange-600">
          该采购角色已分配给 {{ materialCount }} 个物料，禁用前需要选择一个替代采购角色来接管这些物料。
        </div>
        <div v-if="availableReplacementRoles.length === 0" class="text-red-600">
          没有可用的替代采购角色。请先启用其他采购角色，或将物料分配给其他角色后再禁用此角色。
        </div>
        <el-form v-else label-width="100px">
          <el-form-item label="替代采购角色" required>
            <el-select v-model="replacementRoleId" class="w-full" placeholder="请选择替代采购角色">
              <el-option v-for="role in availableReplacementRoles" :key="role.id" :label="role.name" :value="role.id!"/>
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="replacementDialogVisible = false">取消</el-button>
        <el-button :disabled="!replacementRoleId || availableReplacementRoles.length === 0" :loading="replacementLoading" type="primary" @click="confirmDisableWithReplacement">确认禁用</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, onMounted, ref, useTemplateRef} from "vue";
import {Check, CircleCheck, CircleClose, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppTag from "@/framework/component/AppTag.vue";
import Notifier from "@/framework/util/Notifier.ts";
import purchaseRoleApi from "@/application/api/purchaseRoleApi.ts";
import type {PurchaseRoleDto} from "@/application/model/dto/PurchaseRoleDto.ts";
import type {PurchaseRoleQuery} from "@/application/model/query/PurchaseRoleQuery.ts";

const purchaseRoleFormRef = useTemplateRef<FormInstance>("purchaseRoleFormRef");
const purchaseRoleEditor = useDataEditor<PurchaseRoleDto>();
const purchaseRoleGrid = useDataGrid<PurchaseRoleDto>();
const purchaseRoleGridParams = useDataGridParams<PurchaseRoleQuery>({});
const replacementDialogVisible = ref(false);
const replacementRoleId = ref<number | null>(null);
const materialCount = ref(0);
const currentDisablingRole = ref<PurchaseRoleDto | null>(null);
const replacementLoading = ref(false);
const allPurchaseRoles = ref<PurchaseRoleDto[]>([]);

const availableReplacementRoles = computed(() => {
  if (!currentDisablingRole.value) return [];
  return allPurchaseRoles.value.filter(r => 
    r.id !== currentDisablingRole.value?.id && r.status === 'ENABLED'
  );
});

const loadAllPurchaseRoles = async () => {
  try {
    allPurchaseRoles.value = await purchaseRoleApi.list();
  } catch (e) {
    console.error('加载采购角色列表失败', e);
  }
};

const queryPurchaseRole = async (reset = false) => {
  try {
    if (reset) purchaseRoleGridParams.reset();
    purchaseRoleGrid.startLoading();
    const result = await purchaseRoleApi.query(purchaseRoleGridParams.query, purchaseRoleGrid.pagination);
    purchaseRoleGrid.updatePage(result);
  } finally {
    purchaseRoleGrid.finishLoading();
  }
};

const handleCreate = () => {
  purchaseRoleEditor.edit({code: "", name: "", description: "", status: "DRAFT"});
};

const handleEdit = async (row: PurchaseRoleDto) => {
  try {
    const detail = await purchaseRoleApi.getById(row.id!);
    if (!detail) {
      purchaseRoleEditor.addError(new Error("采购角色不存在"));
      return;
    }
    purchaseRoleEditor.edit(detail);
  } catch (e) {
    purchaseRoleEditor.addError(e as Error);
  }
};

const savePurchaseRole = async () => {
  await purchaseRoleFormRef.value?.validate();
  try {
    purchaseRoleEditor.startWriting();
    const resp = await purchaseRoleApi.save(purchaseRoleEditor.data);
    purchaseRoleEditor.merge(resp);
    purchaseRoleEditor.addSuccess("已保存");
    await queryPurchaseRole();
  } catch (e) {
    purchaseRoleEditor.addError(e as Error);
  } finally {
    purchaseRoleEditor.finishWriting();
  }
};

const handleEnable = async (row: PurchaseRoleDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确定要启用该采购角色吗？");
  try {
    purchaseRoleEditor.startWriting();
    const resp = await purchaseRoleApi.enable(row.id);
    purchaseRoleEditor.merge(resp);
    purchaseRoleEditor.addSuccess("已启用");
    Notifier.messageSuccess("已启用");
    await queryPurchaseRole();
  } catch (e) {
    purchaseRoleEditor.addError(e as Error);
  } finally {
    purchaseRoleEditor.finishWriting();
  }
};

const handleDisable = async (row: PurchaseRoleDto) => {
  if (!row?.id) return;
  
  try {
    const count = await purchaseRoleApi.countMaterials(row.id);
    if (count > 0) {
      materialCount.value = count;
      currentDisablingRole.value = row;
      replacementRoleId.value = null;
      replacementDialogVisible.value = true;
      return;
    }
  } catch (e) {
    console.error('查询物料数量失败', e);
  }
  
  await Notifier.messageConfirm("确定要禁用该采购角色吗？");
  try {
    purchaseRoleEditor.startWriting();
    const resp = await purchaseRoleApi.disable(row.id);
    purchaseRoleEditor.merge(resp);
    purchaseRoleEditor.addSuccess("已禁用");
    Notifier.messageSuccess("已禁用");
    await queryPurchaseRole();
  } catch (e) {
    purchaseRoleEditor.addError(e as Error);
  } finally {
    purchaseRoleEditor.finishWriting();
  }
};

const confirmDisableWithReplacement = async () => {
  if (!currentDisablingRole.value?.id || !replacementRoleId.value) return;
  
  try {
    replacementLoading.value = true;
    const resp = await purchaseRoleApi.disableWithReplacement(currentDisablingRole.value.id, replacementRoleId.value);
    replacementDialogVisible.value = false;
    purchaseRoleEditor.merge(resp);
    purchaseRoleEditor.addSuccess("已禁用并完成物料移交");
    Notifier.messageSuccess("已禁用并完成物料移交");
    await queryPurchaseRole();
  } catch (e) {
    purchaseRoleEditor.addError(e as Error);
  } finally {
    replacementLoading.value = false;
  }
};

const deletePurchaseRole = async (row: PurchaseRoleDto) => {
  await Notifier.messageConfirm("确定要删除该采购角色吗？");
  try {
    purchaseRoleEditor.startWriting();
    await purchaseRoleApi.delete(row.id!);
    await queryPurchaseRole();
    purchaseRoleEditor.addWarning("采购角色已删除");
    purchaseRoleEditor.close();
  } catch (e) {
    purchaseRoleEditor.addError(e as Error);
  } finally {
    purchaseRoleEditor.finishWriting();
  }
};

onMounted(() => {
  queryPurchaseRole();
  loadAllPurchaseRoles();
});
</script>
