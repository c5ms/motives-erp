<template>
  <app-panel :icon="Box" title="">
    <template #title>
      <span>{{ isMaterial ? '物料出运明细' : '出运货物明细' }}</span>
      （<span>{{ isMaterial ? materialShipments.length : shipments.length }} 条</span>）
    </template>
    <template #buttons>
      <template v-if="isEditingItemNo">
        <el-button :icon="Check" :loading="savingItemNo" type="success" @click="handleSaveItemNo">保存</el-button>
        <el-button :icon="Back" :disabled="savingItemNo" @click="handleCancelEditItemNo">取消</el-button>
      </template>
      <template v-else>
        <el-button :icon="Edit" @click="handleStartEditItemNo">编辑</el-button>
      </template>
      <el-button :icon="Refresh" :disabled="savingItemNo" @click="loadShipments()">刷新</el-button>
    </template>

    <el-table v-if="!isMaterial" :data="shipments" border empty-text="暂无大货出运（请先添加订舱委托）" row-key="id" show-overflow-tooltip>
      <el-table-column label="项号" width="100">
        <template #default="{ row }">
          <template v-if="isEditingItemNo">
            <el-input-number
              v-model="row.itemNo"
              :controls="false"
              :min="0"
              class="w-full"
              size="small"
            />
          </template>
          <template v-else>
            <span>{{ row.itemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="出运委托号" prop="deliveryRequest.no" width="140"/>
      <el-table-column label="走货发票号" prop="invoiceNo" width="140"/>
      <el-table-column label="客户" prop="customer.shortName" width="100"/>
      <el-table-column v-slot="{row}" label="订单" width="130">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
      </el-table-column>
      <el-table-column label="出货工厂" prop="outboundFactory.shortName" width="100"/>
      <el-table-column label="接单工厂" prop="takingFactory.shortName" width="100"/>
      <el-table-column label="加贸手册号" width="160">
        <template #default="{ row }">
          <template v-if="isEditingItemNo">
            <sas-npts-eml-selector v-model="row.emlHeadId" clearable placeholder="请选择加贸手册"/>
          </template>
          <template v-else>
            <span>{{ row.emlHead?.emlNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="手册项号" width="120">
        <template #default="{ row }">
          <template v-if="isEditingItemNo">
            <el-input-number
              v-model="row.emlItemNo"
              :controls="false"
              :min="0"
              class="w-full"
              size="small"
            />
          </template>
          <template v-else>
            <span>{{ row.emlItemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="走货发票号" prop="invoiceNo" width="110"/>
      <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" label="走货船期" prop="shipDate" width="105"/>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" label="付款方式" prop="paymentMethod" width="90"/>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" label="运输方式" prop="transportType" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="85"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="totalVolume" width="80"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总价值" prop="totalAmount" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总纸箱" prop="cartonQuantity" width="95"/>
      <el-table-column label="备注" min-width="100" prop="remark" show-overflow-tooltip/>
      <el-table-column v-slot="{row}" align="center" label="到仓情况" width="120" fixed="right">
        <div class="flex items-center justify-between px-2">
          <app-tag v-if="row.isStocked" size="small" type="success">已到仓</app-tag>
          <app-tag v-else size="small" type="info">未到仓</app-tag>
          <el-button :type="row.isStocked ? 'primary' : 'primary'" size="small" @click="handleToggleStocked(row)">
            {{ row.isStocked ? '未到仓' : '已到仓' }}
          </el-button>
        </div>
      </el-table-column>
    </el-table>

    <el-table v-else :data="materialShipments" border empty-text="暂无物料出运（请先添加订舱委托）" row-key="id" show-overflow-tooltip>
      <el-table-column label="项号" width="100">
        <template #default="{ row }">
          <template v-if="isEditingItemNo">
            <el-input-number
              v-model="row.itemNo"
              :controls="false"
              :min="0"
              class="w-full"
              size="small"
            />
          </template>
          <template v-else>
            <span>{{ row.itemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="合同" prop="contract.no" min-width="110"/>
      <el-table-column label="物料名称" min-width="120">
        <template #default="{ row }">{{ row.material?.invoiceName ?? row.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="供应商品号" prop="material.supplierArticle" width="110"/>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" label="采购单位" prop="material.purchaseUnit" width="85"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="供应商" prop="supplier.shortName" width="100"/>
      <el-table-column align="center" label="供应商自报关" width="110">
        <template #default="{ row }">
          <app-tag v-if="row.supplierCustoms" size="small" type="success">是</app-tag>
          <app-tag v-else size="small" type="info">否</app-tag>
        </template>
      </el-table-column>
      <el-table-column label="大货订单" width="100">
        <template #default="{ row }">{{ row.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" width="100">
        <template #default="{ row }">{{ row.customer?.shortName ?? row.customer?.name ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100">
        <template #default="{ row }">{{ row.style?.styleNo ?? row.style?.styleName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加贸手册号" width="160">
        <template #default="{ row }">
          <template v-if="isEditingItemNo">
            <sas-npts-eml-selector v-model="row.emlHeadId" clearable placeholder="请选择加贸手册"/>
          </template>
          <template v-else>
            <span>{{ row.emlHead?.emlNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="手册项号" width="120">
        <template #default="{ row }">
          <template v-if="isEditingItemNo">
            <el-input-number
              v-model="row.emlItemNo"
              :controls="false"
              :min="0"
              class="w-full"
              size="small"
            />
          </template>
          <template v-else>
            <span>{{ row.emlItemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="送仓编号" prop="warehouseNo" width="120"/>
      <el-table-column label="分票标注" width="140">
        <template #default="{ row }">
          <template v-if="isEditingItemNo">
            <el-input
              v-model.trim="row.splitLabel"
              size="small"
              clearable
              placeholder="请输入分票标注"
            />
          </template>
          <template v-else>
            <span>{{ row.splitLabel ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="采购数量" prop="purchaseSchedule.purchaseQuantity" width="95"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="海关编码" prop="hsCode" width="110"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="出运数量" prop="shipQuantity" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="totalVolume" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总金额" prop="totalAmount" width="95"/>
      <el-table-column v-slot="{ row }" align="center" label="到仓情况" width="120" fixed="right">
        <div class="flex items-center justify-between px-2">
          <app-tag v-if="row.isStocked" size="small" type="success">已到仓</app-tag>
          <app-tag v-else size="small" type="info">未到仓</app-tag>
          <el-button type="primary" size="small" @click="handleToggleMaterialStocked(row)">
            {{ row.isStocked ? '未到仓' : '已到仓' }}
          </el-button>
        </div>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import {Back, Box, Check, Edit, Refresh} from "@element-plus/icons-vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {DeliveryBookingDto} from "@/application/model/dto/DeliveryBookingDto"
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto"
import type {MaterialPurchaseShipmentDto} from "@/application/model/dto/MaterialPurchaseShipmentDto"
import deliveryBookingApi from "@/application/api/deliveryBookingApi.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import notifier from "@/framework/util/Notifier.ts";
import AppTag from "@/framework/component/AppTag.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";

const props = defineProps<{
  booking: DeliveryBookingDto | null;
}>();

const isMaterial = computed(() => props.booking?.goodType === 'MATERIAL');
const shipments = ref<BulkShipmentDto[]>([]);
const materialShipments = ref<MaterialPurchaseShipmentDto[]>([]);

// 手册号/项号编辑模式（按钮在表格右上角）
const isEditingItemNo = ref(false);
const savingItemNo = ref(false);
const originalItemMap = ref<Record<number, { headId: number | null; emlItemNo: number | null; splitLabel: string | null; lineItemNo: number | null }>>({});

const loadShipments = async () => {
  if (!props.booking?.id) return;
  if (isMaterial.value) {
    materialShipments.value = await deliveryBookingApi.listMaterialShipments(props.booking.id);
  } else {
    shipments.value = await deliveryBookingApi.listBulkShipments(props.booking.id);
  }
};

const handleToggleStocked = async (row: BulkShipmentDto) => {
  if (!row.id) return;
  const newStatus = !row.isStocked;
  try {
    await notifier.messageConfirm(newStatus ? '确认标记为已到仓？' : '确认标记为未到仓？');
    await deliveryBookingApi.markStocked(row.id, newStatus);
    notifier.messageSuccess('操作成功');
    await loadShipments();
  } catch (e) {
    notifier.messageError((e as Error)?.message || '操作失败');
  }
};

const handleToggleMaterialStocked = async (row: MaterialPurchaseShipmentDto) => {
  if (!row.id) return;
  const newStatus = !row.isStocked;
  try {
    await notifier.messageConfirm(newStatus ? '确认标记为已到仓？' : '确认标记为未到仓？');
    await deliveryBookingApi.markMaterialShipmentStocked(row.id, newStatus);
    notifier.messageSuccess('操作成功');
    await loadShipments();
  } catch (e) {
    notifier.messageError((e as Error)?.message || '操作失败');
  }
};

const handleStartEditItemNo = () => {
  const map: Record<number, { headId: number | null; emlItemNo: number | null; splitLabel: string | null; lineItemNo: number | null }> = {};
  if (isMaterial.value) {
    for (const r of materialShipments.value) {
      if (r.id != null) map[r.id] = { headId: r.emlHeadId ?? null, emlItemNo: r.emlItemNo ?? null, splitLabel: r.splitLabel ?? null, lineItemNo: r.itemNo ?? null };
    }
  } else {
    for (const r of shipments.value) {
      if (r.id != null) map[r.id] = { headId: r.emlHeadId ?? null, emlItemNo: r.emlItemNo ?? null, splitLabel: null, lineItemNo: r.itemNo ?? null };
    }
  }
  originalItemMap.value = map;
  isEditingItemNo.value = true;
};

const handleCancelEditItemNo = async () => {
  isEditingItemNo.value = false;
  originalItemMap.value = {};
  await loadShipments();
};

const handleSaveItemNo = async () => {
  if (!props.booking?.id) return;
  try {
    savingItemNo.value = true;
    const updates: Array<Promise<any>> = [];

    if (isMaterial.value) {
      for (const row of materialShipments.value) {
        if (row.id == null) continue;
        const original = originalItemMap.value[row.id] ?? { headId: null, emlItemNo: null, splitLabel: null, lineItemNo: null };
        const nextHead = row.emlHeadId ?? null;
        const nextEmlItem = row.emlItemNo ?? null;
        const nextSplit = row.splitLabel?.trim() ?? null;
        const nextLineItem = row.itemNo ?? null;
        if (original.headId === nextHead && original.emlItemNo === nextEmlItem && (original.splitLabel ?? '') === (nextSplit ?? '') && original.lineItemNo === nextLineItem) continue;
        updates.push(deliveryBookingApi.updateMaterialShipmentEmlItemNo(row.id, nextHead ?? undefined, nextEmlItem ?? undefined, nextSplit ?? undefined, nextLineItem ?? undefined));
      }
    } else {
      for (const row of shipments.value) {
        if (row.id == null) continue;
        const original = originalItemMap.value[row.id] ?? { headId: null, emlItemNo: null, splitLabel: null, lineItemNo: null };
        const nextHead = row.emlHeadId ?? null;
        const nextEmlItem = row.emlItemNo ?? null;
        const nextLineItem = row.itemNo ?? null;
        if (original.headId === nextHead && original.emlItemNo === nextEmlItem && original.lineItemNo === nextLineItem) continue;
        updates.push(deliveryBookingApi.updateBulkShipmentEmlItemNo(row.id, nextHead ?? undefined, nextEmlItem ?? undefined, nextLineItem ?? undefined));
      }
    }

    if (updates.length === 0) {
      isEditingItemNo.value = false;
      originalItemMap.value = {};
      return;
    }

    await Promise.all(updates);
    notifier.messageSuccess('已保存');
    isEditingItemNo.value = false;
    originalItemMap.value = {};
    await loadShipments();
  } catch (e) {
    notifier.messageError((e as Error)?.message || '保存失败');
  } finally {
    savingItemNo.value = false;
  }
};

watch(() => props.booking?.version, () => {
  loadShipments();
}, {immediate: true});

watch(isMaterial, () => {
  // 切换货物类型时退出编辑态，避免两张表状态串联
  isEditingItemNo.value = false;
  originalItemMap.value = {};
});
</script>
