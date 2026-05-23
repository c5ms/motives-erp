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
        <hero-stat label="状态">{{ SysDictionary.ShipmentOrderStatus.findLabel(detail.data?.status) }}</hero-stat>
        <hero-stat label="物流状态">{{ SysDictionary.ShipmentProgress.findLabel(detail.data?.shipmentProgress) }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="canMarkBooked" :icon="Check" :loading="isMarkingBooked" type="primary" @click="handleMarkBooked">标记已订舱</el-button>
        <el-button v-if="canMarkShipped" :icon="Check" :loading="isMarkingShipped" type="success" @click="handleMarkShipped">标记已发货</el-button>
        <el-button v-if="detail.data?.$action?.submit" :icon="Check" :loading="isSubmitting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="detail.data?.$action?.delete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2">
      <app-panel title="基本信息">
        <template #buttons>
          <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleSave">保存</el-button>
          <el-button v-if="detail.isEditing" :icon="Close" @click="detail.cancelEdit()">取消</el-button>
        </template>

        <el-form ref="requestFormRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4 pr-24" label-width="8em">
          <el-form-item label="进舱编号" prop="loadingNo">
            <el-input v-model="detail.data!.loadingNo" placeholder="进舱编号" />
          </el-form-item>
          <el-form-item label="收料工厂" prop="receiveFactoryId">
            <factory-select-v2 v-model="detail.data!.receiveFactoryId" placeholder="收料工厂" />
          </el-form-item>
          <el-form-item label="交付日期" prop="deliveryDate">
            <el-date-picker v-model="detail.data!.deliveryDate" placeholder="交付日期" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="启运港" prop="portOfLoading">
            <app-dict-select v-model="detail.data!.portOfLoading" :dictionary="BizDictionary.Port" clearable placeholder="启运港" />
          </el-form-item>
          <el-form-item label="目的港" prop="portOfDestination">
            <app-dict-select v-model="detail.data!.portOfDestination" :dictionary="BizDictionary.Port" clearable placeholder="目的港" />
          </el-form-item>
          <el-form-item label="运输方式" prop="transportType">
            <app-dict-select v-model="detail.data!.transportType" :dictionary="SysDictionary.TransportType" clearable placeholder="运输方式" />
          </el-form-item>
          <el-form-item label="发货人" prop="shipper">
            <el-input v-model="detail.data!.shipper" placeholder="发货人" />
          </el-form-item>
          <el-form-item label="收货人" prop="consignee">
            <el-input v-model="detail.data!.consignee" placeholder="收货人" />
          </el-form-item>
          <el-form-item label="收货地址" prop="consigneeAddress">
            <el-input v-model="detail.data!.consigneeAddress" placeholder="收货地址" />
          </el-form-item>
          <el-form-item label="通知人" prop="notifier">
            <el-input v-model="detail.data!.notifier" placeholder="通知人" />
          </el-form-item>
          <el-form-item label="装运联系人" prop="loadingContact">
            <el-input v-model="detail.data!.loadingContact" placeholder="装运联系人" />
          </el-form-item>
          <el-form-item label="箱型" prop="containerType">
            <el-input v-model="detail.data!.containerType" placeholder="箱型" />
          </el-form-item>
          <el-form-item label="箱量" prop="containerQuantity">
            <el-input-number v-model="detail.data!.containerQuantity" :min="0" controls-position="right" placeholder="箱量" />
          </el-form-item>
          <el-form-item label="包装描述" prop="packingDescription">
            <el-input v-model="detail.data!.packingDescription" placeholder="包装描述" type="textarea" />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model="detail.data!.remark" placeholder="备注" type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>

      <shipment-order-goods v-if="detail.data?.id" :can-edit="canEditGoods" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ShipmentOrderDto) => detail.merge(dto)" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, Edit, RefreshLeft } from '@element-plus/icons-vue';
import { get } from '@vueuse/core';
import type { FormInstance } from 'element-plus';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';

import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import ShipmentOrderGoods from '@/application/view/domain/delivery/ShipmentOrderGoods.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: 'deleted'): void; (e: 'back'): void }>();

const detail = useDataDetail<ShipmentOrderDto>();
const requestFormRef = useTemplateRef<FormInstance>('requestFormRef');
const isSubmitting = ref(false);
const isRevoking = ref(false);
const isDeleting = ref(false);
const isMarkingBooked = ref(false);
const isMarkingShipped = ref(false);

const canEditGoods = computed(() => detail.data?.$action?.edit ?? false);

const canMarkBooked = computed(() => detail.data?.status === 'EFFECTIVE' && detail.data?.shipmentProgress === 'PENDING');

const canMarkShipped = computed(() => detail.data?.shipmentProgress === 'ONGOING');

const loadOrder = async () => {
  try {
    detail.startLoading();
    const data = await shipmentOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await get(requestFormRef)?.validate();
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

const handleSubmit = async () => {
  try {
    isSubmitting.value = true;
    await notifier.messageConfirm('确定要提交该出运单吗？');
    const saved = await shipmentOrderApi.submit(props.id);
    detail.merge(saved);
    notifier.messageSuccess('提交成功');
  } finally {
    isSubmitting.value = false;
  }
};

const handleRevoke = async () => {
  try {
    isRevoking.value = true;
    await notifier.messageConfirm('确定要撤销该出运单吗？');
    const saved = await shipmentOrderApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess('撤销成功');
  } finally {
    isRevoking.value = false;
  }
};

const handleDelete = async () => {
  try {
    isDeleting.value = true;
    await notifier.messageConfirm('确定要删除该出运单吗？删除后无法恢复。');
    await shipmentOrderApi.delete(props.id);
    notifier.messageSuccess('删除成功');
    emits('deleted');
  } finally {
    isDeleting.value = false;
  }
};

const handleMarkBooked = async () => {
  isMarkingBooked.value = true;
  try {
    const result = await shipmentOrderApi.markBooked(props.id);
    detail.merge(result);
    notifier.notifySuccess('标记已订舱成功');
  } catch (error) {
    notifier.notifyError('标记已订舱失败');
  } finally {
    isMarkingBooked.value = false;
  }
};

const handleMarkShipped = async () => {
  isMarkingShipped.value = true;
  try {
    const result = await shipmentOrderApi.markShipped(props.id);
    detail.merge(result);
    notifier.notifySuccess('标记已发货成功');
  } catch (error) {
    notifier.notifyError('标记已发货失败');
  } finally {
    isMarkingShipped.value = false;
  }
};

onMounted(loadOrder);
</script>
