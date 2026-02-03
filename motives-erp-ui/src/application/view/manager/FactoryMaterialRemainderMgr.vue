<template>
  <app-page v-show="!id">
    <app-grid-view :grid="remainGrid" pagination query-form-label-width="6em" show-query-form @query="queryRemain">

      <template #form>
        <app-grid-params-field label="工厂">
          <factory-select-v2 v-model="remainGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="remainGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="remainGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="remainGridParams.query.status" :dictionary="SysDictionary.FactoryMaterialRemainStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRemain()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryRemain(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="remainGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="70"/>
          <el-table-column :formatter="appGridFormatter.link(handleOpenRemain)" label="款号" prop="styleNo" width="160"/>
          <el-table-column label="工厂" prop="factory.shortName" width="160"/>
          <el-table-column label="客户" prop="customer.shortName" width="160"/>
          <el-table-column label="大货出运单号" width="160">
            <template #default="{row}">
              <el-link v-if="row.bulkShipmentNo" type="primary" @click="handleOpenBulkShipment(row.bulkShipmentId)">{{ row.bulkShipmentNo }}</el-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.FactoryMaterialRemainStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="创建时间" prop="createAt" width="160"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="更新时间" prop="updateAt" width="160"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <factory-material-remain-edit v-if="id" :id="id" readonly @back="handleBackFromEdit"/>
</template>

<script lang="ts" setup>
import {onMounted} from "vue";
import {Search, Undo} from "@icon-park/vue-next";
import {useRouter} from "vue-router";
import factoryMaterialRemainApi from '@/application/api/factoryMaterialRemainApi.ts';
import type FactoryMaterialRemainDto from '@/application/model/dto/FactoryMaterialRemainDto.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import {SystemFormats, SystemPages} from "@/application/common/const.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import type FactoryMaterialRemainQuery from "@/application/model/query/FactoryMaterialRemainQuery.ts";
import FactoryMaterialRemainEdit from "@/application/view/domain/production/FactoryMaterialRemainEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const router = useRouter();
const remainGrid = useDataGrid<FactoryMaterialRemainDto>();
const remainGridParams = useDataGridParams<FactoryMaterialRemainQuery>({})
const {id, openById, backToList} = useOpenById();

const queryRemain = async (reset: boolean = false) => {
  try {
    reset && remainGridParams.reset();
    remainGrid.startLoading();
    const result = await factoryMaterialRemainApi.query(remainGridParams.query, remainGrid.page);
    remainGrid.updatePage(result);
  } finally {
    remainGrid.finishLoading();
  }
};

const handleOpenRemain = (row: FactoryMaterialRemainDto) => {
  if (!row.id) {
    return;
  }
  openById(row.id);
}

const handleOpenBulkShipment = (bulkShipmentId?: number) => {
  if (!bulkShipmentId) {
    return;
  }
  router.push({name: SystemPages.bulk_shipment_mgr, query: {id: String(bulkShipmentId)}});
}

const handleBackFromEdit = async () => {
  backToList()
  await queryRemain()
}

onMounted(() => queryRemain())
</script>
