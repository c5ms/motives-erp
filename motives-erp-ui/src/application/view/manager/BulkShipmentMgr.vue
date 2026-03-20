<template>
  <app-page class="bulk-shipment-mgr">
    <app-grid-view :grid="shipmentGrid" pagination query-form-label-width="5em" show-query-form @query="queryShipment" class="h-full">
        <template #form>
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
          <el-button :icon="Plus" type="primary" @click="handleCreate()">新建</el-button>
        </template>
        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryShipment()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryShipment(true)">重置</el-button>
        </template>
        <template #data>
          <el-table :data="shipmentGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
            <el-table-column label="ID" prop="id" width="80" align="right"/>
            <el-table-column label="最后一次" prop="isFinal" align="center" width="90" :formatter="appGridFormatter.onTrue('最后走货', 'success')"/>
            <el-table-column label="状态" prop="status" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentStatus)"/>
            <el-table-column :formatter="appGridFormatter.link(handleEdit)" label="走货发票号" prop="invoiceNo" width="140"/>
            <el-table-column label="大货订单号" width="130" v-slot="{row}">
              <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
              <span v-else>–</span>
            </el-table-column>
            <el-table-column label="客户订单号" width="140" v-slot="{row}">
              {{ [row.bulkOrder?.po, row.bulkOrder?.poItem].filter(Boolean).join('-') || '–' }}
            </el-table-column>
            <el-table-column label="订单客户" prop="customer.shortName" width="100"/>
            <el-table-column label="订单款号" prop="style.styleNo" width="100"/>
            <el-table-column label="订单款描" prop="bulkOrder.styleDescription" width="100"/>
            <el-table-column label="出货工厂" prop="outboundFactory.shortName" width="100"/>
            <el-table-column label="接单工厂" prop="takingFactory.shortName" width="100"/>
            <el-table-column label="加工合同号" prop="productionSchedule.contractNo" width="130"/>
            <el-table-column label="手册工厂" width="100" show-overflow-tooltip>
              <template #default="{ row }">{{ row.emlFactory?.shortName ?? row.emlFactory?.name ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="手册编号" prop="emlHead.emlNo" width="120"/>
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

    <app-editor-window :editor="shipmentEditor" height="80%" title="走货计划" width="1080px">
      <app-editor-view :editor="shipmentEditor" show-logs @save="saveShipment">
        <template #buttons>
          <el-button :icon="Check" :loading="shipmentEditor.isLoading" type="primary" @click="saveShipment">保存</el-button>
          <el-button :disabled="!shipmentEditor.data?.id || !canDelete(shipmentEditor.data)" :icon="Delete" :loading="shipmentEditor.isLoading" type="danger" @click="handleDelete(shipmentEditor.data)">删除</el-button>
        </template>
        <template #default>
          <div class="pl-10 pr-12 space-y-4">
            <div class="space-y-2">
              <div class="flex items-center gap-2">
                <span class="text-gray-600 shrink-0 w-20">排产计划</span>
                <production-schedule-select v-model="shipmentEditor.data.productionScheduleId" :disabled="!!shipmentEditor.data?.id" class="min-w-0 flex-1" @select="onScheduleSelect"/>
              </div>
            </div>

            <template v-if="displaySchedule || shipmentEditor.data?.productionSchedule">
              <el-descriptions :column="3" border label-width="8em">
                <el-descriptions-item label="订单编号">{{ displaySchedule?.bulkOrder?.no ?? '–' }}</el-descriptions-item>
                <el-descriptions-item label="客户订单号">{{ [displaySchedule?.bulkOrder?.po, displaySchedule?.bulkOrder?.poItem].filter(Boolean).join('-') || '–' }}</el-descriptions-item>
                <el-descriptions-item label="客户">{{ displaySchedule?.customer?.shortName ?? displaySchedule?.customer?.name ?? '–' }}</el-descriptions-item>
                <el-descriptions-item label="款式">{{ displaySchedule?.style?.styleNo ?? '–' }}</el-descriptions-item>
                <el-descriptions-item label="订单款描">{{ displaySchedule?.bulkOrder?.styleDescription ?? '–' }}</el-descriptions-item>
                <el-descriptions-item label="颜色">{{ displaySchedule?.bulkOrder?.color ?? '–' }}</el-descriptions-item>
                <el-descriptions-item label="币种">{{ displaySchedule?.bulkOrder?.currency ?? displaySchedule?.currency ?? '–' }}</el-descriptions-item>
                <el-descriptions-item label="付款方式">
                  <app-dict-render v-if="displaySchedule?.bulkOrder?.paymentMethod" :dictionary="BizDictionary.PaymentMethod" :value="displaySchedule.bulkOrder.paymentMethod" text/>
                  <span v-else>–</span>
                </el-descriptions-item>
                <el-descriptions-item label="排产工厂">{{ displaySchedule?.factory?.shortName ?? displaySchedule?.factory?.name ?? '–' }}</el-descriptions-item>
                <el-descriptions-item label="排产状态">
                  <app-dict-render v-if="displaySchedule?.status" :dictionary="SysDictionary.ProductionScheduleStatus" :value="displaySchedule.status" text/>
                  <span v-else>–</span>
                </el-descriptions-item>
                <el-descriptions-item label="手册工厂">{{ displaySchedule?.emlFactory?.shortName ?? displaySchedule?.emlFactory?.name ?? shipmentEditor.data?.emlFactory?.shortName ?? shipmentEditor.data?.emlFactory?.name ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="加工合同号">{{ displaySchedule?.contract?.no ?? '–' }}</el-descriptions-item>
                <el-descriptions-item label="排产数量">{{ displaySchedule?.scheduleQty != null ? utils.formatter.number(displaySchedule.scheduleQty, { digits: 0 }) : '–' }}</el-descriptions-item>
                <el-descriptions-item label="已走货">{{ displaySchedule?.deliveredQty != null ? utils.formatter.number(displaySchedule.deliveredQty, { digits: 0 }) : '–' }}</el-descriptions-item>
              </el-descriptions>
            </template>

            <el-alert type="warning" :closable="false">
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
                <el-form-item label="品牌" prop="brand">
                  <el-input v-model.trim="shipmentEditor.data.brand" clearable maxlength="100"/>
                </el-form-item>
                <el-form-item label="境内货源地" prop="inlandOrigin">
                  <el-input v-model.trim="shipmentEditor.data.inlandOrigin" clearable maxlength="100"/>
                </el-form-item>
                <el-form-item label="项号" prop="itemNo">
                  <el-input-number v-model="shipmentEditor.data.itemNo" :controls="false" :min="0" clearable class="w-full" placeholder="报关/发票行序"/>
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
import type { FormInstance } from "element-plus";
import { Check, CopyDocument, Delete, Plus, RefreshLeft, Search } from "@element-plus/icons-vue";
import XEUtils from "xe-utils";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import bulkShipmentApi from "@/application/api/bulkShipmentApi.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto";
import type { BulkShipmentQuery } from "@/application/model/query/BulkShipmentQuery";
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
import { get } from "@vueuse/core";
import { SystemFormats } from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import { computed, ref, useTemplateRef } from "vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import ProductionScheduleSelect from "@/application/view/support/select/ProductionScheduleSelect.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import BulkShipmentStatus from "@/application/model/enums/BulkShipmentStatus.ts";
import type { ProductionScheduleDto } from "@/application/model/dto/ProductionScheduleDto.ts";
import { useRouter } from "vue-router";

const router = useRouter();
const shipmentFormRef = useTemplateRef<FormInstance>("shipmentFormRef");
const shipmentGrid = useDataGrid<BulkShipmentDto>();
const shipmentGridParams = useDataGridParams<BulkShipmentQuery>({});
const shipmentEditor = useDataEditor<BulkShipmentDto>();
const selectedScheduleRef = ref<ProductionScheduleDto | null>(null);

const displaySchedule = computed(() => selectedScheduleRef.value ?? shipmentEditor.data?.productionSchedule ?? null);

async function onScheduleSelect(schedule: ProductionScheduleDto | null) {
  if (!shipmentEditor.data) return;
  if (!schedule?.id) {
    selectedScheduleRef.value = null;
    shipmentEditor.data.productionScheduleId = undefined;
    shipmentEditor.data.bulkOrderId = undefined;
    shipmentEditor.data.bulkOrder = undefined;
    shipmentEditor.data.customerId = undefined;
    shipmentEditor.data.customer = undefined;
    shipmentEditor.data.paymentMethod = undefined;
    shipmentEditor.data.incoterms = undefined;
    shipmentEditor.data.shipDate = undefined;
    shipmentEditor.data.shipQuantity = undefined;
    return;
  }
  try {
    const full = await productionScheduleApi.getById(schedule.id);
    if (!full?.id) return;
    selectedScheduleRef.value = full;
    const qty = full.scheduleQty ?? 0;
    const delivered = full.deliveredQty ?? 0;
    shipmentEditor.data.productionScheduleId = full.id;
    shipmentEditor.data.bulkOrderId = full.bulkOrderId ?? full.bulkOrder?.id;
    shipmentEditor.data.bulkOrder = full.bulkOrder;
    shipmentEditor.data.customerId = full.customerId ?? full.customer?.id;
    shipmentEditor.data.customer = full.customer;
    shipmentEditor.data.paymentMethod = full.bulkOrder?.paymentMethod;
    shipmentEditor.data.incoterms = full.bulkOrder?.incoterms;
    shipmentEditor.data.shipDate = full.bulkOrder?.deliveryDate;
    shipmentEditor.data.shipQuantity = Math.max(0, qty - delivered);
  } catch (e) {
    shipmentEditor.addError(e as Error);
  }
}

function canDelete(row: BulkShipmentDto) {
  return row?.id && row?.status === BulkShipmentStatus.DRAFT.name;
}

function handleOpenDeliveryRequest(row: BulkShipmentDto) {
  if (row.deliveryRequest?.id) router.push({path: "/DeliveryRequestMgr", query: {id: String(row.deliveryRequest.id)}});
}


const queryShipment = async (reset: boolean = false) => {
  try {
    if (reset) shipmentGridParams.reset();
    shipmentGrid.startLoading();
    const result = await bulkShipmentApi.query(shipmentGridParams.query, shipmentGrid.pagination);
    shipmentGrid.updatePage(result);
  } finally {
    shipmentGrid.finishLoading();
  }
};

function handleCreate() {
  selectedScheduleRef.value = null;
  const base: BulkShipmentDto = {
    status: BulkShipmentStatus.DRAFT.name,
    isFinal: false,
    productionScheduleId: undefined,
    bulkOrderId: undefined,
    bulkOrder: undefined,
    customerId: undefined,
    customer: undefined,
    paymentMethod: undefined,
    incoterms: undefined,
    shipDate: undefined,
    shipQuantity: undefined,
    stockedQuantity: undefined,
    grossWeight: undefined,
    netWeight: undefined,
    invoiceNo: "",
    packing: "",
    remark: "",
  };
  shipmentEditor.edit(base);
}

const handleEdit = async (row: BulkShipmentDto) => {
  if (!row?.id) return;
  shipmentEditor.open();
  try {
    const detail = await bulkShipmentApi.getById(row.id);
    shipmentEditor.edit(detail);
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
    copy.status = BulkShipmentStatus.DRAFT.name;
    copy.invoiceNo = "";
    copy.remark = copy.remark ? `复制自 ${detail.invoiceNo || detail.id}: ${detail.remark || ""}` : "";
    shipmentEditor.edit(copy);
  } catch (e) {
    shipmentEditor.addError(e as Error);
    shipmentEditor.close();
  }
};

const saveShipment = async () => {
  if (!shipmentEditor.data?.id && !shipmentEditor.data?.productionScheduleId) {
    Notifier.messageWarning("请选择排产计划");
    return;
  }
  try {
    await get(shipmentFormRef)?.validate();
    shipmentEditor.startWriting();
    const saved = await bulkShipmentApi.save(shipmentEditor.data);
    shipmentEditor.merge(saved);
    shipmentEditor.addSuccess("走货计划已保存");
    await queryShipment();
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
    await queryShipment();
  } catch (e) {
    // 用户取消
  } finally {
    shipmentGrid.finishLoading();
  }
};

queryShipment();
</script>

