<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="单号">
          <el-input v-model.trim="gridParams.query.noKeyword" clearable placeholder="请输入单号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.SampleGarmentInboundStatus" clearable placeholder="全部" />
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
              <app-dict-render :dictionary="SysDictionary.SampleGarmentInboundStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="仓库" prop="warehouse.name" width="150" show-overflow-tooltip />
          <el-table-column label="明细数量" width="100" align="center">
            <template #default="{ row }">
              {{ row.items?.length || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="reason" min-width="200" show-overflow-tooltip />
          <el-table-column label="操作" width="150" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="success" link @click="submit(row)" v-if="row.status === 'DRAFT'">提交</el-button>
              <el-button type="warning" link @click="withdraw(row)" v-if="row.status === 'SUBMITTED'">撤回</el-button>
              <el-button type="primary" link @click="showCompleteDialog(row)" v-if="row.status === 'SUBMITTED'">办结</el-button>
              <el-button type="danger" link @click="deleteRow(row)" v-if="row.status === 'DRAFT'">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" :title="editor.data.id ? '编辑样衣入库单' : '创建样衣入库单'" width="1100px" height="600px">
      <app-editor-view :editor="editor">
        <template #buttons>
          <el-button-group>
            <el-button v-if="canEdit" :icon="Check" :loading="editor.isWriting" type="primary" @click="saveAll">保存</el-button>
            <el-button v-if="canSubmitInEditor" :icon="CircleCheck" :loading="editor.isWriting" type="success" @click="handleSubmitInEditor">提交</el-button>
            <el-button v-if="canWithdrawInEditor" :icon="RefreshLeft" :loading="editor.isWriting" type="warning" @click="handleWithdrawInEditor">撤回</el-button>
            <el-button v-if="canCompleteInEditor" :icon="Check" :loading="editor.isWriting" type="primary" @click="showCompleteDialogInEditor">办结</el-button>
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
                    <app-dict-render :dictionary="SysDictionary.SampleGarmentInboundStatus" :value="editor.data.status" />
                  </el-form-item>
                  <el-form-item label="仓库" prop="warehouseId" :rules="[{ required: true, message: '仓库必选' }]">
                    <warehouse-select-v2 v-if="canEdit" v-model="editor.data.warehouseId" clearable placeholder="请选择仓库" style="width: 100%" />
                    <span v-else>{{ editor.data.warehouse?.name || '-' }}</span>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-1">
<el-form-item label="备注" prop="reason">

                    <el-input v-if="canEdit" v-model="editor.data.reason" :rows="2" type="textarea" placeholder="请输入备注" maxlength="500" />

                    <span v-else class="whitespace-pre-wrap">{{ editor.data.reason || '-' }}</span>
                  </el-form-item>
                </div>

                <el-divider content-position="left">入库明细</el-divider>
                <div class="flex justify-between items-center mb-2">
                  <span class="font-bold">入库明细</span>
                  <el-button-group v-if="canEdit">
                    <el-button v-if="isAnyEditing" :icon="Check" :loading="editor.isWriting" type="success" size="small" @click="saveAll">保存</el-button>
                    <el-button v-if="!isAnyEditing" :icon="Edit" type="primary" size="small" @click="startEditAll">编辑</el-button>
                    <el-button v-if="isAnyEditing" :icon="Back" type="warning" size="small" @click="cancelEdit">取消</el-button>
                    <el-button :icon="Plus" type="primary" size="small" @click="handleAddItem">新增明细</el-button>
                  </el-button-group>
                </div>

                <el-table :data="editableItems" border height="320" row-key="id" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
                  <el-table-column label="款号" width="160">
                    <template #default="{ row }">
                      <div v-if="row.isEditing && canEdit" class="size-full">
                        <style-select-v2 v-model="row.item.styleId" clearable placeholder="请选择款号" @change="markChanged(row)" />
                      </div>
                      <span v-else>{{ row.item.style?.styleNo || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="颜色" width="100">
                    <template #default="{ row }">
                      <rich-cell-editor v-if="canEdit" v-model="row.item.color" :is-editing="row.isEditing" placeholder="请输入颜色" maxlength="100" @change="markChanged(row)" />
                      <span v-else>{{ row.item.color || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="尺码" width="100">
                    <template #default="{ row }">
                      <rich-cell-editor v-if="canEdit" v-model="row.item.size" :is-editing="row.isEditing" placeholder="请输入尺码" maxlength="50" @change="markChanged(row)" />
                      <span v-else>{{ row.item.size || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="数量" width="100" align="center">
                    <template #default="{ row }">
                      <rich-cell-editor v-if="canEdit" v-model="row.item.qty" :is-editing="row.isEditing" type="number" :precision="0" @change="markChanged(row)" />
                      <span v-else>{{ row.item.qty || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="样衣类型" width="120">
                    <template #default="{ row }">
                      <rich-cell-editor v-if="canEdit" v-model="row.item.sampleGarmentType" :is-editing="row.isEditing" type="select" :options="SysDictionary.SampleGarmentType.entries" @change="markChanged(row)" />
                      <app-dict-render v-else :dictionary="SysDictionary.SampleGarmentType" :value="row.item.sampleGarmentType" />
                    </template>
                  </el-table-column>

                  <el-table-column label="单价" width="100" align="right">
                    <template #default="{ row }">
                      <rich-cell-editor v-if="canEdit" v-model="row.item.unitPrice" :is-editing="row.isEditing" type="number" :precision="2" @change="markChanged(row)" />
                      <span v-else>{{ row.item.unitPrice || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="成分描述" min-width="180">
                    <template #default="{ row }">
                      <rich-cell-editor v-if="canEdit" v-model="row.item.composition" :is-editing="row.isEditing" type="textarea" :rows="2" placeholder="请输入成分描述" maxlength="500" @change="markChanged(row)" />
                      <span v-else>{{ row.item.composition || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="存放位置" width="150" v-if="editor.data.status === 'EXECUTED'">
                    <template #default="{ row }">
                      <span>{{ row.item.locationRemark || '-' }}</span>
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

    <CompleteDialog v-model="completeDialogVisible" :inbound-id="completeInboundId" :items="completeItems" @success="handleCompleteSuccess" />
  </app-page>
</template>

<script lang="ts" setup>
import { useTemplateRef, computed } from 'vue';
import { Plus, Search, RefreshLeft, Check, Close, CircleCheck, Back, Edit } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { useArrayEditor, EditableItem } from '@/framework/util/useArrayEditor';
import sampleGarmentInboundApi from '@/application/api/sampleGarmentInboundApi';
import type { SampleGarmentInboundDto } from '@/application/model/dto/SampleGarmentInboundDto';
import type { SampleGarmentInboundItemDto } from '@/application/model/dto/SampleGarmentInboundItemDto';
import type { SampleGarmentInboundQuery } from '@/application/model/query/SampleGarmentInboundQuery';
import Notifier from '@/framework/util/Notifier';
import SysDictionary from '@/application/dictionary/SysDictionary';
import SampleGarmentInboundService from '@/application/service/SampleGarmentInboundService';
import useDataGrid from '@/framework/util/useDataGrid';
import useDataGridParams from '@/framework/util/useDataGridParams';
import useDataEditor from '@/framework/util/useDataEditor';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import WarehouseSelectV2 from '@/application/view/support/select/WarehouseSelectV2.vue';
import CompleteDialog from '@/application/view/domain/stock/components/CompleteDialog.vue';
import { ref } from 'vue';

const grid = useDataGrid<SampleGarmentInboundDto>();
const gridParams = useDataGridParams<SampleGarmentInboundQuery>({});
const editor = useDataEditor<SampleGarmentInboundDto>();
const formRef = useTemplateRef<FormInstance>('formRef');

const { markChanged, markDeleted, startEdit, startEditAll, addItem, getChangedItems, merge, restore, editableItems, initial, isAnyEditing, isAnyChange } = useArrayEditor<SampleGarmentInboundItemDto>([]);

const completeDialogVisible = ref(false);
const completeInboundId = ref<number | undefined>(undefined);
const completeItems = ref<SampleGarmentInboundItemDto[]>([]);

const canEdit = computed(() => SampleGarmentInboundService.canEdit(editor.data));
const canSubmitInEditor = computed(() => SampleGarmentInboundService.canSubmit(editor.data));
const canWithdrawInEditor = computed(() => SampleGarmentInboundService.canWithdraw(editor.data));
const canCompleteInEditor = computed(() => SampleGarmentInboundService.canComplete(editor.data));

const create = () => {
  initial([]);
  editor.edit({ warehouseId: undefined, reason: '', items: [] });
};

const view = async (row: SampleGarmentInboundDto) => {
  if (!row.id) {
    Notifier.messageError('入库单ID不存在');
    return;
  }
  editor.open();
  try {
    const detail = await sampleGarmentInboundApi.getById(row.id);
    editor.edit(detail);
    initial(detail.items || []);
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const handleAddItem = () => {
  addItem({
    styleId: undefined,
    color: '',
    size: '',
    qty: 1,
    sampleGarmentType: null,
    unitPrice: 0,
    composition: '',
  });
};

const getRowClass = ({ row }: { row: EditableItem<SampleGarmentInboundItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

const handleRowDblClick = (row: EditableItem<SampleGarmentInboundItemDto>) => {
  if (canEdit.value && !row.isEditing) {
    startEdit(row);
  }
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对入库明细有更改未保存，您确认要取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  try {
    // 1. 表单校验（主信息）
    const valid = await formRef.value?.validate();
    if (!valid) {
      return;
    }
    
    editor.startWriting();
    
    // 2. 明细校验
    const itemsToSave = editableItems.filter(i => !i.isDeleted).map(i => i.item);
    
    if (itemsToSave.length === 0) {
      Notifier.messageError('入库明细不能为空，请至少添加一条明细');
      editor.finishWriting();
      return;
    }
    
    const hasInvalid = itemsToSave.some(item => 
      !item.styleId || !item.qty || item.qty <= 0
    );
    if (hasInvalid) {
      Notifier.messageError('请填写完整的入库明细（款号和数量必填）');
      editor.finishWriting();
      return;
    }
    
    // 3. 构建保存命令
    const command = {
      id: editor.data.id,
      warehouseId: editor.data.warehouseId,
      reason: editor.data.reason || '',
      items: itemsToSave,
    };
    
    // 4. 调用保存 API
    const saved = await sampleGarmentInboundApi.save(command);
    editor.merge(saved);
    initial(saved.items || []);
    merge();
    
    // 5. 显示成功消息
    if (saved.no) {
      Notifier.notifySuccess(`保存成功，单号：${saved.no}`);
    } else {
      Notifier.notifySuccess('保存成功');
    }
    query();
  } catch (error) {
    Notifier.messageError((error as Error).message || '保存失败');
  } finally {
    editor.finishWriting();
  }
};

const handleSubmitInEditor = async () => {
  try {
    await Notifier.messageConfirm('确认提交该入库单吗？提交后将不可修改');
    editor.startWriting();
    await sampleGarmentInboundApi.submit(editor.data.id!);
    const detail = await sampleGarmentInboundApi.getById(editor.data.id!);
    editor.merge(detail);
    Notifier.notifySuccess('提交成功');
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
  try {
    await Notifier.messageConfirm('确认撤回该入库单吗？撤回后可继续修改');
    editor.startWriting();
    const result = await sampleGarmentInboundApi.withdraw(editor.data.id!);
    editor.merge(result);
    initial(result.items || []);
    Notifier.notifySuccess('已撤回');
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
  completeInboundId.value = editor.data.id;
  completeItems.value = editableItems.filter(item => !item.isDeleted).map(item => item.item);
  completeDialogVisible.value = true;
};

const handleCompleteSuccess = () => {
  editor.close();
  query();
};

const submit = async (row: SampleGarmentInboundDto) => {
  if (!row.id) {
    Notifier.messageError('入库单ID不存在');
    return;
  }
  try {
    await Notifier.messageConfirm('确认提交该入库单吗？');
    await sampleGarmentInboundApi.submit(row.id);
    Notifier.notifySuccess('提交成功');
    query();
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '提交失败');
    }
  }
};

const withdraw = async (row: SampleGarmentInboundDto) => {
  if (!row.id) {
    Notifier.messageError('入库单ID不存在');
    return;
  }
  try {
    await Notifier.messageConfirm('确认撤回该入库单吗？');
    const result = await sampleGarmentInboundApi.withdraw(row.id);
    Notifier.notifySuccess('已撤回');
    query();
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '撤回失败');
    }
  }
};

const showCompleteDialog = (row: SampleGarmentInboundDto) => {
  completeInboundId.value = row.id;
  completeItems.value = row.items || [];
  completeDialogVisible.value = true;
};

const deleteRow = async (row: SampleGarmentInboundDto) => {
  if (!row.id) {
    Notifier.messageError('入库单ID不存在');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该入库单吗？');
    await sampleGarmentInboundApi.delete(row.id);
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
    const result = await sampleGarmentInboundApi.query(gridParams.query, grid.pagination);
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
.font-bold {
  font-weight: bold;
}
.flex {
  display: flex;
}
.justify-between {
  justify-content: space-between;
}
.items-center {
  align-items: center;
}
.mb-2 {
  margin-bottom: 0.5rem;
}
.text-gray-300 {
  color: #d1d5db;
}
.line-through {
  text-decoration: line-through;
}
</style>