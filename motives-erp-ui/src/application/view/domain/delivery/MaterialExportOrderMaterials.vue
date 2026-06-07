<template>
  <app-panel title="物料出货明细">
    <template #buttons>
      <el-button :disabled="!canAdd" :icon="Plus" type="primary" size="small" @click="handleOpenContractDialog">添加一般贸易物料</el-button>
      <el-button :disabled="!canAdd" :icon="Plus" type="primary" size="small" @click="handleOpenImportDialog">添加复出口物料</el-button>
    </template>
    <div class="mb-2 p-3 bg-blue-50 rounded text-sm"><span class="text-gray-600">已添加</span><span class="text-blue-600 font-medium mx-1">{{ materials.length }}</span><span class="text-gray-600">条物料出货</span><span class="mx-2 text-gray-300">|</span><span class="text-gray-600">合计出货数量</span><span class="text-blue-600 font-medium mx-1">{{ formatNumber(totalExportQuantity) }}</span><span
      class="mx-2 text-gray-300">|</span><span class="text-gray-600">合计毛重</span><span class="text-blue-600 font-medium mx-1">{{ formatNumber(totalGrossWeight) }} KG</span></div>
    <el-table :data="materials" :row-class-name="getRowClassName" border row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="合同编号" width="100">
        <template #default="{ row }"><span>{{ row.purchaseOrder?.no || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="来源" width="80" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.MaterialExportType" :value="row.exportType" />
        </template>
      </el-table-column>
      <el-table-column label="物料" width="140">
        <template #default="{ row }"><span>{{ row.material?.invoiceName || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="供应商品号" width="120">
        <template #default="{ row }"><span>{{ row.material?.supplierArticle || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="内部品号" width="100">
        <template #default="{ row }"><span>{{ row.material?.internalArticle || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="成分" width="100">
        <template #default="{ row }"><span>{{ row.material?.composition || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="纱织" width="80">
        <template #default="{ row }"><span>{{ row.material?.construction || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="密度" width="80">
        <template #default="{ row }"><span>{{ row.material?.density || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="克重" width="80">
        <template #default="{ row }"><span>{{ row.material?.weight || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="规格" width="100">
        <template #default="{ row }"><span>{{ row.material?.specification || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="HS编码" width="100">
        <template #default="{ row }"><span>{{ row.material?.hsCode || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="供应商" width="100">
        <template #default="{ row }"><span>{{ row.supplier?.shortName || row.supplier?.name || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="款号" width="80">
        <template #default="{ row }"><span>{{ row.style?.bulkStyleNo || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="款名" width="120">
        <template #default="{ row }"><span>{{ row.style?.styleName || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="客户订单号" width="150">
        <template #default="{ row }"><span>{{ row.bulkOrder?.po && row.bulkOrder?.poItem ? `${row.bulkOrder.po}-${row.bulkOrder.poItem}` : row.bulkOrder?.po || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="订单编号" width="100">
        <template #default="{ row }"><span>{{ row.bulkOrderNo || row.bulkOrder?.no || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="工厂" width="100">
        <template #default="{ row }"><span>{{ row.factoryName || row.receiveFactory?.name || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="出货数量" width="100" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.exportQuantity" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.exportQuantity) }}</span></template>
      </el-table-column>
      <el-table-column label="毛重(KG)" width="100" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.totalGrossWeight" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.totalGrossWeight) }}</span></template>
      </el-table-column>
      <el-table-column label="净重(KG)" width="100" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.totalNetWeight" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.totalNetWeight) }}</span></template>
      </el-table-column>
      <el-table-column label="体积(M³)" width="100" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.totalVolume" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.totalVolume) }}</span></template>
      </el-table-column>
      <el-table-column label="件数" width="80" align="right">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.totalPackages" type="number" size="small" style="width: 100%" />
          <span v-else>{{ formatNumber(row.totalPackages) }}</span></template>
      </el-table-column>
      <el-table-column label="品牌" width="100">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.brand" size="small" style="width: 100%" />
          <span v-else>{{ row.brand || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="境内货源地" width="120">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.inlandOrigin" size="small" style="width: 100%" />
          <span v-else>{{ row.inlandOrigin || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="包装方式" width="100">
        <template #default="{ row }">
          <el-input v-if="editingIds.includes(row.id)" v-model="row.packagingMethod" size="small" style="width: 100%" />
          <span v-else>{{ row.packagingMethod || '-' }}</span></template>
      </el-table-column>
      <el-table-column label="供应商自报关" width="110" align="center">
        <template #default="{ row }">
          <el-checkbox v-if="editingIds.includes(row.id)" v-model="row.isSupplierSelfDeclaration" size="small" />
          <span v-else>{{ row.isSupplierSelfDeclaration ? '是' : '否' }}</span></template>
      </el-table-column>
      <el-table-column label="手册" width="180">
        <template #default="{ row }">
          <template v-if="row.exportType === 'RE_EXPORT'">
            <span v-if="editingIds.includes(row.id)">
              <sas-npts-eml-head-select-v2 v-model="row.emlHeadId" size="small" style="width:100%" />
              <el-input v-model="row.emlItemNo" type="number" size="small" style="width:100%;margin-top:4px" placeholder="手册项号" />
            </span>
            <span v-else>{{ row.emlHead?.emlNo || '-' }} / 项号 {{ row.emlItemNo || '-' }}</span>
          </template>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <template v-if="editingIds.includes(row.id)">
            <el-button :loading="row._saving" size="small" text type="primary" @click="handleSave(row)">保存</el-button>
            <el-button size="small" text @click="handleCancelEdit(row)">取消</el-button>
          </template>
          <template v-else>
            <el-button :disabled="row.exportOrderId != null && !isExportRejected" size="small" text type="primary" @click="handleStartEdit(row)">编辑</el-button>
            <el-button :disabled="row.exportOrderId != null && !isExportRejected" size="small" text type="danger" @click="handleRemove(row)">移除</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
  <add-material-export-dialog v-model="addDialogVisible" :loading="isAdding" @confirm="handleConfirmAdd" @cancel="handleCloseAddDialog" />
  <add-imported-material-dialog v-model="importDialogVisible" :loading="isAddingImport" @confirm="handleConfirmImportAdd" @cancel="handleCloseImportDialog" />
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, watch } from 'vue';
import { Plus } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AddMaterialExportDialog from '@/application/view/domain/delivery/select/AddMaterialExportDialog.vue';
import AddImportedMaterialDialog from '@/application/view/domain/delivery/select/AddImportedMaterialDialog.vue';
import SasNptsEmlHeadSelectV2 from '@/application/view/domain/customs/select/SasNptsEmlHeadSelectV2.vue';
import utils from '@/framework/util/Utils';
import notifier from '@/framework/util/Notifier';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { useLoading } from '@/framework/util/UseLoading';
import materialExportOrderApi from '@/application/api/materialExportOrderApi';
import type { MaterialExportOrderDto } from '@/application/model/dto/MaterialExportOrderDto';
import type { MaterialExportDto } from '@/application/model/dto/MaterialExportDto';
import type { MaterialItem } from '@/application/model/command/AddMaterialFromContractCommand';
import type { ImportItem } from '@/application/model/command/AddMaterialFromImportCommand';
import type { UpdateMaterialExportCommand } from '@/application/model/command/UpdateMaterialExportCommand';

const props = defineProps<{ orderId: number; order?: MaterialExportOrderDto }>();
const emits = defineEmits<{ (e: 'updated'): void }>();
const loading = useLoading();
const isAdding = ref(false);
const isAddingImport = ref(false);
const materials = ref<MaterialExportDto[]>([]);
const addDialogVisible = ref(false);
const importDialogVisible = ref(false);
const editingIds = ref<number[]>([]);
const originalData = ref<Map<number, MaterialExportDto>>(new Map());
const canAdd = computed(() => !!(props.order?.$action?.editMaterials));
const isExportRejected = computed(() => props.order?.exportProgress === 'REJECTED');
const totalExportQuantity = computed(() => materials.value.reduce((sum, m) => sum + (m.exportQuantity || 0), 0));
const totalGrossWeight = computed(() => materials.value.reduce((sum, m) => sum + (m.totalGrossWeight || 0), 0));
const formatNumber = (val?: number | null) => (val != null ? utils.formatter.number(val, { digits: 2 }) : '-');
const getRowClassName = ({ row }: { row: MaterialExportDto }) => row.exportOrderId != null ? 'bg-gray-100' : '';
const load = async () => {
  if (!props.orderId) {
    materials.value = [];
    return;
  }
  try {
    loading.startLoading();
    materials.value = await materialExportOrderApi.listMaterials(props.orderId);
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
const handleConfirmAdd = async (items: MaterialItem[]) => {
  try {
    isAdding.value = true;
    await materialExportOrderApi.addMaterialsFromContract({ bulkShipmentOrderId: props.orderId, items });
    await load();
    addDialogVisible.value = false;
    notifier.messageSuccess('添加成功');
  } catch (e) {
    notifier.messageError('添加失败: ' + (e as Error).message);
  } finally {
    isAdding.value = false;
  }
};
const handleConfirmImportAdd = async (items: ImportItem[]) => {
  try {
    isAddingImport.value = true;
    await materialExportOrderApi.addMaterialsFromImport({ bulkShipmentOrderId: props.orderId, items });
    await load();
    importDialogVisible.value = false;
    notifier.messageSuccess('添加成功');
  } catch (e) {
    notifier.messageError('添加失败: ' + (e as Error).message);
  } finally {
    isAddingImport.value = false;
  }
};
const handleStartEdit = (m: MaterialExportDto) => {
  originalData.value.set(m.id!, { ...m });
  editingIds.value = [...editingIds.value, m.id!];
};
const handleCancelEdit = (m: MaterialExportDto) => {
  const o = originalData.value.get(m.id!);
  if (o) {
    Object.assign(m, o);
    originalData.value.delete(m.id!);
  }
  editingIds.value = editingIds.value.filter(id => id !== m.id);
};
const handleSave = async (m: MaterialExportDto) => {
  const cmd: UpdateMaterialExportCommand = { id: m.id, exportQuantity: m.exportQuantity, brand: m.brand, inlandOrigin: m.inlandOrigin, totalGrossWeight: m.totalGrossWeight, totalNetWeight: m.totalNetWeight, totalVolume: m.totalVolume, totalPackages: m.totalPackages, packagingMethod: m.packagingMethod, isSupplierSelfDeclaration: m.isSupplierSelfDeclaration };
  try {
    (m as any)._saving = true;
    await materialExportOrderApi.updateMaterialExports(cmd);
    if (m.emlHeadId) {
      await materialExportOrderApi.updateMaterialCustoms(m.id!, m.emlHeadId, m.emlItemNo ?? undefined);
    }
    originalData.value.delete(m.id!);
    editingIds.value = editingIds.value.filter(id => id !== m.id);
    notifier.messageSuccess('保存成功');
  } catch (e) {
    notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    (m as any)._saving = false;
  }
};
const handleRemove = async (m: MaterialExportDto) => {
  await notifier.messageConfirm('确定移除该物料出货？');
  try {
    await materialExportOrderApi.removeMaterial(m.id!);
    await load();
    notifier.messageSuccess('移除成功');
  } catch (e) {
    notifier.messageError('移除失败: ' + (e as Error).message);
  }
};
watch(() => props.order, () => {
  load();
}, { immediate: true });
onMounted(load);
</script>
