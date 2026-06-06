<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '样衣入库单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.style?.bulkStyleNo || '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.customer?.shortName || '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.warehouse?.shortName || '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.SampleGarmentInboundStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="来源">
          <app-dict-render :dictionary="SysDictionary.SampleGarmentSource" :value="detail.data?.source" />
        </hero-stat>
        <hero-stat label="入库数量">
          {{ calculateTotalQty(detail.data?.lines) }}
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canSubmit" :icon="Upload" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!canWithdraw" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleWithdraw">撤回</el-button>
        <el-button :disabled="!canApprove" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleApprove">审核通过</el-button>
        <el-button :disabled="!canReject" :icon="Close" :loading="detail.isWriting" type="danger" @click="handleReject">审核拒绝</el-button>
        <el-button :disabled="!canComplete" :icon="CircleCheck" :loading="detail.isWriting" type="success" @click="handleOpenCompleteDialog">办结</el-button>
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
            <el-form-item label="来源">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentSource" :value="detail.data?.source" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="款式" prop="styleId">
              <style-select-v2 v-model="detail.data!.styleId" v-model:style="detail.data!.style" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="客户" prop="customerId">
              <customer-select-v2 v-model="detail.data!.customerId" v-model:customer="detail.data!.customer" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="仓库" prop="warehouseId">
              <warehouse-select-v2 v-model="detail.data!.warehouseId" v-model:warehouse="detail.data!.warehouse" />
            </el-form-item>
            <el-form-item label="备注" prop="remark" class="col-span-2">
              <el-input v-model.trim="detail.data!.remark" clearable maxlength="500" placeholder="请输入备注" />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <app-panel :icon="Document" title="入库明细">
        <template #buttons>
          <el-button-group v-if="canEdit">
            <el-button v-if="!isAnyEditing" :icon="Edit" type="primary" size="small" @click="startEditAll">编辑</el-button>
            <el-button v-if="isAnyEditing" :icon="Check" :loading="detail.isWriting" type="success" size="small" @click="handleSaveLines">保存明细</el-button>
            <el-button v-if="isAnyEditing" :icon="Close" type="warning" size="small" @click="cancelEditLines">取消</el-button>
            <el-button :icon="Plus" type="primary" size="small" @click="handleAddLine">新增明细</el-button>
          </el-button-group>
        </template>

        <el-table :data="editableItems" border height="300" row-key="id" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
          <el-table-column label="颜色" width="120">
            <template #default="{ row }">
              <rich-cell-editor v-if="canEdit" v-model="row.item.color" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
              <span v-else>{{ row.item.color || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="尺码" width="120">
            <template #default="{ row }">
              <rich-cell-editor v-if="canEdit" v-model="row.item.size" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
              <span v-else>{{ row.item.size || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="成分" min-width="150">
            <template #default="{ row }">
              <rich-cell-editor v-if="canEdit" v-model="row.item.composition" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
              <span v-else>{{ row.item.composition || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="120" align="right">
            <template #default="{ row }">
              <rich-cell-editor v-if="canEdit" v-model="row.item.qty" :is-editing="row.isEditing" type="number" :precision="0" :min="1" @change="markChanged(row)" />
              <span v-else>{{ row.item.qty || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120" align="right">
            <template #default="{ row }">
              <rich-cell-editor v-if="canEdit" v-model="row.item.unitPrice" :is-editing="row.isEditing" type="number" :precision="2" :min="0" @change="markChanged(row)" />
              <span v-else>{{ utils.formatter.money(row.item.unitPrice) }}</span>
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

    <sample-garment-inbound-complete-dialog
      ref="completeDialogRef"
      :inbound-id="detail.data?.id"
      :lines="completeDialogLines"
      @success="handleCompleteSuccess" />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef, watch } from 'vue';
import { Check, Close, CircleCheck, Delete, Document, Edit, Lock, Plus, RefreshLeft, Upload } from '@element-plus/icons-vue';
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
import utils from '@/framework/util/Utils';
import SysDictionary from '@/application/dictionary/SysDictionary';
import { sampleGarmentInboundApi } from '@/application/api/sampleGarmentInboundApi';
import SampleGarmentInboundService from '@/application/service/SampleGarmentInboundService';
import type { SampleGarmentInboundDto, SampleGarmentInboundLineDto } from '@/application/model/dto/SampleGarmentInboundDto';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import WarehouseSelectV2 from '@/application/view/support/select/WarehouseSelectV2.vue';
import SampleGarmentInboundCompleteDialog from './SampleGarmentInboundCompleteDialog.vue';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: []; saved: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<SampleGarmentInboundDto>();
const completeDialogRef = ref<InstanceType<typeof SampleGarmentInboundCompleteDialog>>();
const completeDialogLines = ref<SampleGarmentInboundLineDto[]>([]);

const { markChanged, markDeleted, startEdit, startEditAll, addItem, getChangedItems, merge, restore, editableItems, initial, isAnyEditing, isAnyChange } = useArrayEditor<SampleGarmentInboundLineDto>([]);

const canEdit = computed(() => SampleGarmentInboundService.canEdit(detail.data));
const canDelete = computed(() => SampleGarmentInboundService.canDelete(detail.data));
const canSubmit = computed(() => SampleGarmentInboundService.canSubmit(detail.data));
const canWithdraw = computed(() => SampleGarmentInboundService.canWithdraw(detail.data));
const canApprove = computed(() => SampleGarmentInboundService.canApprove(detail.data));
const canReject = computed(() => SampleGarmentInboundService.canReject(detail.data));
const canComplete = computed(() => SampleGarmentInboundService.canComplete(detail.data));
const canClose = computed(() => SampleGarmentInboundService.canClose(detail.data));

const calculateTotalQty = (lines?: SampleGarmentInboundLineDto[]) => {
  if (!lines || lines.length === 0) return 0;
  return lines.reduce((sum, line) => sum + (line.qty || 0), 0);
};

const getRowClass = ({ row }: { row: EditableItem<SampleGarmentInboundLineDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

const handleRowDblClick = (row: EditableItem<SampleGarmentInboundLineDto>) => {
  if (canEdit.value && !row.isEditing) {
    startEdit(row);
  }
};

const handleAddLine = () => {
  addItem({ color: '', size: '', composition: '', qty: 1, unitPrice: 0 });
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
    const data = await sampleGarmentInboundApi.getById(props.id);
    detail.load(data);
    initial(data.lines || []);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await sampleGarmentInboundApi.save({
      id: detail.data!.id,
      source: detail.data!.source!,
      customerId: detail.data!.customerId!,
      styleId: detail.data!.styleId!,
      warehouseId: detail.data!.warehouseId!,
      remark: detail.data!.remark,
      items: editableItems.filter((r: EditableItem<SampleGarmentInboundLineDto>) => !r.isDeleted).map((r: EditableItem<SampleGarmentInboundLineDto>) => ({
        id: r.item.id,
        color: r.item.color || '',
        size: r.item.size || '',
        composition: r.item.composition,
        qty: r.item.qty!,
        unitPrice: r.item.unitPrice,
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
    const saved = await sampleGarmentInboundApi.save({
      id: detail.data!.id,
      source: detail.data!.source!,
      customerId: detail.data!.customerId!,
      styleId: detail.data!.styleId!,
      warehouseId: detail.data!.warehouseId!,
      remark: detail.data!.remark,
      items: editableItems.filter((r: EditableItem<SampleGarmentInboundLineDto>) => !r.isDeleted).map((r: EditableItem<SampleGarmentInboundLineDto>) => ({
        id: r.item.id,
        color: r.item.color || '',
        size: r.item.size || '',
        composition: r.item.composition,
        qty: r.item.qty!,
        unitPrice: r.item.unitPrice,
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
    await sampleGarmentInboundApi.submit(detail.data!.id!);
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
    const saved = await sampleGarmentInboundApi.withdraw(detail.data!.id!);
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
    await sampleGarmentInboundApi.approve(detail.data!.id!);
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
    await sampleGarmentInboundApi.reject(detail.data!.id!);
    await load();
    Notifier.messageSuccess('已审核拒绝');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleOpenCompleteDialog = () => {
  completeDialogLines.value = editableItems.map((r: EditableItem<SampleGarmentInboundLineDto>) => r.item);
  completeDialogRef.value?.open();
};

const handleCompleteSuccess = async () => {
  await load();
  Notifier.messageSuccess('已办结');
  emit('saved');
};

const handleClose = async () => {
  await Notifier.messageConfirm('确定关闭？');
  try {
    detail.startWriting();
    await sampleGarmentInboundApi.close(detail.data!.id!);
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
    await sampleGarmentInboundApi.delete(detail.data!.id!);
    Notifier.messageSuccess('已删除');
    emit('deleted');
  } finally {
    detail.finishWriting();
  }
};

onMounted(load);
</script>