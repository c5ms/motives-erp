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
          <app-dict-render :dictionary="SysDictionary.ShipmentOrderStatus" :value="detail.data?.status" text />
        </hero-stat>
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
        <el-button :disabled="!canMarkBooked" :icon="Check" :loading="isMarkingBooked" type="primary" @click="handleMarkBooked">安排进舱</el-button>
        <el-button :disabled="!canMarkShipped" :icon="Check" :loading="isMarkingShipped" type="success" @click="handleMarkShipped">标记已发货</el-button>
        <el-button :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2">
      <app-panel title="基本信息">
        <template #buttons>
          <el-button v-if="!detail.isEditing && (detail.data?.$action?.edit || detail.data?.$action?.editStockInfo)" :icon="Edit" @click="detail.startEdit()">编辑</el-button>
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
           <el-form-item label="走货发票号" prop="invoiceNo">
             <el-input v-model="detail.data!.invoiceNo" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="走货船期" prop="deliveryDate">
             <el-date-picker v-model="detail.data!.deliveryDate" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="付款方式" prop="paymentMethod">
             <app-dict-select v-model="detail.data!.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="贸易条款" prop="incoterms">
             <app-dict-select v-model="detail.data!.incoterms" :dictionary="SysDictionary.Incoterms" clearable :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="运输方式" prop="transportType">
             <app-dict-select v-model="detail.data!.transportType" :dictionary="SysDictionary.TransportType" clearable :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="目的港" prop="portOfDestination">
             <app-dict-select v-model="detail.data!.portOfDestination" :dictionary="BizDictionary.Port" clearable :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="品名中文" prop="productName">
             <el-input v-model="detail.data!.productName" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>
           <el-form-item label="品名外文" prop="productNameEn">
             <el-input v-model="detail.data!.productNameEn" :disabled="!detail.isEditing || !canEdit" />
           </el-form-item>

           <el-form-item label="收料工厂" prop="receiveFactoryId">
             <factory-select-v2 v-model="detail.data!.receiveFactoryId" :disabled="!detail.isEditing || !canEdit" />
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
             <el-date-picker v-model="detail.data!.warehouseDate" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEditStockInfo" />
           </el-form-item>
           <el-form-item label="装箱时间" prop="packingDate">
             <el-date-picker v-model="detail.data!.packingDate" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEditStockInfo" />
           </el-form-item>

         </div>

          <div class="grid grid-cols-4">
            <el-form-item label="箱型" prop="containerType">
              <el-input v-model="detail.data!.containerType" type="textarea" :rows="2" :disabled="!detail.isEditing || !canEdit" />
            </el-form-item>
            <el-form-item label="箱量" prop="containerQuantity">
              <el-input v-model="detail.data!.containerQuantity" type="textarea" :rows="2" :disabled="!detail.isEditing || !canEdit" />
            </el-form-item>
            <el-form-item label="备注" prop="remark" >
              <el-input v-model="detail.data!.remark" type="textarea" :rows="2" :disabled="!detail.isEditing || !canEdit" />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
          <el-form-item label="进舱编号" prop="loadingNo">
            <el-input v-model="detail.data!.loadingNo" :disabled="!detail.isEditing || !canEditStockInfo" />
          </el-form-item>
          <el-form-item label="启运港" prop="portOfLoading">
            <app-dict-select v-model="detail.data!.portOfLoading" :dictionary="BizDictionary.Port" clearable :disabled="!detail.isEditing || !canEditStockInfo" />
          </el-form-item>
          <el-form-item label="费用分摊方式" prop="feeAllocationMethod">
            <app-dict-select v-model="detail.data!.feeAllocationMethod" :dictionary="SysDictionary.FeeAllocationMethod" clearable :disabled="!detail.isEditing || !canEdit" />
          </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <shipment-order-goods v-if="detail.data?.id" :can-edit-estimated="canEditEstimatedGoods" :can-edit-actual="canEditActualGoods" :can-edit-stock-info="canEditStockInfo" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ShipmentOrderDto) => detail.merge(dto)" />

      <shipment-order-fees v-if="detail.data?.id" :order="detail.data" @updated="load" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, Edit, RefreshLeft } from '@element-plus/icons-vue';
import { ElMessageBox } from 'element-plus';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import ShipmentOrderGoods from '@/application/view/domain/delivery/ShipmentOrderGoods.vue';
import ShipmentOrderFees from '@/application/view/domain/delivery/ShipmentOrderFees.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<ShipmentOrderDto>();
const isDeleting = ref(false);
const isSubmitting = ref(false);
const isMarkingBooked = ref(false);
const isMarkingShipped = ref(false);
const isRevoking = ref(false);

const canEdit = computed(() => !!detail.data?.$action?.edit);
const canDelete = computed(() => !!detail.data?.$action?.delete);
const canSubmit = computed(() => !!detail.data?.$action?.submit);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canEditEstimatedGoods = computed(() => !!detail.data?.$action?.editEstimatedGoods);
const canEditActualGoods = computed(() => !!detail.data?.$action?.editActualGoods);
const canEditStockInfo = computed(() => !!detail.data?.$action?.editStockInfo);
const canMarkBooked = computed(() => !!detail.data?.$action?.markBooked);
const canMarkShipped = computed(() => !!detail.data?.$action?.markShipped);

const load = async () => {
  try {
    detail.startLoading();
    const data = await shipmentOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await shipmentOrderApi.save(detail.data!);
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
    await shipmentOrderApi.delete(props.id);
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
    const result = await shipmentOrderApi.submit(props.id);
    detail.merge(result);
    notifier.messageSuccess('提交成功');
  } finally {
    isSubmitting.value = false;
  }
};

const handleMarkBooked = async () => {
  const { value: loadingNo } = await ElMessageBox.prompt('请输入进舱编号', '安排进舱', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '进舱编号不能为空',
  });
  try {
    isMarkingBooked.value = true;
    const result = await shipmentOrderApi.markBooked(props.id, loadingNo);
    detail.merge(result);
    notifier.messageSuccess('安排进舱成功');
  } finally {
    isMarkingBooked.value = false;
  }
};

const handleMarkShipped = async () => {
  try {
    isMarkingShipped.value = true;
    const result = await shipmentOrderApi.markShipped(props.id);
    detail.merge(result);
    notifier.messageSuccess('标记已发货成功');
  } finally {
    isMarkingShipped.value = false;
  }
};

const handleRevoke = async () => {
  await notifier.messageConfirm('确定撤销？');
  try {
    isRevoking.value = true;
    const result = await shipmentOrderApi.revoke(props.id);
    detail.merge(result);
    notifier.messageSuccess('撤销成功');
  } finally {
    isRevoking.value = false;
  }
};

onMounted(load);
</script>
