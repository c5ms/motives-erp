<template>
  <el-dialog v-model="visible" append-to-body width="80%"  @close="handleClose" title="选择客户" >
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="customerGrid" pagination query-form-label-width="5em" show-query-form @query="queryCustomer">
        <template #form>
          <app-grid-params-field label="客户名称">
            <el-input v-model="customerGridParams.query.name" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-params-field>
          <app-grid-params-field label="客户简称">
            <el-input v-model="customerGridParams.query.shortName" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-params-field>
          <app-grid-params-field label="状态">
            <app-dict-select v-model="customerGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部"/>
          </app-grid-params-field>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryCustomer()">查询</el-button>
          <el-button :icon="Undo" type="primary" @click="queryCustomer(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="customerGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectCustomer">
            <el-table-column label="#" prop="id" width="60"/>
            <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleSelectCustomer)"/>
            <el-table-column label="简称" prop="shortName" width="150"/>
            <el-table-column label="编码" prop="code" width="100"/>
            <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)"/>
            <el-table-column label="电话" prop="phone" width="120"/>
            <el-table-column label="自营品牌" prop="hasOwnBrand" align="center" width="80" :formatter="appGridFormatter.onTrue('有','success')"/>
            <el-table-column label="公司类型" prop="companyType" width="100"/>
            <el-table-column label="价格条款" prop="incoterms" width="100" :formatter="appGridFormatter.dict(bizDictionary.Incoterms)"/>
            <el-table-column label="付款方式" prop="paymentMethod" width="100" :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)"/>
            <el-table-column label="结算币种" prop="settlementCurrency" width="100" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
            <el-table-column label="收款银行" prop="bank" width="150" show-overflow-tooltip/>
            <el-table-column label="帐号" prop="bankAccount" width="120" show-overflow-tooltip/>
            <el-table-column label="Swift Code" prop="swiftCode" width="100" show-overflow-tooltip/>
            <el-table-column label="是否投保" prop="isInsured" align="center" width="80" :formatter="appGridFormatter.onTrue('是','success')"/>
            <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
            <el-table-column label="状态" prop="status" align="center" fixed="right" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import {watch} from "vue";
import {Search, Undo} from "@icon-park/vue-next";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import customerApi from "@/application/api/customerApi.ts";
import type CustomerDto from "@/application/model/dto/CustomerDto";
import type CustomerQuery from "@/application/model/query/CustomerQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

const emits = defineEmits<{
  change: [customer: CustomerDto | null]
}>()

const visible = defineModel<boolean>()

const customerGrid = useDataGrid<CustomerDto>()
const customerGridParams = useDataGridParams<CustomerQuery>({})

const queryCustomer = async (reset: boolean = false) => {
  try {
    reset && customerGridParams.reset()
    customerGridParams.query.status = PartnerStatus.ENABLED.name
    customerGrid.startLoading()
    const result = await customerApi.query(customerGridParams.query, customerGrid.pagination)
    customerGrid.updatePage(result)
  } finally {
    customerGrid.finishLoading()
  }
}

const handleSelectCustomer = (row: CustomerDto) => {
  emits('change', row)
  visible.value = false
}

const handleClose = () => {
  visible.value = false
}

watch(visible, (newVal) => {
  if (newVal) {
    queryCustomer()
  }
})
</script>
