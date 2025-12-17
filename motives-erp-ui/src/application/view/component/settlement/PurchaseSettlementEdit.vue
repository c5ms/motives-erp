<template>
  <app-page :is-loading="isLoading" use-scroll>
    <div class="space-y-1" v-if="purchaseSettlementDetail">
      <app-panel title="结算信息" :icon="FileText" :is-loading="isLoading">
        <template #title>
          <span>采购结算项</span>
          <span class="ml-2">{{ purchaseSettlementDetail?.purchaseOrderNo || '-' }}(采购单号)</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.SettlementStatus" :value="purchaseSettlementDetail?.status"/>
        </template>
        <div>
          <el-form label-width="10em" class="pr-24">
            <div class="grid grid-cols-4">
              <el-form-item label="采购单号">
                <span>{{ purchaseSettlementDetail?.purchaseOrderNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="采购合同号">
                <span>{{ purchaseSettlementDetail?.purchaseContractNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="供应商">
                <span>{{ purchaseSettlementDetail?.supplier?.shortName || purchaseSettlementDetail?.supplier?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户">
                <span>{{ purchaseSettlementDetail?.customer?.shortName || purchaseSettlementDetail?.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="结算类型">
                <app-dict-render :dictionary="SysDictionary.PurchaseSettlementBizType" :value="purchaseSettlementDetail?.type"/>
              </el-form-item>
              <el-form-item label="结算状态">
                <app-dict-render :dictionary="SysDictionary.SettlementStatus" :value="purchaseSettlementDetail?.status"/>
              </el-form-item>
              <el-form-item label="付款币种">
                <app-dict-render :dictionary="bizDictionary.Currency" :value="purchaseSettlementDetail?.currency"/>
              </el-form-item>
              <el-form-item label="结汇方式">
                <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="purchaseSettlementDetail?.paymentMethod"/>
              </el-form-item>
              <el-form-item label="合同金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.contractAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="结算金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.totalAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="扣款金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.deductionAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="补款金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.additionAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="应付金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.payableAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="已付金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.paidAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="未付金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.unpaidAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="结算中金额">
                <span>{{ utils.formatter.money(purchaseSettlementDetail!.pendingAmount!, {currency: purchaseSettlementDetail!.currency}) }}</span>
              </el-form-item>
              <el-form-item label="生成时间">
                <span>{{ purchaseSettlementDetail?.createAt || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <app-panel title="结算项明细" :icon="TableFile">
        <el-table :data="settlementItems" border empty-text="暂无结算项" height="320">
          <el-table-column label="订单编号" prop="salesOrder.no" min-width="140">
            <template #default="{row}">
              <span>{{ row.salesOrder?.no || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="款号" prop="salesOrder.styleNo" min-width="120">
            <template #default="{row}">
              <span>{{ row.salesOrder?.styleNo || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="客户订单号" prop="salesOrder.customerOrderNo" min-width="160">
            <template #default="{row}">
              <span>
                {{row.salesOrder.customerOrderNo + (row.salesOrder.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '') }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="物料" prop="supplierMaterial.name" min-width="160">
            <template #default="{row}">
              <span>{{ row.supplierMaterial?.name || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="颜色" prop="supplierMaterial.name" min-width="160">
            <template #default="{row}">
              <span>{{ row.supplierMaterial?.name || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="规格说明" prop="supplierMaterial.specification" min-width="160">
            <template #default="{row}">
              <span>{{ row.supplierMaterial?.specification || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="已结算数量" prop="settledQuantity" width="120" align="right"/>
          <el-table-column label="采购数量" prop="quantity" width="120" align="right"/>
          <el-table-column label="采购单价" prop="price" width="120" align="right" :formatter="appGridFormatter.money()"/>
          <el-table-column label="结算单价" prop="adjustedPrice" width="120" align="right" :formatter="appGridFormatter.money()" />
          <el-table-column label="结算数量" prop="adjustedQuantity" width="120" align="right"/>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {ref} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import type PurchaseSettlementItemDto from "@/application/model/dto/PurchaseSettlementItemDto";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {FileText, TableFile} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  id: number;
}>()

const purchaseSettlementDetail = ref<PurchaseSettlementDto | null>(null);
const settlementItems = ref<PurchaseSettlementItemDto[]>([]);
const isLoading = ref(false);

const loadPurchaseSettlement = async () => {
  try {
    isLoading.value = true;
    const purchaseSettlement = await purchaseSettlementApi.getById(props.id);
    purchaseSettlementDetail.value = purchaseSettlement || null;
    if (purchaseSettlement?.id) {
      settlementItems.value = await purchaseSettlementApi.items(purchaseSettlement.id);
    } else {
      settlementItems.value = [];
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

