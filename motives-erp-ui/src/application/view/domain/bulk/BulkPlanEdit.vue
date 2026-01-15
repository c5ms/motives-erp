<template>
  <app-page :is-loading="planDetail.isLoading" use-scroll>
    <div v-if="planDetail.isReady" class="space-y-1">
      <app-panel :icon="Odometer" :is-loading="planDetail.isLoading" title="计划信息">
        <template #title>
          <span v-if="planDetail.data!.no" class="ml-2">{{ planDetail.data!.no }}</span>
          <span v-if="planDetail.data!.name" class="ml-2">{{ planDetail.data!.name }}</span>
          <app-dict-render :dictionary="SysDictionary.BulkPlanStatus" :value="planDetail.data!.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="planDetail.isEditing" :icon="Document" :loading="planDetail.isWriting" type="success" @click="handleSavePlan()">保存</el-button>
            <el-button v-if="!planDetail.isEditing && BulkPlanService.canEdit(planDetail.data!)" :icon="Edit" :loading="planDetail.isWriting" type="primary" @click="planDetail.startEdit()">修改</el-button>
            <el-button v-if="planDetail.isEditing" :icon="CircleClose" :loading="planDetail.isWriting" type="primary" @click="planDetail.cancelEdit()">取消</el-button>
            <el-button v-if="BulkPlanService.canSubmit(planDetail.data!)" :icon="Check" :loading="planDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button v-if="BulkPlanService.canClose(planDetail.data!)" :icon="CircleCheck" :loading="planDetail.isWriting" type="warning" @click="handleClose()">完成</el-button>
            <el-button v-if="BulkPlanService.canReopen(planDetail.data!)" :icon="VideoPlay" :loading="planDetail.isWriting" type="primary" @click="handleReopen()">继续执行</el-button>
            <el-button v-if="BulkPlanService.canDelete(planDetail.data!)" :icon="Delete" :loading="planDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="planDetail.isReady">
          <el-form ref="planForm" :model="planDetail.data" class="pr-8" label-width="6em">
            <div class="grid grid-cols-4 gap-x-12">
              <el-form-item label="计划编号" prop="no">
                <span>{{ planDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'计划名称不能为空'}]" label="计划名称" prop="name">
                <el-input v-if="planDetail.isEditing" v-model.trim="planDetail.data.name" clearable maxlength="50"/>
                <span v-if="!planDetail.isEditing">{{ planDetail.data.name }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '客户必填'}]" label="客户" prop="customerId">
                {{ planDetail.data.customer!.name }}
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '订单款号必填'}]" label="款号" prop="styleNo">
                <span>{{ planDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-4" label="客户订单">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(no, index) in planDetail.data!.customerOrderNos" :key="index" plain>{{ no.customerOrderNo }}</app-tag>
                  <span v-if="!planDetail.data!.customerOrderNos || planDetail.data!.customerOrderNos.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item class="col-span-4" label="成衣尺码">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(size, index) in planDetail.data?.sizes" :key="index" plain>{{ size.size }}</app-tag>
                  <span v-if="planDetail.data?.sizes?.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item class="col-span-4" label="成衣颜色">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(color, index) in planDetail.data?.colors" :key="index" plain>{{ color.color }}</app-tag>
                  <span v-if="planDetail.data?.colors?.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item class="col-span-4" label="分料模式">
                <div class="flex gap-6">
                  <el-checkbox v-model="planDetail.data.configByOrder" :disabled="!planDetail.isEditing">分订单</el-checkbox>
                  <el-checkbox v-model="planDetail.data.configByColor" :disabled="!planDetail.isEditing">分颜色</el-checkbox>
                  <el-checkbox v-model="planDetail.data.configBySize" :disabled="!planDetail.isEditing">分尺码</el-checkbox>
                  <el-checkbox v-model="planDetail.data.isConsumptionSeparated" :disabled="!planDetail.isEditing">分用量</el-checkbox>
                </div>
              </el-form-item>
            </div>
            <el-form-item class="col-span-4" label="计划备注" prop="remark">
              <el-input v-if="planDetail.isEditing" v-model.trim="planDetail.data.remark" :rows="3" clearable maxlength="500" type="textarea"/>
              <span v-if="!planDetail.isEditing">{{ planDetail.data.remark || '-' }}</span>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>
      <bulk-plan-orders v-model:orders="state.orders" :plan="planDetail.data!" @orders-changed="loadPlan"/>

      <bulk-plan-materials :plan="planDetail.data!"
                           @saved="loadPlan()"
                           @submitted="loadMaterialPlans();loadPlan();"/>
      <bulk-plan-material-plans v-loading="materialPlansLoading.isLoading"
                                :material-plans="state.mrpPlans"
                                :plan="planDetail.data!"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {reactive, useTemplateRef} from "vue";
import {Check, CircleCheck, CircleClose, Delete, Document, Edit, Odometer, VideoPlay} from "@element-plus/icons-vue"
import AppPage from "@/framework/component/AppPage.vue";
import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import bulkPlanApi from "@/application/api/bulkPlanApi.ts";
import notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BulkPlanOrders from "@/application/view/domain/bulk/BulkPlanOrders.vue";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import BulkPlanMaterials from "@/application/view/domain/bulk/BulkPlanMaterials.vue";
import BulkPlanMaterialPlans from "@/application/view/domain/bulk/BulkPlanMaterialPlans.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import BulkPlanService from "@/application/service/BulkPlanService.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const planDetail = useDataDetail<BulkPlanDto>()
const planForm = useTemplateRef<FormInstance>('planForm')

const state = reactive({
  orders: [] as BulkOrderDto[],
  mrpPlans: [] as MaterialPlanDto[],
})

const materialPlansLoading = useLoading()

const loadMaterialPlans = async () => {
  if (!planDetail.data?.id) return
  try {
    materialPlansLoading.startLoading()
    state.mrpPlans = await bulkPlanApi.listMaterialPlan(planDetail.data.id)
  } catch (e) {
    console.error('加载物料需求失败:', e)
  } finally {
    materialPlansLoading.finishLoading()
  }
}

const loadPlan = async () => {
  try {
    planDetail.startLoading();
    const plan = await bulkPlanApi.getById(props.id);
    planDetail.load(plan)
    await loadMaterialPlans()
  } finally {
    planDetail.finishLoading();
  }
};

const handleSavePlan = async () => {
  try {
    await get(planForm)?.validate();
    planDetail.startWriting();
    const savedPlan = await bulkPlanApi.save(planDetail.data);
    planDetail.load(savedPlan);
    planDetail.endEdit()
    notifier.messageSuccess("计划信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存执行计划失败:', e);
      notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    planDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该计划吗？');
    planDetail.startWriting();
    const resp = await bulkPlanApi.submit(planDetail.data!.id!);
    planDetail.merge(resp);
    planDetail.endEdit()
    notifier.messageSuccess('计划提交成功');
    emits('submit');
    await loadPlan()
  } finally {
    planDetail.finishWriting();
  }
};

const handleClose = async () => {
  try {
    await notifier.messageConfirm('确认结束该计划吗？');
    planDetail.startWriting();
    const resp = await bulkPlanApi.close(planDetail.data!.id!);
    planDetail.merge(resp);
    planDetail.endEdit()
    notifier.messageSuccess('计划已结束');
    await loadPlan()
  } catch (error) {
    console.error('结束计划失败:', error);
  } finally {
    planDetail.finishWriting();
  }
};

const handleReopen = async () => {
  try {
    await notifier.messageConfirm('确认重新开启该计划吗？');
    planDetail.startWriting();
    const resp = await bulkPlanApi.reopen(planDetail.data!.id!);
    planDetail.merge(resp);
    planDetail.endEdit()
    notifier.messageSuccess('计划已重新开启');
    await loadPlan()
  } catch (error) {
    console.error('重新开启计划失败:', error);
  } finally {
    planDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该计划吗？');
    planDetail.startWriting();
    await bulkPlanApi.delete(planDetail.data!.id!);
    notifier.messageSuccess('计划删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除执行计划失败:', error);
  } finally {
    planDetail.finishWriting();
  }
};


loadPlan()
</script>
