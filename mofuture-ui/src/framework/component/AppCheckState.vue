<script setup lang="ts">

import {Check, Hourglass} from "@icon-park/vue-next";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps({
  checked: Boolean,
  label: String,
});
</script>

<template>
  <app-tag v-if="props.checked" :type="'success'">
    <div class="flex space-x-1 justify-center items-center">
      <span>{{ props.label }}</span>
      <span><Check/></span>
    </div>
  </app-tag>
  <app-tag v-if="!props.checked" :type="'warning'">
    <div class="flex space-x-1 justify-center items-center">
      <span>{{ props.label }}</span>
      <span><Hourglass/></span>
    </div>
  </app-tag>
</template>

<style scoped>

</style>
