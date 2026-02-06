<template>
  <app-page v-show="!id">
    <app-grid-view :grid="shippingSettlementGrid" pagination query-form-label-width="5em" show-query-form @query="queryShippingSettlement">

      <template #form>
        <app-grid-params-field label="出运单号">
          <el-input v-model="shippingSettlementGridParams.query.deliveryNo" clearable placeholder="请输入出运单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="shippingSettlementGridParams.query.status" :dictionary="SysDictionary.SettlementStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryShippingSettlement()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryShippingSettlement(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="shippingSettlementGrid.rows" border cell-class-name="bg-blue-100" height="100%" highlight-current-row row-key="id" show-overflow-tooltip @current-change="handleRowChange">
          <el-table-column v-slot="{row}" type="expand" width="50">
            <div class="p-3 bg-blue-50">
              <shipping-settlement-item-list :key="row.id"
                                             :currency="row.currency"
                                             :orders="row.orders || []"
                                             :settlement-id="row.id"
                                             :settlement-status="row.status"
                                             @saved="queryShippingSettlement"
                                             @view-order="handleViewOrder"/>
            </div>
          </el-table-column>
          <el-table-column label="出运单号" prop="deliveryNo" width="140"/>
          <el-table-column label="工厂" width="140">
            <template #default="{row}">
              {{ row.factory?.shortName || row.factory?.name || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.SettlementStatus)"/>
          <el-table-column label="应付金额" prop="totalAmount" v-slot="{row}" align="right" width="120">
            <span>{{ utils.formatter.money(row.totalAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="结算总金额" prop="settlementAmount" v-slot="{row}" align="right" width="120">
            <span>{{ utils.formatter.money(row.settlementAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="补款金额" prop="additionAmount" v-slot="{row}" align="right" width="120">
            <span>{{ utils.formatter.money(row.additionAmount!, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="扣款金额" prop="deductionAmount" v-slot="{row}" align="right" width="120">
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

  <shipping-settlement-edit v-if="id" :id="id!"/>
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
import shippingSettlementApi from "@/application/api/shippingSettlementApi.ts";
import type ShippingSettlementDto from "@/application/model/dto/ShippingSettlementDto";
import type ShippingSettlementQuery from "@/application/model/query/ShippingSettlementQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import {SystemFormats} from "@/application/common/const.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";
import ShippingSettlementEdit from "@/application/view/domain/settlement/ShippingSettlementEdit.vue";
import ShippingSettlementItemList from "@/application/view/domain/settlement/ShippingSettlementItemList.vue";

const shippingSettlementGrid = useDataGrid<ShippingSettlementDto>();
const shippingSettlementGridParams = useDataGridParams<ShippingSettlementQuery>({});
const {id, openById, onBackToList} = useOpenById();
const selectedSettlementId = ref<number | undefined>();
const router = useRouter();

const queryShippingSettlement = async (reset: boolean = false) => {
  try {
    reset && shippingSettlementGridParams.reset();
    shippingSettlementGrid.startLoading();
    const queryParams = {
      ...shippingSettlementGridParams.query,
      type: ['SHIPPING_SETTLEMENT']
    };
    const result = await shippingSettlementApi.query(queryParams, shippingSettlementGrid.pagination);
    shippingSettlementGrid.updatePage(result);
  } finally {
    shippingSettlementGrid.finishLoading();
  }
};

const handleRowChange = (row: ShippingSettlementDto | null) => {
  selectedSettlementId.value = row?.id;
};

const handleSettlement = async (row: ShippingSettlementDto) => {
  if (!row?.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('点击确认后会生成出运结算单，是否继续？');
    const order = await shippingSettlementApi.createOrder({
      settlementId: row.id
    });
    Notifier.messageSuccess('结算单创建成功');
    await queryShippingSettlement();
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

const handleComplete = async (row: ShippingSettlementDto) => {
  if (!row?.id) {
    return;
  }
  await Notifier.messageConfirm('完结后无法再进行结算,确认全部结算完成吗？');
  try {
    await shippingSettlementApi.complete(row.id);
    Notifier.messageSuccess('完结成功');
    await queryShippingSettlement();
  } catch (error) {
    console.error('完结结算失败:', error);
  }
};

const handleRollback = async (row: ShippingSettlementDto) => {
  if (!row?.id) {
    return;
  }
  await Notifier.messageConfirm('确认回退该结算吗？回退后可以继续进行结算操作。');
  try {
    await shippingSettlementApi.rollback(row.id);
    Notifier.messageSuccess('回退成功');
    await queryShippingSettlement();
  } catch (error) {
    console.error('回退结算失败:', error);
    Notifier.messageError('回退失败');
  }
};

const handleViewOrder = (data: { settlementId: number; orderId: number; orderNo?: string }) => {
  router.push({query: {id: data.settlementId, orderId: data.orderId, orderNo: data.orderNo}});
};

onBackToList(() => queryShippingSettlement());
onMounted(queryShippingSettlement);
</script>
