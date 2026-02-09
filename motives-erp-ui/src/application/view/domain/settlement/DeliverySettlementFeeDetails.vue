<template>
  <app-panel :icon="TableFile" title="扣补款明细">
    <div class="relative inline-block">
      <el-table :data="items"
                :summary-method="summaryMethod"
                border
                empty-text="暂无扣补款明细"
                show-summary
      >
        <el-table-column v-slot="{row}" align="center" label="费用类型" prop="name" width="200">
          <app-dict-render :dictionary="bizDictionary.FeeType" :value="row.name"/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" label="扣补款类型" prop="type" width="200">
          <app-dict-render :dictionary="SysDictionary.SettlementRequestOrderFeeDetailType" :value="row.type"/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="费用" prop="fee" width="200">
          <span :style="{color: row.type === SettlementRequestOrderFeeDetailType.DEDUCTION.name ? 'red' : row.type === SettlementRequestOrderFeeDetailType.ADDITION.name ? 'green' : 'blue'}">
            <span v-if="row.type === SettlementRequestOrderFeeDetailType.DEDUCTION.name">-</span>
            <span v-else-if="row.type === SettlementRequestOrderFeeDetailType.ADDITION.name">+</span>
            {{ row.fee != null ? utils.formatter.money(Math.abs(row.fee || 0), {currency: settlement.currency}) : '-' }}
          </span>
        </el-table-column>
        <el-table-column v-slot="{row}" header-align="center" label="备注" prop="remark" width="450">
          <span>{{ row.remark || '-' }}</span>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, toRefs, watch} from "vue";
import {TableFile} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type DeliverySettlementDto from "@/application/model/dto/DeliverySettlementDto";
import type SettlementRequestOrderFeeDetailDto from "@/application/model/dto/SettlementRequestOrderFeeDetailDto";
import deliverySettlementApi from "@/application/api/deliverySettlementApi.ts";
import utils from "@/framework/util/Utils.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SettlementRequestOrderFeeDetailType from "@/application/model/enums/SettlementRequestOrderFeeDetailType.ts";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";

const props = defineProps<{
  settlement: DeliverySettlementDto;
  settlementOrderId?: number;
}>();

const {settlement} = toRefs(props);

const items = ref<SettlementRequestOrderFeeDetailDto[]>([]);
const bulkOrders = ref<BulkOrderVo[]>([]);

const loadItems = async () => {
  if (!props.settlementOrderId) {
    items.value = [];
    return;
  }
  try {
    items.value = await deliverySettlementApi.feeDetails(props.settlementOrderId);
  } catch (error) {
    console.error('加载扣补款明细失败:', error);
    items.value = [];
  }
};

const loadBulkOrders = async () => {
  if (!settlement.value?.id) {
    bulkOrders.value = [];
    return;
  }
  try {
    bulkOrders.value = await deliverySettlementApi.bulkOrders(settlement.value.id);
  } catch (error) {
    console.error('加载销售订单列表失败:', error);
    bulkOrders.value = [];
  }
};

watch(() => props.settlementOrderId, () => {
  loadItems();
}, {immediate: false});

watch(() => settlement.value?.id, () => {
  loadBulkOrders();
}, {immediate: false});

defineExpose({
  loadItems
});

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || 'CNY';
  return utils.formatter.money(amount || 0, {currency});
};

const summaryMethod = ({columns, data}: { columns: any[]; data: SettlementRequestOrderFeeDetailDto[] }) => {
  const sums: (string | number)[] = [];
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计';
      return;
    }
    const columnLabel = column.label;
    if (columnLabel === '费用') {
      const totalAmount = data.reduce((sum, row) => {
        const fee = row.fee || 0;
        if (row.type === SettlementRequestOrderFeeDetailType.DEDUCTION.name) {
          return sum - fee;
        } else {
          return sum + fee;
        }
      }, 0);
      sums[index] = formatMoney(totalAmount);
    } else {
      sums[index] = '';
    }
  });
  return sums;
};
</script>
