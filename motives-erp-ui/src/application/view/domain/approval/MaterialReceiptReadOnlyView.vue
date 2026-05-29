<template>
  <div class="space-y-2">
    <div class="bg-gray-50 rounded p-4">
      <div class="flex items-center justify-between mb-2">
        <span class="font-semibold text-lg">{{ receipt.no ?? '采购收料单' }}</span>
        <el-tag :type="statusTagType">{{ SysDictionary.MaterialReceiptStatus.findLabel(receipt.status) }}</el-tag>
      </div>
      <div class="grid grid-cols-4 gap-4 text-sm">
        <div>
          <span class="text-gray-500">供应商：</span>
          <span>{{ receipt.supplier?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">客户：</span>
          <span>{{ receipt.customer?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">采购单号：</span>
          <span>{{ receipt.purchaseOrder?.no ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">物料分类：</span>
          <span>{{ SysDictionary.MaterialCategory.findLabel(receipt.materialCategory) ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">收料状态：</span>
          <el-tag size="small" :type="receiveStatusTagType">{{ SysDictionary.MaterialReceiveStatus.findLabel(receipt.receiveStatus) ?? '-' }}</el-tag>
        </div>
        <div>
          <span class="text-gray-500">收料人：</span>
          <span>{{ receipt.receiver ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">批次日期：</span>
          <span>{{ receipt.batchDate ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">用途：</span>
          <span>{{ SysDictionary.PurchasePurpose.findLabel(receipt.purpose) ?? '-' }}</span>
        </div>
      </div>
    </div>

    <app-panel title="收料批次">
      <el-table v-if="receipt.items && receipt.items.length > 0" :data="receipt.items" border size="small">
        <el-table-column label="合同行号" prop="purchaseOrderEntryId" min-width="80" align="center" />
        <el-table-column label="供应商品号" min-width="130" v-slot="{ row }">
          <span>{{ row.material?.supplierArticle ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="品名" min-width="140" v-slot="{ row }">
          <span>{{ row.material?.invoiceName ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="颜色" min-width="80" v-slot="{ row }">
          <span>{{ row.material?.color ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="规格" min-width="100" v-slot="{ row }">
          <span>{{ row.material?.specification ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="用途" min-width="80" v-slot="{ row }">
          <span>{{ row.vasBomItem?.purpose ?? row.bulkMaterial?.purpose ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="大货订单" min-width="100" v-slot="{ row }">
          <span>{{ row.bulkOrder?.no ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="客户PO" min-width="100" v-slot="{ row }">
          <span>{{ row.bulkOrder?.po ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="款式编号" min-width="80" v-slot="{ row }">
          <span>{{ row.style?.styleNo ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="收料工厂" min-width="70" v-slot="{ row }">
          <span>{{ row.receiveFactory?.shortName ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="采购需求" min-width="80" align="right" v-slot="{ row }">
          <span>{{ row.productionMaterialRequest?.purchaseDemandQty != null ? utils.formatter.number(row.productionMaterialRequest.purchaseDemandQty, { digits: 2 }) : '-' }}</span>
        </el-table-column>
        <el-table-column label="预计数量" min-width="100" align="right" v-slot="{ row }">
          <span>{{ row.expectedQty != null ? utils.formatter.number(row.expectedQty, { digits: 2 }) : '-' }}</span>
        </el-table-column>
        <el-table-column label="实际入库" min-width="100" align="right" v-slot="{ row }">
          <span>{{ row.receiveQty != null ? utils.formatter.number(row.receiveQty, { digits: 2 }) : '-' }}</span>
        </el-table-column>
        <el-table-column :label="settlementLabel('结算数量')" min-width="110" align="right" v-slot="{ row }">
          <span>{{ row.settledQty != null ? utils.formatter.number(row.settledQty, { digits: 2 }) : '-' }}</span>
        </el-table-column>
        <el-table-column :label="settlementLabel('结算单价')" min-width="110" align="right" v-slot="{ row }">
          <span>{{ row.settledUnitPrice != null ? utils.formatter.money(row.settledUnitPrice, { currency: receipt.purchaseOrder?.currency ?? 'CNY' }) : '-' }}</span>
        </el-table-column>
        <el-table-column :label="settlementLabel('结算金额')" min-width="110" align="right" v-slot="{ row }">
          <span>{{ row.settledAmount != null ? utils.formatter.money(row.settledAmount, { currency: receipt.purchaseOrder?.currency ?? 'CNY' }) : '-' }}</span>
        </el-table-column>
        <el-table-column label="出运状态" min-width="90" align="center" v-slot="{ row }">
          <span>{{ SysDictionary.ShipmentProgress.findLabel(row.shipmentProgress) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="报关状态" min-width="90" align="center" v-slot="{ row }">
          <span>{{ SysDictionary.CustomsProgress.findLabel(row.customsProgress) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="备注" min-width="150" v-slot="{ row }">
          <span>{{ row.remark ?? '-' }}</span>
        </el-table-column>
      </el-table>
      <div v-else class="text-gray-500 text-sm">暂无收料批次</div>
    </app-panel>

    <app-panel title="发货信息">
      <el-table v-if="receipt.deliveryInfos && receipt.deliveryInfos.length > 0" :data="receipt.deliveryInfos" border size="small">
        <el-table-column label="工厂" prop="factoryName" min-width="150" />
        <el-table-column label="发货地址" prop="deliveryAddress" min-width="200" />
        <el-table-column label="联系人" prop="deliveryContact" min-width="100" />
        <el-table-column label="联系电话" prop="deliveryPhone" min-width="120" />
      </el-table>
      <div v-else class="text-gray-500 text-sm">暂无发货信息</div>
    </app-panel>

    <app-panel title="备注">
      <div class="text-sm">{{ receipt.remark ?? '-' }}</div>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import MaterialReceiptStatus from '@/application/model/enums/MaterialReceiptStatus.ts';
import MaterialReceiveStatus from '@/application/model/enums/MaterialReceiveStatus.ts';

const props = defineProps<{
  receipt: MaterialReceiptDto;
}>();

const statusTagType = computed(() => {
  const status = props.receipt.status;
  if (status === MaterialReceiptStatus.DRAFT.name) return 'warning';
  if (status === MaterialReceiptStatus.REVIEW.name) return 'info';
  if (status === MaterialReceiptStatus.EFFECTIVE.name) return 'success';
  if (status === MaterialReceiptStatus.CANCELED.name || status === MaterialReceiptStatus.REFUSE.name) return 'danger';
  return '';
});

const receiveStatusTagType = computed(() => {
  const status = props.receipt.receiveStatus;
  if (status === MaterialReceiveStatus.PENDING.name) return 'warning';
  if (status === MaterialReceiveStatus.RECEIVED.name) return 'success';
  return '';
});

const settlementLabel = (baseLabel: string) => {
  return props.receipt.settlementProgress === 'COMPLETED' ? `（实际）${baseLabel}` : `（预计）${baseLabel}`;
};
</script>
