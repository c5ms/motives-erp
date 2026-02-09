<template>
  <app-page :is-loading="isLoading" use-scroll>
    <div v-if="deliverySettlementDetail" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="isLoading" title="结算信息">
        <template #title>
          <span>结算单</span>
          <span v-if="orderNo" class="ml-2">{{ orderNo }}</span>
          <app-dict-render :dictionary="SysDictionary.SettlementRequestOrderStatus" :value="currentOrder?.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button :disabled="!canSubmit" :icon="Check" :loading="submitLoading.isLoading" type="success" @click="handleSubmit">提交</el-button>
        </template>
        <div>
          <el-form class="pr-24" label-width="10em">
            <div class="mb-3">
              <div class="text-sm font-semibold text-gray-700">结算需求信息</div>
            </div>
            <div class="grid grid-cols-4">
              <el-form-item label="出运单号">
                <span>{{ deliverySettlementDetail?.deliveryNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="货运单号">
                <span>{{ deliverySettlementDetail?.deliveryOrderNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="发票号">
                <span>{{ deliverySettlementDetail?.invoiceNos && deliverySettlementDetail.invoiceNos.length > 0 ? deliverySettlementDetail.invoiceNos.join('/') : '-' }}</span>
              </el-form-item>
              <el-form-item label="目的港">
                <span>{{ deliverySettlementDetail?.destinationPort || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户">
                <span>{{ deliverySettlementDetail?.customer?.shortName || deliverySettlementDetail?.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="生成时间">
                <span>{{ deliverySettlementDetail?.createAt || '-' }}</span>
              </el-form-item>
              <el-form-item label="付款币种">
                <app-dict-render :dictionary="bizDictionary.Currency" :value="deliverySettlementDetail?.currency"/>
              </el-form-item>
              <el-form-item label="结汇方式">
                <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="deliverySettlementDetail?.paymentMethod"/>
              </el-form-item>
              <el-form-item label="结算类型">
                <app-dict-render :dictionary="SysDictionary.SettlementBizType" :value="deliverySettlementDetail?.type"/>
              </el-form-item>
              <el-form-item label="应付金额">
                <span>{{ utils.formatter.money(deliverySettlementDetail!.totalAmount!, {currency: deliverySettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="结算总金额">
                <span>{{ utils.formatter.money(deliverySettlementDetail!.settlementAmount!, {currency: deliverySettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="补款金额">
                <span>{{ utils.formatter.money(deliverySettlementDetail!.additionAmount!, {currency: deliverySettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="扣款金额">
                <span>{{ utils.formatter.money(deliverySettlementDetail!.deductionAmount!, {currency: deliverySettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="已付金额">
                <span>{{ utils.formatter.money(deliverySettlementDetail!.paidAmount!, {currency: deliverySettlementDetail!.currency}) }}</span>
              </el-form-item>
            </div>
            <div v-if="currentOrder" class="mt-4 border-t pt-4">
              <div class="text-sm font-semibold mb-3 text-gray-700">结算单费用</div>
              <div class="grid grid-cols-4">
                <el-form-item label="结算总金额">
                  <span>{{ utils.formatter.money(currentOrder?.totalAmount || 0, {currency: deliverySettlementDetail!.currency}) }}</span>
                </el-form-item>
                <el-form-item label="出运费金额">
                  <span>{{ utils.formatter.money(currentOrder?.amount || 0, {currency: deliverySettlementDetail!.currency}) }}</span>
                </el-form-item>
                <el-form-item label="其他费用">
                  <span>{{ utils.formatter.money(currentOrder?.otherAmount || 0, {currency: deliverySettlementDetail!.currency}) }}</span>
                </el-form-item>
                <el-form-item label="补款金额">
                  <span>{{ utils.formatter.money(currentOrder?.additionAmount || 0, {currency: deliverySettlementDetail!.currency}) }}</span>
                </el-form-item>
                <el-form-item label="扣款金额">
                  <span>{{ utils.formatter.money(currentOrder?.deductionAmount || 0, {currency: deliverySettlementDetail!.currency}) }}</span>
                </el-form-item>
              </div>
              <div v-if="(deliverySettlementDetail?.otherAmount || 0) > 0" class="mt-3">
                <el-form-item class="other-fee-form-item">
                  <div class="other-fee-checkbox-wrapper">
                    <span class="checkbox-text">其他费用:</span>
                    <span class="checkbox-text">
                      {{ utils.formatter.money(deliverySettlementDetail!.otherAmount!, {currency: deliverySettlementDetail!.currency}) }}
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
            <span>出运费明细</span>
          </template>
          <delivery-settlement-items
            v-if="deliverySettlementDetail"
            :items="settlementItems"
            :settlement="deliverySettlementDetail"
            :settlement-order-id="orderId"
            @saved="loadDeliverySettlement"
            @fee-details-saved="updateSettlementSummary"
          />
        </el-tab-pane>
        <el-tab-pane name="FEE_DETAIL">
          <template #label>
            <span>扣补款明细</span>
          </template>
          <delivery-settlement-fee-details
            v-if="deliverySettlementDetail && activeTab === 'FEE_DETAIL'"
            ref="feeDetailsRef"
            :settlement="deliverySettlementDetail"
            :settlement-order-id="orderId"
            @saved="loadDeliverySettlement"
          />
        </el-tab-pane>
        <el-tab-pane name="OTHER_FEE">
          <template #label>
            <span>其他费用明细</span>
          </template>
          <delivery-settlement-other-fee-items
            v-if="deliverySettlementDetail && activeTab === 'OTHER_FEE'"
            ref="otherFeeItemsRef"
            :fees="otherFees"
            :settlement="deliverySettlementDetail"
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
import AppPage from "@/framework/component/AppPage.vue";
import type DeliverySettlementDto from "@/application/model/dto/DeliverySettlementDto";
import type DeliverySettlementItemDto from "@/application/model/dto/DeliverySettlementItemDto";
import deliverySettlementApi from "@/application/api/deliverySettlementApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Check, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import SettlementRequestOrderStatus from "@/application/model/enums/SettlementRequestOrderStatus.ts";
import SettlementRequestStatus from "@/application/model/enums/SettlementRequestStatus.ts";
import type ProductionSettlementOtherFeeDto from "@/application/model/dto/ProductionSettlementOtherFeeDto";
import DeliverySettlementItems from "@/application/view/domain/settlement/DeliverySettlementItems.vue";
import DeliverySettlementFeeDetails from "@/application/view/domain/settlement/DeliverySettlementFeeDetails.vue";
import DeliverySettlementOtherFeeItems from "@/application/view/domain/settlement/DeliverySettlementOtherFeeItems.vue";

const props = defineProps<{
  id: number;
}>();

const deliverySettlementDetail = ref<DeliverySettlementDto | null>(null);
const settlementItems = ref<DeliverySettlementItemDto[]>([]);
const isLoading = ref(false);
const activeTab = ref('MATERIAL');
const orderId = useRouteQuery<number | undefined>('orderId', undefined, {mode: 'push', transform: (value) => value ? parseInt(value + "") : undefined});
const orderNo = useRouteQuery<string | undefined>('orderNo', undefined, {mode: 'push', transform: (value) => value || undefined});
const highlightOrderId = ref<number | undefined>();
const router = useRouter();
const submitLoading = useLoading();
const feeDetailsRef = ref<{ loadItems: () => Promise<void> } | null>(null);
const otherFeeSettledLoading = useLoading();
const otherFeeItemsRef = ref<{ loadItems: () => Promise<void> } | null>(null);
const otherFees = ref<ProductionSettlementOtherFeeDto[]>([]);

const currentOrder = computed(() => {
  if (!orderId.value || !deliverySettlementDetail.value?.orders) {
    return null;
  }
  return deliverySettlementDetail.value.orders.find(order => order.id === orderId.value) || null;
});

const canSubmit = computed(() => {
  return currentOrder.value?.status === SettlementRequestOrderStatus.UNSETTLED.name && deliverySettlementDetail.value?.status !== SettlementRequestStatus.COMPLETED.name && deliverySettlementDetail.value?.status !== SettlementRequestStatus.CANCEL.name;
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

const handleTabChange = (tabName: string) => {
  if (tabName === 'FEE_DETAIL' && deliverySettlementDetail.value && orderId.value) {
    nextTick(() => {
      if (feeDetailsRef.value) {
        feeDetailsRef.value.loadItems();
      }
    });
  } else if (tabName === 'OTHER_FEE' && deliverySettlementDetail.value) {
    nextTick(() => {
      if (otherFeeItemsRef.value) {
        otherFeeItemsRef.value.loadItems();
      }
    });
  }
};

const handleOtherFeeSettledClick = async (event: Event) => {
  event.preventDefault();
  if (!orderId.value || !deliverySettlementDetail.value?.id) {
    return;
  }
  if (currentOrder.value?.status !== SettlementRequestOrderStatus.UNSETTLED.name || deliverySettlementDetail.value?.status === SettlementRequestStatus.COMPLETED.name || deliverySettlementDetail.value?.status === SettlementRequestStatus.CANCEL.name) {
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
    await deliverySettlementApi.updateOtherFeeSettled({
      settlementId: deliverySettlementDetail.value.id,
      orderId: orderId.value,
      hasOtherFee: newValue
    });
    Notifier.messageSuccess(newValue ? '添加成功' : '取消成功');
    await loadDeliverySettlement();
  } catch (error) {
    console.error('更新其他费用结算状态失败:', error);
  } finally {
    otherFeeSettledLoading.finishLoading();
  }
};

const handleSubmit = async () => {
  if (!orderId.value) {
    return;
  }
  await Notifier.messageConfirm('确认提交该结算单吗？');
  try {
    submitLoading.startLoading();
    await deliverySettlementApi.submitOrder(orderId.value);
    Notifier.messageSuccess('提交成功');
    await loadDeliverySettlement();
  } catch (error) {
    console.error('提交结算单失败:', error);
    Notifier.messageError('提交失败');
  } finally {
    submitLoading.finishLoading();
  }
};

const updateSettlementSummary = async () => {
  if (!deliverySettlementDetail.value?.id) {
    return;
  }
  try {
    const deliverySettlement = await deliverySettlementApi.getById(props.id);
    if (deliverySettlement) {
      deliverySettlementDetail.value = deliverySettlement;
    }
  } catch (error) {
    console.error('更新结算汇总失败:', error);
  }
};

const loadDeliverySettlement = async () => {
  try {
    isLoading.value = true;
    const deliverySettlement = await deliverySettlementApi.getById(props.id);
    deliverySettlementDetail.value = deliverySettlement || null;
    if (deliverySettlement?.id) {
      settlementItems.value = await deliverySettlementApi.items(deliverySettlement.id, orderId.value);
      try {
        otherFees.value = await deliverySettlementApi.otherFees(deliverySettlement.id);
      } catch (error) {
        console.error('加载其他费用明细失败:', error);
        otherFees.value = [];
      }
    } else {
      settlementItems.value = [];
      otherFees.value = [];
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
    console.error('加载出运结算失败:', error);
    Notifier.messageError('加载出运结算失败');
  } finally {
    isLoading.value = false;
  }
};

loadDeliverySettlement();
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
