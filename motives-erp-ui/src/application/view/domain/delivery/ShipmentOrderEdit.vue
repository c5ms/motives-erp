<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customer?.shortName ?? detail.data?.customer?.name ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data?.goodType) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ShipmentOrderStatus" :value="detail.data?.status" text />
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button v-if="canSubmit" :icon="Check" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button v-if="canMarkBooked" :icon="Check" :loading="isMarkingBooked" type="primary" @click="handleMarkBooked">安排进舱</el-button>
        <el-button v-if="canMarkShipped" :icon="Check" :loading="isMarkingShipped" type="success" @click="handleMarkShipped">标记已发货</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2">
      <app-panel title="基本信息">
        <template #buttons>
          <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleSave">保存</el-button>
          <el-button v-if="detail.isEditing" :icon="Close" @click="handleCancelEdit">取消</el-button>
        </template>

        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="space-y-4 pr-24" label-width="8em">
          <fieldset class="border rounded p-4">
            <legend class="px-2 text-gray-600 font-medium">走货信息</legend>
            <div class="grid grid-cols-4 gap-x-4">
              <el-form-item label="客户" prop="customerId">
                <customer-select-v2 v-model="detail.data!.customerId" disabled />
              </el-form-item>
              <el-form-item label="货物类型" prop="goodType">
                <app-dict-select v-model="detail.data!.goodType" :dictionary="SysDictionary.DeliveryType" disabled />
              </el-form-item>
              <el-form-item label="走货发票号" prop="invoiceNo">
                <el-input v-model="detail.data!.invoiceNo" disabled />
              </el-form-item>
              <el-form-item label="走货船期" prop="deliveryDate">
                <el-date-picker v-model="detail.data!.deliveryDate" type="date" value-format="YYYY-MM-DD" />
              </el-form-item>
              <el-form-item label="收料工厂" prop="receiveFactoryId">
                <factory-select-v2 v-model="detail.data!.receiveFactoryId" disabled />
              </el-form-item>
            </div>
          </fieldset>

          <fieldset class="border rounded p-4">
            <legend class="px-2 text-gray-600 font-medium">订舱信息</legend>
            <div class="grid grid-cols-4 gap-x-4">
              <el-form-item label="进舱编号" prop="loadingNo">
                <el-input v-model="detail.data!.loadingNo" />
              </el-form-item>
              <el-form-item label="启运港" prop="portOfLoading">
                <app-dict-select v-model="detail.data!.portOfLoading" :dictionary="BizDictionary.Port" clearable />
              </el-form-item>
              <el-form-item label="目的港" prop="portOfDestination">
                <app-dict-select v-model="detail.data!.portOfDestination" :dictionary="BizDictionary.Port" clearable />
              </el-form-item>
              <el-form-item label="运输方式" prop="transportType">
                <app-dict-select v-model="detail.data!.transportType" :dictionary="SysDictionary.TransportType" clearable />
              </el-form-item>
              <el-form-item label="发货人" prop="shipper">
                <el-input v-model="detail.data!.shipper" />
              </el-form-item>
              <el-form-item label="收货人" prop="consignee">
                <el-input v-model="detail.data!.consignee" />
              </el-form-item>
              <el-form-item label="收货地址" prop="consigneeAddress">
                <el-input v-model="detail.data!.consigneeAddress" />
              </el-form-item>
              <el-form-item label="通知人" prop="notifier">
                <el-input v-model="detail.data!.notifier" />
              </el-form-item>
              <el-form-item label="装运联系人" prop="loadingContact">
                <el-input v-model="detail.data!.loadingContact" />
              </el-form-item>
              <el-form-item label="箱型" prop="containerType">
                <el-input v-model="detail.data!.containerType" />
              </el-form-item>
              <el-form-item label="箱量" prop="containerQuantity">
                <el-input-number v-model="detail.data!.containerQuantity" :min="0" controls-position="right" />
              </el-form-item>
              <el-form-item class="col-span-2" label="包装描述" prop="packingDescription">
                <el-input v-model="detail.data!.packingDescription" type="textarea" />
              </el-form-item>
              <el-form-item class="col-span-2" label="备注" prop="remark">
                <el-input v-model="detail.data!.remark" type="textarea" />
              </el-form-item>
            </div>
          </fieldset>
        </el-form>
      </app-panel>

      <shipment-order-goods v-if="detail.data?.id" :can-edit-estimated="canEditEstimatedGoods" :can-edit-actual="canEditActualGoods" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ShipmentOrderDto) => detail.merge(dto)" />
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
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import ShipmentOrderStatus from '@/application/model/enums/ShipmentOrderStatus.ts';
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

const canEdit = computed(() => detail.data?.status === ShipmentOrderStatus.DRAFT.name);
const canDelete = computed(() => detail.data?.status === ShipmentOrderStatus.DRAFT.name);
const canSubmit = computed(() => detail.data?.status === ShipmentOrderStatus.DRAFT.name);
const canEditEstimatedGoods = computed(() => detail.data?.status === ShipmentOrderStatus.DRAFT.name || detail.data?.status === ShipmentOrderStatus.PENDING_BOOKING.name);
const canEditActualGoods = computed(() => detail.data?.status === ShipmentOrderStatus.BOOKED.name);
const canMarkBooked = computed(() => detail.data?.status === ShipmentOrderStatus.PENDING_BOOKING.name);
const canMarkShipped = computed(() => detail.data?.status === ShipmentOrderStatus.BOOKED.name);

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

onMounted(load);
</script>
