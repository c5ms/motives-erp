<template>
  <el-dialog v-model="visible" append-to-body title="选择出货单" width="80%" @close="handleClose">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
        <template #form>
          <app-grid-param label="发票号">
            <el-input v-model="params.query.invoiceNo" clearable placeholder="请输入发票号"/>
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="款式">
            <style-select-v2 v-model="params.query.styleId" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="大货订单号">
            <el-input v-model="params.query.bulkOrderNo" clearable placeholder="请输入订单号"/>
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip
            @current-change="handleCurrentChange" @row-dblclick="handleSelectRow">
            <el-table-column label="发票号" prop="invoiceNo" width="140" :formatter="appGridFormatter.link(handleSelectRow)"/>
            <el-table-column label="大货订单号" width="130">
              <template #default="{row}">
                <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="客户订单号" width="120">
              <template #default="{row}">
                {{ [row.bulkOrder?.po, row.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="客户" prop="customer.shortName" width="100"/>
            <el-table-column label="款号" prop="style.styleNo" width="100"/>
            <el-table-column label="走货日期" prop="shipDate" width="100" align="center"
              :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
            <el-table-column label="走货数量" prop="shipQuantity" width="100" align="right"
              :formatter="appGridFormatter.number(0)"/>
            <el-table-column label="最后走货" prop="isFinal" align="center" width="85"
              :formatter="appGridFormatter.onTrue('是', 'success')"/>
          </el-table>
        </template>
      </app-grid-view>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="!selected" type="primary" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue"
import { RefreshLeft, Search } from "@element-plus/icons-vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppGridParam from "@/framework/component/AppGridParam.vue"
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx"
import useDataGrid from "@/framework/util/useDataGrid.ts"
import useDataGridParams from "@/framework/util/useDataGridParams.ts"
import bulkShipmentApi from "@/application/api/bulkShipmentApi.ts"
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto.ts"
import type { BulkShipmentQuery } from "@/application/model/query/BulkShipmentQuery.ts"
import BulkShipmentStatus from "@/application/model/enums/BulkShipmentStatus.ts"
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue"
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue"
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue"
import { SystemConsts } from "@/application/common/SystemConsts"

const emits = defineEmits<{ change: [item: BulkShipmentDto | null] }>()
const visible = defineModel<boolean>({ required: true })

const grid = useDataGrid<BulkShipmentDto>()
const params = useDataGridParams<BulkShipmentQuery>({})
const selected = ref<BulkShipmentDto | null>(null)

const query = async (reset = false) => {
  try {
    if (reset) params.reset()
    params.query.status = BulkShipmentStatus.EFFECTIVE.name
    grid.startLoading()
    const result = await bulkShipmentApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const handleCurrentChange = (row: BulkShipmentDto | null) => {
  selected.value = row
}

const handleSelectRow = (row: BulkShipmentDto) => {
  selected.value = row
  confirm()
}

const confirm = () => {
  emits("change", selected.value ?? null)
  visible.value = false
}

const handleClose = () => {
  visible.value = false
}

watch(visible, (v) => {
  if (v) {
    selected.value = null
    query(true)
  }
})
</script>