<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="单号">
          <el-input v-model.trim="gridParams.query.noKeyword" clearable placeholder="请输入单号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.SampleGarmentOutboundStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="create">新增</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="单号" width="150">
            <template #default="{ row }">
              <el-button type="primary" link @click="view(row)">{{ row.no }}</el-button>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentOutboundStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="出库数量" width="100" align="right">
            <template #default="{ row }">
              {{ calculateTotalQty(row.items) }}
            </template>
          </el-table-column>
          <el-table-column label="原因" prop="reason" min-width="200" show-overflow-tooltip />
          <el-table-column label="操作" width="230" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="success" link @click="submit(row)" v-if="SampleGarmentOutboundService.canSubmit(row)">提交</el-button>
              <el-button type="warning" link @click="withdraw(row)" v-if="SampleGarmentOutboundService.canWithdraw(row)">撤回</el-button>
              <el-button type="primary" link @click="showCompleteDialog(row)" v-if="SampleGarmentOutboundService.canComplete(row)">办结</el-button>
              <el-button type="success" link @click="showConfirmDialog(row)" v-if="SampleGarmentOutboundService.canConfirm(row)">签收确认</el-button>
              <el-button type="danger" link @click="deleteRow(row)" v-if="SampleGarmentOutboundService.canDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" :title="editor.data.id ? '编辑样衣出库单' : '创建样衣出库单'" width="1100px" height="600px">
      <app-editor-view :editor="editor">
        <template #buttons>
          <el-button-group>
            <el-button v-if="canEdit" :icon="Check" :loading="editor.isWriting" type="primary" @click="saveAll">保存</el-button>
            <el-button v-if="canSubmitInEditor" :icon="CircleCheck" :loading="editor.isWriting" type="success" @click="handleSubmitInEditor">提交</el-button>
            <el-button v-if="canWithdrawInEditor" :icon="RefreshLeft" :loading="editor.isWriting" type="warning" @click="handleWithdrawInEditor">撤回</el-button>
            <el-button v-if="canCompleteInEditor" :icon="Check" :loading="editor.isWriting" type="primary" @click="showCompleteDialogInEditor">办结</el-button>
            <el-button v-if="canConfirmInEditor" :icon="CircleCheck" :loading="editor.isWriting" type="success" @click="showConfirmDialogInEditor">签收确认</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="px-1">
            <el-form ref="formRef" :model="editor.data" label-width="8em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-3">
                  <el-form-item label="单号" v-if="editor.data.id">
                    <el-input v-model="editor.data.no" disabled />
                  </el-form-item>
                  <el-form-item label="状态" v-if="editor.data.id">
                    <app-dict-render :dictionary="SysDictionary.SampleGarmentOutboundStatus" :value="editor.data.status" />
                  </el-form-item>
                  <el-form-item label="快递号" v-if="editor.data.trackingNos">
                    <div class="tracking-nos-display">
                      <span v-for="(no, index) in editor.data.trackingNos.split(',')" :key="index" class="tracking-no-tag">
                        {{ no.trim() }}
                      </span>
                    </div>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-1">
                  <el-form-item label="原因" prop="reason">
                    <el-input v-if="canEdit" v-model="editor.data.reason" :rows="2" type="textarea" placeholder="请输入原因" maxlength="500" />
                    <span v-else class="whitespace-pre-wrap">{{ editor.data.reason || '-' }}</span>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-2" v-if="editor.data.completeTime || editor.data.confirmTime">
                  <el-form-item label="办结时间" v-if="editor.data.completeTime">
                    <span>{{ formatDateTime(editor.data.completeTime) }}</span>
                  </el-form-item>
                  <el-form-item label="签收时间" v-if="editor.data.confirmTime">
                    <span>{{ formatDateTime(editor.data.confirmTime) }}</span>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-1" v-if="editor.data.confirmRemark">
                  <el-form-item label="签收备注">
                    <span class="whitespace-pre-wrap">{{ editor.data.confirmRemark }}</span>
                  </el-form-item>
                </div>

                <el-divider content-position="left">出库明细</el-divider>
                <div class="flex justify-between items-center mb-2">
                  <span class="font-bold">出库明细</span>
                  <el-button-group v-if="canEdit">
                    <el-button v-if="isAnyEditing" :icon="Check" :loading="editor.isWriting" type="success" size="small" @click="saveAll">保存</el-button>
                    <el-button v-if="!isAnyEditing" :icon="Edit" type="primary" size="small" @click="startEditAll">编辑</el-button>
                    <el-button v-if="isAnyEditing" :icon="Back" type="warning" size="small" @click="cancelEdit">取消</el-button>
                    <el-button :icon="Plus" type="primary" size="small" @click="showStockSelectWindow">新增明细</el-button>
                  </el-button-group>
                </div>

                <el-table :data="editableItems" border height="320" row-key="id" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
                  <el-table-column label="款号" width="120">
                    <template #default="{ row }">
                      <span>{{ row.item.stock?.style?.styleNo || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="颜色" width="100">
                    <template #default="{ row }">
                      <span>{{ row.item.stock?.color || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="尺码" width="100">
                    <template #default="{ row }">
                      <span>{{ row.item.stock?.size || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="客户" width="150">
                    <template #default="{ row }">
                      <span>{{ row.item.stock?.customer?.shortName || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="样衣类型" width="120">
                    <template #default="{ row }">
                      <app-dict-render :dictionary="SysDictionary.SampleGarmentType" :value="row.item.stock?.sampleGarmentType" />
                    </template>
                  </el-table-column>

                  <el-table-column label="可出库数量" width="120" align="right">
                    <template #default="{ row }">
                      <span>{{ row.item.stock?.availableQty || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="出库数量" width="100" align="center">
                    <template #default="{ row }">
                      <rich-cell-editor v-if="canEdit" v-model="row.item.qty" :is-editing="row.isEditing" type="number" :precision="0" :max="row.item.stock?.availableQty" @change="markChanged(row)" />
                      <span v-else>{{ row.item.qty || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="操作" width="150" align="center" fixed="right" v-if="canEdit">
                    <template #default="{ row }">
                      <app-array-editor-state :item="row" />
                      <el-button-group>
                        <el-button :disabled="row.isEditing" type="primary" link @click="startEdit(row)">编辑</el-button>
                        <el-button v-if="!row.isDeleted" type="danger" link @click="markDeleted(row)">删除</el-button>
                      </el-button-group>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>

    <sample-garment-stock-select-window v-model="stockSelectWindowVisible" :exclude-stock-ids="excludeStockIds" @change="handleStockSelected" />
    <sample-garment-outbound-complete-dialog v-model="completeDialogVisible" :outbound-id="completeOutboundId" :items="completeItems" @success="handleCompleteSuccess" />
    <sample-garment-outbound-confirm-dialog v-model="confirmDialogVisible" :outbound-id="confirmOutboundId" @success="handleConfirmSuccess" />
  </app-page>
</template>

<script lang="ts" setup>
import { useTemplateRef, computed, ref } from 'vue';
import { Plus, Search, RefreshLeft, Check, Close, CircleCheck, Back, Edit } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { useArrayEditor, EditableItem } from '@/framework/util/useArrayEditor';
import { sampleGarmentOutboundApi } from '@/application/api/sampleGarmentApi.ts';
import type { SampleGarmentOutboundDto, SampleGarmentOutboundItemDto } from '@/application/model/dto/SampleGarmentDto.ts';
import type { SampleGarmentOutboundQuery } from '@/application/api/sampleGarmentApi.ts';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import SampleGarmentOutboundService from '@/application/service/SampleGarmentOutboundService.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import SampleGarmentStockSelectWindow from '@/application/view/support/select/SampleGarmentStockSelectWindow.vue';
import SampleGarmentOutboundCompleteDialog from '@/application/view/domain/stock/components/SampleGarmentOutboundCompleteDialog.vue';
import SampleGarmentOutboundConfirmDialog from '@/application/view/domain/stock/components/SampleGarmentOutboundConfirmDialog.vue';

const grid = useDataGrid<SampleGarmentOutboundDto>();
const gridParams = useDataGridParams<SampleGarmentOutboundQuery>({});
const editor = useDataEditor<SampleGarmentOutboundDto>();
const formRef = useTemplateRef<FormInstance>('formRef');

const { markChanged, markDeleted, startEdit, startEditAll, addItem, getChangedItems, merge, restore, editableItems, initial, isAnyEditing, isAnyChange } = useArrayEditor<SampleGarmentOutboundItemDto>([]);

const completeDialogVisible = ref(false);
const completeOutboundId = ref<number | undefined>(undefined);
const completeItems = ref<SampleGarmentOutboundItemDto[]>([]);

const confirmDialogVisible = ref(false);
const confirmOutboundId = ref<number | undefined>(undefined);

const stockSelectWindowVisible = ref(false);

const excludeStockIds = computed(() => {
  return editableItems
    .map((row) => row.item.stockId)
    .filter((id) => id && id > 0) as number[];
});

const canEdit = computed(() => SampleGarmentOutboundService.canEdit(editor.data));
const canSubmitInEditor = computed(() => SampleGarmentOutboundService.canSubmit(editor.data));
const canWithdrawInEditor = computed(() => SampleGarmentOutboundService.canWithdraw(editor.data));
const canCompleteInEditor = computed(() => SampleGarmentOutboundService.canComplete(editor.data));
const canConfirmInEditor = computed(() => SampleGarmentOutboundService.canConfirm(editor.data));

const formatDateTime = (dateTime: string) => {
  return new Date(dateTime).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  });
};

const calculateTotalQty = (items?: SampleGarmentOutboundItemDto[]) => {
  if (!items || items.length === 0) return 0;
  return items.reduce((sum, item) => sum + (item.qty || 0), 0);
};

const create = () => {
  initial([]);
  editor.edit({ reason: '', items: [], status: 'DRAFT' });
};

const view = async (row: SampleGarmentOutboundDto) => {
  if (!row.id) {
    Notifier.messageError('出库单ID不存在');
    return;
  }
  editor.open();
  try {
    const detail = await sampleGarmentOutboundApi.getById(row.id);
    editor.edit(detail);
    initial(detail.items || []);
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const showStockSelectWindow = () => {
  stockSelectWindowVisible.value = true;
};

const handleStockSelected = (stocks: StockDto[]) => {
  stocks.forEach((stock) => {
    addItem({
      stockId: stock.id!,
      stock: stock,
      qty: 0,
    });
  });
};

const getRowClass = ({ row }: { row: EditableItem<SampleGarmentOutboundItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

const handleRowDblClick = (row: EditableItem<SampleGarmentOutboundItemDto>) => {
  if (canEdit.value && !row.isEditing) {
    startEdit(row);
  }
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对出库明细有更改未保存，您确认要取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  try {
    editor.startWriting();
    
    const itemsToSave = editableItems.filter(row => !row.isDeleted);
    
    if (itemsToSave.length === 0) {
      Notifier.messageError('出库明细不能为空，请至少添加一条明细');
      editor.finishWriting();
      return;
    }
    
    const stockMap = new Map<number, any>();
    itemsToSave.forEach((row) => {
      if (row.item.stockId && row.item.stock) {
        stockMap.set(row.item.stockId, row.item.stock);
      }
    });
    
    const items = itemsToSave.map((row) => ({
      id: row.item.id,
      stockId: row.item.stockId!,
      qty: row.item.qty!,
    }));
    
    const command = {
      id: editor.data.id,
      reason: editor.data.reason,
      items,
    };
    const saved = await sampleGarmentOutboundApi.save(command);
    
    const mergedItems = (saved.items || []).map((item) => {
      if (item.stockId && stockMap.has(item.stockId) && !item.stock) {
        item.stock = stockMap.get(item.stockId);
      }
      return item;
    });
    
    initial(mergedItems);
    editor.merge(saved);
    editor.addSuccess('保存成功');
    query();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存失败:', e);
      editor.addError(e as Error);
    }
  } finally {
    editor.finishWriting();
  }
};

const handleSubmitInEditor = async () => {
  if (!editor.data.id) {
    Notifier.messageError('出库单ID不存在，请先保存');
    return;
  }
  try {
    await Notifier.messageConfirm('确认提交该出库单吗？');
    editor.startWriting();
    await sampleGarmentOutboundApi.submit(editor.data.id);
    const detail = await sampleGarmentOutboundApi.getById(editor.data.id);
    editor.edit(detail);
    initial(detail.items || []);
    editor.addSuccess('提交成功');
    query();
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '提交失败');
    }
  } finally {
    editor.finishWriting();
  }
};

const handleWithdrawInEditor = async () => {
  if (!editor.data.id) {
    Notifier.messageError('出库单ID不存在，请先保存');
    return;
  }
  try {
    await Notifier.messageConfirm('确认撤回该出库单吗？');
    editor.startWriting();
    await sampleGarmentOutboundApi.withdraw(editor.data.id);
    const detail = await sampleGarmentOutboundApi.getById(editor.data.id);
    editor.edit(detail);
    initial(detail.items || []);
    editor.addSuccess('撤回成功');
    query();
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '撤回失败');
    }
  } finally {
    editor.finishWriting();
  }
};

const showCompleteDialogInEditor = () => {
  if (!editor.data.id) {
    Notifier.messageError('出库单ID不存在，请先保存');
    return;
  }
  completeOutboundId.value = editor.data.id;
  completeItems.value = editableItems.map((row: EditableItem<SampleGarmentOutboundItemDto>) => row.item);
  completeDialogVisible.value = true;
};

const showConfirmDialogInEditor = () => {
  if (!editor.data.id) {
    Notifier.messageError('出库单ID不存在，请先保存');
    return;
  }
  confirmOutboundId.value = editor.data.id;
  confirmDialogVisible.value = true;
};

const showCompleteDialog = (row: SampleGarmentOutboundDto) => {
  if (!row.id) {
    Notifier.messageError('出库单ID不存在');
    return;
  }
  completeOutboundId.value = row.id;
  completeItems.value = row.items || [];
  completeDialogVisible.value = true;
};

const showConfirmDialog = (row: SampleGarmentOutboundDto) => {
  if (!row.id) {
    Notifier.messageError('出库单ID不存在');
    return;
  }
  confirmOutboundId.value = row.id;
  confirmDialogVisible.value = true;
};

const handleCompleteSuccess = () => {
  completeDialogVisible.value = false;
  if (editor.data.id) {
    const detail = sampleGarmentOutboundApi.getById(editor.data.id);
    detail.then((d) => {
      editor.edit(d);
      initial(d.items || []);
    });
  }
  query();
};

const handleConfirmSuccess = () => {
  confirmDialogVisible.value = false;
  if (editor.data.id) {
    const detail = sampleGarmentOutboundApi.getById(editor.data.id);
    detail.then((d) => {
      editor.edit(d);
      initial(d.items || []);
    });
  }
  query();
};

const submit = async (row: SampleGarmentOutboundDto) => {
  if (!row.id) {
    Notifier.messageError('出库单ID不存在');
    return;
  }
  try {
    await Notifier.messageConfirm('确认提交该出库单吗？');
    await sampleGarmentOutboundApi.submit(row.id);
    Notifier.notifySuccess('提交成功');
    query();
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '提交失败');
    }
  }
};

const withdraw = async (row: SampleGarmentOutboundDto) => {
  if (!row.id) {
    Notifier.messageError('出库单ID不存在');
    return;
  }
  try {
    await Notifier.messageConfirm('确认撤回该出库单吗？');
    await sampleGarmentOutboundApi.withdraw(row.id);
    Notifier.notifySuccess('撤回成功');
    query();
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '撤回失败');
    }
  }
};

const deleteRow = async (row: SampleGarmentOutboundDto) => {
  if (!row.id) {
    Notifier.messageError('出库单ID不存在');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该出库单吗？');
    await sampleGarmentOutboundApi.delete(row.id);
    Notifier.notifySuccess('删除成功');
    query();
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '删除失败');
    }
  }
};

const query = async (reset = false) => {
  try {
    reset && gridParams.reset();
    grid.startLoading();
    const result = await sampleGarmentOutboundApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败');
  } finally {
    grid.finishLoading();
  }
};

query();
</script>

<style scoped>
.tracking-nos-display {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tracking-no-tag {
  padding: 4px 12px;
  background: #f0f9ff;
  border: 1px solid #3b82f6;
  border-radius: 4px;
  color: #1e40af;
  font-size: 13px;
  font-weight: 500;
}
</style>
