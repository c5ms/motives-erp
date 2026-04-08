<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '采购结算单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.supplier?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.MaterialCategory.findLabel(detail.data?.contract?.materialCategory) }}</span>
          <span>·</span>
          <span>{{ BizDictionary.Currency.findLabel(detail.data?.contract?.currency ?? '') }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.MaterialPurchaseSettlementStatus" :value="detail.data?.status" text/>
        </hero-stat>
        <hero-stat label="付款">
          <app-tag v-if="detail.data?.isPaid" type="success" text>已付款</app-tag>
          <app-tag v-else type="warning" text>未付款</app-tag>
        </hero-stat>
        <hero-stat label="结算日期">{{ settlementDateDisplay }}</hero-stat>
        <hero-stat label="结算人">{{ detail.data?.settler || '-' }}</hero-stat>
        <hero-stat label="收料单数">{{ detail.data?.receipts?.length ?? 0 }}</hero-stat>
        <hero-stat label="结算总金额">{{ utils.formatter.money(detail.data?.totalSettledAmount, { currency: detail.data?.contract?.currency }) }}</hero-stat>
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
      <MaterialPurchaseSettlementInfo
        :can-edit="canEdit"
        :remark="detail.data?.remark"
        :invoice-remark="detail.data?.invoiceRemark"
        :settlement-date="detail.data?.settlementDate"
        :settlement-id="id"
        :settler="detail.data?.settler"
        @changed="load"
      />

      <MaterialPurchaseSettlementContractInfo :settlement="detail.data"/>

      <MaterialPurchaseSettlementReceipts
        v-if="hasContractId"
        :can-edit="canEdit"
        :contract-id="detail.data!.contractId"
        :receipts="detail.data?.receipts"
        :settlement-id="id"
        :version="detail.data?.version"
        @changed="load"
      />

      <MaterialPurchaseSettlementReceiptItems
        v-if="hasContractId"
        :can-edit="canEdit"
        :contract-id="detail.data!.contractId"
        :currency="detail.data?.contract?.currency"
        :settlement-id="id"
        :version="detail.data?.version"
        @changed="load"
      />

      <MaterialPurchaseSettlementContractFees
        :can-edit="canEdit"
        :contract-fee-ids="detail.data?.contractFeeIds"
        :contract-fees="detail.data?.contractFees"
        :currency="detail.data?.contract?.currency"
        :settlement-id="id"
        @changed="load"
      />

      <MaterialPurchaseSettlementFees
        :currency="detail.data?.contract?.currency"
        :settlement-id="id"
        :version="detail.data?.version"
      />

      <MaterialPurchaseInvoiceNotice :settlement="detail.data"/>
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
import BizDictionary from "@/application/dictionary/BizDictionary";
import materialPurchaseSettlementApi from "@/application/api/materialPurchaseSettlementApi";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";
import MaterialPurchaseSettlementContractInfo from "./MaterialPurchaseSettlementContractInfo.vue";
import MaterialPurchaseSettlementInfo from "./MaterialPurchaseSettlementInfo.vue";
import MaterialPurchaseSettlementReceipts from "./MaterialPurchaseSettlementReceipts.vue";
import MaterialPurchaseSettlementReceiptItems from "./MaterialPurchaseSettlementReceiptItems.vue";
import MaterialPurchaseSettlementContractFees from "./MaterialPurchaseSettlementContractFees.vue";
import MaterialPurchaseSettlementFees from "./MaterialPurchaseSettlementFees.vue";
import MaterialPurchaseInvoiceNotice from "./MaterialPurchaseInvoiceNotice.vue";
import AppTag from '@/framework/component/AppTag.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "saved"): void; (e: "deleted"): void }>();

const detail = useDataDetail<MaterialPurchaseSettlementDto>();

const canEdit = computed(() => !!detail.data?.$action?.edit);
const hasContractId = computed(() => detail.data?.contractId != null);

const formatSettlementDate = (v: unknown): string => {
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
};

const settlementDateDisplay = computed(() => formatSettlementDate(detail.data?.settlementDate as unknown));

const load = async () => {
  try {
    detail.startLoading();
    const data = await materialPurchaseSettlementApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSubmit = async () => {
  if (!detail.data?.receipts?.length) {
    Notifier.messageWarning('请先添加收料单');
    return;
  }
  await Notifier.messageConfirm('确认提交该结算单吗？提交后将生效。');
  try {
    detail.startWriting();
    const saved = await materialPurchaseSettlementApi.submit(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('结算单已提交');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确认撤销该结算单吗？撤销后可重新编辑和提交。');
  try {
    detail.startWriting();
    const saved = await materialPurchaseSettlementApi.revoke(props.id);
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
    await materialPurchaseSettlementApi.delete(props.id);
    Notifier.messageSuccess('结算单已删除');
    emits('deleted');
  } finally {
    detail.finishWriting();
  }
};

load();
</script>
