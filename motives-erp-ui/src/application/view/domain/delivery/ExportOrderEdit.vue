<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data?.deliveryType) }}</span>
          <span>·</span>
          <span>{{ detail.data.seller?.shortName }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">{{ SysDictionary.ExportOrderStatus.findLabel(detail.data?.status) }}</hero-stat>
        <hero-stat label="总毛重">{{ detail.data?.totalGrossWeight ?? 0 }}</hero-stat>
        <hero-stat label="总净重">{{ detail.data?.totalNetWeight ?? 0 }}</hero-stat>
        <hero-stat label="总纸箱">{{ detail.data?.totalCarton ?? 0 }}</hero-stat>
        <hero-stat label="总体积">{{ detail.data?.totalVolume ?? 0 }}</hero-stat>
        <hero-stat label="总价值">{{ utils.formatter.money(detail.data?.totalValue, { currency: 'USD' }) ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!canComplete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成</el-button>
        <el-button :disabled="!canCancel" :icon="Close" :loading="isCancelling" type="danger" @click="handleCancel">退单</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="出口需求">
        <el-form class="pr-24" label-width="8em">
          <div class="grid grid-cols-4">
            <el-form-item label="货物类型">
              <app-dict-render :dictionary="SysDictionary.DeliveryType" :value="detail.data?.deliveryType" text />
            </el-form-item>
            <el-form-item label="卖方账户">
              <span>{{ detail.data?.seller?.shortName ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="启运港">
              <app-dict-render v-if="detail.data?.portOfLoading" :dictionary="BizDictionary.Port" :value="detail.data?.portOfLoading" text />
              <span v-else>-</span>
            </el-form-item>
            <el-form-item label="目的港">
              <app-dict-render v-if="detail.data?.portOfDestination" :dictionary="BizDictionary.Port" :value="detail.data?.portOfDestination" text />
              <span v-else>-</span>
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item label="买方类型">
              <app-dict-render :dictionary="SysDictionary.BuyerType" :value="detail.data?.buyerType" text />
            </el-form-item>
            <el-form-item v-if="detail.data?.buyerType === 'CUSTOMER'" label="买方客户">
              <span>{{ detail.data?.buyerCustomerVo?.shortName ?? detail.data?.buyerCustomerVo?.name ?? '-' }}</span>
            </el-form-item>
            <el-form-item v-if="detail.data?.buyerType === 'COMPANY'" label="买方账户">
              <span>{{ detail.data?.buyerCompanyVo?.shortName ?? '-' }}</span>
            </el-form-item>
            <el-form-item v-if="detail.data?.buyerType === 'FACTORY'" label="买方工厂">
              <span>{{ detail.data?.buyerFactoryVo?.name ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="最终客户">
              <span>{{ detail.data?.finalCustomerVo?.shortName ?? detail.data?.finalCustomerVo?.name ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="价格条款">
              <app-dict-render :dictionary="SysDictionary.Incoterms" :value="detail.data?.incoterms" text />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item label="发票号">
              <span>{{ detail.data?.invoiceNo ?? '-' }}</span>
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <app-panel :icon="Document" title="受理信息">
        <template #buttons>
          <el-button v-if="canEditWarehouseFields && !isEditingWarehouseFields" :icon="Edit" @click="startEditWarehouseFields()">编辑</el-button>
          <el-button v-if="isEditingWarehouseFields" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleSaveWarehouseFields">保存</el-button>
          <el-button v-if="isEditingWarehouseFields" :icon="Close" @click="cancelEditWarehouseFields()">取消</el-button>
        </template>
        <el-form :model="detail.data" class="pr-24" label-width="8em">
          <div class="grid grid-cols-4">
            <el-form-item label="出口日期" prop="exportDate">
              <el-date-picker v-model="detail.data!.exportDate" type="date" value-format="YYYY-MM-DD" :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="申报海关" prop="customMaster">
              <app-dict-select v-model="detail.data!.customMaster" :dictionary="BizDictionary.Customs" clearable :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="进出境海关" prop="ieCustom">
              <app-dict-select v-model="detail.data!.ieCustom" :dictionary="BizDictionary.Customs" clearable :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="启运国" prop="departureCountry">
              <app-dict-select v-model="detail.data!.departureCountry" :dictionary="BizDictionary.Country" clearable :disabled="!isEditingWarehouseFields" />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item label="目的国" prop="destinationCountry">
              <app-dict-select v-model="detail.data!.destinationCountry" :dictionary="BizDictionary.Country" clearable :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="贸易国" prop="tradeCountry">
              <app-dict-select v-model="detail.data!.tradeCountry" :dictionary="BizDictionary.Country" clearable :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="监管方式" prop="tradeMode">
              <el-input v-model="detail.data!.tradeMode" :disabled="!isEditingWarehouseFields" placeholder="如0110" />
            </el-form-item>
            <el-form-item label="征免性质" prop="exemptionNature">
              <el-input v-model="detail.data!.exemptionNature" :disabled="!isEditingWarehouseFields" placeholder="如101" />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item class="col-span-4" label="备注" prop="remark">
              <el-input v-model="detail.data!.remark" :rows="2" type="textarea" :disabled="!isEditingWarehouseFields" />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <export-order-bulks v-if="detail.data?.id && detail.data?.deliveryType === 'BULK'" :can-edit="canEditWarehouseFields" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ExportOrderDto) => detail.merge(dto)" />
      <export-order-materials v-if="detail.data?.id && detail.data?.deliveryType === 'MATERIAL'" :can-edit="canEditWarehouseFields" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ExportOrderDto) => detail.merge(dto)" />

      <export-order-material-elements v-if="detail.data?.id && detail.data?.deliveryType === 'MATERIAL'" :order="detail.data" @saved="load" />

      <export-order-documents v-if="detail.data?.id" :order-id="detail.data.id" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { Check, Close, Delete, Document, Edit, RefreshLeft } from '@element-plus/icons-vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import ExportOrderBulks from '@/application/view/domain/delivery/ExportOrderBulks.vue';
import ExportOrderMaterials from '@/application/view/domain/delivery/ExportOrderMaterials.vue';
import ExportOrderMaterialElements from '@/application/view/domain/delivery/ExportOrderMaterialElements.vue';
import ExportOrderDocuments from '@/application/view/domain/delivery/ExportOrderDocuments.vue';

import utils from '@/framework/util/Utils.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: 'deleted'): void; (e: 'back'): void }>();

const detail = useDataDetail<ExportOrderDto>();
const isDeleting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);
const isCancelling = ref(false);
const isEditingWarehouseFields = ref(false);

const canDelete = computed(() => !!detail.data?.$action?.delete);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canEditWarehouseFields = computed(() => !!detail.data?.$action?.editWarehouseFields);
const canCancel = computed(() => !!detail.data?.$action?.cancel);

async function load() {
  if (!props.id) return;
  try {
    detail.startLoading();
    const data = await exportOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
}

function handleBack() {
  emits('back');
}

function startEditWarehouseFields() {
  isEditingWarehouseFields.value = true;
}

function cancelEditWarehouseFields() {
  isEditingWarehouseFields.value = false;
  load();
}

async function handleSaveWarehouseFields() {
  try {
    detail.startWriting();
    const dto = { ...detail.data };
    delete (dto as Record<string, unknown>).bulks;
    const saved = await exportOrderApi.save(dto);
    detail.merge(saved);
    isEditingWarehouseFields.value = false;
    notifier.messageSuccess('保存成功');
  } finally {
    detail.finishWriting();
  }
}

async function handleDelete() {
  if (!props.id || !canDelete.value) return;
  try {
    await notifier.messageConfirm('确认删除该出口单？删除后不可恢复。');
    isDeleting.value = true;
    await exportOrderApi.delete(props.id);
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
    await notifier.messageConfirm('确认完成该出口单？完成后将不可编辑。');
    isCompleting.value = true;
    const saved = await exportOrderApi.completeCustoms(props.id);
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
    await notifier.messageConfirm('确认撤销该出口单？撤销后将回退到待处理状态。');
    isRevoking.value = true;
    const saved = await exportOrderApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已撤销');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '撤销失败');
  } finally {
    isRevoking.value = false;
  }
};

async function handleCancel() {
  if (!props.id) return;
  try {
    await notifier.messageConfirm('确认退单？退单后出货单将可重新编辑。');
    isCancelling.value = true;
    await exportOrderApi.cancel(props.id);
    notifier.messageSuccess('已退单');
    await load();
  } catch (e) {
    notifier.messageError((e as Error)?.message || '退单失败');
  } finally {
    isCancelling.value = false;
  }
}

onMounted(load);
</script>
