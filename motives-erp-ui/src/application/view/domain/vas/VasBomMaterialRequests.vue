<template>
  <app-panel :icon="Odometer">
    <template #title>
      <div class="flex items-center w-full justify-between space-x-2">
        <span>采购需求</span>
        <el-button
          :loading="loading.isLoading"
          :disabled="!vasBom?.items?.length"
          type="primary"
          @click="handleCalculate()"
        >
          计算物料需求
        </el-button>
      </div>
    </template>
    <el-table v-loading="loading.isLoading" :data="requests" border empty-text="暂无物料需求（请先配置SKU物料，然后点击上方「计算物料需求」）" row-key="id" show-overflow-tooltip>
      <el-table-column v-slot="{row}" type="expand" width="50">
        <div class="p-4 pl-12 bg-sky-100">
          <MaterialRequestSchedules :request="row"/>
        </div>
      </el-table-column>
      <el-table-column label="#" prop="id" width="60"/>
      <el-table-column v-slot="{row}" label="订单" width="120">
        <span>{{ row.bulkOrder?.no || '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="用途" width="80">
        <span>{{ row.items?.[0]?.vasBomItem?.purpose || '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料" min-width="280">
        <material-cell :material="row.material" :columns="2" show-main border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="供应商" width="120">
        <span>{{ row.supplier?.shortName || row.supplier?.name || '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="客户指定" width="80">
        <app-tag v-if="row.isCustomerSpecified" type="warning" size="small">客户指定</app-tag>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="demandQty" width="100"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="已采购" width="100">
        <template #default="{row}">
          <span>{{ (row.purchaseQty || 0) + (row.transferQty || 0) }}</span>
        </template>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" label="规划进度" width="160">
        <progress-line :total="row.demandQty" :value="(row.purchaseQty||0)+(row.transferQty||0)" warning-if-overflow/>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" label="采购单位" width="80">
        <span>{{ row.material?.purchaseUnit || '-' }}</span>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="转换比率" prop="material.conversionRate" width="80"/>
      <el-table-column v-slot="{row}" align="center" label="采购完成" width="100">
        <app-tag v-if="row.isPurchased" type="success">已采购</app-tag>
        <app-tag v-else type="info">未采购</app-tag>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="120">
        <el-button-group>
          <el-button  :icon="ShoppingCart" size="small" @click="handleOpenScheduler(row)">采购/调拨</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>

  <app-panel :icon="OfficeBuilding" class="mt-2">
    <template #title>
      <span>发料需求</span>
    </template>
    <el-table v-loading="productionLoading.isLoading" :data="productionRequests" border empty-text="暂无生产需求（需先计算物料需求，且有排产计划）" row-key="id" show-overflow-tooltip>
      <el-table-column label="#" prop="id" width="60"/>
      <el-table-column v-slot="{row}" label="工厂" width="120">
        <span>{{ row.factory?.shortName || row.factory?.name || '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="订单" width="120">
        <span>{{ row.bulkOrder?.no || '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="用途" width="80">
        <span>{{ row.vasBomItem?.purpose || row.bulkMaterial?.purpose || '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料" min-width="280">
        <material-cell :material="row.material" :columns="2" show-main border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="供应商" width="120">
        <span>{{ row.supplier?.shortName || row.supplier?.name || '-' }}</span>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="productionDemandQty" width="100"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="已收数量" prop="receivedQty" width="100"/>
      <el-table-column v-slot="{row}" align="center" label="收料进度" width="160">
        <progress-line :total="row.productionDemandQty" :value="row.receivedQty" warning-if-overflow/>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" label="齐料状态" width="80">
        <app-tag v-if="row.isReady" type="success">已齐料</app-tag>
        <app-tag v-else type="info">待收料</app-tag>
      </el-table-column>
    </el-table>
  </app-panel>

  <el-dialog v-model="schedulerVisible" :title="`物料采购规划 #${selectedRequest?.id || ''}`" width="1360px" top="5vh" destroy-on-close>
    <MaterialScheduler v-if="selectedRequest" :request="selectedRequest" @saved="handleSchedulerSaved"/>
  </el-dialog>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {OfficeBuilding, Odometer, ShoppingCart} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppTag from "@/framework/component/AppTag.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import MaterialScheduler from "@/application/view/domain/material/MaterialScheduler.vue";
import MaterialRequestSchedules from "@/application/view/domain/material/MaterialRequestSchedules.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import vasBomApi from "@/application/api/vasBomApi.ts";
import materialRequestApi from "@/application/api/materialRequestApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import type {VasBomDto} from "@/application/model/dto/VasBomDto";
import type {MaterialRequestDto} from "@/application/model/dto/MaterialRequestDto";
import type {ProductionMaterialRequestDto} from "@/application/model/dto/ProductionMaterialRequestDto";

const props = defineProps<{ vasBom: VasBomDto }>();
const emits = defineEmits<{ calculated: [vasBom: VasBomDto] }>();

const loading = useLoading();
const productionLoading = useLoading();
const requests = ref<MaterialRequestDto[]>([]);
const productionRequests = ref<ProductionMaterialRequestDto[]>([]);
const schedulerVisible = ref(false);
const selectedRequest = ref<MaterialRequestDto | null>(null);

const load = async () => {
  if (!props.vasBom?.id) return;
  try {
    loading.startLoading();
    productionLoading.startLoading();
    requests.value = await vasBomApi.listMaterialRequests(props.vasBom.id);
    productionRequests.value = await vasBomApi.listProductionMaterialRequests(props.vasBom.id);
  } finally {
    loading.finishLoading();
    productionLoading.finishLoading();
  }
};

const handleCalculate = async () => {
  await Notifier.messageConfirm('将根据当前SKU物料配置计算物料需求，是否继续？');
  try {
    loading.startLoading();
    productionLoading.startLoading();
    const result = await vasBomApi.calculateMaterialRequest(props.vasBom.id!);
    requests.value = result.materialRequests;
    productionRequests.value = result.productionMaterialRequests || [];
    emits('calculated', result.vasBom);
    Notifier.messageSuccess('物料需求已计算');
  } finally {
    loading.finishLoading();
    productionLoading.finishLoading();
  }
};

const handleOpenScheduler = async (row: MaterialRequestDto) => {
  try {
    const detail = await materialRequestApi.getById(row.id!);
    selectedRequest.value = detail;
    schedulerVisible.value = true;
  } catch (e) {
    Notifier.messageError('加载物料需求详情失败');
  }
};

const handleSchedulerSaved = async () => {
  await load();
};

watch(() => [props.vasBom?.id, props.vasBom?.version], load, {immediate: true});
</script>
