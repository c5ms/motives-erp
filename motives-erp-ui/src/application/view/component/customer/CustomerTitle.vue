<template>
  <div>
    {{ props.customer?.name }} [{{ props.customer?.code }}]
  </div>
</template>

<script setup lang="ts">
import type {Customer} from "@/application/api/customerApi.ts";

const props = defineProps<{
  customer: Customer
}>()
</script>

