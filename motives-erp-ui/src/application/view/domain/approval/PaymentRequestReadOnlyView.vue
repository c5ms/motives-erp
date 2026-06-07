<template>
  <div class="space-y-2">
    <div class="bg-gray-50 rounded p-4">
      <div class="flex items-center justify-between mb-2">
        <span class="font-semibold text-lg">{{ payment.no ?? '付款申请' }}</span>
        <el-tag :type="statusTagType">{{ SysDictionary.PaymentRequestStatus.findLabel(payment.status) }}</el-tag>
      </div>
      <div class="grid grid-cols-4 gap-4 text-sm">
        <div>
          <span class="text-gray-500">付款方：</span>
          <span>{{ payment.company?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">收款方：</span>
          <span>{{ payeeDisplayName }}</span>
        </div>
        <div>
          <span class="text-gray-500">业务类型：</span>
          <span>{{ SysDictionary.PaymentRequestBiz.findLabel(payment.biz) ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">币种：</span>
          <span>{{ BizDictionary.Currency.findLabel(payment.currency ?? '') ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">付款方式：</span>
          <span>{{ BizDictionary.PaymentMethod.findLabel(payment.paymentMethod) ?? payment.paymentMethod ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">付款金额：</span>
          <span class="font-semibold">{{ payment.totalAmount != null ? utils.formatter.money(payment.totalAmount, { currency: payment.currency }) : '-' }}</span>
        </div>
        <div v-if="showAdvanceOffsetSummary">
          <span class="text-gray-500">预付款抵扣：</span>
          <span>{{ payment.advanceOffsetTotalAmount != null ? utils.formatter.money(payment.advanceOffsetTotalAmount, { currency: payment.currency }) : '-' }}</span>
        </div>
        <div v-if="payment.advancePaymentRatio">
          <span class="text-gray-500">预付款比例：</span>
          <span>{{ payment.advancePaymentRatio }}%</span>
        </div>
        <div v-if="payment.contractTotalAmount">
          <span class="text-gray-500">合同总金额：</span>
          <span>{{ utils.formatter.money(payment.contractTotalAmount, { currency: payment.currency }) }}</span>
        </div>
        <div v-if="contractNo">
          <span class="text-gray-500">合同编号：</span>
          <span>{{ contractNo }}</span>
        </div>
        <div v-if="payment.createAt">
          <span class="text-gray-500">创建时间：</span>
          <span>{{ utils.formatter.date(payment.createAt) }}</span>
        </div>
        <div v-if="payment.submittedAt">
          <span class="text-gray-500">提交时间：</span>
          <span>{{ utils.formatter.date(payment.submittedAt) }}</span>
        </div>
        <div v-if="payment.paidAt">
          <span class="text-gray-500">付款时间：</span>
          <span>{{ utils.formatter.date(payment.paidAt) }}</span>
        </div>
        <div v-if="isAdvancePayment && payment.status === 'PAID'">
          <span class="text-gray-500">已核销抵扣：</span>
          <span>{{ utils.formatter.money(payment.advanceConsumedAmount ?? 0, { currency: payment.currency }) }}</span>
        </div>
        <div v-if="isAdvancePayment && payment.status === 'PAID'">
          <span class="text-gray-500">剩余可抵：</span>
          <span>{{ utils.formatter.money(payment.advanceRemainingAmount ?? 0, { currency: payment.currency }) }}</span>
        </div>
      </div>
    </div>

    <app-panel title="关联结算单">
      <div v-if="!isAdvancePayment && !isLogisticsPayment && !isLogisticsSettlementPayment && !isOtherFeePayment">
        <div v-if="payment.materialSettlements && payment.materialSettlements.length > 0" class="mb-2">
          <div class="text-sm font-medium text-gray-600 mb-1">采购结算单</div>
          <el-table :data="payment.materialSettlements" border size="small">
            <el-table-column label="结算单编号" prop="no" min-width="130" />
            <el-table-column label="状态" min-width="80" v-slot="{ row }">
              <span>{{ SysDictionary.PurchaseSettlementStatus.findLabel(row.status) ?? '-' }}</span>
            </el-table-column>
            <el-table-column label="结算日期" prop="settlementDate" min-width="100" />
            <el-table-column label="金额" min-width="120" align="right" v-slot="{ row }">
              <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, { currency: payment.currency }) : '-' }}</span>
            </el-table-column>
            <el-table-column label="抵扣金额" min-width="120" align="right" v-slot="{ row }">
              <span>{{ row.allocatedAdvanceOffsetAmount != null ? utils.formatter.money(row.allocatedAdvanceOffsetAmount, { currency: payment.currency }) : '-' }}</span>
            </el-table-column>
            <el-table-column label="抵扣后应付" min-width="120" align="right" v-slot="{ row }">
              <span>{{ row.netPayableAfterAdvanceOffset != null ? utils.formatter.money(row.netPayableAfterAdvanceOffset, { currency: payment.currency }) : '-' }}</span>
            </el-table-column>
          </el-table>
        </div>
        <div v-if="payment.productionSettlements && payment.productionSettlements.length > 0" class="mb-2">
          <div class="text-sm font-medium text-gray-600 mb-1">加工结算单</div>
          <el-table :data="payment.productionSettlements" border size="small">
            <el-table-column label="结算单编号" prop="no" min-width="130" />
            <el-table-column label="状态" min-width="80" v-slot="{ row }">
              <span>{{ SysDictionary.ProductionSettlementStatus.findLabel(row.status) ?? '-' }}</span>
            </el-table-column>
            <el-table-column label="结算日期" prop="settlementDate" min-width="100" />
            <el-table-column label="金额" min-width="120" align="right" v-slot="{ row }">
              <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, { currency: payment.currency }) : '-' }}</span>
            </el-table-column>
            <el-table-column label="抵扣金额" min-width="120" align="right" v-slot="{ row }">
              <span>{{ row.allocatedAdvanceOffsetAmount != null ? utils.formatter.money(row.allocatedAdvanceOffsetAmount, { currency: payment.currency }) : '-' }}</span>
            </el-table-column>
            <el-table-column label="抵扣后应付" min-width="120" align="right" v-slot="{ row }">
              <span>{{ row.netPayableAfterAdvanceOffset != null ? utils.formatter.money(row.netPayableAfterAdvanceOffset, { currency: payment.currency }) : '-' }}</span>
            </el-table-column>
          </el-table>
        </div>
        <div v-if="!payment.materialSettlements?.length && !payment.productionSettlements?.length" class="text-gray-500 text-sm">暂无关联结算</div>
      </div>
      <div v-else class="text-gray-500 text-sm">暂无关联结算</div>
    </app-panel>

    <app-panel v-if="showAdvanceOffsetSummary && payment.advanceOffsets && payment.advanceOffsets.length > 0" title="预付款抵扣明细">
      <el-table :data="payment.advanceOffsets" border size="small">
        <el-table-column label="预付款申请单号" prop="advancePaymentNo" min-width="140" />
        <el-table-column label="预付金额" min-width="110" align="right" v-slot="{ row }">
          <span>{{ row.advancePaymentTotalAmount != null ? utils.formatter.money(row.advancePaymentTotalAmount, { currency: payment.currency }) : '-' }}</span>
        </el-table-column>
        <el-table-column label="已核销" min-width="100" align="right" v-slot="{ row }">
          <span>-</span>
        </el-table-column>
        <el-table-column label="剩余可抵" min-width="100" align="right" v-slot="{ row }">
          <span>-</span>
        </el-table-column>
        <el-table-column label="本次抵扣" min-width="120" align="right" v-slot="{ row }">
          <span>{{ row.amount != null ? utils.formatter.money(row.amount, { currency: payment.currency }) : '-' }}</span>
        </el-table-column>
      </el-table>
    </app-panel>

    <app-panel v-if="isLogisticsPayment && payment.logisticsDepts && payment.logisticsDepts.length > 0" title="部门费用明细">
      <el-table :data="payment.logisticsDepts" border size="small">
        <el-table-column label="账单编号" prop="logisticsBillRequestNo" min-width="140" />
        <el-table-column label="部门" prop="deptName" min-width="120" />
        <el-table-column label="金额" min-width="120" align="right" v-slot="{ row }">
          <span>{{ row.amount != null ? utils.formatter.money(row.amount, { currency: payment.currency }) : '-' }}</span>
        </el-table-column>
      </el-table>
    </app-panel>

    <app-panel v-if="isLogisticsSettlementPayment && payment.logisticsSettlements && payment.logisticsSettlements.length > 0" title="船务费结算单">
      <el-table :data="payment.logisticsSettlements" border size="small">
        <el-table-column label="结算单编号" prop="no" min-width="130" />
        <el-table-column label="状态" min-width="80" v-slot="{ row }">
          <span>{{ SysDictionary.LogisticsSettlementStatus.findLabel(row.status) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="订舱单号" min-width="120" v-slot="{ row }">
          <span>{{ row.bulkShipmentOrder?.bookingVo?.no ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="付款方" min-width="120" v-slot="{ row }">
          <span>{{ row.payer?.shortName ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="收款方" min-width="100" v-slot="{ row }">
          <span>{{ row.payee?.shortName ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="币种" min-width="70" align="center" v-slot="{ row }">
          <span>{{ BizDictionary.Currency.findLabel(row.currency) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="金额" min-width="120" align="right" v-slot="{ row }">
          <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, { currency: row.currency }) : '-' }}</span>
        </el-table-column>
      </el-table>
    </app-panel>

    <app-panel v-if="isOtherFeePayment && payment.otherFees && payment.otherFees.length > 0" title="费用登记明细">
      <el-table :data="payment.otherFees" border size="small">
        <el-table-column label="费用单号" prop="no" min-width="140" />
        <el-table-column label="费用类型" min-width="120" v-slot="{ row }">
          <span>{{ SysDictionary.FeeType.findLabel(row.feeType) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="金额" min-width="130" align="right" v-slot="{ row }">
          <span>{{ row.amount != null ? utils.formatter.money(row.amount, { currency: row.currency || 'USD' }) : '-' }}</span>
        </el-table-column>
        <el-table-column label="币种" min-width="80" align="center" v-slot="{ row }">
          <span>{{ BizDictionary.Currency.findLabel(row.currency) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="付款方" prop="payerCompanyName" min-width="120" />
        <el-table-column label="收款方类型" min-width="100" v-slot="{ row }">
          <span>{{ SysDictionary.PayeeType.findLabel(row.payeeType) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="收款方" min-width="120" v-slot="{ row }">
          <span>{{ row.payeeName ?? row.supplierName ?? row.factoryName ?? row.customerName ?? row.forwarderName ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="150" />
      </el-table>
      <div class="mt-2 text-right font-semibold">
        费用合计: {{ utils.formatter.money(payment.totalAmount ?? 0, { currency: payment.currency }) }}
      </div>
    </app-panel>

    <app-panel v-if="!isOtherFeePayment && payment.otherFees && payment.otherFees.length > 0" title="其他费用">
      <el-table :data="payment.otherFees" border size="small">
        <el-table-column label="费用编号" prop="no" min-width="140" />
        <el-table-column label="费用类型" min-width="120" v-slot="{ row }">
          <span>{{ SysDictionary.FeeType.findLabel(row.feeType) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="金额" min-width="130" align="right" v-slot="{ row }">
          <span>{{ row.amount != null ? utils.formatter.money(row.amount, { currency: row.currency || 'USD' }) : '-' }}</span>
        </el-table-column>
        <el-table-column label="币种" min-width="80" align="center" v-slot="{ row }">
          <span>{{ BizDictionary.Currency.findLabel(row.currency) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="付款方" prop="payerCompanyName" min-width="120" />
        <el-table-column label="收款方" min-width="120" v-slot="{ row }">
          <span>{{ row.payeeName ?? row.supplierName ?? row.factoryName ?? row.customerName ?? row.forwarderName ?? '-' }}</span>
        </el-table-column>
      </el-table>
    </app-panel>

    <app-panel title="备注">
      <div class="text-sm">{{ payment.remark ?? '-' }}</div>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import type { PaymentRequestDto } from '@/application/model/dto/PaymentRequestDto';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import PaymentRequestStatus from '@/application/model/enums/PaymentRequestStatus.ts';

const props = defineProps<{
  payment: PaymentRequestDto;
}>();

const statusTagType = computed(() => {
  const status = props.payment.status;
  if (status === PaymentRequestStatus.DRAFT.name) return 'warning';
  if (status === PaymentRequestStatus.REVIEW.name) return 'info';
  if (status === PaymentRequestStatus.EFFECTIVE.name) return 'success';
  if (status === PaymentRequestStatus.PAID.name) return 'success';
  if (status === PaymentRequestStatus.REVOKED.name || status === PaymentRequestStatus.REFUSE.name) return 'danger';
  return '';
});

const payeeDisplayName = computed(() => {
  const partner = props.payment.supplier ?? props.payment.factory ?? props.payment.forwarder;
  if (!partner) return props.payment.payeeName ?? '-';
  const code = 'code' in partner ? partner.code : '';
  return partner.shortName ? `${partner.shortName} (${code ?? ''})` : (partner.name ?? props.payment.payeeName ?? '-');
});

const contractNo = computed(() => {
  return props.payment.purchaseOrder?.no ?? props.payment.productionContract?.no ?? '';
});

const isAdvancePayment = computed(() => {
  return props.payment.biz === 'PURCHASE_ADVANCE' || props.payment.biz === 'PRODUCTION_ADVANCE';
});

const isLogisticsPayment = computed(() => {
  return props.payment.biz === 'LOGISTICS';
});

const isLogisticsSettlementPayment = computed(() => {
  return props.payment.biz === 'LOGISTICS_ACCEPTANCE_SETTLEMENT';
});

const isOtherFeePayment = computed(() => {
  return props.payment.biz === 'OTHER_FEE';
});

const showAdvanceOffsetSummary = computed(() => {
  return props.payment.biz === 'PURCHASE' || props.payment.biz === 'PRODUCTION';
});
</script>
