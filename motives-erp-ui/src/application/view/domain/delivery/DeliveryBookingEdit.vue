<template>
  <app-page :is-loading="detail.isLoading" use-scroll>
    <div v-if="detail.isReady" class="space-y-1">
      <app-panel :icon="FileText" title="订舱基本信息">
        <template #title>
          <span>订舱</span>
          <span v-if="detail.data?.no" class="ml-2">{{ detail.data.no }}</span>
          <app-dict-render :dictionary="SysDictionary.DeliveryBookingStatus" :value="detail.data?.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
            <el-button v-if="!detail.isEditing && DeliveryBookingService.canEdit(detail.data!)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit()">取消</el-button>
            <el-button v-if="DeliveryBookingService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button v-if="DeliveryBookingService.canRevoke(detail.data!)" :icon="Close" :loading="detail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
            <el-button v-if="DeliveryBookingService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <el-form ref="bookingForm" :model="detail.data" :disabled="formDisabled" class="pr-24 grid grid-cols-4 " label-width="7em">
            <el-form-item label="订舱编号" prop="no">
              {{ detail.data?.no ?? "-" }}
            </el-form-item>
            <el-form-item  label="发票号汇总" prop="invoiceNos">
              {{ detail.data?.invoiceNos?.join('/') }}
            </el-form-item>
            <el-form-item label="客户" prop="customerId">
              {{ detail.data?.customer?.shortName ?? detail.data?.customer?.name ?? "-" }}
            </el-form-item>
            <el-form-item label="货物类型" prop="goodType">
              <app-dict-render :dictionary="SysDictionary.DeliveryType" :value="detail.data?.goodType"/>
            </el-form-item>
            <el-form-item label="费用分摊方式" prop="feeAllocationMethod">
              <app-dict-select v-model="detail.data!.feeAllocationMethod" :dictionary="SysDictionary.FeeAllocationMethod" clearable placeholder="请选择" />
            </el-form-item>
            <el-form-item label="货代公司" prop="forwarderId">
              <forwarder-select-v2 v-model="detail.data!.forwarderId" />
            </el-form-item>

            <el-form-item class="col-span-4" label="备注" prop="remark">
              <el-input v-model="detail.data!.remark" :rows="1" clearable maxlength="1000"/>
            </el-form-item>

            <el-form-item class="col-span-4" >
              <div class="grid grid-cols-7 text-center bg-blue-50 p-1 w-full">
                <el-statistic title="总数量" :value="detail.data?.totalQuantity" />
                <el-statistic title="总毛重" :value="detail.data?.totalGrossWeight" />
                <el-statistic title="总净重" :value="detail.data?.totalNetWeight" />
                <el-statistic title="总纸箱" :value="detail.data?.totalCarton" />
                <el-statistic title="总体积" :value="detail.data?.totalVolume" />
                <el-statistic title="总价值" :value="detail.data?.totalValue" :precision="2" />
                <el-statistic title="总集装箱数" :value="detail.data?.totalContainerQuantity" />
              </div>
            </el-form-item>
          </el-form>
        </template>
      </app-panel>

      <delivery-booking-requests :booking="detail.data!" @requests-changed="loadDetail"/>
      <delivery-booking-shipments :booking="detail.data"/>
      <delivery-booking-fees :booking="detail.data" @fees-changed="loadDetail"/>
      <delivery-booking-tracking :booking="detail.data" :booking-id="id" @saved="loadDetail"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, useTemplateRef } from "vue";
import { FileText, Edit, Check, Close, Delete, Back } from "@icon-park/vue-next";
import type { FormInstance } from "element-plus";
import { get } from "@vueuse/core";
import AppPage from "@/framework/component/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import type DeliveryBookingDto from "@/application/model/dto/DeliveryBookingDto.ts";
import deliveryBookingApi from "@/application/api/deliveryBookingApi.ts";
import DeliveryBookingService from "@/application/service/DeliveryBookingService.ts";
import Notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import DeliveryBookingTracking from "@/application/view/domain/delivery/DeliveryBookingTracking.vue";
import DeliveryBookingRequests from "@/application/view/domain/delivery/DeliveryBookingRequests.vue";
import DeliveryBookingShipments from "@/application/view/domain/delivery/DeliveryBookingShipments.vue";
import DeliveryBookingFees from "@/application/view/domain/delivery/DeliveryBookingFees.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import ForwarderSelectV2 from "@/application/view/support/select/ForwarderSelectV2.vue";

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "deleted"): void }>();

const detail = useDataDetail<DeliveryBookingDto>();
const bookingForm = useTemplateRef<FormInstance>("bookingForm");
const formDisabled = computed(() => !detail.isEditing);

const loadDetail = async () => {
  detail.startLoading();
  try {
    const data = await deliveryBookingApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(bookingForm)?.clearValidate();
};

const handleSave = async () => {
  try {
    await get(bookingForm)?.validate();
    detail.startWriting();
    const saved = await deliveryBookingApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    get(bookingForm)?.clearValidate();
    Notifier.messageSuccess("已保存");
    await loadDetail();
  } catch (e) {
    if (e !== "cancel") Notifier.messageError((e as Error)?.message ?? "保存失败");
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm("提交后订舱将生效，确定提交吗？");
  try {
    detail.startWriting();
    await deliveryBookingApi.submit(props.id);
    Notifier.messageSuccess("已提交");
    await loadDetail();
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "提交失败");
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm("确定要撤销该订舱吗？");
  try {
    detail.startWriting();
    await deliveryBookingApi.revoke(props.id);
    Notifier.messageSuccess("已撤销");
    await loadDetail();
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "撤销失败");
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm("确定要删除该订舱吗？");
  try {
    detail.startWriting();
    await deliveryBookingApi.delete(props.id);
    Notifier.messageSuccess("已删除");
    emits("deleted");
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "删除失败");
  } finally {
    detail.finishWriting();
  }
};


loadDetail();
</script>
