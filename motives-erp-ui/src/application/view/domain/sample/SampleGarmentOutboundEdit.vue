<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '样衣出库单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.warehouse?.shortName || '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.trackingNos || '无快递单号' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.SampleGarmentOutboundStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="出库数量">
          {{ calculateTotalQty(detail.data?.lines) }}
        </hero-stat>
        <hero-stat label="签收备注">
          {{ detail.data?.confirmRemark || '-' }}
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canSubmit" :icon="Upload" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!canWithdraw" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleWithdraw">撤回</el-button>
        <el-button :disabled="!canApprove" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleApprove">审核通过</el-button>
        <el-button :disabled="!canReject" :icon="Close" :loading="detail.isWriting" type="danger" @click="handleReject">审核拒绝</el-button>
        <el-button :disabled="!canComplete" :icon="CircleCheck" :loading="detail.isWriting" type="success" @click="handleComplete">办结</el-button>
        <el-button :disabled="!canUpdateTrackingNos" :icon="Edit" :loading="detail.isWriting" type="primary" @click="handleOpenTrackingNosDialog">补填快递单号</el-button>
        <el-button :disabled="!canReceive" :icon="Position" :loading="detail.isWriting" type="success" @click="handleOpenReceiveDialog">签收</el-button>
        <el-button :disabled="!canClose" :icon="Lock" :loading="detail.isWriting" type="info" @click="handleClose">关闭</el-button>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="基本信息">
        <template #buttons>
          <el-button v-if="canEdit && !detail.isEditing" :icon="Edit" type="primary" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
          <el-button v-if="detail.isEditing" :icon="Close" @click="handleCancelEdit">取消</el-button>
        </template>

        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="pt-3 pr-6" label-width="7em">
          <div class="grid grid-cols-3">
            <el-form-item :rules="[{required:true}]" label="仓库" prop="warehouseId">
              <warehouse-select-v2 v-model="detail.data!.warehouseId" v-model:warehouse="detail.data!.warehouse" />
            </el-form-item>
            <el-form-item label="出库原因" prop="reason" class="col-span-2">
              <el-input v-model.trim="detail.data!.reason" clearable maxlength="500" placeholder="请输入出库原因" />
            </el-form-item>
            <el-form-item label="快递单号" class="col-span-2">
              {{ detail.data?.trackingNos || '-' }}
            </el-form-item>
            <el-form-item label="签收备注" class="col-span-2">
              {{ detail.data?.confirmRemark || '-' }}
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <app-panel :icon="Document" title="出库明细">
        <template #buttons>
          <el-button-group v-if="canEdit">
            <el-button v-if="!isAnyEditing" :icon="Edit" type="primary" size="small" @click="startEditAll">编辑</el-button>
            <el-button v-if="isAnyEditing" :icon="Check" :loading="detail.isWriting" type="success" size="small" @click="handleSaveLines">保存明细</el-button>
            <el-button v-if="isAnyEditing" :icon="Close" type="warning" size="small" @click="cancelEditLines">取消</el-button>
            <el-button :icon="Plus" type="primary" size="small" @click="handleAddLine">新增明细</el-button>
          </el-button-group>
        </template>

        <el-table :data="editableItems" border height="300" row-key="id" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
          <el-table-column label="库存ID" width="100" align="center">
            <template #default="{ row }">
              {{ row.item.stockId || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="款号" width="150">
            <template #default="{ row }">
              {{ row.item.stock?.style?.bulkStyleNo || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="颜色" width="100">
            <template #default="{ row }">
              {{ row.item.stock?.color || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="尺码" width="100">
            <template #default="{ row }">
              {{ row.item.stock?.size || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="客户" width="150">
            <template #default="{ row }">
              {{ row.item.stock?.customer?.shortName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="可用数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.item.stock?.availableQty || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="出库数量" width="120" align="right">
            <template #default="{ row }">
              <rich-cell-editor v-if="canEdit" v-model="row.item.qty" :is-editing="row.isEditing" type="number" :precision="0" :min="1" @change="markChanged(row)" />
              <span v-else>{{ row.item.qty || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center" fixed="right" v-if="canEdit">
            <template #default="{ row }">
              <app-array-editor-state :item="row" />
              <el-button-group>
                <el-button :disabled="row.isEditing" type="primary" link @click="startEdit(row)">编辑</el-button>
                <el-button v-if="!row.isDeleted" type="danger" link @click="markDeleted(row)">删除</el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <el-dialog v-model="trackingNosDialogVisible" title="补填快递单号" width="500px" destroy-on-close @close="trackingNosDialogVisible = false">
      <el-form ref="trackingNosFormRef" :model="trackingNosForm" label-width="8em">
        <el-form-item :rules="[{required:true}]" label="快递单号" prop="trackingNos">
          <el-input v-model.trim="trackingNosForm.trackingNos" clearable maxlength="500" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="trackingNosDialogVisible = false">取消</el-button>
        <el-button :loading="detail.isWriting" type="primary" @click="handleUpdateTrackingNos">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="receiveDialogVisible" title="签收" width="500px" destroy-on-close @close="receiveDialogVisible = false">
      <el-form ref="receiveFormRef" :model="receiveForm" label-width="8em">
        <el-form-item label="签收备注" prop="confirmRemark">
          <el-input v-model.trim="receiveForm.confirmRemark" clearable maxlength="500" placeholder="请输入签收备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiveDialogVisible = false">取消</el-button>
        <el-button :loading="detail.isWriting" type="primary" @click="handleReceive">确认签收</el-button>
      </template>
    </el-dialog>

    <sample-garment-stock-select-window
      v-model="stockSelectVisible"
      :exclude-stock-ids="existingStockIds"
      @change="handleStockSelect" />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, CircleCheck, Delete, Document, Edit, Lock, Plus, RefreshLeft, Upload, Position } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import useDataDetail from '@/framework/util/useDataDetail';
import { useArrayEditor, type EditableItem } from '@/framework/util/useArrayEditor';
import Notifier from '@/framework/util/Notifier';
import SysDictionary from '@/application/dictionary/SysDictionary';
import { sampleGarmentOutboundApi } from '@/application/api/sampleGarmentOutboundApi';
import SampleGarmentOutboundService from '@/application/service/SampleGarmentOutboundService';
import type { SampleGarmentOutboundDto, SampleGarmentOutboundLineDto } from '@/application/model/dto/SampleGarmentOutboundDto';
import type { StockDto } from '@/application/model/dto/StockDto';
import WarehouseSelectV2 from '@/application/view/support/select/WarehouseSelectV2.vue';
import SampleGarmentStockSelectWindow from '@/application/view/domain/sample/select/SampleGarmentStockSelectWindow.vue';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: []; saved: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const trackingNosFormRef = useTemplateRef<FormInstance>('trackingNosFormRef');
const receiveFormRef = useTemplateRef<FormInstance>('receiveFormRef');
const detail = useDataDetail<SampleGarmentOutboundDto>();

const trackingNosDialogVisible = ref(false);
const receiveDialogVisible = ref(false);
const stockSelectVisible = ref(false);
const trackingNosForm = ref({ trackingNos: '' });
const receiveForm = ref({ confirmRemark: '' });

const { markChanged, markDeleted, startEdit, startEditAll, addItem, getChangedItems, merge, restore, editableItems, initial, isAnyEditing, isAnyChange } = useArrayEditor<SampleGarmentOutboundLineDto>([]);

const canEdit = computed(() => SampleGarmentOutboundService.canEdit(detail.data));
const canDelete = computed(() => SampleGarmentOutboundService.canDelete(detail.data));
const canSubmit = computed(() => SampleGarmentOutboundService.canSubmit(detail.data));
const canWithdraw = computed(() => SampleGarmentOutboundService.canWithdraw(detail.data));
const canApprove = computed(() => SampleGarmentOutboundService.canApprove(detail.data));
const canReject = computed(() => SampleGarmentOutboundService.canReject(detail.data));
const canComplete = computed(() => SampleGarmentOutboundService.canComplete(detail.data));
const canUpdateTrackingNos = computed(() => SampleGarmentOutboundService.canUpdateTrackingNos(detail.data));
const canReceive = computed(() => SampleGarmentOutboundService.canReceive(detail.data));
const canClose = computed(() => SampleGarmentOutboundService.canClose(detail.data));

const existingStockIds = computed(() => {
  return editableItems
    .filter((r: EditableItem<SampleGarmentOutboundLineDto>) => !r.isDeleted && r.item.stockId)
    .map((r: EditableItem<SampleGarmentOutboundLineDto>) => r.item.stockId!);
});

const calculateTotalQty = (lines?: SampleGarmentOutboundLineDto[]) => {
  if (!lines || lines.length === 0) return 0;
  return lines.reduce((sum, line) => sum + (line.qty || 0), 0);
};

const getRowClass = ({ row }: { row: EditableItem<SampleGarmentOutboundLineDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

const handleRowDblClick = (row: EditableItem<SampleGarmentOutboundLineDto>) => {
  if (canEdit.value && !row.isEditing) {
    startEdit(row);
  }
};

const handleAddLine = () => {
  stockSelectVisible.value = true;
};

const handleStockSelect = (stocks: StockDto[]) => {
  if (!stocks || stocks.length === 0) return;
  for (const stock of stocks) {
    addItem({
      stockId: stock.id,
      stock: stock,
      qty: 1,
    });
  }
};

const cancelEditLines = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('有未保存的更改，确定取消？');
  }
  restore();
};

const load = async () => {
  try {
    detail.startLoading();
    const data = await sampleGarmentOutboundApi.getById(props.id);
    detail.load(data);
    initial(data.lines || []);
    trackingNosForm.value.trackingNos = data.trackingNos || '';
    receiveForm.value.confirmRemark = data.confirmRemark || '';
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await sampleGarmentOutboundApi.save({
      id: detail.data!.id,
      warehouseId: detail.data!.warehouseId!,
      reason: detail.data!.reason,
      items: editableItems.filter((r: EditableItem<SampleGarmentOutboundLineDto>) => !r.isDeleted).map((r: EditableItem<SampleGarmentOutboundLineDto>) => ({
        id: r.item.id,
        stockId: r.item.stockId!,
        qty: r.item.qty!,
      })),
    });
    detail.merge(saved);
    initial(saved.lines || []);
    detail.endEdit();
    Notifier.messageSuccess('已保存');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleSaveLines = async () => {
  try {
    detail.startWriting();
    const saved = await sampleGarmentOutboundApi.save({
      id: detail.data!.id,
      warehouseId: detail.data!.warehouseId!,
      reason: detail.data!.reason,
      items: editableItems.filter((r: EditableItem<SampleGarmentOutboundLineDto>) => !r.isDeleted).map((r: EditableItem<SampleGarmentOutboundLineDto>) => ({
        id: r.item.id,
        stockId: r.item.stockId!,
        qty: r.item.qty!,
      })),
    });
    detail.merge(saved);
    initial(saved.lines || []);
    Notifier.messageSuccess('明细已保存');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  restore();
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确定提交？');
  try {
    detail.startWriting();
    await sampleGarmentOutboundApi.submit(detail.data!.id!);
    await load();
    Notifier.messageSuccess('已提交');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleWithdraw = async () => {
  await Notifier.messageConfirm('确定撤回？');
  try {
    detail.startWriting();
    const saved = await sampleGarmentOutboundApi.withdraw(detail.data!.id!);
    detail.merge(saved);
    initial(saved.lines || []);
    Notifier.messageSuccess('已撤回');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleApprove = async () => {
  await Notifier.messageConfirm('确定审核通过？');
  try {
    detail.startWriting();
    await sampleGarmentOutboundApi.approve(detail.data!.id!);
    await load();
    Notifier.messageSuccess('已审核通过');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleReject = async () => {
  await Notifier.messageConfirm('确定审核拒绝？');
  try {
    detail.startWriting();
    await sampleGarmentOutboundApi.reject(detail.data!.id!);
    await load();
    Notifier.messageSuccess('已审核拒绝');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleComplete = async () => {
  await Notifier.messageConfirm('确定办结？办结后将扣减库存。');
  try {
    detail.startWriting();
    await sampleGarmentOutboundApi.complete({ id: detail.data!.id! });
    await load();
    Notifier.messageSuccess('已办结');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleOpenTrackingNosDialog = () => {
  trackingNosForm.value.trackingNos = detail.data?.trackingNos || '';
  trackingNosDialogVisible.value = true;
};

const handleUpdateTrackingNos = async () => {
  await trackingNosFormRef.value?.validate();
  try {
    detail.startWriting();
    await sampleGarmentOutboundApi.updateTrackingNos({
      id: detail.data!.id!,
      trackingNos: trackingNosForm.value.trackingNos,
    });
    await load();
    trackingNosDialogVisible.value = false;
    Notifier.messageSuccess('快递单号已更新');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleOpenReceiveDialog = () => {
  receiveForm.value.confirmRemark = detail.data?.confirmRemark || '';
  receiveDialogVisible.value = true;
};

const handleReceive = async () => {
  await Notifier.messageConfirm('确定签收？');
  try {
    detail.startWriting();
    await sampleGarmentOutboundApi.receive({
      id: detail.data!.id!,
      confirmRemark: receiveForm.value.confirmRemark,
    });
    await load();
    receiveDialogVisible.value = false;
    Notifier.messageSuccess('已签收');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleClose = async () => {
  await Notifier.messageConfirm('确定关闭？');
  try {
    detail.startWriting();
    await sampleGarmentOutboundApi.close(detail.data!.id!);
    await load();
    Notifier.messageSuccess('已关闭');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确定删除？');
  try {
    detail.startWriting();
    await sampleGarmentOutboundApi.delete(detail.data!.id!);
    Notifier.messageSuccess('已删除');
    emit('deleted');
  } finally {
    detail.finishWriting();
  }
};

onMounted(load);
</script>