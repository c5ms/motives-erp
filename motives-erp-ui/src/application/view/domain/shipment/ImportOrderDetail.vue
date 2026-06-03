<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ SysDictionary.GoodType.findLabel(detail.data?.goodType) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">{{ SysDictionary.ImportOrderStatus.findLabel(detail.data?.status) }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!canComplete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成</el-button>
        <el-button :disabled="!canSubmit" :icon="Position" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="基本信息">
        <el-form class="pr-24" label-width="8em">
          <div class="grid grid-cols-4">
            <el-form-item label="进口单号">
              <span>{{ detail.data?.no ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="货物类型">
              <app-dict-render :dictionary="SysDictionary.GoodType" :value="detail.data?.goodType" text />
            </el-form-item>
            <el-form-item label="状态">
              <app-dict-render :dictionary="SysDictionary.ImportOrderStatus" :value="detail.data?.status" text />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item class="col-span-4" label="备注">
              <span>{{ detail.data?.remark ?? '-' }}</span>
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <app-panel :icon="List" title="物料进口明细">
        <template #buttons>
          <el-button v-if="canAddMaterialImport" :icon="Plus" type="primary" @click="handleAddMaterialImport">新增物料进口明细</el-button>
        </template>
        <el-table :data="detail.data?.materialImports ?? []" border stripe>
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
                  <el-table-column label="保税数量" prop="bondedQty" width="120">
                    <template #default="{ row: bonded }">
                      <span>{{ bonded.bondedQty ?? '-' }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="保税金额" prop="bondedAmount" width="120">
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
              <span>{{ row.materialVo?.name ?? row.materialVo?.code ?? '-' }}</span>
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
          <el-table-column label="进口数量" prop="importQty" width="120">
            <template #default="{ row }">
              <span>{{ row.importQty ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总毛重" prop="totalGrossWeight" width="120">
            <template #default="{ row }">
              <span>{{ row.totalGrossWeight ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总净重" prop="totalNetWeight" width="120">
            <template #default="{ row }">
              <span>{{ row.totalNetWeight ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总体积" prop="totalVolume" width="120">
            <template #default="{ row }">
              <span>{{ row.totalVolume ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总件数" prop="totalPackages" width="120">
            <template #default="{ row }">
              <span>{{ row.totalPackages ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="采购币种" prop="purchaseCurrency" width="100">
            <template #default="{ row }">
              <span>{{ row.purchaseCurrency ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="汇率" prop="exchangeRate" width="100">
            <template #default="{ row }">
              <span>{{ row.exchangeRate ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="合同单价" prop="contractUnitPrice" width="120">
            <template #default="{ row }">
              <span>{{ row.contractUnitPrice ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="报关单价" prop="customsUnitPrice" width="120">
            <template #default="{ row }">
              <span>{{ row.customsUnitPrice ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总金额" prop="totalAmount" width="120">
            <template #default="{ row }">
              <span>{{ row.totalAmount ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="税率" prop="tariffRate" width="100">
            <template #default="{ row }">
              <span>{{ row.tariffRate ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="税金" prop="tariffAmount" width="120">
            <template #default="{ row }">
              <span>{{ row.tariffAmount ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="HS编码" prop="hsCode" width="150">
            <template #default="{ row }">
              <span>{{ row.hsCode ?? '-' }}</span>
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
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button v-if="canEditMaterialImport" :icon="Edit" link size="small" @click="handleEditMaterialImport(row)">编辑</el-button>
              <el-button v-if="canDeleteMaterialImport" :icon="Delete" link size="small" type="danger" @click="handleDeleteMaterialImport(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <!-- 物料进口明细编辑对话框 -->
    <el-dialog v-model="showMaterialImportDialog" :title="materialImportDialogTitle" width="800px" destroy-on-close>
      <material-import-edit v-if="showMaterialImportDialog" :dto="currentMaterialImport" @save="handleSaveMaterialImport" @cancel="showMaterialImportDialog = false" />
    </el-dialog>

    <!-- 保税物料编辑对话框 -->
    <el-dialog v-model="showMaterialBondedDialog" :title="materialBondedDialogTitle" width="600px" destroy-on-close>
      <material-bonded-edit v-if="showMaterialBondedDialog" :dto="currentMaterialBonded" :material-import="currentMaterialImportForBonded" @save="handleSaveMaterialBonded" @cancel="showMaterialBondedDialog = false" />
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { Check, Delete, Document, Edit, List, Plus, Position, RefreshLeft } from '@element-plus/icons-vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import importOrderApi from '@/application/api/importOrderApi.ts';
import type { ImportOrderDto, MaterialImportDto, MaterialBondedDto } from '@/application/model/dto/ImportOrderDto';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import MaterialImportEdit from '@/application/view/domain/shipment/MaterialImportEdit.vue';
import MaterialBondedEdit from '@/application/view/domain/shipment/MaterialBondedEdit.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: 'deleted'): void; (e: 'back'): void }>();

const detail = useDataDetail<ImportOrderDto>();
const isDeleting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);
const isSubmitting = ref(false);

const showMaterialImportDialog = ref(false);
const currentMaterialImport = ref<MaterialImportDto | null>(null);
const materialImportDialogTitle = computed(() => currentMaterialImport.value?.id ? '编辑物料进口明细' : '新增物料进口明细');

const showMaterialBondedDialog = ref(false);
const currentMaterialBonded = ref<MaterialBondedDto | null>(null);
const currentMaterialImportForBonded = ref<MaterialImportDto | null>(null);
const materialBondedDialogTitle = computed(() => currentMaterialBonded.value?.id ? '编辑保税物料' : '新增保税物料');

const canDelete = computed(() => !!detail.data?.$action?.delete);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canSubmit = computed(() => !!detail.data?.$action?.submit);
const canAddMaterialImport = computed(() => !!detail.data?.$action?.addMaterialImport);
const canEditMaterialImport = computed(() => !!detail.data?.$action?.editMaterialImport);
const canDeleteMaterialImport = computed(() => !!detail.data?.$action?.deleteMaterialImport);
const canAddMaterialBonded = computed(() => !!detail.data?.$action?.addMaterialBonded);
const canEditMaterialBonded = computed(() => !!detail.data?.$action?.editMaterialBonded);
const canDeleteMaterialBonded = computed(() => !!detail.data?.$action?.deleteMaterialBonded);

async function load() {
  if (!props.id) return;
  try {
    detail.startLoading();
    const data = await importOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
}

function handleBack() {
  emits('back');
}

async function handleDelete() {
  if (!props.id || !canDelete.value) return;
  try {
    await notifier.messageConfirm('确认删除该进口单？删除后不可恢复。');
    isDeleting.value = true;
    await importOrderApi.delete(props.id);
    notifier.messageSuccess('已删除');
    emits('deleted');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '删除失败');
  } finally {
    isDeleting.value = false;
  }
}

async function handleComplete() {
  if (!props.id || !canComplete.value) return;
  try {
    await notifier.messageConfirm('确认完成该进口单？完成后将不可编辑。');
    isCompleting.value = true;
    const saved = await importOrderApi.complete(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已完成');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '完成失败');
  } finally {
    isCompleting.value = false;
  }
}

async function handleRevoke() {
  if (!props.id || !canRevoke.value) return;
  try {
    await notifier.messageConfirm('确认撤销该进口单？撤销后将回退到待处理状态。');
    isRevoking.value = true;
    const saved = await importOrderApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已撤销');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '撤销失败');
  } finally {
    isRevoking.value = false;
  }
}

async function handleSubmit() {
  if (!props.id || !canSubmit.value) return;
  try {
    await notifier.messageConfirm('确认提交该进口单？');
    isSubmitting.value = true;
    const saved = await importOrderApi.submit(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已提交');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '提交失败');
  } finally {
    isSubmitting.value = false;
  }
}

function handleAddMaterialImport() {
  currentMaterialImport.value = { importOrderId: props.id };
  showMaterialImportDialog.value = true;
}

function handleEditMaterialImport(row: MaterialImportDto) {
  currentMaterialImport.value = { ...row };
  showMaterialImportDialog.value = true;
}

async function handleSaveMaterialImport(dto: MaterialImportDto) {
  try {
    if (dto.id) {
      const saved = await importOrderApi.updateMaterialImport(props.id, dto.id, dto);
      detail.merge(saved);
    } else {
      const saved = await importOrderApi.addMaterialImport(props.id, dto);
      detail.merge(saved);
    }
    showMaterialImportDialog.value = false;
    notifier.messageSuccess('保存成功');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '保存失败');
  }
}

async function handleDeleteMaterialImport(row: MaterialImportDto) {
  if (!row.id) return;
  try {
    await notifier.messageConfirm('确认删除该物料进口明细？');
    await importOrderApi.deleteMaterialImport(props.id, row.id);
    await load();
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
      const saved = await importOrderApi.updateMaterialBonded(props.id, currentMaterialImportForBonded.value.id, dto.id, dto);
      detail.merge(saved);
    } else {
      const saved = await importOrderApi.addMaterialBonded(props.id, currentMaterialImportForBonded.value.id, dto);
      detail.merge(saved);
    }
    showMaterialBondedDialog.value = false;
    notifier.messageSuccess('保存成功');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '保存失败');
  }
}

async function handleDeleteMaterialBonded(materialImport: MaterialImportDto, bonded: MaterialBondedDto) {
  if (!materialImport.id || !bonded.id) return;
  try {
    await notifier.messageConfirm('确认删除该保税物料？');
    await importOrderApi.deleteMaterialBonded(props.id, materialImport.id, bonded.id);
    await load();
    notifier.messageSuccess('已删除');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '删除失败');
  }
}

onMounted(load);
</script>