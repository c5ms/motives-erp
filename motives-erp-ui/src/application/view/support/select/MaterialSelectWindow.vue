<template>
  <app-window v-model="visible" append-to-body width="80%"   title="选择物料" @close="handleClose">
    <div class="p-2 size-full ">
      <app-grid-view :grid="materialGrid" pagination query-form-label-width="5em" show-query-form @query="queryMaterial">
        <template #form>
          <app-grid-params-field class="w-[40em]" label="物料类型">
            <el-cascader v-model="materialGridParams.query.type"
                         :options="materialTypeCascaderOptions"
                         :props="{ value: 'code', label: 'name', children: 'children', checkStrictly: false,emitPath:false }"
                         class="w-full"
                         clearable
                         filterable
                         placeholder="请选择物料分类"/>
          </app-grid-params-field>
          <br>

          <app-grid-params-field label="品号">
            <el-input v-model="materialGridParams.query.supplierProductNo" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-params-field>
          <app-grid-params-field label="我司品号">
            <el-input v-model="materialGridParams.query.internalMaterialNo" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-params-field>
          <app-grid-params-field label="供应商">
            <supplier-select-v2 v-model="materialGridParams.query.supplierId" :disabled="!!props.supplierId" clearable/>
          </app-grid-params-field>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryMaterial()">查询</el-button>
          <el-button :icon="Undo" type="primary" @click="queryMaterial(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="materialGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-click="handleSelectMaterial">
            <el-table-column label="ID" prop="id" width="60"/>
            <el-table-column label="分类" min-width="120" prop="path"/>
            <el-table-column label="供应商品号" min-width="130" prop="supplierMaterialNo"/>
            <el-table-column label="我司品号" min-width="130" prop="internalMaterialNo"/>
            <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialSource)" label="开发类型" prop="source" width="90"/>
            <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
            <el-table-column v-slot="{row}" label="单位" prop="purchaseUnit" width="140">
              <div class="justify-center items-center space-x-1">
                <span>1</span>
                <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.purchaseUnit" plain/>
                <span>=</span>
                <span>{{ row.conversionRate }}</span>
                <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.baseUnit" plain/>
              </div>
            </el-table-column>
            <el-table-column v-slot="{row}" align="right" label="价格" width="80">
              <span>{{ utils.formatter.number(row.purchasePrice, {digits: 2}) }}</span>
              <span>{{ bizDictionary.Currency.findLabel(row.purchaseCurrency) }}</span>
            </el-table-column>
            <el-table-column label="规格" prop="specification" width="100"/>
            <el-table-column label="成分" prop="composition"/>
            <el-table-column label="颜色" prop="color" width="140"/>
            <el-table-column v-slot="{row}" align="center" label="特价" width="80">
              <app-tag v-if="row.specialPrice" type="warning">特价</app-tag>
            </el-table-column>
            <el-table-column label="物料编码" min-width="200" prop="code"/>
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </app-window>
</template>

<script lang="ts" setup>
import {onMounted, ref, watch} from "vue";
import {Search, Undo} from "@icon-park/vue-next";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppTag from "@/framework/component/AppTag.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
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
import materialTypeApi from "@/application/api/materialTypeApi.ts";
import type MaterialTypeDto from "@/application/model/dto/MaterialTypeDto";
import XEUtils from "xe-utils/ctor";
import utils from "@/framework/util/Utils.ts";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import AppWindow from "@/framework/component/AppWindow.vue";

const props = defineProps<{
  category?: string;
  supplierId?: number;
  customerId?: number;
}>()

const emits = defineEmits<{
  change: [material: MaterialDto | null]
}>()

const visible = defineModel<boolean>()

const materialGrid = useDataGrid<MaterialDto>()
const materialGridParams = useDataGridParams<MaterialQuery>({
  supplierId: props.supplierId,
  status: MaterialStatus.ENABLED.name
})
const materialTypeCascaderOptions = ref<any[]>([])

const loadMaterialTypes = async () => {
  try {
    const result = await materialTypeApi.listAll();

    const fabricTree = XEUtils.toArrayTree(result.filter(item => item.category === MaterialCategory.FABRIC.name), {
      parentKey: 'parentId',
      key: 'id',
    });
    const accessoryTree = XEUtils.toArrayTree(result.filter(item => item.category === MaterialCategory.ACCESSORY.name), {
      parentKey: 'parentId',
      key: 'id',
    });

    materialTypeCascaderOptions.value = [
      {
        id: -1,
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.FABRIC.name),
        category: MaterialCategory.FABRIC.name,
        children: fabricTree
      } as MaterialTypeDto,
      {
        id: -2,
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.ACCESSORY.name),
        category: MaterialCategory.ACCESSORY.name,
        children: accessoryTree
      } as MaterialTypeDto
    ]

  } catch (e) {
    console.error('加载物料分类失败:', e);
  }
}

const queryMaterial = async (reset: boolean = false) => {
  try {
    reset && materialGridParams.reset()
    if (reset) {
      materialGridParams.query.supplierId = props.supplierId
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
  emits('change', row)
  visible.value = false
}

const handleClose = () => {
  visible.value = false
}

watch(visible, (newVal) => {
  if (newVal) {
    queryMaterial()
  }
})

watch(() => props.supplierId, (newId) => {
  materialGridParams.query.supplierId = newId
}, {immediate: true})

onMounted(() => {
  loadMaterialTypes()
})
</script>
