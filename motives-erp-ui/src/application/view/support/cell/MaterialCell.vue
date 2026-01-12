<template>
  <div v-loading="loading"
       class="space-y-0.5 px-1 py-1"
       :class="{' border border-gray-200 bg-sky-50':border}">
    <div class="font-semibold flex">
      <div v-if="!material" class="text-gray-400 grow">
        <span v-if="!editable" class="text-gray-400">未选择物料...</span>
        <span v-if="editable">请选择...</span>
      </div>
      <div v-if="material && (showHeader ||showAll)" class=" truncate text-ellipsis grow  max-w-full space-x-1">
        <span v-if="showCategory ||showAll">{{ SysDictionary.MaterialCategory.findLabel(material?.category!) }}</span>
        <span v-if="showId ||showAll">#{{ material?.id }}</span>
        <span>{{ material?.name }}</span>
      </div>
      <div>
        <el-button v-if="editable && !useQuickSelect " :icon="Search" link @click="showSelectWindow = true"/>
        <el-button v-if="editable && !useQuickSelect " :icon="Clear" link @click="clear"/>
      </div>
    </div>
    <el-input ref="quickInputRef"
              class="mat-quick-elect"
              tabindex="1"
              autofocus
              v-if="useQuickSelect"
              v-model.number="quickIdInput"
              placeholder="按ID定位"
              @keyup.enter="handleQuickSet"
              @keydown.tab="handleQuickSet">
      <template #prefix>
        <span class="text-gray-400 text-xs">#</span>
      </template>
      <template #suffix>
        <el-button v-if="editable " :icon="Location" link @click="showSelectWindow = true"/>
        <el-button v-if="editable " :icon="Clear" link/>
      </template>
    </el-input>
    <div v-if="material" class="text-xs">
      <div v-if="showSupplierMaterialNo ||showAll">
        <span class="text-gray-400">品号：</span>
        <span class="text-gray-400">{{ material?.supplierMaterialNo || '-' }}</span>
      </div>
      <div v-if="showPrice ||showAll">
        <div class="text-orange-500 space-x-0.5">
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
      <div v-if="showComposition ||showAll">
        <span class="text-gray-400">成分：</span>
        <span>{{ material?.composition }}</span>
      </div>
      <div v-if="showColor ||showAll">
        <span class="text-gray-400">颜色：</span>
        <span>{{ material?.color || '-' }}</span>
      </div>
      <div v-if="showSpec ||showAll">
        <span class="text-gray-400">规格：</span>
        <span>{{ material?.specification || '-' }}</span>
      </div>
    </div>
    <material-select-window v-if="editable"
                            v-model="showSelectWindow"
                            :category="filterCategory"
                            :supplier-id="filterSupplierId"
                            :customer-id="filterCustomerId"
                            @change="handleMaterialChange"/>
  </div>

</template>

<script lang="ts" setup>
import {nextTick, ref, useTemplateRef} from "vue";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialSelectWindow from "@/application/view/support/select/MaterialSelectWindow.vue";
import materialApi from "@/application/api/materialApi.ts";
import {Clear, Search} from "@icon-park/vue-next";
import notifier from "@/framework/util/Notifier.ts";
import {Location} from "@element-plus/icons-vue";

defineProps<{
  material?: MaterialVo;
  materialId?: number;
  border?: boolean;
  showAll?: boolean

  showId?: boolean;
  showHeader?: boolean;
  showCategory?: boolean;
  showPrice?: boolean;
  showComposition?: boolean;
  showSupplierMaterialNo?: boolean;
  showColor?: boolean;
  showSpec?: boolean;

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
  select: [material: MaterialDto]
  clear: []
}>()

const handleMaterialChange = (mat: MaterialDto | null) => {
  emits('update:material', mat)
  emits('update:materialId', mat?.id || null)
  if (mat) {
    emits('select', mat)
  } else {
    emits('clear')
  }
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

