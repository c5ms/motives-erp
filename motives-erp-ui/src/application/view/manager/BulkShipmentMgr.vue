<template>
  <app-page class="bulk-shipment-mgr">
    <div class="flex h-full space-x-1">
      <app-panel class="w-96" title="排产计划" :icon="Calendar">
        <template #buttons>
          <el-button :icon="Refresh" :loading="scheduleGrid.isLoading" size="small" @click="loadScheduleList">刷新</el-button>
        </template>
        <div class="space-y-2 p-1">
          <div class="rounded-xl border p-2.5 cursor-pointer transition-all duration-150 hover:border-blue-300 "
               :class="{
                 'border-blue-400 bg-blue-200 ring-1 ring-blue-200': selectedScheduleDto == null,
                 'border-gray-200': selectedScheduleDto!=null
               }"
               @click="onScheduleSelectAll">
            <div class="text-sm font-medium text-gray-700">全部</div>
          </div>
          <div v-for="s in scheduleGrid.rows" :key="s.id" class="rounded-xl border p-2 cursor-pointer transition-all duration-150 hover:border-blue-300 hover:bg-blue-50/80"
               :class="{
            'border-blue-400 bg-blue-50 ring-1 ring-blue-200 ': selectedScheduleDto === s,
            'border-gray-200 ': selectedScheduleDto !== s
               }"
               @click="onScheduleSelect(s)">
            <div class="space-y-2.5 text-xs">
              <div class="font-semibold  flex justify-between border-b border-gray-200 pb-1">
                <div>
                  <bulk-order-link class="text-base" :no="s.bulkOrder?.no"/>
                </div>
                <div class="space-x-2">
                  <span class="truncate">{{ s.customer?.shortName ?? '–' }}</span>
                  <span class="truncate">{{ s.style?.styleNo ?? '–' }}</span>
                </div>
              </div>
              <div class="grid grid-cols-2 gap-x-3 gap-y-1 ">
                <div class="flex items-baseline gap-1.5">
                  <span class="shrink-0 text-gray-400 w-14">客户订单</span>
                  <span class="truncate">{{ [s.bulkOrder?.po, s.bulkOrder?.poItem].filter(Boolean).join('-') || '–' }}</span>
                </div>
                <div class="flex items-baseline gap-1.5">
                  <span class="shrink-0 text-gray-400 w-14">生产工厂</span>
                  <span class="truncate">{{ s.factory?.shortName ?? '–' }}</span>
                </div>
                <div class=" flex items-baseline gap-1.5">
                  <span class="shrink-0 text-gray-400 w-14">排产数量</span>
                  <span class="tabular-nums">{{ s.quantity ?? '–' }}</span>
                </div>
                <div class=" flex items-baseline gap-1.5">
                  <span class="shrink-0 text-gray-400 w-14">已走货量</span>
                  <span class="tabular-nums">{{ s.deliveredQty ?? '–' }}</span>
                </div>
              </div>
              <div>
                <progress-line :total="s.quantity??0" :value="s.deliveredQty??0" warning-if-overflow/>
              </div>
            </div>
          </div>
        </div>
      </app-panel>

      <app-grid-view :grid="shipmentGrid" pagination query-form-label-width="5em" show-query-form @query="queryShipment" class="grow">
        <template #form>
          <app-grid-param label="计划编号">
            <el-input v-model.trim="shipmentGridParams.query.no" clearable placeholder="请输入计划编号"/>
          </app-grid-param>
          <app-grid-param label="大货订单号">
            <el-input v-model.trim="shipmentGridParams.query.bulkOrderNo" clearable placeholder="请输入大货订单号"/>
          </app-grid-param>
          <app-grid-param label="款式">
            <style-select-v2 v-model="shipmentGridParams.query.styleId" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="shipmentGridParams.query.customerId" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="发票号">
            <el-input v-model.trim="shipmentGridParams.query.invoiceNo" clearable placeholder="请输入发票号"/>
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="shipmentGridParams.query.status" :dictionary="SysDictionary.BulkShipmentStatus" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="创建时间">
            <el-date-picker v-model="shipmentGridParams.query.createAtStart" clearable placeholder="开始日期" type="date" value-format="YYYY-MM-DD"/>
          </app-grid-param>
          <app-grid-param label="至">
            <el-date-picker v-model="shipmentGridParams.query.createAtEnd" clearable placeholder="结束日期" type="date" value-format="YYYY-MM-DD"/>
          </app-grid-param>
        </template>
        <template #title>
          <el-button :icon="Plus" :disabled="!selectedScheduleDto" type="primary" @click="handleCreate()">新建</el-button>
        </template>
        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryShipment()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryShipment(true)">重置</el-button>
        </template>
        <template #data>
          <el-table :data="shipmentGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
            <el-table-column :formatter="appGridFormatter.link(handleEdit)" label="走货编号" prop="no" width="140"/>
            <el-table-column label="走货发票号" prop="invoiceNo" width="110"/>
            <el-table-column label="最后一次" prop="isFinal" align="center" width="90" :formatter="appGridFormatter.onTrue('最后一次走货', 'success')"/>
            <el-table-column label="状态" prop="status" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentStatus)"/>
            <el-table-column label="订单客户" prop="customer.shortName" width="100"/>
            <el-table-column label="订单款号" prop="style.styleNo" width="100"/>
            <el-table-column label="订单款描" prop="bulkOrder.styleDescription" width="100"/>
            <el-table-column label="出货工厂" prop="outboundFactory.shortName" width="100"/>
            <el-table-column label="接单工厂" prop="takingFactory.shortName" width="100"/>
            <el-table-column label="手册工厂" width="100" show-overflow-tooltip>
              <template #default="{ row }">{{ row.emlFactory?.shortName ?? row.emlFactory?.name ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="手册编号" prop="emlHead.emlNo" width="120"/>
            <el-table-column label="大货订单号" width="130" v-slot="{row}">
              <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
            </el-table-column>
            <el-table-column label="加工合同号" prop="productionSchedule.contractNo" width="130"/>
            <el-table-column label="出运委托号" width="130" v-slot="{row}">
              <el-link v-if="row.deliveryRequest?.id" type="primary" @click="handleOpenDeliveryRequest(row)">{{ row.deliveryRequest?.no ?? '-' }}</el-link>
            </el-table-column>
            <el-table-column label="走货船期" prop="shipDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
            <el-table-column label="付款方式" prop="paymentMethod" width="90" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)"/>
            <el-table-column label="运输方式" prop="transportType" width="90" :formatter="appGridFormatter.dict(SysDictionary.TransportType)"/>
            <el-table-column label="价格条款" prop="incoterms" width="90" :formatter="appGridFormatter.dict(BizDictionary.Incoterms)"/>
            <el-table-column label="走货数量" prop="shipQuantity" width="85" align="right" :formatter="appGridFormatter.number(0)"/>
            <el-table-column label="实际到仓数量" prop="stockedQuantity" width="95" align="right" :formatter="appGridFormatter.number(0)"/>
            <el-table-column label="单件毛重" prop="grossWeight" width="90" align="right" :formatter="appGridFormatter.number(3)"/>
            <el-table-column label="单件净重" prop="netWeight" width="90" align="right" :formatter="appGridFormatter.number(3)"/>
            <el-table-column label="总毛重" prop="totalGrossWeight" width="90" align="right" :formatter="appGridFormatter.number(3)"/>
            <el-table-column label="总净重" prop="totalNetWeight" width="90" align="right" :formatter="appGridFormatter.number(3)"/>
            <el-table-column label="总体积" prop="totalVolume" width="90" align="right" :formatter="appGridFormatter.number(3)"/>
            <el-table-column label="挂法" prop="hangingMethod" width="90"/>
            <el-table-column label="纸箱箱型" prop="cartonType" width="90"/>
            <el-table-column label="纸箱数量" prop="cartonQuantity" width="85" align="right" :formatter="appGridFormatter.number(0)"/>
            <el-table-column label="总价" prop="totalAmount" width="95" align="right"/>
            <el-table-column label="包装方式" prop="packing" width="90"/>
            <el-table-column label="备注" prop="remark" min-width="100" show-overflow-tooltip/>
            <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="80">
              <el-button-group>
                <el-button :icon="CopyDocument" type="primary" @click="handleCopy(row)"/>
                <el-button :disabled="!canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)"/>
              </el-button-group>
            </el-table-column>
          </el-table>
        </template>
      </app-grid-view>
    </div>

    <app-editor-window :editor="shipmentEditor" height="80%" title="走货计划" width="1080px">
      <app-editor-view :editor="shipmentEditor" show-logs @save="saveShipment">
        <template #buttons>
          <el-button :icon="Check" :loading="shipmentEditor.isLoading" type="primary" @click="saveShipment">保存</el-button>
          <el-button :disabled="!shipmentEditor.data?.id || !canDelete(shipmentEditor.data)" :icon="Delete" :loading="shipmentEditor.isLoading" type="danger" @click="handleDelete(shipmentEditor.data)">删除</el-button>
        </template>
        <template #default>
          <div class="pl-10 space-y-1 pr-12">
            <el-descriptions v-if="selectedScheduleDto" :column="3" border title="大货信息">
              <el-descriptions-item label="大货订单号" :span="3">
                <bulk-order-link v-if="selectedScheduleDto.bulkOrder?.no" :no="selectedScheduleDto.bulkOrder.no"/>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="客户">{{ selectedScheduleDto.customer?.shortName ?? selectedScheduleDto.customer?.name ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="款号">{{ selectedScheduleDto.style?.styleNo ?? selectedScheduleDto.bulkOrder?.style?.styleNo ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="款描">{{ selectedScheduleDto.bulkOrder?.styleDescription ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="客户订单号">{{ [selectedScheduleDto.bulkOrder?.po, selectedScheduleDto.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}</el-descriptions-item>
              <el-descriptions-item label="颜色">{{ selectedScheduleDto.bulkOrder?.color ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="尺码">{{ selectedScheduleDto.bulkOrder?.sizes?.join(', ') ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="主面料">{{ selectedScheduleDto.bulkOrder?.mainFabric ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="主面料成分">{{ selectedScheduleDto.bulkOrder?.mainComposition ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="订单日期">{{ selectedScheduleDto.bulkOrder?.orderDate ? utils.formatter.date(selectedScheduleDto.bulkOrder.orderDate, SystemFormats.date) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="大货交期">{{ selectedScheduleDto.bulkOrder?.deliveryDate ? utils.formatter.date(selectedScheduleDto.bulkOrder.deliveryDate, SystemFormats.date) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="交货地址">{{ selectedScheduleDto.bulkOrder?.deliveryAddress ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="价格条款">
                <app-dict-render v-if="selectedScheduleDto.bulkOrder?.incoterms" :dictionary="BizDictionary.Incoterms" :value="selectedScheduleDto.bulkOrder.incoterms"/>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="结汇方式">
                <app-dict-render v-if="selectedScheduleDto.bulkOrder?.paymentMethod" :dictionary="BizDictionary.PaymentMethod" :value="selectedScheduleDto.bulkOrder.paymentMethod"/>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="币种">{{ selectedScheduleDto.bulkOrder?.currency ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="成衣单价">{{ selectedScheduleDto.bulkOrder?.unitPrice != null ? utils.formatter.money(selectedScheduleDto.bulkOrder.unitPrice, {currency: selectedScheduleDto.bulkOrder.currency}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="订单总件数">{{ selectedScheduleDto.bulkOrder?.totalOrderQuantity != null ? utils.formatter.number(selectedScheduleDto.bulkOrder.totalOrderQuantity, {digits: 0}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="订单总金额">{{ selectedScheduleDto.bulkOrder?.totalOrderAmount != null ? utils.formatter.money(selectedScheduleDto.bulkOrder.totalOrderAmount, {currency: selectedScheduleDto.bulkOrder.currency}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="接单工厂">{{ selectedScheduleDto.bulkOrder?.takingFactory?.shortName ?? selectedScheduleDto.bulkOrder?.takingFactory?.name ?? '-' }}</el-descriptions-item>
            </el-descriptions>
            <el-descriptions v-if="selectedScheduleDto" :column="3" border title="排产信息">
              <el-descriptions-item label="排产状态">
                <app-dict-render :dictionary="SysDictionary.ProductionScheduleStatus" :value="selectedScheduleDto.status"/>
              </el-descriptions-item>
              <el-descriptions-item label="出货工厂">{{ selectedScheduleDto.factory?.shortName ?? selectedScheduleDto.factory?.name ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="手册工厂">{{ selectedScheduleDto.emlFactory?.shortName ?? selectedScheduleDto.emlFactory?.name ?? shipmentEditor.data?.emlFactory?.shortName ?? shipmentEditor.data?.emlFactory?.name ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="加工合同号">
                <bulk-order-link v-if="selectedScheduleDto.contract?.no" :no="selectedScheduleDto.contract.no"/>
                <app-dict-render v-if="selectedScheduleDto.contract?.status" :dictionary="SysDictionary.ProductionContractStatus" :value="selectedScheduleDto.contract.status"/>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="排产数量">{{ selectedScheduleDto.quantity != null ? utils.formatter.number(selectedScheduleDto.quantity, {digits: 0}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="已生产">{{ selectedScheduleDto.producedQty != null ? utils.formatter.number(selectedScheduleDto.producedQty, {digits: 0}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="已出运">{{ selectedScheduleDto.deliveredQty != null ? utils.formatter.number(selectedScheduleDto.deliveredQty, {digits: 0}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="加工单价">{{ selectedScheduleDto.unitPrice != null ? utils.formatter.money(selectedScheduleDto.unitPrice, {currency: selectedScheduleDto.currency}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="加工费合计">{{ selectedScheduleDto.productionAmount != null ? utils.formatter.money(selectedScheduleDto.productionAmount, {currency: selectedScheduleDto.currency}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="手册编号">
                <span v-if="selectedScheduleDto.emlHead?.emlNo" class="font-medium">{{ selectedScheduleDto.emlHead.emlNo }}</span>
                <span v-else class="text-gray-400">未选择</span>
              </el-descriptions-item>
              <el-descriptions-item label="工厂交期">{{ selectedScheduleDto.deliveryDate ? utils.formatter.date(selectedScheduleDto.deliveryDate, SystemFormats.date) : '-' }}</el-descriptions-item>
            </el-descriptions>
            <el-descriptions v-else-if="shipmentEditor.data?.productionScheduleId" :column="2" border>
              <el-descriptions-item label="排产信息" class="text-gray-400">加载中...</el-descriptions-item>
            </el-descriptions>
            <el-alert type="warning" class="mt-2" :closable="false">
              <span>如果选择用纸箱装箱的话，要在毛重净重包含纸箱的重量</span>
            </el-alert>
          </div>
          <div class="pr-12 pt-3">
            <el-form ref="shipmentFormRef" :model="shipmentEditor.data" label-width="8em" @submit.prevent>
              <div class="grid grid-cols-2 gap-x-4">
                <el-form-item label="发票号" prop="invoiceNo" :rules="[{ required: true, message: '请输入发票号' }]">
                  <el-input v-model.trim="shipmentEditor.data.invoiceNo" clearable maxlength="50" placeholder="走货发票号"/>
                </el-form-item>
                <el-form-item label="走货船期" prop="shipDate" :rules="[{ required: true, message: '请选择走货船期' }]">
                  <el-date-picker v-model="shipmentEditor.data.shipDate" type="date" value-format="YYYY-MM-DD" clearable/>
                </el-form-item>
                <el-form-item label="付款方式" prop="paymentMethod" :rules="[{ required: true, message: '请选择付款方式' }]">
                  <app-dict-select v-model="shipmentEditor.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable placeholder="请选择"/>
                </el-form-item>
                <el-form-item label="运输类型" prop="transportType" :rules="[{ required: true, message: '请选择运输类型' }]">
                  <app-dict-select v-model="shipmentEditor.data.transportType" :dictionary="SysDictionary.TransportType" clearable placeholder="请选择"/>
                </el-form-item>
                <el-form-item label="价格条款" prop="incoterms" :rules="[{ required: true, message: '请选择价格条款' }]">
                  <app-dict-select v-model="shipmentEditor.data.incoterms" :dictionary="BizDictionary.Incoterms" clearable placeholder="请选择"/>
                </el-form-item>
                <el-form-item label="走货数量" prop="shipQuantity" :rules="[{ required: true, message: '请输入走货数量' }]">
                  <el-input type="number" v-model="shipmentEditor.data.shipQuantity" :min="0" :precision="0" controls-position="right"/>
                </el-form-item>
                <el-form-item label="走货完成" prop="isFinal">
                  <el-checkbox v-model="shipmentEditor.data.isFinal">是（该产线最后一次走货）</el-checkbox>
                </el-form-item>
                <el-form-item label="单件毛重" prop="grossWeight">
                  <el-input type="number" v-model="shipmentEditor.data.grossWeight" :min="0" :precision="3" controls-position="right"/>
                </el-form-item>
                <el-form-item label="单件净重" prop="netWeight">
                  <el-input type="number" v-model="shipmentEditor.data.netWeight" :min="0" :precision="3" controls-position="right"/>
                </el-form-item>
                <el-form-item label="挂法" prop="hangingMethod">
                  <el-input v-model.trim="shipmentEditor.data.hangingMethod" clearable maxlength="50"/>
                </el-form-item>
                <el-form-item label="纸箱箱型" prop="cartonType">
                  <el-input v-model.trim="shipmentEditor.data.cartonType" clearable maxlength="50"/>
                </el-form-item>
                <el-form-item label="纸箱数量" prop="cartonQuantity">
                  <el-input type="number" v-model="shipmentEditor.data.cartonQuantity" :min="0" :precision="0" controls-position="right"/>
                </el-form-item>
                <el-form-item label="总体积" prop="totalVolume">
                  <el-input type="number" v-model="shipmentEditor.data.totalVolume" :min="0" :precision="3" controls-position="right"/>
                </el-form-item>
                <el-form-item label="包装方式" prop="packing" class="col-span-2">
                  <el-input v-model.trim="shipmentEditor.data.packing" clearable maxlength="100"/>
                </el-form-item>
                <el-form-item label="备注" prop="remark" class="col-span-2">
                  <el-input v-model.trim="shipmentEditor.data.remark" :rows="3" clearable maxlength="1000" type="textarea"/>
                </el-form-item>
              </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref, useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Calendar, Check, CopyDocument, Delete, Plus, Refresh, RefreshLeft, Search} from "@element-plus/icons-vue";
import XEUtils from "xe-utils";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import bulkShipmentApi from "@/application/api/bulkShipmentApi.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto"
import type {BulkShipmentQuery} from "@/application/model/query/BulkShipmentQuery"
import type {ProductionScheduleDto} from "@/application/model/dto/ProductionScheduleDto"
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppPage from "@/framework/layout/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import {get} from "@vueuse/core";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import BulkShipmentStatus from "@/application/model/enums/BulkShipmentStatus.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import {useRouter} from "vue-router";
import ProgressLine from "@/application/view/common/ProgressLine.vue";

const router = useRouter();
const shipmentFormRef = useTemplateRef<FormInstance>("shipmentFormRef");
const shipmentGrid = useDataGrid<BulkShipmentDto>();
const shipmentGridParams = useDataGridParams<BulkShipmentQuery>({});
const shipmentEditor = useDataEditor<BulkShipmentDto>();
const scheduleGrid = useDataGrid<ProductionScheduleDto>();

const selectedScheduleDto = ref<ProductionScheduleDto | null>(null);

async function loadScheduleList() {
  scheduleGrid.startLoading();
  try {
    const list = await bulkShipmentApi.listAvailableSchedules();
    scheduleGrid.updateRows(list);
  } finally {
    scheduleGrid.finishLoading();
  }
}

function onScheduleSelectAll() {
  selectedScheduleDto.value = null;
  shipmentGridParams.query.productionScheduleId = undefined;
  queryShipment();
}

function onScheduleSelect(s: ProductionScheduleDto) {
  if (!s?.id) return;
  selectedScheduleDto.value = s;
  shipmentGridParams.query.productionScheduleId = s.id;
  queryShipment();
}


function canDelete(row: BulkShipmentDto) {
  return row?.id && row?.status === BulkShipmentStatus.DRAFT.name;
}

function handleOpenDeliveryRequest(row: BulkShipmentDto) {
  if (row.deliveryRequest?.id) router.push({path: "/DeliveryRequestMgr", query: {id: String(row.deliveryRequest.id)}});
}


const queryShipment = async (reset: boolean = false) => {
  try {
    if (reset) {
      shipmentGridParams.reset();
    }
    shipmentGridParams.query.productionScheduleId = selectedScheduleDto.value?.id ?? undefined
    shipmentGrid.startLoading();
    const result = await bulkShipmentApi.query(shipmentGridParams.query, shipmentGrid.pagination);
    shipmentGrid.updatePage(result);
  } finally {
    shipmentGrid.finishLoading();
  }
};

function handleCreate() {
  const row = selectedScheduleDto.value;
  if (!row?.id) {
    Notifier.messageWarning("请先在左侧选择一条排产");
    return;
  }
  const qty = row.quantity ?? 0;
  const delivered = row.deliveredQty ?? 0;
  const base: BulkShipmentDto = {
    status: BulkShipmentStatus.DRAFT.name,
    isFinal: false,
    customerId: row.customerId ?? row.customer?.id,
    bulkOrderId: row.bulkOrderId ?? row.bulkOrder?.id,
    productionScheduleId: row.id,
    paymentMethod: row.bulkOrder?.paymentMethod,
    incoterms: row.bulkOrder?.incoterms,
    shipDate: row.bulkOrder?.deliveryDate,
    shipQuantity: Math.max(0, qty - delivered),
    stockedQuantity: undefined,
    grossWeight: undefined,
    netWeight: undefined,
    invoiceNo: "",
    packing: "",
    remark: "",
    bulkOrder: row.bulkOrder,
    customer: row.customer,
    outboundFactory: row.factory,
    takingFactory: row.bulkOrder?.takingFactory,
  };
  selectedScheduleDto.value = row;
  shipmentEditor.edit(base);
}

const handleEdit = async (row: BulkShipmentDto) => {
  if (!row?.id) return;
  shipmentEditor.open();
  try {
    const detail = await bulkShipmentApi.getById(row.id);
    shipmentEditor.edit(detail);
    if (detail.productionScheduleId) {
      const schedule = await productionScheduleApi.getById(detail.productionScheduleId);
      selectedScheduleDto.value = schedule ?? null;
    }
  } catch (e) {
    shipmentEditor.addError(e as Error);
    shipmentEditor.close();
  }
};

const handleCopy = async (row: BulkShipmentDto) => {
  if (!row?.id) return;
  shipmentEditor.open();
  try {
    const detail = await bulkShipmentApi.getById(row.id);
    const copy = XEUtils.clone(detail, true);
    copy.id = undefined;
    copy.version = undefined;
    copy.no = undefined;
    copy.status = BulkShipmentStatus.DRAFT.name;
    copy.invoiceNo = "";
    copy.remark = copy.remark ? `复制自 ${detail.no}: ${detail.remark || ""}` : "";
    shipmentEditor.edit(copy);
    if (detail.productionScheduleId) {
      const schedule = await productionScheduleApi.getById(detail.productionScheduleId);
      selectedScheduleDto.value = schedule ?? null;
    }
  } catch (e) {
    shipmentEditor.addError(e as Error);
    shipmentEditor.close();
  }
};

const saveShipment = async () => {
  if (!shipmentEditor.data?.id && shipmentEditor.data?.productionScheduleId == null) {
    Notifier.messageWarning("请在上方表格中选择一条排产");
    return;
  }

  try {
    await get(shipmentFormRef)?.validate()
    shipmentEditor.startWriting();
    const saved = await bulkShipmentApi.save(shipmentEditor.data);
    shipmentEditor.merge(saved);
    shipmentEditor.addSuccess("走货计划已保存")
    await queryShipment();
    if (!shipmentEditor.data?.id) {
      selectedScheduleDto.value = null;
    }
  } catch (e) {
    shipmentEditor.addError(e as Error);
  } finally {
    shipmentEditor.finishWriting();
  }
};

const handleDelete = async (row: BulkShipmentDto) => {
  if (!row?.id) return;
  try {
    await Notifier.messageConfirm("确认删除该走货计划吗？");
    shipmentGrid.startLoading();
    await bulkShipmentApi.delete(row.id);
    Notifier.messageSuccess("走货计划已删除");
    shipmentEditor.close();
    selectedScheduleDto.value = null;
    await queryShipment();
  } catch (e) {
    // 用户取消
  } finally {
    shipmentGrid.finishLoading();
  }
};


onMounted(() => {
  loadScheduleList();
});
queryShipment();
</script>

