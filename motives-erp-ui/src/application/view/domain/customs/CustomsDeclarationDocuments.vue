<template>
  <app-panel :icon="Document" title="报关单据">
    <template #buttons>
      <div class="flex flex-row items-center gap-2">
        <el-button :disabled="!declarationId || generating" :icon="DocumentAdd" :loading="generating" type="primary" @click="handleGenerate">生成</el-button>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </template>
    <el-table :data="rows" border highlight-current-row row-key="id" @current-change="selectedRow = $event ?? null">
      <el-table-column label="加贸手册号/发票号" min-width="120">
        <template #default="{ row }">
          {{ row.goodType === 'BULK' ? row.groupEmlNo || '-' : row.invoiceNo || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="goodType" label="来源" width="90" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
      <el-table-column prop="groupSplitLabel" label="分组分票标注" min-width="120" />
      <el-table-column prop="createAt" label="生成时间" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
      <el-table-column prop="remark" label="备注" min-width="140" />
      <el-table-column label="操作" width="180" fixed="right" align="center">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="handleEditDeclarationElements(row)">申报要素</el-button>
          <el-button size="small" type="primary" @click="handleExportRow(row)">海运单据导出</el-button>
        </template>
      </el-table-column>
    </el-table>

    <customs-declaration-declaration-elements-dialog v-model="declarationDialogVisible" :declaration-file-id="selectedDeclarationFileId" :good-type="selectedDeclarationGoodType" @saved="load" />
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Document, DocumentAdd, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import type { CustomsDeclarationFileDto } from '@/application/api/customsDeclarationApi';
import customsDeclarationApi from '@/application/api/customsDeclarationApi.ts';
import CustomsDeclarationDeclarationElementsDialog from '@/application/view/domain/customs/CustomsDeclarationDeclarationElementsDialog.vue';

const props = defineProps<{
  declarationId: number | undefined;
}>();

const rows = ref<CustomsDeclarationFileDto[]>([]);
const generating = ref(false);
const selectedRow = ref<CustomsDeclarationFileDto | null>(null);
const declarationDialogVisible = ref(false);
const selectedDeclarationFileId = ref<number | null>(null);
const selectedDeclarationGoodType = ref<string | undefined>(undefined);

const load = async () => {
  if (!props.declarationId) {
    rows.value = [];
    return;
  }
  rows.value = await customsDeclarationApi.listDocuments(props.declarationId);
};

const handleGenerate = async () => {
  if (!props.declarationId) {
    notifier.messageWarning('报关受理信息未加载完成');
    return;
  }
  try {
    generating.value = true;
    await customsDeclarationApi.generateDocuments(props.declarationId);
    notifier.messageSuccess('生成成功');
    await load();
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '生成失败');
  } finally {
    generating.value = false;
  }
};

const handleExportRow = (row: CustomsDeclarationFileDto) => {
  if (!row?.id) {
    notifier.messageWarning('请选择有效记录后再导出');
    return;
  }
  customsDeclarationApi.exportDocument(row.id);
};

const handleEditDeclarationElements = (row: CustomsDeclarationFileDto) => {
  if (!row?.id) {
    notifier.messageWarning('请选择有效记录');
    return;
  }
  selectedDeclarationFileId.value = row.id;
  selectedDeclarationGoodType.value = row.goodType;
  declarationDialogVisible.value = true;
};

watch(
  () => props.declarationId,
  () => {
    load();
  },
  { immediate: true },
);
</script>
