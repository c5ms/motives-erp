<template>
  <app-panel :icon="Document" title="订舱单据">
    <template #buttons>
      <div class="flex flex-row items-center gap-2">
        <el-button
          :disabled="!bookingId || generating"
          :icon="DocumentAdd"
          :loading="generating"
          type="primary"
          @click="handleGenerate"
        >
          生成
        </el-button>
        <el-button :disabled="!selectedRow?.id" :icon="Download" @click="handleExport">导出</el-button>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </template>
    <el-table
      :data="rows"
      border
      highlight-current-row
      row-key="id"
      @current-change="selectedRow = $event ?? null"
    >
      <el-table-column prop="invoiceNo" label="发票号" min-width="120" />
      <el-table-column prop="goodType" label="来源" width="90" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
      <el-table-column prop="groupSplitLabel" label="分组分票标注" min-width="120" />
      <el-table-column prop="createAt" label="生成时间" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)" />
      <el-table-column prop="remark" label="备注" min-width="140" />
      <el-table-column label="操作" width="180" fixed="right" align="center">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="handleEditDeclarationElements(row)">申报要素</el-button>
          <el-button size="small" type="primary" @click="handleExportRow(row)">导出</el-button>
        </template>
      </el-table-column>
    </el-table>

    <delivery-booking-declaration-elements-dialog
      v-model="declarationDialogVisible"
      :booking-file-id="selectedDeclarationFileId"
      :good-type="selectedDeclarationGoodType"
      @saved="load"
    />
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue";
import { Document, DocumentAdd, Download, Refresh } from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import { SystemFormats } from "@/application/common/const.ts";
import type { DeliveryBookingFileDto } from "@/application/api/deliveryBookingApi";
import deliveryBookingApi from "@/application/api/deliveryBookingApi.ts";
import DeliveryBookingDeclarationElementsDialog from "@/application/view/domain/delivery/DeliveryBookingDeclarationElementsDialog.vue";

const props = defineProps<{
  bookingId: number | undefined;
}>();

const rows = ref<DeliveryBookingFileDto[]>([]);
const generating = ref(false);
const selectedRow = ref<DeliveryBookingFileDto | null>(null);
const declarationDialogVisible = ref(false);
const selectedDeclarationFileId = ref<number | null>(null);
const selectedDeclarationGoodType = ref<string | undefined>(undefined);

const load = async () => {
  if (!props.bookingId) {
    rows.value = [];
    return;
  }
  rows.value = await deliveryBookingApi.listDocuments(props.bookingId);
};

const handleGenerate = async () => {
  if (!props.bookingId) {
    notifier.messageWarning("订舱信息未加载完成");
    return;
  }
  try {
    generating.value = true;
    await deliveryBookingApi.generateDocuments(props.bookingId);
    notifier.messageSuccess("生成成功");
    await load();
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? "生成失败");
  } finally {
    generating.value = false;
  }
};

const handleExportRow = (row: DeliveryBookingFileDto) => {
  if (!row?.id) {
    notifier.messageWarning("请选择有效记录后再导出");
    return;
  }
  deliveryBookingApi.exportDocument(row.id);
};

const handleExport = () => {
  if (!selectedRow.value?.id) {
    notifier.messageWarning("请先选择一条记录");
    return;
  }
  deliveryBookingApi.exportDocument(selectedRow.value.id);
};

const handleEditDeclarationElements = (row: DeliveryBookingFileDto) => {
  if (!row?.id) {
    notifier.messageWarning("请选择有效记录");
    return;
  }
  selectedDeclarationFileId.value = row.id;
  selectedDeclarationGoodType.value = row.goodType;
  declarationDialogVisible.value = true;
};

watch(
  () => props.bookingId,
  () => {
    load();
  },
  { immediate: true }
);
</script>
