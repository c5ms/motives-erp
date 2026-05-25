<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '样衣借出单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.warehouse?.shortName || '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.borrower || '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="借样对象">
          <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowTarget" :value="detail.data?.borrowTarget" />
        </hero-stat>
        <hero-stat label="借出数量">
          {{ detail.data?.borrowQty || 0 }}
        </hero-stat>
        <hero-stat label="归还数量">
          {{ detail.data?.returnedQty || 0 }}
        </hero-stat>
        <hero-stat label="丢失数量">
          {{ detail.data?.lostQty || 0 }}
        </hero-stat>
        <hero-stat label="未归还数量">
          {{ detail.data?.unreturnedQty || 0 }}
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canSubmit" :icon="Upload" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!canApprove" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleApprove">审核通过</el-button>
        <el-button :disabled="!canReturn" :icon="RefreshLeft" :loading="detail.isWriting" type="primary" @click="handleOpenReturnDialog">归还</el-button>
        <el-button :disabled="!canLost" :icon="Warning" :loading="detail.isWriting" type="warning" @click="handleOpenLostDialog">丢失</el-button>
        <el-button :disabled="!canRecover" :icon="CircleCheck" :loading="detail.isWriting" type="success" @click="handleOpenRecoverDialog">找回</el-button>
        <el-button :disabled="!canComplete" :icon="CircleCheck" :loading="detail.isWriting" type="success" @click="handleComplete">办结</el-button>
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
            <el-form-item :rules="[{required:true}]" label="借样对象" prop="borrowTarget">
              <app-dict-select v-model="detail.data!.borrowTarget" :dictionary="SysDictionary.SampleGarmentBorrowTarget" placeholder="请选择借样对象" @change="handleBorrowTargetChange" />
            </el-form-item>
            <el-form-item v-if="detail.data?.borrowTarget === 'CUSTOMER'" :rules="[{required:true}]" label="客户" prop="customerId">
              <customer-select-v2 v-model="detail.data!.customerId" v-model:customer="detail.data!.customer" />
            </el-form-item>
            <el-form-item v-if="detail.data?.borrowTarget === 'FACTORY'" :rules="[{required:true}]" label="工厂" prop="factoryId">
              <factory-select-v2 v-model="detail.data!.factoryId" v-model:factory="detail.data!.factory" />
            </el-form-item>
            <el-form-item v-if="detail.data?.borrowTarget === 'SUPPLIER'" :rules="[{required:true}]" label="供应商" prop="supplierId">
              <supplier-select-v2 v-model="detail.data!.supplierId" v-model:supplier="detail.data!.supplier" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="借用人" prop="borrower">
              <el-input v-model.trim="detail.data!.borrower" clearable maxlength="100" placeholder="请输入借用人" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="借样日期" prop="borrowDate">
              <el-date-picker v-model="detail.data!.borrowDate" placeholder="请选择借样日期" type="date" value-format="YYYY-MM-DD" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="归还期限" prop="returnDueDate">
              <el-date-picker v-model="detail.data!.returnDueDate" placeholder="请选择归还期限" type="date" value-format="YYYY-MM-DD" />
            </el-form-item>
            <el-form-item label="借样原因" prop="reason" class="col-span-2">
              <el-input v-model.trim="detail.data!.reason" clearable maxlength="500" placeholder="请输入借样原因" />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <app-panel :icon="Document" title="借出明细">
        <template #buttons>
          <el-button-group v-if="canEdit">
            <el-button v-if="!isAnyEditing" :icon="Edit" type="primary" size="small" @click="startEditAll">编辑</el-button>
            <el-button v-if="isAnyEditing" :icon="Check" :loading="detail.isWriting" type="success" size="small" @click="handleSaveLines">保存明细</el-button>
            <el-button v-if="isAnyEditing" :icon="Close" type="warning" size="small" @click="cancelEditLines">取消</el-button>
            <el-button :icon="Plus" type="primary" size="small" @click="handleAddLine">新增明细</el-button>
          </el-button-group>
        </template>

        <el-table :data="editableItems" border height="300" row-key="id" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
          <el-table-column label="库存编号" width="150">
            <template #default="{ row }">
              {{ row.item.stock?.no || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="款号" width="150">
            <template #default="{ row }">
              {{ row.item.stock?.styleNo || '-' }}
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
          <el-table-column label="借出数量" width="120" align="right">
            <template #default="{ row }">
              <rich-cell-editor v-if="canEdit" v-model="row.item.borrowQty" :is-editing="row.isEditing" type="number" :precision="0" :min="1" @change="markChanged(row)" />
              <span v-else>{{ row.item.borrowQty || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="已归还数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.item.returnedQty || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="已丢失数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.item.lostQty || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="未归还数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.item.unreturnedQty || 0 }}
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

      <app-panel :icon="Document" title="操作记录">
        <el-table :data="records" border height="200" row-key="id">
          <el-table-column label="操作类型" width="120" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowRecordType" :value="row.operationType" />
            </template>
          </el-table-column>
          <el-table-column label="数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.qty || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="200">
            <template #default="{ row }">
              {{ row.remark || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作人" width="120">
            <template #default="{ row }">
              {{ row.operatorName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作时间" width="160">
            <template #default="{ row }">
              {{ row.operationTime || '-' }}
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <sample-garment-borrow-return-dialog
      ref="returnDialogRef"
      :borrow-id="detail.data?.id"
      :lines="detail.data?.lines"
      @success="handleOperationSuccess" />

    <sample-garment-borrow-lost-dialog
      ref="lostDialogRef"
      :borrow-id="detail.data?.id"
      :lines="detail.data?.lines"
      @success="handleOperationSuccess" />

    <sample-garment-borrow-recover-dialog
      ref="recoverDialogRef"
      :records="records"
      @success="handleOperationSuccess" />

    <sample-garment-stock-select-window
      v-model="stockSelectVisible"
      :exclude-stock-ids="existingStockIds"
      @change="handleStockSelect" />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, CircleCheck, Delete, Document, Edit, Lock, Plus, RefreshLeft, Upload, Warning } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import useDataDetail from '@/framework/util/useDataDetail';
import { useArrayEditor, type EditableItem } from '@/framework/util/useArrayEditor';
import Notifier from '@/framework/util/Notifier';
import SysDictionary from '@/application/dictionary/SysDictionary';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentBorrowApi';
import { sampleGarmentBorrowRecordApi } from '@/application/api/sampleGarmentBorrowRecordApi';
import SampleGarmentBorrowService from '@/application/service/SampleGarmentBorrowService';
import type { SampleGarmentBorrowDto, SampleGarmentBorrowLineDto } from '@/application/model/dto/SampleGarmentBorrowDto';
import type { SampleGarmentBorrowRecordDto } from '@/application/model/dto/SampleGarmentBorrowRecordDto';
import type { StockDto } from '@/application/model/dto/StockDto';
import WarehouseSelectV2 from '@/application/view/support/select/WarehouseSelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import SampleGarmentStockSelectWindow from '@/application/view/support/select/SampleGarmentStockSelectWindow.vue';
import SampleGarmentBorrowReturnDialog from './SampleGarmentBorrowReturnDialog.vue';
import SampleGarmentBorrowLostDialog from './SampleGarmentBorrowLostDialog.vue';
import SampleGarmentBorrowRecoverDialog from './SampleGarmentBorrowRecoverDialog.vue';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: []; saved: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<SampleGarmentBorrowDto>();
const records = ref<SampleGarmentBorrowRecordDto[]>([]);
const stockSelectVisible = ref(false);
const returnDialogRef = ref<InstanceType<typeof SampleGarmentBorrowReturnDialog>>();
const lostDialogRef = ref<InstanceType<typeof SampleGarmentBorrowLostDialog>>();
const recoverDialogRef = ref<InstanceType<typeof SampleGarmentBorrowRecoverDialog>>();

const { markChanged, markDeleted, startEdit, startEditAll, addItem, getChangedItems, merge, restore, editableItems, initial, isAnyEditing, isAnyChange } = useArrayEditor<SampleGarmentBorrowLineDto>([]);

const canEdit = computed(() => SampleGarmentBorrowService.canEdit(detail.data));
const canDelete = computed(() => SampleGarmentBorrowService.canDelete(detail.data));
const canSubmit = computed(() => SampleGarmentBorrowService.canSubmit(detail.data));
const canApprove = computed(() => SampleGarmentBorrowService.canApprove(detail.data));
const canComplete = computed(() => SampleGarmentBorrowService.canComplete(detail.data));
const canClose = computed(() => SampleGarmentBorrowService.canClose(detail.data));
const canReturn = computed(() => SampleGarmentBorrowService.canReturn(detail.data));
const canLost = computed(() => SampleGarmentBorrowService.canLost(detail.data));
const canRecover = computed(() => {
  if (!detail.data?.id) return false;
  return detail.data.status === 'EFFECTIVE' && (detail.data.lostQty || 0) > 0;
});

const existingStockIds = computed(() => {
  return editableItems
    .filter((r: EditableItem<SampleGarmentBorrowLineDto>) => !r.isDeleted && r.item.stockId)
    .map((r: EditableItem<SampleGarmentBorrowLineDto>) => r.item.stockId!);
});

const getRowClass = ({ row }: { row: EditableItem<SampleGarmentBorrowLineDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

const handleRowDblClick = (row: EditableItem<SampleGarmentBorrowLineDto>) => {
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
      borrowQty: 1,
      returnedQty: 0,
      lostQty: 0,
      unreturnedQty: 1,
    });
  }
};

const cancelEditLines = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('有未保存的更改，确定取消？');
  }
  restore();
};

const handleBorrowTargetChange = () => {
  if (!detail.data) return;
  detail.data.customerId = undefined;
  detail.data.customer = undefined;
  detail.data.factoryId = undefined;
  detail.data.factory = undefined;
  detail.data.supplierId = undefined;
  detail.data.supplier = undefined;
};

const load = async () => {
  try {
    detail.startLoading();
    const data = await sampleGarmentBorrowApi.getById(props.id);
    detail.load(data);
    initial(data.lines || []);
    await loadRecords();
  } finally {
    detail.finishLoading();
  }
};

const loadRecords = async () => {
  try {
    const result = await sampleGarmentBorrowRecordApi.query({ borrowId: props.id }, { page: 1, size: 1000 });
    records.value = result.items || [];
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await sampleGarmentBorrowApi.update({
      id: detail.data!.id,
      borrowTarget: detail.data!.borrowTarget!,
      warehouseId: detail.data!.warehouseId!,
      customerId: detail.data!.customerId,
      factoryId: detail.data!.factoryId,
      supplierId: detail.data!.supplierId,
      borrower: detail.data!.borrower!,
      borrowDate: detail.data!.borrowDate!,
      reason: detail.data!.reason,
      returnDueDate: detail.data!.returnDueDate!,
      items: editableItems.filter((r: EditableItem<SampleGarmentBorrowLineDto>) => !r.isDeleted).map((r: EditableItem<SampleGarmentBorrowLineDto>) => ({
        id: r.item.id,
        stockId: r.item.stockId!,
        borrowQty: r.item.borrowQty!,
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
    const saved = await sampleGarmentBorrowApi.update({
      id: detail.data!.id,
      borrowTarget: detail.data!.borrowTarget!,
      warehouseId: detail.data!.warehouseId!,
      customerId: detail.data!.customerId,
      factoryId: detail.data!.factoryId,
      supplierId: detail.data!.supplierId,
      borrower: detail.data!.borrower!,
      borrowDate: detail.data!.borrowDate!,
      reason: detail.data!.reason,
      returnDueDate: detail.data!.returnDueDate!,
      items: editableItems.filter((r: EditableItem<SampleGarmentBorrowLineDto>) => !r.isDeleted).map((r: EditableItem<SampleGarmentBorrowLineDto>) => ({
        id: r.item.id,
        stockId: r.item.stockId!,
        borrowQty: r.item.borrowQty!,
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
    await sampleGarmentBorrowApi.submit(detail.data!.id!);
    await load();
    Notifier.messageSuccess('已提交');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleApprove = async () => {
  await Notifier.messageConfirm('确定审核通过？');
  try {
    detail.startWriting();
    await sampleGarmentBorrowApi.approve(detail.data!.id!);
    await load();
    Notifier.messageSuccess('已审核通过');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleOpenReturnDialog = () => {
  returnDialogRef.value?.open();
};

const handleOpenLostDialog = () => {
  lostDialogRef.value?.open();
};

const handleOpenRecoverDialog = () => {
  recoverDialogRef.value?.open();
};

const handleOperationSuccess = async () => {
  await load();
  emit('saved');
};

const handleComplete = async () => {
  await Notifier.messageConfirm('确定办结？');
  try {
    detail.startWriting();
    await sampleGarmentBorrowApi.complete(detail.data!.id!);
    await load();
    Notifier.messageSuccess('已办结');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleClose = async () => {
  await Notifier.messageConfirm('确定关闭？');
  try {
    detail.startWriting();
    await sampleGarmentBorrowApi.close(detail.data!.id!);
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
    await sampleGarmentBorrowApi.delete(detail.data!.id!);
    Notifier.messageSuccess('已删除');
    emit('deleted');
  } finally {
    detail.finishWriting();
  }
};

onMounted(load);
</script>
