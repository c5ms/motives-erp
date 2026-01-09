<template>
  <app-window v-model="editor.isVisible" :title="editor.data.id ? '编辑采购计划' : '新增采购计划'" width="700px" height="500px" @close="editor.close()">
    <el-form :model="editor.data" label-width="120px" class="p-4">
      <el-form-item label="采购物料" required>
        <material-select-v2 v-model="editor.data.materialId" :category="plan.material?.category" @change="handleMaterialChange" />
        <div class=" rounded border border-blue-100 mt-1 w-full bg-gray-100 p-3">
          <material-cell :material="editor.data.material"/>
        </div>
      </el-form-item>
      <el-form-item label="采购交期" required>
        <el-date-picker v-model="editor.data.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择交期" />
      </el-form-item>
      <el-form-item label="采购数量" required >
        <el-input type="number" v-model="editor.data.quantity" :min="0" :precision="2" placeholder="请输入采购数量" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model.trim="editor.data.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="500" show-word-limit/>
      </el-form-item>
      <el-form-item label="收料工厂">
        <factory-select v-model="editor.data.receiveFactoryId" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Check" @click="handleSave" :loading="editor.isWriting">保存</el-button>
        <el-button :icon="Close" @click="editor.close()">取消</el-button>
      </el-form-item>
    </el-form>
  </app-window>
</template>

<script setup lang="ts">
import {Check, Close} from "@icon-park/vue-next";
import AppWindow from "@/framework/component/AppWindow.vue";
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import useDataEditor, {UseDataEditor} from "@/framework/util/useDataEditor.ts";
import materialScheduleApi from "@/application/api/materialScheduleApi.ts";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import Notifier from "@/framework/util/Notifier.ts";

const props = defineProps<{
  plan: MaterialPlanDto;
  editor: UseDataEditor<MaterialScheduleDto>;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const handleMaterialChange = (material: MaterialVo) => {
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
  if (!props.editor.data.id && (!props.editor.data.quantity || props.editor.data.quantity <= 0)) {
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
      quantity: props.editor.data.quantity,
      remark: props.editor.data.remark,
      currency: props.editor.data.currency || props.plan.material?.purchaseCurrency,
      receiveFactoryId: props.editor.data.receiveFactoryId
    };
    await materialScheduleApi.saveSchedule(props.plan.id, saveDto);
    props.editor.addSuccess('保存成功');
    props.editor.close();
    const updated = await materialPlanApi.getById(props.plan.id!);
    Object.assign(props.plan, updated);
    emits('saved');
  } catch (error) {
    props.editor.addError(error as Error);
  } finally {
    props.editor.finishWriting();
  }
};
</script>
