<template>
  <app-panel :icon="List" title="关联结算单">
    <template v-if="canEdit" #buttons>
      <el-button :icon="Plus" type="primary" @click="handleAddSettlement">添加结算单</el-button>
      <el-button
        v-if="showAdvanceActions"
        :loading="advanceLoading"
        type="primary"
        @click="handleGlobalAuto"
      >
        自动抵扣
      </el-button>
      <el-button
        v-if="showAdvanceActions"
        :loading="advanceLoading"
        type="success"
        @click="handleGlobalSave"
      >
        保存抵扣
      </el-button>
    </template>

    <p class="mb-2 text-xs text-[var(--el-text-color-secondary)]">
      抵扣保存后，详情「本次付款」= 结算合计 − 抵扣合计；预付抵满结算时可为 0（核销），未抵部分再走付款。各结算单「抵扣后应付」按本合同内结算金额占比分摊本合同抵扣额（展示用）。
      「应抵扣」= min(本合同结算合计, 本合同各已付款预付款剩余可抵扣之和)；若均为 0 或无可抵预付，则应抵扣为 0。
    </p>

    <div
      class="w-full overflow-hidden"
      style="min-height: 420px; height: min(720px, calc(100vh - 260px))"
    >
      <el-table :data="contractRows" border class="w-full" height="100%" row-key="contractId" show-overflow-tooltip>
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="bg-[var(--el-fill-color-light)] p-4 pl-12">
            <div class="mb-2 text-sm font-medium text-[var(--el-text-color-regular)]">本合同结算单</div>
            <p
              v-if="row.contractSettlementOffsetTotalAmount != null && row.contractSettlementOffsetTotalAmount !== undefined"
              class="mb-2 text-xs text-[var(--el-text-color-secondary)]"
            >
              已保存分摊抵扣合计
              {{ utils.formatter.money(row.contractSettlementOffsetTotalAmount, { currency: paymentRequest?.currency }) }}
            </p>
            <el-table :data="row.settlements" border row-key="id" size="small">
              <el-table-column fixed label="结算单编号" min-width="130">
                <template #default="{ row: s }">
                  <material-purchase-settlement-link
                    v-if="paymentRequest?.biz === 'PURCHASE'"
                    :settlement-id="s.id"
                    :settlement-no="s.no?.toString()"
                  />
                  <production-settlement-link
                    v-else
                    :settlement-id="s.id"
                    :settlement-no="s.no?.toString()"
                  />
                </template>
              </el-table-column>
              <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(settlementStatusDict)"/>
              <el-table-column label="结算日期" prop="settlementDate" align="center" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
              <el-table-column align="right" label="金额" min-width="120">
                <template #default="{ row: s }">
                  {{ utils.formatter.money(s.totalAmount, { currency: paymentRequest?.currency }) }}
                </template>
              </el-table-column>
              <el-table-column align="right" label="抵扣金额" min-width="120">
                <template #default="{ row: s }">
                  {{ utils.formatter.money(settlementOffsetDisplay(s, row), { currency: paymentRequest?.currency }) }}
                </template>
              </el-table-column>
              <el-table-column align="right" label="抵扣后应付" min-width="120">
                <template #default="{ row: s }">
                  {{ utils.formatter.money(settlementNetPayableDisplay(s, row), { currency: paymentRequest?.currency }) }}
                </template>
              </el-table-column>
              <el-table-column v-if="canEdit" label="操作" align="center" width="80" fixed="right">
                <template #default="{ row: s }">
                  <el-button :icon="Delete" link type="danger" @click="handleRemoveSettlement(s)"/>
                </template>
              </el-table-column>
            </el-table>

            <div v-if="(row.eligibleAdvances?.length ?? 0) > 0" class="mt-4">
              <div class="mb-2 text-sm font-medium text-[var(--el-text-color-regular)]">预付款抵扣（本合同）</div>
              <div class="mb-2 text-xs text-[var(--el-text-color-secondary)]">
                已抵扣 {{ utils.formatter.money(contractDbAllocatedSum(row), { currency: paymentRequest?.currency }) }}
                / 应抵扣 {{ utils.formatter.money(contractDbExpectedOffsetTotal(row), { currency: paymentRequest?.currency }) }}
                （结算 {{ utils.formatter.money(row.settlementTotalAmount, { currency: paymentRequest?.currency }) }}，
                预付池 {{ utils.formatter.money(eligiblePrepaymentPool(row), { currency: paymentRequest?.currency }) }}）
                <span
                  v-if="!contractBalanced(row)"
                  class="text-[var(--el-color-danger)]"
                >（须满足抵扣规则后方可提交）</span>
              </div>
              <el-table :data="row.eligibleAdvances" border row-key="id" size="small">
                <el-table-column label="预付款申请单号" min-width="140">
                  <template #default="{ row: adv }">
                    {{ adv.no?.toString?.() ?? adv.no ?? "" }}
                  </template>
                </el-table-column>
                <el-table-column align="right" label="预付金额" min-width="110">
                  <template #default="{ row: adv }">
                    {{ utils.formatter.money(adv.totalAmount, { currency: paymentRequest?.currency }) }}
                  </template>
                </el-table-column>
                <el-table-column align="right" label="已核销" min-width="100">
                  <template #default="{ row: adv }">
                    {{ utils.formatter.money(adv.advanceConsumedAmount ?? 0, { currency: paymentRequest?.currency }) }}
                  </template>
                </el-table-column>
                <el-table-column align="right" label="剩余可抵" min-width="100">
                  <template #default="{ row: adv }">
                    {{ utils.formatter.money(adv.advanceRemainingAmount ?? adv.totalAmount ?? 0, { currency: paymentRequest?.currency }) }}
                  </template>
                </el-table-column>
                <el-table-column align="right" label="本次抵扣" min-width="140">
                  <template #default="{ row: adv }">
                    <el-input-number
                      v-if="canEdit"
                      v-model="draftAmounts[adv.id!]"
                      :max="advanceDraftMax(adv)"
                      :min="0"
                      :precision="2"
                      class="w-full"
                    />
                    <span v-else>{{ utils.formatter.money(draftAmounts[adv.id!], { currency: paymentRequest?.currency }) }}</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="合同编号" min-width="140">
        <template #default="{ row }">
          <purchase-contract-link
            v-if="paymentRequest?.biz === 'PURCHASE'"
            :contract-id="row.contractId"
            :contract-no="row.contractNo?.toString?.() ?? row.contractNo"
          />
          <production-contract-link
            v-else
            :contract-id="row.contractId"
            :contract-no="row.contractNo?.toString?.() ?? row.contractNo"
          />
        </template>
      </el-table-column>
      <el-table-column align="right" label="本合同结算金额" min-width="130">
        <template #default="{ row }">
          {{ utils.formatter.money(row.settlementTotalAmount, { currency: paymentRequest?.currency }) }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="结算单数" width="90">
        <template #default="{ row }">
          {{ row.settlements?.length ?? 0 }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="应抵扣" min-width="110">
        <template #default="{ row }">
          <span v-if="(row.eligibleAdvances?.length ?? 0) === 0">—</span>
          <span v-else>
            {{ utils.formatter.money(contractDbExpectedOffsetTotal(row), { currency: paymentRequest?.currency }) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="已抵扣" min-width="110">
        <template #default="{ row }">
          <span v-if="(row.eligibleAdvances?.length ?? 0) === 0">—</span>
          <span v-else>
            {{ utils.formatter.money(contractDbAllocatedSum(row), { currency: paymentRequest?.currency }) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="本合同抵扣后应付" min-width="150">
        <template #default="{ row }">
          <span class="text-[var(--el-color-danger)]">
            {{ utils.formatter.money(contractNetPayable(row), { currency: paymentRequest?.currency }) }}
          </span>
        </template>
      </el-table-column>
    </el-table>
    </div>
  </app-panel>

  <MaterialPurchaseSettlementSelectWindowForPayment
    v-if="paymentRequest?.biz === 'PURCHASE'"
    v-model="showSelectWindow"
    :payment-request-id="paymentRequest!.id!"
    @change="handleSelectSettlement"
  />

  <ProductionSettlementSelectWindowForPayment
    v-if="paymentRequest?.biz === 'PRODUCTION'"
    v-model="showSelectWindow"
    :payment-request-id="paymentRequest!.id!"
    @change="handleSelectSettlement"
  />
</template>

<script lang="ts" setup>
import { computed, reactive, ref, watch } from "vue";
import { List, Plus, Delete } from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import { SystemConsts } from "@/application/common/SystemConsts";
import {
  expectedAdvanceOffsetTotal,
  moneyAmountEquals,
  netPayableBySettlementIdForContract,
  roundMoneyAmount,
} from "./paymentUtils";
import paymentRequestApi from "@/application/api/paymentRequestApi";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import type { MaterialPurchaseSettlementDto } from "@/application/model/dto/MaterialPurchaseSettlementDto";
import type { ProductionSettlementDto } from "@/application/model/dto/ProductionSettlementDto";
import type { PaymentRequestContractAdvanceGroupDto } from "@/application/model/dto/PaymentRequestContractAdvanceGroupDto";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import ProductionSettlementSelectWindowForPayment from "@/application/view/support/select/ProductionSettlementSelectWindowForPayment.vue";
import MaterialPurchaseSettlementSelectWindowForPayment from "@/application/view/support/select/MaterialPurchaseSettlementSelectWindowForPayment.vue";
import MaterialPurchaseSettlementLink from "@/application/view/support/link/MaterialPurchaseSettlementLink.vue";
import ProductionSettlementLink from "@/application/view/support/link/ProductionSettlementLink.vue";
import PurchaseContractLink from "@/application/view/support/link/MaterialPurchaseContractLink.vue";
import ProductionContractLink from "@/application/view/support/link/ProductionContractLink.vue";

type ContractRow = PaymentRequestContractAdvanceGroupDto & {
  settlements: Array<MaterialPurchaseSettlementDto | ProductionSettlementDto>;
};

const props = defineProps<{
  paymentRequest: PaymentRequestDto;
  canEdit: boolean;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const showSelectWindow = ref(false);
const loading = ref(false);
const advanceGroups = ref<PaymentRequestContractAdvanceGroupDto[]>([]);
const advanceLoading = ref(false);
const draftAmounts = reactive<Record<number, number | undefined>>({});

const settlementStatusDict = computed(() => {
  if (props.paymentRequest?.biz === "PURCHASE") {
    return SysDictionary.MaterialPurchaseSettlementStatus;
  }
  return SysDictionary.ProductionSettlementStatus;
});

const settlements = computed(() => {
  if (props.paymentRequest?.biz === "PURCHASE") {
    return props.paymentRequest.materialSettlements ?? [];
  }
  return props.paymentRequest.productionSettlements ?? [];
});

const showAdvanceActions = computed(() => {
  return contractRows.value.some((r) => (r.eligibleAdvances?.length ?? 0) > 0);
});

function buildRowsFromSettlementsOnly(): ContractRow[] {
  const list = settlements.value;
  const map = new Map<number, ContractRow>();
  for (const s of list) {
    const cid = s.contractId!;
    if (!map.has(cid)) {
      map.set(cid, {
        contractId: cid,
        contractNo: s.contract?.no?.toString(),
        settlementTotalAmount: 0,
        eligibleAdvances: [],
        settlements: [],
      });
    }
    const g = map.get(cid)!;
    g.settlements.push(s);
    g.settlementTotalAmount = (g.settlementTotalAmount ?? 0) + Number(s.totalAmount ?? 0);
  }
  return Array.from(map.values());
}

const contractRows = computed((): ContractRow[] => {
  if (advanceGroups.value.length > 0) {
    return advanceGroups.value.map((g) => ({
      ...g,
      settlements: settlements.value.filter((s) => s.contractId === g.contractId),
    }));
  }
  return buildRowsFromSettlementsOnly();
});

function syncDraftFromServer() {
  for (const line of props.paymentRequest.advanceOffsets ?? []) {
    if (line.advancePaymentRequestId != null) {
      draftAmounts[line.advancePaymentRequestId] = line.amount;
    }
  }
}

async function loadAdvanceGroups() {
  if (!props.paymentRequest.id) return;
  if (props.paymentRequest.biz !== 'PURCHASE' && props.paymentRequest.biz !== 'PRODUCTION') return;
  try {
    advanceLoading.value = true;
    advanceGroups.value = await paymentRequestApi.listContractAdvanceGroups(props.paymentRequest.id);
    syncDraftFromServer();
  } finally {
    advanceLoading.value = false;
  }
}

watch(
  () => props.paymentRequest.id,
  () => {
    loadAdvanceGroups();
  },
  { immediate: true }
);

watch(
  () => props.paymentRequest.advanceOffsets,
  () => syncDraftFromServer(),
  { deep: true }
);

watch(
  () => [settlements.value.length, props.paymentRequest.totalAmount],
  () => {
    loadAdvanceGroups();
  }
);

function contractAllocatedSum(contractId: number): number {
  const row = contractRows.value.find((r) => r.contractId === contractId);
  if (!row) return 0;
  return (row.eligibleAdvances ?? []).reduce((s, adv) => s + (Number(draftAmounts[adv.id!]) || 0), 0);
}

/** 已抵扣：库表 payment_request_advance_offset 汇总（接口字段或详情 advanceOffsets） */
function contractDbAllocatedSum(row: ContractRow): number {
  if (row.contractAdvanceOffsetTotalAmount != null && row.contractAdvanceOffsetTotalAmount !== undefined) {
    return roundMoneyAmount(Number(row.contractAdvanceOffsetTotalAmount));
  }
  return sumAdvanceOffsetsFromPaymentRequest(row.contractId!);
}

function sumAdvanceOffsetsFromPaymentRequest(contractId: number): number {
  const biz = props.paymentRequest?.biz;
  const lines = props.paymentRequest?.advanceOffsets ?? [];
  let sum = 0;
  for (const line of lines) {
    const cid =
      biz === "PURCHASE"
        ? line.advanceMaterialPurchaseContractId
        : line.advanceProductionContractId;
    if (cid === contractId) {
      sum += Number(line.amount) || 0;
    }
  }
  return roundMoneyAmount(sum);
}

/** 应抵扣：优先接口 listContractAdvanceGroups 的 expectedOffsetTotalAmount（与库侧结算+预付池规则一致）；分组未就绪时回退本地同规则 */
function contractDbExpectedOffsetTotal(row: ContractRow): number {
  if (row.expectedOffsetTotalAmount != null && row.expectedOffsetTotalAmount !== undefined) {
    return roundMoneyAmount(Number(row.expectedOffsetTotalAmount));
  }
  const need = Number(row.settlementTotalAmount ?? 0);
  return expectedAdvanceOffsetTotal(need, eligiblePrepaymentPool(row));
}

function eligiblePrepaymentPool(row: ContractRow): number {
  if (row.eligiblePrepaymentTotalAmount != null && row.eligiblePrepaymentTotalAmount !== undefined) {
    return Number(row.eligiblePrepaymentTotalAmount);
  }
  return (row.eligibleAdvances ?? []).reduce(
    (s, a) => s + (Number(a.advanceRemainingAmount ?? a.totalAmount) || 0),
    0
  );
}

function advanceDraftMax(adv: PaymentRequestDto): number {
  const base = Number(adv.advanceRemainingAmount ?? adv.totalAmount ?? 0);
  const cur = Number(draftAmounts[adv.id!] ?? 0);
  return roundMoneyAmount(base + cur);
}

function contractBalanced(row: ContractRow): boolean {
  if ((row.eligibleAdvances?.length ?? 0) === 0) return true;
  const expected = contractDbExpectedOffsetTotal(row);
  let sum = 0;
  for (const adv of row.eligibleAdvances ?? []) {
    sum += Number(draftAmounts[adv.id!]) || 0;
  }
  return moneyAmountEquals(sum, expected);
}

function contractNetPayable(row: ContractRow): number {
  const need = Number(row.settlementTotalAmount ?? 0);
  const offset = contractAllocatedSum(row.contractId!);
  const v = roundMoneyAmount(need - offset);
  return v < 0 ? 0 : v;
}

function settlementNetPayableDisplay(
  s: MaterialPurchaseSettlementDto | ProductionSettlementDto,
  row: ContractRow
): number {
  if (!props.canEdit && s.netPayableAfterAdvanceOffset != null && s.netPayableAfterAdvanceOffset !== undefined) {
    return Number(s.netPayableAfterAdvanceOffset);
  }
  if (!props.canEdit && s.allocatedAdvanceOffsetAmount != null && s.allocatedAdvanceOffsetAmount !== undefined) {
    const total = roundMoneyAmount(Number(s.totalAmount ?? 0));
    const off = roundMoneyAmount(Number(s.allocatedAdvanceOffsetAmount));
    const v = roundMoneyAmount(total - off);
    return v < 0 ? 0 : v;
  }
  const offset = contractAllocatedSum(row.contractId!);
  const m = netPayableBySettlementIdForContract(row.settlements ?? [], offset);
  if (s.id != null && m.has(s.id)) {
    return m.get(s.id)!;
  }
  return roundMoneyAmount(Number(s.totalAmount ?? 0));
}

function settlementOffsetDisplay(
  s: MaterialPurchaseSettlementDto | ProductionSettlementDto,
  row: ContractRow
): number {
  if (!props.canEdit && s.allocatedAdvanceOffsetAmount != null && s.allocatedAdvanceOffsetAmount !== undefined) {
    return roundMoneyAmount(Number(s.allocatedAdvanceOffsetAmount));
  }
  const total = roundMoneyAmount(Number(s.totalAmount ?? 0));
  const net = settlementNetPayableDisplay(s, row);
  const v = roundMoneyAmount(total - net);
  return v < 0 ? 0 : v;
}

const handleAddSettlement = () => {
  showSelectWindow.value = true;
};

const handleSelectSettlement = async (settlement: MaterialPurchaseSettlementDto | ProductionSettlementDto | null) => {
  if (!settlement?.id) return;

  try {
    loading.value = true;
    if (props.paymentRequest?.biz === "PURCHASE") {
      await paymentRequestApi.addMaterialSettlement(props.paymentRequest.id!, settlement.id);
    } else {
      await paymentRequestApi.addProductionSettlement(props.paymentRequest.id!, settlement.id);
    }
    emits("changed");
  } finally {
    loading.value = false;
  }
};

const handleRemoveSettlement = async (settlement: MaterialPurchaseSettlementDto | ProductionSettlementDto) => {
  await Notifier.messageConfirm("确定移除该结算单吗？");
  try {
    loading.value = true;
    if (props.paymentRequest?.biz === "PURCHASE") {
      await paymentRequestApi.removeMaterialSettlement(props.paymentRequest.id!, settlement.id!);
    } else {
      await paymentRequestApi.removeProductionSettlement(props.paymentRequest.id!, settlement.id!);
    }
    emits("changed");
  } finally {
    loading.value = false;
  }
};

async function handleGlobalAuto() {
  if (!props.paymentRequest.id) return;
  try {
    advanceLoading.value = true;
    await paymentRequestApi.autoAllocateAdvanceOffsets(props.paymentRequest.id);
    Notifier.messageSuccess("已自动分配");
    emits("changed");
  } finally {
    advanceLoading.value = false;
  }
}

async function handleGlobalSave() {
  if (!props.paymentRequest.id) return;
  const items = contractRows.value.flatMap((row) =>
    (row.eligibleAdvances ?? [])
      .map((adv) => {
        const amt = draftAmounts[adv.id!];
        if (amt == null || amt <= 0) return null;
        return { advancePaymentRequestId: adv.id!, amount: amt };
      })
      .filter((x): x is { advancePaymentRequestId: number; amount: number } => x != null)
  );
  try {
    advanceLoading.value = true;
    await paymentRequestApi.saveAdvanceOffsets(props.paymentRequest.id, items);
    Notifier.messageSuccess("已保存");
    emits("changed");
  } finally {
    advanceLoading.value = false;
  }
}
</script>
