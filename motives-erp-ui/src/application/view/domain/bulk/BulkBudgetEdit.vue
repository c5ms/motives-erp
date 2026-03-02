<template>
  <app-page :is-loading="budgetDetail.isLoading" :is-ready="budgetDetail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="BulkBudgetService.canSubmit(budgetDetail.data!)" :icon="Upload" :loading="budgetDetail.isWriting" type="primary" @click="handleSubmit()">提交</el-button>
        <el-button v-if="BulkBudgetService.canRevoke(budgetDetail.data!)" :icon="Download" :loading="budgetDetail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button v-if="BulkBudgetService.canDelete(budgetDetail.data!)" :icon="Delete" :loading="budgetDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel :icon="Odometer" :is-loading="budgetDetail.isLoading" title="预算信息">
        <template #title>
          <span v-if="budgetDetail.data!.no" class="ml-2">{{ budgetDetail.data!.no }}</span>
          <app-dict-render :dictionary="SysDictionary.BulkBudgetStatus" :value="budgetDetail.data!.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button v-if="budgetDetail.isEditing" :icon="Document" :loading="budgetDetail.isWriting" type="success" @click="handleSaveBudget()">保存</el-button>
          <el-button v-if="!budgetDetail.isEditing && BulkBudgetService.canEdit(budgetDetail.data!)" :icon="Edit" :loading="budgetDetail.isWriting" type="primary" @click="budgetDetail.startEdit()">修改</el-button>
          <el-button v-if="budgetDetail.isEditing" :icon="CircleClose" :loading="budgetDetail.isWriting" type="primary" @click="budgetDetail.cancelEdit()">取消</el-button>
        </template>
        <div v-if="budgetDetail.isReady">
          <el-form ref="budgetForm" :model="budgetDetail.data" class="pr-8" label-width="6em">
            <div class="grid grid-cols-4 gap-x-12">
              <el-form-item label="预算编号" prop="no">
                <span>{{ budgetDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '客户必填'}]" label="客户" prop="customerId">
                <span>{{ budgetDetail.data.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '款式必填'}]" label="订单款式" prop="styleId">
                <style-select-v2 v-if="budgetDetail.isEditing" v-model="budgetDetail.data.styleId" :disabled="!!budgetDetail.data.id"/>
                <span v-if="!budgetDetail.isEditing">{{ budgetDetail.data.style?.styleName || '-' }}</span>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.BulkBudgetStatus" :value="budgetDetail.data.status"/>
              </el-form-item>
              <el-form-item label="面料费" prop="fabricFee">
                <span>{{ budgetDetail.data.fabricFee != null ? budgetDetail.data.fabricFee.toFixed(2) : '-' }}</span>
              </el-form-item>
              <el-form-item label="辅料费" prop="accessoryFee">
                <span>{{ budgetDetail.data.accessoryFee != null ? budgetDetail.data.accessoryFee.toFixed(2) : '-' }}</span>
              </el-form-item>
              <el-form-item label="美元汇率" prop="exchangeRate">
                <el-input v-if="budgetDetail.isEditing"
                          v-model="budgetDetail.data.exchangeRate"
                          :precision="8"
                          class="w-full"
                          type="number"/>
                <span v-if="!budgetDetail.isEditing">{{ budgetDetail.data.exchangeRate != null ? budgetDetail.data.exchangeRate.toFixed(2) : '-' }}</span>
              </el-form-item>
              <el-form-item label="税率" prop="taxRate">
                <el-input v-if="budgetDetail.isEditing"
                          v-model="budgetDetail.data.taxRate"
                          :precision="8"
                          class="w-full"
                          type="number"/>
                <span v-if="!budgetDetail.isEditing">{{ budgetDetail.data.taxRate != null ? budgetDetail.data.taxRate.toFixed(2) : '-' }}</span>
              </el-form-item>
            </div>
            <el-form-item class="col-span-4" label="备注" prop="remark">
              <el-input v-if="budgetDetail.isEditing" v-model.trim="budgetDetail.data.remark" :rows="3" clearable maxlength="500" type="textarea"/>
              <span v-if="!budgetDetail.isEditing">{{ budgetDetail.data.remark || '-' }}</span>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>
      <bulk-budget-orders ref="budgetOrders" :budget="budgetDetail.data!" @items-changed="loadBudget"/>
      <bulk-budget-materials :key="budgetDetail.data?.version" :budget="budgetDetail.data!" @materials-changed="loadBudget"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {useTemplateRef, watch} from "vue";
import {Check, CircleClose, Delete, Document, Edit, Odometer, VideoPlay} from "@element-plus/icons-vue"
import AppPage from "@/framework/layout/AppPage.vue";
import type {BulkBudgetDto} from "@/application/model/dto/BulkBudgetDto"
import bulkBudgetApi from "@/application/api/bulkBudgetApi.ts";
import notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import BulkBudgetService from "@/application/service/BulkBudgetService.ts";
import BulkBudgetOrders from "@/application/view/domain/bulk/BulkBudgetOrders.vue";
import BulkBudgetMaterials from "@/application/view/domain/bulk/BulkBudgetMaterials.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import {Download, Upload} from "@icon-park/vue-next";
import {Cancel} from "axios";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const budgetDetail = useDataDetail<BulkBudgetDto>()
const budgetForm = useTemplateRef<FormInstance>('budgetForm')
const budgetOrdersRef = useTemplateRef<InstanceType<typeof BulkBudgetOrders>>('budgetOrders')

const loadBudget = async () => {
  try {
    budgetDetail.startLoading();
    const budget = await bulkBudgetApi.getById(props.id);
    budgetDetail.load(budget)
  } finally {
    budgetDetail.finishLoading();
  }
};

const handleSaveBudget = async () => {
  try {
    await get(budgetForm)?.validate();
    budgetDetail.startWriting();
    const savedBudget = await bulkBudgetApi.save(budgetDetail.data);
    budgetDetail.load(savedBudget);
    budgetDetail.endEdit()
    notifier.messageSuccess("预算信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存预算失败:', e);
      notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    budgetDetail.finishWriting();
  }
}

watch(() => budgetDetail.data?.version, (newVersion, oldVersion) => {
  if (newVersion && oldVersion && newVersion !== oldVersion) {
    get(budgetOrdersRef)?.loadItems();
  }
})

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该预算吗？');
    budgetDetail.startWriting();
    const resp = await bulkBudgetApi.submit(budgetDetail.data!.id!);
    budgetDetail.merge(resp);
    budgetDetail.endEdit()
    notifier.messageSuccess('预算提交成功');
    emits('submit');
    await loadBudget()
  } finally {
    budgetDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该预算吗？');
    budgetDetail.startWriting();
    const resp = await bulkBudgetApi.revoke(budgetDetail.data!.id!);
    budgetDetail.merge(resp);
    budgetDetail.endEdit()
    notifier.messageSuccess('预算撤销成功');
    await loadBudget()
  } finally {
    budgetDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该预算吗？');
    budgetDetail.startWriting();
    await bulkBudgetApi.delete(budgetDetail.data!.id!);
    notifier.messageSuccess('预算删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除预算失败:', error);
  } finally {
    budgetDetail.finishWriting();
  }
};


loadBudget()
</script>
