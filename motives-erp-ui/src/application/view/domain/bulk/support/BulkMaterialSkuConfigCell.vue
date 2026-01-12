<template>
  <material-cell v-model:material="skuConfig.material"
                 show-id
                 show-header
                 show-composition
                 show-supplier-material-no
                 show-price
                 show-color
                 show-spec
                 border

                 :filterCategory="category"
                 :editable="isEditing"
                 :use-quick-select="isEditing"
                 @select="handleMaterialChange"/>
</template>

<script setup lang="ts">
import type BulkMaterialSkuConfigDto from "@/application/model/dto/BulkMaterialSkuConfigDto.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";

const props = defineProps<{
  skuConfig: BulkMaterialSkuConfigDto;
  isEditing: boolean;
  category: string;
}>()

const emits = defineEmits<{
  change: [material: MaterialDto|undefined]
}>()

const handleMaterialChange = (mat: MaterialDto | null) => {
  if (mat) {
    props.skuConfig.materialId = mat.id
  }
  emits('change', mat!)
}
</script>
