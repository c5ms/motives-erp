<template>
  <app-page :is-loading="planDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="planDetail.isReady">
      <app-panel title="计划信息" :icon="Plan" :is-loading="planDetail.isLoading">
        <template #title>
          <span v-if="planDetail.data!.no" class="ml-2">{{ planDetail.data!.no }}</span>
          <span v-if="planDetail.data!.name" class="ml-2">{{ planDetail.data!.name }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.BulkPlanStatus" :value="planDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSavePlan()" v-if="planDetail.isEditing" :loading="planDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="planDetail.startEdit()" v-if="!planDetail.isEditing && BulkPlanService.canEdit(planDetail.data!)" :loading="planDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="planDetail.cancelEdit()" v-if="planDetail.isEditing" :loading="planDetail.isWriting">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="BulkPlanService.canSubmit(planDetail.data!)" :loading="planDetail.isWriting">提交</el-button>
            <el-button type="warning" :icon="CheckOne" @click="handleClose()" v-if="BulkPlanService.canClose(planDetail.data!)" :loading="planDetail.isWriting">完成</el-button>
            <el-button type="primary" :icon="Play" @click="handleReopen()" v-if="BulkPlanService.canReopen(planDetail.data!)" :loading="planDetail.isWriting">继续执行</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="BulkPlanService.canDelete(planDetail.data!)" :loading="planDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="planDetail.isReady">
          <el-form ref="planForm" :model="planDetail.data" label-width="6em" class="pr-8">
            <div class="grid grid-cols-4 gap-x-12">
              <el-form-item label="计划编号" prop="no">
                <span>{{ planDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="计划名称" prop="name" :rules="[{required:true,message:'计划名称不能为空'}]">
                <el-input v-model.trim="planDetail.data.name" maxlength="50" clearable v-if="planDetail.isEditing"/>
                <span v-if="!planDetail.isEditing">{{ planDetail.data.name }}</span>
              </el-form-item>
              <el-form-item label="客户" prop="customerId" :rules="[{required: true, message: '客户必填'}]">
                {{ planDetail.data.customer!.name }}
              </el-form-item>
              <el-form-item label="款号" prop="styleNo" :rules="[{required: true, message: '订单款号必填'}]">
                <span>{{ planDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户订单" class="col-span-4">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(no, index) in planDetail.data!.customerOrderNos" :key="index" plain>{{ no }}</app-tag>
                  <span v-if="!planDetail.data!.customerOrderNos || planDetail.data!.customerOrderNos.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item label="成衣尺码" class="col-span-4">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(size, index) in planDetail.data!.sizes" :key="index" plain>{{ size }}</app-tag>
                  <span v-if="!planDetail.data!.sizes || planDetail.data!.sizes.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item label="成衣颜色" class="col-span-4">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(color, index) in planDetail.data!.colors" :key="index" plain>{{ color }}</app-tag>
                  <span v-if="!planDetail.data!.colors || planDetail.data!.colors.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>

            </div>
            <el-form-item label="计划备注" prop="remark" class="col-span-4">
              <el-input v-model.trim="planDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable v-if="planDetail.isEditing"/>
              <span v-if="!planDetail.isEditing">{{ planDetail.data.remark || '-' }}</span>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>
      <bulk-plan-orders :plan="planDetail.data!" v-model:orders="state.orders" @orders-changed="loadPlan"/>
      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane :name="MaterialCategory.FABRIC.name">
          <template #label>
            <span>面料清单</span>
            <el-badge :value="fabricCount" class="ml-2" type="success" :hidden="fabricCount === 0"/>
          </template>
          <bulk-plan-materials :plan="planDetail.data!"
                                :category="MaterialCategory.FABRIC.name"
                                @saved="loadPlan()"/>
        </el-tab-pane>
        <el-tab-pane :name="MaterialCategory.ACCESSORY.name">
          <template #label>
            <span>辅料清单</span>
            <el-badge :value="accessoryCount" class="ml-2" type="success" :hidden="accessoryCount === 0"/>
          </template>
          <bulk-plan-materials :plan="planDetail.data!"
                                :category="MaterialCategory.ACCESSORY.name"
                                @saved="loadPlan()"/>
        </el-tab-pane>
      </el-tabs>

      <bulk-plan-material-plans :mrp-plans="state.mrpPlans"
                                       :plan="planDetail.data!"
                                       @submitted="loadMaterialPlans();loadPlan();"
                                       v-loading="materialPlansLoading.isLoading"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, reactive, ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import bulkPlanApi from "@/application/api/bulkPlanApi.ts";
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, CheckOne, Delete, Edit, Plan, Play} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BulkPlanOrders from "@/application/view/component/bulk/BulkPlanOrders.vue";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import BulkPlanMaterials from "@/application/view/component/bulk/BulkPlanMaterials.vue";
import BulkPlanMaterialPlans from "@/application/view/component/bulk/BulkPlanMaterialPlans.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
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
  } catch (error) {
    console.error('加载计划失败:', error);
    notifier.messageError('加载计划失败');
  } finally {
    planDetail.finishLoading();
  }
};

const handleSavePlan = async () => {
  try {
    await get(planForm)?.validate();
    planDetail.startWriting();
    const savedPlan = await bulkPlanApi.save(planDetail.data);
    planDetail.merge(savedPlan);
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

const activeTab = ref(MaterialCategory.FABRIC.name)
const fabricCount = computed(() => planDetail.data?.fabrics?.length || 0)
const accessoryCount = computed(() => planDetail.data?.accessories?.length || 0)

loadPlan()
</script>
