<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ no }}</slot>
  </el-link>
  <app-window v-model="showDialog" :title="dialogTitle" height="90%" width="1200px" @close="showDialog = false">
    <div v-if="bulkOrderDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="bulkOrderDetail.isReady && bulkOrderDetail.data" class="space-y-4 p-4 overflow-auto">
      <div class="flex gap-4">
        <div v-if="bulkOrderDetail.data.image" class="shrink-0">
          <el-image :src="bulkOrderDetail.data.image" class="max-h-48 rounded border" fit="contain"/>
        </div>
        <div class="flex-1 min-w-0 space-y-4">
          <el-descriptions :column="2" border>
            <el-descriptions-item :span="2" label="订单编号">{{ bulkOrderDetail.data.no || '-' }}</el-descriptions-item>
            <el-descriptions-item :span="2" label="执行状态">
              <div class="flex flex-wrap gap-3 items-center">
                <div class="flex items-center gap-1.5">
                  <span class="text-gray-500 text-sm">单据</span>
                  <app-dict-render :dictionary="SysDictionary.BulkOrderStatus" :value="bulkOrderDetail.data.status"/>
                </div>
                <div class="flex items-center gap-1.5">
                  <span class="text-gray-500 text-sm">报价</span>
                  <app-dict-render :dictionary="SysDictionary.CompleteStatus" :value="bulkOrderDetail.data.quotationStatus"/>
                </div>
                <div class="flex items-center gap-1.5">
                  <span class="text-gray-500 text-sm">预算</span>
                  <app-dict-render :dictionary="SysDictionary.CompleteStatus" :value="bulkOrderDetail.data.budgetStatus"/>
                </div>
                <div class="flex items-center gap-1.5">
                  <span class="text-gray-500 text-sm">排产</span>
                  <app-dict-render :dictionary="SysDictionary.CompleteStatus" :value="bulkOrderDetail.data.scheduleStatus"/>
                </div>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="客户">{{ bulkOrderDetail.data.customer?.shortName || bulkOrderDetail.data.customer?.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="对外工厂">{{ bulkOrderDetail.data.factory?.shortName || bulkOrderDetail.data.factory?.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="订单款号">{{ bulkOrderDetail.data.styleNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="PO号">{{ [bulkOrderDetail.data.po, bulkOrderDetail.data.poItem].filter(Boolean).join('-') || '-' }}</el-descriptions-item>
            <el-descriptions-item label="产品品名">{{ bulkOrderDetail.data.productName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="产品款季">{{ bulkOrderDetail.data.season || '-' }}</el-descriptions-item>
            <el-descriptions-item label="成衣颜色">{{ bulkOrderDetail.data.color || '-' }}</el-descriptions-item>
            <el-descriptions-item label="大货件数">{{ bulkOrderDetail.data.totalQuantity ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="来单日期">{{ bulkOrderDetail.data.orderDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="大货交期">{{ bulkOrderDetail.data.deliveryDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="成衣单位">
              <app-dict-render :dictionary="bizDictionary.GarmentUnit" :value="bulkOrderDetail.data.unit"/>
            </el-descriptions-item>
            <el-descriptions-item label="成衣尺码">
              <div v-if="bulkOrderDetail.data.sizes?.length" class="flex flex-wrap gap-1">
                <app-tag v-for="(size, index) in bulkOrderDetail.data.sizes" :key="index">{{ size }}</app-tag>
              </div>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="报价单价">
              <span v-if="bulkOrderDetail.data.quotation?.unitPrice != null">{{ utils.formatter.money(bulkOrderDetail.data.quotation.unitPrice, {currency: bulkOrderDetail.data.quotation?.currency}) }}</span>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单单价">
              <span v-if="bulkOrderDetail.data.unitPrice != null">{{ utils.formatter.money(bulkOrderDetail.data.unitPrice, {currency: bulkOrderDetail.data.currency}) }}</span>
              <span v-else>-</span>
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
            <el-descriptions-item label="交货地址">{{ bulkOrderDetail.data.deliveryAddress || '-' }}</el-descriptions-item>
            <el-descriptions-item label="主面料">{{ bulkOrderDetail.data.mainFabric || '-' }}</el-descriptions-item>
            <el-descriptions-item label="主面料成分">{{ bulkOrderDetail.data.mainComposition || '-' }}</el-descriptions-item>
            <el-descriptions-item label="款式描述" label-width="8em" :span="2">{{ bulkOrderDetail.data.styleDescription }}</el-descriptions-item>
            <el-descriptions-item label="订单备注" label-width="8em" :span="2">{{ bulkOrderDetail.data.remark }}</el-descriptions-item>
          </el-descriptions>

          <el-descriptions :column="5" border title="关联信息" direction="vertical">
            <el-descriptions-item label="报价单">
              <span v-if="bulkOrderDetail.data.quotation">
                {{ bulkOrderDetail.data.quotation.no || '-' }}
                <span v-if="bulkOrderDetail.data.quotation.unitPrice != null" class="text-gray-500 ml-1">
                  ({{ utils.formatter.money(bulkOrderDetail.data.quotation.unitPrice, {currency: bulkOrderDetail.data.quotation?.currency}) }})
                </span>
              </span>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="物料清单">
              <bulk-bom-link v-if="bulkOrderDetail.data.bom?.id && bulkOrderDetail.data.bom?.no" :id="bulkOrderDetail.data.bom.id" :no="bulkOrderDetail.data.bom.no"/>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="预算单">
              <bulk-budget-link v-if="bulkOrderDetail.data.budget?.id && bulkOrderDetail.data.budget?.no" :id="bulkOrderDetail.data.budget.id" :no="bulkOrderDetail.data.budget.no"/>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="工艺书">
              <bulk-technic-link v-if="bulkOrderDetail.data.technic?.id && bulkOrderDetail.data.technic?.no" :id="bulkOrderDetail.data.technic.id" :no="bulkOrderDetail.data.technic.no"/>
              <span v-else>-</span>
            </el-descriptions-item>
          </el-descriptions>


        </div>
      </div>

      <div v-if="bulkOrderDetail.data.budgetItem" class="mt-4">
        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300 pb-1">预算明细</div>
        <el-descriptions :column="8" border direction="vertical">
          <el-descriptions-item label="加工费">
            <span v-if="bulkOrderDetail.data.budgetItem.processingFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budgetItem.processingFee, {currency: bulkOrderDetail.data.currency}) }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="物料费">
            <span v-if="(bulkOrderDetail.data.budgetItem.fabricFee ?? 0) + (bulkOrderDetail.data.budgetItem.accessoryFee ?? 0)">{{ utils.formatter.money((bulkOrderDetail.data.budgetItem.fabricFee ?? 0) + (bulkOrderDetail.data.budgetItem.accessoryFee ?? 0), {currency: bulkOrderDetail.data.currency}) }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="运输费">
            <span v-if="bulkOrderDetail.data.budgetItem.shippingFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budgetItem.shippingFee, {currency: bulkOrderDetail.data.currency}) }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="管理费">
            <span v-if="bulkOrderDetail.data.budgetItem.managementFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budgetItem.managementFee, {currency: bulkOrderDetail.data.currency}) }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="其他费">
            <span v-if="bulkOrderDetail.data.budgetItem.otherFee != null">{{ utils.formatter.money(bulkOrderDetail.data.budgetItem.otherFee, {currency: bulkOrderDetail.data.currency}) }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="总成本">
            <span v-if="bulkOrderDetail.data.budgetItem.totalCost != null">{{ utils.formatter.money(bulkOrderDetail.data.budgetItem.totalCost, {currency: bulkOrderDetail.data.currency}) }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="GP(%)">
            <span v-if="bulkOrderDetail.data.budgetItem.gp != null">{{ utils.formatter.number(bulkOrderDetail.data.budgetItem.gp, {digits: 2}) }}%</span>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <div v-if="bulkOrderDetail.data.items?.length" class="mt-4">
        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300 pb-1">订单明细</div>
        <el-table :data="bulkOrderDetail.data.items" border>
          <el-table-column :formatter="appGridFormatter.yesOrNo('样品','大货')" align="center" label="样品" prop="isSample" width="70"/>
          <el-table-column label="尺码" prop="size" width="100"/>
          <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="数量" prop="originalQuantity" width="100"/>
          <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="加裁数量" prop="additionalQuantity" width="100"/>
          <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="总数量" prop="totalQuantity" width="100"/>
          <el-table-column :formatter="appGridFormatter.suffix('%')" align="right" label="加裁率(%)" prop="additionalRate" width="90"/>
          <el-table-column label="样品类型" prop="sampleType" width="80" :formatter="appGridFormatter.dict(bizDictionary.SampleType)"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" label="交付日期" prop="deliveryDate" width="120"/>
          <el-table-column :formatter="appGridFormatter.yesOrNo('收费', '免费')" align="center" label="是否收费" prop="isCharge" width="90"/>
          <el-table-column label="备注" min-width="150" prop="remark" show-overflow-tooltip/>
        </el-table>
      </div>
    </div>
    <div v-else-if="!bulkOrderDetail.isLoading" class="text-center py-8 text-gray-500">订单不存在</div>
  </app-window>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto";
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
import BulkBomLink from "@/application/view/support/link/BulkBomLink.vue";
import BulkBudgetLink from "@/application/view/support/link/BulkBudgetLink.vue";
import BulkTechnicLink from "@/application/view/support/link/BulkTechnicLink.vue";

const props = defineProps<{
  no?: string;
}>();

const showDialog = ref(false);
const bulkOrderDetail = useDataDetail<BulkOrderDto>();

const dialogTitle = computed(() =>
  bulkOrderDetail.data?.no ? `订单详情 - ${bulkOrderDetail.data.no}` : "订单详情");

const loadBulkOrder = async () => {
  if (!props.no) return;
  try {
    bulkOrderDetail.startLoading();
    const bulkOrder = await bulkOrderApi.getByNo(props.no);
    bulkOrderDetail.load(bulkOrder);
  } finally {
    bulkOrderDetail.finishLoading();
  }
};

watch(showDialog, (newVal) => {
  if (newVal) loadBulkOrder();
});
</script>
