<template>
  <app-page v-show="!id">
    <app-grid-view :grid="bulkOrderGrid" pagination query-form-label-width="5em" show-query-form @query="queryBulkOrder">
      <template #form>
        <app-grid-param label="订单编号">
          <el-input v-model="bulkOrderGridParams.query.no" clearable placeholder="请输入订单编号" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="bulkOrderGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="bulkOrderGridParams.query.styleId" clearable placeholder="请选择款式" />
        </app-grid-param>
        <app-grid-param label="接单工厂">
          <factory-select-v2 v-model="bulkOrderGridParams.query.factoryId" clearable placeholder="请选择工厂" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="bulkOrderGridParams.query.status" :dictionary="SysDictionary.BulkOrderStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户订单号">
          <el-input v-model="bulkOrderGridParams.query.po" clearable placeholder="请输入客户订单号" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateBulkOrder">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryBulkOrder()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryBulkOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="bulkOrderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="订单编号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpenBulkOrder)" />
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.BulkOrderStatus)" />
          <el-table-column label="报价" prop="quotationProgress" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.QuotationProgress)" />
          <el-table-column label="预算" prop="budgetProgress" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.BudgetProgress)" />
          <el-table-column label="客户" prop="customer.shortName" width="130" />
          <el-table-column label="客户订单号" prop="po" v-slot="{ row }" width="140">
            <span>{{ row.po + '' + (row.poItem ? '-' + row.poItem : '') }}</span>
          </el-table-column>
          <el-table-column label="款号" prop="style.styleNo" width="120" />
          <el-table-column label="款名" prop="style.styleName" width="100" />
          <el-table-column label="款描" prop="styleDescription" />
          <el-table-column label="主面料" prop="mainFabric" width="100" />
          <el-table-column label="颜色" prop="color" />
          <el-table-column label="下单件数" prop="totalOrderQuantity" align="right" width="80" :formatter="appGridFormatter.number()" />
          <el-table-column label="成交单价" prop="unitPrice" v-slot="{ row }" align="right" width="100">
            <span>{{ Utils.formatter.money(row.unitPrice, { currency: row.currency }) }}</span>
          </el-table-column>
          <el-table-column label="报价成本" prop="quotation.unitCost" v-slot="{ row }" align="right" width="100">
            <span>{{ Utils.formatter.money(row.quotation?.unitCost, { currency: row.quotation?.currency ?? row.currency }) }}</span>
          </el-table-column>
          <el-table-column label="报价GP" prop="quotation.gp" v-slot="{ row }" align="right" width="80">
            <span>{{ Utils.formatter.number(row.quotation?.gp, { digits: 2 }) }}%</span>
          </el-table-column>
          <el-table-column label="预算成本" v-slot="{ row }" align="right" width="100">
            <span v-if="row.budgetItem?.totalCost != null">{{ Utils.formatter.money(row.budgetItem.totalCost, { currency: row.currency }) }}</span>
          </el-table-column>
          <el-table-column label="预算GP" v-slot="{ row }" align="right" width="80">
            <span v-if="row.budgetItem?.gp != null">{{ Utils.formatter.number(row.budgetItem.gp, { digits: 2 }) }}%</span>
          </el-table-column>
          <el-table-column label="物料清单" prop="bom.no" width="130" v-slot="{ row }">
            <bulk-bom-link v-if="row.bom?.id && row.bom?.no" :id="row.bom.id" :display="row.bom.no" />
            <el-button v-else :icon="Document" link @click="handleCreateBom(row)">去创建</el-button>
          </el-table-column>
          <el-table-column label="随单物料" prop="vasBom.no" width="130" v-slot="{ row }">
            <vas-bom-link v-if="row.vasBom?.id && row.vasBom?.no" :id="row.vasBom.id" :display="row.vasBom.no" />
            <el-button v-else :icon="Document" link @click="handleCreateVasBom(row)">去创建</el-button>
          </el-table-column>
          <el-table-column label="预算单" prop="bulkBudget.no" width="130" v-slot="{ row }">
            <bulk-budget-link v-if="row.budget?.id && row.budget?.no" :id="row.budget.id" :display="row.budget.no" />
            <el-button v-else :icon="Document" link @click="handleCreateBudget(row)">去创建</el-button>
          </el-table-column>
          <!--          <el-table-column label="工艺档案" prop="technic.no" width="130" v-slot="{row}">-->
          <!--            <bulk-technic-link v-if="row.technic?.id && row.technic?.no" :id="row.technic.id" :display="row.technic.no"/>-->
          <!--          </el-table-column>-->
          <el-table-column label="来单日期" prop="orderDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="下单交期" prop="deliveryDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="客户要求出厂日" prop="customerRequestedFactoryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="客户要求离港日" prop="customerRequestedDepartureDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="客户要求到港日" prop="customerRequestedArrivalDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="排产状态" width="100" v-slot="{ row }">
            <app-dict-render v-if="row.productionSchedule?.status" :dictionary="SysDictionary.ProductionScheduleStatus" :value="row.productionSchedule.status" />
            <span v-else class="text-gray-400">未排产</span>
          </el-table-column>
          <el-table-column label="排产工厂" width="120" v-slot="{ row }">
            <span v-if="row.productionSchedule?.factoryName">{{ row.productionSchedule.factoryName }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="工厂交期" width="100" v-slot="{ row }">
            <span v-if="row.productionSchedule?.deliveryDate" :class="{ 'font-bold text-red-600': isDelayed(row) }">
              {{ Utils.formatter.date(row.productionSchedule.deliveryDate, SystemConsts.format_date) }}
              <span v-if="isDelayed(row)" class="text-red-600 ml-1">⚠️</span>
            </span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="生产进度" width="120" v-slot="{ row }">
            <progress-line v-if="row.productionSchedule?.scheduleQty" :total="row.productionSchedule.scheduleQty || 0" :value="row.productionSchedule.producedQty || 0" warning-if-overflow />
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="出运进度" width="120" v-slot="{ row }">
            <progress-line v-if="row.productionSchedule?.scheduleQty" :total="row.productionSchedule.scheduleQty || 0" :value="row.productionSchedule.deliveredQty || 0" warning-if-overflow />
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="核料状态" width="80" v-slot="{ row }">
            <app-dict-render v-if="row.productionSchedule?.materialCheckProgress" :dictionary="SysDictionary.MaterialCheckProgress" :value="row.productionSchedule.materialCheckProgress" />
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="操作" align="center" fixed="right" width="140" v-slot="{ row }">
            <el-button-group>
              <comment-link as="button" :order-no="row.no" :title="`订单评论 - ${row.no}`" />
              <el-button :icon="CopyDocument" @click="handleCopyBulkOrder(row)" />
              <el-button :disabled="row.$action.delete" :icon="Delete" @click="deleteBulkOrder(row)" />
              <el-button :disabled="!row.$action?.revoke" :icon="Close" @click="revokeBulkOrder(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="bulkOrderCreator" height="600px" title="创建销售订单" width="1000px">
    <app-editor-view :editor="bulkOrderCreator" show-logs @save="saveBulkOrder">
      <el-form ref="bulkOrderCreateForm" :model="bulkOrderCreator.data" label-width="10em" @submit.prevent>
        <div class="grid grid-cols-2 pt-8 pr-12">
          <el-form-item :rules="[{ required: true, message: '客户必填' }]" label="来单客户" prop="customerId">
            <customer-select-v2 v-model="bulkOrderCreator.data.customerId" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '款式必填' }]" label="订单款式" prop="styleId">
            <style-select-v2 v-model="bulkOrderCreator.data.styleId" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '订单日期必填' }]" label="来单日期" prop="orderDate">
            <el-date-picker v-model="bulkOrderCreator.data.orderDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" type="date" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '大货交期必填' }]" label="大货交期" prop="deliveryDate">
            <el-date-picker v-model="bulkOrderCreator.data.deliveryDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" type="date" />
          </el-form-item>
          <el-form-item label="客户要求出厂日" prop="customerRequestedFactoryDate">
            <el-date-picker v-model="bulkOrderCreator.data.customerRequestedFactoryDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" type="date" />
          </el-form-item>
          <el-form-item label="客户要求离港日" prop="customerRequestedDepartureDate">
            <el-date-picker v-model="bulkOrderCreator.data.customerRequestedDepartureDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" type="date" />
          </el-form-item>
          <el-form-item label="客户要求到港日" prop="customerRequestedArrivalDate">
            <el-date-picker v-model="bulkOrderCreator.data.customerRequestedArrivalDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" type="date" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '客户订单号必填' }]" label="客户订单号" prop="po">
            <el-input v-model.trim="bulkOrderCreator.data.po" clearable maxlength="50" placeholder="请输入客户订单号" />
          </el-form-item>
          <el-form-item label="客户子单号" prop="poItem">
            <el-input v-model.trim="bulkOrderCreator.data.poItem" clearable maxlength="50" placeholder="请输入客户子单号" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '成衣单价必填' }]" label="成衣单价" prop="unitPrice">
            <el-input type="number" v-model="bulkOrderCreator.data.unitPrice" :controls="false" :min="0" :precision="2" :step="1" placeholder="单价" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '币种必填' }]" label="成交币种" prop="currency">
            <app-dict-select v-model="bulkOrderCreator.data.currency" :dictionary="bizDictionary.Currency" clearable placeholder="全部" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '价格条款必填' }]" label="价格条款" prop="incoterms">
            <app-dict-select v-model="bulkOrderCreator.data.incoterms" :dictionary="SysDictionary.Incoterms" clearable placeholder="请选择" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '付款方式必填' }]" label="付款方式" prop="paymentMethod">
            <app-dict-select v-model="bulkOrderCreator.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择" />
          </el-form-item>
          <el-form-item label="接单工厂" prop="takingFactoryId">
            <factory-select-v2 v-model="bulkOrderCreator.data.takingFactoryId" clearable placeholder="请选择接单工厂" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '成衣颜色必填' }]" label="成衣颜色" prop="color">
            <el-input v-model="bulkOrderCreator.data.color" clearable placeholder="请输入成衣颜色" />
          </el-form-item>
          <el-form-item class="col-span-2" label="款式描述" prop="styleDescription">
            <el-input v-model.trim="bulkOrderCreator.data.styleDescription" :rows="3" clearable maxlength="500" placeholder="请输入款描述" type="textarea" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="bulkOrderCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="bulkOrderCreator.isLoading" size="default" type="primary" @click="saveBulkOrder">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <bulk-order-edit v-if="id" :id="id!" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, Close, CopyDocument, Delete, Document, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import Notifier from '@/framework/util/Notifier.ts';
import XEUtils from 'xe-utils/ctor';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import bulkOrderApi from '@/application/api/bulkOrderApi.ts';
import type { BulkOrderQuery } from '@/application/model/query/BulkOrderQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import BulkOrderEdit from '@/application/view/domain/bulk/BulkOrderEdit.vue';
import BulkBudgetLink from '@/application/view/support/link/BulkBudgetLink.vue';
import BulkTechnicLink from '@/application/view/support/link/BulkTechnicLink.vue';
import { get } from '@vueuse/core';
import BulkOrderStatus from '@/application/model/enums/BulkOrderStatus.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';
import utils from '@/framework/util/Utils.ts';
import Utils from '@/framework/util/Utils.ts';
import BulkBomLink from '@/application/view/support/link/BulkBomLink.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import CommentLink from '@/application/view/support/link/CommentLink.vue';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import { putQuickActions } from '@/framework/util/QuickActions.ts';
import { useRouter } from 'vue-router';
import VasBomLink from '@/application/view/support/link/VasBomLink.vue';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';

const bulkOrderCreateForm = useTemplateRef<FormInstance>('bulkOrderCreateForm');
const bulkOrderCreator = useDataEditor<BulkOrderDto>();
const bulkOrderGrid = useDataGrid<BulkOrderDto>();
const bulkOrderGridParams = useDataGridParams<BulkOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const router = useRouter();

// 规则：工厂交期晚于客户交期视为延迟
const isDelayed = (row: BulkOrderDto) => {
  if (!row.productionSchedule?.deliveryDate || !row.deliveryDate) return false;
  return row.productionSchedule.deliveryDate > row.deliveryDate;
};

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
  await Notifier.messageConfirm('您确定要删除该订单吗？');
  try {
    bulkOrderCreator.startWriting();
    await bulkOrderApi.delete(bulkOrder.id);
    bulkOrderCreator.addWarning('订单已删除');
    bulkOrderCreator.close();
    await queryBulkOrder();
  } catch (e) {
    bulkOrderCreator.addError(e as Error);
  } finally {
    bulkOrderCreator.finishWriting();
  }
};

const revokeBulkOrder = async (bulkOrder: BulkOrderDto) => {
  if (!bulkOrder?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要撤销该订单吗？撤销后不可恢复。');
  try {
    bulkOrderCreator.startWriting();
    await bulkOrderApi.revoke(bulkOrder.id);
    Notifier.messageSuccess('订单已撤销');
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
    items: [],
    orderDate: utils.formatter.date(new Date(), SystemConsts.format_date),
  });
};

const handleOpenBulkOrder = (bulkOrder: BulkOrderDto) => {
  openById(bulkOrder.id);
};

const handleCopyBulkOrder = (bulkOrder: BulkOrderDto) => {
  try {
    const copy = XEUtils.clone(bulkOrder, true) as BulkOrderDto;
    delete copy.id;
    delete copy.version;
    copy.no = undefined;
    copy.items = copy.items?.filter((item: BulkOrderItemDto) => !item.isSample);
    bulkOrderCreator.edit(copy);
  } catch (e) {
    bulkOrderCreator.addError(e as Error);
  }
};

const saveBulkOrder = async () => {
  await get(bulkOrderCreateForm)?.validate();
  try {
    bulkOrderCreator.startWriting();
    const newOrder = await bulkOrderApi.save(bulkOrderCreator.data);
    Notifier.messageSuccess('订单已创建');
    bulkOrderCreator.close();
    handleOpenBulkOrder(newOrder);
  } catch (e) {
    bulkOrderCreator.addError(e as Error);
  } finally {
    bulkOrderCreator.finishWriting();
  }
};

const handleCreateBom = (bulkOrder: BulkOrderDto) => {
  if (!bulkOrder?.id) {
    return;
  }
  putQuickActions(SystemConsts.quick_action_create_bulk_bom, {
    bulkOrderId: bulkOrder.id,
    customerId: bulkOrder.customer?.id,
    styleId: bulkOrder.styleId,
  });
  router.push({ name: SystemPages.BulkBomMgr });
};

const handleCreateBudget = (bulkOrder: BulkOrderDto) => {
  if (!bulkOrder?.id) {
    return;
  }
  putQuickActions(SystemConsts.quick_action_create_bulk_budget, {
    bulkOrderId: bulkOrder.id,
    customerId: bulkOrder.customer?.id,
    styleId: bulkOrder.styleId,
  });
  router.push({ name: SystemPages.BulkBudgetMgr });
};

const handleCreateVasBom = (bulkOrder: BulkOrderDto) => {
  if (!bulkOrder?.id) {
    return;
  }
  putQuickActions(SystemConsts.quick_action_create_vas_bom, {
    bulkOrderId: bulkOrder.id,
    customerId: bulkOrder.customer?.id,
    styleId: bulkOrder.styleId,
  });
  router.push({ name: SystemPages.VasBomMgr });
};

onBackToList(() => queryBulkOrder());
onMounted(queryBulkOrder);
</script>
