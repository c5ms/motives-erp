<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="对开单号">
          <el-input v-model="params.query.no" clearable placeholder="请输入对开单号"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.GarmentInvoiceCounterpartStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="往来账户">
          <company-select v-model="params.query.companyId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="出货工厂">
          <factory-select-v2 v-model="params.query.outboundFactoryId" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
<el-table ref="tableRef" :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip :expand-row-keys="expandedRowKeys" @expand-change="handleExpandChange" @row-dblclick="handleOpen">
           <el-table-column type="expand" class-name="hidden-expand-icon">
            <template #default="{ row: parentRow }">
              <div class="p-4 bg-gray-50">
                <div class="mb-2 text-sm text-gray-500">物料明细</div>
                <el-table :data="parentRow.items" border size="small" :row-key="(item: GarmentInvoiceCounterpartItemDto) => `item-${item.id}`" v-if="parentRow.items?.length">
                  <el-table-column label="收料单号" width="130">
                    <template #default="{ row }">{{ row.materialReceiptNo || '-' }}</template>
                  </el-table-column>
                  <el-table-column label="物料名称" width="180">
                    <template #default="{ row }">{{ row.material?.invoiceName || row.material?.name || '' }}</template>
                  </el-table-column>
                  <el-table-column label="币种" prop="currency" align="center" width="80" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
                  <el-table-column label="往来账户" width="120">
                    <template #default="{ row }">{{ row.company?.shortName }}</template>
                  </el-table-column>
                  <el-table-column label="供应商" width="120">
                    <template #default="{ row }">{{ row.supplier?.shortName }}</template>
                  </el-table-column>
<el-table-column label="数量" prop="qty" align="right" width="100"/>
                   <el-table-column label="发票单价" prop="unitPrice" align="right" width="120" :formatter="appGridFormatter.moneyFromRow(r => r.currency, 8)"/>
                   <el-table-column label="对开发票单价" prop="counterpartUnitPrice" align="right" width="120" :formatter="appGridFormatter.moneyFromRow(r => r.currency, 8)"/>
                  <el-table-column label="对开发票金额" align="right" width="120">
                    <template #default="{ row: itemRow }">
<el-input-number
                         v-if="parentRow.status === 'DRAFT'"
                         v-model="itemRow.counterpartAmount"
                         :controls="false"
                         :min="0"
                         :precision="2"
                         style="width: 100px"
                         @change="handleItemAmountChange(parentRow, itemRow)"
                       />
                       <span v-else>{{ utils.formatter.money(itemRow.counterpartAmount ?? 0, { currency: itemRow.currency }) }}</span>
                    </template>
                  </el-table-column>
<el-table-column label="已开票金额" align="right" width="100">
                     <template #default="{ row }">{{ utils.formatter.money(row.invoicedAmount ?? 0, { currency: row.currency }) }}</template>
                   </el-table-column>
                  <el-table-column label="发票号" min-width="150">
                    <template #default="{ row }">
                      <span v-if="row.invoiceStatus === 'NONE'" class="text-gray-400">-</span>
                      <el-tag v-else-if="row.invoiceStatus === 'PARTIAL'" type="warning" size="small" effect="plain">{{ row.invoiceNos?.join(', ') || '-' }}</el-tag>
                      <el-tag v-else-if="row.invoiceStatus === 'FULL'" type="success" size="small">{{ row.invoiceNos?.join(', ') || '-' }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="发票状态" prop="invoiceStatus" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiptInvoiceStatus)"/>
                </el-table>
                <div v-else class="text-gray-400 text-center py-4">无物料明细</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column fixed label="对开单号" min-width="130">
             <template #default="{ row }">
               <el-icon class="cursor-pointer mr-1 transition-transform" @click.stop="toggleExpand(row)">
                 <ArrowDown v-if="isExpanded(row)" />
                 <ArrowRight v-else />
               </el-icon>
               <span>{{ row.no }}</span>
             </template>
           </el-table-column>
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.GarmentInvoiceCounterpartStatus)"/>
          <el-table-column label="出货单号" min-width="130" prop="shipmentNo"/>
          <el-table-column label="发票号" min-width="120" prop="invoiceNo"/>
          <el-table-column label="往来账户" min-width="100">
            <template #default="{ row }">
              {{ row.company?.shortName }}
            </template>
          </el-table-column>
          <el-table-column label="客户" min-width="100">
            <template #default="{ row }">
              {{ row.customer?.shortName }}
            </template>
          </el-table-column>
          <el-table-column label="款式" min-width="100">
            <template #default="{ row }">
              {{ row.style?.styleNo || '' }}
            </template>
          </el-table-column>
          <el-table-column label="出货工厂" min-width="100">
            <template #default="{ row }">
              {{ row.outboundFactory?.shortName || row.outboundFactory?.name || '' }}
            </template>
          </el-table-column>
<el-table-column align="center" label="出货数量" prop="shipQuantity" width="90"/>
           <el-table-column align="right" label="发票单价" prop="invoiceUnitPrice" min-width="100" :formatter="appGridFormatter.money('CNY', 8)"/>
           <el-table-column align="right" label="加工费单价" prop="settledUnitPrice" min-width="100" :formatter="appGridFormatter.money('CNY')"/>
           <el-table-column align="right" label="扣补款" prop="totalFeeAmount" min-width="100" :formatter="appGridFormatter.money('CNY')"/>
           <el-table-column align="right" label="费用分摊" prop="allocatedFeeAmount" min-width="100" :formatter="appGridFormatter.money('CNY')"/>
           <el-table-column align="right" label="加工费" prop="processingAmount" min-width="100" :formatter="appGridFormatter.money('CNY')"/>
          <el-table-column align="right" label="物料总金额" prop="materialTotalAmount" min-width="120" :formatter="appGridFormatter.money('CNY')"/>
          <el-table-column align="right" label="对开发票金额" prop="counterpartAmount" min-width="120" :formatter="appGridFormatter.money('CNY')"/>
          <el-table-column label="开票状态" align="center" width="120">
            <template #default="{ row }">
              <div class="flex flex-col items-center gap-1">
                <el-tag v-if="row.totalInvoiceStatus === 'ALL_INVOICED'" type="success" size="small">全部已开票</el-tag>
                <el-tag v-else-if="row.totalInvoiceStatus === 'NONE_INVOICED'" type="info" size="small">全部未开票</el-tag>
                <el-tag v-else-if="row.totalInvoiceStatus === 'PARTIAL_INVOICED'" type="warning" size="small">部分已开票</el-tag>
                <span class="text-xs text-gray-500">{{ row.invoicedItemCount ?? 0 }}/{{ row.items?.length ?? 0 }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作人" min-width="100" prop="operator"/>
          <el-table-column label="对开日期" prop="counterpartDate" align="center" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
          <el-table-column label="操作" align="center" fixed="right" width="100">
            <template #default="{ row }">
              <el-button v-if="row.canSubmit" :icon="Check" size="small" type="success" @click="handleSubmit(row)"/>
              <el-button v-if="row.canRevoke" :icon="RefreshLeft" size="small" type="warning" @click="handleRevoke(row)"/>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { Search, RefreshLeft, Check } from "@element-plus/icons-vue";
import garmentInvoiceCounterpartApi from "@/application/api/garmentInvoiceCounterpartApi.ts";
import type { GarmentInvoiceCounterpartDto } from "@/application/model/dto/GarmentInvoiceCounterpartDto.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import { useOpenById } from "@/framework/util/useOpenById.ts";
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import { SystemConsts } from '@/application/common/SystemConsts.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import { ElMessageBox } from 'element-plus';
import Notifier from '@/framework/util/Notifier.ts';
import utils from '@/framework/util/Utils.ts';
import type { GarmentInvoiceCounterpartItemDto } from '@/application/model/dto/GarmentInvoiceCounterpartItemDto.ts';
import type { GarmentInvoiceCounterpartItemSaveCommand } from '@/application/model/command/GarmentInvoiceCounterpartItemSaveCommand.ts';
import { ref } from 'vue';
import { ArrowRight, ArrowDown } from '@element-plus/icons-vue';

const { openById } = useOpenById();
const grid = useDataGrid<GarmentInvoiceCounterpartDto>();
const params = useDataGridParams<{ no?: string; status?: string; companyId?: number; outboundFactoryId?: number; customerId?: number; styleId?: number }>({});
const expandedRowKeys = ref<number[]>([]);
const tableRef = ref();

const handleOpen = (row: GarmentInvoiceCounterpartDto) => openById(row.id);

const handleExpandChange = (row: GarmentInvoiceCounterpartDto, expandedRows: GarmentInvoiceCounterpartDto[]) => {
  expandedRowKeys.value = expandedRows.map(r => r.id!);
};

const toggleExpand = (row: GarmentInvoiceCounterpartDto) => {
  if (tableRef.value) {
    tableRef.value.toggleRowExpansion(row);
  }
};

const isExpanded = (row: GarmentInvoiceCounterpartDto) => {
  return expandedRowKeys.value.includes(row.id!);
};

const query = async (reset = false) => {
  try {
    reset && params.reset();
    expandedRowKeys.value = [];
    grid.startLoading();
    const result = await garmentInvoiceCounterpartApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleSubmit = async (row: GarmentInvoiceCounterpartDto) => {
  if (!row.id) return;
  await ElMessageBox.confirm('确认提交？提交后状态将变为已生效。', '提示');
  try {
    grid.startLoading();
    await garmentInvoiceCounterpartApi.submit(row.id);
    Notifier.messageSuccess('提交成功');
    query();
  } finally {
    grid.finishLoading();
  }
};

const handleRevoke = async (row: GarmentInvoiceCounterpartDto) => {
  if (!row.id) return;
  await ElMessageBox.confirm('确认撤销？撤销后状态将变为已撤销。', '提示');
  try {
    grid.startLoading();
    await garmentInvoiceCounterpartApi.revoke(row.id);
    Notifier.messageSuccess('撤销成功');
    query();
  } finally {
    grid.finishLoading();
  }
};

const handleItemAmountChange = async (parentRow: GarmentInvoiceCounterpartDto, itemRow: GarmentInvoiceCounterpartItemDto) => {
  if (!parentRow.id || !parentRow.items) return;
  const items: GarmentInvoiceCounterpartItemSaveCommand[] = parentRow.items.map(item => ({
    id: item.id,
    counterpartAmount: item.counterpartAmount
  }));
  try {
    const result = await garmentInvoiceCounterpartApi.save(parentRow.id, items);
    if (result) {
      Object.assign(parentRow, result);
      Notifier.messageSuccess('保存成功');
    }
  } catch {
    query();
  }
};

query();
</script>

<style scoped>
.hidden-expand-icon .el-table__expand-icon {
  display: none;
}
</style>
