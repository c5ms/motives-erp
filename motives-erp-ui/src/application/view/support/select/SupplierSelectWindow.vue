<template>
  <el-dialog v-model="visible" append-to-body width="80%"  @close="handleClose" title="选择供应商" >
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="supplierGrid" pagination query-form-label-width="5em" show-query-form @query="querySupplier">
        <template #form>
          <app-grid-params-field label="供应商名称">
            <el-input v-model="supplierGridParams.query.name" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-params-field>
          <app-grid-params-field label="供应商简称">
            <el-input v-model="supplierGridParams.query.shortName" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-params-field>
          <app-grid-params-field label="状态">
            <app-dict-select v-model="supplierGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部"/>
          </app-grid-params-field>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="querySupplier()">查询</el-button>
          <el-button :icon="Undo" type="primary" @click="querySupplier(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="supplierGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-click="handleSelectSupplier">
            <el-table-column label="#" prop="id" width="60"/>
            <el-table-column label="供应商名称" prop="name"/>
            <el-table-column label="供应商简称" prop="shortName"/>
            <el-table-column v-slot="{row}" align="center" label="类型" width="100">
              <div class="space-x-1">
                <app-tag v-if="row.isFabric">面料</app-tag>
                <app-tag v-if="row.isAccessory">辅料</app-tag>
              </div>
            </el-table-column>
            <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Country)" label="所属国家" prop="country" width="90"/>
            <el-table-column label="所属地区" prop="region" width="100"/>
            <el-table-column label="类别" prop="category" width="100"/>
            <el-table-column label="来源" prop="source" width="100"/>
            <el-table-column label="性质" prop="nature" width="100"/>
            <el-table-column label="电话" prop="phone" width="120"/>
            <el-table-column label="邮箱" prop="email" width="160"/>
            <el-table-column :formatter="appGridFormatter.yesOrNo('有','无')" align="center" label="GRS认证" prop="isGrsCertification" width="90"/>
            <el-table-column :formatter="appGridFormatter.yesOrNo('是','否')" align="center" label="是否海外" prop="isOversea" width="90"/>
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
import AppTag from "@/framework/component/AppTag.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import supplierApi from "@/application/api/supplierApi.ts";
import type SupplierDto from "@/application/model/dto/SupplierDto";
import type SupplierQuery from "@/application/model/query/SupplierQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import AppWindow from "@/framework/component/AppWindow.vue";

const emits = defineEmits<{
  change: [supplier: SupplierDto | null]
}>()

const visible = defineModel<boolean>()

const supplierGrid = useDataGrid<SupplierDto>()
const supplierGridParams = useDataGridParams<SupplierQuery>({})

const querySupplier = async (reset: boolean = false) => {
  try {
    reset && supplierGridParams.reset()
    supplierGridParams.query.status = PartnerStatus.ENABLED.name
    supplierGrid.startLoading()
    const result = await supplierApi.query(supplierGridParams.query, supplierGrid.pagination)
    supplierGrid.updatePage(result)
  } finally {
    supplierGrid.finishLoading()
  }
}

const handleSelectSupplier = (row: SupplierDto) => {
  emits('change', row)
  visible.value = false
}

const handleClose = () => {
  visible.value = false
}

watch(visible, (newVal) => {
  if (newVal) {
    querySupplier()
  }
})
</script>
