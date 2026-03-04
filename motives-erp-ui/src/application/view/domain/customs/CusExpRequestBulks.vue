<template>
  <app-panel :icon="List" :is-loading="loading.isLoading" title="走货计划">
    <template #title>
      <span>走货计划</span>
      <span v-if="bulksList.length" class="ml-2 text-gray-500">（{{ bulksList.length }} 个）</span>
    </template>
    <template #buttons>
      <el-button v-if="canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="showBulkSelector = true">添加走货计划</el-button>
    </template>
    <el-table :data="bulksList" border empty-text="暂无走货计划" row-key="id" show-overflow-tooltip>
      <el-table-column label="走货编号" prop="no" width="140"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="客户" prop="customer.shortName" width="100"/>
      <el-table-column label="订单" width="130">
        <template #default="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="出货工厂" prop="outboundFactory.shortName" width="100"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="接单工厂" prop="takingFactory.shortName" width="100"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="发票号" prop="invoiceNo" width="110"/>
      <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="走货船期" prop="shipDate" width="100"/>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" label="付款方式" prop="paymentMethod" width="90"/>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" align="center" label="运输方式" prop="transportType" width="90"/>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Incoterms)" label="价格条款" prop="incoterms" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="85"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="单件毛重" prop="grossWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="单件净重" prop="netWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="挂法" prop="hangingMethod" width="90"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="纸箱箱型" prop="cartonType" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="纸箱数量" prop="cartonQuantity" width="85"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总价" prop="totalAmount" width="95"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="包装方式" prop="packing" width="90"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="备注" min-width="100" prop="remark" show-overflow-tooltip/>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentStatus)" align="center" label="运输状态" prop="status" width="90"/>
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="100">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showBulkSelector" :close-on-click-modal="false" title="选择走货计划" width="880px">
      <el-button :icon="Refresh" :loading="availableLoading" class="mb-2" @click="loadAvailableBulks">刷新</el-button>
      <el-table ref="bulkShipmentTableRef" :data="availableBulks" border empty-text="暂无可添加的走货计划" row-key="id" show-overflow-tooltip @row-click="handleRowClick" @selection-change="(rows: BulkShipmentDto[]) => selectedBulks = rows">
        <el-table-column align="center" type="selection" width="55"/>
        <el-table-column label="编号" prop="no" width="130"/>
        <el-table-column label="发票号" prop="invoiceNo" width="130"/>
        <el-table-column label="客户" prop="customer.shortName" width="100"/>
        <el-table-column label="订单" width="130">
          <template #default="{ row }">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column :formatter="(row: BulkShipmentDto) => row.shipDate ? utils.formatter.date(row.shipDate, SystemFormats.date) : ''" label="船期" prop="shipDate" width="110"/>
        <el-table-column align="right" label="走货数量" prop="shipQuantity" width="90"/>
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" align="center" label="运输方式" prop="transportType" width="110"/>
      </el-table>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="showBulkSelector = false">取消</el-button>
          <el-button :disabled="selectedBulks.length === 0" type="primary" @click="confirmAddBulks">确定添加 ({{ selectedBulks.length }})</el-button>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, useTemplateRef, watch} from "vue";
import {Delete, List, Plus, Refresh} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import cusExpRequestApi from "@/application/api/cusExpRequestApi.ts";
import type {CusExpRequestDto} from "@/application/model/dto/CusExpRequestDto"
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto"
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import {get} from "@vueuse/core";
import type {TableInstance} from "element-plus";

const props = defineProps<{
  requestId: number;
  canEdit: boolean;
}>();

const emit = defineEmits<{ (e: "updated", dto: CusExpRequestDto): void }>();

const loading = useLoading();
const bulksList = ref<BulkShipmentDto[]>([]);
const showBulkSelector = ref(false);
const availableBulks = ref<BulkShipmentDto[]>([]);
const availableLoading = ref(false);
const selectedBulks = ref<BulkShipmentDto[]>([]);
const bulkShipmentTableRef = useTemplateRef<TableInstance>("bulkShipmentTableRef");

async function loadBulks() {
  if (!props.requestId) return;
  try {
    loading.startLoading();
    bulksList.value = await cusExpRequestApi.listBulks(props.requestId);
  } finally {
    loading.finishLoading();
  }
}

async function loadAvailableBulks() {
  if (!props.requestId) return;
  try {
    availableLoading.value = true;
    availableBulks.value = await cusExpRequestApi.listAvailableBulkShipments(props.requestId);
  } finally {
    availableLoading.value = false;
  }
}

async function handleRemove(row: BulkShipmentDto) {
  const id = row.id;
  if (id == null || !props.requestId) return;
  try {
    await notifier.messageConfirm("确认从本报关委托移除该走货计划？");
    loading.startLoading();
    const saved = await cusExpRequestApi.removeBulk(props.requestId, id);
    notifier.messageSuccess("已移除");
    await loadBulks();
    emit("updated", saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? "移除失败");
  } finally {
    loading.finishLoading();
  }
}

async function confirmAddBulks() {
  const ids = selectedBulks.value.filter((s) => s.id != null).map((s) => s.id!);
  if (!ids.length || !props.requestId) return;
  try {
    loading.startLoading();
    const saved = await cusExpRequestApi.addBulks(props.requestId, ids);
    showBulkSelector.value = false;
    selectedBulks.value = [];
    notifier.messageSuccess("已添加");
    await loadBulks();
    emit("updated", saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? "添加失败");
  } finally {
    loading.finishLoading();
  }
}

function handleRowClick(row: BulkShipmentDto) {
  get(bulkShipmentTableRef)?.toggleRowSelection(row);
}

watch(() => props.requestId, (id) => {
  if (id) loadBulks();
}, {immediate: true});

watch(showBulkSelector, (visible) => {
  if (visible) loadAvailableBulks();
});
</script>
