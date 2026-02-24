<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择物料">
    <div class="p-2 size-full h-[80vh]">
      <app-grid-view :grid="materialGrid" pagination query-form-label-width="5em" show-query-form @query="queryMaterial">
        <template #form>
          <app-grid-param class="w-[40em]" label="分类">
            <el-cascader v-model="materialGridParams.query.type"
                         :options="materialTypeCascaderOptions"
                         :props="{ value: 'code', label: 'name', children: 'children', checkStrictly: false,emitPath:false }"
                         class="w-full"
                         clearable
                         filterable
                         placeholder="请选择物料分类"/>
          </app-grid-param>
          <app-grid-param label="搜索">
            <el-input v-model="materialGridParams.query.keyword" clearable placeholder="搜索品号、我司品号" @input="handleKeywordInput"/>
          </app-grid-param>
          <app-grid-param label="供应商">
            <supplier-select-v2 v-model="materialGridParams.query.supplierId" :disabled="!!props.supplierId" clearable/>
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryMaterial()">查询</el-button>
          <el-button :icon="Undo" type="primary" @click="queryMaterial(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="materialGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectMaterial">
            <el-table-column label="#" prop="id" width="100"/>
            <el-table-column label="分类" prop="materialType.path" min-width="130"/>
            <el-table-column label="供应商" prop="supplier.shortName" width="130"/>
            <el-table-column label="供应商品号" prop="supplierArticle" :formatter="appGridFormatter.link(handleSelectMaterial)" min-width="100"/>
            <el-table-column label="客户品号" prop="customerArticle"/>
            <el-table-column label="我司品号" prop="internalArticle"/>
            <el-table-column label="开票品名" prop="invoiceName" min-width="100"/>
            <el-table-column label="开票品名-英" prop="invoiceNameEn" min-width="100"/>
            <el-table-column label="登记客户" prop="customer.shortName" width="130"/>
            <el-table-column label="登记来源" prop="source" width="70" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialSource)"/>
            <el-table-column label="单位/转换率" prop="purchaseUnit" width="120" v-slot="{row}">
              <span>1 {{ bizDictionary.MaterialUnit.findLabel(row.purchaseUnit) }}</span>
              <span v-if="row.conversionRate != null && row.conversionRate !== 1"> = {{ row.conversionRate }} {{ bizDictionary.MaterialUnit.findLabel(row.baseUnit) }}</span>
            </el-table-column>
            <el-table-column label="价格" prop="price" width="60" align="right"/>
            <el-table-column label="币种" prop="purchaseCurrency" width="60" :formatter="appGridFormatter.dict(BizDictionary.Currency)" align="center"/>
            <el-table-column label="特价" prop="specialPrice" width="50" align="center" :formatter="appGridFormatter.onTrue('是','warning')"/>
            <el-table-column label="独享" prop="exclusivePrice" width="50" align="center" :formatter="appGridFormatter.onTrue('是','warning')"/>
            <el-table-column label="规格" prop="specification" width="90"/>
            <el-table-column label="颜色" prop="color" width="100"/>
            <el-table-column label="颜色-英" prop="colorEn" width="100"/>
            <el-table-column label="成分" prop="composition" min-width="100"/>
            <el-table-column label="成分-英" prop="compositionEn" min-width="100"/>
            <el-table-column label="纱织" prop="construction" width="90"/>
            <el-table-column label="密度" prop="density" width="90"/>
            <el-table-column label="克重" prop="weight" width="80" align="right"/>
            <el-table-column label="起订量" prop="minimumOrderQuantity" width="80" align="right"/>
            <el-table-column label="生产周期-天" prop="productionCycleDays" align="right"/>
            <el-table-column label="加工方式" prop="technique" min-width="100"/>
            <!--          <el-table-column label="编码" prop="code" min-width="180"/>-->
            <el-table-column label="备注" prop="remark" min-width="130"/>
            <el-table-column label="状态" prop="status" align="center" fixed="right" width="80" :formatter="appGridFormatter.dict(SysDictionary.MaterialStatus)"/>
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import {onMounted, ref, watch} from "vue";
import {Search, Undo} from "@icon-park/vue-next";
import {useDebounceFn} from "@vueuse/core";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import materialApi from "@/application/api/materialApi.ts";
import type { MaterialDto } from "@/application/model/dto/MaterialDto";
import type { MaterialQuery } from "@/application/model/query/MaterialQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialCategory from "@/application/model/dict/MaterialCategory.ts";
import MaterialStatus from "@/application/model/dict/MaterialStatus.ts";
import materialTypeApi from "@/application/api/materialTypeApi.ts";
import type { MaterialTypeDto } from "@/application/model/dto/MaterialTypeDto";
import XEUtils from "xe-utils/ctor";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";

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

const debouncedQueryMaterial = useDebounceFn(() => {
  queryMaterial()
}, 250)

const handleKeywordInput = () => {
  debouncedQueryMaterial()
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
