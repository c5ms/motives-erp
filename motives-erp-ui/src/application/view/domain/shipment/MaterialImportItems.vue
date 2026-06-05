<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue';
import { Delete, Edit, List, Plus, Refresh, Search } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppTag from '@/framework/component/AppTag.vue';
import type { ImportOrderDto, MaterialBondedDto, MaterialImportDto } from '@/application/model/dto/ImportOrderDto';
import type { AvailableEmlImgDto } from '@/application/model/dto/AvailableEmlImgDto';
import importOrderApi from '@/application/api/importOrderApi';
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi';
import notifier from '@/framework/util/Notifier';
import utils from '@/framework/util/Utils.ts';
import { useLoading } from '@/framework/util/UseLoading';
import MaterialImportEdit from '@/application/view/domain/shipment/MaterialImportEdit.vue';
import AddMaterialImportDialog from '@/application/view/support/select/AddMaterialImportDialog.vue';
import ProgressLine from '@/application/view/common/ProgressLine.vue';

const props = defineProps<{ importOrder: ImportOrderDto }>();
const emit = defineEmits<{ saved: [] }>();

const loading = useLoading();
const materialImports = ref<MaterialImportDto[]>([]);

const showAddDialog = ref(false);
const showMaterialImportDialog = ref(false);
const currentMaterialImport = ref<MaterialImportDto | null>(null);

const showMaterialBondedDialog = ref(false);
const currentMaterialImportForBonded = ref<MaterialImportDto | null>(null);
const currentMaterialBonded = ref<MaterialBondedDto | null>(null);

const bondedFilterText = ref('');
const bondedLoading = ref(false);
const bondedImgList = ref<Array<AvailableEmlImgDto & { uid: string }>>([]);
const bondedSelectedImg = ref<(AvailableEmlImgDto & { uid: string }) | null>(null);
const bondedForm = reactive<MaterialBondedDto>({
  id: undefined,
  materialImportId: undefined,
  emlHeadId: undefined,
  emlImgNo: undefined,
  bondedQty: undefined,
  bondedAmount: undefined
});

const canAddMaterialImport = computed(() => !!props.importOrder?.$action?.addMaterialImport);
const canEditMaterialImport = computed(() => !!props.importOrder?.$action?.editMaterialImport);
const canDeleteMaterialImport = computed(() => !!props.importOrder?.$action?.deleteMaterialImport);
const canAddMaterialBonded = computed(() => !!props.importOrder?.$action?.addMaterialBonded);
const canDeleteMaterialBonded = computed(() => !!props.importOrder?.$action?.deleteMaterialBonded);

const assignedQty = (mi: MaterialImportDto): number => {
  return (mi.materialBondeds || []).reduce((sum, b) => sum + (b.bondedQty || 0), 0);
};

const remainingQty = (mi: MaterialImportDto): number => {
  return (mi.importQty || 0) - assignedQty(mi);
};

const bondedRemainingQty = computed(() => {
  if (!currentMaterialImportForBonded.value) return 0;
  return remainingQty(currentMaterialImportForBonded.value);
});

const bondedAmount = computed(() => {
  if (!currentMaterialImportForBonded.value?.customsUnitPrice || !bondedForm.bondedQty) return undefined;
  const price = currentMaterialImportForBonded.value.customsUnitPrice;
  const qty = bondedForm.bondedQty;
  return Number((price * qty).toFixed(2));
});

const bondedAmountDisplay = computed(() => {
  if (!bondedAmount.value) return '-';
  const currency = currentMaterialImportForBonded.value?.purchaseCurrency || 'USD';
  return `${bondedAmount.value.toFixed(2)} ${currency}`;
});

const bondedCanSave = computed(() => {
  return !!bondedSelectedImg.value && bondedForm.bondedQty != null && bondedForm.bondedQty > 0;
});

const bondedIsOverflow = computed(() => {
  return bondedForm.bondedQty != null && bondedForm.bondedQty > bondedRemainingQty.value;
});

const statistics = computed(() => {
  const total = materialImports.value.length;
  const unassigned = materialImports.value.filter(mi => remainingQty(mi) > 0).length;
  const completed = materialImports.value.filter(mi => remainingQty(mi) === 0).length;
  const totalAmount = materialImports.value.reduce((sum, mi) => sum + (mi.totalAmount || 0), 0);
  return { total, unassigned, completed, totalAmount };
});

const loadList = async () => {
  if (!props.importOrder?.id) {
    materialImports.value = [];
    return;
  }
  try {
    loading.startLoading();
    const result = await importOrderApi.getById(props.importOrder.id);
    materialImports.value = result.materialImports || [];
  } catch (e) {
    notifier.messageError((e as Error)?.message || '加载失败');
  } finally {
    loading.finishLoading();
  }
};

const refreshMaterialImportRow = async (materialImportId: number) => {
  try {
    const result = await importOrderApi.getById(props.importOrder.id!);
    const updatedRow = result.materialImports?.find(mi => mi.id === materialImportId);

    if (updatedRow) {
      const index = materialImports.value.findIndex(mi => mi.id === materialImportId);
      if (index !== -1) {
        materialImports.value[index] = { ...updatedRow };
      }
    }
  } catch (e) {
    notifier.messageError((e as Error)?.message || '刷新失败');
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
    await notifier.messageConfirm('确认删除该物料进口明细？删除后关联的保税物料也将被删除。');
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
  openBondedDialog();
}

function openBondedDialog() {
  bondedForm.id = currentMaterialBonded.value?.id;
  bondedForm.materialImportId = currentMaterialImportForBonded.value?.id;
  bondedForm.emlHeadId = currentMaterialBonded.value?.emlHeadId;
  bondedForm.emlImgNo = currentMaterialBonded.value?.emlImgNo;
  bondedForm.bondedQty = currentMaterialBonded.value?.bondedQty || bondedRemainingQty.value;
  bondedForm.bondedAmount = currentMaterialBonded.value?.bondedAmount;
  bondedFilterText.value = '';
  bondedSelectedImg.value = null;
  showMaterialBondedDialog.value = true;
  loadBondedImgs();
}

function buildBondedUid(img: AvailableEmlImgDto) {
  return `${img.emlHeadId}-${img.gdsSeqNo}`;
}

async function loadBondedImgs() {
  bondedLoading.value = true;
  try {
    const list = await sasNptsEmlApi.listAvailableImgs(bondedFilterText.value || undefined);
    bondedImgList.value = (list || []).map(img => ({ ...img, uid: buildBondedUid(img) }));

    if (currentMaterialBonded.value?.emlHeadId != null && currentMaterialBonded.value.emlImgNo != null) {
      const matched = bondedImgList.value.find(
        img => img.emlHeadId === currentMaterialBonded.value!.emlHeadId && img.gdsSeqNo === currentMaterialBonded.value!.emlImgNo
      );
      if (matched) {
        bondedSelectedImg.value = matched;
        bondedForm.emlHeadId = matched.emlHeadId;
        bondedForm.emlImgNo = matched.gdsSeqNo;
      }
    }
  } catch (e) {
    notifier.messageError((e as Error)?.message || '加载手册列表失败');
  } finally {
    bondedLoading.value = false;
  }
}

function isBondedImgSelected(row: AvailableEmlImgDto & { uid: string }) {
  return bondedSelectedImg.value?.uid === row.uid;
}

function handleBondedImgSelect(row: (AvailableEmlImgDto & { uid: string }) | null) {
  if (!row) {
    bondedSelectedImg.value = null;
    bondedForm.emlHeadId = undefined;
    bondedForm.emlImgNo = undefined;
    return;
  }
  if (isBondedImgSelected(row)) {
    bondedSelectedImg.value = null;
    bondedForm.emlHeadId = undefined;
    bondedForm.emlImgNo = undefined;
    return;
  }
  bondedSelectedImg.value = row;
  bondedForm.emlHeadId = row.emlHeadId;
  bondedForm.emlImgNo = row.gdsSeqNo;
}

function handleBondedImgDoubleClick(row: AvailableEmlImgDto & { uid: string }) {
  handleBondedImgSelect(row);
}

function handleFillRemainingQty() {
  bondedForm.bondedQty = bondedRemainingQty.value;
  notifier.messageSuccess(`已填充剩余数量 ${bondedRemainingQty.value}`);
}

async function handleSaveMaterialBonded() {
  try {
    if (!currentMaterialImportForBonded.value?.id) return;

    if (bondedIsOverflow.value) {
      const overflow = (bondedForm.bondedQty || 0) - bondedRemainingQty.value;
      await notifier.messageConfirm(`保税数量超出剩余可分配数量 ${overflow.toFixed(2)}，是否确认保存？`);
    }

    const dto: MaterialBondedDto = {
      id: bondedForm.id,
      materialImportId: bondedForm.materialImportId,
      emlHeadId: bondedForm.emlHeadId,
      emlImgNo: bondedForm.emlImgNo,
      bondedQty: bondedForm.bondedQty
    };

    if (dto.id) {
      await importOrderApi.updateMaterialBonded(props.importOrder.id!, currentMaterialImportForBonded.value.id, dto.id, dto);
    } else {
      await importOrderApi.addMaterialBonded(props.importOrder.id!, currentMaterialImportForBonded.value.id, dto);
    }

    showMaterialBondedDialog.value = false;
    await refreshMaterialImportRow(currentMaterialImportForBonded.value.id);
    emit('saved');
    notifier.messageSuccess('保存成功');
  } catch (e) {
    if ((e as Error)?.message !== '用户取消操作') {
      notifier.messageError((e as Error)?.message || '保存失败');
    }
  }
}

async function handleDeleteMaterialBonded(materialImport: MaterialImportDto, bonded: MaterialBondedDto) {
  if (!materialImport.id || !bonded.id) return;
  try {
    await notifier.messageConfirm('确认删除该保税物料？');
    await importOrderApi.deleteMaterialBonded(props.importOrder.id!, materialImport.id, bonded.id);
    await refreshMaterialImportRow(materialImport.id);
    emit('saved');
    notifier.messageSuccess('已删除');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '删除失败');
  }
}


function getProgressStatus(mi: MaterialImportDto): 'unassigned' | 'completed' | 'overflow' {
  const remaining = remainingQty(mi);
  if (remaining > 0) return 'unassigned';
  if (remaining === 0) return 'completed';
  return 'overflow';
}

function getProgressStatusText(status: 'unassigned' | 'completed' | 'overflow'): string {
  if (status === 'unassigned') return '未分配';
  if (status === 'completed') return '已完成';
  return '超额';
}

function getAvailableQty(bonded: MaterialBondedDto): number {
  return (bonded.dclQty || 0) - (bonded.impQty || 0);
}

function getAvailableQtyClass(bonded: MaterialBondedDto): string {
  const available = getAvailableQty(bonded);
  if (available > 0) return 'text-green-600 font-semibold';
  if (available === 0) return 'text-gray-400';
  return 'text-red-600 font-semibold';
}
</script>

<template>
  <app-panel :icon="List" title="物料进口明细">
    <template #buttons>
      <el-button v-if="canAddMaterialImport" :icon="Plus" type="primary" @click="handleAddMaterialImport">新增物料进口明细</el-button>
      <el-button :icon="Refresh" :loading="loading.isLoading" size="small" @click="loadList">刷新</el-button>
    </template>

    <div class="grid grid-cols-4 gap-4 mb-4">
      <div class="bg-blue-50 border border-blue-200 rounded px-4 py-3">
        <div class="text-xs text-gray-500 mb-1">物料总数</div>
        <div class="text-xl font-bold text-blue-700">{{ statistics.total }}</div>
      </div>
      <div class="bg-orange-50 border border-orange-200 rounded px-4 py-3">
        <div class="text-xs text-gray-500 mb-1">未分配</div>
        <div class="text-xl font-bold text-orange-600">{{ statistics.unassigned }}</div>
      </div>
      <div class="bg-green-50 border border-green-200 rounded px-4 py-3">
        <div class="text-xs text-gray-500 mb-1">已完成分配</div>
        <div class="text-xl font-bold text-green-700">{{ statistics.completed }}</div>
      </div>
      <div class="bg-sky-50 border border-sky-200 rounded px-4 py-3">
        <div class="text-xs text-gray-500 mb-1">总金额</div>
        <div class="text-xl font-bold text-sky-700">{{ utils.formatter.number(statistics.totalAmount, { digits: 2 }) }} USD</div>
      </div>
    </div>

    <div v-if="statistics.unassigned > 0" class="bg-orange-100 border-l-4 border-orange-500 px-4 py-3 mb-4 rounded-r">
      <div class="flex items-center">
        <span class="text-orange-700 font-semibold">⚠️ 有 {{ statistics.unassigned }} 条物料尚未分配保税物料，完成前必须全部分配完毕</span>
      </div>
    </div>

    <el-table v-loading="loading.isLoading" :data="materialImports" border stripe row-key="id">
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="p-4 bg-blue-50 pl-24">
            <app-panel title="保税物料列表">
              <template #buttons>
                <el-button v-if="canAddMaterialBonded" :icon="Plus" size="small" type="primary" @click="handleAddMaterialBonded(row)">分配手册</el-button>
              </template>
              <el-table :data="row.materialBondeds ?? []" border size="small" stripe>
                <el-table-column label="手册编号" width="140">
                  <template #default="{ row: bonded }">
                    <span class="font-semibold">{{ bonded.emlNo ?? bonded.emlHeadId ?? '-' }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="商品序号" width="70" align="center">
                  <template #default="{ row: bonded }">
                    <span>{{ bonded.emlImgNo ?? '-' }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="商品名称" width="150" show-overflow-tooltip>
                  <template #default="{ row: bonded }">
                    <span>{{ bonded.gdsNm ?? '-' }}</span>
                  </template>
                </el-table-column>
<el-table-column label="商品编码" width="100" show-overflow-tooltip>
                   <template #default="{ row: bonded }">
                     <span class="text-xs font-semibold">{{ bonded.gdeCd ?? '-' }}</span>
                   </template>
                 </el-table-column>
                 <el-table-column label="申报数量" width="90" align="right">
                   <template #default="{ row: bonded }">
                     <span>{{ bonded.dclQty ?? '-' }}</span>
                   </template>
                 </el-table-column>
                 <el-table-column label="已进口数量" width="90" align="right">
                   <template #default="{ row: bonded }">
                     <span>{{ bonded.impQty ?? '0' }}</span>
                   </template>
                 </el-table-column>
                 <el-table-column label="已出口数量" width="90" align="right">
                   <template #default="{ row: bonded }">
                     <span>{{ bonded.expConsumeQty ?? '0' }}</span>
                   </template>
                 </el-table-column>
                 <el-table-column label="可进口数量" width="90" align="right">
                   <template #default="{ row: bonded }">
                     <span :class="getAvailableQtyClass(bonded)">{{ bonded.theorRemainImpQty ?? '0' }}</span>
                   </template>
                 </el-table-column>
                 <el-table-column label="本次进口数量" width="100" align="right">
                   <template #default="{ row: bonded }">
                     <span class="font-semibold">{{ bonded.bondedQty ?? '-' }}</span>
                   </template>
                 </el-table-column>
                 <el-table-column label="操作" width="80" align="center" fixed="right">
                  <template #default="{ row: bonded }">
                    <el-button v-if="canDeleteMaterialBonded" :icon="Delete" link size="small" type="danger" @click="handleDeleteMaterialBonded(row, bonded)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </app-panel>

          </div>
        </template>
      </el-table-column>
      <el-table-column label="物料名称" prop="materialId" width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <div>
            <div class="font-semibold text-blue-600">{{ row.materialVo?.invoiceName ?? row.materialVo?.supplierArticle ?? row.materialVo?.code ?? '-' }}</div>
            <div v-if="row.materialVo?.supplierArticle" class="text-xs text-gray-500">{{ row.materialVo.supplierArticle }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="进口数量" prop="importQty" width="120" align="right">
        <template #default="{ row }">
          <span class="font-semibold">{{ row.importQty ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="分配进度" width="180">
        <template #default="{ row }">
          <div class="space-y-1">
            <div class="flex items-center justify-between">
              <app-tag :type="getProgressStatus(row) === 'completed' ? 'success' : getProgressStatus(row) === 'unassigned' ? 'warning' : 'danger'" size="small">
                {{ getProgressStatusText(getProgressStatus(row)) }}
              </app-tag>
              <span class="text-xs text-gray-500">{{ assignedQty(row) }} / {{ row.importQty ?? 0 }}</span>
            </div>
            <progress-line :total="row.importQty || 0" :value="assignedQty(row)" percentage-mode warning-if-overflow />
          </div>
        </template>
      </el-table-column>
      <el-table-column label="合同单价" prop="contractUnitPrice" width="120" align="right">
        <template #default="{ row }">
          <span class="font-semibold text-green-600">{{ row.contractUnitPrice ?? '-' }} {{ row.purchaseCurrency || 'USD' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="明细货值" prop="totalAmount" width="130" align="right">
        <template #default="{ row }">
          <span :class="row.totalAmount > 10000 ? 'font-bold text-blue-600' : 'font-semibold text-green-600'">
            {{ row.totalAmount ?? '-' }} {{ row.purchaseCurrency || 'USD' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="供应商" prop="supplierId" width="150" show-overflow-tooltip>
        <template #default="{ row }">
          <span>{{ row.supplierVo?.shortName ?? row.supplierVo?.name ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="收货工厂" prop="receiveFactoryId" width="150" show-overflow-tooltip>
        <template #default="{ row }">
          <span>{{ row.receiveFactoryVo?.name ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="公司主体" prop="companyId" width="150" show-overflow-tooltip>
<template #default="{ row }">
           <span>{{ row.companyVo?.shortName ?? row.companyVo?.name ?? '-' }}</span>
         </template>
       </el-table-column>
       <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button :disabled="!canEditMaterialImport" :icon="Edit" link size="small" @click="handleEditMaterialImport(row)">编辑</el-button>
          <el-button :disabled="!canDeleteMaterialImport" :icon="Delete" link size="small" type="danger" @click="handleDeleteMaterialImport(row)">删除</el-button>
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

    <el-dialog v-model="showMaterialBondedDialog" title="分配保税物料" width="1080px" destroy-on-close>
      <div v-if="showMaterialBondedDialog">
        <div class="bg-blue-50 border border-blue-200 rounded px-4 py-3 mb-4">
          <div class="flex justify-between items-center">
            <div>
              <span class="text-sm text-gray-600">当前物料：</span>
              <span class="font-semibold text-blue-700">{{ currentMaterialImportForBonded?.materialVo?.invoiceName ?? '-' }}</span>
            </div>
            <div>
              <span class="text-sm text-gray-600">进口数量：</span>
              <span class="font-semibold">{{ currentMaterialImportForBonded?.importQty }}</span>
            </div>
            <div>
              <span class="text-sm text-gray-600">剩余可分配：</span>
              <span :class="bondedRemainingQty > 0 ? 'text-blue-600 font-semibold' : 'text-red-600 font-semibold'">{{ bondedRemainingQty }}</span>
            </div>
          </div>
        </div>

        <div class="mb-2">
          <span class="text-sm text-gray-500">手册筛选：</span>
          <el-input
            v-model="bondedFilterText"
            clearable
            placeholder="输入手册编号/商品名称/商品编码搜索"
            size="small"
            style="width: 300px"
            @keyup.enter="loadBondedImgs"
            @clear="loadBondedImgs"
          />
          <el-button :icon="Search" size="small" @click="loadBondedImgs">查询</el-button>
        </div>

        <el-table
          :data="bondedImgList"
          border
          highlight-current-row
          max-height="320"
          row-key="uid"
          size="small"
          v-loading="bondedLoading"
          @row-dblclick="handleBondedImgDoubleClick"
        >
          <el-table-column label="手册编号" prop="emlNo" width="130" />
          <el-table-column label="商品序号" prop="gdsSeqNo" width="60" align="center" />
          <el-table-column label="商品名称" prop="gdsNm" width="150" show-overflow-tooltip />
          <el-table-column label="商品编码" prop="gdeCd" width="100" show-overflow-tooltip />
          <el-table-column label="备案数量" prop="dclQty" width="90" align="right">
            <template #default="{ row }">{{ utils.formatter.number(row.dclQty, { digits: 2 }) ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="已使用" prop="impQty" width="80" align="right">
            <template #default="{ row }">{{ utils.formatter.number(row.impQty, { digits: 2 }) ?? '0' }}</template>
          </el-table-column>
          <el-table-column label="可用数量" width="80" align="right">
            <template #default="{ row }">
              <span :class="(row.dclQty || 0) - (row.impQty || 0) > 0 ? 'text-green-600 font-semibold' : 'text-gray-500'">
                {{ utils.formatter.number((row.dclQty || 0) - (row.impQty || 0), { digits: 2 }) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="已进口" prop="impQty" width="80" align="right">
            <template #default="{ row }">{{ utils.formatter.number(row.impQty, { digits: 2 }) ?? '0' }}</template>
          </el-table-column>
          <el-table-column label="可分配" width="80" align="right">
            <template #default="{ row }">
              <span :class="(row.dclQty || 0) - (row.impQty || 0) > 0 ? 'text-green-600 font-semibold' : 'text-gray-400'">
                {{ utils.formatter.number((row.dclQty || 0) - (row.impQty || 0), { digits: 2 }) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="70" align="center">
            <template #default="{ row }">
              <el-button :type="isBondedImgSelected(row) ? 'primary' : 'default'" link size="small" @click="handleBondedImgSelect(row)">
                {{ isBondedImgSelected(row) ? '已选' : '选择' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="bondedSelectedImg" class="mt-4 p-3 bg-blue-50 rounded border border-blue-200">
          <div class="text-sm font-semibold text-blue-700 mb-2">
            已选料件：{{ bondedSelectedImg.emlNo }} 项号 {{ bondedSelectedImg.gdsSeqNo }} - {{ bondedSelectedImg.gdsNm }}（{{ bondedSelectedImg.gdeCd }}）
          </div>
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="保税数量">
              <div class="space-y-2">
                <el-input-number
                  v-model="bondedForm.bondedQty"
                  :min="0"
                  :precision="2"
                  controls-position="right"
                  class="w-full"
                />
                <div class="text-xs space-y-1">
                  <div>
                    <span class="text-gray-500">剩余可分配：</span>
                    <span :class="bondedIsOverflow ? 'text-red-600 font-bold' : 'text-blue-600'">{{ bondedRemainingQty }}</span>
                    <span v-if="bondedIsOverflow" class="text-red-600 ml-2">⚠️ 超额 {{ ((bondedForm.bondedQty || 0) - bondedRemainingQty).toFixed(2) }}</span>
                  </div>
                </div>
                <el-button type="primary" link size="small" @click="handleFillRemainingQty">一键填充剩余数量</el-button>
              </div>
            </el-form-item>
            <el-form-item label="保税金额">
              <span class="text-lg font-bold text-green-600">{{ bondedAmountDisplay }}</span>
              <div class="text-xs text-gray-500 mt-1">单价 × 数量自动计算</div>
            </el-form-item>
          </div>
        </div>

        <div class="flex justify-end gap-2 mt-4">
          <el-button @click="showMaterialBondedDialog = false">取消</el-button>
          <el-button :disabled="!bondedCanSave" type="primary" @click="handleSaveMaterialBonded">保存</el-button>
        </div>
      </div>
    </el-dialog>
  </app-panel>
</template>
