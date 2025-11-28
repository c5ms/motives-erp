<template>
  <el-tabs v-model="activeTab" type="border-card">
    <el-tab-pane :name="MaterialCategory.FABRIC">
      <template #label>
        <span>面料清单</span>
        <el-badge :value="fabricCount" class="ml-2" type="success" :hidden="fabricCount === 0"/>
      </template>
      <sales-order-execution-fabrics :execution="execution" @saved="handleSaved"/>
    </el-tab-pane>
    <el-tab-pane :name="MaterialCategory.ACCESSORY">
      <template #label>
        <span>辅料清单</span>
        <el-badge :value="accessoryCount" class="ml-2" type="success" :hidden="accessoryCount === 0"/>
      </template>
      <sales-order-execution-accessories :execution="execution" @saved="handleSaved"/>
    </el-tab-pane>
  </el-tabs>
</template>

<script setup lang="ts">
import type {SalesOrderExecution} from "@/application/api/salesOrderExecutionApi.ts";
import {computed, ref} from "vue";
import SalesOrderExecutionFabrics from "@/application/view/component/order/SalesOrderExecutionFabrics.vue";
import SalesOrderExecutionAccessories from "@/application/view/component/order/SalesOrderExecutionAccessories.vue";
import {MaterialCategory} from "@/application/common/enums.ts";

const props = defineProps<{
  execution: SalesOrderExecution
}>()

const emits = defineEmits(['saved'])

const activeTab = ref(MaterialCategory.FABRIC)

const materials = computed(() => props.execution.materials || [])
const fabricCount = computed(() => materials.value.filter(m => m.category === MaterialCategory.FABRIC).length)
const accessoryCount = computed(() => materials.value.filter(m => m.category === MaterialCategory.ACCESSORY).length)

const handleSaved = () => {
  emits('saved')
}
</script>

