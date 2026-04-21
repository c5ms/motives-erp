<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="发票号">
          <el-input v-model="params.query.invoiceNo" clearable placeholder="发票号" />
        </app-grid-param>
        <app-grid-param label="购买方">
          <el-input v-model="params.query.buyName" clearable placeholder="购买方" />
        </app-grid-param>
        <app-grid-param label="销售方">
          <el-input v-model="params.query.sellName" clearable placeholder="销售方" />
        </app-grid-param>
      </template>

      <template #title>
        <el-upload :auto-upload="false" :show-file-list="false" accept="application/pdf" :on-change="handlePdfSelected">
          <el-button :icon="Upload" type="primary">发票上传</el-button>
        </el-upload>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="90" align="right" :formatter="appGridFormatter.number()" />
          <el-table-column label="发票号" prop="invoiceNo" min-width="172" :formatter="appGridFormatter.link(handleEdit)" />
          <el-table-column label="状态" prop="status" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.InvoiceStatus)" />
          <el-table-column label="发票日期" prop="invoiceDate" width="120" :formatter="appGridFormatter.date(SystemConsts.format_date)" />

          <el-table-column label="购买方" min-width="160" class-name="rich-cell" v-slot="{ row }">
            <div class="text-xs flex flex-col gap-0.5 leading-snug">
              <span v-if="row.buyNo" class="text-gray-500 break-all">{{ row.buyNo }}</span>
              <span>{{ row.buyName || '-' }}</span>
            </div>
          </el-table-column>
          <el-table-column label="销售方" min-width="160" class-name="rich-cell" v-slot="{ row }">
            <div class="text-xs flex flex-col gap-0.5 leading-snug">
              <span v-if="row.sellNo" class="text-gray-500 break-all">{{ row.sellNo }}</span>
              <span>{{ row.sellName || '-' }}</span>
            </div>
          </el-table-column>

          <el-table-column label="金额(不含税)" width="130" align="right" v-slot="{ row }">
            <span>{{ row.amount != null ? utils.formatter.money(Number(row.amount), SystemConsts.invoice_cny_money) : '-' }}</span>
          </el-table-column>
          <el-table-column label="税率(%)" width="90" align="right" v-slot="{ row }">
            <span>{{ row.taxRate != null ? utils.formatter.number(Number(row.taxRate), { digits: 2 }) + '%' : '-' }}</span>
          </el-table-column>
          <el-table-column label="税额" width="110" align="right" v-slot="{ row }">
            <span>{{ row.tax != null ? utils.formatter.money(Number(row.tax), SystemConsts.invoice_cny_money) : '-' }}</span>
          </el-table-column>
          <el-table-column label="价税合计" width="130" align="right" v-slot="{ row }">
            <span>{{ row.totalAmount != null ? utils.formatter.money(Number(row.totalAmount), SystemConsts.invoice_cny_money) : '-' }}</span>
          </el-table-column>
          <el-table-column label="发票余量" width="130" align="right" v-slot="{ row }">
            <span class="text-red-600 font-semibold">{{ row.surplusAmount != null ? utils.formatter.money(Number(row.surplusAmount), SystemConsts.invoice_cny_money) : '-' }}</span>
          </el-table-column>

          <el-table-column label="操作" fixed="right" width="240" align="center" v-slot="{ row }">
            <el-button-group>
              <el-button :disabled="!InvoiceService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)" />
              <el-button :disabled="!InvoiceService.canCancel(row)" :icon="CloseBold" type="warning" @click="handleCancel(row)" />
              <el-button :disabled="!InvoiceService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" height="85%" title="发票单据" width="1200px">
      <app-editor-view :editor="editor">
        <invoice-edit :editor="editor" />
        <div class="mt-2 flex flex-wrap justify-center gap-2">
          <el-button :disabled="!InvoiceService.canSubmit(editor.data)" :icon="CircleCheck" :loading="editor.isWriting" type="success" @click="handleSubmitEditor">提交</el-button>
          <el-button :disabled="!InvoiceService.canCancel(editor.data)" :icon="CloseBold" :loading="editor.isWriting" type="warning" @click="handleCancelEditor">取消发票</el-button>
          <el-button :icon="Check" :loading="editor.isWriting" type="primary" @click="handleSave">保存</el-button>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { Check, CircleCheck, CloseBold, Delete, RefreshLeft, Search, Upload } from '@element-plus/icons-vue';
import type { UploadFile } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import { SystemConsts } from '@/application/common/SystemConsts';
import invoiceApi from '@/application/api/invoiceApi.ts';
import InvoiceService from '@/application/service/InvoiceService.ts';
import type { InvoiceDto } from '@/application/model/dto/InvoiceDto.ts';
import type { InvoiceQuery } from '@/application/model/query/InvoiceQuery.ts';
import Notifier from '@/framework/util/Notifier.ts';
import utils from '@/framework/util/Utils.ts';
import InvoiceEdit from '@/application/view/domain/financial/InvoiceEdit.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

const grid = useDataGrid<InvoiceDto>();
const params = useDataGridParams<InvoiceQuery>({});
const editor = useDataEditor<InvoiceDto>();

const normalizeInvoiceDto = (d: InvoiceDto) => {
  if (!d.items) d.items = [];
  return d;
};

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await invoiceApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleEdit = async (row: InvoiceDto) => {
  if (!row?.id) return;
  editor.open();
  try {
    const detail = await invoiceApi.getById(row.id);
    editor.edit(normalizeInvoiceDto(detail));
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const handleSave = async () => {
  if (!editor.data?.id) return;
  try {
    editor.startWriting();
    const saved = await invoiceApi.save(editor.data as InvoiceDto);
    editor.merge(normalizeInvoiceDto(saved));
    Notifier.messageSuccess('已保存');
    await query();
  } catch (e) {
    editor.addError(e as Error);
  } finally {
    editor.finishWriting();
  }
};

const handleSubmit = async (row: InvoiceDto) => {
  if (!row?.id || !InvoiceService.canSubmit(row)) return;
  await Notifier.messageConfirm('确定提交该发票？');
  try {
    if (editor.isVisible) editor.startWriting();
    const saved = await invoiceApi.submit(row.id);
    if (editor.isVisible && editor.data?.id === row.id) {
      editor.merge(normalizeInvoiceDto(saved));
    }
    Notifier.messageSuccess('已提交');
    await query();
  } catch (e) {
    editor.addError(e as Error);
  } finally {
    if (editor.isVisible) editor.finishWriting();
  }
};

const handleSubmitEditor = () => handleSubmit(editor.data as InvoiceDto);

const handleCancel = async (row: InvoiceDto) => {
  if (!row?.id || !InvoiceService.canCancel(row)) return;
  await Notifier.messageConfirm('确定取消该发票？');
  try {
    if (editor.isVisible) editor.startWriting();
    const saved = await invoiceApi.cancelInvoice(row.id);
    if (editor.isVisible && editor.data?.id === row.id) {
      editor.merge(normalizeInvoiceDto(saved));
    }
    Notifier.messageSuccess('已取消');
    await query();
  } catch (e) {
    editor.addError(e as Error);
  } finally {
    if (editor.isVisible) editor.finishWriting();
  }
};

const handleCancelEditor = () => handleCancel(editor.data as InvoiceDto);

const handleDelete = async (row: InvoiceDto) => {
  if (!row?.id || !InvoiceService.canDelete(row)) return;
  await Notifier.messageConfirm('确定删除该发票？');
  try {
    await invoiceApi.delete(row.id);
    Notifier.messageSuccess('已删除');
    await query();
  } catch (e) {
    editor.addError(e as Error);
  }
};

const handlePdfSelected = async (uploadFile: UploadFile) => {
  const file = uploadFile.raw;
  if (!file) return;
  try {
    const saved = await invoiceApi.importPdf(file);
    if (saved) {
      Notifier.messageSuccess('导入成功');
      editor.edit(normalizeInvoiceDto(saved));
    }
    await query();
  } catch {
    // 失败提示由 apiClient.upload 统一弹出
  }
};

onMounted(query);
</script>
