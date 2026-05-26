<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data?.deliveryType) }}</span>
          <span>·</span>
          <span>{{ detail.data?.customerVo?.shortName ?? detail.data?.customerVo?.name ?? '-' }}</span>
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
        <el-button :disabled="detail.isEditing || !canSubmit" :icon="Upload" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button :disabled="detail.isEditing || !canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="canCompleteCustoms" :icon="CircleCheck" :loading="isCompleting" type="success" @click="handleCompleteCustoms">完成报关</el-button>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="出货单信息">
        <el-descriptions v-if="detail.data?.shipmentOrderVo" :column="4" border label-width="8em">
          <el-descriptions-item label="出货单号">{{ detail.data.shipmentOrderVo.no }}</el-descriptions-item>
          <el-descriptions-item label="发票号">{{ detail.data.shipmentOrderVo.invoiceNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="走货船期">{{ detail.data.shipmentOrderVo.deliveryDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="卖方">{{ detail.data.shipmentOrderVo.companyVo?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="买方">{{ getBuyerName(detail.data.shipmentOrderVo) || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div v-else class="text-gray-400 py-4 text-center">未关联出货单</div>
      </app-panel>

      <app-panel :icon="Document" title="订舱单物流信息">
        <el-descriptions v-if="detail.data?.shipmentOrderVo?.bookingVo" :column="4" border label-width="8em">
          <el-descriptions-item label="订舱单号">
            <router-link :to="{ name: 'ShipmentBookingEdit', params: { id: detail.data.shipmentOrderVo.bookingVo.id } }">
              {{ detail.data.shipmentOrderVo.bookingVo.no }}
            </router-link>
          </el-descriptions-item>
          <el-descriptions-item label="订舱状态">
            <app-dict-render v-if="detail.data.shipmentOrderVo.bookingVo.status" :dictionary="SysDictionary.ShipmentBookingStatus" :value="detail.data.shipmentOrderVo.bookingVo.status" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="启运港">
            <app-dict-render v-if="detail.data.shipmentOrderVo.bookingVo.portOfLoading" :dictionary="BizDictionary.Port" :value="detail.data.shipmentOrderVo.bookingVo.portOfLoading" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="目的港">
            <app-dict-render v-if="detail.data.shipmentOrderVo.bookingVo.portOfDestination" :dictionary="BizDictionary.Port" :value="detail.data.shipmentOrderVo.bookingVo.portOfDestination" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="运输方式">
            <app-dict-render v-if="detail.data.shipmentOrderVo.bookingVo.transportType" :dictionary="SysDictionary.TransportType" :value="detail.data.shipmentOrderVo.bookingVo.transportType" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="箱型">{{ detail.data.shipmentOrderVo.bookingVo.containerType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="箱量">{{ detail.data.shipmentOrderVo.bookingVo.containerQuantity ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="到仓日期">{{ detail.data.shipmentOrderVo.bookingVo.warehouseDate || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div v-else class="text-gray-400 py-4 text-center">未关联订舱单</div>
      </app-panel>

      <app-panel :icon="Document" title="出口信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSaveOrder">保存</el-button>
            <el-button v-if="!detail.isEditing || !canEdit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>
        <el-form ref="requestFormRef" :disabled="formDisabled" :model="detail.data" class="grid grid-cols-4 pr-24" label-width="8em">
          <el-form-item label="往来账户" prop="sellerId">
            <company-select v-model="detail.data!.sellerId" />
          </el-form-item>
          <el-form-item label="买方" prop="buyerId">
            <company-select v-model="detail.data!.buyerId" />
          </el-form-item>
          <el-form-item label="价格条款" prop="incoterms">
            <app-dict-select v-model="detail.data!.incoterms" :dictionary="SysDictionary.Incoterms" clearable />
          </el-form-item>
          <el-form-item label="申报地海关" prop="customMaster">
            <app-dict-select v-model="detail.data!.customMaster" :dictionary="BizDictionary.Customs" clearable />
          </el-form-item>
          <el-form-item label="进出境海关" prop="ieCustom">
            <app-dict-select v-model="detail.data!.ieCustom" :dictionary="BizDictionary.Customs" clearable />
          </el-form-item>
          <el-form-item label="启运国" prop="departureCountry">
            <app-dict-select v-model="detail.data!.departureCountry" :dictionary="BizDictionary.Country" clearable />
          </el-form-item>
          <el-form-item label="目的国" prop="destinationCountry">
            <app-dict-select v-model="detail.data!.destinationCountry" :dictionary="BizDictionary.Country" clearable />
          </el-form-item>
          <el-form-item label="报关日期" prop="customsDate">
            <el-date-picker v-model="detail.data!.customsDate" format="YYYY-MM-DD" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item class="col-span-4" label="备注" prop="remark">
            <el-input v-model="detail.data!.remark" :rows="2" type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>

      <export-order-bulks v-if="detail.data?.id && detail.data?.deliveryType === 'BULK'" :can-edit="canEdit" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ExportOrderDto) => detail.merge(dto)" />
      <export-order-materials v-if="detail.data?.id && detail.data?.deliveryType === 'MATERIAL'" :can-edit="canEdit" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ExportOrderDto) => detail.merge(dto)" />

      <export-order-material-elements v-if="detail.data?.id && detail.data?.deliveryType === 'MATERIAL'" :order="detail.data" @saved="load" />
      <export-order-bulk-customs-info v-if="detail.data?.id && detail.data?.deliveryType === 'BULK'" :order="detail.data" @saved="load" />

      <export-order-documents v-if="detail.data?.id" :order-id="detail.data.id" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Back, Check, CircleCheck, Delete, Document, Edit, RefreshLeft, Upload } from '@element-plus/icons-vue';
import { get } from '@vueuse/core';
import type { FormInstance } from 'element-plus';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import ExportOrderStatus from '@/application/model/enums/ExportOrderStatus';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import ExportOrderService from '@/application/service/ExportOrderService.ts';
import ExportOrderBulks from '@/application/view/domain/delivery/ExportOrderBulks.vue';
import ExportOrderMaterials from '@/application/view/domain/delivery/ExportOrderMaterials.vue';
import ExportOrderMaterialElements from '@/application/view/domain/delivery/ExportOrderMaterialElements.vue';
import ExportOrderBulkCustomsInfo from '@/application/view/domain/delivery/ExportOrderBulkCustomsInfo.vue';
import ExportOrderDocuments from '@/application/view/domain/delivery/ExportOrderDocuments.vue';

import utils from '@/framework/util/Utils.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: 'deleted'): void; (e: 'back'): void }>();

const detail = useDataDetail<ExportOrderDto>();
const requestFormRef = useTemplateRef<FormInstance>('requestFormRef');
const isSubmitting = ref(false);
const isRevoking = ref(false);
const isDeleting = ref(false);
const isCompleting = ref(false);

const formDisabled = computed(() => !detail.isEditing);

const canEdit = computed(() => ExportOrderService.canEdit(detail.data));
const canDelete = computed(() => ExportOrderService.canDelete(detail.data));
const canSubmit = computed(() => ExportOrderService.canSubmit(detail.data));
const canRevoke = computed(() => ExportOrderService.canRevoke(detail.data));
const canCompleteCustoms = computed(() => detail.data?.status === ExportOrderStatus.SUBMITTED.name);

function getBuyerName(vo: any): string {
  if (!vo) return '';
  if (vo.buyerType === 'CUSTOMER') return vo.buyerCustomerVo?.shortName || '';
  if (vo.buyerType === 'COMPANY') return vo.buyerCompanyVo?.shortName || '';
  if (vo.buyerType === 'FACTORY') return vo.buyerFactoryVo?.name || '';
  return '';
}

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

function handleCancelEdit() {
  detail.cancelEdit();
  get(requestFormRef)?.clearValidate();
}

async function handleSaveOrder() {
  try {
    await get(requestFormRef)?.validate();
    detail.startWriting();
    const dto = { ...detail.data };
    delete (dto as Record<string, unknown>).bulks;
    const saved = await exportOrderApi.save(dto);
    detail.merge(saved);
    detail.endEdit();
    get(requestFormRef)?.clearValidate();
    notifier.messageSuccess('已保存');
  } finally {
    detail.finishWriting();
  }
}

async function handleSubmit() {
  if (!props.id || !ExportOrderService.canSubmit(detail.data)) return;
  try {
    await notifier.messageConfirm('确认提交该出口单？提交后将变为待受理状态。');
    isSubmitting.value = true;
    const saved = await exportOrderApi.submit(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已提交');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '提交失败');
  } finally {
    isSubmitting.value = false;
  }
}

async function handleRevoke() {
  if (!props.id || !ExportOrderService.canRevoke(detail.data)) return;
  try {
    await notifier.messageConfirm('确认撤销该出口单？撤销后变为草稿可继续编辑。');
    isRevoking.value = true;
    const saved = await exportOrderApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已撤销');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '撤销失败');
  } finally {
    isRevoking.value = false;
  }
}

async function handleDelete() {
  if (!props.id || !ExportOrderService.canDelete(detail.data)) return;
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

async function handleCompleteCustoms() {
  if (!props.id || !canCompleteCustoms.value) return;
  try {
    await notifier.messageConfirm('确认完成报关？完成后将更新报关状态。');
    isCompleting.value = true;
    const saved = await exportOrderApi.completeCustoms(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已完成报关');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '完成报关失败');
  } finally {
    isCompleting.value = false;
  }
}

onMounted(load);
</script>