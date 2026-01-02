<template>
  <app-page v-show="!id">
    <app-grid-view :grid="purchaseSettlementGrid" pagination query-form-label-width="5em" show-query-form @query="queryPurchaseSettlement">

      <template #form>
        <app-grid-params-field label="采购合同号">
          <el-input v-model="purchaseSettlementGridParams.query.purchaseContractNo" clearable placeholder="请输入采购合同号"/>
        </app-grid-params-field>
        <app-grid-params-field label="类型">
          <app-dict-select v-model="purchaseSettlementGridParams.query.type" :dictionary="SysDictionary.PurchaseSettlementBizType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="purchaseSettlementGridParams.query.status" :dictionary="SysDictionary.SettlementStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryPurchaseSettlement()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryPurchaseSettlement(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="purchaseSettlementGrid.rows" border cell-class-name="bg-blue-100" height="100%" highlight-current-row native-scrollbar row-key="id" show-overflow-tooltip style="width: 100%" @current-change="handleRowChange">
          <el-table-column v-slot="{row}" type="expand" width="50">
            <div class="p-3 bg-blue-50">
              <purchase-settlement-item-list :key="row.id"
                                             :currency="row.currency"
                                             :orders="row.orders || []"
                                             :settlement-id="row.id"
                                             :settlement-status="row.status"
                                             @saved="queryPurchaseSettlement"
                                             @view-order="handleViewOrder"/>
            </div>
          </el-table-column>
          <el-table-column label="采购合同号" prop="purchaseContractNo" width="140"/>
          <el-table-column label="自定义合同号" prop="purchaseCustomContractNo" width="140"/>
          <el-table-column label="供应商" width="140">
            <template #default="{row}">
              {{ row.supplier?.shortName || row.supplier?.name || '-' }}
            </template>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PurchaseSettlementBizType)" align="center" label="类型" prop="type" width="120"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.SettlementStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column v-slot="{row}" align="right" label="应付金额" prop="totalAmount" width="120">
            <span>{{ utils.formatter.money(row.totalAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="结算金额" prop="settlementAmount" width="120">
            <span>{{ utils.formatter.money(row.settlementAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="补款金额" prop="additionAmount" width="120">
            <span>{{ utils.formatter.money(row.additionAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="扣款金额" prop="deductionAmount" width="120">
            <span>{{ utils.formatter.money(row.deductionAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="已付金额" prop="paidAmount" width="120">
            <span>{{ utils.formatter.money(row.paidAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Currency)" align="center" label="币种" prop="currency" width="80"/>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)" label="结汇方式" prop="paymentMethod" width="120"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="结算生成时间" prop="createAt" width="160"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="180">
            <el-button v-if="row.status === SettlementStatus.PENDING.name" :icon="CheckOne" type="primary" @click="handleSettlement(row)">结算</el-button>
            <el-button v-if="row.status === SettlementStatus.PENDING.name" :icon="CheckOne" type="success" @click="handleComplete(row)">完结</el-button>
            <el-button v-if="row.status === SettlementStatus.COMPLETED.name" :icon="Back" type="warning" @click="handleRollback(row)">回退</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-page v-if="id" animated use-scroll>
    <purchase-settlement-edit :id="id!"/>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref} from "vue";
import {useRouter} from "vue-router";
import {Back, CheckOne, Search, Undo} from "@icon-park/vue-next";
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
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";

const purchaseSettlementGrid = useDataGrid<PurchaseSettlementDto>();
const purchaseSettlementGridParams = useDataGridParams<PurchaseSettlementQuery>({});
const {id, openById, onBackToList} = useOpenById()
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
      settlementId: row.id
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

const handleViewOrder = (data: { settlementId: number; orderId: number; orderNo?: string }) => {
  router.push({query: {id: data.settlementId, orderId: data.orderId, orderNo: data.orderNo}});
};

onBackToList(() => queryPurchaseSettlement())
onMounted(queryPurchaseSettlement);
</script>

