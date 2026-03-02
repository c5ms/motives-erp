<template>
  <app-page :is-loading="orderDetail.isLoading" :is-ready="orderDetail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="canEditAndSubmit" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button v-if="isCompleted" :icon="Close" :loading="orderDetail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="canEditAndSubmit" :icon="Delete" :loading="orderDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel :icon="ChartStock" :is-loading="orderDetail.isLoading" title="核料单信息">
        <template #title>
          <span v-if="orderDetail.data!.no" class="ml-2">{{ orderDetail.data!.no }}</span>
          <app-dict-render :dictionary="SysDictionary.ProductionMaterialReturnStatus" :value="orderDetail.data!.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button v-if="canEditAndSubmit" :icon="Check" :loading="orderDetail.isWriting" type="success" @click="handleSaveItems">保存明细</el-button>
        </template>
        <div class="grid grid-cols-4 gap-x-8 gap-y-2">
          <el-form-item label="加工厂">
            <span>{{ orderDetail.data!.factory?.shortName }}</span>
          </el-form-item>
          <el-form-item label="客户">
            <span>{{ orderDetail.data!.customer?.shortName }}</span>
          </el-form-item>
          <el-form-item label="订单编号">
            <bulk-order-link v-if="orderDetail.data!.bulkOrder?.no" :no="orderDetail.data!.bulkOrder.no"/>
            <span v-else>-</span>
          </el-form-item>
        </div>
      </app-panel>

      <app-panel :icon="List" title="核料明细">
        <el-table :data="orderDetail.data!.items || []" border empty-text="暂无核料明细" row-key="id" show-overflow-tooltip>
          <el-table-column label="品号" prop="material.internalArticle" min-width="120" v-slot="{row}">
            <span>{{ row.material?.internalArticle || row.material?.name || '-' }}</span>
          </el-table-column>
          <el-table-column label="规格" prop="material.specification" width="100" v-slot="{row}">
            <span>{{ row.material?.specification || '-' }}</span>
          </el-table-column>
          <el-table-column label="纱织" prop="material.construction" width="90" v-slot="{row}">
            <span>{{ row.material?.construction || '-' }}</span>
          </el-table-column>
          <el-table-column label="密度" prop="material.density" width="90" v-slot="{row}">
            <span>{{ row.material?.density || '-' }}</span>
          </el-table-column>
          <el-table-column label="克重" prop="material.weight" width="80" align="right" v-slot="{row}">
            <span>{{ row.material?.weight != null ? row.material.weight : '-' }}</span>
          </el-table-column>
          <el-table-column label="颜色" prop="material.color" width="100" v-slot="{row}">
            <span>{{ row.material?.color || '-' }}</span>
          </el-table-column>
          <el-table-column label="领料数量" prop="receivedQty" align="right" width="100" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="理论消耗" prop="expectedConsumeQty" align="right" width="100" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="理论余料" prop="expectedRemainQty" align="right" width="100" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="实际余料" align="right" width="120">
            <template v-slot="{row}">
              <el-input-number v-if="canEditAndSubmit" v-model="row.actualRemainQty" :min="0" :precision="2" :controls="false" size="small" class="w-full"/>
              <span v-else>{{ formatQty(row.actualRemainQty) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="实际消耗" prop="actualConsumeQty" align="right" width="100" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="业务备注" min-width="120">
            <template v-slot="{row}">
              <el-input v-if="canEditAndSubmit" v-model="row.businessRemark" type="textarea" :autosize="{minRows:1,maxRows:3}" size="small"/>
              <span v-else>{{ row.businessRemark }}</span>
            </template>
          </el-table-column>
          <el-table-column label="工厂备注" min-width="120">
            <template v-slot="{row}">
              <el-input v-if="canEditAndSubmit" v-model="row.factoryRemark" type="textarea" :autosize="{minRows:1,maxRows:3}" size="small"/>
              <span v-else>{{ row.factoryRemark }}</span>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed} from "vue";
import {ChartStock, Check, Close, Delete, List} from "@icon-park/vue-next";
import AppPage from "@/framework/layout/AppPage.vue";
import type {ProductionMaterialReturnDto} from "@/application/model/dto/ProductionMaterialReturnDto"
import productionMaterialReturnApi from "@/application/api/productionMaterialReturnApi.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import Notifier from "@/framework/util/Notifier.ts";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits(['deleted', 'saved']);

const orderDetail = useDataDetail<ProductionMaterialReturnDto>();
const isPending = computed(() => orderDetail.data?.status === 'PENDING');
const isCompleted = computed(() => orderDetail.data?.status === 'COMPLETED');
const isCanceled = computed(() => orderDetail.data?.status === 'CANCELED');
const canEditAndSubmit = computed(() => isPending.value || isCanceled.value);

const formatQty = (val?: number | null) => (val != null ? utils.formatter.number(val, {digits: 2}) : '-');

const loadOrder = async () => {
  try {
    orderDetail.startLoading();
    const order = await productionMaterialReturnApi.getById(props.id);
    orderDetail.load(order);
  } finally {
    orderDetail.finishLoading();
  }
};

const handleSaveItems = async () => {
  const items = orderDetail.data?.items;
  if (!items?.length) {
    Notifier.messageWarning('暂无核料明细');
    return;
  }
  const payload = items.map(i => ({
    id: i.id,
    actualRemainQty: i.actualRemainQty,
    businessRemark: i.businessRemark,
    factoryRemark: i.factoryRemark
  }));
  try {
    orderDetail.startWriting();
    const saved = await productionMaterialReturnApi.updateItems(props.id, payload);
    orderDetail.merge(saved);
    Notifier.messageSuccess('明细已保存');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确认提交核料单吗？提交后将按实际余量计算消耗并扣减库存。');
  try {
    orderDetail.startWriting();
    const saved = await productionMaterialReturnApi.submit(props.id);
    orderDetail.merge(saved);
    Notifier.messageSuccess('核料单已提交');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确认撤销该核料单吗？撤销后将恢复为待完成状态。');
  try {
    orderDetail.startWriting();
    const saved = await productionMaterialReturnApi.revoke(props.id);
    orderDetail.merge(saved);
    Notifier.messageSuccess('核料单已撤销');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确认删除该核料单吗？删除后将恢复排产的核料状态。');
  try {
    orderDetail.startWriting();
    await productionMaterialReturnApi.delete(props.id);
    Notifier.messageSuccess('核料单已删除');
    emits('deleted');
  } finally {
    orderDetail.finishWriting();
  }
};

loadOrder();
</script>
