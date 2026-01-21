<template>
  <el-drawer v-model="editor.isVisible" :title="editor.data.id ? '编辑采购计划' : '新增采购计划'" append-to-body size="600px" @close="editor.close()">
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
                       showOthers
                       @update:materialId="handleMaterialChange"/>
      </el-form-item>
      <el-form-item label="物料价格">
        <el-select v-model="editor.data.materialPriceId"
                   :disabled="!editor.data.materialId"
                   :loading="loadingPrices"
                   clearable
                   filterable
                   placeholder="请选择物料价格">
          <el-option v-for="price in availablePrices"
                     :key="price.id"
                     :label="formatPriceLabel(price)"
                     :value="price.id">
            <div class="flex justify-between items-center">
              <span>{{ formatPriceLabel(price) }}</span>
              <span v-if="price.specialPrice" class="text-orange-500 text-xs ml-2">特价</span>
              <span v-if="price.exclusive" class="text-blue-500 text-xs ml-2">专享</span>
            </div>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="采购交期" required>
        <el-date-picker v-model="editor.data.deliveryDate" format="YYYY-MM-DD" placeholder="选择交期" type="date" value-format="YYYY-MM-DD"/>
      </el-form-item>
      <el-form-item label="采购数量" required>
        <el-input v-model="editor.data.scheduleQty" :min="0" :precision="2" placeholder="请输入采购数量" type="number">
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
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import {UseDataEditor} from "@/framework/util/useDataEditor.ts";
import materialScheduleApi from "@/application/api/materialScheduleApi.ts";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import materialPriceApi from "@/application/api/materialPriceApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import type MaterialPriceDto from "@/application/model/dto/MaterialPriceDto.ts";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  plan: MaterialPlanDto;
  editor: UseDataEditor<MaterialScheduleDto>;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const availableFactories = ref<FactoryVo[]>([]);
const loadingFactories = ref(false);
const availablePrices = ref<MaterialPriceDto[]>([]);
const loadingPrices = ref(false);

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
    if (props.editor.data.materialId) {
      loadAvailablePrices(props.editor.data.materialId);
    }
  }
});

const handleMaterialChange = (materialId: number | null) => {
  if (materialId) {
    loadAvailablePrices(materialId);
  } else {
    availablePrices.value = [];
    props.editor.data.materialPriceId = undefined;
  }
};

const loadAvailablePrices = async (materialId: number) => {
  try {
    loadingPrices.value = true;
    availablePrices.value = await materialPriceApi.listByMaterialId(materialId);
  } catch (error) {
    Notifier.messageError((error as Error).message || '加载物料价格失败');
    availablePrices.value = [];
  } finally {
    loadingPrices.value = false;
  }
};

const formatPriceLabel = (price: MaterialPriceDto) => {
  const parts: string[] = [];
  if (price.price != null) {
    parts.push(utils.formatter.money(price.price, {currency: price.material?.purchaseCurrency}));
  }
  if (price.customer) {
    parts.push(`客户: ${price.customer.name}`);
  }
  if (price.enabledDate) {
    parts.push(`生效: ${price.enabledDate}`);
  }
  return parts.join(' | ') || '价格';
};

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
      materialPriceId: props.editor.data.materialPriceId,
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
