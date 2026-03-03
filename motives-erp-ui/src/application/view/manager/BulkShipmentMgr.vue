<template>
  <app-page>
    <app-grid-view :grid="shipmentGrid" pagination query-form-label-width="5em" show-query-form @query="queryShipment">
      <template #form>
        <app-grid-param label="计划编号">
          <el-input v-model.trim="shipmentGridParams.query.no" clearable placeholder="请输入计划编号"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="shipmentGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="发票号">
          <el-input v-model.trim="shipmentGridParams.query.invoiceNo" clearable placeholder="请输入发票号"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="shipmentGridParams.query.status" :dictionary="SysDictionary.BulkShipmentDelivering" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="创建时间">
          <el-date-picker v-model="shipmentGridParams.query.createAtStart" clearable placeholder="开始日期" type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="shipmentGridParams.query.createAtEnd" clearable placeholder="结束日期" type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreate()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryShipment()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryShipment(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="shipmentGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleEdit)" label="走货编号" prop="no" width="140"/>
          <el-table-column label="走货发票号" prop="invoiceNo" width="110"/>
          <el-table-column label="订单客户" prop="customer.shortName" width="100"/>
          <el-table-column label="生产工厂" prop="factory.shortName" width="100"/>
          <el-table-column label="大货订单号" width="130" v-slot="{row}">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column label="加工合同号" prop="productionSchedule.contractNo" width="130"/>
          <el-table-column label="运输状态" prop="deliveringStatus" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentDelivering)"/>
          <el-table-column label="出运委托号" width="130" v-slot="{row}">
            <el-link v-if="row.deliveryRequest?.id" type="primary" @click="handleOpenDeliveryRequest(row)">{{ row.deliveryRequest?.no ?? '-' }}</el-link>
          </el-table-column>
          <!--          <el-table-column label="出运订舱号" width="130" v-slot="{row}">-->
          <!--            <el-link v-if="row.deliveryBooking?.id" type="primary" @click="handleOpenDeliveryBooking(row)">{{ row.deliveryBooking?.no ?? '-' }}</el-link>-->
          <!--          </el-table-column>-->
          <el-table-column label="报关委托号" width="130" v-slot="{row}">
            <el-link v-if="row.cusExpRequest?.id" type="primary" @click="handleOpenCusExpRequest(row)">{{ row.cusExpRequest?.no ?? '-' }}</el-link>
          </el-table-column>
          <!--          <el-table-column label="报关受理号" width="130" v-slot="{row}">-->
          <!--            <el-link v-if="row.cusExpDec?.id" type="primary" @click="handleOpenCusExpDec(row)">{{ row.cusExpDec?.no ?? '-' }}</el-link>-->
          <!--          </el-table-column>-->
          <el-table-column label="走货船期" prop="shipDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="付款方式" prop="paymentMethod" width="90" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)"/>
          <el-table-column label="运输方式" prop="transportType" width="90" :formatter="appGridFormatter.dict(SysDictionary.TransportType)"/>
          <el-table-column label="价格条款" prop="incoterms" width="90" :formatter="appGridFormatter.dict(BizDictionary.Incoterms)"/>
          <el-table-column label="计划数量" prop="planQuantity" width="85" align="right" :formatter="appGridFormatter.number(0)"/>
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
          <el-table-column label="走货完成" prop="isFinal" align="center" width="90" :formatter="appGridFormatter.onTrue('是', 'success')"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="120">
            <el-button-group>
              <el-button v-if="canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)">删除</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="shipmentEditor" height="840px" title="走货计划" width="1080px">
      <app-editor-view :editor="shipmentEditor" show-logs @save="saveShipment">
        <template #buttons>
          <el-button :icon="Save" :loading="shipmentEditor.isLoading" type="primary" @click="saveShipment">保存</el-button>
          <el-button v-if="shipmentEditor.data?.id && canDelete(shipmentEditor.data)" :icon="Delete" :loading="shipmentEditor.isLoading" type="danger" @click="handleDelete(shipmentEditor.data)">删除</el-button>
        </template>
        <template #default>
          <div class="p-2">
            <app-panel v-if="!shipmentEditor.data?.id">
              <template #title>
                <customer-select-v2 v-model="scheduleFilterCustomerId" @select="loadScheduleList" clearable placeholder="客户"/>
              </template>
              <template #buttons>
                <el-button :icon="Refresh" :loading="scheduleListLoading" @click="loadScheduleList">刷新</el-button>
              </template>
              <el-table :data="scheduleList"
                        border
                        height="150"
                        highlight-current-row
                        row-key="id"
                        show-overflow-tooltip
                        @current-change="onScheduleRowSelect">
                <el-table-column type="index" width="48" label=" "/>
                <el-table-column label="订单编号">
                  <template #default="{row}">
                    <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column label="款号" prop="bulkOrder.style.styleNo" width="100"/>
                <el-table-column label="客户" prop="customer.shortName" width="100"/>
                <el-table-column label="客户订单号" width="130">
                  <template #default="{row}">
                    {{ row.bulkOrder?.po ?? '-' }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}
                  </template>
                </el-table-column>
                <el-table-column label="工厂" prop="factory.shortName" width="100"/>
                <el-table-column label="排产数量" prop="quantity" width="85" align="right" :formatter="appGridFormatter.number(0)"/>
                <el-table-column label="已出运" prop="deliveredQty" width="75" align="right" :formatter="appGridFormatter.number(0)"/>
                <el-table-column label="工厂交期" prop="deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
              </el-table>
              <el-divider content-position="left">请在上表中选择一行排产，再填写下方走货信息。</el-divider>
            </app-panel>
            <el-descriptions v-else :column="2" border>
              <el-descriptions-item label="走货编号">{{ shipmentEditor.data?.no ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="走货完成">
                <app-tag v-if="shipmentEditor.data?.isFinal" type="success">是</app-tag>
              </el-descriptions-item>
              <el-descriptions-item label="运输状态">
                <app-dict-render v-if="shipmentEditor.data?.deliveringStatus" :dictionary="SysDictionary.BulkShipmentDelivering" :value="shipmentEditor.data.deliveringStatus"/>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="订单" :span="2">
                <bulk-order-link v-if="shipmentEditor.data?.bulkOrder?.no" :no="shipmentEditor.data.bulkOrder.no"/>
                <span v-else>-</span>
                <span v-if="shipmentEditor.data?.bulkOrder?.style?.styleNo" class="ml-2">款号：{{ shipmentEditor.data.bulkOrder.style.styleNo }}</span>
                <span v-if="shipmentEditor.data?.bulkOrder?.po" class="ml-2">客户订单号：{{ shipmentEditor.data.bulkOrder.po }}{{ shipmentEditor.data?.bulkOrder?.poItem ? '-' + shipmentEditor.data.bulkOrder.poItem : '' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="客户" :span="2">{{ shipmentEditor.data?.customer?.shortName ?? shipmentEditor.data?.customer?.name ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="工厂" :span="2">{{ shipmentEditor.data?.factory?.shortName ?? shipmentEditor.data?.factory?.name ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="工厂交期">{{ shipmentEditor.data?.productionSchedule?.deliveryDate ? utils.formatter.date(shipmentEditor.data.productionSchedule.deliveryDate, SystemFormats.date) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="加工合同">{{ shipmentEditor.data?.productionSchedule?.contractNo ?? '-' }}</el-descriptions-item>
              <el-descriptions-item label="排产数量">{{ shipmentEditor.data?.productionSchedule?.quantity != null ? shipmentEditor.data.productionSchedule.quantity : '-' }}</el-descriptions-item>
              <el-descriptions-item label="已出运数量">{{ shipmentEditor.data?.productionSchedule?.deliveredQty != null ? shipmentEditor.data.productionSchedule.deliveredQty : '-' }}</el-descriptions-item>
              <el-descriptions-item label="币种">
                <app-dict-render v-if="shipmentEditor.data?.bulkOrder?.currency" :dictionary="BizDictionary.Currency" :value="shipmentEditor.data.bulkOrder.currency"/>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="总毛重">{{ shipmentEditor.data?.totalGrossWeight != null ? utils.formatter.number(shipmentEditor.data.totalGrossWeight, {digits: 3}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="总净重">{{ shipmentEditor.data?.totalNetWeight != null ? utils.formatter.number(shipmentEditor.data.totalNetWeight, {digits: 3}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="总体积">{{ shipmentEditor.data?.totalVolume != null ? utils.formatter.number(shipmentEditor.data.totalVolume, {digits: 3}) : '-' }}</el-descriptions-item>
              <el-descriptions-item label="总价">{{ shipmentEditor.data?.totalAmount != null ? utils.formatter.number(shipmentEditor.data.totalAmount, {digits: 2}) : '-' }}</el-descriptions-item>
            </el-descriptions>


            <el-form ref="shipmentFormRef" :model="shipmentEditor.data" label-width="8em" @submit.prevent class="mt-2">
              <div class="grid grid-cols-2 gap-x-4">
                <el-form-item label="发票号" prop="invoiceNo">
                  <el-input v-model.trim="shipmentEditor.data.invoiceNo" clearable maxlength="50" placeholder="走货发票号"/>
                </el-form-item>
                <el-form-item label="走货船期" prop="shipDate">
                  <el-date-picker v-model="shipmentEditor.data.shipDate" type="date" value-format="YYYY-MM-DD" clearable/>
                </el-form-item>
                <el-form-item label="付款方式" prop="paymentMethod">
                  <app-dict-select v-model="shipmentEditor.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable placeholder="请选择"/>
                </el-form-item>
                <el-form-item label="运输类型" prop="transportType">
                  <app-dict-select v-model="shipmentEditor.data.transportType" :dictionary="SysDictionary.TransportType" clearable placeholder="请选择"/>
                </el-form-item>
                <el-form-item label="价格条款" prop="incoterms">
                  <app-dict-select v-model="shipmentEditor.data.incoterms" :dictionary="BizDictionary.Incoterms" clearable placeholder="请选择"/>
                </el-form-item>
                <el-form-item label="计划数量" prop="planQuantity">
                  <el-input type="number" v-model="shipmentEditor.data.planQuantity" :min="0" :precision="0" controls-position="right"/>
                </el-form-item>
                <el-form-item label="实际到仓数量" prop="stockedQuantity">
                  <el-input type="number" v-model="shipmentEditor.data.stockedQuantity" :min="0" :precision="0" controls-position="right"/>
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
import {ref, useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Delete, Refresh, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import bulkShipmentApi from "@/application/api/bulkShipmentApi.ts";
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
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import BulkShipmentDelivering from "@/application/model/dict/BulkShipmentDelivering.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import {useRouter} from "vue-router";
import AppTag from "@/framework/component/AppTag.vue";

const router = useRouter();
const shipmentFormRef = useTemplateRef<FormInstance>("shipmentFormRef");
const shipmentGrid = useDataGrid<BulkShipmentDto>();
const shipmentGridParams = useDataGridParams<BulkShipmentQuery>({});
const shipmentEditor = useDataEditor<BulkShipmentDto>();

const scheduleList = ref<ProductionScheduleDto[]>([]);
const scheduleListLoading = ref(false);
const scheduleFilterCustomerId = ref<number | null>(null);


async function loadScheduleList() {
  if (scheduleFilterCustomerId.value == null) {
    scheduleList.value = [];
    return;
  }
  scheduleListLoading.value = true;
  try {
    const list = await bulkShipmentApi.listSchedulesForCreate({
      customerId: scheduleFilterCustomerId.value,
    });
    scheduleList.value = list ?? [];
  } finally {
    scheduleListLoading.value = false;
  }
}

function onScheduleRowSelect(row: ProductionScheduleDto | null) {
  if (!row?.id || !shipmentEditor.data) return;
  shipmentEditor.data.customerId = row.customerId ?? row.customer?.id;
  shipmentEditor.data.productionScheduleId = row.id;
  shipmentEditor.data.bulkOrderId = row.bulkOrderId ?? row.bulkOrder?.id;
  const qty = row.quantity ?? 0;
  const delivered = row.deliveredQty ?? 0;
  shipmentEditor.data.planQuantity = Math.max(0, qty - delivered);
}

function canDelete(row: BulkShipmentDto) {
  return row?.id && row?.deliveringStatus === BulkShipmentDelivering.DRAFT.name;
}

function handleOpenDeliveryRequest(row: BulkShipmentDto) {
  if (row.deliveryRequest?.id) router.push({path: "/DeliveryRequestMgr", query: {id: String(row.deliveryRequest.id)}});
}

function handleOpenDeliveryBooking(row: BulkShipmentDto) {
  if (row.deliveryBooking?.id) router.push({path: "/DeliveryBookingMgr", query: {id: String(row.deliveryBooking.id)}});
}

function handleOpenCusExpRequest(row: BulkShipmentDto) {
  if (row.cusExpRequest?.id) router.push({path: "/CusExpRequestMgr", query: {id: String(row.cusExpRequest.id)}});
}

function handleOpenCusExpDec(row: BulkShipmentDto) {
  if (row.cusExpDec?.id) router.push({path: "/CusExpDecMgr", query: {id: String(row.cusExpDec.id)}});
}

const queryShipment = async (reset: boolean = false) => {
  try {
    reset && shipmentGridParams.reset();
    shipmentGrid.startLoading();
    const result = await bulkShipmentApi.query(shipmentGridParams.query, shipmentGrid.pagination);
    shipmentGrid.updatePage(result);
  } finally {
    shipmentGrid.finishLoading();
  }
};

function handleCreate() {
  shipmentEditor.edit({
    status: BulkShipmentDelivering.DRAFT.name,
    isFinal: false,
    customerId: undefined,
    bulkOrderId: undefined,
    productionScheduleId: undefined,
    invoiceNo: "",
    shipDate: undefined,
    paymentMethod: undefined,
    transportType: undefined,
    incoterms: undefined,
    planQuantity: undefined,
    stockedQuantity: undefined,
    grossWeight: undefined,
    netWeight: undefined,
    packing: "",
    remark: "",
  } as BulkShipmentDto);
  scheduleFilterCustomerId.value = null;
  scheduleList.value = [];
  loadScheduleList();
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

const saveShipment = async () => {
  if (!shipmentEditor.data?.id && shipmentEditor.data?.productionScheduleId == null) {
    Notifier.messageWarning("请在上方表格中选择一条排产");
    return;
  }
  await get(shipmentFormRef)?.validate().catch(() => {
  });
  try {
    shipmentEditor.startWriting();
    const saved = await bulkShipmentApi.save(shipmentEditor.data);
    shipmentEditor.merge(saved);
    shipmentEditor.addSuccess("走货计划已保存")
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
