<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header>
      <template #title>
        <span>{{ detail.data?.sampleOrder?.no ?? '打样排产' }}</span>
      </template>
      <template #meta>{{ detail.data?.sampleOrder?.customer?.shortName ?? '-' }} · {{ detail.data?.sampleOrder?.style?.bulkStyleNo ?? '-' }} · {{ detail.data?.sampleOrder?.style?.styleName ?? '-' }}</template>
      <template #stats>
        <hero-stat label="件数">{{ detail.data?.sampleOrder?.totalQuantity ?? 0 }}</hero-stat>
        <hero-stat label="已生产数">{{ detail.data?.producedQuantity ?? 0 }}</hero-stat>
        <hero-stat label="收费">{{ utils.formatter.money(detail.data?.sampleOrder?.totalChargeAmount, { currency: detail.data?.sampleOrder?.chargeCurrency }) ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="SampleProductionScheduleService.canStartReceiving(detail.data!)" :icon="Download" :loading="detail.isWriting" type="primary" @click="handleStartReceiving">开始收料</el-button>
        <el-button v-if="SampleProductionScheduleService.canConfirmReceive(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleConfirmReceive">确认收料</el-button>
        <el-button v-if="SampleProductionScheduleService.canStartProduction(detail.data!)" :icon="Promotion" :loading="detail.isWriting" type="warning" @click="handleStartProduction">开始生产</el-button>
        <el-button v-if="SampleProductionScheduleService.canQualityCheck(detail.data!)" :icon="Search" :loading="detail.isWriting" type="info" @click="handleQualityCheck">质检</el-button>
        <el-button v-if="SampleProductionScheduleService.canComplete(detail.data!)" :icon="CircleCheck" :loading="detail.isWriting" type="success" @click="handleComplete">完成</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel title="打样单信息">
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="打样单号">{{ detail.data?.sampleOrder?.no ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ detail.data?.sampleOrder?.customer?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="大货款号">{{ detail.data?.sampleOrder?.style?.bulkStyleNo ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款式名称">{{ detail.data?.sampleOrder?.style?.styleName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款式季节">{{ detail.data?.sampleOrder?.style?.styleSeason ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款式年份">{{ detail.data?.sampleOrder?.style?.styleYear ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="打样单交期">{{ detail.data?.sampleOrder?.deliveryDate ? utils.formatter.date(detail.data.sampleOrder.deliveryDate, SystemConsts.format_date) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="已生产数">{{ detail.data?.producedQuantity ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="打样单类型">
            <app-dict-render :dictionary="SysDictionary.SampleOrderType" :value="detail.data?.sampleOrder?.type" />
          </el-descriptions-item>
          <el-descriptions-item :span="2" label="客户要求">{{ detail.data?.sampleOrder?.requirement ?? '-' }}</el-descriptions-item>
          <el-descriptions-item :span="2" label="备注">{{ detail.data?.sampleOrder?.remark ?? '-' }}</el-descriptions-item>
        </el-descriptions>
        <el-table v-if="displayItems.length > 0" :data="displayItems" border class="mt-2" size="small">
          <el-table-column label="#" type="index" width="50" />
          <el-table-column label="颜色" prop="color" width="100" />
          <el-table-column label="尺码" prop="size" width="80" />
          <el-table-column align="right" label="数量" prop="quantity" width="80" />
          <el-table-column label="描述" min-width="120" prop="description" />
        </el-table>
      </app-panel>

      <app-panel title="排产">
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Calendar" :loading="detail.isWriting" type="success" @click="handleSchedule">排产</el-button>
          <el-button v-if="!detail.isEditing && SampleProductionScheduleService.canEdit(detail.data!)" :icon="Edit" type="primary" @click="detail.startEdit()">修改</el-button>
          <el-button v-if="detail.isEditing" :icon="Back" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-2 gap-x-8" label-width="8em">
          <el-form-item :rules="[{ required: true, message: '请选择加工厂' }]" label="加工厂" prop="factoryId">
            <factory-select-v2 v-model="detail.data!.factoryId" placeholder="请选择加工厂" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择要求交期' }]" label="要求交期" prop="requiredDeliveryDate">
            <el-date-picker v-model="detail.data!.requiredDeliveryDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" placeholder="选择日期" style="width: 100%" type="date" />
          </el-form-item>
        </el-form>
      </app-panel>

      <sample-production-report-items v-if="detail.data?.id && SampleProductionScheduleService.showReportPanel(detail.data)" :items="detail.data.reports" :schedule="detail.data" :schedule-id="detail.data.id" @saved="load" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, useTemplateRef, watch } from 'vue';
import { Back, Calendar, CircleCheck, Edit, Download, Check, Promotion, Search } from '@element-plus/icons-vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import sampleProductionScheduleApi from '@/application/api/sampleProductionScheduleApi.ts';
import type { SampleProductionScheduleDto } from '@/application/model/dto/SampleProductionScheduleDto';
import Notifier from '@/framework/util/Notifier.ts';
import SampleProductionScheduleService from '@/application/service/SampleProductionScheduleService.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import utils from '@/framework/util/Utils.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import SampleProductionReportItems from '@/application/view/domain/develop/SampleProductionReportItems.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import sampleOrderApi from '@/application/api/sampleOrderApi.ts';
import type { SampleOrderItemDto } from '@/application/model/dto/SampleOrderItemDto.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits(['back', 'deleted', 'saved']);
const detail = useDataDetail<SampleProductionScheduleDto>();
const formRef = useTemplateRef<FormInstance>('formRef');
const fetchedOrderItems = ref<SampleOrderItemDto[]>([]);

const displayItems = computed(() => {
  const items = detail.data?.sampleOrder?.items;
  if (items && items.length > 0) return items;
  return fetchedOrderItems.value;
});

watch(
  () => detail.data?.sampleOrder,
  async sampleOrder => {
    if (!sampleOrder?.id) {
      fetchedOrderItems.value = [];
      return;
    }
    if ((sampleOrder.items?.length ?? 0) > 0) {
      fetchedOrderItems.value = [];
      return;
    }
    const order = await sampleOrderApi.getById(sampleOrder.id);
    fetchedOrderItems.value = order?.items ?? [];
  },
  { immediate: true },
);

const load = async () => {
  try {
    detail.startLoading();
    const data = await sampleProductionScheduleApi.getById(props.id);
    detail.load(data ?? null);
  } finally {
    detail.finishLoading();
  }
};

const handleSchedule = async () => {
  await get(formRef)?.validate();
  try {
    detail.startWriting();
    const saved = await sampleProductionScheduleApi.schedule({
      sampleOrderId: detail.data!.sampleOrderId!,
      factoryId: detail.data!.factoryId,
      requiredDeliveryDate: detail.data!.requiredDeliveryDate,
    });
    detail.load(saved);
    detail.endEdit();
    get(formRef)?.clearValidate();
    Notifier.messageSuccess('排产已完成');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(formRef)?.clearValidate();
  load();
};

const handleComplete = async () => {
  await Notifier.messageConfirm('确认完成该排产？');
  try {
    detail.startWriting();
    const saved = await sampleProductionScheduleApi.complete(props.id);
    detail.load(saved);
    Notifier.messageSuccess('已完成');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleStartReceiving = async () => {
  await Notifier.messageConfirm('确认开始收料？');
  try {
    detail.startWriting();
    const saved = await sampleProductionScheduleApi.startReceiving(props.id);
    detail.load(saved);
    Notifier.messageSuccess('已开始收料');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleConfirmReceive = async () => {
  await Notifier.messageConfirm('确认收料完成？');
  try {
    detail.startWriting();
    const saved = await sampleProductionScheduleApi.confirmReceive(props.id);
    detail.load(saved);
    Notifier.messageSuccess('已确认收料');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleStartProduction = async () => {
  await Notifier.messageConfirm('确认开始生产？');
  try {
    detail.startWriting();
    const saved = await sampleProductionScheduleApi.startProduction(props.id);
    detail.load(saved);
    Notifier.messageSuccess('已开始生产');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleQualityCheck = async () => {
  await Notifier.messageConfirm('确认开始质检？');
  try {
    detail.startWriting();
    const saved = await sampleProductionScheduleApi.qualityCheck(props.id);
    detail.load(saved);
    Notifier.messageSuccess('已开始质检');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

load();
</script>
