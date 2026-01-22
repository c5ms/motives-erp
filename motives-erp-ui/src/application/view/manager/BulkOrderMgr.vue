<template>
  <app-page v-show="!id">
    <app-grid-view :grid="bulkOrderGrid" pagination query-form-label-width="5em" show-query-form @query="queryBulkOrder">

      <template #form>
        <app-grid-params-field label="订单编号">
          <el-input v-model="bulkOrderGridParams.query.no" clearable placeholder="请输入订单编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select v-model="bulkOrderGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="bulkOrderGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="bulkOrderGridParams.query.status" :dictionary="SysDictionary.BulkOrderStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户订单号">
          <el-input v-model="bulkOrderGridParams.query.customerOrderNo" clearable placeholder="请输入客户订单号"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateBulkOrder">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryBulkOrder()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryBulkOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="bulkOrderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="订单编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenBulkOrder)"/>
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.BulkOrderStatus)"/>
          <el-table-column label="报价" prop="quotationStatus" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.BulkOrderQuotationStatus)"/>
          <el-table-column label="预算" prop="budgetStatus" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.BulkOrderBudgetStatus)"/>
          <el-table-column label="生产" prop="scheduleStatus" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.BulkOrderScheduleStatus)"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="客户单号" prop="customerOrderNo" v-slot="{row}" width="140">
            <span>{{ row.customerOrderNo + '' + (row.customerOrderItemNo ? '-' + row.customerOrderItemNo : '') }} </span>
          </el-table-column>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="品名" prop="productName" width="100"/>
          <el-table-column label="主面料" prop="mainFabric" width="150"/>
          <el-table-column label="件数" prop="totalQuantity" align="right" width="60" :formatter="appGridFormatter.number()"/>
          <el-table-column label="成交单价" prop="unitPrice" v-slot="{row}" align="right" width="100">
            <span>{{ Utils.formatter.money(row.unitPrice, {currency: row.currency}) }}</span>
          </el-table-column>
          <el-table-column label="报价成本" prop="quotationCost" v-slot="{row}" align="right" width="100">
            <span v-if="row.quotationCost != null">{{ Utils.formatter.money(row.quotationCost, {currency: row.currency}) }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="报价GP" prop="quotationGp" v-slot="{row}" align="right" width="80">
            <span v-if="row.quotationGp != null">{{ Utils.formatter.number(row.quotationGp, {digits: 2}) }}%</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="预算成本" prop="budgetCost" v-slot="{row}" align="right" width="100">
            <span v-if="row.budgetCost != null">{{ Utils.formatter.money(row.budgetCost, {currency: row.currency}) }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="预算GP" prop="budgetGp" v-slot="{row}" align="right" width="80">
            <span v-if="row.budgetGp != null">{{ Utils.formatter.number(row.budgetGp, {digits: 2}) }}%</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="款描" prop="styleDescription"/>
          <el-table-column label="颜色" prop="colors" :formatter="appGridFormatter.array()"/>
          <el-table-column label="计划" prop="bulkPlan.no" width="120" v-slot="{row}">
            <bulk-plan-link v-if="row.bulkPlan?.id && row.bulkPlan?.no" :id="row.bulkPlan.id" :display="row.bulkPlan.no"/>
          </el-table-column>
          <el-table-column label="预算" prop="bulkBudget.no" width="120" v-slot="{row}">
            <bulk-budget-link v-if="row.bulkBudget?.id && row.bulkBudget?.no" :id="row.bulkBudget.id" :display="row.bulkBudget.no"/>
          </el-table-column>
          <el-table-column label="工艺" prop="technicManual.no" width="120" v-slot="{row}">
            <technic-manual-link v-if="row.technicManual?.id && row.technicManual?.no" :id="row.technicManual.id" :display="row.technicManual.no"/>
          </el-table-column>
          <el-table-column label="来单日期" prop="orderDate" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="交货日期" prop="deliveryDate" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="操作" align="center" fixed="right" width="120" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyBulkOrder(row)"/>
              <el-button :disabled="!BulkOrderService.canDelete(row)" :icon="Delete" @click="deleteBulkOrder(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="bulkOrderCreator" height="560px" title="创建销售订单" width="1000px">
    <app-editor-view :editor="bulkOrderCreator" show-logs @save="saveBulkOrder">
      <el-form ref="bulkOrderCreateForm" :model="bulkOrderCreator.data" label-width="10em" @submit.prevent>
        <div class="grid grid-cols-2 p-8 pr-12">
          <el-form-item :rules="[{required: true, message: '客户必填'}]" label="客户名称" prop="customerId">
            <customer-select v-model="bulkOrderCreator.data.customerId"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '款号必填'}]" label="订单款号" prop="styleNo">
            <el-input v-model.trim="bulkOrderCreator.data.styleNo" clearable maxlength="50" placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item label="订单款季" prop="season">
            <el-input v-model.trim="bulkOrderCreator.data.season" clearable maxlength="50" placeholder="请输入款季"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '订单日期必填'}]" label="来单日期" prop="orderDate">
            <el-date-picker v-model="bulkOrderCreator.data.orderDate" :format="SystemFormats.date" :value-format="SystemFormats.date" clearable placeholder="选择日期" style="width: 100%" type="date"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '大货交期必填'}]" label="大货交期" prop="deliveryDate">
            <el-date-picker v-model="bulkOrderCreator.data.deliveryDate" :format="SystemFormats.date" :value-format="SystemFormats.date" clearable placeholder="选择日期" style="width: 100%" type="date"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '客户单号必填'}]" label="客户单号" prop="customerOrderNo">
            <el-input v-model.trim="bulkOrderCreator.data.customerOrderNo" clearable maxlength="50" placeholder="请输入客户单号"/>
          </el-form-item>
          <el-form-item label="客户子单号" prop="customerOrderItemNo">
            <el-input v-model.trim="bulkOrderCreator.data.customerOrderItemNo" clearable maxlength="50" placeholder="请输入客户子单号"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '成衣单价必填'}]" label="成衣单价" prop="unitPrice">
            <el-input-number v-model="bulkOrderCreator.data.unitPrice" :controls="false" :min="0" :precision="2" :step="1" align="left" placeholder="单价" style="width: 100%"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '币种必填'}]" label="成交币种" prop="currency">
            <app-dict-select v-model="bulkOrderCreator.data.currency" :dictionary="bizDictionary.Currency" clearable placeholder="全部"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="款式描述" prop="styleDescription">
            <el-input v-model.trim="bulkOrderCreator.data.styleDescription" :rows="3" clearable maxlength="500" placeholder="请输入款描述" type="textarea"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="bulkOrderCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="bulkOrderCreator.isLoading" size="default" type="primary" @click="saveBulkOrder">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <bulk-order-edit v-if="id" :id="id!" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {onMounted, useTemplateRef} from "vue";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import type BulkOrderItemDto from "@/application/model/dto/BulkOrderItemDto.ts";
import type BulkOrderQuery from "@/application/model/query/BulkOrderQuery.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BulkOrderService from "@/application/service/BulkOrderService.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import BulkOrderEdit from "@/application/view/domain/bulk/BulkOrderEdit.vue";
import BulkPlanLink from "@/application/view/support/link/BulkPlanLink.vue";
import BulkBudgetLink from "@/application/view/support/link/BulkBudgetLink.vue";
import TechnicManualLink from "@/application/view/support/link/TechnicManualLink.vue";
import {get} from "@vueuse/core";
import BulkOrderStatus from "@/application/model/enums/BulkOrderStatus.ts";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import Utils from "@/framework/util/Utils.ts";

const bulkOrderCreateForm = useTemplateRef<FormInstance>("bulkOrderCreateForm");
const bulkOrderCreator = useDataEditor<BulkOrderDto>();
const bulkOrderGrid = useDataGrid<BulkOrderDto>();
const bulkOrderGridParams = useDataGridParams<BulkOrderQuery>({});
const {id, backToList, openById, onBackToList} = useOpenById()

const queryBulkOrder = async (reset: boolean = false) => {
  try {
    reset && bulkOrderGridParams.reset();
    bulkOrderGrid.startLoading();
    const result = await bulkOrderApi.query(bulkOrderGridParams.query, bulkOrderGrid.pagination);
    bulkOrderGrid.updatePage(result);
  } finally {
    bulkOrderGrid.finishLoading();
  }
};

const deleteBulkOrder = async (bulkOrder: BulkOrderDto) => {
  if (!bulkOrder?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该订单吗？");
  try {
    bulkOrderCreator.startWriting();
    await bulkOrderApi.delete(bulkOrder.id);
    bulkOrderCreator.addWarning("订单已删除");
    bulkOrderCreator.close();
    await queryBulkOrder();
  } catch (e) {
    bulkOrderCreator.addError(e as Error);
  } finally {
    bulkOrderCreator.finishWriting();
  }
};

const handleCreateBulkOrder = () => {
  bulkOrderCreator.edit({
    status: BulkOrderStatus.DRAFT.name,
    sizes: [],
    colors: [],
    items: [],
    orderDate: utils.formatter.date(new Date(), SystemFormats.date)
  });
};

const handleOpenBulkOrder = (bulkOrder: BulkOrderDto) => {
  openById(bulkOrder.id)
};

const handleCopyBulkOrder = (bulkOrder: BulkOrderDto) => {
  try {
    const copy = XEUtils.clone(bulkOrder, true) as BulkOrderDto;
    delete copy.id;
    delete copy.version;
    copy.no = undefined;
    copy.items?.forEach((item: BulkOrderItemDto) => {
      delete item.id;
    });
    bulkOrderCreator.edit(copy);
  } catch (e) {
    bulkOrderCreator.addError(e as Error);
  }
};

const saveBulkOrder = async () => {
  await get(bulkOrderCreateForm)?.validate();
  try {
    const saveData = {...bulkOrderCreator.data} as BulkOrderDto;
    bulkOrderCreator.startWriting();
    const newOrder = await bulkOrderApi.save(saveData);
    Notifier.messageSuccess("订单已创建")
    bulkOrderCreator.close();
    handleOpenBulkOrder(newOrder);
  } catch (e) {
    bulkOrderCreator.addError(e as Error);
  } finally {
    bulkOrderCreator.finishWriting();
  }
};

onBackToList(() => queryBulkOrder())
onMounted(queryBulkOrder);
</script>

