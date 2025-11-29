<template>
  <div>
    {{ props.customer?.name }} [{{ props.customer?.code }}]
  </div>
</template>

<script setup lang="ts">
import type {CustomerDto} from "@/application/model/dto/CustomerDto";

const props = defineProps<{
  customer: CustomerDto
}>()
</script>

