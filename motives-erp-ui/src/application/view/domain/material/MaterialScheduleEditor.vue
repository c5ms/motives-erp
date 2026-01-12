<template>
  <el-drawer v-model="editor.isVisible" :title="editor.data.id ? '编辑采购计划' : '新增采购计划'" size="600px" append-to-body @close="editor.close()">
    <el-form :model="editor.data" label-width="80px" class="p-4">
      <el-form-item label="采购物料" required>

        <material-cell class="w-full"
                       v-model:materialId="editor.data.materialId"
                       v-model:material="editor.data.material"
                       @select="handleMaterialChange"
                       show-all
                       border
                       use-quick-select
                       use-select
                       :filter-category="editor.data.material?.category"/>
      </el-form-item>
      <el-form-item label="采购交期" required>
        <el-date-picker v-model="editor.data.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择交期"/>
      </el-form-item>
      <el-form-item label="采购数量" required>
        <el-input type="number" v-model="editor.data.scheduleQty" :min="0" :precision="2" placeholder="请输入采购数量">
          <template #suffix>
            {{ bizDictionary.MaterialUnit.findLabel(editor.data?.material?.purchaseUnit!) }}
          </template>
        </el-input>
        <div class="space-x-1">
          <span>{{ editor.data.scheduleQty || 0 }}</span>
          <span>{{ bizDictionary.MaterialUnit.findLabel(editor.data?.material?.purchaseUnit!) }}</span>
          <span>x</span>
          <span>{{ editor.data.material?.conversionRate }}</span>
          <span>=</span>
          <span>{{ XEUtils.round((editor.data.scheduleQty || 0) * (editor.data.material?.conversionRate || 1)) }}</span>
          <span>{{ bizDictionary.MaterialUnit.findLabel(editor.data?.material?.baseUnit!) }}</span>
        </div>
      </el-form-item>
      <el-form-item label="收料工厂">
        <el-select v-model="editor.data.receiveFactoryId"
                   filterable
                   clearable
                   placeholder="请选择收料工厂"
                   :loading="loadingFactories"
                   :disabled="!props.plan?.id">
          <el-option v-for="factory in availableFactories"
                     :key="factory.id"
                     :value="factory.id"
                     :label="factory.name">
            <div class="flex justify-between">
              <span>{{ factory.name }}</span>
              <span v-if="factory.shortName" class="text-gray-400">({{ factory.shortName }})</span>
            </div>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model.trim="editor.data.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="500" show-word-limit/>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Check" @click="handleSave" :loading="editor.isWriting">保存</el-button>
        <el-button :icon="Close" @click="editor.close()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-drawer>
</template>

<script setup lang="ts">
import {Check, Close} from "@icon-park/vue-next";
import {ref, watch} from "vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import {UseDataEditor} from "@/framework/util/useDataEditor.ts";
import materialScheduleApi from "@/application/api/materialScheduleApi.ts";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  plan: MaterialPlanDto;
  editor: UseDataEditor<MaterialScheduleDto>;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const availableFactories = ref<FactoryVo[]>([]);
const loadingFactories = ref(false);

const loadAvailableFactories = async () => {
  if (!props.plan?.id) {
    availableFactories.value = [];
    return;
  }
  try {
    loadingFactories.value = true;
    availableFactories.value = await materialPlanApi.getAvailableReceiveFactories(props.plan.id);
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

const handleMaterialChange = (material: MaterialVo) => {
  props.editor.data.materialId = material.id;
  props.editor.data.material = material;
};

const handleSave = async () => {
  if (props.plan.purchaseCompleted) {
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
  if (!props.editor.data.id && (!props.editor.data.scheduleQty || props.editor.data.scheduleQty <= 0)) {
    Notifier.messageWarning('请填写采购数量');
    return;
  }
  if (!props.plan?.id) {
    Notifier.messageError('物料需求计划ID不存在');
    return;
  }

  try {
    props.editor.startWriting();
    const saveDto: MaterialScheduleDto = {
      id: props.editor.data.id,
      planId: props.plan.id,
      materialId: props.editor.data.materialId,
      deliveryDate: props.editor.data.deliveryDate,
      scheduleQty: props.editor.data.scheduleQty,
      remark: props.editor.data.remark,
      currency: props.plan.material?.purchaseCurrency,
      receiveFactoryId: props.editor.data.receiveFactoryId
    };
    const updated = await materialScheduleApi.saveSchedule(props.plan.id, saveDto);
    props.editor.merge(updated);
    props.editor.addSuccess('保存成功');
    props.editor.close();
    const updatedPlan = await materialPlanApi.getById(props.plan.id!);
    Object.assign(props.plan, updatedPlan);
    emits('saved');
  } catch (error) {
    props.editor.addError(error as Error);
  } finally {
    props.editor.finishWriting();
  }
};
</script>
