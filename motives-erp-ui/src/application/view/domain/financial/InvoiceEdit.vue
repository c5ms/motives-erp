<template>
  <div class="px-2 py-2 overflow-auto">
    <el-form :model="editor.data" label-width="8em" class="grid grid-cols-2 gap-x-4 gap-y-2" @submit.prevent>
      <el-form-item label="状态" prop="status">
        <span class="text-gray-900">{{ editor.data.status ? SysDictionary.InvoiceStatus.findLabel(editor.data.status) : '-' }}</span>
      </el-form-item>
      <el-form-item label="发票号" prop="invoiceNo">
        <span class="text-gray-900">{{ editor.data.invoiceNo || '-' }}</span>
      </el-form-item>
      <el-form-item label="发票日期" prop="invoiceDate">
        <span class="text-gray-900">{{ editor.data.invoiceDate ? utils.formatter.date(editor.data.invoiceDate, SystemFormats.date) : '-' }}</span>
      </el-form-item>
      <el-form-item label="发票余量" prop="surplusAmount">
        <span class="text-red-600 font-semibold">{{ editor.data.surplusAmount != null ? utils.formatter.money(Number(editor.data.surplusAmount), InvoiceCnyMoney) : '-' }}</span>
      </el-form-item>

      <el-form-item label="购买方" prop="buyName">
        <span class="text-gray-900">{{ editor.data.buyName || '-' }}</span>
      </el-form-item>
      <el-form-item label="购买方编号" prop="buyNo">
        <span class="text-gray-900 break-all">{{ editor.data.buyNo || '-' }}</span>
      </el-form-item>

      <el-form-item label="销售方" prop="sellName">
        <span class="text-gray-900">{{ editor.data.sellName || '-' }}</span>
      </el-form-item>
      <el-form-item label="销售方编号" prop="sellNo">
        <span class="text-gray-900 break-all">{{ editor.data.sellNo || '-' }}</span>
      </el-form-item>

      <el-form-item label="金额(不含税)" prop="amount">
        <span class="text-gray-900">{{ editor.data.amount != null ? utils.formatter.money(Number(editor.data.amount), InvoiceCnyMoney) : '-' }}</span>
      </el-form-item>
      <el-form-item label="税额" prop="tax">
        <span class="text-gray-900">{{ editor.data.tax != null ? utils.formatter.money(Number(editor.data.tax), InvoiceCnyMoney) : '-' }}</span>
      </el-form-item>

      <el-form-item label="价税合计" prop="totalPrice">
        <span class="text-gray-900">{{ editor.data.totalPrice != null ? utils.formatter.money(Number(editor.data.totalPrice), InvoiceCnyMoney) : '-' }}</span>
      </el-form-item>

      <el-form-item label="文件名" prop="fileName" class="col-span-2">
        <span class="text-gray-900 break-all">{{ editor.data.fileName || '-' }}</span>
      </el-form-item>

      <el-form-item label="备注" prop="remarks" class="col-span-2 max-w-4xl">
        <el-input v-model.trim="editor.data.remarks" clearable type="textarea" :rows="3" />
      </el-form-item>
    </el-form>

    <div class="mt-4">
      <div class="mb-2 text-sm font-medium text-gray-700">发票明细</div>
      <el-table :data="editor.data.items || []" border size="small" max-height="360" show-overflow-tooltip>
        <el-table-column label="项目名称" min-width="140" prop="name"/>
        <el-table-column label="规格型号" min-width="120" prop="size"/>
        <el-table-column label="单位" width="80" prop="unit"/>
        <el-table-column label="数量" width="100" align="right" v-slot="{row}">
          <span>{{ row.number != null ? utils.formatter.number(row.number, {digits: 4}) : '-' }}</span>
        </el-table-column>
        <el-table-column label="单价" min-width="120" align="right" show-overflow-tooltip v-slot="{row}">
          <span>{{ row.priceText || (row.price != null ? utils.formatter.number(Number(row.price), {digits: 14}) : '-') }}</span>
        </el-table-column>
        <el-table-column label="金额" width="110" align="right" v-slot="{row}">
          <span>{{ row.amount != null ? utils.formatter.money(Number(row.amount), InvoiceCnyMoney) : '-' }}</span>
        </el-table-column>
        <el-table-column label="税率(%)" width="90" align="right" v-slot="{row}">
          <span>{{ row.rate != null ? utils.formatter.number(row.rate, {digits: 2}) + '%' : '-' }}</span>
        </el-table-column>
        <el-table-column label="税额" width="100" align="right" v-slot="{row}">
          <span>{{ row.tax != null ? utils.formatter.money(Number(row.tax), InvoiceCnyMoney) : '-' }}</span>
        </el-table-column>
        <el-table-column label="数量余量" width="100" align="right" v-slot="{row}">
          <span class="text-red-600 font-semibold">{{ row.surplusQty != null ? utils.formatter.number(row.surplusQty, {digits: 4}) : '-' }}</span>
        </el-table-column>
        <el-table-column label="金额余量" width="110" align="right" v-slot="{row}">
          <span class="text-red-600 font-semibold">{{ row.surplusAmount != null ? utils.formatter.money(Number(row.surplusAmount), InvoiceCnyMoney) : '-' }}</span>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import type {UseDataEditor} from "@/framework/util/useDataEditor.ts";
import type {InvoiceDto} from "@/application/model/dto/InvoiceDto.ts";
import {InvoiceCnyMoney, SystemFormats} from "@/application/common/const.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";

defineProps<{ editor: UseDataEditor<InvoiceDto> }>()
</script>
