<template>
  <el-drawer v-model="editor.isVisible" :title="editor.data.id ? '编辑调拨' : '新增调拨'" append-to-body size="600px" @close="editor.close()">
    <el-form :model="editor.data" class="p-4" label-width="80px">
      <el-form-item label="采购物料">
        <material-cell
          :material="plan.material"
          :columns="2"
          border
          showMain
          showOthers
          class="w-full rounded bg-blue-50 p-2"
        />
      </el-form-item>

      <el-form-item label="款式">
        <style-select-v2 v-model="editor.data.styleId" clearable placeholder="请选择款式"/>
      </el-form-item>

      <el-form-item label="调拨物料" required>
        <div class="w-full rounded bg-blue-50 p-2 space-y-2">
          <material-cell
            :material="currentInventory?.material || null"
            :columns="2"
            border
            showMain
            showOthers
          />
          <el-input
            v-model.number="inventoryQuickId"
            class="mt-1"
            placeholder="请输入物料ID"
            @keyup.enter="handleQuickSetInventory"
            @blur="handleQuickSetInventory"
          >
            <template #prefix>
              <span class="text-gray-400 text-xs">#</span>
            </template>
            <template #suffix>
              <el-button :icon="Search" link @click="handleOpenInventoryWindow"/>
              <el-button :icon="Clear" link @click="handleClearInventory"/>
            </template>
          </el-input>
          <div v-if="currentInventory" class="mt-1 text-xs text-red-500">
            可用库存：{{ utils.formatter.number(currentInventory.availableQty || 0, {digits: 2}) }}
            {{ plan.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(plan.material.baseUnit) : '' }}
            （物料单价：{{ formatMoney(currentInventory.unitPrice) }})
          </div>
        </div>
      </el-form-item>

      <el-form-item label="调拨交期">
        <el-date-picker
          v-model="editor.data.deliveryDate"
          format="YYYY-MM-DD"
          placeholder="选择调拨交期"
          type="date"
          value-format="YYYY-MM-DD"
        />
      </el-form-item>

      <el-form-item label="调拨数量" required>
        <el-input v-model="editor.data.transferQty" :min="0" :max="currentInventory?.availableQty || undefined" :precision="2" placeholder="请输入调拨数量" type="number">
          <template #suffix>
            {{ plan.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(plan.material.baseUnit) : '' }}
          </template>
        </el-input>
        <div v-if="currentInventory && convertedTransferQty !== null" class="mt-1 text-xs text-gray-500">
          {{ utils.formatter.number(editor.data.transferQty || 0, {digits: 2}) }}
          {{ currentInventory.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(currentInventory.material.purchaseUnit) : '' }}
          × {{ currentInventory.material?.conversionRate ?? 1 }}
          = {{ utils.formatter.number(convertedTransferQty || 0, {digits: 2}) }}
          {{ currentInventory.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(currentInventory.material.baseUnit) : '' }}
        </div>
      </el-form-item>

      <el-form-item label="收料工厂" required>
        <el-select
          v-model="editor.data.receiveFactoryId"
          :disabled="!plan?.id"
          :loading="loadingFactories"
          clearable
          filterable
          placeholder="请选择收料工厂"
        >
          <el-option
            v-for="factory in availableFactories"
            :key="factory.id"
            :label="factory.name"
            :value="factory.id"
          >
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

  <inventory-select-window
    v-model="inventoryWindowVisible"
    :material-id="plan.material?.id || null"
    @change="handleInventorySelected"
  />
</template>

<script lang="ts" setup>
import {Check, Clear, Close, Search} from "@icon-park/vue-next";
import {computed, ref, watch} from "vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import type { MaterialRequestDto } from "@/application/model/dto/MaterialRequestDto"
import type { InventoryDto } from "@/application/model/dto/InventoryDto"
import {UseDataEditor} from "@/framework/util/useDataEditor.ts";
import inventoryApi from "@/application/api/inventoryApi.ts";
import materialRequestApi from "@/application/api/materialRequestApi.ts";
import materialTransferApi from "@/application/api/materialTransferApi.ts";
import type { MaterialTransferDto } from "@/application/model/dto/MaterialTransferDto"
import Notifier from "@/framework/util/Notifier.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import InventorySelectWindow from "@/application/view/support/select/InventorySelectWindow.vue";
import type {FactoryDto} from "@/application/model/dto/FactoryDto.ts";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";

const props = defineProps<{
  plan: MaterialRequestDto;
  editor: UseDataEditor<MaterialTransferDto>;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const availableFactories = ref<FactoryDto[]>([]);
const loadingFactories = ref(false);
const inventoryWindowVisible = ref(false);
const inventoryQuickId = ref<number | null>(null);
const selectedInventory = ref<InventoryDto | null>(null);

const currentInventory = computed(() => selectedInventory.value);

const convertedTransferQty = computed(() => {
  if (!currentInventory.value || !props.editor.data.transferQty) {
    return null;
  }
  const rate = currentInventory.value.material?.conversionRate ?? 1;
  return props.editor.data.transferQty * rate;
});

const loadAvailableFactories = async () => {
  if (!props.plan?.id) {
    availableFactories.value = [];
    return;
  }
  try {
    loadingFactories.value = true;
    availableFactories.value = await materialRequestApi.getAvailableReceiveFactories(props.plan.id);
  } catch (error) {
    Notifier.messageError((error as Error).message || "加载收料工厂失败");
    availableFactories.value = [];
  } finally {
    loadingFactories.value = false;
  }
};

watch(
  () => props.plan?.id,
  () => {
    loadAvailableFactories();
  },
  {immediate: true}
);

watch(
  () => props.editor.data.inventoryId,
  () => {
    const id = props.editor.data.inventoryId;
    inventoryQuickId.value = id ?? null;
  }
);

watch(
  () => currentInventory.value,
  (inventory) => {
    if (!inventory || !props.editor.data.transferQty) {
      return;
    }
    const availableQty = inventory.availableQty || 0;
    if (props.editor.data.transferQty > availableQty) {
      props.editor.data.transferQty = availableQty;
    }
  }
);

watch(
  () => props.editor.isVisible,
  (visible: boolean) => {
    if (visible) {
      loadAvailableFactories();
      if (props.editor.data.inventoryId && !selectedInventory.value) {
        loadCurrentInventoryById(props.editor.data.inventoryId);
      }
      return;
    }

    if (!props.editor.data.id) {
      selectedInventory.value = null;
      props.editor.data.inventoryId = null;
      inventoryQuickId.value = null;
    }
  }
);

const handleSave = async () => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning("该物料计划已完成，不允许调拨");
    return;
  }
  if (!props.editor.data.inventoryId) {
    Notifier.messageWarning("请选择库存物料");
    return;
  }
  if (!props.editor.data.transferQty || props.editor.data.transferQty <= 0) {
    Notifier.messageWarning("请输入调拨数量");
    return;
  }
  if (!props.editor.data.receiveFactoryId) {
    Notifier.messageWarning("请选择收料工厂");
    return;
  }
  if (currentInventory.value && props.editor.data.transferQty > (currentInventory.value.availableQty || 0)) {
    Notifier.messageWarning("调拨数量不能大于库存可用数量");
    return;
  }

  try {
    props.editor.startWriting();
    const transferDto: MaterialTransferDto = {
      id: props.editor.data.id,
      requestId: props.plan.id,
      materialId: currentInventory.value?.material?.id || undefined,
      inventoryId: props.editor.data.inventoryId || undefined,
      transferQty: props.editor.data.transferQty || undefined,
      deliveryDate: props.editor.data.deliveryDate || undefined,
      receiveFactoryId: props.editor.data.receiveFactoryId || undefined,
      remark: props.editor.data.remark || undefined
    };
    const updated = await materialTransferApi.saveTransfer(props.plan.id!, transferDto);
    props.editor.merge(updated);
    props.editor.addSuccess("调拨计划保存成功");
    props.editor.close();
    const updatedPlan = await materialRequestApi.getById(props.plan.id!);
    Object.assign(props.plan, updatedPlan);
    emits("saved");
  } catch (error) {
    props.editor.addError(error as Error);
  } finally {
    props.editor.finishWriting();
  }
};

const handleClearInventory = () => {
  props.editor.data.inventoryId = null;
  selectedInventory.value = null;
  inventoryQuickId.value = null;
};

const handleQuickSetInventory = async () => {
  const id = inventoryQuickId.value;
  if (!id) {
    return;
  }
  if (id === props.editor.data.inventoryId) {
    return;
  }
  try {
    const inventory = await inventoryApi.getById(id);
    if (inventory) {
      selectedInventory.value = inventory;
      props.editor.data.inventoryId = inventory.id || null;
      Notifier && Notifier.messageSuccess && Notifier.messageSuccess(`调拨库存物料 #${id} 已选择`);
    } else {
      Notifier && Notifier.messageWarning && Notifier.messageWarning(`未找到库存记录 #${id}`);
    }
  } catch (error) {
    Notifier.messageError((error as Error).message || "加载调拨库存物料失败");
  }
};

const handleOpenInventoryWindow = async () => {
  inventoryWindowVisible.value = true;
};

const handleInventorySelected = (inventory: InventoryDto | null) => {
  if (!inventory) {
    return;
  }
  selectedInventory.value = inventory;
  props.editor.data.inventoryId = inventory.id || null;
  inventoryQuickId.value = inventory.id ?? null;
};

const loadCurrentInventoryById = async (id: number) => {
  try {
    const inventory = await inventoryApi.getById(id);
    if (inventory) {
      selectedInventory.value = inventory;
      inventoryQuickId.value = inventory.id ?? null;
    }
  } catch (error) {
    Notifier.messageError((error as Error).message || "加载调拨库存物料失败");
  }
};

const formatMoney = (amount?: number | null) => {
  if (amount == null) {
    return "-";
  }
  return utils.formatter.money(amount, {currency: "CNY", digits: 2});
};
</script>
