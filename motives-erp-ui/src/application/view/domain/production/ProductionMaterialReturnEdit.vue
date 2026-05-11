<template>
  <app-page :is-loading="orderDetail.isLoading" :is-ready="orderDetail.isReady" use-scrollbar>
    <hero-header :title="orderDetail.data?.no ?? '核料单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ orderDetail.data?.factory?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ orderDetail.data?.customer?.shortName ?? '-' }}</span>
          <span v-if="orderDetail.data?.bulkOrder?.no">·</span>
          <span>{{ orderDetail.data?.bulkOrder?.no ?? '' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ProductionMaterialReturnStatus" :value="orderDetail.data?.status" text />
        </hero-stat>
        <hero-stat label="订单编号">
          <bulk-order-link v-if="orderDetail.data?.bulkOrder?.no" :no="orderDetail.data.bulkOrder.no" />
          <span v-else>-</span>
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="permissions.submit()" :icon="Check" :loading="orderDetail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="permissions.revoke()" :icon="Close" :loading="orderDetail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="permissions.delete()" :icon="Delete" :loading="orderDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="DataLine" title="核料单信息" :is-loading="orderDetail.isLoading">
        <div v-if="orderDetail.isReady" class="grid grid-cols-4 gap-x-8 gap-y-2">
          <el-form-item label="加工厂">
            <span>{{ orderDetail.data?.factory?.shortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="客户">
            <span>{{ orderDetail.data?.customer?.shortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="订单编号">
            <bulk-order-link v-if="orderDetail.data?.bulkOrder?.no" :no="orderDetail.data.bulkOrder.no" />
            <span v-else>-</span>
          </el-form-item>
        </div>
      </app-panel>

      <app-panel :icon="List" title="核料明细">
        <template #buttons>
          <el-button v-if="permissions.canEdit()" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleSaveItems">保存明细</el-button>
        </template>
        <el-table :data="requests" border empty-text="暂无核料明细" row-key="id" show-overflow-tooltip>
          <el-table-column label="品号" prop="material.internalArticle" min-width="120" v-slot="{ row }">
            <span>{{ row.material?.internalArticle || row.material?.name || '-' }}</span>
          </el-table-column>
          <el-table-column label="开票品名" prop="material.invoiceName" min-width="120" v-slot="{ row }">
            <span>{{ row.material?.invoiceName || '-' }}</span>
          </el-table-column>
          <el-table-column label="用途" prop="purpose" min-width="100" v-slot="{ row }">
            <span>{{ row.purpose || '-' }}</span>
          </el-table-column>
          <el-table-column label="规格" prop="material.specification" width="100" v-slot="{ row }">
            <span>{{ row.material?.specification || '-' }}</span>
          </el-table-column>
          <el-table-column label="纱织" prop="material.construction" width="90" v-slot="{ row }">
            <span>{{ row.material?.construction || '-' }}</span>
          </el-table-column>
          <el-table-column label="密度" prop="material.density" width="90" v-slot="{ row }">
            <span>{{ row.material?.density || '-' }}</span>
          </el-table-column>
          <el-table-column label="克重" prop="material.weight" width="80" align="right" v-slot="{ row }">
            <span>{{ row.material?.weight != null ? row.material.weight : '-' }}</span>
          </el-table-column>
          <el-table-column label="颜色" prop="material.color" width="100" v-slot="{ row }">
            <span>{{ row.material?.color || '-' }}</span>
          </el-table-column>
          <el-table-column label="领料数量" align="right" width="140" v-slot="{ row }">
            <span>{{ formatDualUnitQty(row.receivedQty, row.material, true) }}</span>
          </el-table-column>
          <el-table-column label="理论消耗" align="right" width="140" v-slot="{ row }">
            <span class="text-orange-600">{{ formatDualUnitQty(row.expectedConsumeQty, row.material, true) }}</span>
          </el-table-column>
          <el-table-column label="理论余料" align="right" width="140" v-slot="{ row }">
            <span class="text-red-600">{{ formatDualUnitQty(row.expectedRemainQty, row.material, true) }}</span>
          </el-table-column>
          <el-table-column label="实际余料" align="right" width="160">
            <template v-slot="{ row }">
              <div v-if="permissions.canEdit()" class="flex items-center space-x-1">
                <el-input-number v-model="row.actualRemainQty" :min="0" :precision="2" :controls="false" size="small" class="flex-1" />
                <span class="text-xs text-gray-500">{{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit || '') || row.material?.purchaseUnit }}</span>
              </div>
              <span v-else>{{ formatDualUnitQty(row.actualRemainQty, row.material, false) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="实际消耗" align="right" width="140" v-slot="{ row }">
            <span>{{ formatDualUnitQty(row.actualConsumeQty, row.material, false) }}</span>
          </el-table-column>
          <el-table-column label="业务备注" min-width="120">
            <template v-slot="{ row }">
              <el-input v-if="permissions.canEdit()" v-model="row.businessRemark" type="textarea" :autosize="{ minRows: 1, maxRows: 3 }" size="small" />
              <span v-else>{{ row.businessRemark }}</span>
            </template>
          </el-table-column>
          <el-table-column label="工厂备注" min-width="120">
            <template v-slot="{ row }">
              <el-input v-if="permissions.canEdit()" v-model="row.factoryRemark" type="textarea" :autosize="{ minRows: 1, maxRows: 3 }" size="small" />
              <span v-else>{{ row.factoryRemark }}</span>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import { Check, Close, DataLine, Delete, List } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import type { ProductionMaterialReturnDto } from '@/application/model/dto/ProductionMaterialReturnDto';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import productionMaterialReturnApi from '@/application/api/productionMaterialReturnApi.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import Notifier from '@/framework/util/Notifier.ts';
import utils from '@/framework/util/Utils.ts';
import ProductionMaterialReturnService from '@/application/service/ProductionMaterialReturnService.ts';

const props = defineProps<{ id: number }>();
const emits = defineEmits(['deleted', 'saved']);

const orderDetail = useDataDetail<ProductionMaterialReturnDto>();
const requests = ref<ProductionMaterialRequestDto[]>([]);

const permissions = {
  canEdit() {
    return !!orderDetail.data?.id && ProductionMaterialReturnService.canEdit(orderDetail.data);
  },
  submit() {
    return !!orderDetail.data?.id && ProductionMaterialReturnService.canSubmit(orderDetail.data);
  },
  revoke() {
    return !!orderDetail.data?.id && ProductionMaterialReturnService.canRevoke(orderDetail.data);
  },
  delete() {
    return !!orderDetail.data?.id && ProductionMaterialReturnService.canDelete(orderDetail.data);
  },
};

const formatQty = (val?: number | null) => (val != null ? utils.formatter.number(val, { digits: 2 }) : '-');

/**
 * 格式化双单位数量显示
 * @param qty 数量值
 * @param material 物料信息
 * @param isBaseUnit true=基本单位数量, false=采购单位数量
 */
const formatDualUnitQty = (qty?: number | null, material?: Partial<MaterialDto>, isBaseUnit: boolean = true) => {
  if (qty == null || qty === 0) return '-';
  
  const baseUnitCode = material?.baseUnit || '';
  const purchaseUnitCode = material?.purchaseUnit || '';
  const conversionRate = material?.conversionRate || 1;
  
  const baseUnit = BizDictionary.MaterialUnit.findLabel(baseUnitCode) || baseUnitCode;
  const purchaseUnit = BizDictionary.MaterialUnit.findLabel(purchaseUnitCode) || purchaseUnitCode;
  
  if (conversionRate === 1 || !purchaseUnitCode || baseUnitCode === purchaseUnitCode) {
    const qtyStr = utils.formatter.number(qty, { digits: 2 });
    return `${qtyStr} ${baseUnit}`;
  }
  
  // 计算双单位数量
  let baseQty: number, purchaseQty: number;
  if (isBaseUnit) {
    // 输入是基本单位数量，需要转换为采购单位
    baseQty = qty;
    purchaseQty = qty / conversionRate;
  } else {
    // 输入是采购单位数量，需要转换为基本单位
    purchaseQty = qty;
    baseQty = qty * conversionRate;
  }
  
  const purchaseQtyStr = utils.formatter.number(purchaseQty, { digits: 2 });
  const baseQtyStr = utils.formatter.number(baseQty, { digits: 2 });
  
  // 展示格式：采购单位优先，附带基本单位
  return `${purchaseQtyStr} ${purchaseUnit} (${baseQtyStr} ${baseUnit})`;
};

const loadOrder = async () => {
  try {
    orderDetail.startLoading();
    const order = await productionMaterialReturnApi.getById(props.id);
    orderDetail.load(order);

    const requestList = await productionMaterialReturnApi.getRequests(props.id);
    requests.value = requestList;
  } finally {
    orderDetail.finishLoading();
  }
};

const handleSaveItems = async () => {
  if (!requests.value.length) {
    Notifier.messageWarning('暂无核料明细');
    return;
  }
  const payload = requests.value.map(i => ({
    id: i.id,
    actualRemainQty: i.actualRemainQty,
    businessRemark: i.businessRemark,
    factoryRemark: i.factoryRemark,
  }));
  try {
    orderDetail.startWriting();
    const saved = await productionMaterialReturnApi.updateItems(props.id, payload);
    orderDetail.merge(saved);
    
    // 重新加载明细数据，刷新实际消耗等计算字段
    const requestList = await productionMaterialReturnApi.getRequests(props.id);
    requests.value = requestList;
    
    Notifier.messageSuccess('明细已保存');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确认提交核料单吗？提交后将按实际余量计算消耗。');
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

onMounted(loadOrder);
</script>
