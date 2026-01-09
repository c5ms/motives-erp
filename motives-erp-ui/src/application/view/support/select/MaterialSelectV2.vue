<template>
  <el-input  v-model="displayText" :disabled="disabled" clearable placeholder="请选择物料" readonly @clear="handleClear">
    <template #append>
      <el-button :icon="Search" @click="showDialog = true"/>
    </template>
  </el-input>

  <el-drawer v-model="showDialog" title="选择物料" size="1160px" @close="showDialog = false" append-to-body>
      <div class="p-2 size-full">
        <app-grid-view :grid="materialGrid" pagination query-form-label-width="5em" show-query-form @query="queryMaterial">
          <template #form>
            <app-grid-params-field label="物料大类">
              <app-dict-select v-model="materialGridParams.query.category" :dictionary="SysDictionary.MaterialCategory" :disabled="!!props.category" clearable placeholder="全部"/>
            </app-grid-params-field>
            <app-grid-params-field label="供应商品名">
              <el-input v-model="materialGridParams.query.name" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
            <app-grid-params-field label="供应商品号">
              <el-input v-model="materialGridParams.query.supplierProductNo" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
            <app-grid-params-field label="我司品号">
              <el-input v-model="materialGridParams.query.internalMaterialNo" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
            <app-grid-params-field label="客户品号">
              <el-input v-model="materialGridParams.query.customerMaterialNo" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
            <app-grid-params-field label="供应商">
              <supplier-select v-model="materialGridParams.query.supplierId" :disabled="!!props.supplierId" clearable/>
            </app-grid-params-field>
            <app-grid-params-field label="客户">
              <customer-select v-model="materialGridParams.query.customerId" :disabled="!!props.customerId" clearable/>
            </app-grid-params-field>
          </template>

          <template #buttons>
            <el-button :icon="Search" type="primary" @click="queryMaterial()">查询</el-button>
            <el-button :icon="Undo" type="primary" @click="queryMaterial(true)">重置</el-button>
          </template>

          <template #data>
            <el-table :data="materialGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-click="handleSelectMaterial">
              <el-table-column label="#" width="60" prop="id"/>
              <el-table-column v-slot="{row}" label="分类" width="130" prop="type">
                <div class="space-x-1">
                  <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.category" plain/>
                  <span>/</span>
                  <app-dict-render v-if="row.category===MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="row.type" plain/>
                  <app-dict-render v-if="row.category===MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="row.type" plain/>
                </div>
              </el-table-column>
              <el-table-column label="供应商品名" min-width="200" prop="name"/>
              <el-table-column label="供应商品号" prop="supplierMaterialNo" min-width="150"/>
              <el-table-column label="我司品号" prop="internalMaterialNo" min-width="150"/>
              <el-table-column label="客户品号" prop="customerMaterialNo" min-width="150"/>
              <el-table-column label="开发类型" width="100" v-slot="{row}">
                <app-dict-render :dictionary="SysDictionary.MaterialSource" :value="row.source"/>
              </el-table-column>
              <el-table-column label="供应商" prop="supplier.shortName" width="150"/>
            </el-table>
          </template>
        </app-grid-view>
      </div>
  </el-drawer>
</template>

<script setup lang="ts">
import {computed, ref, watch} from "vue";
import {Search, Undo} from "@icon-park/vue-next";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import materialApi from "@/application/api/materialApi.ts";
import type MaterialDto from "@/application/model/dto/MaterialDto";
import type MaterialQuery from "@/application/model/query/MaterialQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";
import SupplierSelect from "@/application/view/support/select/SupplierSelect.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";

const props = defineProps<{
  disabled?: boolean
  category?: string
  supplierId?: number
  customerId?: number
}>()

const emits = defineEmits(['change'])

const input = defineModel<number | null>()

const showDialog = ref(false)
const selectedMaterial = ref<MaterialDto | null>(null)
const materialGrid = useDataGrid<MaterialDto>()
const materialGridParams = useDataGridParams<MaterialQuery>({
  category: props.category,
  supplierId: props.supplierId,
  customerId: props.customerId,
  status: MaterialStatus.ENABLED.name
})

const displayText = computed(() => {
  if(!selectedMaterial.value){
    return '请选择...'
  }
  return `${selectedMaterial.value?.name || ''} # ${selectedMaterial.value?.id || ''}`
})

const queryMaterial = async (reset: boolean = false) => {
  try {
    reset && materialGridParams.reset()
    if (reset) {
      materialGridParams.query.category = props.category
      materialGridParams.query.supplierId = props.supplierId
      materialGridParams.query.customerId = props.customerId
    }
    materialGridParams.query.status = MaterialStatus.ENABLED.name
    materialGrid.startLoading()
    const result = await materialApi.query(materialGridParams.query, materialGrid.pagination)
    materialGrid.updatePage(result)
  } finally {
    materialGrid.finishLoading()
  }
}

const handleSelectMaterial = (row: MaterialDto) => {
  selectedMaterial.value = row
  input.value = row.id || null
  emits('change', row)
  showDialog.value = false
}

const handleClear = () => {
  selectedMaterial.value = null
  input.value = null
  emits('change', null)
}

watch(input, async (newVal) => {
  if (newVal && !selectedMaterial.value) {
    try {
      selectedMaterial.value = await materialApi.getById(newVal)
    } catch (e) {
      console.error('加载物料失败:', e)
    }
  } else if (!newVal) {
    selectedMaterial.value = null
  }
}, {immediate: true})

watch(showDialog, (newVal) => {
  if (newVal) {
    queryMaterial()
  }
})

watch(() => [props.category, props.supplierId, props.customerId], () => {
  materialGridParams.query.category = props.category
  materialGridParams.query.supplierId = props.supplierId
  materialGridParams.query.customerId = props.customerId
}, {immediate: true})
</script>
