<template>
  <div class="flex h-full  space-x-1">
    <!-- 左侧信息区 -->
    <div class="w-70 shrink-0 flex flex-col space-y-2 h-full bg-gray-100 border-r border-r-gray-200 p-2 ">
      <!-- 采购进度卡片 -->
      <div class="bg-white rounded border border-gray-200 p-3 space-y-1 bg-linear-to-br from-blue-50 to-indigo-50">
        <div class="flex items-center justify-between mb-2">
          <div class="flex items-center space-x-2">
            <app-tag v-if="request.isCompleted" type="success">已完成</app-tag>
            <app-tag v-else type="primary">未完成</app-tag>
          </div>
        </div>
        <div class="mb-2">
          <progress-line :total="request.demandQty || 0" :value="(request.purchaseQty || 0) + (request.transferQty || 0)" percentage-mode warning-if-overflow/>
        </div>
        <div class="grid grid-cols-3 gap-2 text-xs">
          <div class="bg-white/80 backdrop-blur-sm rounded px-2 py-1.5 text-center">
            <div class="text-gray-500 mb-0.5">需求</div>
            <div class="text-gray-800 font-semibold">{{ utils.formatter.number(request.demandQty || 0) }}</div>
          </div>
          <div class="bg-white/80 backdrop-blur-sm rounded px-2 py-1.5 text-center">
            <div class="text-gray-500 mb-0.5">采购</div>
            <div class="text-orange-600 font-semibold">{{ utils.formatter.number(request.purchaseQty || 0) }}</div>
          </div>
          <div class="bg-white/80 backdrop-blur-sm rounded px-2 py-1.5 text-center">
            <div class="text-gray-500 mb-0.5">调拨</div>
            <div class="text-blue-600 font-semibold">{{ utils.formatter.number(request.transferQty || 0) }}</div>
          </div>
        </div>
        <div  class="mt-2 text-xs text-orange-600 text-center bg-orange-50 rounded py-1.5">
          待规划：<span class="font-semibold">{{ utils.formatter.number(request.pendingQty || 0, {digits: 2}) }}</span>
        </div>
      </div>
 
      <!-- 订单信息卡片：大货订料时显示，先读大货订单再通过订单显示排产信息 -->
      <div v-if="request.purpose === MaterialRequestPurpose.PURCHASE_FOR_BULK.name" class="bg-white rounded border border-gray-200 p-3 space-y-1">
        <div class="flex items-center justify-between mb-2">
          <span class="text-sm font-semibold text-gray-700">大货订单</span>
          <app-dict-render :dictionary="sysDictionary.BulkOrderStatus" :value="bulkOrderDetail?.status" text/>
        </div>
        <div class="bg-gray-50 rounded p-2.5">
          <div class="flex justify-between items-center mb-2">
            <span class="text-gray-500 text-xs">订单编号</span>
            <span class="text-gray-800 text-sm font-semibold">{{ bulkOrderDetail?.no || '-' }}</span>
          </div>
          <div class="flex justify-between items-center mb-2">
            <span class="text-gray-500 text-xs">PO 号</span>
            <span class="text-gray-800 text-sm font-semibold">{{ bulkOrderDetail?.po || '-' }}</span>
          </div>
          <div class="flex justify-between items-center">
            <span class="text-gray-500 text-xs">款式</span>
            <span class="text-gray-800 text-sm font-semibold">{{ bulkOrderDetail?.style?.styleNo || '-' }}</span>
          </div>
        </div>
        <div class="bg-gray-50 rounded">
          <div class="grid grid-cols-2 gap-1">
            <div class="bg-blue-50 rounded p-2.5">
              <div class="text-gray-500 text-xs mb-1">订单数量</div>
              <div class="text-gray-800 text-sm font-semibold">{{ bulkOrderDetail?.totalOrderQuantity || '-' }}</div>
            </div>
            <div class="bg-blue-50 rounded p-2.5">
              <div class="text-gray-500 text-xs mb-1">排产状态</div>
              <div class="text-blue-600 text-sm font-semibold">{{ sysDictionary.ProductionScheduleStatus.findLabel(productionSchedule?.status) || '-' }}</div>
            </div>
          </div>
        </div>
        <div>
          <div class="bg-gray-50 rounded p-2.5">
            <div class="text-gray-500 text-xs mb-1.5">排产工厂</div>
            <div class="text-gray-800 text-sm font-semibold">{{ productionSchedule?.factory?.name || '-' }}</div>
          </div>
        </div>
      </div>
      <!-- 备料信息卡片：客户备料/自主备料时显示 -->
      <div v-else-if="request.purpose === MaterialRequestPurpose.PREPARE_FOR_CUSTOMER.name || request.purpose === MaterialRequestPurpose.PREPARE_FOR_INTERNAL.name" class="bg-white rounded border border-gray-200 p-3 space-y-1">
        <div class="flex items-center justify-between mb-2">
          <span class="text-sm font-semibold text-gray-700">备料信息</span>
          <app-tag :type="props.request.purpose === 'PREPARE_FOR_CUSTOMER' ? 'primary' : 'warning'">
            {{ sysDictionary.MaterialRequestPurpose.findLabel(props.request.purpose) || '备料' }}
          </app-tag>
        </div>
        <div class="bg-gray-50 rounded p-2.5 space-y-2">
          <div class="flex justify-between items-center">
            <span class="text-gray-500 text-xs">客户</span>
            <span class="text-gray-800 text-sm font-semibold">{{ props.request.customer?.name || '-' }}</span>
          </div>
          <div class="flex justify-between items-center">
            <span class="text-gray-500 text-xs">款式</span>
            <span class="text-gray-800 text-sm font-semibold">{{ props.request.style?.styleNo || '-' }}</span>
          </div>
          <div class="flex justify-between items-center">
            <span class="text-gray-500 text-xs">客户指定物料</span>
            <span class="text-gray-800 font-semibold">{{ props.request.isCustomerSpecified ? '是' : '否' }}</span>
          </div>
        </div>
        <div class="bg-amber-50 rounded p-2.5 text-xs text-amber-700">
          <div class="flex items-start space-x-1.5">
            <span>ℹ️</span>
            <span>该采购规划为备料需求，无需关联大货订单和排产计划</span>
          </div>
        </div>
      </div>

      <!-- 物料信息卡片 -->
      <div class="bg-white rounded border border-gray-200 p-3 space-y-1 grow">
        <div class="bg-linear-to-r from-amber-50 to-orange-50 rounded p-3">
          <!--          <div class="text-gray-500 text-xs mb-1">物料 ID</div>-->
          <div class="text-lg text-gray-800 font-semibold">#{{ request.material?.id }}</div>
        </div>
        <div class="bg-gray-50 rounded p-2.5">
          <div class="grid grid-cols-2 gap-3">
            <div>
              <div class="text-gray-500 text-xs mb-1">供应商品号</div>
              <div class="text-gray-800 text-sm font-semibold truncate" :title="request.material?.supplierArticle">{{ request.material?.supplierArticle || '-' }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-xs mb-1">内部品号</div>
              <div class="text-gray-800 text-sm font-semibold truncate" :title="request.material?.internalArticle">{{ request.material?.internalArticle || '-' }}</div>
            </div>
          </div>
        </div>
        <div class="bg-gray-50 rounded p-2.5">
          <div class="grid grid-cols-2 gap-3">
            <div>
              <div class="text-gray-500 text-xs mb-1">客户品号</div>
              <div class="text-gray-800 text-sm font-semibold truncate" :title="request.material?.customerArticle">{{ request.material?.customerArticle || '-' }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-xs mb-1">客户指定</div>
              <div class="text-gray-800 font-semibold">{{ request.isCustomerSpecified ? '是' : '否' }}</div>
            </div>
          </div>
        </div>
        <div>
          <div class="bg-gray-50 rounded p-2.5">
            <div class="text-gray-500 text-xs mb-1.5">品名</div>
            <div class="text-gray-800 font-semibold">{{ request.material?.invoiceName || '-' }}</div>
          </div>
        </div>
        <div class="bg-gray-50 rounded p-2.5">
          <div class="grid grid-cols-2 gap-3">
            <div>
              <div class="text-gray-500 text-xs mb-1">颜色</div>
              <div class="text-gray-800 text-sm font-semibold">{{ request.material?.color || '-' }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-xs mb-1">规格</div>
              <div class="text-gray-800 text-sm font-semibold">{{ request.material?.specification || '-' }}</div>
            </div>
          </div>
        </div>
        <div class="bg-gray-50 rounded p-2.5">
          <div class="grid grid-cols-2 gap-3">
            <div>
              <div class="text-gray-500 text-xs mb-1">成分</div>
              <div class="text-gray-800 text-sm font-semibold">{{ request.material?.composition || '-' }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-xs mb-1">克重</div>
              <div class="text-gray-800 text-sm font-semibold">{{ request.material?.weight }} {{ bizDictionary.MaterialUnit.findLabel(request.material?.baseUnit!) }}</div>
            </div>
          </div>
        </div>
        <div class="space-y-2">
          <div class="flex justify-between items-center bg-orange-50 rounded p-2.5">
            <span class="text-gray-600 text-sm">需求数量</span>
            <span class="text-gray-800 font-semibold">{{ request.demandQty }} {{ bizDictionary.MaterialUnit.findLabel(request.material?.baseUnit!) }}</span>
          </div>
        </div>
        <div class="bg-green-50 rounded p-2.5">
          <div class="flex justify-between items-center">
            <span class="text-gray-600 text-sm">参考单价</span>
            <span class="text-green-600 font-semibold">{{ request.material?.price }} {{ bizDictionary.Currency.findLabel(request.material?.purchaseCurrency!) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧操作区 -->
    <div class="grow flex flex-col space-y-1 h-full p-1">
      <!-- 采购计划 -->
      <div class="flex space-x-1 flex-1">
        <app-panel title="已规划采购" class="grow">
          <el-table :data="schedules" border highlight-current-row row-key="id" height="100%" @row-click="handleEditPurchase">
            <el-table-column label="ID" prop="id" align="center" width="80"/>
            <el-table-column label="供应商" width="200" v-slot="{row}">
              <div class="rich-cell-box h-34">
                <supplier-cell :supplier="row.supplier"/>
              </div>
            </el-table-column>
            <el-table-column label="采购物料" v-slot="{row}">
              <div class="rich-cell-box h-34">
                <material-cell :columns="1" :material="row.material" show-main/>
              </div>
            </el-table-column>
            <el-table-column label="到料情况" v-slot="{row}" width="250">
              <div class="rich-cell-box h-34 space-y-1">
                <div class="flex items-center space-x-1 justify-between">
                  <progress-line :total="row.purchaseQuantity || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
                </div>
                <div class="text-xs grid grid-cols-2">
                  <div class="flex items-center space-x-1">
                    <span class="text-gray-500">交期:</span>
                    <span class="text-gray-800 font-semibold">{{ row.deliveryDate || '待定' }}  </span>
                  </div>
                </div>
                <div class="text-xs grid grid-cols-2">
                  <div class="flex items-center space-x-1">
                    <span class="text-gray-500">采购:</span>
                    <span class="text-gray-800 font-semibold">{{ utils.formatter.number(row.purchaseQuantity, {digits: 2}) || '' }}  {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}  </span>
                  </div>
                  <div class="text-xs flex items-center space-x-1">
                    <span class="text-gray-500">到料:</span>
                    <span class="text-orange-600"> {{ utils.formatter.number(getReceivedQtyInPurchaseUnit(row), {digits: 2}) }}   {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}    </span>
                  </div>
                </div>
                <div class="text-xs flex items-center space-x-1 w-full">
                  <span class="text-gray-500">合同:</span>
                  <purchase-contract-cell v-if="row.contract" :contract="row.contract"/>
                  <span v-else class="text-gray-500">未做合同</span>
                </div>
                <div class="text-xs flex items-center space-x-1">
                  <span class="text-gray-500">收料:</span>
                  <span class="text-gray-800 font-semibold">{{ row.receiveFactory?.shortName || '待定' }}  </span>
                </div>
              </div>
            </el-table-column>
          </el-table>
        </app-panel>
        <app-panel :title="purchaseEditor.data.id ? `采购计划 #${purchaseEditor.data.id}` : '采购计划'" class="w-90">
          <template #buttons>
            <el-button :icon="Check" :loading="purchaseEditor.isWriting" type="primary" @click="handleSave">{{ purchaseEditor.data.id ? '更新' : '保存' }}</el-button>
            <el-button v-if="purchaseEditor.data.id" :icon="Delete" type="danger" @click="handleDeletePurchase(purchaseEditor.data)">删除</el-button>
            <el-button v-if="purchaseEditor.data.id" :icon="Close" @click="initializePurchaseEdit">新建计划</el-button>
          </template>
          <el-form :model="purchaseEditor.data" label-width="6em" class="pr-2">
            <el-form-item label="采购物料" required>
              <div class="space-y-1 w-full">
                <material-select-v2 v-model="purchaseEditor.data.materialId" @select="material => purchaseEditor.data.material=material!"/>
                <material-cell v-if="purchaseEditor.data.material" :material="purchaseEditor.data.material" :columns="1" border show-main show-others/>
              </div>
            </el-form-item>
            <el-form-item label="采购交期">
              <el-date-picker v-model="purchaseEditor.data.deliveryDate" format="YYYY-MM-DD" placeholder="待定" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
            </el-form-item>
            <el-form-item label="采购数量" required>
              <el-input v-model="purchaseEditor.data.purchaseQuantity" :min="0" :precision="2" placeholder="采购数量" type="number">
                <template #suffix>
                  {{ bizDictionary.MaterialUnit.findLabel(purchaseEditor.data?.material?.purchaseUnit!) }}
                </template>
                <template #append>
                  <el-button @click="handleAutoAdjustPurchaseQuantity">自动调整</el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item label="收料工厂">
              <factory-select-v2 v-model="purchaseEditor.data.receiveFactoryId"/>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model.trim="purchaseEditor.data.remark" :rows="2" maxlength="200" placeholder="备注" type="textarea"/>
            </el-form-item>
          </el-form>
        </app-panel>
      </div>
      <!-- 调拨计划 -->
      <div v-if="props.request.purpose == MaterialRequestPurpose.PURCHASE_FOR_BULK.name" class="flex space-x-1 flex-1">
        <app-panel title="已规划调拨" class="grow">
          <el-table :data="transfers" border highlight-current-row row-key="id" height="100%" @row-click="handleEditTransfer">
            <el-table-column label="ID" prop="id" align="center" width="80"/>
            <el-table-column label="调出/调入" width="220" v-slot="{row}">
              <div class="rich-cell-box space-y-1 py-1">
                <div>
                  <div class="text-xs text-gray-500 mb-0.5">调出自</div>
                  <factory-cell v-if="row.originalFactory" :factory="row.originalFactory"/>
                  <span v-else class="text-gray-400">-</span>
                </div>
                <div>
                  <div class="text-xs text-gray-500 mb-0.5">调入到</div>
                  <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" />
                  <span v-else class="text-gray-400">-</span>
                </div>
              </div>
            </el-table-column>
            <el-table-column label="库存物料" v-slot="{row}">
              <div class="rich-cell-box h-34">
                <material-cell :columns="1" :material="row.material" show-main/>
              </div>
            </el-table-column>
            <el-table-column label="到料情况" v-slot="{row}" width="220">
              <div class="rich-cell-box h-34 space-y-1">
                <div class="flex items-center space-x-1 justify-between">
                  <progress-line :total="row.transferQty || 0" :value="getReceivedQtyInTransferUnit(row)" warning-if-overflow/>
                </div>
                <div class="text-xs grid grid-cols-2">
                  <div class="flex items-center space-x-1">
                    <span class="text-gray-500">交期:</span>
                    <span class="text-gray-800 font-semibold">{{ row.deliveryDate || '待定' }}</span>
                  </div>
                </div>
                <div class="text-xs grid grid-cols-2">
                  <div class="flex items-center space-x-1">
                    <span class="text-gray-500">调拨:</span>
                    <span class="text-gray-800 font-semibold">{{ utils.formatter.number(row.transferQty, {digits: 2}) || '' }} {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}</span>
                  </div>
                  <div class="flex items-center space-x-1">
                    <span class="text-gray-500">到料:</span>
                    <span class="text-orange-600">{{ utils.formatter.number(getReceivedQtyInTransferUnit(row), {digits: 2}) }} {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}</span>
                  </div>
                </div>
                <div class="text-xs grid grid-cols-2">
                  <div class="flex items-center space-x-1">
                    <span class="text-gray-500">收料:</span>
                    <span class="text-gray-800 font-semibold">{{ row.receiveFactory.shortName || '待定' }}</span>
                  </div>
                </div>
              </div>
            </el-table-column>
          </el-table>
        </app-panel>
        <app-panel :title="transferEditor.data.id ? `调拨计划 #${transferEditor.data.id}` : '调拨计划'" class="w-90">
          <template #buttons>
            <el-button :icon="Check" :loading="transferEditor.isWriting" type="primary" @click="handleSaveTransfer">{{ transferEditor.data.id ? '更新' : '保存' }}</el-button>
            <el-button v-if="transferEditor.data.id" :icon="Delete" type="danger" @click="handleDeleteTransfer(transferEditor.data)">删除</el-button>
            <el-button v-if="transferEditor.data.id" :icon="Close" @click="initializeTransferEdit">新建调拨</el-button>
          </template>
          <el-form :model="transferEditor.data" label-width="6em" class="p-2">
            <el-form-item label="库存物料" required>
              <div class="space-y-1 w-full">
                <stock-select-v2 v-model="transferEditor.data.stockId" @select="stock => selectedStock = stock"/>
                <material-cell v-if="selectedStock?.material" :material="selectedStock.material" :columns="1" show-main show-others border/>
              </div>
            </el-form-item>
            <el-form-item label="调拨数量" required>
              <el-input v-model="transferEditor.data.transferQty" :min="0" :precision="2" placeholder="调拨数量" type="number">
                <template #suffix>
                  {{ bizDictionary.MaterialUnit.findLabel(props.request.material?.baseUnit!) }}
                </template>
              </el-input>
            </el-form-item>
            <el-form-item label="收料工厂">
              <factory-select-v2 v-model="transferEditor.data.receiveFactoryId"/>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model.trim="transferEditor.data.remark" :rows="2" maxlength="200" placeholder="备注" type="textarea"/>
            </el-form-item>
          </el-form>
        </app-panel>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {Check, Close, Delete} from "@element-plus/icons-vue";
import type {MaterialRequestDto} from "@/application/model/dto/MaterialRequestDto"
import type {MaterialPurchaseScheduleDto} from "@/application/model/dto/MaterialPurchaseScheduleDto"
import type {MaterialTransferDto} from "@/application/model/dto/MaterialTransferDto"
import type {StockDto} from "@/application/model/dto/StockDto.ts"
import useDataEditor from "@/framework/util/useDataEditor.ts";
import materialPurchaseScheduleApi from "@/application/api/materialPurchaseScheduleApi.ts";
import materialRequestApi from "@/application/api/materialRequestApi.ts";
import materialTransferApi from "@/application/api/materialTransferApi.ts";
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import sysDictionary from "@/application/dictionary/SysDictionary.ts";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto.ts";
import type {ProductionScheduleDto} from "@/application/model/dto/ProductionScheduleDto"
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";
import {computed, onMounted, ref} from "vue";
import XEUtils from "xe-utils/ctor";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import StockSelectV2 from "@/application/view/support/select/StockSelectV2.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import PurchaseContractCell from "@/application/view/support/cell/MaterialPurchaseContractCell.vue";
import MaterialRequestPurpose from "@/application/model/enums/MaterialRequestPurpose.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";

const props = defineProps<{
  request: MaterialRequestDto;
}>();

const request = computed(() => props.request);

const emits = defineEmits<{
  saved: [];
  closed: [];
}>();

const bulkOrderDetail = ref<Partial<BulkOrderDto>>();
const productionSchedule = ref<Partial<ProductionScheduleDto>>();
const schedules = ref<MaterialPurchaseScheduleDto[]>([]);
const transfers = ref<MaterialTransferDto[]>([]);
const isPurchaseLoading = ref(false);
const isTransferLoading = ref(false);

const purchaseEditor = useDataEditor<MaterialPurchaseScheduleDto>();
const transferEditor = useDataEditor<MaterialTransferDto>();
const selectedStock = ref<StockDto | null>(null);

const loadProductionSchedule = async () => {
  if (props.request.purpose !== MaterialRequestPurpose.PURCHASE_FOR_BULK.name || !props.request.bulkOrder?.id) return;
  const order = await bulkOrderApi.getById(props.request.bulkOrder.id);
  bulkOrderDetail.value = order;
  const scheduleId = order?.productionScheduleId;
  if (scheduleId) {
    const result = await productionScheduleApi.getById(scheduleId);
    if (result) {
      purchaseEditor.data.receiveFactoryId = purchaseEditor.data.receiveFactoryId || result.factoryId;
      transferEditor.data.receiveFactoryId = transferEditor.data.receiveFactoryId || result.factoryId;
      productionSchedule.value = result;
    }
  }
};

const getReceivedQtyInPurchaseUnit = (row: MaterialPurchaseScheduleDto) => {
  if (!row.receivedQty || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return 0;
  }
  return row.receivedQty / row.material.conversionRate;
};

const getReceivedQtyInTransferUnit = (row: MaterialTransferDto) => {
  if (!row.receivedQty || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return 0;
  }
  return row.receivedQty / row.material.conversionRate;
};

const queryPurchases = async () => {
  try {
    isPurchaseLoading.value = true;
    schedules.value = await materialPurchaseScheduleApi.listByPlanId(props.request.id!);
  } finally {
    isPurchaseLoading.value = false;
  }
};

const queryTransfers = async () => {
  if (!props.request.id) {
    transfers.value = [];
    return;
  }
  try {
    isTransferLoading.value = true;
    transfers.value = await materialTransferApi.listByPlanId(props.request.id);
  } finally {
    isTransferLoading.value = false;
  }
};

const handleEditPurchase = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  purchaseEditor.edit(purchaseSchedule);
};

const handleEditTransfer = (transfer: MaterialTransferDto) => {
  transferEditor.edit(transfer);
  selectedStock.value = transfer.stockId ? { id: transfer.stockId, material: transfer.material, availableQty: undefined, unitPrice: transfer.unitPrice } as StockDto : null;
};

const handleDeletePurchase = async (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  if (!purchaseSchedule?.id) {
    Notifier.messageWarning('请先选择要删除的采购计划');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该采购计划吗？');
    isPurchaseLoading.value = true;
    await materialPurchaseScheduleApi.deleteSchedule(purchaseSchedule.id);
    Notifier.messageSuccess('删除成功');
    purchaseEditor.edit({});
    await queryPurchases();
    await refreshRequest();
    initializePurchaseEdit();
  } finally {
    isPurchaseLoading.value = false;
  }
};

const refreshRequest = async () => {
  try {
    const updated = await materialRequestApi.getById(props.request.id!);
    Object.assign(props.request, updated);
  } catch (e) {
    console.error('刷新物料计划失败:', e);
  }
};

const handleSaveTransfer = async () => {
  if (props.request.isCompleted) {
    Notifier.messageWarning("该物料计划已完成，不允许调拨");
    return;
  }
  if (!transferEditor.data.stockId) {
    Notifier.messageWarning("请选择库存物料");
    return;
  }
  if (!transferEditor.data.transferQty || transferEditor.data.transferQty <= 0) {
    Notifier.messageWarning("请输入调拨数量");
    return;
  }
  if (!transferEditor.data.receiveFactoryId) {
    Notifier.messageWarning("请选择收料工厂");
    return;
  }

  try {
    transferEditor.startWriting();
    const transferDto: MaterialTransferDto = {
      id: transferEditor.data.id,
      requestId: props.request.id,
      materialId: selectedStock.value?.material?.id || undefined,
      stockId: transferEditor.data.stockId || undefined,
      transferQty: transferEditor.data.transferQty || undefined,
      receiveFactoryId: transferEditor.data.receiveFactoryId || undefined,
      remark: transferEditor.data.remark || undefined
    };
    const updated = await materialTransferApi.saveTransfer(props.request.id!, transferDto);
    transferEditor.merge(updated);
    transferEditor.addSuccess("调拨计划保存成功");
    await queryTransfers();
    await refreshRequest();
    emits('saved');
  } catch (error) {
    transferEditor.addError(error as Error);
  } finally {
    transferEditor.finishWriting();
  }
};

const handleDeleteTransfer = async (transfer: MaterialTransferDto) => {
  if (props.request.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许删除调拨计划');
    return;
  }
  if (!transfer?.id) {
    Notifier.messageWarning('请先选择要删除的调拨计划');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该调拨计划吗？');
    isTransferLoading.value = true;
    await materialTransferApi.deleteTransfer(transfer.id);
    Notifier.messageSuccess('删除成功');
    transferEditor.edit({});
    await queryTransfers();
    await refreshRequest();
    initializeTransferEdit()
  } finally {
    isTransferLoading.value = false;
  }
};

const handleSave = async () => {
  if (!purchaseEditor.data.materialId) {
    Notifier.messageWarning('请选择采购物料');
    return;
  }
  if (!purchaseEditor.data.id && (!purchaseEditor.data.purchaseQuantity || purchaseEditor.data.purchaseQuantity <= 0)) {
    Notifier.messageWarning('请填写采购数量');
    return;
  }
  
  const conversionRate = purchaseEditor.data.material?.conversionRate || 1;
  const newPurchaseQtyBasicUnit = (purchaseEditor.data.purchaseQuantity || 0) * conversionRate;
  
  const totalTransferQty = transfers.value.reduce((sum, t) => sum + (t.transferQty || 0), 0);
  
  let willExceed = false;
  if (!purchaseEditor.data.id) {
    const totalPurchaseQty = schedules.value.reduce((sum, s) => sum + (s.purchaseQuantity || 0), 0);
    const totalAfterSave = totalPurchaseQty + totalTransferQty + newPurchaseQtyBasicUnit;
    willExceed = totalAfterSave > props.request.demandQty!;
  } else {
    const currentSchedule = schedules.value.find(s => s.id === purchaseEditor.data.id);
    if (currentSchedule) {
      const oldPurchaseQtyBasicUnit = (currentSchedule.purchaseQuantity || 0) * conversionRate;
      const totalPurchaseQty = schedules.value.reduce((sum, s) => sum + (s.purchaseQuantity || 0), 0);
      const totalAfterSave = totalPurchaseQty - oldPurchaseQtyBasicUnit + totalTransferQty + newPurchaseQtyBasicUnit;
      willExceed = totalAfterSave > props.request.demandQty! && newPurchaseQtyBasicUnit > oldPurchaseQtyBasicUnit;
    }
  }
  
  if (willExceed) {
    const totalPurchaseQty = schedules.value.reduce((sum, s) => sum + (s.purchaseQuantity || 0), 0);
    const totalAfterSave = totalPurchaseQty + totalTransferQty + newPurchaseQtyBasicUnit;
    const overPurchaseQty = totalAfterSave - props.request.demandQty!;
    await Notifier.messageConfirm(`当前处于超采状态：需求 ${props.request.demandQty}，已规划 ${utils.formatter.number(totalPurchaseQty + totalTransferQty, {digits: 2})}，新采购 ${utils.formatter.number(newPurchaseQtyBasicUnit, {digits: 2})}，超采 ${utils.formatter.number(overPurchaseQty, {digits: 2})}。是否确认保存？`);
  }
  
  try {
    purchaseEditor.startWriting();
    const updated = await materialPurchaseScheduleApi.saveSchedule(props.request.id!, purchaseEditor.data);
    purchaseEditor.merge(updated);
    purchaseEditor.addSuccess('保存成功');
    await queryPurchases();
    await refreshRequest();
    emits('saved');
  } catch (error) {
    purchaseEditor.addError(error as Error);
  } finally {
    purchaseEditor.finishWriting();
  }
};

const initializeTransferEdit = () => {
  selectedStock.value = null;
  transferEditor.edit({
    stockId: undefined,
    transferQty: undefined,
    receiveFactoryId: productionSchedule.value?.factoryId,
    remark: undefined
  });
};


const initializePurchaseEdit = () => {
  purchaseEditor.edit({
    materialId: props.request.material?.id,
    material: props.request.material,
    purchaseQuantity: XEUtils.divide(props.request.pendingQty || 0, props.request.material?.conversionRate || 1),
    receiveFactoryId: productionSchedule.value?.factoryId,
    deliveryDate: undefined,
    remark: undefined
  });
};

/**
 * 自动调整采购数量
 *
 * 用例：
 * 1. 新增计划：需求 2040，无其他计划，调拨 90 → 填充 1950
 * 2. 编辑计划：需求 2040，当前 2000，调拨 90 → 调整为 1950
 * 3. 多计划：需求 3000，A=800，当前 B=1000，调拨 200 → B 调整为 1500
 * 4. 超量：需求 2000，A=1500，当前 B=800，调拨 100 → B 调整为 400
 */
const handleAutoAdjustPurchaseQuantity = () => {
  if (!purchaseEditor.data.materialId) {
    Notifier.messageWarning('请先选择采购物料');
    return;
  }

  const demandQty = props.request.demandQty || 0;
  const conversionRate = purchaseEditor.data.material?.conversionRate || 1;

  // 计算其他采购计划的总数量（排除当前正在编辑的）
  const otherPurchaseQty = schedules.value
    .filter(s => s.id !== purchaseEditor.data.id)
    .reduce((sum, s) => sum + (s.purchaseQuantity || 0), 0);

  // 计算所有调拨的总数量（基本单位）
  const totalTransferQty = transfers.value
    .reduce((sum, t) => sum + (t.transferQty || 0), 0);

  // 应采购总量 = 需求数量 - 调拨数量（基本单位）
  const totalPurchaseNeeded = demandQty - totalTransferQty;

  // 当前计划应补充的数量 = 应采购总量 - 其他采购计划数量
  const remainingQty = totalPurchaseNeeded - (otherPurchaseQty * conversionRate);

  if (remainingQty <= 0) {
    Notifier.messageWarning('其他采购计划和调拨已满足需求，无需再采购');
    purchaseEditor.data.purchaseQuantity = 0;
    return;
  }

  // 转换为采购单位
  const adjustedQuantity = XEUtils.divide(remainingQty, conversionRate);
  purchaseEditor.data.purchaseQuantity = adjustedQuantity;

  const action = purchaseEditor.data.id ? '调整' : '填充';
  Notifier.messageSuccess(`已自动${action}为 ${utils.formatter.number(adjustedQuantity, {digits: 2})} ${bizDictionary.MaterialUnit.findLabel(purchaseEditor.data?.material?.purchaseUnit!)}`);
};


onMounted(async () => {
  await loadProductionSchedule();
  await queryPurchases();
  await queryTransfers();
  initializePurchaseEdit();
  initializeTransferEdit();
});

</script>
