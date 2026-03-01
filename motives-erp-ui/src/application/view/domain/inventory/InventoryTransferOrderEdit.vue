<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <div class="space-y-1">
      <app-panel :icon="Truck" :is-loading="detail.isLoading" title="调拨单信息">
        <template #title>
          <span v-if="detail.data!.no" class="ml-2">{{ detail.data!.no }}</span>
          <app-dict-render :dictionary="SysDictionary.InventoryTransferOrderStatus" :value="detail.data!.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="detail.isEditing" :icon="Save" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
            <el-button v-if="!detail.isEditing && InventoryTransferOrderService.canEdit(detail.data!)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">修改</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="detail.cancelEdit()">取消</el-button>
            <el-button v-if="InventoryTransferOrderService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button v-if="InventoryTransferOrderService.shouldShowCompleted(detail.data!)" :icon="CheckOne" :loading="detail.isWriting" type="success" @click="handleCompleted()">完成</el-button>
            <el-button v-if="InventoryTransferOrderService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="detail.isReady">
          <el-form ref="formRef" :model="detail.data" class="pr-8" label-width="6em">
            <div class="grid grid-cols-4 gap-x-12">
              <el-form-item label="调拨单号" prop="no">
                <span>{{ detail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="款名" prop="style.styleName">
                <span>{{ detail.data.style?.styleName || '-' }}</span>
              </el-form-item>
              <el-form-item label="款号" prop="style.styleNo">
                <span>{{ detail.data.style?.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="创建时间" prop="createAt">
                <span>{{ detail.data.createAt ? utils.formatter.date(detail.data.createAt, SystemFormats.datetime) : '-' }}</span>
              </el-form-item>
            </div>
            <div class="grid grid-cols-4 gap-x-12">
              <el-form-item label="调出位置" prop="sourceFactory">
                <span v-if="detail.data.sourceFactory">{{ detail.data.sourceFactory.shortName || '-' }}</span>
                <span v-else class="text-gray-400">-</span>
              </el-form-item>
              <el-form-item label="调入位置" prop="targetFactory">
                <span v-if="detail.data.targetFactory">{{ detail.data.targetFactory.shortName || '-' }}</span>
                <span v-else class="text-gray-400">-</span>
              </el-form-item>
              <el-form-item label="业务类型" prop="type">
                <app-dict-render :dictionary="SysDictionary.InventoryTransferOrderType" :value="detail.data.type"/>
              </el-form-item>
            </div>
            <el-form-item label="备注" prop="remark" style="max-width: 800px;">
              <el-input v-if="detail.isEditing" v-model.trim="detail.data.remark" :rows="3" clearable maxlength="500" type="textarea" style="width: 100%"/>
              <span v-else>{{ detail.data.remark || '-' }}</span>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>

      <inventory-transfer-order-items v-if="detail.data" :transfer="detail.data" @saved="loadDetail()"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import {Back, Check, CheckOne, Delete, Edit, Save, Truck} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import type { InventoryTransferOrderDto } from "@/application/model/dto/InventoryTransferOrderDto";
import inventoryTransferOrderApi from "@/application/api/inventoryTransferOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import InventoryTransferOrderService from "@/application/service/InventoryTransferOrderService.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import InventoryTransferOrderItems from "@/application/view/domain/inventory/InventoryTransferOrderItems.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['deleted'])

const detail = useDataDetail<InventoryTransferOrderDto>()
const formRef = useTemplateRef<FormInstance>('formRef')

const formatNumber = (value?: number | null) => {
  if (value == null) {
    return "-";
  }
  return utils.formatter.number(value, {digits: 2});
};

const loadDetail = async () => {
  try {
    detail.startLoading();
    const data = await inventoryTransferOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  try {
    await get(formRef)?.validate();
    detail.startWriting();
    // 保存时传递完整对象，包括所有只读字段的值，但只允许修改备注
    const dataToSave = {
      ...detail.data,
      remark: detail.data.remark
    };
    const saved = await inventoryTransferOrderApi.save(dataToSave);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess("备注已保存");
    await loadDetail();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存备注失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    detail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该调拨单吗？');
    detail.startWriting();
    const resp = await inventoryTransferOrderApi.submit(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('调拨单提交成功');
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该调拨单吗？');
    detail.startWriting();
    await inventoryTransferOrderApi.delete(detail.data!.id!);
    Notifier.messageSuccess('调拨单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除调拨单失败:', error);
  } finally {
    detail.finishWriting();
  }
};

const handleCompleted = async () => {
  try {
    await Notifier.messageConfirm('确认完成调拨单吗？');
    detail.startWriting();
    const resp = await inventoryTransferOrderApi.completed(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('调拨单完成成功');
    await loadDetail();
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成调拨单失败:', error);
    }
  } finally {
    detail.finishWriting();
  }
};

loadDetail()
</script>
