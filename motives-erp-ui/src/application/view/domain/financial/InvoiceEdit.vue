<template>
  <div class="invoice-edit p-4">
    <!-- 发票基本信息 -->
    <div class="border border-gray-200 mb-4">
      <div class="bg-gray-50 px-4 py-2 border-b border-gray-200 font-medium text-gray-700">发票信息</div>
      <div class="p-4 grid grid-cols-4 gap-4">
        <div>
          <div class="text-gray-500 text-xs mb-1">发票号码</div>
          <div class="font-medium">{{ editor.data.invoiceNo || '-' }}</div>
        </div>
        <div>
          <div class="text-gray-500 text-xs mb-1">开票日期</div>
          <div>{{ editor.data.invoiceDate ? utils.formatter.date(editor.data.invoiceDate, SystemConsts.format_date) : '-' }}</div>
        </div>
        <div>
          <div class="text-gray-500 text-xs mb-1">状态</div>
          <app-dict-render :dictionary="SysDictionary.InvoiceStatus" :value="editor.data.status" />
        </div>
        <div>
          <div class="text-gray-500 text-xs mb-1">价税合计</div>
          <div class="text-red-600 font-semibold">{{ moneyCn(editor.data.totalAmount) }}</div>
        </div>
      </div>
    </div>

    <!-- 购买方/销售方 -->
    <div class="grid grid-cols-2 gap-4 mb-4">
      <div class="border border-gray-200">
        <div class="bg-gray-50 px-4 py-2 border-b border-gray-200 font-medium text-gray-700">购买方</div>
        <div class="p-4 space-y-2">
          <div class="flex">
            <span class="text-gray-500 w-20 shrink-0 text-sm">名称</span>
            <span class="text-sm break-all">{{ editor.data.buyName || '-' }}</span>
          </div>
          <div class="flex">
            <span class="text-gray-500 w-20 shrink-0 text-sm">税号</span>
            <span class="text-sm break-all font-mono">{{ editor.data.buyNo || '-' }}</span>
          </div>
        </div>
      </div>
      <div class="border border-gray-200">
        <div class="bg-gray-50 px-4 py-2 border-b border-gray-200 font-medium text-gray-700">销售方</div>
        <div class="p-4 space-y-2">
          <div class="flex">
            <span class="text-gray-500 w-20 shrink-0 text-sm">名称</span>
            <span class="text-sm break-all">{{ editor.data.sellName || '-' }}</span>
          </div>
          <div class="flex">
            <span class="text-gray-500 w-20 shrink-0 text-sm">税号</span>
            <span class="text-sm break-all font-mono">{{ editor.data.sellNo || '-' }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 发票金额 -->
    <div class="border border-gray-200 mb-4">
      <div class="bg-gray-50 px-4 py-2 border-b border-gray-200 font-medium text-gray-700">发票金额</div>
      <div class="p-4">
        <div class="grid grid-cols-4 gap-4 mb-4">
          <div>
            <div class="text-gray-500 text-xs mb-1">金额(不含税)</div>
            <div class="font-medium">{{ moneyCn(editor.data.amount) }}</div>
          </div>
          <div>
            <div class="text-gray-500 text-xs mb-1">税率</div>
            <div class="font-medium">{{ editor.data.taxRate != null ? utils.formatter.number(Number(editor.data.taxRate), { digits: 2 }) + '%' : '-' }}</div>
          </div>
          <div>
            <div class="text-gray-500 text-xs mb-1">税额</div>
            <div class="font-medium">{{ moneyCn(editor.data.tax) }}</div>
          </div>
          <div>
            <div class="text-gray-500 text-xs mb-1">价税合计</div>
            <div class="text-red-600 font-semibold">{{ moneyCn(editor.data.totalAmount) }}</div>
          </div>
        </div>
        <div class="border-t border-gray-200 pt-4 flex gap-8">
          <div>
            <span class="text-gray-500 text-sm">已使用：</span>
            <span class="font-medium">{{ moneyCn(editor.data.matchedAmount) }}</span>
          </div>
          <div>
            <span class="text-gray-500 text-sm">余量：</span>
            <span :class="surplusClass" class="font-medium">{{ moneyCn(editor.data.surplusAmount) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 发票明细 -->
    <div class="border border-gray-200 mb-4">
      <div class="bg-gray-50 px-4 py-2 border-b border-gray-200 font-medium text-gray-700">发票明细</div>
      <div class="p-4">
        <el-table :data="editor.data.items || []" border size="small" max-height="280" show-overflow-tooltip>
          <el-table-column label="项目名称" min-width="140" prop="name" />
          <el-table-column label="规格型号" min-width="100" prop="size" />
          <el-table-column label="单位" width="60" prop="unit" align="center" />
          <el-table-column label="数量" width="80" align="right">
            <template #default="{ row }">{{ row.number != null ? utils.formatter.number(row.number, { digits: 4 }) : '-' }}</template>
          </el-table-column>
          <el-table-column label="单价" min-width="100" align="right" show-overflow-tooltip>
            <template #default="{ row }">{{ row.priceText || (row.price != null ? utils.formatter.number(Number(row.price), { digits: 14 }) : '-') }}</template>
          </el-table-column>
          <el-table-column label="金额" width="100" align="right">
            <template #default="{ row }">{{ moneyCn(row.amount) }}</template>
          </el-table-column>
          <el-table-column label="税率" width="70" align="center">
            <template #default="{ row }">{{ row.rate != null ? utils.formatter.number(row.rate, { digits: 2 }) + '%' : '-' }}</template>
          </el-table-column>
          <el-table-column label="税额" width="90" align="right">
            <template #default="{ row }">{{ moneyCn(row.tax) }}</template>
          </el-table-column>
          <el-table-column label="数量余量" width="80" align="right">
            <template #default="{ row }">
              <span :class="(row.surplusQty ?? 0) > 0 ? 'text-orange-600' : 'text-gray-400'">
                {{ row.surplusQty != null ? utils.formatter.number(row.surplusQty, { digits: 4 }) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="金额余量" width="100" align="right">
            <template #default="{ row }">
              <span :class="(row.surplusAmount ?? 0) > 0 ? 'text-orange-600' : 'text-gray-400'">
                {{ moneyCn(row.surplusAmount) }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 使用情况 -->
    <div class="border border-gray-200 mb-4">
      <div class="bg-gray-50 px-4 py-2 border-b border-gray-200 font-medium text-gray-700 flex justify-between items-center">
        <span>使用情况</span>
        <span class="text-sm font-normal text-gray-500">
          共 {{ usageCount }} 笔，合计
          <span class="font-medium">{{ moneyCn(totalUsedAmount) }}</span>
        </span>
      </div>
      <div class="p-4">
        <div v-if="!editor.data.usageDetails?.length" class="text-center text-gray-400 py-6 text-sm">暂无使用记录</div>
        <el-table v-else :data="editor.data.usageDetails" border size="small" max-height="200">
          <el-table-column label="结算单号" min-width="120">
            <template #default="{ row }">{{ row.settlementNo || '-' }}</template>
          </el-table-column>
          <el-table-column label="收料单号" min-width="120">
            <template #default="{ row }">{{ row.materialReceiptNo || '-' }}</template>
          </el-table-column>
          <el-table-column label="供应商" min-width="140">
            <template #default="{ row }">{{ row.supplierName || '-' }}</template>
          </el-table-column>
          <el-table-column label="使用金额" align="right" min-width="120">
            <template #default="{ row }">
              <span class="text-red-600 font-medium">{{ moneyCn(row.usedAmountWithTax) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="登记时间" width="160">
            <template #default="{ row }">{{ row.createAt ? utils.formatter.datetime(row.createAt, SystemConsts.format_datetime) : '-' }}</template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 备注 -->
    <div class="border border-gray-200 mb-4">
      <div class="bg-gray-50 px-4 py-2 border-b border-gray-200 font-medium text-gray-700">备注</div>
      <div class="p-4">
        <el-input v-model.trim="editor.data.remarks" :disabled="!canEdit" clearable maxlength="500" placeholder="请输入备注" type="textarea" :rows="2" show-word-limit />
      </div>
    </div>

    <!-- 文件信息 -->
    <div v-if="editor.data.fileName" class="text-sm text-gray-500 mb-4">
      <span class="text-gray-700">源文件：</span>
      {{ editor.data.fileName }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { UseDataEditor } from '@/framework/util/useDataEditor.ts';
import type { InvoiceDto } from '@/application/model/dto/InvoiceDto.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import InvoiceService from '@/application/service/InvoiceService.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';

const props = defineProps<{ editor: UseDataEditor<InvoiceDto> }>();

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

const canEdit = computed(() => InvoiceService.isDraft(props.editor.data));

const surplusClass = computed(() => {
  const surplus = props.editor.data?.surplusAmount ?? 0;
  return surplus <= 0 ? 'text-green-600' : 'text-orange-600';
});

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const usageCount = computed(() => props.editor.data?.usageDetails?.length ?? 0);

const totalUsedAmount = computed(() => {
  return (props.editor.data?.usageDetails ?? []).reduce((sum, d) => sum + roundMoney(d.usedAmountWithTax ?? 0), 0);
});
</script>
