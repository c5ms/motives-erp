<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ SysDictionary.MaterialImportOrderStatus.findLabel(detail.data?.status) }}</span>
          <span>·</span>
          <span>{{ detail.data?.companyVo?.shortName ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">{{ SysDictionary.MaterialImportOrderStatus.findLabel(detail.data?.status) }}</hero-stat>
        <hero-stat label="总进口数量">{{ utils.formatter.number(detail.data?.totalImportQty, { digits: 2 }) ?? '0' }}</hero-stat>
        <hero-stat label="总金额">{{ utils.formatter.money(detail.data?.totalAmount, { currency: 'USD' }) ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canSubmit" :icon="Position" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!canComplete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成</el-button>
        <el-button :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!canGenerateReceipts" :icon="DocumentAdd" :loading="isGeneratingReceipts" type="primary" @click="handleGenerateReceipts">生成收料单</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="基本信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing" :disabled="!detail.data?.$action?.update" :icon="Edit" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" type="success" @click="handleSave()">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Close" @click="handleCancelEdit()">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="pr-24" label-width="8em">
          <div class="grid grid-cols-4">
            <el-form-item label="进口单号">
              <span>{{ detail.data?.no ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="货物类型">
              <app-dict-render :dictionary="SysDictionary.GoodType" :value="detail.data?.goodType" text />
            </el-form-item>
            <el-form-item label="往来账户">
              <span>{{ detail.data?.companyVo?.shortName ?? '-' }}</span>
              <div v-if="detail.isEditing" class="text-xs text-gray-500 mt-1">往来账户不可修改</div>
            </el-form-item>
            <el-form-item label="状态">
              <app-dict-render :dictionary="SysDictionary.MaterialImportOrderStatus" :value="detail.data?.status" text />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item label="供应商">
              <span>{{ detail.data?.supplierVo?.shortName ?? '-' }}</span>
              <div v-if="detail.isEditing" class="text-xs text-gray-500 mt-1">供应商不可修改</div>
            </el-form-item>
            <el-form-item label="币种">
              <span>{{ detail.data?.currency ?? '-' }}</span>
              <div v-if="detail.isEditing" class="text-xs text-gray-500 mt-1">币种不可修改</div>
            </el-form-item>
            <el-form-item class="col-span-2" label="备注">
              <el-input v-if="detail.isEditing" v-model.trim="detail.data.remark" maxlength="200" placeholder="备注信息" show-word-limit />
              <span v-if="!detail.isEditing">{{ detail.data?.remark || '-' }}</span>
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <material-import-items
        v-if="detail.data?.id"
        :import-order="detail.data"
        @saved="load"
      />

      <app-panel  :icon="List" title="进口申报条目">
        <el-table :data="detail.data.importEntries" border height="300" show-overflow-tooltip>
          <el-table-column label="手册编号" width="120">
            <template #default="{ row }">
              <span class="font-semibold text-blue-600">{{ row.emlNo ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="商品序号" width="80" align="center">
            <template #default="{ row }">
              <span>{{ row.emlImgVo?.gdsSeqNo ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="商品名称" width="150" show-overflow-tooltip>
            <template #default="{ row }">
              <span>{{ row.emlImgVo?.gdsNm ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="商品编码" width="100">
            <template #default="{ row }">
              <span class="text-xs font-semibold">{{ row.emlImgVo?.gdeCd ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="规格型号" width="180" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="text-xs">{{ row.emlImgVo?.endprdGdsSpcfModelDesc ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="本次申报数量" width="100" align="right">
            <template #default="{ row }">
              <span class="font-semibold text-green-600">{{ row.bondedQty ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="申报总价" width="150" align="right">
            <template #default="{ row }">
              <div class="flex items-center justify-end space-x-1">
                <span class="font-semibold text-blue-600">{{ row.totalAmount ?? '-' }} {{ row.currency ?? '-' }}</span>
                <el-button v-if="canAdjustEntryAmount" :icon="Edit" size="small" type="primary" @click="handleAdjustEntryAmount(row)">调整</el-button>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="申报单价" width="120" align="right">
            <template #default="{ row }">
              <span class="font-semibold">{{ row.unitPrice ?? '-' }} {{ row.currency ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="计量单位" width="80" align="center">
            <template #default="{ row }">
              <span class="text-xs font-semibold">{{ row.emlImgVo?.dclUnit ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="备案数量" width="100" align="right">
            <template #default="{ row }">
              <span>{{ row.emlImgVo?.dclQty ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="已进口数量" width="100" align="right">
            <template #default="{ row }">
              <span>{{ row.emlImgVo?.impQty ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="可进口数量" width="100" align="right">
            <template #default="{ row }">
              <span class="text-green-600 font-semibold">{{ row.emlImgVo?.theorRemainImpQty ?? '-' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <!-- 调整申报总价对话框 -->
    <el-dialog v-model="adjustDialogVisible" title="调整申报总价" width="400">
      <el-form>
        <el-form-item label="申报总价">
          <el-input-number v-model="adjustAmount" :min="0" :precision="2" :step="0.01" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustDialogVisible = false">取消</el-button>
        <el-button :loading="isAdjustingAmount" type="primary" @click="handleSaveAdjustAmount">保存</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, Document, DocumentAdd, Edit, List, Position, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import materialImportOrderApi from '@/application/api/materialImportOrderApi.ts';
import type { MaterialImportOrderDto } from '@/application/model/dto/MaterialImportOrderDto';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import MaterialImportItems from '@/application/view/domain/shipment/MaterialImportItems.vue';
import utils from '@/framework/util/Utils.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: 'deleted'): void }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<MaterialImportOrderDto>();
const isDeleting = ref(false);
const isSubmitting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);
const isGeneratingReceipts = ref(false);

const canDelete = computed(() => !!detail.data?.$action?.delete);
const canSubmit = computed(() => !!detail.data?.$action?.submit);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canAdjustEntryAmount = computed(() => !!detail.data?.$action?.adjustEntryAmount);
const canGenerateReceipts = computed(() => !!detail.data?.$action?.generateReceipts);

const adjustDialogVisible = ref(false);
const adjustAmount = ref(0);
const currentAdjustEntry = ref<any>(null);
const isAdjustingAmount = ref(false);

async function load() {
  if (!props.id) return;
  try {
    detail.startLoading();
    const data = await materialImportOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
}

async function handleSave() {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await materialImportOrderApi.update(detail.data!.id!, detail.data!);
    detail.merge(saved);
    detail.endEdit();
    notifier.messageSuccess('已保存');
  } finally {
    detail.finishWriting();
  }
}

function handleCancelEdit() {
  detail.cancelEdit();
}

async function handleDelete() {
  if (!props.id || !canDelete.value) return;
  try {
    await notifier.messageConfirm('确认删除该进口单？删除后不可恢复。');
    isDeleting.value = true;
    await materialImportOrderApi.delete(props.id);
    notifier.messageSuccess('已删除');
    emits('deleted');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '删除失败');
  } finally {
    isDeleting.value = false;
  }
}

async function handleSubmit() {
  if (!props.id || !canSubmit.value) return;
  try {
    await notifier.messageConfirm('确认提交该进口单？提交后将移交给船务分配手册。');
    isSubmitting.value = true;
    const saved = await materialImportOrderApi.submit(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已提交');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '提交失败');
  } finally {
    isSubmitting.value = false;
  }
}

async function handleComplete() {
  if (!props.id || !canComplete.value) return;
  try {
    await notifier.messageConfirm('确认完成该进口单？完成后将锁定数据。');
    isCompleting.value = true;
    const saved = await materialImportOrderApi.complete(props.id);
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
    await notifier.messageConfirm('确认撤销该进口单？撤销后将回退到草稿状态。');
    isRevoking.value = true;
    const saved = await materialImportOrderApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已撤销');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '撤销失败');
  } finally {
    isRevoking.value = false;
  }
}

async function handleGenerateReceipts() {
  if (!props.id || !canGenerateReceipts.value) return;
  try {
    await notifier.messageConfirm('确定从当前进口单生成物料收料单？');
    isGeneratingReceipts.value = true;
    const result = await materialImportOrderApi.generateReceipts(props.id);
    notifier.messageSuccess(`已生成 ${result.length} 张收料单`);
  } catch (e) {
    notifier.messageError((e as Error)?.message || '生成失败');
  } finally {
    isGeneratingReceipts.value = false;
  }
}

function handleAdjustEntryAmount(entry: any) {
  currentAdjustEntry.value = entry;
  adjustAmount.value = entry.totalAmount || 0;
  adjustDialogVisible.value = true;
}

async function handleSaveAdjustAmount() {
  if (!currentAdjustEntry.value || !props.id) return;
  try {
    isAdjustingAmount.value = true;
    const saved = await materialImportOrderApi.updateImportEntryAmount(props.id, currentAdjustEntry.value.id, adjustAmount.value);
    load();
    adjustDialogVisible.value = false;
    notifier.messageSuccess('申报总价已调整');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '调整失败');
  } finally {
    isAdjustingAmount.value = false;
  }
}

onMounted(load);
</script>
