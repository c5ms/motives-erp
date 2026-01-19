<template>
  <app-page>
    <app-grid-view :grid="remainderGrid" pagination query-form-label-width="8em" show-query-form @query="queryRemainder">

      <template #form>
        <app-grid-params-field label="工厂">
          <factory-select v-model="remainderGridParams.query.factoryId" clearable placeholder="请选择工厂"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="remainderGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="订单号">
          <el-input v-model.trim="remainderGridParams.query.orderNo" clearable placeholder="请输入订单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户订单号">
          <el-input v-model.trim="remainderGridParams.query.customerOrderNo" clearable placeholder="请输入客户订单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="remainderGridParams.query.status" :dictionary="SysDictionary.FactoryMaterialRemainderStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRemainder()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryRemainder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="remainderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="工厂" prop="factory.shortName" width="150"/>
          <el-table-column label="物料" prop="material.name" v-slot="{row}">
            <material-cell :material="row.material" show-main/>
          </el-table-column>
          <el-table-column label="收料数量" prop="receiveQty" width="120" align="right" v-slot="{row}">
            <span v-if="row.receiveQty != null">
              {{ utils.formatter.number(row.receiveQty, {digits: 2}) }}{{ row.material?.baseUnit ? ' ' + BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
            </span>
            <span v-else>-</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.FactoryMaterialRemainderStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="创建时间" prop="createAt" width="160"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="更新时间" prop="updateAt" width="160"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {Search, Undo} from "@icon-park/vue-next";
import factoryMaterialRemainderApi from '@/application/api/factoryMaterialRemainderApi.ts';
import type FactoryMaterialRemainderDto from '@/application/model/dto/FactoryMaterialRemainderDto';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import Notifier from "@/framework/util/Notifier.ts";
import type FactoryMaterialRemainderQuery from "@/application/model/query/FactoryMaterialRemainderQuery.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";

const remainderGrid = useDataGrid<FactoryMaterialRemainderDto>();
const remainderGridParams = useDataGridParams<FactoryMaterialRemainderQuery>({})

const queryRemainder = async (reset: boolean = false) => {
  try {
    reset && remainderGridParams.reset();
    if (!remainderGridParams.query.factoryId) {
      Notifier.messageWarning('请选择工厂');
      return;
    }
    if (!remainderGridParams.query.styleNo && !remainderGridParams.query.orderNo && !remainderGridParams.query.customerOrderNo) {
      Notifier.messageWarning('请至少输入款号、订单号或客户订单号中的一个');
      return;
    }
    remainderGrid.startLoading();
    const result = await factoryMaterialRemainderApi.query(remainderGridParams.query, remainderGrid.pagination);
    remainderGrid.updatePage(result)
  } finally {
    remainderGrid.finishLoading();
  }
};
</script>
