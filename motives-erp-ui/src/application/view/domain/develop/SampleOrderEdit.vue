<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header>
      <template #title>
        <span>{{ detail.data?.no ?? '打样单' }}</span>
      </template>
      <template #meta>{{ detail.data?.customer?.shortName ?? '-' }} · {{ detail.data?.style?.styleNo }} · {{ detail.data?.style?.styleYear ?? '-' }} · {{ detail.data?.style?.styleSeason ?? '-' }} · 第{{ detail.data?.roundNo ?? '-' }}轮</template>
      <template #stats>
        <hero-stat label="件数">{{ detail.data?.totalQuantity ?? 0 }}</hero-stat>
        <hero-stat label="收费">{{ utils.formatter.money(detail.data?.totalChargeAmount, { currency: detail.data?.chargeCurrency }) || '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!SampleOrderService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!SampleOrderService.canComplete(detail.data!)" :icon="Check" :loading="detail.isWriting" type="warning" @click="handleComplete">完成</el-button>
        <el-button :disabled="!SampleOrderService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" :is-loading="detail.isLoading" title="打样单">
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
          <el-button v-if="!detail.isEditing && canEdit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4" label-width="7em">
          <el-form-item label="打样轮次" prop="roundNo">
            <el-input v-model="detail.data!.roundNo" clearable placeholder="请输入打样轮次" />
          </el-form-item>
          <el-form-item label="交期" prop="deliveryDate">
            <el-date-picker v-model="detail.data!.deliveryDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" style="width: 100%" type="date" />
          </el-form-item>
          <el-form-item label="收费币种" prop="chargeCurrency">
            <el-input v-model="detail.data!.chargeCurrency" clearable placeholder="请输入币种" />
          </el-form-item>
          <el-form-item class="col-span-4" label="客户要求" prop="requirement">
            <el-input v-model="detail.data!.requirement" :rows="2" clearable type="textarea" />
          </el-form-item>
          <el-form-item class="col-span-4" label="备注" prop="remark">
            <el-input v-model="detail.data!.remark" :rows="2" clearable type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>
      <el-tabs class="min-h-100" type="border-card">
        <el-tab-pane label="打样条目">
          <sample-order-items :sample-order="detail.data" @saved="load" />
        </el-tab-pane>
        <el-tab-pane label="收费明细">
          <sample-order-charges :sample-order="detail.data" @saved="load" />
        </el-tab-pane>
        <el-tab-pane label="签收记录">
          <sample-order-receipts :sample-order="detail.data" @saved="load" />
        </el-tab-pane>
        <el-tab-pane label="交付记录">
          <sample-order-deliveries :sample-order="detail.data" @saved="load" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, useTemplateRef } from 'vue';
import { Back, Check, Delete, Document, Edit } from '@element-plus/icons-vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import sampleOrderApi from '@/application/api/sampleOrderApi.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import Notifier from '@/framework/util/Notifier.ts';
import SampleOrderService from '@/application/service/SampleOrderService.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import utils from '@/framework/util/Utils.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import SampleOrderItems from '@/application/view/domain/develop/SampleOrderItems.vue';
import SampleOrderCharges from '@/application/view/domain/develop/SampleOrderCharges.vue';
import SampleOrderReceipts from '@/application/view/domain/develop/SampleOrderReceipts.vue';
import SampleOrderDeliveries from '@/application/view/domain/develop/SampleOrderDeliveries.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits(['deleted']);
const detail = useDataDetail<SampleOrderDto>();
const formRef = useTemplateRef<FormInstance>('formRef');

const canEdit = computed(() => detail.data?.status === 'DRAFT');

const load = async () => {
  detail.startLoading();
  const data = await sampleOrderApi.getById(props.id);
  detail.load(data);
  detail.finishLoading();
};

const handleSave = async () => {
  try {
    detail.startWriting();
    const mainData = { ...detail.data!, items: undefined, charges: undefined };
    const saved = await sampleOrderApi.save(mainData);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess('已保存');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(formRef)?.clearValidate();
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确认提交？提交后将自动生成排产。');
  try {
    detail.startWriting();
    const saved = await sampleOrderApi.submit(detail.data!.id!);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess('已提交，排产已生成');
  } finally {
    detail.finishWriting();
  }
};

const handleComplete = async () => {
  await Notifier.messageConfirm('确认完成打样单？完成后不允许执行其他操作。');
  try {
    detail.startWriting();
    const saved = await sampleOrderApi.complete(detail.data!.id!);
    detail.merge(saved);
    Notifier.messageSuccess('打样单已完成');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确认删除该打样单吗？');
  await sampleOrderApi.delete(detail.data!.id!);
  Notifier.messageSuccess('已删除');
  emits('deleted');
};

load();
</script>
