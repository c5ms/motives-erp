<template>
  <app-panel title="物料出货明细">
    <template #buttons>
      <el-button :disabled="!canAdd" :icon="Plus" type="primary" size="small" @click="handleOpenContractDialog">添加物料</el-button>
      <el-button :disabled="!canAdd" :icon="Plus" type="primary" size="small" @click="handleOpenImportDialog">添加进口物料</el-button>
    </template>

    <el-alert v-if="hasExportOrder" type="warning" :closable="false" class="mb-2">
      已存在出口单，禁止添加物料出货，请联系关务退单
    </el-alert>

    <div class="mb-2 p-3 bg-blue-50 rounded text-sm">
      <span class="text-gray-600">已添加</span>
      <span class="text-blue-600 font-medium mx-1">{{ materials.length }}</span>
      <span class="text-gray-600">条物料出货</span>
      <span class="mx-2 text-gray-300">|</span>
      <span class="text-gray-600">合计出货数量</span>
      <span class="text-blue-600 font-medium mx-1">{{ formatNumber(totalExportQuantity) }}</span>
      <span class="mx-2 text-gray-300">|</span>
      <span class="text-gray-600">合计毛重</span>
      <span class="text-blue-600 font-medium mx-1">{{ formatNumber(totalGrossWeight) }} KG</span>
    </div>

    <el-table :data="materials" :row-class-name="getRowClassName" border  row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="合同编号" width="100">
        <template #default="{ row }">
          <span>{{ row.purchaseOrder?.no || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="来源" width="80" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.MaterialExportType" :value="row.exportType" />
        </template>
      </el-table-column>
      <el-table-column label="物料" width="140">
        <template #default="{ row }">
          <span>{{ row.material?.invoiceName || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="供应商品号" width="120">
        <template #default="{ row }">
          <span>{{ row.material?.supplierArticle || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="内部品号" width="100">
        <template #default="{ row }">
          <span>{{ row.material?.internalArticle || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="成分" width="100">
        <template #default="{ row }">
          <span>{{ row.material?.composition || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="纱织" width="80">
        <template #default="{ row }">
          <span>{{ row.material?.construction || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="密度" width="80">
        <template #default="{ row }">
          <span>{{ row.material?.density || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="克重" width="80">
        <template #default="{ row }">
          <span>{{ row.material?.weight || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="规格" width="100">
        <template #default="{ row }">
          <span>{{ row.material?.specification || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="HS编码" width="100">
        <template #default="{ row }">
          <span>{{ row.material?.hsCode || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="供应商" prop="supplier.shortName" width="100">
        <template #default="{ row }">
          <span>{{ row.supplier?.shortName || row.supplier?.name || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="款号" width="80">
        <template #default="{ row }">
          <span>{{ row.style?.bulkStyleNo || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="款名" width="120">
        <template #default="{ row }">
          <span>{{ row.style?.styleName || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="客户订单号" width="150">
        <template #default="{ row }">
          <span>{{ row.bulkOrder?.po && row.bulkOrder?.poItem ? `${row.bulkOrder.po}-${row.bulkOrder.poItem}` : row.bulkOrder?.po || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单编号" width="100">
        <template #default="{ row }">
          <span>{{ row.bulkOrderNo || row.bulkOrder?.no || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="工厂" width="100">
        <template #default="{ row }">
          <span>{{ row.factoryName || row.receiveFactory?.name || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="出货数量" prop="exportQuantity" width="100" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.exportQuantity" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.exportQuantity) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="毛重(KG)" prop="totalGrossWeight" width="100" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.totalGrossWeight" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.totalGrossWeight) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="净重(KG)" prop="totalNetWeight" width="100" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.totalNetWeight" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.totalNetWeight) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="体积(M³)" prop="totalVolume" width="100" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.totalVolume" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.totalVolume) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="件数" prop="totalPackages" width="80" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.totalPackages" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.totalPackages) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="品牌" prop="brand" width="100">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.brand" size="small" style="width: 100%" />
          <span v-else>{{ row.brand || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="境内货源地" prop="inlandOrigin" width="120">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.inlandOrigin" size="small" style="width: 100%" />
          <span v-else>{{ row.inlandOrigin || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="包装方式" prop="packagingMethod" width="100">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.packagingMethod" size="small" style="width: 100%" />
          <span v-else>{{ row.packagingMethod || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="供应商自报关" prop="isSupplierSelfDeclaration" width="110" align="center">
        <template #default="{ row }">
          <el-checkbox v-if="editingIds.includes(row.id)" v-model="row.isSupplierSelfDeclaration" size="small" />
          <span v-else>{{ row.isSupplierSelfDeclaration ? '是' : '否' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <template v-if="editingIds.includes(row.id)">
            <el-button :loading="row._saving" size="small" text type="primary" @click="handleSave(row)">保存</el-button>
            <el-button size="small" text @click="handleCancelEdit(row)">取消</el-button>
          </template>
          <template v-else>
            <el-button :disabled="row.exportOrderId != null" size="small" text type="primary" @click="handleStartEdit(row)">编辑</el-button>
            <el-button :disabled="row.exportOrderId != null" size="small" text type="danger" @click="handleRemove(row)">移除</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>

  <add-material-shipment-dialog v-model="addDialogVisible" :loading="isAdding" @confirm="handleConfirmAdd" @cancel="handleCloseAddDialog" />
  <add-imported-material-dialog v-model="importDialogVisible" :loading="isAddingImport" @confirm="handleConfirmImportAdd" @cancel="handleCloseImportDialog" />
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, watch } from 'vue';
import { Plus } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AddMaterialShipmentDialog from '@/application/view/support/select/AddMaterialShipmentDialog.vue';
import AddImportedMaterialDialog from '@/application/view/support/select/AddImportedMaterialDialog.vue';
import utils from '@/framework/util/Utils';
import notifier from '@/framework/util/Notifier';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { useLoading } from '@/framework/util/UseLoading';
import shipmentOrderApi from '@/application/api/shipmentOrderApi';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto';
import type { AddMaterialFromContractCommand, MaterialItem } from '@/application/model/command/AddMaterialFromContractCommand';
import type { AddMaterialFromImportCommand, ImportItem } from '@/application/model/command/AddMaterialFromImportCommand';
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
const isAddingImport = ref(false);

const materials = ref<MaterialShipmentDto[]>([]);
const addDialogVisible = ref(false);
const importDialogVisible = ref(false);
const editingIds = ref<number[]>([]);
const originalData = ref<Map<number, MaterialShipmentDto>>(new Map());

const canAdd = computed(() => {
  if (props.order?.exportOrderVo?.id != null) {
    return false;
  }
  return props.order?.$action?.edit;
});

const hasExportOrder = computed(() => {
  return props.order?.exportOrderVo?.id != null;
});

const totalExportQuantity = computed(() => {
  return materials.value.reduce((sum, m) => sum + (m.exportQuantity || 0), 0);
});

const totalGrossWeight = computed(() => {
  return materials.value.reduce((sum, m) => sum + (m.totalGrossWeight || 0), 0);
});

const formatNumber = (val?: number | null) => (val != null ? utils.formatter.number(val, { digits: 2 }) : '-');

const getRowClassName = ({ row }: { row: MaterialShipmentDto }) => {
  if (row.exportOrderId != null) {
    return 'row-exported';
  }
  return '';
};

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
  addDialogVisible.value = true;
};

const handleCloseAddDialog = () => {
  addDialogVisible.value = false;
};

const handleOpenImportDialog = () => {
  importDialogVisible.value = true;
};

const handleCloseImportDialog = () => {
  importDialogVisible.value = false;
};

const handleConfirmImportAdd = async (items: ImportItem[]) => {
  const command: AddMaterialFromImportCommand = {
    shipmentOrderId: props.orderId,
    items,
  };

  try {
    isAddingImport.value = true;
    await shipmentOrderApi.addMaterialsFromImport(command);
    await load();
    importDialogVisible.value = false;
    notifier.messageSuccess('添加成功');
  } catch (error) {
    notifier.messageError('添加失败: ' + (error as Error).message);
  } finally {
    isAddingImport.value = false;
  }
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
    addDialogVisible.value = false;
    notifier.messageSuccess('添加成功');
  } catch (error) {
    notifier.messageError('添加失败: ' + (error as Error).message);
  } finally {
    isAdding.value = false;
  }
};

const handleStartEdit = (material: MaterialShipmentDto) => {
  originalData.value.set(material.id!, { ...material });
  editingIds.value = [...editingIds.value, material.id!];
};

const handleCancelEdit = (material: MaterialShipmentDto) => {
  const original = originalData.value.get(material.id!);
  if (original) {
    Object.assign(material, original);
    originalData.value.delete(material.id!);
  }
  editingIds.value = editingIds.value.filter(id => id !== material.id);
};

const handleSave = async (material: MaterialShipmentDto) => {
  const command: UpdateMaterialShipmentCommand = {
    id: material.id,
    exportQuantity: material.exportQuantity,
    brand: material.brand,
    inlandOrigin: material.inlandOrigin,
    totalGrossWeight: material.totalGrossWeight,
    totalNetWeight: material.totalNetWeight,
    totalVolume: material.totalVolume,
    totalPackages: material.totalPackages,
    packagingMethod: material.packagingMethod,
    isSupplierSelfDeclaration: material.isSupplierSelfDeclaration,
  };

  try {
    (material as any)._saving = true;
    await shipmentOrderApi.updateMaterialExports(command);
    originalData.value.delete(material.id!);
    editingIds.value = editingIds.value.filter(id => id !== material.id);
    notifier.messageSuccess('保存成功');
  } catch (error) {
    notifier.messageError('保存失败: ' + (error as Error).message);
  } finally {
    (material as any)._saving = false;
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
