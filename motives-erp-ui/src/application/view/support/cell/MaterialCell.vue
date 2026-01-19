<template>
  <div v-loading="loading" :class="{'rich-cell-box':border}">
    <div v-if="material" class=" w-full">

      <div class="flex w-full font-semibold">
        <div class="space-x-1 w-full flex items-center">
          <div class="w-10">
            <app-dict-render :dictionary="sysDictionary.MaterialSource" :value="material?.source" plain/>
          </div>
          <div class="truncate text-ellipsis ">
            <span>{{ material?.supplierMaterialNo }}</span>
          </div>
        </div>
      </div>

      <div :class="{['grid-cols-'+columns||1]:true}" class="text-xs grid grid-flow-dense">
        <div v-if="showMain">
          <div class=" space-x-0.5">
            <span class="text-gray-400">价格：</span>
            <span>{{ material?.purchasePrice }}</span>
            <span>{{ bizDictionary.Currency.findLabel(material?.purchaseCurrency!) }}</span>
            <span>/</span>
            <span>{{ bizDictionary.MaterialUnit.findLabel(material?.purchaseUnit!) }}</span>
            <span>=</span>
            <span>{{ material?.conversionRate }}</span>
            <span>{{ bizDictionary.MaterialUnit.findLabel(material?.baseUnit!) }}</span>
          </div>
        </div>
        <div v-if="showMain">
          <span class="text-gray-400">颜色：</span>
          <span>{{ material?.color || '-' }}</span>
        </div>
        <div v-if="showMain">
          <span class="text-gray-400">规格：</span>
          <span>{{ material?.specification || '-' }}</span>
        </div>
        <div v-if="showOthers">
          <span class="text-gray-400">幅宽：</span>
          <span>{{ material?.width }}</span>
          <span>{{ bizDictionary.MaterialUnit.findLabel(material?.baseUnit!) }}</span>
        </div>
        <div v-if="showOthers">
          <span class="text-gray-400">克重：</span>
          <span>{{ material?.weight }}</span>
          <span>{{ bizDictionary.MaterialUnit.findLabel(material?.baseUnit!) }}</span>
        </div>
        <div v-if="showMain">
          <span class="text-gray-400">成分：</span>
          <span>{{ material?.composition }}</span>
        </div>
      </div>
    </div>

    <div v-if="!material" class="text-gray-400 grow">
      <span class="text-gray-400">未选择物料...</span>
    </div>

    <div class="flex w-full mt-0.5 border-t border-gray-300" v-if="!editable && showId">
      <div class="w-full bg-gray-50 ">#{{ material?.id }}</div>
    </div>

    <el-input v-if="editable && useQuickSelect"
              ref="quickInputRef"
              v-model.number="quickIdInput"
              autofocus
              class="mat-quick-elect"
              :placeholder="material?.id"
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

    <material-select-window v-if="editable"
                            v-model="showSelectWindow"
                            :category="filterCategory"
                            :customer-id="filterCustomerId"
                            :supplier-id="filterSupplierId"
                            @change="handleMaterialChange"/>
  </div>

  <!--  <div>-->
  <!--    <el-button v-if="editable && !useQuickSelect " :icon="Search" link @click="showSelectWindow = true"/>-->
  <!--    <el-button v-if="editable && !useQuickSelect " :icon="Clear" link @click="clear"/>-->
  <!--  </div>-->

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
import sysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";

defineProps<{
  material?: MaterialVo | null;
  materialId?: number;
  border?: boolean;
  showId?: boolean
  showMain?: boolean
  showOthers?: boolean
  showCategory?: boolean;
  columns?: number

  editable?: boolean;
  useQuickSelect?: boolean;

  filterCategory?: string;
  filterSupplierId?: number;
  filterCustomerId?: number;
}>()

const showSelectWindow = ref(false)
const quickIdInput = ref<number | null>()
const loading = ref(false)
const quickInputRef = useTemplateRef<InstanceType<typeof import('element-plus').ElInput>>('quickInputRef')

const emits = defineEmits<{
  'update:material': [material: MaterialVo | null]
  'update:materialId': [material: number | null]
  select: [material: MaterialDto | null]
}>()

const handleMaterialChange = (mat: MaterialDto | null) => {
  emits('update:material', mat)
  emits('update:materialId', mat?.id || null)
  emits('select', mat)
}

const clear = () => {
  handleMaterialChange(null)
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

  if (loading.value) {
    return
  }

  loading.value = true
  try {
    const materialDto = await materialApi.getById(id)
    if (materialDto) {
      const materialVo = materialDto as MaterialVo
      emits('update:material', materialVo)
      emits('select', materialDto)
      quickIdInput.value = null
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

