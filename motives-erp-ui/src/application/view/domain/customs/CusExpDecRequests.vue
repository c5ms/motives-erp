<template>
  <app-panel :icon="List" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>关联报关委托</span>
      （<span>{{ requests.length }} 个</span>）
    </template>
    <template #buttons>
      <el-button :disabled="!CusExpDecService.canAddRequests(dec)" :icon="Plus" type="primary" @click="showSelector = true">添加委托</el-button>
      <el-button :icon="Refresh" @click="loadRequests()">刷新</el-button>
    </template>

    <el-table :data="requests" border empty-text="暂无关联委托" row-key="id" show-overflow-tooltip>
      <el-table-column label="委托编号" prop="no" width="130"/>
      <el-table-column label="币种" prop="currency" width="80" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
      <el-table-column label="汇率" prop="exchangeRate" width="90" align="right" :formatter="appGridFormatter.number(4)"/>
      <el-table-column label="发票号" prop="invoiceNos" min-width="140" :formatter="appGridFormatter.array('/')"/>
      <el-table-column label="状态" prop="status" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.CusExpRequestStatus)"/>
      <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
      <el-table-column v-if="CusExpDecService.canAddRequests(dec)" align="center" fixed="right" label="操作" width="90">
        <template #default="{ row }">
          <el-button :icon="Delete" type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showSelector" title="选择报关委托" width="800px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="availableGrid.isLoading" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table :data="availableGrid.rows" border
                empty-text="暂无可添加的委托"
                row-key="id"
                show-overflow-tooltip
                @selection-change="(sel: CusExpRequestDto[]) => availableGrid.select(sel)">
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="委托编号" prop="no" width="130"/>
        <el-table-column label="币种" prop="currency" width="80" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
        <el-table-column label="汇率" prop="exchangeRate" width="90" align="right" :formatter="appGridFormatter.number(4)"/>
        <el-table-column label="发票号" prop="invoiceNos" min-width="140" :formatter="appGridFormatter.array('/')"/>
        <el-table-column label="状态" prop="status" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.CusExpRequestStatus)"/>
        <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ availableGrid.selection.length }} 个</span>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="availableGrid.selection.length === 0" type="primary" @click="handleConfirmAdd">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Delete, List, Plus, Refresh} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type { CusExpDecDto } from "@/application/model/dto/CusExpDecDto.ts"
import type { CusExpRequestDto } from "@/application/model/dto/CusExpRequestDto.ts"
import cusExpDecApi from "@/application/api/cusExpDecApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import CusExpDecService from "@/application/service/CusExpDecService.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {SystemFormats} from "@/application/common/const.ts";

const props = defineProps<{
  dec: CusExpDecDto;
}>();

const emits = defineEmits<{ (e: "requests-changed"): void }>();

const loading = useLoading();
const showSelector = ref(false);
const availableGrid = useDataGrid<CusExpRequestDto>();
const requests = ref<CusExpRequestDto[]>([]);

const loadRequests = async () => {
  if (!props.dec?.id) return;
  try {
    loading.startLoading();
    requests.value = await cusExpDecApi.listBoundCusExpRequests(props.dec.id);
  } finally {
    loading.finishLoading();
  }
};

const loadAvailable = async () => {
  if (!props.dec?.id) return;
  try {
    availableGrid.startLoading();
    const rows = await cusExpDecApi.listAvailableCusExpRequests(props.dec.id);
    availableGrid.updateRows(rows);
  } finally {
    availableGrid.finishLoading();
  }
};

const handleConfirmAdd = async () => {
  const selected = availableGrid.selection;
  if (selected.length === 0) {
    Notifier.messageWarning("请选择要添加的委托");
    return;
  }
  try {
    await cusExpDecApi.addCusExpRequests(props.dec.id!, selected.map((r) => r.id!));
    Notifier.messageSuccess("已添加");
    showSelector.value = false;
    await loadRequests();
    emits("requests-changed");
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "添加失败");
  }
};

const handleRemove = async (row: CusExpRequestDto) => {
  await Notifier.messageConfirm("确定要移除该委托吗？");
  await cusExpDecApi.removeCusExpRequests(props.dec.id!, [row.id!]);
  Notifier.messageSuccess("已移除");
  await loadRequests();
  emits("requests-changed");
};

watch(() => props.dec?.version, () => {
  loadRequests();
}, {immediate: true});

watch(showSelector, (val) => {
  if (val) loadAvailable();
  else availableGrid.clear();
});
</script>
