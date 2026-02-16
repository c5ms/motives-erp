<template>
  <div v-loading="loading" :class="{'rich-cell-box':border}">
    <div class="flex flex-col h-full">
      <div v-if="material" class="w-full">
        <div class="flex w-full font-semibold">
          <div class="space-x-1 w-full flex items-center">
            <div>#{{ material?.id }}</div>
            <div class="truncate text-ellipsis ">
              <span>{{ material?.supplierArticle }}</span>
            </div>
            <div class="text-orange-500 space-x-0.5 text-xs">
              <span>{{ material.price }}</span>
              <span>{{ bizDictionary.Currency.findLabel(material?.purchaseCurrency!) }}</span>
              <span>/</span>
              <span>{{ bizDictionary.MaterialUnit.findLabel(material?.baseUnit!) }}</span>
            </div>
          </div>
        </div>

        <div :class="{['grid-cols-'+columns||1]:true}" class="text-xs grid grid-flow-dense overflow-hidden">
          <div title="品名" v-if="showMain" class="text-nowrap">
            <span class="text-gray-400">品名：</span>
            <span>{{ material?.invoiceName || '-' }}</span>
          </div>
          <div title="颜色" v-if="showMain" class="text-nowrap">
            <span class="text-gray-400">颜色：</span>
            <span :title="material?.color">{{ material?.color || '-' }}</span>
          </div>
          <div v-if="showMain" class="text-nowrap">
            <span class="text-gray-400">规格：</span>
            <span v-if="material?.specification">
              {{ material.specification }}
            </span>
            <span v-else>-</span>
          </div>
          <div v-if="showOthers" class="text-nowrap">
            <span class="text-gray-400">纱织：</span>
            <span>{{ material?.construction || '-' }}</span>
          </div>
          <div v-if="showOthers" class="text-nowrap">
            <span class="text-gray-400">密度：</span>
            <span>{{ material?.density || '-' }}</span>
          </div>
          <div v-if="showOthers" class="text-nowrap">
            <span class="text-gray-400">克重：</span>
            <span>{{ material?.weight }}</span>
            <span>{{ bizDictionary.MaterialUnit.findLabel(material?.baseUnit!) }}</span>
          </div>
          <div v-if="showOthers" class="text-nowrap">
            <div class=" space-x-0.5">
              <span class="text-gray-400">转换：</span>
              <span>1</span>
              <span>{{ bizDictionary.MaterialUnit.findLabel(material?.purchaseUnit!) }}</span>
              <span>=</span>
              <span>{{ material?.conversionRate }}</span>
              <span>{{ bizDictionary.MaterialUnit.findLabel(material?.baseUnit!) }}</span>
            </div>
          </div>
          <div v-if="showMain" class="text-nowrap">
            <span class="text-gray-400">成分：</span>
            <span :title="material?.composition">{{ material?.composition }}</span>
          </div>
        </div>
      </div>
      <div v-if="!material" class="text-gray-400 grow">
        <span class="text-gray-400">未选择物料...</span>
      </div>
      <div v-if="!editable && showId" class="flex w-full mt-0.5 border rounded px-2 border-gray-300">
        <div class="w-full bg-gray-50" @dblclick.stop>#{{ material?.id }}</div>
      </div>
      <el-input v-if="editable"
                ref="quickInputRef"
                v-model.number="quickIdInput"
                autofocus
                class="mat-quick-elect"
                :placeholder="material?.id??''+''"
                tabindex="1"
                @blur="handleQuickSet"
                @keyup.enter="handleQuickSet"
                @keydown.tab="handleQuickSet">
        <template #prefix>
          <span class="text-gray-400 text-xs">#</span>
        </template>
        <template #suffix>
          <el-button :icon="Search" link @click="showSelectWindow = true"/>
          <el-button :icon="Clear" link @click="clear"/>
        </template>
      </el-input>
    </div>
    <material-select-window v-if="editable"
                            v-model="showSelectWindow"
                            :category="filterCategory"
                            :customer-id="filterCustomerId"
                            :supplier-id="filterSupplierId"
                            @change="handleMaterialChange"/>
  </div>
</template>

<script lang="ts" setup>
import {nextTick, ref, useTemplateRef} from "vue";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialSelectWindow from "@/application/view/support/select/MaterialSelectWindow.vue";
import materialApi from "@/application/api/materialApi.ts";
import {Clear, Search} from "@icon-park/vue-next";
import notifier from "@/framework/util/Notifier.ts";

const props = defineProps<{
  material?: MaterialVo | null;
  materialId?: number | null;
  border?: boolean;
  showId?: boolean
  showMain?: boolean
  showOthers?: boolean
  showCategory?: boolean;
  columns?: number
  editable?: boolean;
  filterCategory?: string;
  filterSupplierId?: number;
  filterCustomerId?: number;
}>()

const showSelectWindow = ref(false)
const quickIdInput = ref<number | null>(props.materialId || props.material?.id || null)
const loading = ref(false)
const quickInputRef = useTemplateRef<InstanceType<typeof import('element-plus').ElInput>>('quickInputRef')

const emits = defineEmits<{
  'update:material': [material: MaterialVo | null]
  'update:materialId': [material: number | null]
  select: [material: MaterialDto | null]
}>()

const handleMaterialChange = (mat: MaterialDto | null) => {
  emits('update:material', mat as MaterialVo | null)
  emits('update:materialId', mat?.id || null)
  emits('select', mat)
  quickIdInput.value = mat?.id!
}

const clear = () => {
  handleMaterialChange(null)
  quickIdInput.value = null;
}

const triggerNextQuickSelect = () => {
  nextTick(() => {
    const inputElement = quickInputRef.value?.$el?.querySelector('input') as HTMLInputElement
    if (!inputElement) {
      return
    }

    const allQuickSelectInputs = Array.from(
      document.querySelectorAll('.mat-quick-elect input')
    ) as HTMLInputElement[]

    const currentIndex = allQuickSelectInputs.indexOf(inputElement)

    if (currentIndex >= 0 && currentIndex < allQuickSelectInputs.length - 1) {
      const nextInput = allQuickSelectInputs[currentIndex + 1]
      if (nextInput) {
        nextInput.focus()
      }
    }
  })
}

const handleQuickSet = async () => {
  const id = quickIdInput.value
  if (!id) {
    return
  }

  if (id === props.material?.id || props.materialId === id) {
    return
  }

  if (loading.value) {
    return
  }

  loading.value = true
  try {
    const materialDto = await materialApi.getById(id)
    if (materialDto) {
      handleMaterialChange(materialDto)
      notifier.messageSuccess(`物料 #${id} 设置成功`)
      triggerNextQuickSelect()
    } else {
      notifier.messageWarning(`未找到物料 #${id}`)
    }
  } finally {
    loading.value = false
  }
}
</script>

