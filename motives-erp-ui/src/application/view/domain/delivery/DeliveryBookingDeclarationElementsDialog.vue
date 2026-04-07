<template>
  <el-dialog v-model="visible" title="申报要素编辑" width="900px" @close="handleClose">
    <div v-if="loading" class="flex justify-center py-8">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
    </div>
    <div v-else>
      <el-table :data="declarationGoods" border row-key="id" show-overflow-tooltip>
        <el-table-column label="项号" prop="gdsNo" width="70"/>
        <el-table-column label="商品编码" prop="gdsHsCode" width="120"/>
        <el-table-column label="商品名称" prop="gdsName" min-width="150"/>
        <el-table-column label="申报数量" prop="declQty" width="100"/>
        <el-table-column label="单位" prop="declUnit" width="60"/>
        <el-table-column label="HS编码" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.hsCode" clearable size="small"/>
          </template>
        </el-table-column>
        <el-table-column label="报关品名" min-width="150">
          <template #default="{ row }">
            <el-input v-model="row.declarationName" clearable size="small"/>
          </template>
        </el-table-column>
        <el-table-column label="成份/原料/组份" min-width="150">
          <template #default="{ row }">
            <el-input v-model="row.stuff" clearable size="small"/>
          </template>
        </el-table-column>
        <el-table-column label="货物规格" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.goodsSpec" clearable size="small"/>
          </template>
        </el-table-column>
        <el-table-column label="货物型号" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.goodsModel" clearable size="small"/>
          </template>
        </el-table-column>
        <el-table-column label="货物品牌" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.goodsBrand" clearable size="small"/>
          </template>
        </el-table-column>
        <el-table-column label="单位" min-width="80">
          <template #default="{ row }">
            <el-input v-model="row.unit" clearable size="small"/>
          </template>
        </el-table-column>
        <el-table-column label="境内货源地" min-width="120">
          <template #default="{ row }">
            <el-input v-model="row.domesticSource" clearable size="small"/>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="saving" type="primary" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue'
import { Loading } from '@element-plus/icons-vue'
import deliveryBookingApi from '@/application/api/deliveryBookingApi'
import declarationElementTemplateApi from '@/application/api/declarationElementTemplateApi'
import type { CusDeclareGoodDto } from '@/application/model/dto/CusDeclareGoodDto'
import DeclarationElementType from '@/application/model/enums/DeclarationElementType'
import notifier from '@/framework/util/Notifier'

const props = defineProps<{
  modelValue: boolean
  bookingFileId: number | null
  goodType?: string | { name: string }
}>()

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'saved'): void
}>()

const visible = ref(false)
const loading = ref(false)
const saving = ref(false)
const declarationGoods = ref<CusDeclareGoodDto[]>([])

watch(() => props.modelValue, async (val) => {
  visible.value = val
  if (val && props.bookingFileId) {
    await loadGoods()
  }
})

watch(visible, (val) => {
  emits('update:modelValue', val)
})

const loadGoods = async () => {
  if (!props.bookingFileId) return
  loading.value = true
  try {
    declarationGoods.value = await deliveryBookingApi.listDeclarationGoods(props.bookingFileId)
    await fillLatestTemplates()
  } finally {
    loading.value = false
  }
}

const fillLatestTemplates = async () => {
  for (const good of declarationGoods.value) {
    if (!good.stuff && !good.goodsSpec && !good.goodsModel && !good.goodsBrand && !good.hsCode && !good.declarationName && !good.unit && !good.domesticSource) {
      if (good.styleId) {
        try {
          const template = await declarationElementTemplateApi.getLatestByStyle(good.styleId)
          if (template) {
            good.hsCode = template.hsCode ?? good.hsCode
            good.declarationName = template.declarationName ?? good.declarationName
            good.stuff = template.stuff ?? good.stuff
            good.goodsSpec = template.goodsSpec ?? good.goodsSpec
            good.goodsModel = template.goodsModel ?? good.goodsModel
            good.goodsBrand = template.goodsBrand ?? good.goodsBrand
            good.unit = template.unit ?? good.unit
            good.domesticSource = template.domesticSource ?? good.domesticSource
          }
        } catch (e) {
          console.warn('获取款式申报要素模板失败:', good.styleId, e)
        }
      } else if (good.materialId) {
        try {
          const template = await declarationElementTemplateApi.getLatestByMaterial(good.materialId)
          if (template) {
            good.hsCode = template.hsCode ?? good.hsCode
            good.declarationName = template.declarationName ?? good.declarationName
            good.stuff = template.stuff ?? good.stuff
            good.goodsSpec = template.goodsSpec ?? good.goodsSpec
            good.goodsModel = template.goodsModel ?? good.goodsModel
            good.goodsBrand = template.goodsBrand ?? good.goodsBrand
            good.unit = template.unit ?? good.unit
            good.domesticSource = template.domesticSource ?? good.domesticSource
          }
        } catch (e) {
          console.warn('获取物料申报要素模板失败:', good.materialId, e)
        }
      }
    }
  }
}

const handleSave = async () => {
  if (!declarationGoods.value.length) {
    notifier.messageWarning('没有需要保存的数据')
    return
  }
  saving.value = true
  try {
    const goodTypeName = typeof props.goodType === 'string' ? props.goodType : (props.goodType?.name ?? DeclarationElementType.BULK.name)
    const updates = declarationGoods.value.map(good => ({
      cusDeclareGoodId: good.id!,
      hsCode: good.hsCode,
      declarationName: good.declarationName,
      stuff: good.stuff,
      goodsSpec: good.goodsSpec,
      goodsModel: good.goodsModel,
      goodsBrand: good.goodsBrand,
      unit: good.unit,
      domesticSource: good.domesticSource,
      type: goodTypeName,
      styleId: good.styleId,
      materialId: good.materialId,
    }))
    await Promise.all(updates.map(cmd => deliveryBookingApi.updateDeclarationElement(cmd)))
    notifier.messageSuccess('保存成功')
    emits('saved')
    handleClose()
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '保存失败')
  } finally {
    saving.value = false
  }
}

const handleClose = () => {
  visible.value = false
  declarationGoods.value = []
}
</script>
