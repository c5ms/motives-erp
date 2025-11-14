<script setup lang="ts">

import AppTag from "@/framework/component/AppTag.vue";
import {EditableItem} from "@/framework/util/useArrayEditor.ts";

const props = defineProps<{
  item: EditableItem<any>
}>()

</script>

<template>
  <div class="mr-1 inline-block w-8">
    <app-tag v-if="props.item.isNew" type="success">新</app-tag>
    <app-tag v-else-if="props.item.isDeleted" type="danger">删</app-tag>
    <app-tag v-else-if="props.item.isEditing" type="primary">改</app-tag>
    <app-tag v-else-if="props.item.isEditing" type="primary">-</app-tag>
  </div>
</template>

<style scoped>

</style>
