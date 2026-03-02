<template>
  <app-page :is-loading="detail.isLoading" use-scroll>
    <template #buttons>
      <el-button-group>
        <el-button v-if="InventoryCollateOrderService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button v-if="InventoryCollateOrderService.shouldShowCompleted(detail.data!)" :icon="CheckOne" :loading="detail.isWriting" type="success" @click="handleCompleted()">完成</el-button>
        <el-button v-if="InventoryCollateOrderService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <div v-if="detail.isReady" class="space-y-1">
      <app-panel :icon="List" :is-loading="detail.isLoading" title="盘点单信息">
        <template #title>
          <span v-if="detail.data!.no" class="ml-2">{{ detail.data!.no }}</span>
          <app-dict-render :dictionary="SysDictionary.InventoryCollateOrderStatus" :value="detail.data!.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Save" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
          <el-button v-if="!detail.isEditing && InventoryCollateOrderService.canEdit(detail.data!)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">修改</el-button>
          <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="detail.cancelEdit()">取消</el-button>
        </template>
        <div v-if="detail.isReady">
          <el-form ref="formRef" :model="detail.data" class="pr-8" label-width="6em">
            <div class="grid grid-cols-5 gap-x-12">
              <el-form-item label="盘点单号" prop="no">
                <span>{{ detail.data!.no }}</span>
              </el-form-item>
              <el-form-item label="计划开始" prop="planStartDate">
                <span v-if="!detail.isEditing">{{ detail.data!.planStartDate || '-' }}</span>
                <el-date-picker v-else v-model="detail.data!.planStartDate" type="date" value-format="YYYY-MM-DD" placeholder="计划开始" style="width:100%"/>
              </el-form-item>
              <el-form-item label="计划结束" prop="planEndDate">
                <span v-if="!detail.isEditing">{{ detail.data!.planEndDate || '-' }}</span>
                <el-date-picker v-else v-model="detail.data!.planEndDate" type="date" value-format="YYYY-MM-DD" placeholder="计划结束" style="width:100%"/>
              </el-form-item>
              <el-form-item label="创建时间" prop="createAt">
                <span>{{ detail.data!.createAt ? utils.formatter.date(detail.data!.createAt, SystemFormats.datetime) : '-' }}</span>
              </el-form-item>
              <el-form-item label="修改时间" prop="updateAt">
                <span>{{ detail.data!.updateAt ? utils.formatter.date(detail.data!.updateAt, SystemFormats.datetime) : '-' }}</span>
              </el-form-item>
            </div>
            <div v-if="detail.data!.actualEndDate" class="grid grid-cols-4 gap-x-12">
              <el-form-item label="实际完成" prop="actualEndDate">
                <span>{{ detail.data!.actualEndDate }}</span>
              </el-form-item>
            </div>
            <el-form-item label="备注" prop="remark" style="max-width: 800px;">
              <el-input v-if="detail.isEditing" v-model.trim="detail.data!.remark" :rows="3" clearable maxlength="500" type="textarea" style="width: 100%"/>
              <span v-else>{{ detail.data!.remark || '-' }}</span>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>

      <inventory-collate-order-items v-if="detail.data" :order="detail.data" @saved="loadDetail()"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import {Back, Check, CheckOne, Delete, Edit, List, Save} from "@icon-park/vue-next";
import AppPage from "@/framework/layout/AppPage.vue";
import type InventoryCollateOrderDto from "@/application/model/dto/InventoryCollateOrderDto";
import inventoryCollateOrderApi from "@/application/api/inventoryCollateOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import InventoryCollateOrderService from "@/application/service/InventoryCollateOrderService.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import InventoryCollateOrderItems from "@/application/view/domain/inventory/InventoryCollateOrderItems.vue";

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits(['deleted']);

const detail = useDataDetail<InventoryCollateOrderDto>();
const formRef = useTemplateRef<FormInstance>('formRef');

const loadDetail = async () => {
  try {
    detail.startLoading();
    const data = await inventoryCollateOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  try {
    await get(formRef)?.validate();
    detail.startWriting();
    const dataToSave = {
      ...detail.data,
      planStartDate: detail.data!.planStartDate,
      planEndDate: detail.data!.planEndDate,
      remark: detail.data!.remark
    };
    const saved = await inventoryCollateOrderApi.save(dataToSave);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess("保存成功");
    await loadDetail();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该盘点单吗？提交后进入盘点中，可维护盘点数量。');
    detail.startWriting();
    const resp = await inventoryCollateOrderApi.submit(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('盘点单提交成功');
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该盘点单吗？');
    detail.startWriting();
    await inventoryCollateOrderApi.delete(detail.data!.id!);
    Notifier.messageSuccess('盘点单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除盘点单失败:', error);
  } finally {
    detail.finishWriting();
  }
};

const handleCompleted = async () => {
  try {
    await Notifier.messageConfirm('确认完成盘点单吗？完成后将按盘点数量调整库存。');
    detail.startWriting();
    const resp = await inventoryCollateOrderApi.completed(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('盘点单完成成功');
    await loadDetail();
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成盘点单失败:', error);
    }
  } finally {
    detail.finishWriting();
  }
};

loadDetail();
</script>
