<template>
  <app-page :is-loading="executionDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="executionDetail.isReady">
      <app-panel title="执行计划信息" :icon="Plan" :is-loading="executionDetail.isLoading">
        <template #title>
          <span v-if="executionDetail.data!.no" class="ml-2">{{ executionDetail.data!.no }}</span>
          <span v-if="executionDetail.data!.name" class="ml-2">{{ executionDetail.data!.name }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.SalesOrderExecutionStatus" :value="executionDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveExecution()" v-if="executionDetail.isEditing" :loading="executionDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="executionDetail.startEdit()" v-if="!executionDetail.isEditing && salesOrderExecutionUtils.canEdit(executionDetail.data!)" :loading="executionDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="executionDetail.cancelEdit()" v-if="executionDetail.isEditing" :loading="executionDetail.isWriting">取消</el-button>
          </el-button-group>
          &nbsp;
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="salesOrderExecutionUtils.canSubmit(executionDetail.data!)" :loading="executionDetail.isWriting">提交</el-button>
            <el-button type="warning" :icon="Close" @click="handleClose()" v-if="salesOrderExecutionUtils.canClose(executionDetail.data!)" :loading="executionDetail.isWriting">结束</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="salesOrderExecutionUtils.canDelete(executionDetail.data!)" :loading="executionDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="executionDetail.isReady">
          <el-form ref="executionForm" :model="executionDetail.data" label-width="6em" class="pr-8">
            <div class="grid grid-cols-4 ">
              <el-form-item label="计划编号" prop="no">
                <span>{{ executionDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="计划名称" prop="name" :rules="[{required:true,message:'计划名称不能为空'}]">
                <el-input v-model.trim="executionDetail.data.name" maxlength="50" clearable v-if="executionDetail.isEditing"/>
                <span v-if="!executionDetail.isEditing">{{ executionDetail.data.name }}</span>
              </el-form-item>
              <el-form-item label="客户" prop="customerId" :rules="[{required: true, message: '客户必填'}]">
                {{ executionDetail.data.customer!.name }}
              </el-form-item>
              <el-form-item label="款号" prop="styleNo" :rules="[{required: true, message: '订单款号必填'}]">
                <span>{{ executionDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <div class="col-span-4 grid grid-cols-4">
                <el-form-item label="成衣尺码">
                  <div class="flex flex-wrap gap-1">
                    <app-tag v-for="(size, index) in executionDetail.data!.sizes" :key="index" plain>{{ size }}</app-tag>
                    <span v-if="!executionDetail.data!.sizes || executionDetail.data!.sizes.length === 0" class="text-gray-400">-</span>
                  </div>
                </el-form-item>
                <el-form-item label="成衣颜色">
                  <div class="flex flex-wrap gap-1">
                    <app-tag v-for="(color, index) in executionDetail.data!.colors" :key="index" plain>{{ color }}</app-tag>
                    <span v-if="!executionDetail.data!.colors || executionDetail.data!.colors.length === 0" class="text-gray-400">-</span>
                  </div>
                </el-form-item>
                <el-form-item label="客户订单">
                  <div class="flex flex-wrap gap-1">
                    <app-tag v-for="(no, index) in executionDetail.data!.customerOrderNos" :key="index" plain>{{ no }}</app-tag>
                    <span v-if="!executionDetail.data!.customerOrderNos || executionDetail.data!.customerOrderNos.length === 0" class="text-gray-400">-</span>
                  </div>
                </el-form-item>
              </div>
              <el-form-item label="计划备注" prop="remark" class="col-span-4">
                <el-input v-model.trim="executionDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable v-if="executionDetail.isEditing"/>
                <span v-if="!executionDetail.isEditing">{{ executionDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <sales-order-execution-orders :execution="executionDetail.data!" v-model:orders="state.orders" @orders-changed="loadExecution"/>
      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane :name="MaterialCategory.FABRIC.name">
          <template #label>
            <span>面料清单</span>
            <el-badge :value="fabricCount" class="ml-2" type="success" :hidden="fabricCount === 0"/>
          </template>
          <sales-order-execution-materials :execution="executionDetail.data!"
                                           :category="MaterialCategory.FABRIC.name"
                                           @saved="loadExecution()"/>
        </el-tab-pane>
        <el-tab-pane :name="MaterialCategory.ACCESSORY.name">
          <template #label>
            <span>辅料清单</span>
            <el-badge :value="accessoryCount" class="ml-2" type="success" :hidden="accessoryCount === 0"/>
          </template>
          <sales-order-execution-materials :execution="executionDetail.data!"
                                           :category="MaterialCategory.ACCESSORY.name"
                                           @saved="loadExecution()"/>
        </el-tab-pane>
      </el-tabs>

      <sales-order-execution-material-requirements :requirements="state.materialRequirements"
                                                   :execution="executionDetail.data!"
                                                   @calculated="loadMaterialRequirements"
                                                   v-loading="materialRequirementsLoading.isLoading"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, reactive, ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {SalesOrderExecutionDto} from "@/application/model/dto/SalesOrderExecutionDto.ts";
import salesOrderExecutionApi from "@/application/api/salesOrderExecutionApi.ts";
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Close, Delete, Edit, Plan} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SalesOrderExecutionOrders from "@/application/view/component/order-execution/SalesOrderExecutionOrders.vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto.ts";
import SalesOrderExecutionMaterials from "@/application/view/component/order-execution/SalesOrderExecutionMaterials.vue";
import SalesOrderExecutionMaterialRequirements from "@/application/view/component/order-execution/SalesOrderExecutionMaterialRequirements.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import AppTag from "@/framework/component/AppTag.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import salesOrderExecutionUtils from "@/application/service/SalesOrderExecutionService.ts";
import materialRequirementApi from "@/application/api/materialRequirementApi.ts";
import type {MaterialRequirementDto} from "@/application/model/dto/MaterialRequirementDto.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const executionDetail = useDataDetail<SalesOrderExecutionDto>()
const executionForm = useTemplateRef<FormInstance>('executionForm')

const state = reactive({
  orders: [] as SalesOrderDto[],
  materialRequirements: [] as MaterialRequirementDto[],
})

const materialRequirementsLoading = useLoading()

const loadMaterialRequirements = async () => {
  if (!executionDetail.data?.id) return
  try {
    materialRequirementsLoading.startLoading()
    state.materialRequirements = await materialRequirementApi.listByExecution(executionDetail.data.id)
  } catch (e) {
    console.error('加载物料需求失败:', e)
  } finally {
    materialRequirementsLoading.finishLoading()
  }
}

const loadExecution = async () => {
  try {
    executionDetail.startLoading();
    const execution = await salesOrderExecutionApi.getById(props.id);
    executionDetail.load(execution)
    await loadMaterialRequirements()
  } catch (error) {
    console.error('加载执行计划失败:', error);
    notifier.messageError('加载执行计划失败');
  } finally {
    executionDetail.finishLoading();
  }
};

const handleSaveExecution = async () => {
  try {
    await get(executionForm)?.validate();
    executionDetail.startWriting();
    const savedExecution = await salesOrderExecutionApi.save(executionDetail.data);
    executionDetail.merge(savedExecution);
    executionDetail.endEdit()
    notifier.messageSuccess("执行计划信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存执行计划失败:', e);
      notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    executionDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该执行计划吗？');
    executionDetail.startWriting();
    const resp = await salesOrderExecutionApi.submit(executionDetail.data!.id!);
    executionDetail.merge(resp);
    executionDetail.endEdit()
    notifier.messageSuccess('执行计划提交成功');
    emits('submit');
    await loadExecution()
  } finally {
    executionDetail.finishWriting();
  }
};

const handleClose = async () => {
  try {
    await notifier.messageConfirm('确认结束该执行计划吗？');
    executionDetail.startWriting();
    const resp = await salesOrderExecutionApi.close(executionDetail.data!.id!);
    executionDetail.merge(resp);
    executionDetail.endEdit()
    notifier.messageSuccess('执行计划已结束');
    await loadExecution()
  } catch (error) {
    console.error('结束执行计划失败:', error);
  } finally {
    executionDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该执行计划吗？');
    executionDetail.startWriting();
    await salesOrderExecutionApi.delete(executionDetail.data!.id!);
    notifier.messageSuccess('执行计划删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除执行计划失败:', error);
  } finally {
    executionDetail.finishWriting();
  }
};

const activeTab = ref(MaterialCategory.FABRIC.name)

const fabricCount = computed(() => executionDetail.data?.fabrics?.length || 0)
const accessoryCount = computed(() => executionDetail.data?.accessories?.length || 0)

loadExecution()
</script>

