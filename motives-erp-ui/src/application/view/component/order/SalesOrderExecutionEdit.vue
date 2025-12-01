<template>
  <app-page :is-loading="loading.isLoading" use-scroll>
    <div class="space-y-1" v-if="isReady">
      <app-panel title="执行计划信息" :icon="FileText" :is-loading="loading.isLoading">
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveExecution()" v-if="isEditing" :loading="loading.isLoading">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="startEditExecution()" v-if="!isEditing && executionUtils.canEdit(state.execution!)" :loading="loading.isLoading">编辑</el-button>
            <el-button type="primary" :icon="Back" @click="cancelEditExecution()" v-if="isEditing" :loading="loading.isLoading">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" :disabled="!executionUtils.canSubmit(state.execution!)" :loading="loading.isLoading">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" :disabled="!executionUtils.canDelete(state.execution!)" :loading="loading.isLoading">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="isReady">
          <el-form ref="executionForm" :model="formData" label-width="10em" class="px-4">
            <div class="grid grid-cols-4 gap-4">
              <el-form-item label="执行状态">
                <app-dict-render :dictionary="SysDictionary.SalesOrderExecutionStatus" :value="state.execution!.status"/>
              </el-form-item>
              <el-form-item label="客户名称" prop="customerId" :rules="[{required: true, message: '客户名称必填'}]">
                <customer-select v-model="formData.customerId" :disabled="!isEditing"/>
              </el-form-item>
              <el-form-item label="订单款号" prop="styleNo" :rules="[{required: true, message: '订单款号必填'}]">
                <el-input v-model.trim="formData.styleNo" maxlength="50" clearable :disabled="!isEditing"/>
              </el-form-item>
              <el-form-item label="计划名称" prop="name">
                <el-input v-model.trim="formData.name" maxlength="50" clearable :disabled="!isEditing"/>
              </el-form-item>
              <el-form-item label="成衣尺码">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(size, index) in state.execution!.sizes" :key="index" size="small">{{ size }}</app-tag>
                  <span v-if="!state.execution!.sizes || state.execution!.sizes.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item label="成衣颜色">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(color, index) in state.execution!.colors" :key="index" size="small">{{ color }}</app-tag>
                  <span v-if="!state.execution!.colors || state.execution!.colors.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item label="计划备注" prop="remark" class="col-span-4">
                <el-input v-model.trim="formData.remark" type="textarea" :rows="3" maxlength="500" clearable :disabled="!isEditing"/>
              </el-form-item>
            </div>
          </el-form>
        </div>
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
import {computed, reactive, ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SalesOrderExecutionOrders from "@/application/view/component/order/SalesOrderExecutionOrders.vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import XEUtils from "xe-utils/ctor";
import SalesOrderExecutionMaterials from "@/application/view/component/order/SalesOrderExecutionMaterials.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import AppTag from "@/framework/component/AppTag.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])
const loading = useLoading(false)

const executionUtils = {
  canEdit: (execution: SalesOrderExecutionDto) => {
    return execution.status === 'DRAFT';
  },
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

const isEditing = ref(false)
const executionData = reactive<Partial<SalesOrderExecutionDto>>({})
const originalExecutionData = reactive<Partial<SalesOrderExecutionDto>>({})
const executionForm = useTemplateRef<FormInstance>('executionForm')

const formData = reactive<Partial<SalesOrderExecutionDto>>({})

const loadExecution = async () => {
  try {
    loading.startLoading();
    state.execution = await salesOrderExecutionApi.getById(props.id);
    updateFormData();
    cancelEditExecution();
  } catch (error) {
    console.error('加载执行计划失败:', error);
    notifier.messageError('加载执行计划失败');
  } finally {
    loading.finishLoading();
  }
};

const updateFormData = () => {
  if (state.execution) {
    Object.assign(formData, {
      customerId: state.execution.customerId,
      styleNo: state.execution.styleNo,
      name: state.execution.name,
      remark: state.execution.remark
    })
  }
}

const startEditExecution = () => {
  if (!state.execution) return;
  Object.assign(originalExecutionData, formData);
  Object.assign(executionData, formData);
  Object.assign(formData, executionData);
  isEditing.value = true;
}

const cancelEditExecution = () => {
  isEditing.value = false;
  updateFormData();
  Object.keys(executionData).forEach(key => {
    delete executionData[key as keyof SalesOrderExecutionDto];
  });
  Object.keys(originalExecutionData).forEach(key => {
    delete originalExecutionData[key as keyof SalesOrderExecutionDto];
  });
}

const handleSaveExecution = async () => {
  if (!state.execution) return;
  
  try {
    await get(executionForm)?.validate();
    loading.startLoading();
    
    const savedExecution = await salesOrderExecutionApi.save({
      id: state.execution.id,
      ...formData
    });
    
    XEUtils.merge(state.execution, savedExecution);
    updateFormData();
    notifier.messageSuccess("执行计划信息已保存");
    cancelEditExecution();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存执行计划失败:', e);
      notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    loading.finishLoading();
  }
}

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

