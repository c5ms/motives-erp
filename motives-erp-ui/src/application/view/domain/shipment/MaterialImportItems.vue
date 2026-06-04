<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import { Plus, Edit, Delete, Refresh, List } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { ImportOrderDto, MaterialImportDto, MaterialBondedDto } from '@/application/model/dto/ImportOrderDto';
import importOrderApi from '@/application/api/importOrderApi';
import notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import MaterialImportEdit from '@/application/view/domain/shipment/MaterialImportEdit.vue';
import MaterialBondedEdit from '@/application/view/domain/shipment/MaterialBondedEdit.vue';
import AddMaterialImportDialog from '@/application/view/support/select/AddMaterialImportDialog.vue';

const props = defineProps<{ importOrder: ImportOrderDto }>();
const emit = defineEmits<{ saved: [] }>();

const loading = useLoading();
const materialImports = ref<MaterialImportDto[]>([]);

const showAddDialog = ref(false);
const showMaterialImportDialog = ref(false);
const currentMaterialImport = ref<MaterialImportDto | null>(null);

const showMaterialBondedDialog = ref(false);
const currentMaterialBonded = ref<MaterialBondedDto | null>(null);
const currentMaterialImportForBonded = ref<MaterialImportDto | null>(null);

const canAddMaterialImport = computed(() => !!props.importOrder?.$action?.addMaterialImport);
const canEditMaterialImport = computed(() => !!props.importOrder?.$action?.editMaterialImport);
const canDeleteMaterialImport = computed(() => !!props.importOrder?.$action?.deleteMaterialImport);
const canAddMaterialBonded = computed(() => !!props.importOrder?.$action?.addMaterialBonded);
const canEditMaterialBonded = computed(() => !!props.importOrder?.$action?.editMaterialBonded);
const canDeleteMaterialBonded = computed(() => !!props.importOrder?.$action?.deleteMaterialBonded);

const loadList = async () => {
  if (!props.importOrder?.id) {
    materialImports.value = [];
    return;
  }
  try {
    loading.startLoading();
    materialImports.value = await importOrderApi.listMaterialImports(props.importOrder.id);
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.importOrder?.version, loadList, { immediate: true });

function handleAddMaterialImport() {
  showAddDialog.value = true;
}

function handleEditMaterialImport(row: MaterialImportDto) {
  currentMaterialImport.value = { ...row };
  showMaterialImportDialog.value = true;
}

async function handleSaveMaterialImport(dto: MaterialImportDto) {
  try {
    if (dto.id) {
      await importOrderApi.updateMaterialImport(props.importOrder.id!, dto.id, dto);
    } else {
      await importOrderApi.addMaterialImport(props.importOrder.id!, dto);
    }
    showMaterialImportDialog.value = false;
    emit('saved');
    notifier.messageSuccess('保存成功');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '保存失败');
  }
}

async function handleConfirmAddMaterialImports(items: any[]) {
  try {
    await importOrderApi.addMaterialImports(props.importOrder.id!, items);
    showAddDialog.value = false;
    emit('saved');
    notifier.messageSuccess('添加成功');
  } catch (e) {
    notifier.messageError('添加失败: ' + (e as Error).message);
  }
}

async function handleDeleteMaterialImport(row: MaterialImportDto) {
  if (!row.id) return;
  try {
    await notifier.messageConfirm('确认删除该物料进口明细？');
    await importOrderApi.deleteMaterialImport(props.importOrder.id!, row.id);
    emit('saved');
    notifier.messageSuccess('已删除');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '删除失败');
  }
}

function handleAddMaterialBonded(materialImport: MaterialImportDto) {
  currentMaterialImportForBonded.value = materialImport;
  currentMaterialBonded.value = { materialImportId: materialImport.id };
  showMaterialBondedDialog.value = true;
}

function handleEditMaterialBonded(materialImport: MaterialImportDto, bonded: MaterialBondedDto) {
  currentMaterialImportForBonded.value = materialImport;
  currentMaterialBonded.value = { ...bonded };
  showMaterialBondedDialog.value = true;
}

async function handleSaveMaterialBonded(dto: MaterialBondedDto) {
  try {
    if (!currentMaterialImportForBonded.value?.id) return;
    if (dto.id) {
      await importOrderApi.updateMaterialBonded(props.importOrder.id!, currentMaterialImportForBonded.value.id, dto.id, dto);
    } else {
      await importOrderApi.addMaterialBonded(props.importOrder.id!, currentMaterialImportForBonded.value.id, dto);
    }
    showMaterialBondedDialog.value = false;
    emit('saved');
    notifier.messageSuccess('保存成功');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '保存失败');
  }
}

async function handleDeleteMaterialBonded(materialImport: MaterialImportDto, bonded: MaterialBondedDto) {
  if (!materialImport.id || !bonded.id) return;
  try {
    await notifier.messageConfirm('确认删除该保税物料？');
    await importOrderApi.deleteMaterialBonded(props.importOrder.id!, materialImport.id, bonded.id);
    emit('saved');
    notifier.messageSuccess('已删除');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '删除失败');
  }
}

function getSummaries(param: any) {
  const { columns, data } = param;
  const sums: string[] = [];
  columns.forEach((column: any, index: number) => {
    if (index === 0) {
      sums[index] = '合计';
      return;
    }
    if (index === 1) {
      sums[index] = `共 ${data.length} 条`;
      return;
    }
    const values = data.map((item: any) => Number(item[column.property]));
    if (!values.every((value: any) => Number.isNaN(value))) {
      const sum = values.reduce((prev: number, curr: number) => {
        const value = Number(curr);
        if (!Number.isNaN(value)) {
          return prev + curr;
        } else {
          return prev;
        }
      }, 0);
      sums[index] = sum.toFixed(2);
    } else {
      sums[index] = '-';
    }
  });
  return sums;
}
</script>

<template>
  <app-panel :icon="List" title="物料进口明细">
    <template #buttons>
      <el-button v-if="canAddMaterialImport" :icon="Plus" type="primary" @click="handleAddMaterialImport">新增物料进口明细</el-button>
      <el-button :icon="Refresh" :loading="loading.isLoading" size="small" @click="loadList">刷新</el-button>
    </template>

    <el-table v-loading="loading.isLoading" :data="materialImports" border stripe show-summary :summary-method="getSummaries">
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="p-4">
            <div class="flex justify-between items-center mb-2">
              <span class="font-semibold">保税物料列表</span>
              <el-button v-if="canAddMaterialBonded" :icon="Plus" size="small" type="primary" @click="handleAddMaterialBonded(row)">新增保税物料</el-button>
            </div>
            <el-table :data="row.materialBondeds ?? []" border size="small" stripe>
              <el-table-column label="电子手册" prop="emlHeadId" width="200">
                <template #default="{ row: bonded }">
                  <span>{{ bonded.emlHeadId ?? '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="手册项号" prop="emlImgNo" width="120">
                <template #default="{ row: bonded }">
                  <span>{{ bonded.emlImgNo ?? '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="保税数量" prop="bondedQty" width="120" align="right">
                <template #default="{ row: bonded }">
                  <span>{{ bonded.bondedQty ?? '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="保税金额" prop="bondedAmount" width="120" align="right">
                <template #default="{ row: bonded }">
                  <span>{{ bonded.bondedAmount ?? '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="{ row: bonded }">
                  <el-button v-if="canEditMaterialBonded" :icon="Edit" link size="small" @click="handleEditMaterialBonded(row, bonded)">编辑</el-button>
                  <el-button v-if="canDeleteMaterialBonded" :icon="Delete" link size="small" type="danger" @click="handleDeleteMaterialBonded(row, bonded)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="物料" prop="materialId" width="200">
        <template #default="{ row }">
          <span class="font-semibold text-blue-600">{{ row.materialVo?.invoiceName ?? row.materialVo?.supplierArticle ?? row.materialVo?.code ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="进口数量" prop="importQty" width="120" align="right">
        <template #default="{ row }">
          <span>{{ row.importQty ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="合同单价(USD)" prop="contractUnitPrice" width="130" align="right">
        <template #default="{ row }">
          <span class="font-semibold text-green-600">{{ row.contractUnitPrice ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总金额(USD)" prop="totalAmount" width="130" align="right">
        <template #default="{ row }">
          <span class="font-semibold text-green-600">{{ row.totalAmount ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="供应商" prop="supplierId" width="150">
        <template #default="{ row }">
          <span>{{ row.supplierVo?.shortName ?? row.supplierVo?.name ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="收货工厂" prop="receiveFactoryId" width="150">
        <template #default="{ row }">
          <span>{{ row.receiveFactoryVo?.name ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="公司主体" prop="companyId" width="150">
        <template #default="{ row }">
          <span>{{ row.companyVo?.shortName ?? row.companyVo?.name ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总毛重" prop="totalGrossWeight" width="120" align="right">
        <template #default="{ row }">
          <span>{{ row.totalGrossWeight ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总净重" prop="totalNetWeight" width="120" align="right">
        <template #default="{ row }">
          <span>{{ row.totalNetWeight ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="HS编码" prop="hsCode" width="150">
        <template #default="{ row }">
          <span class="font-semibold">{{ row.hsCode ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="品牌" prop="brand" width="150">
        <template #default="{ row }">
          <span>{{ row.brand ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="国内产地" prop="inlandOrigin" width="150">
        <template #default="{ row }">
          <span>{{ row.inlandOrigin ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="采购币种" prop="purchaseCurrency" width="100">
        <template #default="{ row }">
          <span>{{ row.purchaseCurrency ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="报关单价(USD)" prop="customsUnitPrice" width="130" align="right">
        <template #default="{ row }">
          <span>{{ row.customsUnitPrice ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总体积" prop="totalVolume" width="120" align="right">
        <template #default="{ row }">
          <span>{{ row.totalVolume ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总件数" prop="totalPackages" width="120" align="right">
        <template #default="{ row }">
          <span>{{ row.totalPackages ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button v-if="canEditMaterialImport" :icon="Edit" link size="small" @click="handleEditMaterialImport(row)">编辑</el-button>
          <el-button v-if="canDeleteMaterialImport" :icon="Delete" link size="small" type="danger" @click="handleDeleteMaterialImport(row)">删除明细</el-button>
        </template>
      </el-table-column>
    </el-table>

    <add-material-import-dialog 
      v-model="showAddDialog"
      @confirm="handleConfirmAddMaterialImports"
    />

    <el-dialog v-model="showMaterialImportDialog" title="编辑物料进口明细" width="800px" destroy-on-close>
      <material-import-edit v-if="showMaterialImportDialog" :dto="currentMaterialImport" @save="handleSaveMaterialImport" @cancel="showMaterialImportDialog = false" />
    </el-dialog>

    <el-dialog v-model="showMaterialBondedDialog" title="编辑保税物料" width="600px" destroy-on-close>
      <material-bonded-edit v-if="showMaterialBondedDialog" :dto="currentMaterialBonded" :material-import="currentMaterialImportForBonded" @save="handleSaveMaterialBonded" @cancel="showMaterialBondedDialog = false" />
    </el-dialog>
  </app-panel>
</template>