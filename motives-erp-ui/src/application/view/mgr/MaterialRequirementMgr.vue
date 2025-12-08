<template>
  <app-page>
    <app-grid-view :grid="materialRequirementGrid" @query="queryMaterialRequirement" query-form-label-width="5em" pagination show-query-form>
      <template #form>
        <app-grid-params-field label="订单编号">
          <el-input v-model="materialRequirementGridParams.query.orderNo" clearable placeholder="请输入订单编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户订单号">
          <el-input v-model="materialRequirementGridParams.query.customerOrderNo" clearable placeholder="请输入客户订单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="materialRequirementGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="物料类型">
          <app-dict-select v-model="materialRequirementGridParams.query.materialCategory" :dictionary="SysDictionary.MaterialCategory" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="物料名称">
          <el-input v-model="materialRequirementGridParams.query.materialName" clearable placeholder="请输入物料名称"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select v-model="materialRequirementGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="materialRequirementGridParams.query.status" :dictionary="SysDictionary.MaterialRequirementStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryMaterialRequirement()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryMaterialRequirement(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="materialRequirementGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="订单编号" width="120" v-slot="{row}">
            <span v-if="row.order?.no">{{ row.order.no }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="客户订单号" width="110" v-slot="{row}">
            <span v-if="row.order?.customerOrderNo">{{ row.order.customerOrderNo + '' + (row.order.customerOrderItemNo ? '-' + row.order.customerOrderItemNo : '') }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="款号" width="120" v-slot="{row}">
            <span v-if="row.order?.styleNo">{{ row.order.styleNo }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="订单项" width="150" v-slot="{row}">
            <div v-if="row.orderItem && row.order" class="space-x-1 flex">
              <span>{{ row.orderItem.color || '-' }}</span>
              <span>-</span>
              <span>{{ row.orderItem.size || '-' }}</span>
              <span>-</span>
              <span>
                <span>{{ row.orderItem.originalQuantity || 0 }}</span>
                <app-dict-render v-if="row.order.unit" :dictionary="bizDictionary.GarmentUnit" :value="row.order.unit" plain class="ml-1"/>
              </span>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="物料类型" width="80" align="center" v-slot="{row}">
            <app-dict-render v-if="row.materialCategory" :dictionary="SysDictionary.MaterialCategory" :value="row.materialCategory" plain/>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="物料分类" width="80" v-slot="{row}">
            <app-dict-render v-if="row.materialCategory === MaterialCategory.FABRIC.name && row.material" :dictionary="bizDictionary.FabricType" :value="row.material.subcategory" plain/>
            <app-dict-render v-if="row.materialCategory === MaterialCategory.ACCESSORY.name && row.material" :dictionary="bizDictionary.AccessoryType" :value="row.material.subcategory" plain/>
            <span v-if="!row.material" class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="物料名称" min-width="150" v-slot="{row}">
            <div v-if="row.material">
              <div class="font-bold text-blue-600">{{ row.material.name }}</div>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="物料颜色" prop="color" width="90" v-slot="{row}">
            <span v-if="row.color" class="font-bold text-blue-600">{{ row.color }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="物料尺码" prop="size" width="90" v-slot="{row}">
            <span v-if="row.size" class="font-bold text-blue-600">{{ row.size }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="已采/需求" prop="acquiredQty" width="150" align="right" v-slot="{row}">
            <progress-line :value="row.acquiredQty || 0" :total="row.demandQty"/>
          </el-table-column>
          <el-table-column label="待采数量" prop="purchasableQty" width="90" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="单位" prop="material.unit" width="60" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit, true)"/>
          <el-table-column label="状态" prop="status" width="100" align="center" v-slot="{row}">
            <app-dict-render :dictionary="SysDictionary.MaterialRequirementStatus" :value="row.status"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted} from "vue";
import {Search, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import materialRequirementApi from "@/application/api/materialRequirementApi.ts";
import type {MaterialRequirementDto} from "@/application/model/dto/MaterialRequirementDto";
import type {MaterialRequirementQuery} from "@/application/model/query/MaterialRequirementQuery";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";

const materialRequirementGrid = useDataGrid<MaterialRequirementDto>();
const materialRequirementGridParams = useDataGridParams<MaterialRequirementQuery>({});

const queryMaterialRequirement = async (reset: boolean = false) => {
  try {
    reset && materialRequirementGridParams.reset();
    materialRequirementGrid.startLoading();
    const result = await materialRequirementApi.query(materialRequirementGridParams.query, materialRequirementGrid.pagination);
    materialRequirementGrid.updatePage(result);
  } finally {
    materialRequirementGrid.finishLoading();
  }
};

onMounted(() => queryMaterialRequirement());
</script>
