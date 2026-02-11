<template>
  <app-panel :icon="List">
    <template #title>
      <span>结算单</span>
    </template>
    <div class="relative">
      <el-table :data="orders" :row-class-name="getRowClassName" border empty-text="暂无结算单" row-key="id" show-overflow-tooltip >
        <el-table-column :formatter="appGridFormatter.link(handleViewOrder)" label="结算编号" prop="no" width="160"/>
        <el-table-column v-slot="{row}" align="right" label="结算总金额" prop="totalAmount" width="140">
          <span>{{ utils.formatter.money(row.totalAmount || 0, {currency: row.currency || currency}) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="物料金额" prop="amount" width="130">
          <span>{{ utils.formatter.money(row.amount || 0, {currency: row.currency || currency}) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="其他费用" prop="otherAmount" width="130">
          <span>{{ utils.formatter.money(row.otherAmount || 0, {currency: row.currency || currency}) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="补款金额" prop="additionAmount" width="130">
          <span>{{ utils.formatter.money(row.additionAmount || 0, {currency: row.currency || currency}) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="扣款金额" prop="deductionAmount" width="130">
          <span>{{ utils.formatter.money(row.deductionAmount || 0, {currency: row.currency || currency}) }}</span>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Currency)" align="center" label="结算币种" prop="currency" width="80"/>
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.SettlementRequestOrderStatus)" align="center" label="结算状态" prop="status" width="100"/>
        <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="结算时间" prop="createAt" width="160"/>
        <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="150">
          <el-button :disabled="row.status !== SettlementRequestOrderStatus.UNSETTLED.name || settlementStatus === SettlementRequestStatus.COMPLETED.name || settlementStatus === SettlementRequestStatus.CANCEL.name" :icon="Check" :loading="loading.isLoading" type="success" @click="handleSubmit(row)">提交</el-button>
          <el-button :disabled="settlementStatus === SettlementRequestStatus.COMPLETED.name || settlementStatus === SettlementRequestStatus.CANCEL.name" :icon="Delete" :loading="loading.isLoading" type="danger" @click="handleDelete(row)">删除</el-button>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import {Check, Delete, List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type SettlementRequestOrderDto from "@/application/model/dto/SettlementRequestOrderDto.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import SettlementRequestStatus from "@/application/model/enums/SettlementRequestStatus.ts";
import SettlementRequestOrderStatus from "@/application/model/enums/SettlementRequestOrderStatus.ts";

const props = defineProps<{
  orders: SettlementRequestOrderDto[];
  settlementStatus?: string;
  currency?: string;
  highlightOrderId?: number;
  settlementId?: number;
}>()

const emits = defineEmits(['saved', 'viewOrder'])

const loading = useLoading()

const getRowClassName = ({row}: { row: SettlementRequestOrderDto }) => {
  if (props.highlightOrderId && row.id === props.highlightOrderId) {
    return 'highlight-row';
  }
  return '';
}

const handleSubmit = async (row: SettlementRequestOrderDto) => {
  if (!row.id) {
    return
  }
  await Notifier.messageConfirm('确认提交该结算单吗？')
  try {
    loading.startLoading()
    await purchaseSettlementApi.submitOrder(row.id)
    Notifier.messageSuccess('提交成功')
    emits('saved')
  } catch (error) {
    console.error('提交结算单失败:', error)
    Notifier.messageError('提交失败')
  } finally {
    loading.finishLoading()
  }
}

const handleDelete = async (row: SettlementRequestOrderDto) => {
  if (!row.id || !props.settlementId) {
    return
  }
  await Notifier.messageConfirm('确认删除该结算单吗？')
  try {
    loading.startLoading()
    await purchaseSettlementApi.deleteOrder(row.id, props.settlementId)
    Notifier.messageSuccess('删除成功')
    emits('saved')
  } catch (error) {
    console.error('删除结算单失败:', error)
    Notifier.messageError('删除失败')
  } finally {
    loading.finishLoading()
  }
}

const handleViewOrder = (row: SettlementRequestOrderDto) => {
  if (!row.id || !props.settlementId) {
    return
  }
  emits('viewOrder', {
    settlementId: props.settlementId,
    orderId: row.id,
    orderNo: row.no
  })
}
</script>

<style scoped>
.relative {
  width: 100%;
  overflow-x: auto;
}

:deep(.highlight-row) {
  background-color: #e6f7ff !important;
}

:deep(.highlight-row:hover) {
  background-color: #bae7ff !important;
}
</style>
