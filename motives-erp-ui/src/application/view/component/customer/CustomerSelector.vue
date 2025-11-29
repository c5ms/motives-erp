<template>
  <app-selector :selector="selector" :disabled="props.disabled" @opened="handleQuery">
    <template #label>
      <customer-title :customer="selector.data!"/>
    </template>
    <template #data>
      <app-grid-view :grid="dataGrid" @query="handleQuery" pagination>
        <template #form>
          <app-grid-params-field label="客户编码">
            <el-input v-model="dataQuery.query.code" clearable placeholder="请输入客户编码"/>
          </app-grid-params-field>
          <app-grid-params-field label="客户名称">
            <el-input v-model="dataQuery.query.name" clearable placeholder="请输入客户名称"/>
          </app-grid-params-field>
        </template>
        <template #buttons>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button type="primary" :icon="Undo" @click="resetQuery()">重置</el-button>
        </template>
        <template #data>
          <div class="space-y-1 p-1 grid xl:grid-cols-2 2xl:grid-cols-3 gap-2">
            <customer-card v-for="customer in dataGrid.rows" @click="handleSelect(customer)" :customer="customer"/>
          </div>

          <div v-if="dataGrid.rows.length === 0" class="text-center py-12">
            <el-empty description="暂无客户数据"/>
          </div>
        </template>
      </app-grid-view>
    </template>
  </app-selector>
</template>

<script setup lang="ts">
import {Search, Undo} from "@icon-park/vue-next";
import customerApi from "@/application/api/customerApi.ts";
import type {CustomerDto} from "@/application/model/dto/CustomerDto";
import type {CustomerQuery} from "@/application/model/query/CustomerQuery";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppSelector from "@/framework/component/AppSelector.vue";
import {set, watchThrottled} from "@vueuse/core";
import useDataSelector from "@/framework/util/useDataSelector.ts";
import CustomerCard from "@/application/view/component/customer/CustomerCard.vue";
import CustomerTitle from "@/application/view/component/customer/CustomerTitle.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";

const input = defineModel<number>()
const props = defineProps<{
  disabled?: boolean;
}>()

const selector = useDataSelector<Customer>()
const dataQuery = useDataGridParams<CustomerQuery>({})
const dataGrid = useDataGrid<Customer>();

const resetQuery = () => {
  dataQuery.reset()
  handleQuery();
}

const handleQuery = async () => {
  try {
    dataGrid.startLoading();
    const result = await customerApi.query(dataQuery.query, dataGrid.paginationQuery);
    dataGrid.updatePage(result)
  } finally {
    dataGrid.finishLoading();
  }
};

const handleLoad = async () => {
  if (!input.value) {
    selector.clear()
    return
  }
  try {
    selector.startLoading();
    const customer = await customerApi.getById(input.value!)
    handleSelect(customer)
  } finally {
    selector.stopLoading()
  }
}

const handleSelect = (customer: Customer) => {
  selector.select(customer)
  set(input, customer.id)
}

watchThrottled(
  () => input.value,
  () => handleLoad(),
  {throttle: 150, immediate: true},
)
</script>

