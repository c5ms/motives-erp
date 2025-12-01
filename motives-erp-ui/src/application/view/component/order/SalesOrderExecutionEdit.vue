<template>
  <app-page :is-loading="loading.isLoading" use-scroll>
    <div class="space-y-1" v-if="isReady">
      <app-panel title="执行计划信息" :icon="FileText" :is-loading="loading.isLoading">
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSubmit()" :disabled="!executionUtils.canSubmit(state.execution!)" :loading="loading.isLoading">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" :disabled="!executionUtils.canDelete(state.execution!)" :loading="loading.isLoading">删除</el-button>
          </el-button-group>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="款号">
            <span class="font-medium">{{ state.execution!.styleNo || '未设置' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="名称">
            <span class="font-medium">{{ state.execution!.name || '未设置' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <app-dict-render :dictionary="SysDictionary.SalesOrderExecutionStatus" :value="state.execution!.status"/>
          </el-descriptions-item>
          <el-descriptions-item label="客户">
            <span class="font-medium">{{ state.execution!.customer?.name || '未选择' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="尺码">
            <div class="flex flex-wrap gap-1">
              <app-tag v-for="(size, index) in state.execution!.sizes" :key="index" size="small">{{ size }}</app-tag>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="颜色">
            <div class="flex flex-wrap gap-1">
              <app-tag v-for="(color, index) in state.execution!.colors"  >{{color}}</app-tag>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            <span class="font-medium">{{ state.execution!.remark || '无' }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>
      <sales-order-execution-orders :execution="state.execution!" v-model:orders="state.orders" @orders-changed="loadExecution"/>
      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane :name="MaterialCategory.FABRIC.name">
          <template #label>
            <span>面料清单</span>
            <el-badge :value="fabricCount" class="ml-2" type="success" :hidden="fabricCount === 0"/>
          </template>
          <sales-order-execution-materials :execution="state.execution!"
                                           :category="MaterialCategory.FABRIC.name"
                                           @saved="loadExecution"/>
        </el-tab-pane>
        <el-tab-pane :name="MaterialCategory.ACCESSORY.name">
          <template #label>
            <span>辅料清单</span>
            <el-badge :value="accessoryCount" class="ml-2" type="success" :hidden="accessoryCount === 0"/>
          </template>
          <sales-order-execution-materials :execution="state.execution!"
                                           :category="MaterialCategory.ACCESSORY.name"
                                           @saved="loadExecution"/>
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, reactive, ref} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import notifier from "@/framework/util/Notifier.ts";
import {Check, Delete, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SalesOrderExecutionOrders from "@/application/view/component/order/SalesOrderExecutionOrders.vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import XEUtils from "xe-utils/ctor";
import SalesOrderExecutionMaterials from "@/application/view/component/order/SalesOrderExecutionMaterials.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])
const loading = useLoading(false)

const executionUtils = {
  canSubmit: (execution: SalesOrderExecutionDto) => {
    return execution.status === 'DRAFT';
  },
  canDelete: (execution: SalesOrderExecutionDto) => {
    return execution.status === 'DRAFT';
  }
}

const state = reactive({
  execution: null as SalesOrderExecutionDto|null,
  orders: [] as SalesOrderDto[],
})

const loadExecution = async () => {
  try {
    loading.startLoading();
    state.execution = await salesOrderExecutionApi.getById(props.id);
  } catch (error) {
    console.error('加载执行计划失败:', error);
    notifier.messageError('加载执行计划失败');
  } finally {
    loading.finishLoading();
  }
};

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该执行计划吗？');
    loading.startLoading();
    const resp = await salesOrderExecutionApi.submit(state.execution!.id!);
    XEUtils.merge(state.execution, resp);
    notifier.messageSuccess('执行计划提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交执行计划失败:', error);
  } finally {
    loading.finishLoading();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该执行计划吗？');
    loading.startLoading();
    await salesOrderExecutionApi.delete(state.execution!.id!);
    notifier.messageSuccess('执行计划删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除执行计划失败:', error);
  } finally {
    loading.finishLoading();
  }
};

const isReady = computed(() => {
  return !!state.execution
})

const activeTab = ref(MaterialCategory.FABRIC.name)

const fabricCount = computed(() => state.execution?.fabrics?.length || 0)
const accessoryCount = computed(() => state.execution?.accessories?.length || 0)

loadExecution()
</script>

