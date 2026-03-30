<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '加工费结算单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.contract?.no ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.productionFactory?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.customer?.shortName ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ProductionSettlementStatus" :value="detail.data?.status" text/>
        </hero-stat>
        <hero-stat label="结算日期">{{ settlementDateDisplay }}</hero-stat>
        <hero-stat label="结算人">{{ detail.data?.settler || '-' }}</hero-stat>
        <hero-stat label="出货单数">{{ detail.data?.shipments?.length ?? 0 }}</hero-stat>
        <hero-stat label="加工费金额">{{ utils.formatter.money(detail.data?.totalSettledAmount) }}</hero-stat>
        <hero-stat label="合同费用">{{ utils.formatter.money(detail.data?.totalContractFeeAmount) }}</hero-stat>
        <hero-stat label="结算总金额">{{ utils.formatter.money(detail.data?.totalAmount) }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="detail.data?.$action?.submit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">生效</el-button>
        <el-button v-if="detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <ProductionSettlementV2Info
        :can-edit="canEdit"
        :settlement="detail.data"
        @changed="load"
      />

      <ProductionSettlementV2ContractInfo :settlement="detail.data"/>

      <ProductionSettlementV2ContractFees
        v-if="detail.data"
        :can-edit="canEdit"
        :settlement-id="detail.data.id!"
        :contract-fees="detail.data.contractFees"
        :contract-fee-ids="detail.data.contractFeeIds"
        @changed="load"
      />

      <ProductionSettlementV2Shipments
        v-if="detail.data"
        :can-edit="canEdit"
        :settlement="detail.data"
        @changed="load"
      />

      <ProductionSettlementV2Fees
        v-if="detail.data"
        :settlement="detail.data"
      />

      <ProductionSettlementInvoiceNotice :settlement="detail.data"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed } from "vue";
import { Check, Delete, RefreshLeft } from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import useDataDetail from "@/framework/util/useDataDetail";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import SysDictionary from "@/application/dictionary/SysDictionary";
import productionSettlementV2Api from "@/application/api/productionSettlementV2Api";
import type { ProductionSettlementV2Dto } from "@/application/model/dto/ProductionSettlementV2Dto";
import ProductionSettlementV2Info from "./ProductionSettlementV2Info.vue";
import ProductionSettlementV2ContractInfo from "./ProductionSettlementV2ContractInfo.vue";
import ProductionSettlementV2ContractFees from "./ProductionSettlementV2ContractFees.vue";
import ProductionSettlementV2Shipments from "./ProductionSettlementV2Shipments.vue";
import ProductionSettlementV2Fees from "./ProductionSettlementV2Fees.vue";
import ProductionSettlementInvoiceNotice from "./ProductionSettlementInvoiceNotice.vue";

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "saved"): void; (e: "deleted"): void }>();

const detail = useDataDetail<ProductionSettlementV2Dto>();

const canEdit = computed(() => !!detail.data?.$action?.edit);

const settlementDateDisplay = computed(() => {
  const v = detail.data?.settlementDate as unknown;
  if (v == null || v === '') return '-';
  if (typeof v === 'string') {
    const s = v.trim();
    return s ? utils.formatter.date(s) : '-';
  }
  if (Array.isArray(v) && v.length >= 3) {
    const y = v[0] as number;
    const m = v[1] as number;
    const d = v[2] as number;
    return utils.formatter.date(`${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`);
  }
  return String(v);
});

const load = async () => {
  try {
    detail.startLoading();
    const data = await productionSettlementV2Api.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSubmit = async () => {
  if (!detail.data?.shipments?.length) {
    Notifier.messageWarning('请先添加出货单');
    return;
  }
  await Notifier.messageConfirm('确认生效该结算单吗？生效后将锁定结算信息。');
  try {
    detail.startWriting();
    const saved = await productionSettlementV2Api.submit(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('结算单已生效');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确认撤销该结算单吗？撤销后可重新编辑和生效。');
  try {
    detail.startWriting();
    const saved = await productionSettlementV2Api.revoke(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('结算单已撤销');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确认删除该结算单吗？删除后不可恢复。');
  try {
    detail.startWriting();
    await productionSettlementV2Api.delete(props.id);
    Notifier.messageSuccess('结算单已删除');
    emits('deleted');
  } finally {
    detail.finishWriting();
  }
};

load();
</script>