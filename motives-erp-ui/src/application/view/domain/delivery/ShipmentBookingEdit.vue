<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customerVo?.shortName ?? detail.data?.customerVo?.name ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data?.goodType) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ShipmentBookingStatus" :value="detail.data?.status" text />
        </hero-stat>
        <hero-stat label="关联出运单数">{{ detail.data?.shipmentOrders?.length ?? 0 }}</hero-stat>
        <hero-stat label="预计件数">{{ detail.data?.totalEstimatedQty ?? '-' }}</hero-stat>
        <hero-stat label="预计重量">{{ detail.data?.totalEstimatedWeight ?? '-' }} KG</hero-stat>
        <hero-stat label="预计体积">{{ detail.data?.totalEstimatedVolume ?? '-' }} CBM</hero-stat>
        <hero-stat label="实际件数">{{ detail.data?.totalActualQty ?? '-' }}</hero-stat>
        <hero-stat label="实际重量">{{ detail.data?.totalActualWeight ?? '-' }} KG</hero-stat>
        <hero-stat label="实际体积">{{ detail.data?.totalActualVolume ?? '-' }} CBM</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canSubmit" :icon="Check" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!canAccept" :icon="Check" :loading="isAccepting" type="primary" @click="handleAccept">受理</el-button>
        <el-button :disabled="!canComplete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成订舱</el-button>
        <el-button :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2">
      <app-panel title="基本信息">
        <template #buttons>
          <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleSave">保存</el-button>
          <el-button v-if="detail.isEditing" :icon="Close" @click="handleCancelEdit">取消</el-button>
        </template>

        <el-form ref="formRef" :model="detail.data" class="pr-24" label-width="8em">
         <div class="grid grid-cols-4">
           <el-form-item label="客户" prop="customerId">
             <customer-select-v2 v-model="detail.data!.customerId" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="货物类型" prop="goodType">
             <app-dict-select v-model="detail.data!.goodType" :dictionary="SysDictionary.DeliveryType" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="品名中文" prop="productName">
             <el-input v-model="detail.data!.productName" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="品名外文" prop="productNameEn">
             <el-input v-model="detail.data!.productNameEn" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="发票号" prop="invoiceNos" class="col-span-2">
             <el-input v-model="invoiceNosDisplay" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="运输方式" prop="transportType">
             <app-dict-select v-model="detail.data!.transportType" :dictionary="SysDictionary.TransportType" clearable :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="启运港" prop="portOfLoading">
             <app-dict-select v-model="detail.data!.portOfLoading" :dictionary="BizDictionary.Port" clearable :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="目的港" prop="portOfDestination">
             <app-dict-select v-model="detail.data!.portOfDestination" :dictionary="BizDictionary.Port" clearable :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>

           <el-form-item label="收货方类型" prop="consigneeType">
             <app-dict-select v-model="detail.data!.consigneeType" :dictionary="SysDictionary.ConsigneeType" clearable :disabled="!detail.isEditing || !canEdit" @change="handleConsigneeTypeChange" />
           </el-form-item>
           <el-form-item v-if="detail.data?.consigneeType === 'CUSTOMER'" label="收货客户" prop="consigneeCustomerId">
             <customer-select-v2 v-model="detail.data!.consigneeCustomerId" :disabled="!detail.isEditing || !canEdit" @change="handleConsigneeCustomerChange" />
           </el-form-item>
           <el-form-item v-if="detail.data?.consigneeType === 'FACTORY'" label="收货工厂" prop="consigneeFactoryId">
             <factory-select-v2 v-model="detail.data!.consigneeFactoryId" :disabled="!detail.isEditing || !canEdit" @change="handleConsigneeFactoryChange" />
           </el-form-item>
           <el-form-item label="收货人" prop="consignee">
             <el-input v-model="detail.data!.consignee" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="收货人外文" prop="consigneeEn">
             <el-input v-model="detail.data!.consigneeEn" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="收货地址" prop="consigneeAddress" class="col-span-2">
             <el-input v-model="detail.data!.consigneeAddress" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="通知人" prop="notifier">
             <el-input v-model="detail.data!.notifier" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="装运联系人" prop="loadingContact">
             <el-input v-model="detail.data!.loadingContact" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>

           <el-form-item label="到仓日期" prop="warehouseDate">
             <el-date-picker v-model="detail.data!.warehouseDate" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="交货日期" prop="deliveryDate">
             <el-date-picker v-model="detail.data!.deliveryDate" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="装箱时间" prop="packingDate">
             <el-date-picker v-model="detail.data!.packingDate" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>

           <el-form-item label="箱型" prop="containerType">
             <el-input v-model="detail.data!.containerType" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="箱量" prop="containerQuantity">
             <el-input-number v-model="detail.data!.containerQuantity" :min="0" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="费用分摊方式" prop="feeAllocationMethod">
             <app-dict-select v-model="detail.data!.feeAllocationMethod" :dictionary="SysDictionary.FeeAllocationMethod" clearable :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="备注" prop="remark" class="col-span-2">
             <el-input v-model="detail.data!.remark" type="textarea" :rows="2" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
         </div>
        </el-form>
      </app-panel>

      <shipment-booking-orders v-if="detail.data?.id" :booking="detail.data" :can-edit="canLinkShipmentOrders" @changed="load" />

      <shipment-booking-fees v-if="detail.data?.id" :booking="detail.data" @updated="load" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, Edit, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import ShipmentBookingFees from '@/application/view/domain/delivery/ShipmentBookingFees.vue';
import ShipmentBookingOrders from '@/application/view/domain/delivery/ShipmentBookingOrders.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<ShipmentBookingDto>();
const isDeleting = ref(false);
const isSubmitting = ref(false);
const isAccepting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);

const canEdit = computed(() => !!detail.data?.$action?.edit);
const canDelete = computed(() => !!detail.data?.$action?.delete);
const canSubmit = computed(() => !!detail.data?.$action?.submit);
const canAccept = computed(() => !!detail.data?.$action?.accept);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canLinkShipmentOrders = computed(() => !!detail.data?.$action?.linkShipmentOrders);

const isNewBooking = computed(() => !detail.data?.id);

const invoiceNosDisplay = computed({
  get: () => detail.data?.invoiceNos?.join(', ') ?? '',
  set: (val: string) => {
    if (detail.data) {
      detail.data.invoiceNos = val ? val.split(',').map(s => s.trim()).filter(s => s) : [];
    }
  },
});

const load = async () => {
  try {
    detail.startLoading();
    const data = await shipmentBookingApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await shipmentBookingApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    notifier.messageSuccess('保存成功');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
};

const handleDelete = async () => {
  await notifier.messageConfirm('确定删除？');
  try {
    isDeleting.value = true;
    await shipmentBookingApi.delete(props.id);
    notifier.messageSuccess('删除成功');
    emit('deleted');
  } finally {
    isDeleting.value = false;
  }
};

const handleSubmit = async () => {
  await notifier.messageConfirm('确定提交？');
  try {
    isSubmitting.value = true;
    const result = await shipmentBookingApi.submit(props.id);
    detail.merge(result);
    notifier.messageSuccess('提交成功');
  } finally {
    isSubmitting.value = false;
  }
};

const handleAccept = async () => {
  await notifier.messageConfirm('确定受理？');
  try {
    isAccepting.value = true;
    const result = await shipmentBookingApi.accept(props.id);
    detail.merge(result);
    notifier.messageSuccess('受理成功');
  } finally {
    isAccepting.value = false;
  }
};

const handleComplete = async () => {
  await notifier.messageConfirm('确定完成订舱？');
  try {
    isCompleting.value = true;
    const result = await shipmentBookingApi.complete(props.id);
    detail.merge(result);
    notifier.messageSuccess('订舱完成');
  } finally {
    isCompleting.value = false;
  }
};

const handleRevoke = async () => {
  await notifier.messageConfirm('确定撤销？');
  try {
    isRevoking.value = true;
    const result = await shipmentBookingApi.revoke(props.id);
    detail.merge(result);
    notifier.messageSuccess('撤销成功');
  } finally {
    isRevoking.value = false;
  }
};

const handleConsigneeTypeChange = () => {
  if (!detail.data) return;
  detail.data.consigneeCustomerId = undefined;
  detail.data.consigneeCustomerVo = undefined;
  detail.data.consigneeFactoryId = undefined;
  detail.data.consigneeFactoryVo = undefined;
};

const handleConsigneeCustomerChange = (customerId: number | undefined) => {
  if (!detail.data || !isNewBooking.value) return;
  const customer = detail.data.consigneeCustomerVo;
  if (customer) {
    detail.data.consignee = customer.name ?? '';
    detail.data.consigneeEn = customer.nameEn ?? '';
    detail.data.consigneeAddress = customer.address ?? '';
  }
};

const handleConsigneeFactoryChange = (factoryId: number | undefined) => {
  if (!detail.data || !isNewBooking.value) return;
  const factory = detail.data.consigneeFactoryVo;
  if (factory) {
    detail.data.consignee = factory.name ?? '';
    detail.data.consigneeEn = factory.nameEn ?? '';
    detail.data.consigneeAddress = factory.address ?? '';
  }
};

onMounted(load);
</script>
