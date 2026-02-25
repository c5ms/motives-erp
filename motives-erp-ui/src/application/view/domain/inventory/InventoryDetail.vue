<template>
  <app-window v-model="show" height="85%" title="库存详情" width="1000px" @close="handleClose">
    <div v-if="detail.isLoading" class="text-center py-12">加载中...</div>
    <div v-else-if="detail.isReady && detail.data" class="space-y-4 p-4">
      <app-panel title="库存信息" :icon="Warehousing">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="库存ID">{{ detail.data.id }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <app-dict-render :dictionary="SysDictionary.InventoryStatus" :value="detail.data.status"/>
          </el-descriptions-item>
          <el-descriptions-item label="类型">
            <app-dict-render :dictionary="SysDictionary.InventoryType" :value="detail.data.type"/>
          </el-descriptions-item>
          <el-descriptions-item label="来源">
            <app-dict-render :dictionary="SysDictionary.InventorySource" :value="detail.data.source"/>
          </el-descriptions-item>
          <el-descriptions-item label="锁定">
            <app-tag v-if="detail.data.locked" type="warning">已锁定</app-tag>
            <app-tag v-else>未锁定</app-tag>
          </el-descriptions-item>
          <el-descriptions-item label="共享">
            <app-tag v-if="detail.data.shared" type="success">共享</app-tag>
            <app-tag v-else>不共享</app-tag>
          </el-descriptions-item>
          <el-descriptions-item label="物料" :span="2">
            <material-cell v-if="detail.data.material" :material="detail.data.material" :columns="2" show-main border/>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="供应商">
            <supplier-cell v-if="detail.data.supplier" :supplier="detail.data.supplier" border/>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="所在位置">
            <template v-if="detail.data.locationType === 'FACTORY' && detail.data.factory">
              <factory-cell :factory="detail.data.factory" border/>
            </template>
            <template v-else-if="detail.data.locationType === 'SUPPLIER' && detail.data.locationSupplier">
              <supplier-cell :supplier="detail.data.locationSupplier" border/>
            </template>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="相关业务" :span="2">
            <div v-if="detail.data.bulkOrder || detail.data.purchaseOrder" class="space-y-1">
              <bulk-order-cell v-if="detail.data.bulkOrder" :bulk-order="detail.data.bulkOrder" show-biz-type border/>
              <material-purchase-order-cell v-if="detail.data.purchaseOrder" :order="detail.data.purchaseOrder" border/>
            </div>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="总数量">
            <span class="font-semibold">{{ formatNumber(detail.data.totalQty) }}{{ unitLabel(detail.data.material?.purchaseUnit) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="可用数量">
            <span class="font-semibold text-orange-600">{{ formatNumber(detail.data.availableQty) }}{{ unitLabel(detail.data.material?.purchaseUnit) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="总量">
            <span>{{ formatNumber((detail.data.totalQty || 0) * (detail.data.material?.conversionRate ?? 1)) }}{{ unitLabel(detail.data.material?.baseUnit) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="可用(基本)">
            <span>{{ formatNumber((detail.data.availableQty || 0) * (detail.data.material?.conversionRate ?? 1)) }}{{ unitLabel(detail.data.material?.baseUnit) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="单价">{{ formatMoney(detail.data.unitPrice) }}</el-descriptions-item>
          <el-descriptions-item label="总价值">{{ formatMoney(detail.data.totalValue) }}</el-descriptions-item>
          <el-descriptions-item label="入库时间">
            {{ detail.data.stockInTime ? utils.formatter.date(detail.data.stockInTime, SystemFormats.datetime) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="出库时间">
            {{ detail.data.stockOutTime ? utils.formatter.date(detail.data.stockOutTime, SystemFormats.datetime) : '-' }}
          </el-descriptions-item>

        </el-descriptions>
      </app-panel>

      <app-panel title="库存日志" :icon="List">
        <el-table :data="logRows" border empty-text="暂无库存日志" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="70" align="center"/>
          <el-table-column label="方向" prop="way" width="80">
            <template #default="{row}">
              <app-dict-render :dictionary="SysDictionary.InventoryLogWay" :value="row.way"/>
            </template>
          </el-table-column>
          <el-table-column label="操作类型" prop="operation" width="140">
            <template #default="{row}">
              <app-dict-render :dictionary="SysDictionary.InventoryLogOperation" :value="row.operation"/>
            </template>
          </el-table-column>
          <el-table-column label="变更数量" prop="changeQty" align="right">
            <template #default="{row}">
              <span :class="(row.changeQty ?? 0) >= 0 ? 'text-green-600' : 'text-red-600'">
                {{ formatNumber(row.changeQty) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="操作时间" prop="logTime" width="170">
            <template #default="{row}">
              {{ row.logTime ? utils.formatter.date(row.logTime, SystemFormats.datetime) : '-' }}
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>
    <div v-else-if="!detail.isLoading" class="text-center py-12 text-gray-500">库存不存在</div>
  </app-window>
</template>

<script setup lang="ts">
import {ref, watch} from "vue";
import {List, Warehousing} from "@icon-park/vue-next";
import AppWindow from "@/framework/component/AppWindow.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import type { InventoryDto } from "@/application/model/dto/InventoryDto"
import type { InventoryLogDto } from "@/application/model/dto/InventoryLogDto"
import inventoryApi from "@/application/api/inventoryApi.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialPurchaseOrderCell from "@/application/view/support/cell/MaterialPurchaseOrderCell.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps<{
  modelValue: boolean;
  inventoryId?: number;
}>();

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void;
}>();

const show = ref(props.modelValue);
watch(() => props.modelValue, (v) => show.value = v);
watch(show, (v) => emits('update:modelValue', v));

const detail = useDataDetail<InventoryDto>();
const logRows = ref<InventoryLogDto[]>([]);

const formatMoney = (amount?: number | null) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: 'CNY', digits: 2});
};

const formatNumber = (value?: number | null) => {
  if (value == null) return '-';
  return utils.formatter.number(value, {digits: 2});
};

const unitLabel = (code?: string | null) => {
  if (!code) return '';
  return bizDictionary.MaterialUnit.findLabel(code) || code;
};

const loadDetail = async () => {
  if (!props.inventoryId) return;
  try {
    detail.startLoading();
    const [inventory, logs] = await Promise.all([
      inventoryApi.getById(props.inventoryId),
      inventoryApi.listLogs(props.inventoryId),
    ]);
    detail.load(inventory);
    logRows.value = logs || [];
  } finally {
    detail.finishLoading();
  }
};

const handleClose = () => {
  show.value = false;
};

watch([() => props.modelValue, () => props.inventoryId], ([modelVal, id]) => {
  if (modelVal && id) {
    loadDetail();
  }
}, {immediate: true});
</script>
