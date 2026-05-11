<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="借样单号">
          <el-input v-model="gridParams.query.noKeyword" clearable placeholder="模糊匹配" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.SampleGarmentBorrowStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="借样对象">
          <app-dict-select v-model="gridParams.query.borrowObject" :dictionary="SysDictionary.BorrowObjectType" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="借样人">
          <el-input v-model="gridParams.query.borrowerKeyword" clearable placeholder="模糊匹配" />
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
        <el-table height="100%" :data="grid.rows" border row-key="id">
          <el-table-column label="借样单号" width="150">
            <template #default="{ row }">
              <el-button type="primary" link @click="view(row)">{{ row.no }}</el-button>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="借样人" prop="borrower" width="100" />
          <el-table-column label="借出数量" prop="borrowQty" width="100" align="right" />
          <el-table-column label="已归还" prop="returnedQty" width="100" align="right" />
          <el-table-column label="已丢失" prop="lostQty" width="100" align="right" />
          <el-table-column label="借样对象" width="120">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.BorrowObjectType" :value="row.borrowObject" />
            </template>
          </el-table-column>
          <el-table-column label="借样日期" prop="borrowDate" width="120" />
          <el-table-column label="归还日期" prop="returnDueDate" width="120" />
          <el-table-column label="原因" prop="reason" min-width="150" show-overflow-tooltip />
          <el-table-column label="操作" width="350" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="success" link @click="submit(row)" v-if="SampleGarmentBorrowService.canSubmit(row)">提交</el-button>
              <el-button type="primary" link @click="showCompleteDialog(row)" v-if="SampleGarmentBorrowService.canComplete(row)">办结</el-button>
              <el-button type="success" link @click="showReceivedDialog(row)" v-if="SampleGarmentBorrowService.canConfirmReceived(row)">签收确认</el-button>
              <el-button type="success" link @click="showGiveBackDialog(row)" v-if="SampleGarmentBorrowService.canGiveBack(row)">归还</el-button>
              <el-button type="danger" link @click="showLostDialog(row)" v-if="SampleGarmentBorrowService.canConfirmLost(row)">确认丢失</el-button>
              <el-button type="warning" link @click="showExtendDialog(row)" v-if="SampleGarmentBorrowService.canExtendDueDate(row)">延期</el-button>
              <el-button type="danger" link @click="deleteRow(row)" v-if="SampleGarmentBorrowService.canDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" :title="editor.data.id ? '编辑样衣借样单' : '创建样衣借样单'" width="1200px" height="600px">
      <app-editor-view :editor="editor">
        <template #buttons>
          <el-button-group>
            <el-button v-if="canEdit" :icon="Check" :loading="editor.isWriting" type="primary" @click="saveAll">保存</el-button>
            <el-button v-if="canSubmitInEditor" :icon="CircleCheck" :loading="editor.isWriting" type="success" @click="handleSubmitInEditor">提交</el-button>
            
            <el-button v-if="canCompleteInEditor" :icon="Check" type="success" @click="showCompleteDialogInEditor">办结</el-button>
            
            <el-button v-if="canConfirmReceivedInEditor" :icon="Check" type="success" @click="showReceivedDialogInEditor">签收确认</el-button>
            
            <el-button v-if="canGiveBackInEditor" :icon="Back" type="success" @click="showGiveBackDialogInEditor">归还</el-button>
            <el-button v-if="canConfirmLostInEditor" :icon="Warning" type="danger" @click="showLostDialogInEditor">确认丢失</el-button>
            <el-button v-if="canExtendDueDateInEditor" :icon="Calendar" type="warning" @click="showExtendDialogInEditor">延期</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="px-1">
            <el-tabs v-model="activeTab">
              <el-tab-pane label="基本信息" name="basic">
                <el-form ref="formRef" :model="editor.data" :rules="rules" label-width="8em" @submit.prevent>
                  <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-3">
                  <el-form-item label="单号" v-if="editor.data.id">
                    <el-input v-model="editor.data.no" disabled />
                  </el-form-item>
                  <el-form-item label="状态" v-if="editor.data.id">
                    <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowStatus" :value="editor.data.status" />
                  </el-form-item>
                </div>
                <div class="grid grid-cols-2">
                  <el-form-item label="借样人" prop="borrower">
                    <el-input v-if="canEdit" v-model="editor.data.borrower" maxlength="50" placeholder="借样人" />
                    <span v-else>{{ editor.data.borrower || '-' }}</span>
                  </el-form-item>
                  <el-form-item label="借样日期" prop="borrowDate">
                    <el-date-picker v-if="canEdit" v-model="editor.data.borrowDate" :value-format="SystemConsts.format_date" type="date" placeholder="借样日期" style="width: 100%" />
                    <span v-else>{{ editor.data.borrowDate || '-' }}</span>
                  </el-form-item>
                  <el-form-item label="借样对象" prop="borrowObject">
                    <app-dict-select v-if="canEdit" v-model="editor.data.borrowObject" :dictionary="SysDictionary.BorrowObjectType" placeholder="请选择" style="width: 100%" />
                    <app-dict-render v-else :dictionary="SysDictionary.BorrowObjectType" :value="editor.data.borrowObject" />
                  </el-form-item>
                  <el-form-item label="客户" prop="customerId" v-if="editor.data.borrowObject === 'CUSTOMER'">
                    <customer-select-v2 v-if="canEdit" v-model="editor.data.customerId" placeholder="选择客户" style="width: 100%" />
                    <span v-else>{{ editor.data.customer?.shortName || '-' }}</span>
                  </el-form-item>
                  <el-form-item label="工厂" prop="factoryId" v-if="editor.data.borrowObject === 'FACTORY'">
                    <factory-select-v2 v-if="canEdit" v-model="editor.data.factoryId" placeholder="选择工厂" style="width: 100%" />
                    <span v-else>{{ editor.data.factory?.shortName || '-' }}</span>
                  </el-form-item>
                  <el-form-item label="供应商" prop="supplierId" v-if="editor.data.borrowObject === 'SUPPLIER'">
                    <supplier-select-v2 v-if="canEdit" v-model="editor.data.supplierId" placeholder="选择供应商" style="width: 100%" />
                    <span v-else>{{ editor.data.supplier?.shortName || '-' }}</span>
                  </el-form-item>
                  <el-form-item label="归还日期" prop="returnDueDate">
                    <el-date-picker v-if="canEdit" v-model="editor.data.returnDueDate" :value-format="SystemConsts.format_date" type="date" placeholder="归还日期" style="width: 100%" />
                    <span v-else>{{ editor.data.returnDueDate || '-' }}</span>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-1">
                  <el-form-item label="原因" prop="reason" style="max-width: 800px">
                    <el-input v-if="canEdit" v-model="editor.data.reason" :rows="2" type="textarea" placeholder="请输入原因" maxlength="500" style="width: 100%" />
                    <span v-else class="whitespace-pre-wrap">{{ editor.data.reason || '-' }}</span>
                  </el-form-item>
                </div>

                <div v-if="editor.data.status === 'BORROWED' || editor.data.status === 'RECEIVED' || editor.data.status === 'FINISHED'">
                  <el-divider content-position="left">签收信息</el-divider>
                  <div class="grid grid-cols-3">
                    <el-form-item label="签收时间">
                      <span>{{ editor.data.receivedTime || '-' }}</span>
                    </el-form-item>
                    <el-form-item label="签收备注">
                      <span class="whitespace-pre-wrap">{{ editor.data.receivedRemark || '-' }}</span>
                    </el-form-item>
                  </div>
                </div>

                <div v-if="editor.data.status && editor.data.status !== 'DRAFT'">
                  <el-divider content-position="left">数量统计</el-divider>
                  <div class="grid grid-cols-4">
                    <el-form-item label="借出数量">
                      <span>{{ editor.data.borrowQty || 0 }}</span>
                    </el-form-item>
                    <el-form-item label="已归还">
                      <span>{{ editor.data.returnedQty || 0 }}</span>
                    </el-form-item>
                    <el-form-item label="已丢失">
                      <span>{{ editor.data.lostQty || 0 }}</span>
                    </el-form-item>
                    <el-form-item label="剩余待归还">
                      <span>{{ (editor.data.borrowQty || 0) - (editor.data.returnedQty || 0) - (editor.data.lostQty || 0) }}</span>
                    </el-form-item>
                  </div>
                </div>

                <el-divider content-position="left">借样明细</el-divider>
                <div class="flex justify-between items-center mb-2">
                  <span class="font-bold">借样明细</span>
                  <el-button-group v-if="canEdit">
                    <el-button v-if="isAnyEditing" :icon="Check" :loading="editor.isWriting" type="success" size="small" @click="saveAll">保存</el-button>
                    <el-button v-if="!isAnyEditing" :icon="Edit" type="primary" size="small" @click="startEditAll">编辑</el-button>
                    <el-button v-if="isAnyEditing" :icon="Back" type="warning" size="small" @click="cancelEdit">取消</el-button>
                    <el-button :icon="Plus" type="primary" size="small" @click="handleAddItem">新增明细</el-button>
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

                  <el-table-column label="样衣类型" width="120">
                    <template #default="{ row }">
                      <app-dict-render :dictionary="SysDictionary.SampleGarmentType" :value="row.item.stock?.sampleGarmentType" />
                    </template>
                  </el-table-column>

                  <el-table-column label="客户" width="150">
                    <template #default="{ row }">
                      <span>{{ row.item.stock?.customer?.shortName || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="可借数量" width="120" align="right">
                    <template #default="{ row }">
                      <span>{{ row.item.stock?.availableQty || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="借出数量" width="120" align="center">
                    <template #default="{ row }">
                      <rich-cell-editor v-if="canEdit" v-model="row.item.borrowQty" :is-editing="row.isEditing" type="number" :precision="0" :min="1" :max="row.item.stock?.availableQty || 999999" @change="markChanged(row)" />
                      <span v-else>{{ row.item.borrowQty || '-' }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="已归还" width="100" align="center">
                    <template #default="{ row }">
                      <span>{{ row.item.returnedQty || 0 }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="已丢失" width="100" align="center">
                    <template #default="{ row }">
                      <span>{{ row.item.lostQty || 0 }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="剩余归还数量" width="120" align="center">
                    <template #default="{ row }">
                      <span>{{ (row.item.borrowQty || 0) - (row.item.returnedQty || 0) - (row.item.lostQty || 0) }}</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="物流单号" min-width="150">
                    <template #default="{ row }">
                      <span>{{ row.item.trackingNumber || '-' }}</span>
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
          </el-tab-pane>

          <el-tab-pane label="操作记录" name="records" v-if="editor.data.id">
            <sample-garment-borrow-records-tab ref="recordsTabRef" :borrow-id="editor.data.id" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>
      </app-editor-view>
    </app-editor-window>

    <sample-garment-stock-select-window
      v-model="stockSelectWindowVisible"
      :exclude-stock-ids="excludeStockIds"
      @change="handleStockSelected"
    />

    <sample-garment-borrow-complete-dialog
      v-model="completeDialogVisible"
      :borrow-id="currentBorrowId"
      :items="currentItems"
      @success="handleCompleteSuccess"
    />

    <sample-garment-borrow-received-dialog
      v-model="receivedDialogVisible"
      :borrow-id="currentBorrowId"
      @success="handleReceivedSuccess"
    />

    <sample-garment-borrow-give-back-dialog
      v-model="giveBackDialogVisible"
      :borrow-id="currentBorrowId"
      :borrow-data="currentBorrowData"
      @success="handleGiveBackSuccess"
    />

    <sample-garment-borrow-lost-dialog
      v-model="lostDialogVisible"
      :borrow-id="currentBorrowId"
      :borrow-data="currentBorrowData"
      @success="handleLostSuccess"
    />

    <sample-garment-borrow-extend-dialog
      v-model="extendDialogVisible"
      :borrow-id="currentBorrowId"
      :borrow-data="currentBorrowData"
      @success="handleExtendSuccess"
    />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, useTemplateRef, watch } from 'vue';
import { Plus, Search, RefreshLeft, Check, Close, CircleCheck, Back, Edit, Delete, Warning, Calendar } from '@element-plus/icons-vue';
import type { FormInstance, FormRules } from 'element-plus';
import { useArrayEditor, EditableItem } from '@/framework/util/useArrayEditor';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi.ts';
import type { SampleGarmentBorrowDto, SampleGarmentBorrowCommand, SampleGarmentBorrowItemDto } from '@/application/model/dto/SampleGarmentDto.ts';
import type { SampleGarmentBorrowQuery } from '@/application/api/sampleGarmentApi.ts';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts.ts';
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
import SampleGarmentBorrowCompleteDialog from '@/application/view/domain/stock/components/SampleGarmentBorrowCompleteDialog.vue';
import SampleGarmentBorrowReceivedDialog from '@/application/view/domain/stock/components/SampleGarmentBorrowReceivedDialog.vue';
import SampleGarmentBorrowGiveBackDialog from '@/application/view/domain/stock/components/SampleGarmentBorrowGiveBackDialog.vue';
import SampleGarmentBorrowLostDialog from '@/application/view/domain/stock/components/SampleGarmentBorrowLostDialog.vue';
import SampleGarmentBorrowExtendDialog from '@/application/view/domain/stock/components/SampleGarmentBorrowExtendDialog.vue';
import SampleGarmentBorrowRecordsTab from '@/application/view/domain/stock/components/SampleGarmentBorrowRecordsTab.vue';
import SampleGarmentBorrowService from '@/application/service/SampleGarmentBorrowService.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';

const grid = useDataGrid<SampleGarmentBorrowDto>();
const gridParams = useDataGridParams<SampleGarmentBorrowQuery>({});
const editor = useDataEditor<SampleGarmentBorrowDto>();
const formRef = useTemplateRef<FormInstance>('formRef');
const recordsTabRef = useTemplateRef<{ loadRecords: () => void }>('recordsTabRef');
const activeTab = ref('basic');

const { markChanged, markDeleted, startEdit, startEditAll, addItem, getChangedItems, merge, restore, editableItems, initial, isAnyEditing, isAnyChange } = useArrayEditor<SampleGarmentBorrowItemDto>([]);

const stockSelectWindowVisible = ref(false);
const completeDialogVisible = ref(false);
const receivedDialogVisible = ref(false);
const giveBackDialogVisible = ref(false);
const lostDialogVisible = ref(false);
const extendDialogVisible = ref(false);
const currentBorrowId = ref<number>(0);
const currentItems = ref<SampleGarmentBorrowItemDto[]>([]);
const currentBorrowData = ref<SampleGarmentBorrowDto>();

const canEdit = computed(() => SampleGarmentBorrowService.canEdit(editor.data));
const canSubmitInEditor = computed(() => SampleGarmentBorrowService.canSubmit(editor.data));

const canCompleteInEditor = computed(() => SampleGarmentBorrowService.canComplete(editor.data));
const canConfirmReceivedInEditor = computed(() => SampleGarmentBorrowService.canConfirmReceived(editor.data));
const canGiveBackInEditor = computed(() => SampleGarmentBorrowService.canGiveBack(editor.data));
const canConfirmLostInEditor = computed(() => SampleGarmentBorrowService.canConfirmLost(editor.data));
const canExtendDueDateInEditor = computed(() => SampleGarmentBorrowService.canExtendDueDate(editor.data));

const excludeStockIds = computed(() => {
  return editableItems
    .map((row) => row.item.stockId)
    .filter((id) => id && id > 0) as number[];
});

const rules = computed<FormRules>(() => ({
  borrower: [{ required: true, message: '借样人不能为空', trigger: 'blur' }],
  borrowDate: [{ required: true, message: '借样日期不能为空', trigger: 'change' }],
  borrowObject: [{ required: true, message: '借样对象不能为空', trigger: 'change' }],
  returnDueDate: [{ required: true, message: '归还日期不能为空', trigger: 'change' }],
  customerId: [{ 
    required: editor.data.borrowObject === 'CUSTOMER', 
    message: '客户不能为空', 
    trigger: 'change' 
  }],
  factoryId: [{ 
    required: editor.data.borrowObject === 'FACTORY', 
    message: '工厂不能为空', 
    trigger: 'change' 
  }],
  supplierId: [{ 
    required: editor.data.borrowObject === 'SUPPLIER', 
    message: '供应商不能为空', 
    trigger: 'change' 
  }],
}));

watch(() => editor.data.borrowObject, (newVal) => {
  if (canEdit.value && !editor.data.id) {
    if (newVal === 'CUSTOMER') {
      editor.data.factoryId = undefined;
      editor.data.supplierId = undefined;
    } else if (newVal === 'FACTORY') {
      editor.data.customerId = undefined;
      editor.data.supplierId = undefined;
    } else if (newVal === 'SUPPLIER') {
      editor.data.customerId = undefined;
      editor.data.factoryId = undefined;
    }
  }
});

const create = () => {
  initial([]);
  editor.edit({
    no: '',
    items: [],
    reason: '',
    status: 'DRAFT',
    borrower: '',
    borrowDate: '',
    borrowObject: '',
    returnDueDate: '',
    borrowQty: 0,
    returnedQty: 0,
    lostQty: 0,
  } as SampleGarmentBorrowDto);
};

const view = async (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  editor.open();
  try {
    const detail = await sampleGarmentBorrowApi.getById(row.id);
    editor.edit(detail);
    initial(detail.items || []);
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const edit = async (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  editor.open();
  try {
    const detail = await sampleGarmentBorrowApi.getById(row.id);
    editor.edit(detail);
    initial(detail.items || []);
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const handleAddItem = () => {
  stockSelectWindowVisible.value = true;
};

const handleStockSelected = (stocks: StockDto[]) => {
  stocks.forEach((stock) => {
    addItem({
      stockId: stock.id!,
      stock: stock,
      borrowQty: undefined,
    });
  });
};

const getRowClass = ({ row }: { row: EditableItem<SampleGarmentBorrowItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

const handleRowDblClick = (row: EditableItem<SampleGarmentBorrowItemDto>) => {
  if (canEdit.value && !row.isEditing) {
    startEdit(row);
  }
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对借样明细有更改未保存，您确认要取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  try {
    const valid = await formRef.value?.validate();
    if (!valid) {
      return;
    }
    
    editor.startWriting();
    
    const itemsToSave = editableItems.filter(i => !i.isDeleted).map(i => i.item);
    
    if (itemsToSave.length === 0) {
      Notifier.messageError('借样明细不能为空，请至少添加一条明细');
      editor.finishWriting();
      return;
    }
    
    const hasInvalid = itemsToSave.some(item => 
      !item.stockId || !item.borrowQty || item.borrowQty <= 0
    );
    if (hasInvalid) {
      Notifier.messageError('请填写完整的借样明细（借出数量必填且大于0）');
      editor.finishWriting();
      return;
    }
    
    const stockMap = new Map<number, any>();
    itemsToSave.forEach((item) => {
      if (item.stockId && item.stock) {
        stockMap.set(item.stockId, item.stock);
      }
    });
    
    const borrowQty = itemsToSave.reduce((sum, item) => sum + (item.borrowQty || 0), 0);
    const command: SampleGarmentBorrowCommand = {
      id: editor.data.id,
      borrowQty,
      borrower: editor.data.borrower,
      borrowDate: editor.data.borrowDate,
      borrowObject: editor.data.borrowObject,
      customerId: editor.data.customerId,
      factoryId: editor.data.factoryId,
      supplierId: editor.data.supplierId,
      returnDueDate: editor.data.returnDueDate,
      reason: editor.data.reason,
      items: itemsToSave.map((item) => ({
        id: item.id,
        stockId: item.stockId,
        borrowQty: item.borrowQty,
      })),
    };
    const saved = await sampleGarmentBorrowApi.save(command);
    
    if (saved.items) {
      saved.items = saved.items.map((item) => {
        if (item.stockId && stockMap.has(item.stockId) && !item.stock) {
          item.stock = stockMap.get(item.stockId);
        }
        return item;
      });
    }
    
    initial(saved.items || []);
    editor.merge(saved);
    merge();
    
    Notifier.notifySuccess('保存成功');
    query();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存失败:', e);
      Notifier.messageError((e as Error).message || '保存失败');
    }
  } finally {
    editor.finishWriting();
  }
};

const handleSubmitInEditor = async () => {
  if (!editor.data.id) {
    Notifier.messageError('借样单ID不存在，请先保存');
    return;
  }
  try {
    await Notifier.messageConfirm('确认提交该借样单吗？');
    editor.startWriting();
    await sampleGarmentBorrowApi.submit(editor.data.id);
    const detail = await sampleGarmentBorrowApi.getById(editor.data.id);
    editor.edit(detail);
    initial(detail.items || []);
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

const submit = async (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认提交该借样单吗？');
    await sampleGarmentBorrowApi.submit(row.id);
    Notifier.notifySuccess('提交成功');
    query();
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '提交失败');
    }
  }
};

const showCompleteDialog = (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  currentBorrowId.value = row.id;
  currentItems.value = row.items || [];
  completeDialogVisible.value = true;
};

const showReceivedDialog = (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  currentBorrowId.value = row.id;
  receivedDialogVisible.value = true;
};

const showGiveBackDialog = async (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  currentBorrowId.value = row.id;
  currentBorrowData.value = await sampleGarmentBorrowApi.getById(row.id);
  giveBackDialogVisible.value = true;
};

const showLostDialog = async (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  currentBorrowId.value = row.id;
  currentBorrowData.value = await sampleGarmentBorrowApi.getById(row.id);
  lostDialogVisible.value = true;
};

const showExtendDialog = async (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  currentBorrowId.value = row.id;
  currentBorrowData.value = await sampleGarmentBorrowApi.getById(row.id);
  extendDialogVisible.value = true;
};

const showCompleteDialogInEditor = () => {
  if (!editor.data.id) return;
  currentBorrowId.value = editor.data.id;
  currentItems.value = editor.data.items || [];
  completeDialogVisible.value = true;
};

const showReceivedDialogInEditor = () => {
  if (!editor.data.id) return;
  currentBorrowId.value = editor.data.id;
  receivedDialogVisible.value = true;
};

const showGiveBackDialogInEditor = async () => {
  if (!editor.data.id) return;
  currentBorrowId.value = editor.data.id;
  currentBorrowData.value = await sampleGarmentBorrowApi.getById(editor.data.id);
  giveBackDialogVisible.value = true;
};

const showLostDialogInEditor = async () => {
  if (!editor.data.id) return;
  currentBorrowId.value = editor.data.id;
  currentBorrowData.value = await sampleGarmentBorrowApi.getById(editor.data.id);
  lostDialogVisible.value = true;
};

const showExtendDialogInEditor = async () => {
  if (!editor.data.id) return;
  currentBorrowId.value = editor.data.id;
  currentBorrowData.value = await sampleGarmentBorrowApi.getById(editor.data.id);
  extendDialogVisible.value = true;
};

const handleCompleteSuccess = async () => {
  completeDialogVisible.value = false;
  query();
  if (editor.isVisible && editor.data.id === currentBorrowId.value) {
    const updated = await sampleGarmentBorrowApi.getById(editor.data.id);
    if (updated.items) {
      initial(updated.items || []);
    }
    editor.merge(updated);
  }
};

const handleReceivedSuccess = async () => {
  receivedDialogVisible.value = false;
  query();
  if (editor.isVisible && editor.data.id === currentBorrowId.value) {
    const updated = await sampleGarmentBorrowApi.getById(editor.data.id);
    editor.merge(updated);
  }
};

const handleGiveBackSuccess = async () => {
  giveBackDialogVisible.value = false;
  query();
  if (editor.isVisible && editor.data.id === currentBorrowId.value) {
    const updated = await sampleGarmentBorrowApi.getById(editor.data.id);
    if (updated.items) {
      initial(updated.items || []);
    }
    editor.merge(updated);
    recordsTabRef.value?.loadRecords();
  }
};

const handleLostSuccess = async () => {
  lostDialogVisible.value = false;
  query();
  if (editor.isVisible && editor.data.id === currentBorrowId.value) {
    const updated = await sampleGarmentBorrowApi.getById(editor.data.id);
    if (updated.items) {
      initial(updated.items || []);
    }
    editor.merge(updated);
    recordsTabRef.value?.loadRecords();
  }
};

const handleExtendSuccess = async () => {
  extendDialogVisible.value = false;
  query();
  if (editor.isVisible && editor.data.id === currentBorrowId.value) {
    const updated = await sampleGarmentBorrowApi.getById(editor.data.id);
    editor.merge(updated);
  }
};

const deleteRow = async (row: SampleGarmentBorrowDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认删除该借样单吗？');
    await sampleGarmentBorrowApi.delete(row.id);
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
    const result = await sampleGarmentBorrowApi.query(gridParams.query, grid.pagination);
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