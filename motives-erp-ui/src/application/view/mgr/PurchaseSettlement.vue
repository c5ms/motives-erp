<template>
  <app-page v-show="!id">
    <app-grid-view :grid="purchaseSettlementGrid" @query="queryPurchaseSettlement" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="采购单号">
          <el-input v-model="purchaseSettlementGridParams.query.purchaseOrderNo" clearable placeholder="请输入采购单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="采购合同号">
          <el-input v-model="purchaseSettlementGridParams.query.purchaseContractNo" clearable placeholder="请输入采购合同号"/>
        </app-grid-params-field>
        <app-grid-params-field label="结算类型">
          <app-dict-select v-model="purchaseSettlementGridParams.query.type" :dictionary="SysDictionary.PurchaseSettlementBizType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="结算状态">
          <app-dict-select v-model="purchaseSettlementGridParams.query.status" :dictionary="SysDictionary.SettlementStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryPurchaseSettlement()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryPurchaseSettlement(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="purchaseSettlementGrid.rows" highlight-current-row show-overflow-tooltip @current-change="handleRowChange" native-scrollbar cell-class-name="bg-blue-100">
          <el-table-column type="expand" width="50">
            <template #default="{row}">
              <purchase-settlement-item-list
                :key="row.id"
                :orders="row.orders || []"
                :settlement-status="row.status"
                :currency="row.currency"
                :settlement-id="row.id"
                @saved="queryPurchaseSettlement"
                @view-order="handleViewOrder"
              />
            </template>
          </el-table-column>
          <el-table-column label="采购单号" prop="purchaseOrderNo" width="140"/>
          <el-table-column label="采购合同号" prop="purchaseContractNo" width="140" :formatter="appGridFormatter.link(handleViewDetail)"/>
          <el-table-column label="供应商" width="140">
            <template #default="{row}">
              {{ row.supplier?.shortName || row.supplier?.name || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="客户" width="140">
            <template #default="{row}">
              {{ row.customer?.shortName || row.customer?.name || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="结算类型" prop="type" width="120" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseSettlementBizType)"/>
          <el-table-column label="结算状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SettlementStatus)"/>
          <el-table-column label="合同金额" prop="contractAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.contractAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="结算金额" prop="totalAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.totalAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="补款金额" prop="additionAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.additionAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="扣款金额" prop="deductionAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.deductionAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="应付金额" prop="payableAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.payableAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="已付金额" prop="paidAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.paidAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="未付金额" prop="unpaidAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.unpaidAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="结算中金额" prop="pendingAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.pendingAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
          <el-table-column label="结汇方式" prop="paymentMethod" width="120" :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)"/>
          <el-table-column label="结算生成时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="180" fixed="right" align="center" v-slot="{row}">
            <el-button type="primary" :icon="CheckOne" @click="handleSettlement(row)">结算</el-button>
            <el-button v-if="row.status === 'PENDING'" type="success" :icon="CheckOne" @click="handleComplete(row)">完结</el-button>
            <el-button v-if="row.status === 'COMPLETED'" type="warning" :icon="Back" @click="handleRollback(row)">回退</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-page v-if="id" use-scroll animated>
    <purchase-settlement-edit :id="id!"/>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, ref} from "vue";
import {useRouter} from "vue-router";
import {Check, CheckOne, Search, Undo, Back} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import type PurchaseSettlementQuery from "@/application/model/query/PurchaseSettlementQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import PurchaseSettlementEdit from "@/application/view/component/settlement/PurchaseSettlementEdit.vue";
import PurchaseSettlementItemList from "@/application/view/component/settlement/PurchaseSettlementItemList.vue";
import {SystemFormats} from "@/application/common/const.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";

const purchaseSettlementGrid = useDataGrid<PurchaseSettlementDto>();
const purchaseSettlementGridParams = useDataGridParams<PurchaseSettlementQuery>({});
const {id, backToList, openById, onBackToList} = useOpenById()
const selectedSettlementId = ref<number | undefined>();
const router = useRouter();

const queryPurchaseSettlement = async (reset: boolean = false) => {
  try {
    reset && purchaseSettlementGridParams.reset();
    purchaseSettlementGrid.startLoading();
    const result = await purchaseSettlementApi.query(purchaseSettlementGridParams.query, purchaseSettlementGrid.pagination);
    purchaseSettlementGrid.updatePage(result);
  } finally {
    purchaseSettlementGrid.finishLoading();
  }
};

const handleRowChange = (row: PurchaseSettlementDto | null) => {
  selectedSettlementId.value = row?.id;
};

const handleSettlement = async (row: PurchaseSettlementDto) => {
  if (!row?.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('点击确认后会生成采购结算单，是否继续？');
    const order = await purchaseSettlementApi.createOrder({
      settlementId: row.id,
      amount: row.unpaidAmount,
      currency: row.currency,
      paymentMethod: row.paymentMethod
    });
    Notifier.messageSuccess('结算单创建成功');
    await queryPurchaseSettlement();
    if (order?.id) {
      router.push({query: {id: row.id, orderId: order.id, orderNo: order.no}});
    } else {
      openById(row.id);
    }
  } catch (error: any) {
    if (error?.message !== '操作被取消') {
      console.error('创建结算单失败:', error);
    }
  }
};

const handleComplete = async (row: PurchaseSettlementDto) => {
  if (!row?.id) {
    return;
  }
  await Notifier.messageConfirm('完结后无法在进行结算,确认全部结算完成吗？');
  try {
    await purchaseSettlementApi.complete(row.id);
    Notifier.messageSuccess('完结成功');
    await queryPurchaseSettlement();
  } catch (error) {
    console.error('完结结算失败:', error);
    Notifier.messageError('完结失败');
  }
};

const handleRollback = async (row: PurchaseSettlementDto) => {
  if (!row?.id) {
    return;
  }
  await Notifier.messageConfirm('确认回退该结算吗？回退后可以继续进行结算操作。');
  try {
    await purchaseSettlementApi.rollback(row.id);
    Notifier.messageSuccess('回退成功');
    await queryPurchaseSettlement();
  } catch (error) {
    console.error('回退结算失败:', error);
    Notifier.messageError('回退失败');
  }
};

const handleViewDetail = (row: PurchaseSettlementDto) => {
  if (!row?.id) {
    return;
  }
  sessionStorage.setItem(`purchaseSettlement_${row.id}_viewOnly`, 'true');
  router.push({query: {id: row.id}});
};

const handleViewOrder = (data: {settlementId: number; orderId: number; orderNo?: string}) => {
  router.push({query: {id: data.settlementId, orderId: data.orderId, orderNo: data.orderNo}});
};

onBackToList(() => queryPurchaseSettlement())
onMounted(queryPurchaseSettlement);
</script>

