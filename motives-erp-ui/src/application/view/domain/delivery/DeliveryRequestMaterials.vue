<template>
  <app-panel :is-loading="loading.isLoading" title="采购物料出运">
    <template #title>
      <span>采购物料出运</span>
      <span v-if="materialsList.length" class="ml-2 text-gray-500">（{{ materialsList.length }} 条）</span>
    </template>
    <template #buttons>
      <el-button v-if="isEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="handleSave">保存</el-button>
      <el-button v-if="!isEditing && canEdit" :icon="Edit" :loading="loading.isLoading" type="primary" @click="isEditing = true">编辑</el-button>
      <el-button v-if="isEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="handleCancelEdit">取消</el-button>
      <el-button v-if="canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="showScheduleSelector = true">添加物料</el-button>
      <el-button :icon="Refresh" :loading="loading.isLoading" @click="loadMaterials">刷新</el-button>
    </template>
    <el-table :data="materialsList" border empty-text="暂无采购物料出运" row-key="id" show-overflow-tooltip>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="合同" prop="contract.no" min-width="110"/>
      <el-table-column label="价格条款" prop="incoterms" width="100" :formatter="appGridFormatter.dict(BizDictionary.Incoterms)"/>
      <el-table-column label="往来账户" prop="company.name" width="140" show-overflow-tooltip/>
      <el-table-column label="品牌" width="120">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.brand" :is-editing="isEditing && canEdit" type="text"/>
        </template>
      </el-table-column>
      <el-table-column label="境内货源地" width="140" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.inlandOrigin" :is-editing="isEditing && canEdit" type="text"/>
        </template>
      </el-table-column>
      <el-table-column label="物料名称" min-width="120">
        <template #default="{ row }">{{ row.material?.invoiceName ?? row.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="供应商品号" prop="material.supplierArticle" width="110"/>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" label="采购单位" prop="material.purchaseUnit" width="85"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="供应商" prop="supplier.shortName" width="100"/>
      <el-table-column align="center" label="供应商自报关" width="110" v-slot="{row}">
        <el-switch v-model="row.supplierCustoms" :disabled="!(isEditing && canEdit)" inline-prompt active-text="是" inactive-text="否"/>
      </el-table-column>
      <el-table-column label="大货订单" width="100">
        <template #default="{ row }">{{ row.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" width="100">
        <template #default="{ row }">{{ row.customer?.shortName ?? row.customer?.name ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100">
        <template #default="{ row }">{{ row.style?.styleNo ?? row.style?.styleName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加贸手册号" prop="emlHead.emlNo" width="130"/>
      <el-table-column label="手册项号" prop="emlItemNo" width="90"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="送仓编号" prop="warehouseNo" width="120"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="采购数量" prop="purchaseSchedule.purchaseQuantity" width="95"/>
      <el-table-column label="海关编码" width="110">
        <template #default="{ row }">
          <rich-cell-editor
            v-model="row.hsCode"
            :is-editing="isEditing && canEdit"
            type="text"
          />
        </template>
      </el-table-column>
      <el-table-column align="right" label="出运数量" width="110">
        <template #default="{ row }">
          <rich-cell-editor
            v-model="row.shipQuantity"
            :is-editing="isEditing && canEdit"
            :precision="3"
            type="number"
          />
        </template>
      </el-table-column>
      <el-table-column align="right" label="总毛重" width="90">
        <template #default="{ row }">
          <rich-cell-editor
            v-model="row.totalGrossWeight"
            :is-editing="isEditing && canEdit"
            :precision="3"
            type="number"
          />
        </template>
      </el-table-column>
      <el-table-column align="right" label="总净重" width="90">
        <template #default="{ row }">
          <rich-cell-editor
            v-model="row.totalNetWeight"
            :is-editing="isEditing && canEdit"
            :precision="3"
            type="number"
          />
        </template>
      </el-table-column>
      <el-table-column align="right" label="总体积" width="90">
        <template #default="{ row }">
          <rich-cell-editor
            v-model="row.totalVolume"
            :is-editing="isEditing && canEdit"
            :precision="3"
            type="number"
          />
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总金额" prop="totalAmount" width="95"/>
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="100">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showScheduleSelector" :close-on-click-modal="false" title="选择可出运的采购计划" width="1000px">
      <p class="mb-3 text-gray-600">仅展示与当前委托客户一致、<strong>合同已生效</strong>且未加入本委托的采购计划。</p>
      <el-button :icon="Refresh" :loading="availableLoading" class="mb-2" @click="loadAvailableSchedules">刷新</el-button>
      <el-table ref="scheduleTable" :data="availableSchedules" border empty-text="暂无可添加的采购计划" row-key="id" show-overflow-tooltip @row-click="handleScheduleRowClick" @selection-change="(rows: MaterialPurchaseScheduleDto[]) => selectedSchedules = rows">
        <el-table-column align="center" type="selection" width="55"/>
        <el-table-column label="物料" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ materialDisplay(row.material) }}</template>
        </el-table-column>
        <el-table-column label="往来账户" width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.contract?.company?.name ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="供应商" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.supplier?.shortName ?? row.supplier?.name ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="供应商品号" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.material?.supplierArticle ?? '-' }}</template>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" label="采购单位" prop="material.purchaseUnit" width="90" show-overflow-tooltip/>
        <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="采购数量" prop="purchaseQuantity" width="100"/>
        <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="采购金额" prop="purchaseAmount" width="100"/>
        <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" label="交期" prop="deliveryDate" width="110"/>
        <el-table-column label="采购单/合同" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.purchaseOrder?.no ?? row.contract?.no ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="价格条款" width="100" show-overflow-tooltip>
          <template #default="{ row }">
            <app-dict-render v-if="row.contract?.incoterms" :dictionary="BizDictionary.Incoterms" :value="row.contract.incoterms"/>
            <span v-else class="text-gray-400">—</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="showScheduleSelector = false">取消</el-button>
          <el-button :disabled="selectedSchedules.length === 0" type="primary" @click="confirmAddMaterials">确定添加 ({{ selectedSchedules.length }})</el-button>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, useTemplateRef, watch} from "vue";
import {Back, Check, Delete, Edit, Plus, Refresh} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import deliveryRequestApi from "@/application/api/deliveryRequestApi.ts";
import type {DeliveryRequestDto} from "@/application/model/dto/DeliveryRequestDto"
import type {MaterialPurchaseShipmentDto} from "@/application/model/dto/MaterialPurchaseShipmentDto"
import type {MaterialPurchaseScheduleDto} from "@/application/model/dto/MaterialPurchaseScheduleDto"
import {SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {get} from "@vueuse/core";
import type {TableInstance} from "element-plus";

const props = defineProps<{
  requestId: number;
  canEdit: boolean;
}>();

const emit = defineEmits<{ (e: "updated", dto: DeliveryRequestDto): void }>();

const loading = useLoading();
const materialsList = ref<MaterialPurchaseShipmentDto[]>([]);
const isEditing = ref(false);
const showScheduleSelector = ref(false);
const availableSchedules = ref<MaterialPurchaseScheduleDto[]>([]);
const availableLoading = ref(false);
const selectedSchedules = ref<MaterialPurchaseScheduleDto[]>([]);
const scheduleTable = useTemplateRef<TableInstance>('scheduleTable');

/** 物料列展示：优先 code，其次 invoiceName/internalArticle/supplierArticle，空字符串也视为无值 */
function materialDisplay(material: MaterialPurchaseScheduleDto['material']) {
  if (!material) return '-';
  const s = material.code || material.invoiceName || material.internalArticle || material.supplierArticle;
  return (s && String(s).trim()) || '-';
}

async function loadMaterials() {
  if (!props.requestId) return;
  try {
    loading.startLoading();
    materialsList.value = await deliveryRequestApi.listMaterials(props.requestId);
  } finally {
    loading.finishLoading();
  }
}

async function loadAvailableSchedules() {
  if (!props.requestId) return;
  try {
    availableLoading.value = true;
    availableSchedules.value = await deliveryRequestApi.listAvailableMaterialSchedules(props.requestId);
  } finally {
    availableLoading.value = false;
  }
}

async function handleSave() {
  if (!props.requestId || !materialsList.value.length) return;
  try {
    loading.startLoading();
    const saved = await deliveryRequestApi.updateMaterialShipment(props.requestId, materialsList.value);
    await loadMaterials();
    isEditing.value = false;
    notifier.messageSuccess("已保存出运数量");
    emit("updated", saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? "保存失败");
  } finally {
    loading.finishLoading();
  }
}

async function handleCancelEdit() {
  try {
    await notifier.messageConfirm("确认放弃未保存的修改？");
    await loadMaterials();
    isEditing.value = false;
  } catch {
    /* 用户取消 */
  }
}

async function handleRemove(row: MaterialPurchaseShipmentDto) {
  const id = row.id;
  if (id == null || !props.requestId) return;
  try {
    await notifier.messageConfirm("确认从本委托移除该物料出运？");
    loading.startLoading();
    const saved = await deliveryRequestApi.removeMaterial(props.requestId, id);
    notifier.messageSuccess("已移除");
    await loadMaterials();
    emit("updated", saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? "移除失败");
  } finally {
    loading.finishLoading();
  }
}

async function confirmAddMaterials() {
  const ids = selectedSchedules.value.filter((s) => s.id != null).map((s) => s.id!);
  if (!ids.length || !props.requestId) return;
  try {
    loading.startLoading();
    const saved = await deliveryRequestApi.addMaterials(props.requestId, ids);
    showScheduleSelector.value = false;
    selectedSchedules.value = [];
    notifier.messageSuccess("已添加");
    await loadMaterials();
    emit("updated", saved);
  } catch (e) {
  } finally {
    loading.finishLoading();
  }
}

const handleScheduleRowClick = (row: MaterialPurchaseScheduleDto) => {
  get(scheduleTable)?.toggleRowSelection(row);
};

watch(() => props.requestId, (id) => {
  if (id) loadMaterials();
}, {immediate: true});

watch(showScheduleSelector, (visible) => {
  if (visible) loadAvailableSchedules();
});
</script>
