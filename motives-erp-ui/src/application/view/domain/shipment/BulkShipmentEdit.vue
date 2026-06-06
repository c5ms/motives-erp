<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <template #buttons>
      <el-button-group>
        <el-button v-if="canEffect(detail.data)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="canRevoke(detail.data)" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="canDelete(detail.data)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customer?.shortName }}</span>
          <span>·</span>
          <span>{{ detail.data?.style?.styleNo ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.shipDate ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="确认状态">
          <app-dict-render :dictionary="SysDictionary.BulkShipmentStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="走货状态">
          <app-tag v-if="detail.data?.isShipped" type="success" size="small" text>已走货</app-tag>
          <app-tag v-if="!detail.data?.isShipped" type="warning" size="small" text>待走货</app-tag>
        </hero-stat>
        <hero-stat label="出货完成">
          <app-tag v-if="detail.data?.isFinal" type="success" text>最后出货</app-tag>
          <app-tag v-else type="warning" text>分批出货</app-tag>
        </hero-stat>
        <hero-stat label="成本">
          <app-tag v-if="detail.data?.isCost" type="success" text>已做成本</app-tag>
          <app-tag v-else type="warning" text>未做成本</app-tag>
        </hero-stat>
        <hero-stat label="出货数量">
          {{ utils.formatter.number(detail.data?.shipQuantity, { digits: 0 }) }}
        </hero-stat>
      </template>
    </hero-header>

<div class="space-y-1">
      <app-panel :icon="Document" title="订单与排产信息">
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="订单编号">{{ detail.data?.bulkOrder?.no ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户订单号">{{ [detail.data?.bulkOrder?.po, detail.data?.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ detail.data?.customer?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款号">{{ detail.data?.style?.styleNo ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款名">{{ detail.data?.bulkOrder?.styleDescription ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="颜色">{{ detail.data?.bulkOrder?.color ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="尺码">{{ bulkOrder?.sizes?.join('/') ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="成衣单价">{{ detail.data?.bulkOrder?.unitPrice ? utils.formatter.money(detail.data.bulkOrder.unitPrice, { currency: detail.data?.currency }) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="总数量">{{ bulkOrder?.totalOrderQuantity ?? 0 }} 件</el-descriptions-item>
          <el-descriptions-item label="总金额">{{ bulkOrder?.totalOrderAmount ? utils.formatter.money(bulkOrder.totalOrderAmount, { currency: bulkOrder?.currency }) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="价格条款">
            <app-dict-render v-if="detail.data?.bulkOrder?.incoterms" :dictionary="SysDictionary.Incoterms" :value="detail.data.bulkOrder.incoterms" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="付款方式">
            <app-dict-render v-if="detail.data?.bulkOrder?.paymentMethod" :dictionary="BizDictionary.PaymentMethod" :value="detail.data.bulkOrder.paymentMethod" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="大货交期">
            <span :class="deliveryDateClass">{{ bulkOrder?.deliveryDate ? utils.formatter.date(bulkOrder.deliveryDate, SystemConsts.format_date) : '-' }}</span>
            <span v-if="daysToDelivery !== null && daysToDelivery < 0" class="text-xs text-red-500 ml-1">已逾期{{ Math.abs(daysToDelivery) }}天</span>
            <span v-else-if="isNearDelivery" class="text-xs text-orange-500 ml-1">剩余{{ daysToDelivery }}天</span>
          </el-descriptions-item>
          <el-descriptions-item label="要求出厂日">{{ bulkOrder?.customerRequestedFactoryDate ? utils.formatter.date(bulkOrder.customerRequestedFactoryDate, SystemConsts.format_date) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="要求离港日">{{ bulkOrder?.customerRequestedDepartureDate ? utils.formatter.date(bulkOrder.customerRequestedDepartureDate, SystemConsts.format_date) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="交货地址">{{ bulkOrder?.deliveryAddress ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="接单工厂">{{ detail.data?.takingFactory?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="生产工厂">{{ bulkOrder?.productionFactory?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="排产工厂">{{ detail.data?.productionSchedule?.factory?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="手册工厂">{{ detail.data?.emlFactory?.shortName ?? detail.data?.emlFactory?.name ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="排产数量">{{ detail.data?.productionSchedule?.scheduleQty ?? 0 }} 件</el-descriptions-item>
          <el-descriptions-item label="已生产">{{ detail.data?.productionSchedule?.producedQty ?? 0 }} 件</el-descriptions-item>
          <el-descriptions-item label="排产状态">
            <app-dict-render v-if="detail.data?.productionSchedule?.status" :dictionary="SysDictionary.ProductionScheduleStatus" :value="detail.data.productionSchedule.status" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="加工合同号">{{ detail.data?.productionSchedule?.contract?.no ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="加工单价">{{ detail.data?.productionSchedule?.unitPrice ? utils.formatter.money(detail.data.productionSchedule.unitPrice, { currency: detail.data.productionSchedule?.currency }) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="齐料日">{{ detail.data?.productionSchedule?.materialReadyDate ? utils.formatter.date(detail.data.productionSchedule.materialReadyDate, SystemConsts.format_date) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="投产日">{{ detail.data?.productionSchedule?.productionStartDate ? utils.formatter.date(detail.data.productionSchedule.productionStartDate, SystemConsts.format_date) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="裁剪日">{{ detail.data?.productionSchedule?.actualCuttingDate ? utils.formatter.date(detail.data.productionSchedule.actualCuttingDate, SystemConsts.format_date) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="主面料">{{ bulkOrder?.mainFabric ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="面料成分">{{ bulkOrder?.mainComposition ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ bulkOrder?.remark ?? '-' }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel :icon="Edit" title="基本信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing && canEdit(detail.data)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" label-width="7em" @submit.prevent>
          <div class="grid grid-cols-4 gap-x-2">
            <el-form-item :rules="[{ required: true, message: '请输入发票号' }]" label="发票号" prop="invoiceNo">
              <el-input v-model.trim="detail.data!.invoiceNo" clearable maxlength="50" placeholder="出货发票号" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择出货日期' }]" label="出货日期" prop="shipDate">
              <el-date-picker v-model="detail.data!.shipDate" type="date" value-format="YYYY-MM-DD" clearable />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择付款方式' }]" label="付款方式" prop="paymentMethod">
              <app-dict-select v-model="detail.data!.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable placeholder="请选择" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择运输类型' }]" label="运输类型" prop="transportType">
              <app-dict-select v-model="detail.data!.transportType" :dictionary="SysDictionary.TransportType" clearable placeholder="请选择" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择价格条款' }]" label="价格条款" prop="incoterms">
              <app-dict-select v-model="detail.data!.incoterms" :dictionary="SysDictionary.Incoterms" clearable placeholder="请选择" />
            </el-form-item>

            <el-form-item :rules="[{ required: true, message: '请输入出货价格' }]" label="出货价格" prop="shippingUnitPrice">
              <el-input type="number" v-model="detail.data!.shippingUnitPrice" :min="0" :precision="2" controls-position="right" :disabled="!detail.isEditing"/>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model.trim="detail.data!.remark" clearable maxlength="1000" placeholder="备注信息" />
            </el-form-item>
            <el-form-item label="出货完成" prop="isFinal">
              <el-checkbox v-model="detail.data!.isFinal">最后出货</el-checkbox>
            </el-form-item>
            <el-form-item label="出货数量">
              <span class="font-bold">{{ totalShipQuantity }}</span>
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <app-panel :icon="Box" title="包装信息">
        <el-form :disabled="!detail.isEditing" :model="detail.data" label-width="7em" @submit.prevent>
          <div class="grid grid-cols-4 gap-x-2">
            <el-form-item label="总毛重(KG)" prop="totalGrossWeight">
              <el-input-number v-model="detail.data!.totalGrossWeight" :min="0" :precision="3" controls-position="right" />
            </el-form-item>
            <el-form-item label="总净重(KG)" prop="totalNetWeight">
              <el-input-number v-model="detail.data!.totalNetWeight" :min="0" :precision="3" controls-position="right" />
            </el-form-item>
            <el-form-item label="体积(M³)" prop="totalVolume">
              <el-input-number v-model="detail.data!.totalVolume" :min="0" :precision="3" controls-position="right" />
            </el-form-item>
            <el-form-item label="纸箱数量" prop="cartonQuantity">
              <el-input-number v-model="detail.data!.cartonQuantity" :min="0" :precision="0" controls-position="right" />
            </el-form-item>
            <el-form-item label="包装方式" prop="packing" class="col-span-2">
              <el-input v-model.trim="detail.data!.packing" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="品牌" prop="brand">
              <el-input v-model.trim="detail.data!.brand" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="境内货源地" prop="inlandOrigin">
              <el-input v-model.trim="detail.data!.inlandOrigin" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="HS编码" prop="hsCode">
              <el-input v-model.trim="detail.data!.hsCode" clearable maxlength="50" />
            </el-form-item>
            <el-form-item label="备注" prop="remark" class="col-span-2">
              <el-input v-model.trim="detail.data!.remark" clearable maxlength="1000" />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <bulk-shipment-items :bulk-shipment="detail.data!" :bulk-order="bulkOrder" @saved="load" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Back, Box, Check, Delete, Document, Edit, RefreshLeft } from '@element-plus/icons-vue';
import { get } from '@vueuse/core';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataDetail from '@/framework/util/useDataDetail';
import Notifier from '@/framework/util/Notifier';
import utils from '@/framework/util/Utils';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import { SystemConsts } from '@/application/common/SystemConsts';
import bulkShipmentApi from '@/application/api/bulkShipmentApi';
import bulkOrderApi from '@/application/api/bulkOrderApi';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { BulkShipmentItemDto } from '@/application/model/dto/BulkShipmentItemDto';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import BulkShipmentItems from '@/application/view/domain/shipment/BulkShipmentItems.vue';
import BulkShipmentStatus from '@/application/model/enums/BulkShipmentStatus';

const props = defineProps<{ id: number }>();
const emits = defineEmits(['deleted', 'saved']);
const detail = useDataDetail<BulkShipmentDto>();
const formRef = useTemplateRef<FormInstance>('formRef');
const bulkOrder = ref<BulkOrderDto | null>(null);

const totalShipQuantity = computed(() => {
  const items = detail.data?.items;
  if (!items || items.length === 0) return 0;
  return items.reduce((sum: number, item: BulkShipmentItemDto) => sum + (item.shipQuantity ?? 0), 0);
});

const deliveryDate = computed(() => {
  return bulkOrder.value?.deliveryDate;
});

const daysToDelivery = computed(() => {
  if (!deliveryDate.value) return null;
  const today = new Date();
  const delivery = new Date(deliveryDate.value);
  const diffTime = delivery.getTime() - today.getTime();
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
  return diffDays;
});

const isNearDelivery = computed(() => {
  return daysToDelivery.value !== null && daysToDelivery.value > 0 && daysToDelivery.value <= 7;
});

const deliveryDateClass = computed(() => {
  if (!deliveryDate.value) return '';
  if (daysToDelivery.value === null) return '';
  if (daysToDelivery.value < 0) return 'text-red-600 font-bold';
  if (daysToDelivery.value <= 7) return 'text-orange-600 font-bold';
  return '';
});

function canEdit(row: BulkShipmentDto | undefined) {
  return row?.id && row?.status === BulkShipmentStatus.DRAFT.name;
}

function canDelete(row: BulkShipmentDto | undefined) {
  return row?.id && row?.status === BulkShipmentStatus.DRAFT.name;
}

function canEffect(row: BulkShipmentDto | undefined) {
  return row?.id && row?.status === BulkShipmentStatus.DRAFT.name;
}

function canRevoke(row: BulkShipmentDto | undefined) {
  return row?.id && row?.status === BulkShipmentStatus.EFFECTIVE.name;
}

const load = async () => {
  try {
    detail.startLoading();
    const data = await bulkShipmentApi.getById(props.id);
    detail.load(data);

    if (data.bulkOrderId) {
      bulkOrder.value = await bulkOrderApi.getById(data.bulkOrderId);
    } else {
      bulkOrder.value = null;
    }
  } finally {
    detail.finishLoading();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(formRef)?.clearValidate();
};

const handleSave = async () => {
  try {
    await get(formRef)?.validate();
    detail.startWriting();
    const saved = await bulkShipmentApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    get(formRef)?.clearValidate();
    Notifier.messageSuccess('已保存');
    emits('saved');
  } catch (e) {
    if (e !== 'cancel') Notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确认提交走货？提交后将计入排产已交货，并可在已走货状态下做成本单。');
  try {
    detail.startWriting();
    await bulkShipmentApi.submit(props.id);
    await load();
    Notifier.messageSuccess('已提交');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确认撤销走货？无成本单时可退回草稿，已交货数量将回滚；若已提出口单将解除关联。');
  try {
    detail.startWriting();
    await bulkShipmentApi.revoke(props.id);
    await load();
    Notifier.messageSuccess('已撤销');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确认删除该出货单吗？');
  try {
    detail.startWriting();
    await bulkShipmentApi.delete(props.id);
    emits('deleted');
  } finally {
    detail.finishWriting();
  }
};

load();
</script>
