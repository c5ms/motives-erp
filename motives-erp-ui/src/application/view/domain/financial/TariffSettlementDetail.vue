<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '关税结算单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customerShortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ BizDictionary.Currency.findLabel(detail.data?.currency ?? '') }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.TariffSettlementStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="付款">
          <app-tag v-if="detail.data?.isPaid" type="success" text>已付款</app-tag>
          <app-tag v-else type="warning" text>未付款</app-tag>
        </hero-stat>
        <hero-stat label="结算日期">{{ detail.data?.settlementDate || '-' }}</hero-stat>
        <hero-stat label="结算人">{{ detail.data?.settler || '-' }}</hero-stat>
        <hero-stat label="出货单数">{{ detail.data?.shipmentCount ?? 0 }}</hero-stat>
        <hero-stat label="总金额">{{ utils.formatter.money(detail.data?.totalAmount, { currency: detail.data?.currency }) }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="detail.data?.$action?.submit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <TariffSettlementInfo :can-edit="canEdit" :settlement="detail.data" @changed="load" />

      <TariffSettlementShipments ref="shipmentsRef" :can-edit="canEdit" :settlement="detail.data" @changed="load" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, useTemplateRef, onMounted } from 'vue';
import { Check, Delete, RefreshLeft } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppTag from '@/framework/component/AppTag.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import useDataDetail from '@/framework/util/useDataDetail';
import Notifier from '@/framework/util/Notifier';
import utils from '@/framework/util/Utils';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import tariffSettlementApi from '@/application/api/tariffSettlementApi';
import type { TariffSettlementDto } from '@/application/model/dto/TariffSettlementDto';
import TariffSettlementInfo from './TariffSettlementInfo.vue';
import TariffSettlementShipments from './TariffSettlementShipments.vue';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ saved: [], deleted: [] }>();

const detail = useDataDetail<TariffSettlementDto>();
const shipmentsRef = useTemplateRef<{ loadShipments: () => void }>('shipmentsRef');

const canEdit = computed(() => !!detail.data?.$action?.edit);

const load = async () => {
  try {
    detail.startLoading();
    const data = await tariffSettlementApi.getById(props.id);
    detail.load(data);
    shipmentsRef.value?.loadShipments();
  } finally {
    detail.finishLoading();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确认提交该结算单？');
  try {
    detail.startWriting();
    const data = await tariffSettlementApi.submit(props.id);
    detail.load(data);
    Notifier.messageSuccess('提交成功');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确认撤销该结算单？');
  try {
    detail.startWriting();
    const data = await tariffSettlementApi.revoke(props.id);
    detail.load(data);
    Notifier.messageSuccess('撤销成功');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确认删除该结算单？');
  try {
    detail.startWriting();
    await tariffSettlementApi.delete(props.id);
    Notifier.messageSuccess('删除成功');
    emit('deleted');
  } finally {
    detail.finishWriting();
  }
};

onMounted(load);
</script>