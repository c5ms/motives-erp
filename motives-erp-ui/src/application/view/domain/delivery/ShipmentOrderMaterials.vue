<template>
  <app-panel title="物料出货">
    <template #buttons>
      <el-button :disabled="!canAdd" :icon="Plus" type="primary" size="small" @click="handleOpenContractDialog">添加物料</el-button>
    </template>

    <el-alert v-if="hasExportOrder" type="warning" :closable="false" class="mb-2">
      已存在出口单，禁止添加物料出货，请联系关务退单
    </el-alert>

    <el-table :data="materials" border height="300" row-key="id" show-overflow-tooltip>
      <el-table-column label="批次号" prop="materialBatch.id" width="100" align="center">
        <template #default="{ row }">
          <span>{{ row.materialBatch?.id || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="物料" prop="material.name" width="150">
        <template #default="{ row }">
          <span>{{ row.material?.name || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="供应商" prop="supplier.shortName" width="150">
        <template #default="{ row }">
          <span>{{ row.supplier?.shortName || row.supplier?.name || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="出口数量" prop="exportQuantity" width="100" align="right">
        <template #default="{ row }">
          <span>{{ formatNumber(row.exportQuantity) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="毛重(KG)" prop="totalGrossWeight" width="100" align="right">
        <template #default="{ row }">
          <span>{{ formatNumber(row.totalGrossWeight) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="净重(KG)" prop="totalNetWeight" width="100" align="right">
        <template #default="{ row }">
          <span>{{ formatNumber(row.totalNetWeight) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="体积(M³)" prop="totalVolume" width="100" align="right">
        <template #default="{ row }">
          <span>{{ formatNumber(row.totalVolume) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="件数" prop="totalPackages" width="80" align="right">
        <template #default="{ row }">
          <span>{{ formatNumber(row.totalPackages) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="包装方式" prop="packagingMethod" width="100">
        <template #default="{ row }">
          <span>{{ row.packagingMethod || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <el-button-group>
            <el-button :disabled="row.exportOrderId != null" :icon="Edit" circle size="small" @click="handleEdit(row)" />
            <el-button :disabled="row.exportOrderId != null" :icon="Delete" circle size="small" type="danger" @click="handleRemove(row)" />
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>

    <div class="mt-2 text-sm text-gray-500">
      已添加 {{ materials.length }} 条物料出货
    </div>
  </app-panel>

  <purchase-order-select-dialog v-model="contractDialogVisible" :effective-only="true" @change="handleSelectContract" />

  <purchase-order-entry-select-dialog
    v-model="entryDialogVisible"
    :contract="selectedContract"
    :entries="contractEntries"
    :loading="isAdding"
    @confirm="handleConfirmAdd"
    @cancel="handleCloseEntryDialog"
  />

  <el-dialog v-model="editDialogVisible" append-to-body title="编辑物料出货信息" width="600px">
    <el-form ref="editFormRef" :model="editForm" label-width="8em" class="pr-8">
      <div class="grid grid-cols-2 gap-4">
        <el-form-item label="出口数量" prop="exportQuantity">
          <el-input-number v-model="editForm.exportQuantity" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总毛重" prop="totalGrossWeight">
          <el-input-number v-model="editForm.totalGrossWeight" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总净重" prop="totalNetWeight">
          <el-input-number v-model="editForm.totalNetWeight" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总体积" prop="totalVolume">
          <el-input-number v-model="editForm.totalVolume" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总件数" prop="totalPackages">
          <el-input-number v-model="editForm.totalPackages" :min="0" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="包装方式" prop="packagingMethod">
          <el-input v-model="editForm.packagingMethod" />
        </el-form-item>
      </div>
    </el-form>

    <template #footer>
      <el-button @click="editDialogVisible = false">取消</el-button>
      <el-button :loading="isUpdating" type="primary" @click="handleConfirmEdit">确认</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef, watch } from 'vue';
import { Delete, Edit, Plus } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPanel from '@/framework/component/AppPanel.vue';
import PurchaseOrderSelectDialog from '@/application/view/support/select/PurchaseOrderSelectDialog.vue';
import PurchaseOrderEntrySelectDialog from '@/application/view/support/select/PurchaseOrderEntrySelectDialog.vue';
import utils from '@/framework/util/Utils';
import notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import shipmentOrderApi from '@/application/api/shipmentOrderApi';
import purchaseOrderApi from '@/application/api/purchaseOrderApi';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { PurchaseOrderEntryDto } from '@/application/model/dto/PurchaseOrderEntryDto';
import type { AddMaterialFromContractCommand, MaterialItem } from '@/application/model/command/AddMaterialFromContractCommand';
import type { UpdateMaterialShipmentCommand } from '@/application/model/command/UpdateMaterialShipmentCommand';

const props = defineProps<{
  orderId: number;
  order?: ShipmentOrderDto;
}>();

const emits = defineEmits<{
  (e: 'updated', dto: ShipmentOrderDto): void;
}>();

const loading = useLoading();
const isAdding = ref(false);
const isUpdating = ref(false);

const materials = ref<MaterialShipmentDto[]>([]);
const contractDialogVisible = ref(false);
const entryDialogVisible = ref(false);
const editDialogVisible = ref(false);

const selectedContract = ref<PurchaseOrderDto | null>(null);
const contractEntries = ref<PurchaseOrderEntryDto[]>([]);
const editingMaterial = ref<MaterialShipmentDto | null>(null);

const editFormRef = useTemplateRef<FormInstance>('editFormRef');

const editForm = ref<UpdateMaterialShipmentCommand>({
  id: undefined,
  exportQuantity: undefined,
  totalGrossWeight: undefined,
  totalNetWeight: undefined,
  totalVolume: undefined,
  totalPackages: undefined,
  packagingMethod: undefined,
});

const canAdd = computed(() => {
  if (props.order?.hasExportOrder) {
    return false;
  }
  return props.order?.$action?.edit;
});

const hasExportOrder = computed(() => {
  return props.order?.hasExportOrder === true;
});

const formatNumber = (val?: number | null) => (val != null ? utils.formatter.number(val, { digits: 2 }) : '-');
const formatMoney = (val?: number | null) => (val != null ? utils.formatter.money(val) : '-');

const load = async () => {
  if (!props.orderId) {
    materials.value = [];
    return;
  }
  try {
    loading.startLoading();
    materials.value = await shipmentOrderApi.listMaterials(props.orderId);
  } finally {
    loading.finishLoading();
  }
};

const handleOpenContractDialog = () => {
  contractDialogVisible.value = true;
};

const handleSelectContract = async (contract: PurchaseOrderDto | null) => {
  if (!contract) {
    return;
  }
  selectedContract.value = contract;
  contractDialogVisible.value = false;

  try {
    loading.startLoading();
    contractEntries.value = await purchaseOrderApi.listEntries(contract.id!);
    entryDialogVisible.value = true;
  } finally {
    loading.finishLoading();
  }
};

const handleCloseEntryDialog = () => {
  selectedContract.value = null;
  contractEntries.value = [];
};

const handleConfirmAdd = async (items: MaterialItem[]) => {
  const command: AddMaterialFromContractCommand = {
    shipmentOrderId: props.orderId,
    items,
  };

  try {
    isAdding.value = true;
    await shipmentOrderApi.addMaterialsFromContract(command);
    await load();
    entryDialogVisible.value = false;
    handleCloseEntryDialog();
    notifier.messageSuccess('添加成功');
  } catch (error) {
    notifier.messageError('添加失败: ' + (error as Error).message);
  } finally {
    isAdding.value = false;
  }
};

const handleEdit = (material: MaterialShipmentDto) => {
  editingMaterial.value = material;
  editForm.value = {
    id: material.id,
    exportQuantity: material.exportQuantity,
    totalGrossWeight: material.totalGrossWeight,
    totalNetWeight: material.totalNetWeight,
    totalVolume: material.totalVolume,
    totalPackages: material.totalPackages,
    packagingMethod: material.packagingMethod,
  };
  editDialogVisible.value = true;
};

const handleConfirmEdit = async () => {
  if (!editingMaterial.value) {
    return;
  }

  try {
    isUpdating.value = true;
    await shipmentOrderApi.updateMaterialExports(editForm.value);
    await load();
    editDialogVisible.value = false;
    notifier.messageSuccess('更新成功');
  } catch (error) {
    notifier.messageError('更新失败: ' + (error as Error).message);
  } finally {
    isUpdating.value = false;
  }
};

const handleRemove = async (material: MaterialShipmentDto) => {
  await notifier.messageConfirm('确定移除该物料出货？');
  try {
    await shipmentOrderApi.removeMaterial(material.id!);
    await load();
    notifier.messageSuccess('移除成功');
  } catch (error) {
    notifier.messageError('移除失败: ' + (error as Error).message);
  }
};

watch(() => props.order, () => {
  load();
}, { immediate: true });

onMounted(load);
</script>
