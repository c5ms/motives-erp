<template>
  <el-dialog v-model="visible" append-to-body width="80%"  @close="handleClose"  title="选择加工厂" >
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="factoryGrid" pagination query-form-label-width="5em" show-query-form @query="queryFactory">
        <template #form>
          <app-grid-params-field label="加工厂名称">
            <el-input v-model="factoryGridParams.query.name" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-params-field>
          <app-grid-params-field label="加工厂简称">
            <el-input v-model="factoryGridParams.query.shortName" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-params-field>
          <app-grid-params-field label="状态">
            <app-dict-select v-model="factoryGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部"/>
          </app-grid-params-field>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryFactory()">查询</el-button>
          <el-button :icon="Undo" type="primary" @click="queryFactory(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="factoryGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectFactory">
            <el-table-column label="#" prop="id" width="60"/>
            <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleSelectFactory)"/>
            <el-table-column label="简称" prop="shortName" width="150"/>
            <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Country)" label="所属国家" prop="country" width="100"/>
            <el-table-column label="所属地区" prop="region" width="100"/>
            <el-table-column label="加工厂类别" prop="type" width="120"/>
            <el-table-column label="电话" prop="phone" width="120"/>
            <el-table-column label="邮箱" prop="email" width="160"/>
            <el-table-column :formatter="appGridFormatter.yesOrNo('是','否')" align="center" label="是否海外" prop="isOversea" width="90"/>
            <el-table-column :formatter="appGridFormatter.yesOrNo('是','否')" align="center" label="进出口权" prop="importExportRight" width="90"/>
            <el-table-column align="right" label="付款账期" prop="paymentTerm" width="100"/>
            <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" label="合作日期" prop="cooperationDate" width="120"/>
            <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" align="center" fixed="right" label="状态" prop="status" width="90"></el-table-column>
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
import factoryApi from "@/application/api/factoryApi.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto";
import type FactoryQuery from "@/application/model/query/FactoryQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {SystemFormats} from "@/application/common/const.ts";

const emits = defineEmits<{
  change: [factory: FactoryDto | null]
}>()

const visible = defineModel<boolean>()

const factoryGrid = useDataGrid<FactoryDto>()
const factoryGridParams = useDataGridParams<FactoryQuery>({})

const queryFactory = async (reset: boolean = false) => {
  try {
    reset && factoryGridParams.reset()
    factoryGridParams.query.status = PartnerStatus.ENABLED.name
    factoryGrid.startLoading()
    const result = await factoryApi.query(factoryGridParams.query, factoryGrid.pagination)
    factoryGrid.updatePage(result)
  } finally {
    factoryGrid.finishLoading()
  }
}

const handleSelectFactory = (row: FactoryDto) => {
  emits('change', row)
  visible.value = false
}

const handleClose = () => {
  visible.value = false
}

watch(visible, (newVal) => {
  if (newVal) {
    queryFactory()
  }
})
</script>
