<template>
  <app-page :is-loading="shipmentDetail.isLoading">
    <template #buttons>
      <el-button-group>
        <el-button v-if="permissions.delete()" :icon="Delete" :loading="shipmentDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel :icon="Document" :is-loading="shipmentDetail.isLoading" title="走货计划信息">
        <template #title>
          <span v-if="shipmentDetail.data!.invoiceNo || shipmentDetail.data!.bulkOrder?.no" class="ml-2">{{ [shipmentDetail.data!.bulkOrder?.no, shipmentDetail.data!.invoiceNo].filter(Boolean).join(' ') }}</span>
          <app-dict-render v-if="shipmentDetail.data?.status" :dictionary="SysDictionary.BulkShipmentStatus" :value="shipmentDetail.data.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button :icon="Back" type="primary" @click="handleBack()">返回</el-button>
          <el-button v-if="shipmentDetail.isEditing" :icon="Check" :loading="shipmentDetail.isWriting" type="primary" @click="handleSaveShipment()">保存</el-button>
          <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="shipmentDetail.isWriting" type="primary" @click="shipmentDetail.startEdit()">修改</el-button>
          <el-button v-if="shipmentDetail.isEditing" :icon="Back" :loading="shipmentDetail.isWriting" type="primary" @click="shipmentDetail.cancelEdit()">取消</el-button>
        </template>
        <div v-if="shipmentDetail.isReady" class="px-2 py-2 compact-form">
          <el-form ref="shipmentForm" :model="shipmentDetail.data" label-width="8em" @submit.prevent>
            <div class="pr-24">
              <el-divider class="!mt-1 !mb-3" content-position="left">基本信息</el-divider>
              <div class="grid grid-cols-6 gap-x-4">
                <el-form-item label="计划编号" prop="no">
                  <span>{{ shipmentDetail.data.no || '-' }}</span>
                </el-form-item>
              </div>
              <el-divider class="!mt-4 !mb-3" content-position="left">排产信息</el-divider>
              <el-descriptions :column="3" border class="mb-3">
                <el-descriptions-item label="出货工厂">{{ shipmentDetail.data?.outboundFactory?.shortName ?? shipmentDetail.data?.outboundFactory?.name ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="接单工厂">{{ shipmentDetail.data?.takingFactory?.shortName ?? shipmentDetail.data?.takingFactory?.name ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="手册工厂">{{ shipmentDetail.data?.emlFactory?.shortName ?? shipmentDetail.data?.emlFactory?.name ?? '-' }}</el-descriptions-item>
                <el-descriptions-item label="手册编号">{{ shipmentDetail.data?.emlHead?.emlNo ?? '-' }}</el-descriptions-item>
              </el-descriptions>
              <div class="grid grid-cols-6 gap-x-4">
                <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
                  <customer-select-v2 v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.customerId" placeholder="请选择客户"/>
                  <span v-else>{{ shipmentDetail.data.customer?.shortName || '-' }}</span>
                </el-form-item>
                <el-form-item label="订单" prop="bulkOrderId">
                  <bulk-order-link v-if="!shipmentDetail.isEditing && shipmentDetail.data.bulkOrder?.no" :no="shipmentDetail.data.bulkOrder.no"/>
                  <el-select v-else-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.bulkOrderId" disabled placeholder="关联订单"/>
                  <span v-else>-</span>
                </el-form-item>
                <el-form-item label="手册编号" prop="emlHeadId">
                  <sas-npts-eml-selector v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.emlHeadId" placeholder="请选择手册编号"/>
                  <span v-else>{{ shipmentDetail.data.emlHead?.emlNo || '-' }}</span>
                </el-form-item>
                <el-form-item label="发票号" prop="invoiceNo">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.invoiceNo" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.invoiceNo || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">运输与条款</el-divider>
              <div class="grid grid-cols-6 gap-x-4">
                <el-form-item label="实际走货船期" prop="shipDate">
                  <el-date-picker v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.shipDate" style="width: 100%" type="date" value-format="YYYY-MM-DD"/>
                  <span v-else>{{ shipmentDetail.data.shipDate || '-' }}</span>
                </el-form-item>
                <el-form-item label="运输方式" prop="transportType">
                  <app-dict-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.transportType" :dictionary="SysDictionary.TransportType" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="SysDictionary.TransportType" :value="shipmentDetail.data.transportType"/>
                </el-form-item>
                <el-form-item label="付款方式" prop="paymentMethod">
                  <app-dict-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="BizDictionary.PaymentMethod" :value="shipmentDetail.data.paymentMethod"/>
                </el-form-item>
                <el-form-item label="价格条款" prop="incoterms">
                  <app-dict-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.incoterms" :dictionary="BizDictionary.Incoterms" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="BizDictionary.Incoterms" :value="shipmentDetail.data.incoterms"/>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">数量与包装</el-divider>
              <div class="grid grid-cols-6 gap-x-4">
                <el-form-item label="币种">
                  <app-dict-render v-if="shipmentDetail.data?.bulkOrder?.currency" :dictionary="BizDictionary.Currency" :value="shipmentDetail.data.bulkOrder.currency"/>
                  <span v-else>-</span>
                </el-form-item>
                <el-form-item label="走货数量" prop="shipQuantity">
                  <el-input v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.shipQuantity" :min="0" :precision="0" type="number"/>
                  <span v-else>{{ shipmentDetail.data.shipQuantity != null ? shipmentDetail.data.shipQuantity : '-' }}</span>
                </el-form-item>
                <el-form-item label="到仓数量" prop="stockedQuantity">
                  <el-input v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.stockedQuantity" :min="0" :precision="0" type="number"/>
                  <span v-else>{{ shipmentDetail.data.stockedQuantity != null ? shipmentDetail.data.stockedQuantity : '-' }}</span>
                </el-form-item>
                <el-form-item label="毛重" prop="grossWeight">
                  <el-input v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.grossWeight" :min="0" :precision="3" type="number"/>
                  <span v-else>{{ shipmentDetail.data.grossWeight != null ? utils.formatter.number(shipmentDetail.data.grossWeight, {digits: 3}) : '-' }}</span>
                </el-form-item>
                <el-form-item label="净重" prop="netWeight">
                  <el-input v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.netWeight" :min="0" :precision="3" type="number"/>
                  <span v-else>{{ shipmentDetail.data.netWeight != null ? utils.formatter.number(shipmentDetail.data.netWeight, {digits: 3}) : '-' }}</span>
                </el-form-item>
                <el-form-item label="纸箱数量" prop="cartonQuantity">
                  <el-input v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.cartonQuantity" :min="0" :precision="0" type="number"/>
                  <span v-else>{{ shipmentDetail.data.cartonQuantity != null ? shipmentDetail.data.cartonQuantity : '-' }}</span>
                </el-form-item>
                <el-form-item label="包装方式" prop="packing">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.packing" clearable/>
                  <span v-else>{{ shipmentDetail.data.packing || '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">备注</el-divider>
              <el-form-item label="备注" prop="remark">
                <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.remark" :rows="4" clearable maxlength="1000" type="textarea"/>
                <span v-else>{{ shipmentDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import {get} from "@vueuse/core";
import {Back, Check, Delete, Document, Edit} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import bulkShipmentApi from "@/application/api/bulkShipmentApi.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import notifier from "@/framework/util/Notifier.ts";
import utils from "@/framework/util/Utils.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto"
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import BulkShipmentStatus from "@/application/model/enums/BulkShipmentStatus.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits(['saved', 'deleted', 'back']);

const shipmentDetail = useDataDetail<BulkShipmentDto>();
const shipmentForm = useTemplateRef<FormInstance>('shipmentForm');

const permissions = {
  canStartEdit() {
    return !shipmentDetail.isEditing && shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name;
  },
  delete() {
    return !!shipmentDetail.data?.id && shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name;
  },
};

const loadShipment = async () => {
  try {
    shipmentDetail.startLoading();
    const shipment = await bulkShipmentApi.getById(props.id);
    if (shipment) {
      shipmentDetail.load(shipment);
    } else {
      notifier.messageError('走货计划不存在');
    }
  } catch (e) {
    notifier.messageError('加载走货计划失败');
  } finally {
    shipmentDetail.finishLoading();
  }
};

function handleBack() {
  emits('back');
}

const handleSaveShipment = async () => {
  try {
    await get(shipmentForm)?.validate();
    shipmentDetail.startWriting();
    const savedShipment = await bulkShipmentApi.save(shipmentDetail.data);
    shipmentDetail.merge(savedShipment);
    shipmentDetail.endEdit();
    notifier.messageSuccess("走货计划已保存");
    emits('saved');
  } catch (e) {
    notifier.messageError('保存失败');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该走货计划吗？');
    shipmentDetail.startWriting();
    await bulkShipmentApi.delete(shipmentDetail.data!.id!);
    notifier.messageSuccess('走货计划已删除');
    emits('deleted');
  } finally {
    shipmentDetail.finishWriting();
  }
};

loadShipment();
</script>

<style scoped>
.compact-form :deep(.el-form-item) {
  margin-bottom: 14px;
}

.compact-form :deep(.el-form-item__label) {
  padding-right: 8px;
}

.compact-form :deep(.el-divider__text) {
  font-weight: 600;
  color: #409eff;
}
</style>
