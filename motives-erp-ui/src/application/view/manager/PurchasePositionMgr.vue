<template>
  <app-page>
    <app-grid-view :grid="purchasePositionGrid" pagination query-form-label-width="5em" show-query-form use-auto-height @query="queryPurchasePosition">
      <template #form>
        <app-grid-param label="岗位名称">
          <el-input v-model="purchasePositionGridParams.query.name" clearable placeholder="包含">
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryPurchasePosition()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryPurchasePosition(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="purchasePositionGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="right" width="70"/>
          <el-table-column label="岗位名称" prop="name" width="150" :formatter="appGridFormatter.link(handleEdit)"/>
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
                <el-button :icon="Delete" @click="deletePurchasePosition(row)"/>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="purchasePositionEditor" height="400px" title="采购岗位" width="600px">
      <app-editor-view :editor="purchasePositionEditor" show-logs @save="savePurchasePosition">
        <template #buttons>
          <el-button-group>
            <el-button :icon="Check" :loading="purchasePositionEditor.isLoading" @click="savePurchasePosition">保存</el-button>
            <el-button v-if="purchasePositionEditor.data?.status === 'DRAFT' || purchasePositionEditor.data?.status === 'DISABLED'" :icon="CircleCheck" :loading="purchasePositionEditor.isLoading" @click="handleEnable(purchasePositionEditor.data)">启用</el-button>
            <el-button v-if="purchasePositionEditor.data?.status === 'ENABLED'" :icon="CircleClose" :loading="purchasePositionEditor.isLoading" @click="handleDisable(purchasePositionEditor.data)">禁用</el-button>
            <el-button :disabled="!purchasePositionEditor.data?.id" :icon="Delete" :loading="purchasePositionEditor.isLoading" @click="deletePurchasePosition(purchasePositionEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="p-4 space-y-4">
            <el-form ref="purchasePositionFormRef" :model="purchasePositionEditor.data" label-width="6em" @submit.prevent>
              <el-form-item label="岗位名称" prop="name" :rules="[{ required: true, message: '岗位名称必填' }]">
                <el-input v-model.trim="purchasePositionEditor.data.name" clearable maxlength="100" placeholder="岗位显示名称"/>
              </el-form-item>
              <el-form-item label="描述" prop="description">
                <el-input v-model.trim="purchasePositionEditor.data.description" clearable maxlength="500" placeholder="岗位描述" type="textarea" :rows="3"/>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>

    <el-dialog v-model="replacementDialogVisible" title="选择替代采购岗位" width="500px">
      <div class="space-y-4">
        <div class="text-orange-600">
          该采购岗位已分配给 {{ materialCount }} 个物料，禁用前需要选择一个替代采购岗位来接管这些物料。
        </div>
        <div v-if="availableReplacementPositions.length === 0" class="text-red-600">
          没有可用的替代采购岗位。请先启用其他采购岗位，或将物料分配给其他岗位后再禁用此岗位。
        </div>
        <el-form v-else label-width="100px">
          <el-form-item label="替代岗位" required>
            <el-select v-model="replacementPositionId" class="w-full" placeholder="请选择替代采购岗位">
              <el-option v-for="position in availableReplacementPositions" :key="position.id" :label="position.name" :value="position.id!"/>
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="replacementDialogVisible = false">取消</el-button>
        <el-button :disabled="!replacementPositionId || availableReplacementPositions.length === 0" :loading="replacementLoading" type="primary" @click="confirmDisableWithReplacement">确认禁用</el-button>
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
import purchasePositionApi from "@/application/api/purchasePositionApi.ts";
import type {PurchasePositionDto} from "@/application/model/dto/PurchasePositionDto.ts";
import type {PurchasePositionQuery} from "@/application/model/query/PurchasePositionQuery.ts";

const purchasePositionFormRef = useTemplateRef<FormInstance>("purchasePositionFormRef");
const purchasePositionEditor = useDataEditor<PurchasePositionDto>();
const purchasePositionGrid = useDataGrid<PurchasePositionDto>();
const purchasePositionGridParams = useDataGridParams<PurchasePositionQuery>({});
const replacementDialogVisible = ref(false);
const replacementPositionId = ref<number | null>(null);
const materialCount = ref(0);
const currentDisablingPosition = ref<PurchasePositionDto | null>(null);
const replacementLoading = ref(false);
const allPurchasePositions = ref<PurchasePositionDto[]>([]);

const availableReplacementPositions = computed(() => {
  if (!currentDisablingPosition.value) return [];
  return allPurchasePositions.value.filter(p => 
    p.id !== currentDisablingPosition.value?.id && p.status === 'ENABLED'
  );
});

const loadAllPurchasePositions = async () => {
  try {
    allPurchasePositions.value = await purchasePositionApi.list();
  } catch (e) {
    console.error('加载采购岗位列表失败', e);
  }
};

const queryPurchasePosition = async (reset = false) => {
  try {
    if (reset) purchasePositionGridParams.reset();
    purchasePositionGrid.startLoading();
    const result = await purchasePositionApi.query(purchasePositionGridParams.query, purchasePositionGrid.pagination);
    purchasePositionGrid.updatePage(result);
  } finally {
    purchasePositionGrid.finishLoading();
  }
};

const handleCreate = () => {
  purchasePositionEditor.edit({name: "", description: "", status: "DRAFT"});
};

const handleEdit = async (row: PurchasePositionDto) => {
  try {
    const detail = await purchasePositionApi.getById(row.id!);
    if (!detail) {
      purchasePositionEditor.addError(new Error("采购岗位不存在"));
      return;
    }
    purchasePositionEditor.edit(detail);
  } catch (e) {
    purchasePositionEditor.addError(e as Error);
  }
};

const savePurchasePosition = async () => {
  await purchasePositionFormRef.value?.validate();
  try {
    purchasePositionEditor.startWriting();
    const resp = await purchasePositionApi.save(purchasePositionEditor.data);
    purchasePositionEditor.merge(resp);
    purchasePositionEditor.addSuccess("已保存");
    await queryPurchasePosition();
  } catch (e) {
    purchasePositionEditor.addError(e as Error);
  } finally {
    purchasePositionEditor.finishWriting();
  }
};

const handleEnable = async (row: PurchasePositionDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确定要启用该采购岗位吗？");
  try {
    purchasePositionEditor.startWriting();
    const resp = await purchasePositionApi.enable(row.id);
    purchasePositionEditor.merge(resp);
    purchasePositionEditor.addSuccess("已启用");
    Notifier.messageSuccess("已启用");
    await queryPurchasePosition();
  } catch (e) {
    purchasePositionEditor.addError(e as Error);
  } finally {
    purchasePositionEditor.finishWriting();
  }
};

const handleDisable = async (row: PurchasePositionDto) => {
  if (!row?.id) return;
  
  try {
    const count = await purchasePositionApi.countMaterials(row.id);
    if (count > 0) {
      materialCount.value = count;
      currentDisablingPosition.value = row;
      replacementPositionId.value = null;
      replacementDialogVisible.value = true;
      return;
    }
  } catch (e) {
    console.error('查询物料数量失败', e);
  }
  
  await Notifier.messageConfirm("确定要禁用该采购岗位吗？");
  try {
    purchasePositionEditor.startWriting();
    const resp = await purchasePositionApi.disable(row.id);
    purchasePositionEditor.merge(resp);
    purchasePositionEditor.addSuccess("已禁用");
    Notifier.messageSuccess("已禁用");
    await queryPurchasePosition();
  } catch (e) {
    purchasePositionEditor.addError(e as Error);
  } finally {
    purchasePositionEditor.finishWriting();
  }
};

const confirmDisableWithReplacement = async () => {
  if (!currentDisablingPosition.value?.id || !replacementPositionId.value) return;
  
  try {
    replacementLoading.value = true;
    const resp = await purchasePositionApi.disableWithReplacement(currentDisablingPosition.value.id, replacementPositionId.value);
    replacementDialogVisible.value = false;
    purchasePositionEditor.merge(resp);
    purchasePositionEditor.addSuccess("已禁用并完成物料移交");
    Notifier.messageSuccess("已禁用并完成物料移交");
    await queryPurchasePosition();
  } catch (e) {
    purchasePositionEditor.addError(e as Error);
  } finally {
    replacementLoading.value = false;
  }
};

const deletePurchasePosition = async (row: PurchasePositionDto) => {
  await Notifier.messageConfirm("确定要删除该采购岗位吗？");
  try {
    purchasePositionEditor.startWriting();
    await purchasePositionApi.delete(row.id!);
    await queryPurchasePosition();
    purchasePositionEditor.addWarning("采购岗位已删除");
    purchasePositionEditor.close();
  } catch (e) {
    purchasePositionEditor.addError(e as Error);
  } finally {
    purchasePositionEditor.finishWriting();
  }
};

onMounted(() => {
  queryPurchasePosition();
  loadAllPurchasePositions();
});
</script>