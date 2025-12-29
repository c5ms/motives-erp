<template>
  <div>
    <el-button :icon="Search" @click="handleOpen()">选择</el-button>
    <el-dialog v-model="visible" title="选择报价" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="mb-4 flex gap-4 items-center">
        <div class="flex items-center gap-2">
          <span class="text-gray-600">客户：</span>
          <span>{{ customer?.shortName || '-' }}</span>
        </div>
        <div class="flex items-center gap-2">
          <span class="text-gray-600">报价款号：</span>
          <el-input v-model="searchStyleNo" placeholder="请输入款号" style="width: 200px" clearable @keyup.enter="loadQuotations"/>
          <el-button type="primary" :icon="Search" @click="loadQuotations" :loading="quotationGrid.isLoading" :disabled="!canSearch">搜索</el-button>
        </div>
        <el-button :icon="Refresh" @click="loadQuotations" :loading="quotationGrid.isLoading" :disabled="!canSearch">刷新</el-button>
      </div>

      <el-table row-key="id"
                ref="quotationTable"
                border
                native-scrollbar
                height="400"
                :data="quotationGrid.rows"
                show-overflow-tooltip
                highlight-current-row
                empty-text="暂无可选择的报价"
                @selection-change="(selection: BulkQuotationSelection[])=>quotationGrid.select(selection)"
                @row-dblclick="handleRowDblClick"
                @row-click="handleRowClick">
        <el-table-column type="selection" width="55" align="center" v-if="props.multiSelect"/>
        <el-table-column label="报价编号" prop="item.no" width="150"/>
        <el-table-column label="款号" prop="quotation.styleNo" width="80"/>
        <el-table-column label="品名" prop="quotation.productName" width="80"/>
        <el-table-column label="款季" prop="quotation.season" width="100"/>
        <el-table-column label="轮数" prop="quotation.quotationRound" width="80"/>
        <el-table-column label="颜色" prop="item.color" width="80"/>
        <el-table-column label="数量" prop="item.qty" width="80"/>
        <el-table-column label="成本" prop="item.unitCost" width="80"/>
        <el-table-column label="报价" prop="item.unitPrice" width="80"/>
        <el-table-column label="GP%" prop="item.gp" width="80"/>
        <el-table-column label="币种" prop="item.currency" width="80" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
        <el-table-column label="是否返单" prop="item.isReturn" width="80" :formatter="appGridFormatter.yesOrNo('是','否')"/>
        <el-table-column label="价格条款" prop="item.incoterms" width="120" :formatter="appGridFormatter.dict(bizDictionary.Incoterms)"/>
        <el-table-column label="备注" prop="item.remark"/>
      </el-table>

      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ quotationGrid.selection.length }} 个报价</span>
          <div class="flex gap-2">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" @click="handleConfirm" :disabled="quotationGrid.selection.length === 0">确定 ({{ quotationGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>

    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {computed, ref, useTemplateRef, watch} from 'vue'
import {Refresh, Search} from "@icon-park/vue-next"
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx"
import type BulkQuotationDto from "@/application/model/dto/BulkQuotationDto.ts"
import useDataGrid from "@/framework/util/useDataGrid.ts";
import type {TableInstance} from 'element-plus'
import {get} from "@vueuse/core";
import quotationApi from "@/application/api/quotationApi.ts";
import customerApi from "@/application/api/customerApi.ts";
import type CustomerDto from "@/application/model/dto/CustomerDto.ts";
import QuotationStatus from "@/application/model/enums/BulkQuotationStatus.ts";
import type BulkQuotationItemDto from "@/application/model/dto/BulkQuotationItemDto.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

declare type  BulkQuotationSelection = {
  quotation: BulkQuotationDto
  item: BulkQuotationItemDto
}

const props = defineProps<{
  multiSelect?: boolean
  customerId: number
  styleNo?: string
}>()

const emit = defineEmits<{
  'confirm': [quotations: BulkQuotationDto[]]
}>()

const quotationTable = useTemplateRef<TableInstance>('quotationTable')
const visible = defineModel<boolean>('modelValue')
const quotationGrid = useDataGrid<BulkQuotationSelection>()
const searchStyleNo = ref<string>('')
const customer = ref<CustomerDto>()

const canSearch = computed(() => {
  return !!props.customerId && !!searchStyleNo.value
})

const loadQuotations = async () => {
  if (!canSearch.value) {
    return
  }
  try {
    quotationGrid.startLoading()
    const query: any = {
      customerId: props.customerId,
      styleNo: searchStyleNo.value,
      status: QuotationStatus.EFFECTIVE.name
    }
    const quotations = await quotationApi.list(query)
    const selections = quotations.flatMap(quotation => {
      return quotation.items?.map(item => {
        return {
          quotation,
          item
        } as BulkQuotationSelection
      })
    }) as BulkQuotationSelection[]
    quotationGrid.updateRows(selections)
  } catch (error) {
    console.error('加载报价失败:', error)
  } finally {
    quotationGrid.finishLoading()
  }
}

const handleCancel = () => {
  visible.value = false
}

const handleConfirm = () => {
  emit('confirm', quotationGrid.selection.map(selection => selection.item))
  visible.value = false
}

const handleRowClick = (row: BulkQuotationSelection) => {
  if (props.multiSelect) {
    get(quotationTable)?.toggleRowSelection(row)
  } else {
    get(quotationTable)?.clearSelection()
    get(quotationTable)?.toggleRowSelection(row, true)
  }
}

const handleRowDblClick = (row: BulkQuotationSelection) => {
  handleRowClick(row)
  handleConfirm()
}

const loadCustomer = async () => {
  try {
    customer.value = await customerApi.getById(props.customerId)
  } catch (error) {
    console.error('加载客户信息失败:', error)
  }
}

const handleOpen = () => {
  visible.value = true;
}

watch(visible, (newVal) => {
  if (newVal) {
    searchStyleNo.value = props.styleNo || ''
    loadCustomer()
    if (canSearch.value) {
      loadQuotations()
    } else {
      quotationGrid.clear()
    }
  } else {
    quotationGrid.clear()
    searchStyleNo.value = ''
  }
})

watch(() => props.customerId, () => {
  if (visible.value) {
    loadCustomer()
    if (canSearch.value) {
      loadQuotations()
    }
  }
})

watch(() => props.styleNo, (newVal) => {
  if (visible.value) {
    searchStyleNo.value = newVal || ''
    if (canSearch.value) {
      loadQuotations()
    }
  }
})
</script>
