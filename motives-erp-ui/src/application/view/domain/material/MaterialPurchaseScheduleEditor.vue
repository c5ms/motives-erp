<template>
  <el-drawer v-model="editor.isVisible" :title="editor.data.id ? '编辑采购计划' : '新增采购计划'" append-to-body size="600px" @close="editor.close()" destroy-on-close>
    <el-form :model="editor.data" class="p-4" label-width="80px">
      <el-form-item label="采购物料" required>
        <material-cell v-model:material="editor.data.material"
                       v-model:materialId="editor.data.materialId"
                       :columns="2"
                       :filter-category="editor.data.material?.category"
                       border
                       class="w-full rounded bg-blue-50 p-2"
                       editable
                       showMain
                       showOthers/>
      </el-form-item>
      <el-form-item label="采购交期" required>
        <el-date-picker v-model="editor.data.deliveryDate" format="YYYY-MM-DD" placeholder="选择交期" type="date" value-format="YYYY-MM-DD"/>
      </el-form-item>
      <el-form-item label="采购数量" required>
        <el-input v-model="editor.data.purchaseQuantity" :min="0" :precision="2" placeholder="请输入采购数量" type="number">
          <template #suffix>
            {{ bizDictionary.MaterialUnit.findLabel(editor.data?.material?.purchaseUnit!) }}
          </template>
          <template #append>
            <div class="space-x-1">
              <span>x</span>
              <span>{{ editor.data.material?.conversionRate }}</span>
              <span>=</span>
              <span>{{ XEUtils.round((editor.data.purchaseQuantity || 0) * (editor.data.material?.conversionRate || 1)) }}</span>
              <span>{{ bizDictionary.MaterialUnit.findLabel(editor.data?.material?.baseUnit!) }}</span>
            </div>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item label="收料工厂">
        <el-select v-model="editor.data.receiveFactoryId"
                   :disabled="!props.plan?.id"
                   :loading="loadingFactories"
                   clearable
                   filterable
                   placeholder="请选择收料工厂">
          <el-option v-for="factory in availableFactories"
                     :key="factory.id"
                     :label="factory.name"
                     :value="factory.id">
            <div class="flex justify-between">
              <span>{{ factory.name }}</span>
              <span v-if="factory.shortName" class="text-gray-400">({{ factory.shortName }})</span>
            </div>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model.trim="editor.data.remark" :rows="3" maxlength="500" placeholder="请输入备注" show-word-limit type="textarea"/>
      </el-form-item>
      <el-form-item>
        <el-button :icon="Check" :loading="editor.isWriting" type="primary" @click="handleSave">保存</el-button>
        <el-button :icon="Close" @click="editor.close()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-drawer>
</template>

<script lang="ts" setup>
import {Check, Close} from "@icon-park/vue-next";
import {ref, watch} from "vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import type {MaterialRequestDto} from "@/application/model/dto/MaterialRequestDto"
import type {MaterialPurchaseScheduleDto} from "@/application/model/dto/MaterialPurchaseScheduleDto"
import {UseDataEditor} from "@/framework/util/useDataEditor.ts";
import materialPurchaseScheduleApi from "@/application/api/materialPurchaseScheduleApi.ts";
import materialRequestApi from "@/application/api/materialRequestApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import type {FactoryDto} from "@/application/model/dto/FactoryDto.ts";

const props = defineProps<{
  plan: MaterialRequestDto;
  editor: UseDataEditor<MaterialPurchaseScheduleDto>;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const availableFactories = ref<FactoryDto[]>([]);
const loadingFactories = ref(false);

const loadAvailableFactories = async () => {
  if (!props.plan?.id) {
    availableFactories.value = [];
    return;
  }
  try {
    loadingFactories.value = true;
    availableFactories.value = await materialRequestApi.getAvailableReceiveFactories(props.plan.id);
  } catch (error) {
    Notifier.messageError((error as Error).message || '加载收料工厂失败');
    availableFactories.value = [];
  } finally {
    loadingFactories.value = false;
  }
};

watch(() => props.plan?.id, () => {
  loadAvailableFactories();
}, {immediate: true});

watch(() => props.editor.isVisible, (visible) => {
  if (visible) {
    loadAvailableFactories();
  }
});

const handleSave = async () => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许保存采购计划');
    return;
  }
  if (!props.editor.data.materialId) {
    Notifier.messageWarning('请选择采购物料');
    return;
  }
  if (!props.editor.data.deliveryDate) {
    Notifier.messageWarning('请选择交期');
    return;
  }
  if (!props.editor.data.id && (!props.editor.data.purchaseQuantity || props.editor.data.purchaseQuantity <= 0)) {
    Notifier.messageWarning('请填写采购数量');
    return;
  }
  if (!props.plan?.id) {
    Notifier.messageError('物料需求计划ID不存在');
    return;
  }

  try {
    props.editor.startWriting();
    const saveDto: MaterialPurchaseScheduleDto = {
      id: props.editor.data.id,
      requestId: props.plan.id,
      materialId: props.editor.data.materialId,
      deliveryDate: props.editor.data.deliveryDate,
      purchaseQuantity: props.editor.data.purchaseQuantity,
      remark: props.editor.data.remark,
      currency: props.plan.material?.purchaseCurrency,
      receiveFactoryId: props.editor.data.receiveFactoryId
    };
    const updated = await materialPurchaseScheduleApi.saveSchedule(props.plan.id, saveDto);
    props.editor.merge(updated);
    props.editor.addSuccess('保存成功');
    props.editor.close();
    const updatedPlan = await materialRequestApi.getById(props.plan.id!);
    Object.assign(props.plan, updatedPlan);
    emits('saved');
  } catch (error) {
    props.editor.addError(error as Error);
  } finally {
    props.editor.finishWriting();
  }
};
</script>
