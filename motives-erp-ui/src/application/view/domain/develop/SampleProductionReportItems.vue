<template>
  <app-panel title="报产列表">
    <template #buttons>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll">保存</el-button>
      <el-button v-if="!isAnyEditing && SampleProductionScheduleService.canReport(schedule)" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit">取消</el-button>
      <el-button v-if="SampleProductionScheduleService.canReport(schedule)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addNew">添加</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无报产" @row-dblclick="handleRowDblClick">
        <el-table-column label="#" type="index" width="50" />
        <el-table-column v-slot="{ row }" label="日期" width="160">
          <el-date-picker v-if="row.isEditing && SampleProductionScheduleService.canReport(schedule)" v-model="row.item.reportDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" placeholder="选择日期" style="width: 100%" type="date" />
          <span v-else>{{ row.item.reportDate ? utils.formatter.date(row.item.reportDate, SystemConsts.format_date) : '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{ row }" align="right" label="数量" prop="item.quantity" width="120">
          <rich-cell-editor v-model="row.item.quantity" :is-editing="row.isEditing && SampleProductionScheduleService.canReport(schedule)" :precision="0" type="number" @change="markChanged(row)" />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="备注" min-width="200" prop="item.remark">
          <rich-cell-editor v-model="row.item.remark" :is-editing="row.isEditing && SampleProductionScheduleService.canReport(schedule)" @change="markChanged(row)" />
        </el-table-column>
        <el-table-column v-slot="{ row, $index }" align="center" fixed="right" label="操作" width="160">
          <app-array-editor-state :item="row" />
          <el-button-group>
            <el-button :disabled="row.isEditing || !SampleProductionScheduleService.canReport(schedule)" :icon="Edit" type="primary" @click="startEdit(row)" />
            <el-button :disabled="!SampleProductionScheduleService.canReport(schedule)" :icon="CopyDocument" type="primary" @click="copyOne($index, row.item)" />
            <el-button :disabled="!SampleProductionScheduleService.canReport(schedule)" :icon="Delete" type="warning" @click="markDeleted(row)" />
          </el-button-group>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, watch } from 'vue';
import { Back, Check, CopyDocument, Delete, Edit, Plus } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import sampleProductionReportApi from '@/application/api/sampleProductionReportApi.ts';
import type { SampleProductionReportDto } from '@/application/model/dto/SampleProductionReportDto';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import XEUtils from 'xe-utils/ctor';
import SampleProductionScheduleService from '@/application/service/SampleProductionScheduleService.ts';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import { SystemConsts } from '@/application/common/SystemConsts';
import utils from '@/framework/util/Utils.ts';
import type { SampleProductionScheduleDto } from '@/application/model/dto/SampleProductionScheduleDto';

const props = defineProps<{ schedule: SampleProductionScheduleDto; scheduleId: number; items?: SampleProductionReportDto[] }>();
const loading = useLoading();
const emits = defineEmits(['saved']);

const { markChanged, markDeleted, startEdit, startEditAll, addItem, insertItem, getChangedItems, merge, restore, editableItems, isAnyEditing, isAnyChange, initial } = useArrayEditor<SampleProductionReportDto>(computed(() => props.items ?? []));

watch(
  () => props.items,
  val => initial(val ?? []),
  { immediate: false },
);

const cancelEdit = async () => {
  if (isAnyChange.value) await Notifier.messageConfirm('您对报产列表有更改未保存，确认取消编辑吗？');
  restore();
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();
    for (const id of deleted.filter(r => r.id).map(r => r.id!)) {
      await sampleProductionReportApi.delete(id);
    }
    for (const item of changed) {
      await sampleProductionReportApi.save({ ...item, sampleProductionScheduleId: props.scheduleId });
    }
    emits('saved');
    merge();
    Notifier.messageSuccess('报产已保存');
  } catch (e) {
    Notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};

const addNew = () => addItem({ sampleProductionScheduleId: props.scheduleId, reportDate: XEUtils.toDateString(new Date(), SystemConsts.format_date), quantity: undefined, remark: '' } as SampleProductionReportDto);

const copyOne = (idx: number, from: SampleProductionReportDto) => {
  const cloned = XEUtils.clone(from, true) as SampleProductionReportDto;
  delete cloned.id;
  delete cloned.version;
  insertItem(idx + 1, cloned);
};

const handleRowDblClick = (row: EditableItem<SampleProductionReportDto>) => {
  if (SampleProductionScheduleService.canReport(props.schedule) && !row.isEditing) startEdit(row);
};

const getRowClass = ({ row }: { row: EditableItem<SampleProductionReportDto> }) => (row.isDeleted ? 'text-gray-300 line-through' : '');
</script>
