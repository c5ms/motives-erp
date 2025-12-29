<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ no }}</slot>
  </el-link>
  <app-window v-model="showDialog" title="订单详情" width="1200px" height="90%" @close="showDialog = false">
    <div v-if="bulkOrderDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="bulkOrderDetail.isReady && bulkOrderDetail.data" class="space-y-4 p-4">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号" :span="2">{{ bulkOrderDetail.data.no }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">
          <app-dict-render :dictionary="SysDictionary.BulkOrderType" :value="bulkOrderDetail.data.orderType"/>
        </el-descriptions-item>
        <el-descriptions-item label="执行状态">
          <div class="flex gap-3 items-center">
            <div class="flex items-center gap-1.5">
              <span class="text-gray-500 text-sm">单据</span>
              <app-dict-render :dictionary="SysDictionary.BulkOrderStatus" :value="bulkOrderDetail.data.status"/>
            </div>
            <span class="text-gray-300">|</span>
            <div class="flex items-center gap-1.5">
              <span class="text-gray-500 text-sm">报价</span>
              <app-dict-render :dictionary="SysDictionary.BulkOrderQuotationStatus" :value="bulkOrderDetail.data.quotationStatus"/>
            </div>
            <span class="text-gray-300">|</span>
            <div class="flex items-center gap-1.5">
              <span class="text-gray-500 text-sm">预算</span>
              <app-dict-render :dictionary="SysDictionary.BulkOrderBudgetStatus" :value="bulkOrderDetail.data.budgetStatus"/>
            </div>
            <span class="text-gray-300">|</span>
            <div class="flex items-center gap-1.5">
              <span class="text-gray-500 text-sm">排产</span>
              <app-dict-render :dictionary="SysDictionary.BulkOrderScheduleStatus" :value="bulkOrderDetail.data.scheduleStatus"/>
            </div>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="客户">{{ bulkOrderDetail.data.customer?.shortName || bulkOrderDetail.data.customer?.name }}</el-descriptions-item>
        <el-descriptions-item label="计划">
          <bulk-plan-detail-link v-if="bulkOrderDetail.data.bulkPlan?.id && bulkOrderDetail.data.bulkPlan?.no" :id="bulkOrderDetail.data.bulkPlan.id" :no="bulkOrderDetail.data.bulkPlan.no"/>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="客户单号">{{ bulkOrderDetail.data.customerOrderNo }}{{ bulkOrderDetail.data.customerOrderItemNo ? '-' + bulkOrderDetail.data.customerOrderItemNo : '' }}</el-descriptions-item>
        <el-descriptions-item label="订单款号">{{ bulkOrderDetail.data.styleNo }}</el-descriptions-item>
        <el-descriptions-item label="产品品名">{{ bulkOrderDetail.data.productName }}</el-descriptions-item>
        <el-descriptions-item label="产品款季">{{ bulkOrderDetail.data.season }}</el-descriptions-item>
        <el-descriptions-item label="成衣单位">
          <app-dict-render :dictionary="bizDictionary.GarmentUnit" :value="bulkOrderDetail.data.unit"/>
        </el-descriptions-item>
        <el-descriptions-item label="成衣尺码">
          <div class="flex flex-wrap gap-1">
            <app-tag v-for="(size, index) in bulkOrderDetail.data.sizes" :key="index">{{ size }}</app-tag>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="成衣颜色">
          <div class="flex flex-wrap gap-1">
            <app-tag v-for="(color, index) in bulkOrderDetail.data.colors" :key="index">{{ color }}</app-tag>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="来单日期">{{ bulkOrderDetail.data.orderDate }}</el-descriptions-item>
        <el-descriptions-item label="大货交期">{{ bulkOrderDetail.data.deliveryDate }}</el-descriptions-item>
        <el-descriptions-item label="报价单价">
          <span v-if="bulkOrderDetail.data.quotation">
            {{ utils.formatter.money(bulkOrderDetail.data.quotation?.unitPrice || 0, {currency: bulkOrderDetail.data.quotation?.currency}) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="订单单价">
          <span v-if="bulkOrderDetail.data.unitPrice">{{ utils.formatter.money(bulkOrderDetail.data.unitPrice, {currency: bulkOrderDetail.data.currency}) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="结算币种">
          <app-dict-render :dictionary="bizDictionary.Currency" :value="bulkOrderDetail.data.currency"/>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="bulkOrderDetail.data.paymentMethod"/>
        </el-descriptions-item>
        <el-descriptions-item label="价格条款">
          <app-dict-render :dictionary="bizDictionary.Incoterms" :value="bulkOrderDetail.data.incoterms"/>
        </el-descriptions-item>
        <el-descriptions-item label="交货地址">{{ bulkOrderDetail.data.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="款描述" :span="2">{{ bulkOrderDetail.data.styleDescription }}</el-descriptions-item>
        <el-descriptions-item label="订单备注" :span="2">{{ bulkOrderDetail.data.remark }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="bulkOrderDetail.data.budget">
        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300">预算信息</div>
        <el-descriptions :column="7" border direction="vertical">
          <el-descriptions-item label="加工费">
            <span v-if="bulkOrderDetail.data.budget.processingFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budget.processingFee, {currency: bulkOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="物料费">
            <span v-if="bulkOrderDetail.data.budget.materialFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budget.materialFee, {currency: bulkOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="运输费">
            <span v-if="bulkOrderDetail.data.budget.shippingFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budget.shippingFee, {currency: bulkOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="管理费">
            <span v-if="bulkOrderDetail.data.budget.managementFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budget.managementFee, {currency: bulkOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="其他费">
            <span v-if="bulkOrderDetail.data.budget.otherFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budget.otherFee, {currency: bulkOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="总费用">
            <span v-if="bulkOrderDetail.data.budget.totalFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budget.totalFee, {currency: bulkOrderDetail.data.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="GP(%)">
            <span v-if="bulkOrderDetail.data.budget.gp != null">{{ utils.formatter.number(bulkOrderDetail.data.budget.gp, {digits: 2}) }}%</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-if="bulkOrderDetail.data.items && bulkOrderDetail.data.items.length > 0">
        <div class="text-lg font-semibold mb-2  border-b border-b-gray-300">订单明细</div>
        <el-table :data="bulkOrderDetail.data.items" border>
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
      <div v-if="bulkOrderDetail.data.samples && bulkOrderDetail.data.samples.length > 0">
        <div class="text-lg font-semibold mb-2  border-b border-b-gray-300">样品明细</div>
        <el-table :data="bulkOrderDetail.data.samples" border>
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
    <div v-else-if="!bulkOrderDetail.isLoading" class="text-center py-8 text-gray-500">订单不存在</div>
  </app-window>
</template>

<script setup lang="ts">
import {ref, watch} from "vue";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import utils from "@/framework/util/Utils.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import AppWindow from "@/framework/component/AppWindow.vue";
import BulkPlanDetailLink from "@/application/view/component/bulk/BulkPlanDetailLink.vue";

const props = defineProps<{
  no?: string;
}>()

const showDialog = ref(false);
const bulkOrderDetail = useDataDetail<BulkOrderDto>();

const loadBulkOrder = async () => {
  if (!props.no) {
    return;
  }
  try {
    bulkOrderDetail.startLoading();
    const bulkOrder = await bulkOrderApi.getByNo(props.no);
    bulkOrderDetail.load(bulkOrder);
  } finally {
    bulkOrderDetail.finishLoading();
  }
};

watch(showDialog, (newVal) => {
  if (newVal) {
    loadBulkOrder();
  }
});
</script>
