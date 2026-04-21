<template>
  <app-page :is-loading="orderDetail.isLoading" :is-ready="orderDetail.isReady" use-scrollbar>
    <hero-header :title="orderDetail.data?.no ?? '新建调拨单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ orderDetail.data?.originalFactory?.shortName ?? orderDetail.data?.originalFactory?.code ?? '-' }}</span>
          <span class="text-orange-500">→</span>
          <span>{{ orderDetail.data?.receiveFactory?.shortName ?? orderDetail.data?.receiveFactory?.code ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.StockTransferOrderStatus" :value="orderDetail.data?.status" text />
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="permissions.confirm()" :icon="CircleCheck" :loading="orderDetail.isWriting" type="success" @click="handleConfirm">提交</el-button>
        <el-button v-if="permissions.revoke()" :icon="RefreshLeft" :loading="orderDetail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="permissions.delete()" :icon="Delete" :loading="orderDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel title="调拨单信息" :icon="Document" :is-loading="orderDetail.isLoading">
        <template #buttons>
          <el-button v-if="orderDetail.isEditing" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleSaveOrder">保存</el-button>
          <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="orderDetail.isWriting" type="primary" @click="orderDetail.startEdit()">修改</el-button>
          <el-button v-if="orderDetail.isEditing" :icon="Back" :loading="orderDetail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <div v-if="orderDetail.isReady">
          <el-form ref="orderForm" :model="orderDetail.data" :disabled="formDisabled" label-width="7em" class="grid grid-cols-4 pr-24">
            <el-form-item label="备注" prop="remark" class="col-span-2">
              <el-input v-model.trim="orderDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable show-word-limit />
            </el-form-item>
          </el-form>
        </div>
      </app-panel>
      <stock-transfer-order-schedules v-if="orderDetail.data?.id" :order-id="orderDetail.data.id" :order-status="orderDetail.data.status" @saved="loadOrder" />
    </div>

    <el-dialog v-model="showProductionSelect" :close-on-click-modal="false" title="产线物料需求分配" width="1200px" align-center>
      <div class="mb-2 text-gray-600">请为每条调拨计划选择对应的产线物料需求（可选）</div>
      <el-table :data="productionAllocations" border height="400">
        <el-table-column label="调拨计划ID" prop="scheduleId" width="100" align="center" />
        <el-table-column label="物料" min-width="150" v-slot="{ row }">
          <span>{{ row.material?.invoiceName ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="大货订单" min-width="120" v-slot="{ row }">
          <span>{{ row.bulkOrder?.no ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="调入工厂" min-width="100" v-slot="{ row }">
          <span>{{ row.receiveFactory?.shortName ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="有效数量" prop="effectiveQty" width="100" align="right" />
        <el-table-column label="产线物料需求" min-width="200" v-slot="{ row }">
          <el-select v-model="row.productionMaterialRequestId" placeholder="请选择" clearable filterable>
            <el-option v-for="pmr in row.availablePmrList" :key="pmr.id" :label="`${pmr.bulkOrder?.no ?? '-'} / ${pmr.factory?.shortName ?? '-'} (需求:${pmr.purchaseDemandQty}, 已收:${pmr.receivedQty ?? 0})`" :value="pmr.id" />
          </el-select>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex gap-2">
          <el-button @click="showProductionSelect = false">取消</el-button>
          <el-button type="primary" :loading="orderDetail.isWriting" @click="handleConfirmProductionSelect">确认提交</el-button>
        </div>
      </template>
    </el-dialog>
  </app-page>
</template>

<script setup lang="ts">
import { computed, ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Back, Check, CircleCheck, Delete, Document, Edit, RefreshLeft } from '@element-plus/icons-vue';
import { get } from '@vueuse/core';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import stockTransferOrderApi from '@/application/api/stockTransferOrderApi.ts';
import materialTransferScheduleApi from '@/application/api/materialTransferScheduleApi.ts';
import type { StockTransferOrderDto } from '@/application/model/dto/StockTransferOrderDto.ts';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto.ts';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto.ts';
import StockTransferOrderSchedules from '@/application/view/domain/stock/StockTransferOrderSchedules.vue';
import StockTransferOrderService from '@/application/service/StockTransferOrderService.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';

interface ProductionAllocationItem {
  scheduleId: number;
  material?: MaterialTransferScheduleDto['material'];
  bulkOrder?: MaterialTransferScheduleDto['bulkOrder'];
  receiveFactory?: MaterialTransferScheduleDto['receiveFactory'];
  effectiveQty?: number;
  productionMaterialRequestId?: number;
  availablePmrList: ProductionMaterialRequestDto[];
}

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ saved: []; deleted: []; revoked: [StockTransferOrderDto] }>();

const orderDetail = useDataDetail<StockTransferOrderDto>();
const orderForm = useTemplateRef<FormInstance>('orderForm');

const formDisabled = computed(() => !orderDetail.isEditing);

const showProductionSelect = ref(false);
const productionAllocations = ref<ProductionAllocationItem[]>([]);

const permissions = {
  canStartEdit() {
    return !orderDetail.isEditing && !!orderDetail.data?.id && StockTransferOrderService.canEdit(orderDetail.data);
  },
  confirm() {
    return !!orderDetail.data?.id && StockTransferOrderService.canConfirm(orderDetail.data);
  },
  revoke() {
    return !!orderDetail.data?.id && StockTransferOrderService.canRevoke(orderDetail.data);
  },
  delete() {
    return !!orderDetail.data?.id && StockTransferOrderService.canDelete(orderDetail.data);
  },
};

const loadOrder = async () => {
  if (!props.id) return;
  try {
    orderDetail.startLoading();
    const data = await stockTransferOrderApi.getById(props.id);
    if (data) orderDetail.load(data);
  } finally {
    orderDetail.finishLoading();
  }
};

const handleCancelEdit = () => {
  orderDetail.cancelEdit();
  get(orderForm)?.clearValidate();
};

const handleSaveOrder = async () => {
  try {
    await get(orderForm)?.validate();
    orderDetail.startWriting();
    const saved = await stockTransferOrderApi.save(orderDetail.data);
    orderDetail.merge(saved);
    orderDetail.endEdit();
    get(orderForm)?.clearValidate();
    notifier.messageSuccess('调拨单信息已保存');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleConfirm = async () => {
  if (!permissions.confirm()) return;
  try {
    orderDetail.startWriting();
    const schedules = await stockTransferOrderApi.listSchedules(props.id);
    if (!schedules || schedules.length === 0) {
      notifier.messageError('请先添加调拨明细');
      return;
    }

    productionAllocations.value = [];
    for (const s of schedules) {
      const pmrList: ProductionMaterialRequestDto[] = [];
      if (s.id) {
        try {
          const pmrs = await materialTransferScheduleApi.queryAvailableProductionMaterialRequests(s.id);
          if (pmrs) pmrList.push(...pmrs);
        } catch { /* ignore */ }
      }
      productionAllocations.value.push({
        scheduleId: s.id!,
        material: s.material,
        bulkOrder: s.bulkOrder,
        receiveFactory: s.receiveFactory,
        effectiveQty: s.effectiveQty,
        productionMaterialRequestId: undefined,
        availablePmrList: pmrList,
      });
    }

    showProductionSelect.value = true;
  } finally {
    orderDetail.finishWriting();
  }
};

const handleConfirmProductionSelect = async () => {
  try {
    orderDetail.startWriting();
    const command = {
      scheduleAllocations: productionAllocations.value.map(a => ({
        scheduleId: a.scheduleId,
        productionMaterialRequestId: a.productionMaterialRequestId,
      })),
    };
    const updated = await stockTransferOrderApi.confirm(props.id, command);
    orderDetail.merge(updated);
    showProductionSelect.value = false;
    notifier.messageSuccess('调拨单已提交');
    emits('saved');
    await loadOrder();
  } finally {
    orderDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  if (!permissions.revoke()) return;
  await notifier.messageConfirm('撤销后将回滚源库存与目标端库存，调拨计划恢复待入单，是否继续？');
  try {
    orderDetail.startWriting();
    const updated = await stockTransferOrderApi.revoke(props.id);
    orderDetail.merge(updated);
    notifier.messageSuccess('调拨单已撤销');
    emits('revoked', updated);
    emits('saved');
    await loadOrder();
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  if (!permissions.delete()) return;
  await notifier.messageConfirm('确认删除该调拨单吗？');
  try {
    orderDetail.startWriting();
    await stockTransferOrderApi.delete(props.id);
    notifier.messageSuccess('调拨单已删除');
    emits('deleted');
  } finally {
    orderDetail.finishWriting();
  }
};

loadOrder();
</script>
