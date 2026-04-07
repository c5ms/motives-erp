<template>
  <app-page :is-loading="isLoading" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canSubmit" :icon="Check" :loading="submitLoading.isLoading" type="success" @click="handleSubmit">提交</el-button>
      </el-button-group>
    </template>
    <div v-if="purchaseSettlementDetail" class="space-y-1">
      <app-panel :icon="Document" :is-loading="isLoading" title="结算信息">
        <template #title>
          <span>结算单</span>
          <span v-if="orderNo" class="ml-2">{{ orderNo }}</span>
          <app-dict-render :dictionary="SysDictionary.SettlementRequestOrderStatus" :value="currentOrder?.status" class="ml-2"/>
        </template>
        <div>
          <el-form class="pr-24" label-width="10em">
            <div class="mb-3">
              <div class="text-sm font-semibold text-gray-700">结算需求信息</div>
            </div>
            <div class="grid grid-cols-4">
              <el-form-item label="采购合同号">
                <span>{{ purchaseSettlementDetail?.purchaseContractNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="供应商">
                <span>{{ purchaseSettlementDetail?.supplier?.shortName || purchaseSettlementDetail?.supplier?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户">
                <span>{{ purchaseSettlementDetail?.customer?.shortName || purchaseSettlementDetail?.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="生成时间">
                <span>{{ purchaseSettlementDetail?.createAt || '-' }}</span>
              </el-form-item>
              <el-form-item label="付款币种">
                <app-dict-render :dictionary="bizDictionary.Currency" :value="purchaseSettlementDetail?.currency"/>
              </el-form-item>
              <el-form-item label="结汇方式">
                <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="purchaseSettlementDetail?.paymentMethod"/>
              </el-form-item>
              <el-form-item label="结算类型">
                <app-dict-render :dictionary="SysDictionary.PurchaseSettlementBizType" :value="purchaseSettlementDetail?.type"/>
              </el-form-item>
              <el-form-item label="应付金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.totalAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="结算总金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.settlementAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="补款金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.additionAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="扣款金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.deductionAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="已付金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.paidAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
            </div>
            <div v-if="currentOrder" class="mt-4 border-t pt-4">
              <div class="text-sm font-semibold mb-3 text-gray-700">结算单费用</div>
              <div class="grid grid-cols-5">
                <el-form-item label="结算总金额">
                  <span>{{ utils.formatter.money(currentOrder?.totalOrderAmount || 0, {currency: purchaseSettlementDetail!.currency}) }}</span>
                </el-form-item>
                <el-form-item label="物料金额">
                  <span>{{ utils.formatter.money(currentOrder?.amount || 0, {currency: purchaseSettlementDetail!.currency}) }}</span>
                </el-form-item>
                <el-form-item label="其他费用">
                  <span>{{ utils.formatter.money(currentOrder?.otherAmount || 0, {currency: purchaseSettlementDetail!.currency}) }}</span>
                </el-form-item>
                <el-form-item label="补款金额">
                  <span>{{ utils.formatter.money(currentOrder?.additionAmount || 0, {currency: purchaseSettlementDetail!.currency}) }}</span>
                </el-form-item>
                <el-form-item label="扣款金额">
                  <span>{{ utils.formatter.money(currentOrder?.deductionAmount || 0, {currency: purchaseSettlementDetail!.currency}) }}</span>
                </el-form-item>
              </div>
              <div v-if="(purchaseSettlementDetail?.otherAmount || 0) > 0" class="mt-3">
                <el-form-item class="other-fee-form-item">
                  <div class="other-fee-checkbox-wrapper">
                    <span class="checkbox-text">其他费用:</span>
                    <span class="checkbox-text">
                      {{ utils.formatter.money(purchaseSettlementDetail!.otherAmount!, {currency: purchaseSettlementDetail!.currency}) }}
                    </span>
                    <span class="checkbox-text">(勾选结算)</span>
                    <el-checkbox :disabled="!orderId || otherFeeSettledLoading.isLoading" :model-value="isOtherFeeSettled" class="other-fee-checkbox" @click="handleOtherFeeSettledClick"/>
                  </div>
                </el-form-item>
              </div>
            </div>
          </el-form>
        </div>
      </app-panel>

      <el-tabs v-model="activeTab" type="border-card" @tab-change="handleTabChange">
        <el-tab-pane name="MATERIAL">
          <template #label>
            <span>物料项明细</span>
          </template>
          <purchase-settlement-items
            v-if="purchaseSettlementDetail"
            :items="settlementItems"
            :settlement="purchaseSettlementDetail"
            :settlement-order-id="orderId"
            @saved="loadPurchaseSettlement"
            @fee-details-saved="updateSettlementSummary"
          />
        </el-tab-pane>
        <el-tab-pane name="FEE_DETAIL">
          <template #label>
            <span>扣补款明细</span>
          </template>
          <purchase-settlement-fee-details
            v-if="purchaseSettlementDetail && activeTab === 'FEE_DETAIL'"
            ref="feeDetailsRef"
            :settlement="purchaseSettlementDetail"
            :settlement-order-id="orderId"
            @saved="loadPurchaseSettlement"
          />
        </el-tab-pane>
        <el-tab-pane name="OTHER">
          <template #label>
            <span>其他费用明细</span>
          </template>
          <purchase-settlement-other-fee-items
            v-if="purchaseSettlementDetail"
            :fees="contractFees"
            :settlement="purchaseSettlementDetail"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, nextTick, ref} from "vue";
import {useRouteQuery} from "@vueuse/router";
import {useRouter} from "vue-router";
import AppPage from "@/framework/layout/AppPage.vue";
import type {PurchaseSettlementDto} from "@/application/model/dto/PurchaseSettlementDto"
import type {PurchaseSettlementItemDto} from "@/application/model/dto/PurchaseSettlementItemDto"
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import materialPurchaseContractFeeApi from "@/application/api/materialPurchaseContractFeeApi.ts";
import type {MaterialPurchaseContractFeeDto} from "@/application/model/dto/MaterialPurchaseContractFeeDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Check, Document} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import PurchaseSettlementItems from "@/application/view/domain/settlement/PurchaseSettlementItems.vue";
import PurchaseSettlementOtherFeeItems from "@/application/view/domain/settlement/PurchaseSettlementOtherFeeItems.vue";
import {useLoading} from "@/framework/util/UseLoading.ts";
import SettlementRequestOrderStatus from "@/application/model/enums/SettlementRequestOrderStatus.ts";
import SettlementRequestStatus from "@/application/model/enums/SettlementRequestStatus.ts";
import PurchaseSettlementFeeDetails from "@/application/view/domain/settlement/PurchaseSettlementFeeDetails.vue";

const props = defineProps<{
  id: number;
}>()

const purchaseSettlementDetail = ref<PurchaseSettlementDto | null>(null);
const settlementItems = ref<PurchaseSettlementItemDto[]>([]);
const contractFees = ref<MaterialPurchaseContractFeeDto[]>([]);
const isLoading = ref(false);
const activeTab = ref('MATERIAL');
const orderId = useRouteQuery<number | undefined>('orderId', undefined, {mode: 'push', transform: (value) => value ? parseInt(value + "") : undefined});
const orderNo = useRouteQuery<string | undefined>('orderNo', undefined, {mode: 'push', transform: (value) => value || undefined});
const highlightOrderId = ref<number | undefined>();
const router = useRouter();
const submitLoading = useLoading();
const otherFeeSettledLoading = useLoading();
const feeDetailsRef = ref<{ loadItems: () => Promise<void> } | null>(null);

const currentOrder = computed(() => {
  if (!orderId.value || !purchaseSettlementDetail.value?.orders) {
    return null;
  }
  return purchaseSettlementDetail.value.orders.find(order => order.id === orderId.value) || null;
});

const canSubmit = computed(() => {
  return currentOrder.value?.status === SettlementRequestOrderStatus.UNSETTLED.name && purchaseSettlementDetail.value?.status !== SettlementRequestStatus.COMPLETED.name && purchaseSettlementDetail.value?.status !== SettlementRequestStatus.CANCEL.name;
});

const isOtherFeeSettled = computed({
  get: () => {
    return currentOrder.value?.hasOtherFee === true;
  },
  set: (value: boolean) => {
    if (currentOrder.value) {
      currentOrder.value.hasOtherFee = value;
    }
  }
});

const handleOtherFeeSettledClick = async (event: Event) => {
  event.preventDefault();
  if (!orderId.value || !purchaseSettlementDetail.value?.id) {
    return;
  }
  if (currentOrder.value?.status !== SettlementRequestOrderStatus.UNSETTLED.name || purchaseSettlementDetail.value?.status === SettlementRequestStatus.COMPLETED.name || purchaseSettlementDetail.value?.status === SettlementRequestStatus.CANCEL.name) {
    return;
  }
  const currentValue = isOtherFeeSettled.value;
  const newValue = !currentValue;
  const message = newValue ? '是否确认结算其他费用明细？' : '是否取消结算其他费用明细？';
  try {
    await Notifier.messageConfirm(message);
  } catch (error) {
    return;
  }
  try {
    otherFeeSettledLoading.startLoading();
    await purchaseSettlementApi.updateOtherFeeSettled({
      settlementId: purchaseSettlementDetail.value.id,
      orderId: orderId.value,
      hasOtherFee: newValue
    });
    Notifier.messageSuccess(newValue ? '添加成功' : '取消成功');
    await loadPurchaseSettlement();
  } catch (error) {
    console.error('更新其他费用结算状态失败:', error);
  } finally {
    otherFeeSettledLoading.finishLoading();
  }
};

const handleTabChange = (tabName: string) => {
  if (tabName === 'FEE_DETAIL' && purchaseSettlementDetail.value && orderId.value) {
    nextTick(() => {
      if (feeDetailsRef.value) {
        feeDetailsRef.value.loadItems()
      }
    })
  }
};

const handleSubmit = async () => {
  if (!orderId.value) {
    return;
  }
  await Notifier.messageConfirm('确认提交该结算单吗？');
  try {
    submitLoading.startLoading();
    await purchaseSettlementApi.submitOrder(orderId.value);
    Notifier.messageSuccess('提交成功');
    await loadPurchaseSettlement();
  } catch (error) {
    console.error('提交结算单失败:', error);
    Notifier.messageError('提交失败');
  } finally {
    submitLoading.finishLoading();
  }
};

const updateSettlementSummary = async () => {
  if (!purchaseSettlementDetail.value?.id) {
    return;
  }
  try {
    const purchaseSettlement = await purchaseSettlementApi.getById(props.id);
    if (purchaseSettlement) {
      purchaseSettlementDetail.value = purchaseSettlement;
    }
  } catch (error) {
    console.error('更新结算汇总失败:', error);
  }
};

const loadPurchaseSettlement = async () => {
  try {
    isLoading.value = true;
    const purchaseSettlement = await purchaseSettlementApi.getById(props.id);
    purchaseSettlementDetail.value = purchaseSettlement || null;
    if (purchaseSettlement?.id) {
      settlementItems.value = await purchaseSettlementApi.items(purchaseSettlement.id, orderId.value);
      contractFees.value = purchaseSettlement.purchaseId
        ? await materialPurchaseContractFeeApi.list(purchaseSettlement.purchaseId)
        : [];
    } else {
      settlementItems.value = [];
      contractFees.value = [];
    }

    if (orderId.value) {
      highlightOrderId.value = orderId.value;
      await nextTick();
      if (orderNo.value) {
        router.replace({query: {id: props.id, orderId: orderId.value, orderNo: orderNo.value}});
      } else {
        router.replace({query: {id: props.id}});
      }
    }
  } catch (error) {
    console.error('加载采购结算失败:', error);
    Notifier.messageError('加载采购结算失败');
  } finally {
    isLoading.value = false;
  }
};

loadPurchaseSettlement()
</script>

<style scoped>
.other-fee-form-item {
  grid-column: 1;
  margin-bottom: 0;
}

.other-fee-form-item :deep(.el-form-item__label) {
  display: none;
}

.other-fee-form-item :deep(.el-form-item__content) {
  display: flex;
  justify-content: flex-start;
  margin-left: 0 !important;
  padding-left: 0;
}

.other-fee-checkbox-wrapper {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  gap: 8px;
}

.checkbox-text {
  font-size: 14px;
  color: #606266;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.other-fee-checkbox {
  margin: 0;
}

.other-fee-checkbox :deep(.el-checkbox__input .el-checkbox__inner) {
  width: 16px;
  height: 16px;
  border-width: 1px;
}

.other-fee-checkbox :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: var(--el-color-success);
  border-color: var(--el-color-success);
}

.other-fee-checkbox :deep(.el-checkbox__label) {
  padding-left: 0;
  cursor: pointer;
  user-select: none;
}

.other-fee-checkbox :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #67c23a;
  font-weight: 500;
}

.checkbox-text {
  letter-spacing: 0.3px;
}

.other-fee-checkbox :deep(.el-checkbox__input.is-disabled + .el-checkbox__label .checkbox-label) {
  background: linear-gradient(135deg, #c0c4cc 0%, #d3d4d6 100%);
  box-shadow: none;
  cursor: not-allowed;
  opacity: 0.6;
}

.other-fee-checkbox :deep(.el-checkbox__input.is-disabled + .el-checkbox__label .checkbox-label:hover) {
  transform: none;
  box-shadow: none;
}
</style>

