<template>
  <app-page v-show="!id">
    <app-grid-view :grid="requestGrid" pagination query-form-label-width="6em" show-query-form @query="queryRequest">
      <template #title>
        <el-button
          :disabled="requestGrid.selection.length < 1 || !canAcceptSelection"
          :loading="isAccepting"
          type="primary"
          @click="handleAcceptBatch"
        >
          受理（{{ requestGrid.selection.length }}）
        </el-button>
      </template>
      <template #form>
        <app-grid-param label="大货出运单ID">
          <el-input v-model.number="requestGridParams.query.bulkShipmentId" clearable placeholder="大货出运单ID"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="requestGridParams.query.status" :dictionary="SysDictionary.DeliveryRequestStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRequest()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryRequest(true)">重置</el-button>
      </template>

      <template #data>
        <el-table
          :data="requestGrid.rows"
          border
          height="100%"
          highlight-current-row
          row-key="id"
          show-overflow-tooltip
          @selection-change="(rows: DeliveryRequestDto[]) => requestGrid.select(rows)"
        >
          <el-table-column type="selection" width="55" align="center"/>
          <el-table-column label="ID" prop="id" width="100" :formatter="appGridFormatter.link(handleOpenDetail)"/>
          <el-table-column label="出运类型" prop="deliveryType" width="100" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)"/>
          <el-table-column label="出运编号" prop="bulkShipmentNo" width="140" :formatter="appGridFormatter.onEmpty('-')"/>
          <el-table-column label="走货发票号" prop="invoiceNo" width="120" :formatter="appGridFormatter.onEmpty('-')"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryRequestStatus)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)" align="center"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)" align="center"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <delivery-request-detail v-if="!!id" :id="id" @back="backToList"/>
</template>

<script lang="ts" setup>
import {computed, onMounted, ref} from "vue";
import {useRouter} from "vue-router";
import {Search, Undo} from "@icon-park/vue-next";
import deliveryRequestApi from '@/application/api/deliveryRequestApi.ts';
import type DeliveryRequestDto from '@/application/model/dto/DeliveryRequestDto.ts';
import type DeliveryRequestQuery from '@/application/model/query/DeliveryRequestQuery.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import {SystemFormats, SystemPages} from "@/application/common/const.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import DeliveryRequestDetail from "@/application/view/domain/logistics/DeliveryRequestDetail.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import notifier from "@/framework/util/Notifier.ts";

const router = useRouter();
const requestGrid = useDataGrid<DeliveryRequestDto>();
const requestGridParams = useDataGridParams<DeliveryRequestQuery>({});
const { id, backToList, openById } = useOpenById();
const isAccepting = ref(false);

const canAcceptSelection = computed(() => {
  const sel = requestGrid.selection as DeliveryRequestDto[];
  if (!sel.length) return false;
  return sel.every(r => r.status === 'PENDING');
});

const queryRequest = async (reset: boolean = false) => {
  try {
    reset && requestGridParams.reset();
    requestGrid.startLoading();
    const result = await deliveryRequestApi.query(requestGridParams.query, requestGrid.page);
    requestGrid.updatePage(result);
  } finally {
    requestGrid.finishLoading();
  }
};

function handleOpenDetail(row: DeliveryRequestDto) {
  if (row?.id) openById(row.id);
}

async function handleAcceptBatch() {
  const sel = requestGrid.selection as DeliveryRequestDto[];
  if (!sel.length || !canAcceptSelection.value) return;
  const ids = sel.map(r => r.id!).filter((id): id is number => id != null);
  try {
    await notifier.messageConfirm('确认受理所选 ' + ids.length + ' 个出运申请？将新建货运单并加入，须为同一客户、同一运输方式。');
    isAccepting.value = true;
    const order = await deliveryRequestApi.acceptBatch(ids);
    await queryRequest();
    notifier.messageSuccess('已受理并生成货运单');
    if (order?.id) {
      router.push({ path: '/DeliveryOrderMgr', query: { id: String(order.id) } });
    }
  } catch (e) {
    notifier.messageError((e as Error)?.message || '受理失败');
  } finally {
    isAccepting.value = false;
  }
}

defineOptions({ name: SystemPages.delivery_request_mgr });
onMounted(queryRequest);
</script>
