<template>
  <app-page :is-loading="planDetail.isLoading" use-scroll>
    <div v-if="planDetail.isReady" class="space-y-1">
      <app-panel :icon="Odometer" :is-loading="planDetail.isLoading" title="计划信息">
        <template #title>
          <span v-if="planDetail.data!.no" class="ml-2">{{ planDetail.data!.no }}</span>
          <span v-if="planDetail.data!.name" class="ml-2">{{ planDetail.data!.name }}</span>
          <app-dict-render :dictionary="SysDictionary.BulkBomStatus" :value="planDetail.data!.status" class="ml-2"/>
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
              <el-form-item class="col-span-2" label="成衣尺码">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(size, index) in planDetail.data?.sizes" :key="index" plain>{{ size.size }}</app-tag>
                  <span v-if="planDetail.data?.sizes?.length === 0" class="text-gray-400">-</span>
                </div>
              </el-form-item>
              <el-form-item class="col-span-2" label="成衣颜色">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(color, index) in planDetail.data?.colors" :key="index" plain>{{ color.color }}</app-tag>
                  <span v-if="planDetail.data?.colors?.length === 0" class="text-gray-400">-</span>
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

      <bulk-bom-orders v-model:orders="state.orders" :plan="planDetail.data!" @orders-changed="loadPlan"/>

      <div class="space-y-1">
        <template v-for="(bom, index) in planDetail.data!.groups" :key="bom.id || index">
          <bulk-bom :bom="bom" :plan="planDetail.data!" @deleted="loadPlan()" @created="loadPlan()"/>
        </template>
      </div>

      <app-panel :icon="List">
        <template #title>
          <div class="flex items-center w-full justify-between space-x-2">
            <span>物料需求</span>
          </div>
        </template>
        <el-table :data="state.mrpPlans" border empty-text="暂无物料计划" row-key="id" show-overflow-tooltip>
          <el-table-column v-slot="{row}" type="expand" width="50">
            <div class="p-4 pl-12 bg-sky-100">
              <el-table :data="row.items || []" border empty-text="该计划为空">
                <el-table-column v-slot="{row: item}" label="订单项" width="300">
                  <div v-if="item.bulkOrderItem" class="space-x-1 flex flex-wrap">
                    <span class="text-blue-600">{{ item.bulkOrderItem.color || '-' }}</span>
                    <span>/</span>
                    <span class="text-green-600">{{ item.bulkOrderItem.size || '-' }}</span>
                    <span class="text-gray-400">×</span>
                    <span class="font-semibold">{{ item.bulkOrderItem.totalQuantity || 0 }}</span>
                    <app-dict-render v-if="row.bulkOrder?.unit" :dictionary="bizDictionary.GarmentUnit" :value="row.bulkOrder.unit" class="ml-1" plain/>
                  </div>
                </el-table-column>
                <el-table-column :formatter="appGridFormatter.number(2)" label="订单数量" prop="bulkOrderItem.totalQuantity" width="100"/>
                <el-table-column :formatter="appGridFormatter.number(2)" label="订料单耗" prop="materialConsumption" width="60"/>
                <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="demandQty" width="100"/>
              </el-table>
            </div>
          </el-table-column>
          <el-table-column label="#" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="订单编号" width="120">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户订单号" prop="bulkOrder.customerOrderNo" width="120">
            <span>{{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.number(2)" label="订单数量" prop="bulkOrder.totalQuantity" width="90"/>
          <el-table-column v-slot="{row}" label="物料" min-width="200">
            <div class="flex items-center space-x-2">
              <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.material?.category" plain/>
              <span class="font-semibold">{{ row.material?.name }}</span>
              <span v-if="row.material?.color" class="text-xs text-gray-500">颜色: {{ row.material.color }}</span>
              <span v-if="row.material?.specification" class="text-xs text-gray-500">规格: {{ row.material.specification }}</span>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" :formatter="appGridFormatter.number(2)" align="right" label="采购进度" prop="acquiredQty" width="160">
            <progress-line :total="row.demandQty" :value="(row.transferQty||0)+(row.purchaseQty||0)" warning-if-overflow/>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="未采数量" prop="pendingQty" width="90"/>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="转换比率" prop="material.conversionRate" width="90"/>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)" align="center" label="采购单位" prop="material.purchaseUnit" width="80"/>
          <el-table-column v-slot="{row}" align="center" label="采购完成" width="100">
            <app-tag v-if="row.isCompleted" type="success">已完成</app-tag>
            <app-tag v-if="!row.isCompleted" type="primary">未完成</app-tag>
          </el-table-column>
        </el-table>
      </app-panel>

    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {reactive, ref, useTemplateRef} from "vue";
import {Check, CircleCheck, CircleClose, Delete, Document, Edit, List, Odometer, Plus, VideoPlay} from "@element-plus/icons-vue"
import AppPage from "@/framework/component/AppPage.vue";
import type BulkBomDto from "@/application/model/dto/BulkBomDto.ts";
import bulkBomApi from "@/application/api/bulkBomApi.ts";
import notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BulkBomOrders from "@/application/view/domain/bulk/BulkBomOrders.vue";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import BulkBom from "@/application/view/domain/bulk/BulkBom.vue";
import BulkBomMrpPreview from "@/application/view/domain/bulk/BulkBomMrpPreview.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import BulkPlanService from "@/application/service/BulkBomService.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const planDetail = useDataDetail<BulkBomDto>()
const planForm = useTemplateRef<FormInstance>('planForm')

const state = reactive({
  orders: [] as BulkOrderDto[],
  mrpPlans: [] as MaterialPlanDto[],
})

const materialPlansLoading = useLoading()
const bomLoading = useLoading()

const handleCreateBom = async () => {
  try {
    bomLoading.startLoading()
    await bulkBomApi.createBom(planDetail.data!.id!)
    notifier.messageSuccess('BOM创建成功')
    await loadPlan()
  } catch (e) {
    notifier.messageError('创建BOM失败: ' + (e as Error).message)
  } finally {
    bomLoading.finishLoading()
  }
}

const loadMaterialPlans = async () => {
  if (!planDetail.data?.id) return
  try {
    materialPlansLoading.startLoading()
    state.mrpPlans = await bulkBomApi.listMaterialPlan(planDetail.data.id)
  } catch (e) {
    console.error('加载物料需求失败:', e)
  } finally {
    materialPlansLoading.finishLoading()
  }
}

const loadPlan = async () => {
  try {
    planDetail.startLoading();
    const plan = await bulkBomApi.getById(props.id);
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
    const savedPlan = await bulkBomApi.save(planDetail.data);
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
    const resp = await bulkBomApi.submit(planDetail.data!.id!);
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
    const resp = await bulkBomApi.close(planDetail.data!.id!);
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
    const resp = await bulkBomApi.reopen(planDetail.data!.id!);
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
    await bulkBomApi.delete(planDetail.data!.id!);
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
