<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <div class="flex flex-wrap gap-x-4">
          <app-grid-param label="结算编号">
            <el-input v-model="params.query.no" clearable placeholder="请输入结算编号" style="width: 200px"/>
          </app-grid-param>
          <app-grid-param label="订舱单号">
            <el-input v-model="params.query.deliveryBookingNo" clearable placeholder="请输入订舱单号" style="width: 200px"/>
          </app-grid-param>
          <app-grid-param label="付款方">
            <company-select v-model="params.query.payerId" clearable placeholder="全部" style="width: 200px"/>
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.DeliveryBookingSettlementStatus" clearable placeholder="全部" style="width: 150px"/>
          </app-grid-param>
        </div>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <el-table-column fixed label="结算编号" min-width="130" prop="no" :formatter="appGridFormatter.link(handleOpen)"/>
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.DeliveryBookingSettlementStatus)"/>
          <el-table-column label="付款" prop="isPaid" align="center" width="60">
            <template #default="{ row }">
              <app-tag v-if="row.isPaid" type="success" size="small">已付</app-tag>
              <app-tag v-else type="info" size="small">未付</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="付款方" prop="payer.shortName" min-width="120"/>
          <el-table-column label="收款方" prop="payee.shortName" min-width="120"/>
          <el-table-column label="订舱单号" min-width="120">
            <template #default="{ row }">
              {{ row.deliveryBooking?.no ?? '' }}
            </template>
          </el-table-column>
          <el-table-column label="货物类型" align="center" width="80">
            <template #default="{ row }">
              <app-tag v-if="row.deliveryBooking?.goodType"
                       :type="SysDictionary.DeliveryType.findEntry(row.deliveryBooking.goodType)?.type"
                       size="small">
                {{ SysDictionary.DeliveryType.findLabel(row.deliveryBooking.goodType) }}
              </app-tag>
            </template>
          </el-table-column>
          <el-table-column label="币种" prop="currency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column align="right" label="总金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.currency)"/>
          <el-table-column label="备注" min-width="140" prop="remark"/>
          <el-table-column label="创建时间" prop="createAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="createEditor" title="创建船务费结算单" width="600px">
    <app-editor-view :editor="createEditor" @save="saveCreate">
      <el-form ref="createForm" :model="createEditor.data" label-width="7em" class="p-4 pr-6">
        <el-form-item :rules="[{required:true,message:'请选择订舱'}]" label="出运订舱" prop="deliveryBookingId">
          <delivery-booking-select-window v-model:id="createEditor.data.deliveryBookingId" style="width: 100%"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择付款方'}]" label="付款方" prop="payerId">
          <company-select v-model="createEditor.data.payerId" placeholder="请选择付款方（公司抬头）" style="width: 100%"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择收款方'}]" label="收款方" prop="payeeId">
          <forwarder-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择收款方（货代）" style="width: 100%"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择币种'}]" label="币种" prop="currency">
          <app-dict-select v-model="createEditor.data.currency" :dictionary="BizDictionary.Currency" placeholder="请选择币种" style="width: 100%"/>
        </el-form-item>
      </el-form>
      <div class="text-center pt-2">
        <el-button :loading="createEditor.isLoading" type="primary" @click="saveCreate">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <delivery-booking-settlement-edit v-if="id" :id="id!" @saved="handleSaved" @deleted="handleDeleted"/>
</template>

<script lang="ts" setup>
import { onMounted, ref } from "vue"
import { Plus, Search, RefreshLeft } from "@element-plus/icons-vue"
import type { FormInstance } from "element-plus"
import AppPage from "@/framework/layout/AppPage.vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue"
import AppEditorView from "@/framework/component/AppEditorView.vue"
import useDataGrid from "@/framework/util/useDataGrid"
import useDataGridParams from "@/framework/util/useDataGridParams"
import useDataEditor from "@/framework/util/useDataEditor"
import { useOpenById } from "@/framework/util/useOpenById"
import Notifier from "@/framework/util/Notifier"
import appGridFormatter from "@/framework/component/AppGridFormatter"
import SysDictionary from "@/application/dictionary/SysDictionary"
import BizDictionary from "@/application/dictionary/BizDictionary"
import { SystemConsts } from "@/application/common/SystemConsts"
import deliveryBookingSettlementApi from "@/application/api/deliveryBookingSettlementApi"
import type { DeliveryBookingSettlementDto } from "@/application/model/dto/DeliveryBookingSettlementDto"
import type { DeliveryBookingSettlementQuery } from "@/application/model/query/DeliveryBookingSettlementQuery"
import DeliveryBookingSettlementEdit from '@/application/view/domain/settlement/DeliveryBookingSettlementEdit.vue'
import DeliveryBookingSelectWindow from '@/application/view/support/select/DeliveryBookingSelectWindow.vue'
import CompanySelect from '@/application/view/support/select/CompanySelect.vue'
import ForwarderSelectV2 from '@/application/view/support/select/ForwarderSelectV2.vue'
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppTag from '@/framework/component/AppTag.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';

const createForm = ref<FormInstance>()
const grid = useDataGrid<DeliveryBookingSettlementDto>()
const createEditor = useDataEditor<{ deliveryBookingId?: number, payerId?: number, payeeId?: number, currency?: string }>()
const params = useDataGridParams<DeliveryBookingSettlementQuery>({})

const { id, backToList, openById, onBackToList } = useOpenById()

onBackToList(() => {
  query()
})

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await deliveryBookingSettlementApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const handleCreate = () => {
  createEditor.edit({})
}

const handleOpen = (row: DeliveryBookingSettlementDto) => {
  openById(row.id)
}

const saveCreate = async () => {
  await createForm.value?.validate()
  try {
    createEditor.startWriting()
    const saved = await deliveryBookingSettlementApi.create(
      createEditor.data!.deliveryBookingId!,
      createEditor.data!.payerId!,
      createEditor.data!.payeeId!,
      createEditor.data!.currency!
    )
    createEditor.close()
    openById(saved.id)
    await query()
  } finally {
    createEditor.finishWriting()
  }
}

const handleSaved = () => {
  query()
}

const handleDeleted = () => {
  backToList()
}

onMounted(query)
</script>
