<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <div class="flex flex-wrap gap-x-4">
          <app-grid-param label="结算编号">
            <el-input v-model="params.query.keyword" clearable placeholder="请输入结算编号" style="width: 200px"/>
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部" style="width: 200px"/>
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.TariffSettlementStatus" clearable placeholder="全部" style="width: 150px"/>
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
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.TariffSettlementStatus)"/>
          <el-table-column label="付款" prop="isPaid" align="center" width="60">
            <template #default="{ row }">
              <app-tag v-if="row.isPaid" type="success" size="small">已付</app-tag>
              <app-tag v-else type="info" size="small">未付</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="customerShortName" min-width="120"/>
          <el-table-column label="往来账户" prop="companyShortName" min-width="120"/>
          <el-table-column label="收款货代" prop="payeeShortName" min-width="120"/>
          <el-table-column label="币种" prop="currency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column align="right" label="总金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.currency)"/>
          <el-table-column label="出货单数" prop="shipmentCount" align="center" width="90"/>
          <el-table-column label="结算日期" prop="settlementDate" align="center" width="120" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
          <el-table-column label="创建人" prop="creator" min-width="100"/>
          <el-table-column label="申请部门" prop="department" min-width="120"/>
          <el-table-column label="创建时间" prop="createAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)"/>
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="80">
            <el-button :disabled="!row?.$action?.delete" :icon="Delete" size="small" type="danger" link @click="handleDelete(row)">删除</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="createEditor" title="创建关税结算单" width="600px">
    <app-editor-view :editor="createEditor" @save="saveCreate">
      <el-form ref="createForm" :model="createEditor.data" label-width="7em" class="p-4 pr-6">
        <el-form-item :rules="[{required:true,message:'请选择客户'}]" label="客户" prop="customerId">
          <customer-select-v2 v-model="createEditor.data.customerId" placeholder="请选择客户" style="width: 100%"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择币种'}]" label="币种" prop="currency">
          <app-dict-select v-model="createEditor.data.currency" :dictionary="BizDictionary.Currency" placeholder="请选择币种" style="width: 100%"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择往来账户'}]" label="往来账户" prop="companyId">
          <company-select v-model="createEditor.data.companyId" placeholder="请选择往来账户（公司抬头）" style="width: 100%"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择货代'}]" label="收款货代" prop="payeeId">
          <forwarder-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择货代" style="width: 100%"/>
        </el-form-item>
      </el-form>
      <div class="text-center pt-2">
        <el-button :loading="createEditor.isLoading" type="primary" @click="saveCreate">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <tariff-settlement-detail v-if="id" :id="id!" @saved="handleSaved" @deleted="handleDeleted"/>
</template>

<script lang="ts" setup>
import { onMounted, ref } from "vue"
import { Plus, Search, RefreshLeft, Delete } from "@element-plus/icons-vue"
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
import tariffSettlementApi from "@/application/api/tariffSettlementApi"
import type { TariffSettlementDto } from "@/application/model/dto/TariffSettlementDto"
import type { TariffSettlementQuery } from "@/application/model/query/TariffSettlementQuery"
import TariffSettlementDetail from '@/application/view/domain/financial/TariffSettlementDetail.vue'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import CompanySelect from '@/application/view/support/select/CompanySelect.vue'
import ForwarderSelectV2 from '@/application/view/support/select/ForwarderSelectV2.vue'
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppTag from '@/framework/component/AppTag.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';

const createForm = ref<FormInstance>()
const grid = useDataGrid<TariffSettlementDto>()
const createEditor = useDataEditor<{ customerId?: number, currency?: string, companyId?: number, payeeId?: number }>()
const params = useDataGridParams<TariffSettlementQuery>({})

const { id, backToList, openById, onBackToList } = useOpenById()

onBackToList(() => {
  query()
})

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await tariffSettlementApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const handleCreate = () => {
  createEditor.edit({})
}

const handleOpen = (row: TariffSettlementDto) => {
  openById(row.id)
}

const saveCreate = async () => {
  await createForm.value?.validate()
  try {
    createEditor.startWriting()
    const saved = await tariffSettlementApi.create(
      createEditor.data!.customerId!,
      createEditor.data!.currency!,
      createEditor.data!.companyId!,
      createEditor.data!.payeeId!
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

const handleDelete = async (row: TariffSettlementDto) => {
  await Notifier.messageConfirm('确认删除该结算单？');
  await tariffSettlementApi.delete(row.id!);
  Notifier.messageSuccess('删除成功');
  await query();
};

onMounted(query)
</script>