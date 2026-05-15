<template>
  <app-page v-if="data">
    <app-editor-view :editor="editor" @save="handleSave">
      <app-header title="成衣发票对开">
        <template #left>
          <span>{{ data.no }}</span>
        </template>
        <template #right>
          <el-button v-if="data.canEdit" :icon="Check" type="success" @click="handleMarkAllCounterparted">一键全部对开</el-button>
          <el-button v-if="data.canEdit" :icon="Close" type="warning" @click="handleMarkAllExcluded">一键全部不对开</el-button>
          <el-button v-if="data.canSubmit" :icon="Check" type="primary" @click="handleSubmit">提交</el-button>
          <el-button v-if="data.canRevoke" :icon="RefreshLeft" type="warning" @click="handleRevoke">撤销</el-button>
          <el-button v-if="data.canDelete" :icon="Delete" type="danger" @click="handleDelete">删除</el-button>
        </template>
      </app-header>

      <div class="p-4">
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="出货单号">{{ data.shipmentNo }}</el-descriptions-item>
          <el-descriptions-item label="发票号">{{ data.invoiceNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="出货日期">{{ utils.formatter.date(data.shipDate ?? '', SystemConsts.format_date) }}</el-descriptions-item>
          <el-descriptions-item label="出货数量">{{ data.shipQuantity }}</el-descriptions-item>
          <el-descriptions-item label="发票单价">{{ utils.formatter.money(data.invoiceUnitPrice ?? 0, { currency: 'CNY', digits: 8 }) }}</el-descriptions-item>
          <el-descriptions-item label="费用分摊">{{ utils.formatter.money(data.allocatedFeeAmount ?? 0, { currency: 'CNY' }) }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ data.customer?.shortName }}</el-descriptions-item>
          <el-descriptions-item label="款式">{{ data.style?.styleNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="出货工厂">{{ data.outboundFactory?.shortName || data.outboundFactory?.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="往来账户">{{ data.company?.shortName }}</el-descriptions-item>
          <el-descriptions-item label="加工费单价">{{ utils.formatter.money(data.settledUnitPrice ?? 0, { currency: 'CNY' }) }}</el-descriptions-item>
          <el-descriptions-item label="扣补款">{{ utils.formatter.money(data.totalFeeAmount ?? 0, { currency: 'CNY' }) }}</el-descriptions-item>
        </el-descriptions>

        <div class="mt-4 mb-2">
          <el-descriptions :column="4" border size="small">
            <el-descriptions-item label="物料总金额">{{ utils.formatter.money(data.materialTotalAmount ?? 0, { currency: 'CNY' }) }}</el-descriptions-item>
            <el-descriptions-item label="加工费金额">
              <span>{{ utils.formatter.money(data.processingAmount ?? 0, { currency: 'CNY' }) }}</span>
              <span class="text-gray-400 text-xs ml-2">（加工费单价×出货数量 + 扣补款 + 费用分摊）</span>
            </el-descriptions-item>
            <el-descriptions-item label="对开发票金额">{{ utils.formatter.money(data.counterpartAmount ?? 0, { currency: 'CNY' }) }}</el-descriptions-item>
            <el-descriptions-item label="差额">
              <span :class="{ 'text-danger': data.differenceAmount && data.differenceAmount !== 0 }">
                {{ utils.formatter.money(data.differenceAmount ?? 0, { currency: 'CNY' }) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="开票状态">
              <el-tag v-if="data.totalInvoiceStatus === 'ALL_INVOICED'" type="success" size="small">全部已开票</el-tag>
              <el-tag v-else-if="data.totalInvoiceStatus === 'NONE_INVOICED'" type="info" size="small">全部未开票</el-tag>
              <el-tag v-else-if="data.totalInvoiceStatus === 'PARTIAL_INVOICED'" type="warning" size="small">部分已开票</el-tag>
              <span class="ml-2 text-gray-500">{{ data.invoicedItemCount ?? 0 }}/{{ (data.invoicedItemCount ?? 0) + (data.uninvoicedItemCount ?? 0) }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="mt-4">
          <el-table
            :data="editableItems"
            :fit="false"
            border
            size="small"
            show-overflow-tooltip
            v-loading="loading"
          >
            <el-table-column label="收料单号" min-width="100">
              <template #default="{ row }">{{ row.materialReceiptNo || '-' }}</template>
            </el-table-column>
            <el-table-column label="物料编码" min-width="100">
              <template #default="{ row }">{{ row.material?.code || '' }}</template>
            </el-table-column>
            <el-table-column label="物料名称" min-width="150">
              <template #default="{ row }">{{ row.material?.invoiceName || row.material?.name || '' }}</template>
            </el-table-column>
            <el-table-column label="供应商品号" min-width="100">
              <template #default="{ row }">{{ row.material?.supplierArticle || '' }}</template>
            </el-table-column>
            <el-table-column label="物料颜色" width="80" prop="materialColor"/>
            <el-table-column label="往来账户" min-width="100">
              <template #default="{ row }">{{ row.company?.shortName }}</template>
            </el-table-column>
            <el-table-column label="供应商" min-width="100">
              <template #default="{ row }">{{ row.supplier?.shortName }}</template>
            </el-table-column>
            <el-table-column label="收料工厂" min-width="100">
              <template #default="{ row }">{{ row.factory?.shortName }}</template>
            </el-table-column>
            <el-table-column label="合同编号" min-width="80" prop="contractNo"/>
            <el-table-column label="币种" width="60" align="center" prop="currency" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
            <el-table-column align="right" label="数量" width="80" prop="qty"/>
<el-table-column align="right" label="发票单价" width="80" prop="unitPrice" :formatter="appGridFormatter.moneyFromRow(r => r.currency, 8)"/>
             <el-table-column align="right" label="对开发票单价" width="80">
               <template #default="{ row }">
                 {{ utils.formatter.money(row.counterpartUnitPrice ?? 0, { currency: row.currency, digits: 8 }) }}
               </template>
             </el-table-column>
            <el-table-column align="right" label="对开发票金额" width="100">
              <template #default="{ row }">
                <el-input-number
                  v-if="data.canEdit"
                  v-model="row.counterpartAmount"
                  :controls="false"
                  :min="0"
                  :precision="2"
                  size="small"
                  style="width: 80px"
                  @change="handleAmountChange(row)"
                />
                <span v-else>{{ utils.formatter.money(row.counterpartAmount ?? 0, row.currency) }}</span>
              </template>
            </el-table-column>
            <el-table-column align="right" label="已开票金额" width="100">
              <template #default="{ row }">{{ row.invoicedAmount ? utils.formatter.money(row.invoicedAmount, row.currency) : '-' }}</template>
            </el-table-column>
            <el-table-column label="发票号" min-width="150">
              <template #default="{ row }">
                <span v-if="row.invoiceStatus === 'NONE'" class="text-gray-400">-</span>
                <el-tag v-else-if="row.invoiceStatus === 'PARTIAL'" type="warning" size="small" effect="plain">{{ row.invoiceNos?.join(', ') || '-' }}</el-tag>
                <el-tag v-else-if="row.invoiceStatus === 'FULL'" type="success" size="small">{{ row.invoiceNos?.join(', ') || '-' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="发票状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.invoiceStatus === 'FULL'" type="success">已开票</el-tag>
                <el-tag v-else-if="row.invoiceStatus === 'PARTIAL'" type="warning">部分开票</el-tag>
                <el-tag v-else type="info">未开票</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="mt-4" v-if="data.status !== 'DRAFT'">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="操作人">{{ data.operator }}</el-descriptions-item>
            <el-descriptions-item label="对开日期">{{ utils.formatter.date(data.counterpartDate ?? '', SystemConsts.format_date) }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </app-editor-view>
  </app-page>
</template>

<script lang="ts" setup>
import { Check, Close, Delete, RefreshLeft } from "@element-plus/icons-vue";
import garmentInvoiceCounterpartApi from "@/application/api/garmentInvoiceCounterpartApi.ts";
import type { GarmentInvoiceCounterpartDto } from "@/application/model/dto/GarmentInvoiceCounterpartDto.ts";
import type { GarmentInvoiceCounterpartItemDto } from "@/application/model/dto/GarmentInvoiceCounterpartItemDto.ts";
import type { GarmentInvoiceCounterpartItemSaveCommand } from "@/application/model/command/GarmentInvoiceCounterpartItemSaveCommand.ts";
import { SystemConsts } from "@/application/common/SystemConsts.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import { useOpenById } from "@/framework/util/useOpenById.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import { useLoading } from "@/framework/util/UseLoading.ts";
import { ref, computed } from "vue";
import { ElMessageBox } from "element-plus";
import Notifier from "@/framework/util/Notifier.ts";

const { id, openById } = useOpenById();
const editor = useDataEditor<GarmentInvoiceCounterpartDto>();
const loading = useLoading();

const data = computed(() => editor.data);
const editableItems = ref<GarmentInvoiceCounterpartItemDto[]>([]);

const load = async () => {
  if (!id.value) return;
  try {
    loading.startLoading();
    const result = await garmentInvoiceCounterpartApi.getById(id.value);
    if (result) {
      editor.edit(result);
      editableItems.value = result.items ? [...result.items] : [];
    }
  } finally {
    loading.finishLoading();
  }
};

const handleAmountChange = (row: GarmentInvoiceCounterpartItemDto) => {
  if (row.counterpartAmount && row.qty) {
    row.counterpartUnitPrice = row.counterpartAmount / row.qty;
  } else {
    row.counterpartUnitPrice = 0;
  }
};

const handleSave = async () => {
  if (!id.value) return;
  try {
    editor.startWriting();
    const items: GarmentInvoiceCounterpartItemSaveCommand[] = editableItems.value.map(item => ({
      id: item.id,
      counterpartAmount: item.counterpartAmount,
      remark: item.remark
    }));
    const result = await garmentInvoiceCounterpartApi.save(id.value, items);
    if (result) {
      editor.edit(result);
      editableItems.value = result.items ? [...result.items] : [];
      Notifier.messageSuccess('保存成功');
    }
  } finally {
    editor.finishWriting();
  }
};

const handleMarkAllCounterparted = async () => {
  if (!id.value) return;
  try {
    loading.startLoading();
    const result = await garmentInvoiceCounterpartApi.markAllCounterparted(id.value);
    if (result) {
      editor.edit(result);
      editableItems.value = result.items ? [...result.items] : [];
      Notifier.messageSuccess('已全部标记为对开');
    }
  } finally {
    loading.finishLoading();
  }
};

const handleMarkAllExcluded = async () => {
  if (!id.value) return;
  try {
    loading.startLoading();
    const result = await garmentInvoiceCounterpartApi.markAllExcluded(id.value);
    if (result) {
      editor.edit(result);
      editableItems.value = result.items ? [...result.items] : [];
      Notifier.messageSuccess('已全部标记为不对开');
    }
  } finally {
    loading.finishLoading();
  }
};

const handleSubmit = async () => {
  if (!id.value) return;
  await ElMessageBox.confirm('确认提交？提交后将更新台账。', '提示');
  try {
    loading.startLoading();
    const result = await garmentInvoiceCounterpartApi.submit(id.value);
    if (result) {
      editor.edit(result);
      editableItems.value = result.items ? [...result.items] : [];
      Notifier.messageSuccess('提交成功');
    }
  } finally {
    loading.finishLoading();
  }
};

const handleRevoke = async () => {
  if (!id.value) return;
  await ElMessageBox.confirm('确认撤销？撤销后将回滚台账。', '提示');
  try {
    loading.startLoading();
    const result = await garmentInvoiceCounterpartApi.revoke(id.value);
    if (result) {
      editor.edit(result);
      editableItems.value = result.items ? [...result.items] : [];
      Notifier.messageSuccess('撤销成功');
    }
  } finally {
    loading.finishLoading();
  }
};

const handleDelete = async () => {
  if (!id.value) return;
  await ElMessageBox.confirm('确认删除？', '提示');
  try {
    loading.startLoading();
    await garmentInvoiceCounterpartApi.delete(id.value);
    Notifier.messageSuccess('删除成功');
    openById(undefined);
  } finally {
    loading.finishLoading();
  }
};

load();
</script>

<style scoped>
.text-danger {
  color: var(--el-color-danger);
}
</style>
