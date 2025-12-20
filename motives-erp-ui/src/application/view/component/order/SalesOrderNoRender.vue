<template>
  <span class="inline-block cursor-pointer text-primary hover:underline" @click="showDialog = true">{{ no }}</span>
  <app-window v-model="showDialog" title="订单详情" width="1200px" height="90%" @close="showDialog = false" >
    <div v-if="salesOrderDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="salesOrderDetail.isReady && salesOrderDetail.data" class="space-y-4 p-4">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号" :span="2">{{ salesOrderDetail.data.no }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">
          <app-dict-render :dictionary="SysDictionary.SalesOrderType" :value="salesOrderDetail.data.orderType"/>
        </el-descriptions-item>
        <el-descriptions-item label="执行状态">
          <div class="flex gap-3 items-center">
            <div class="flex items-center gap-1.5">
              <span class="text-gray-500 text-sm">单据</span>
              <app-dict-render :dictionary="SysDictionary.SalesOrderStatus" :value="salesOrderDetail.data.status"/>
            </div>
            <span class="text-gray-300">|</span>
            <div class="flex items-center gap-1.5">
              <span class="text-gray-500 text-sm">报价</span>
              <app-dict-render :dictionary="SysDictionary.SalesOrderQuotationStatus" :value="salesOrderDetail.data.quotationStatus"/>
            </div>
            <span class="text-gray-300">|</span>
            <div class="flex items-center gap-1.5">
              <span class="text-gray-500 text-sm">预算</span>
              <app-dict-render :dictionary="SysDictionary.SalesOrderBudgetStatus" :value="salesOrderDetail.data.budgetStatus"/>
            </div>
            <span class="text-gray-300">|</span>
            <div class="flex items-center gap-1.5">
              <span class="text-gray-500 text-sm">排产</span>
              <app-dict-render :dictionary="SysDictionary.SalesOrderScheduleStatus" :value="salesOrderDetail.data.scheduleStatus"/>
            </div>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="客户">{{ salesOrderDetail.data.customerName }}</el-descriptions-item>
        <el-descriptions-item label="客户单号">{{ salesOrderDetail.data.customerOrderNo }}{{ salesOrderDetail.data.customerOrderItemNo ? '-' + salesOrderDetail.data.customerOrderItemNo : '' }}</el-descriptions-item>
        <el-descriptions-item label="订单款号">{{ salesOrderDetail.data.styleNo }}</el-descriptions-item>
        <el-descriptions-item label="产品品名">{{ salesOrderDetail.data.productName }}</el-descriptions-item>
        <el-descriptions-item label="产品款季">{{ salesOrderDetail.data.season }}</el-descriptions-item>
        <el-descriptions-item label="成衣单位">
          <app-dict-render :dictionary="bizDictionary.GarmentUnit" :value="salesOrderDetail.data.unit"/>
        </el-descriptions-item>
        <el-descriptions-item label="成衣尺码">
          <div class="flex flex-wrap gap-1">
            <app-tag v-for="(size, index) in salesOrderDetail.data.sizes" :key="index">{{ size }}</app-tag>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="成衣颜色">
          <div class="flex flex-wrap gap-1">
            <app-tag v-for="(color, index) in salesOrderDetail.data.colors" :key="index">{{ color }}</app-tag>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="来单日期">{{ salesOrderDetail.data.orderDate }}</el-descriptions-item>
        <el-descriptions-item label="大货交期">{{ salesOrderDetail.data.deliveryDate }}</el-descriptions-item>
        <el-descriptions-item label="报价单价">
          <span v-if="salesOrderDetail.data.quotation">
            {{ utils.formatter.money(salesOrderDetail.data.quotation?.unitPrice || 0, {currency: salesOrderDetail.data.quotation?.currency}) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="订单单价">
          <span v-if="salesOrderDetail.data.unitPrice">{{ utils.formatter.money(salesOrderDetail.data.unitPrice, {currency: salesOrderDetail.data.currency}) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="结算币种">
          <app-dict-render :dictionary="bizDictionary.Currency" :value="salesOrderDetail.data.currency"/>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="salesOrderDetail.data.paymentMethod"/>
        </el-descriptions-item>
        <el-descriptions-item label="价格条款">
          <app-dict-render :dictionary="bizDictionary.Incoterms" :value="salesOrderDetail.data.incoterms"/>
        </el-descriptions-item>
        <el-descriptions-item label="交货地址">{{ salesOrderDetail.data.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="款描述" :span="2">{{ salesOrderDetail.data.styleDescription }}</el-descriptions-item>
        <el-descriptions-item label="订单备注" :span="2">{{ salesOrderDetail.data.remark }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="salesOrderDetail.data.budget">
        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300">预算信息</div>
        <el-descriptions :column="7" border direction="vertical">
          <el-descriptions-item label="加工费">
            <span v-if="salesOrderDetail.data.budget.processingFee != null">{{ utils.formatter.money(salesOrderDetail.data.budget.processingFee, {currency: salesOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="物料费">
            <span v-if="salesOrderDetail.data.budget.materialFee != null">{{ utils.formatter.money(salesOrderDetail.data.budget.materialFee, {currency: salesOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="运输费">
            <span v-if="salesOrderDetail.data.budget.shippingFee != null">{{ utils.formatter.money(salesOrderDetail.data.budget.shippingFee, {currency: salesOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="管理费">
            <span v-if="salesOrderDetail.data.budget.managementFee != null">{{ utils.formatter.money(salesOrderDetail.data.budget.managementFee, {currency: salesOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="其他费">
            <span v-if="salesOrderDetail.data.budget.otherFee != null">{{ utils.formatter.money(salesOrderDetail.data.budget.otherFee, {currency: salesOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="总费用">
            <span v-if="salesOrderDetail.data.budget.totalFee != null">{{ utils.formatter.money(salesOrderDetail.data.budget.totalFee, {currency: salesOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="GP(%)">
            <span v-if="salesOrderDetail.data.budget.gp != null">{{ utils.formatter.number(salesOrderDetail.data.budget.gp, {digits: 2}) }}%</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-if="salesOrderDetail.data.items && salesOrderDetail.data.items.length > 0">
        <div class="text-lg font-semibold mb-2  border-b border-b-gray-300">订单明细</div>
        <el-table :data="salesOrderDetail.data.items" border>
          <el-table-column label="颜色" prop="color" width="120"/>
          <el-table-column label="外文颜色" prop="colorEn" width="120"/>
          <el-table-column label="色号" prop="colorCode" width="120"/>
          <el-table-column label="尺码" prop="size" width="120"/>
          <el-table-column label="订单数量" prop="originalQuantity" width="120" align="right" :formatter="appGridFormatter.number(0)"/>
          <el-table-column label="加裁数量" prop="cuttingQuantity" width="120" align="right" :formatter="appGridFormatter.number(0)"/>
          <el-table-column label="总数量" prop="totalQuantity" width="120" align="right" :formatter="appGridFormatter.number(0)"/>
          <el-table-column label="加裁率(%)" prop="cuttingRate" width="120" align="right" :formatter="appGridFormatter.suffix('%')"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
        </el-table>
      </div>
      <div v-if="salesOrderDetail.data.samples && salesOrderDetail.data.samples.length > 0">
        <div class="text-lg font-semibold mb-2  border-b border-b-gray-300">样品明细</div>
        <el-table :data="salesOrderDetail.data.samples" border>
          <el-table-column label="样品类型" prop="name" width="150"/>
          <el-table-column label="交付时间" prop="deliveryTime" width="150" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="颜色" prop="color" width="150"/>
          <el-table-column label="尺码" prop="size" width="150"/>
          <el-table-column label="数量" prop="originalQuantity" width="150" align="right" :formatter="appGridFormatter.number(0)"/>
          <el-table-column label="是否收费" prop="isCharge" width="150" align="center" :formatter="appGridFormatter.yesOrNo('收费', '免费')"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
        </el-table>
      </div>
    </div>
    <div v-else-if="!salesOrderDetail.isLoading" class="text-center py-8 text-gray-500">订单不存在</div>
  </app-window>
</template>

<script setup lang="ts">
import {ref, watch} from "vue";
import type SalesOrderDto from "@/application/model/dto/SalesOrderDto";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import utils from "@/framework/util/Utils.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import AppWindow from "@/framework/component/AppWindow.vue";

const props = defineProps<{
  no: string;
}>()

const showDialog = ref(false);
const salesOrderDetail = useDataDetail<SalesOrderDto>();

const loadSalesOrder = async () => {
  if (!props.no) {
    return;
  }
  try {
    salesOrderDetail.startLoading();
    const salesOrder = await salesOrderApi.getByNo(props.no);
    salesOrderDetail.load(salesOrder);
  } finally {
    salesOrderDetail.finishLoading();
  }
};

watch(showDialog, (newVal) => {
  if (newVal) {
    loadSalesOrder();
  }
});
</script>

<style scoped>
.text-primary {
  color: var(--el-color-primary);
}
</style>
