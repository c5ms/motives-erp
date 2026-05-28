<template>
  <el-dialog v-model="visible" title="创建订舱委托" width="600px" @close="handleClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="6em" @submit.prevent>
      <el-divider content-position="left">港口信息</el-divider>
      <div class="grid grid-cols-2 gap-x-4">
        <el-form-item label="启运港" prop="portOfLoading">
          <app-dict-select v-model="form.portOfLoading" :dictionary="BizDictionary.Port" clearable placeholder="请选择启运港" />
        </el-form-item>
        <el-form-item label="目的港" prop="portOfDestination">
          <app-dict-select v-model="form.portOfDestination" :dictionary="BizDictionary.Port" clearable placeholder="请选择目的港" />
        </el-form-item>
      </div>

      <el-divider content-position="left">收货方信息</el-divider>
      <el-form-item label="收货方" prop="consignee">
        <el-input v-model="form.consignee" clearable placeholder="请输入收货方名称" />
      </el-form-item>
      <el-form-item label="收货方英文" prop="consigneeEn">
        <el-input v-model="form.consigneeEn" clearable placeholder="请输入收货方英文名称" />
      </el-form-item>
      <el-form-item label="收货方地址" prop="consigneeAddress">
        <el-input v-model="form.consigneeAddress" clearable placeholder="请输入收货方地址" />
      </el-form-item>
      <el-form-item label="通知方" prop="notifier">
        <el-input v-model="form.notifier" type="textarea" :rows="2" placeholder="请输入通知方信息" />
      </el-form-item>

      <el-divider content-position="left">装箱信息</el-divider>
      <div class="grid grid-cols-3 ">
        <el-form-item label="箱型" prop="containerType">
          <el-input v-model="form.containerType" clearable placeholder="如 40HQ、20GP" />
        </el-form-item>
        <el-form-item label="箱量" prop="containerQuantity">
          <el-input type="number" v-model="form.containerQuantity" :min="1" placeholder="请输入箱量" />
        </el-form-item>
        <el-form-item label="箱装" prop="containerMode">
          <app-dict-select v-model="form.containerMode" :dictionary="SysDictionary.ContainerMode" clearable placeholder="整箱/拼箱" />
        </el-form-item>
      </div>

      <el-divider content-position="left">备注</el-divider>
      <el-form-item label="订舱说明" prop="bookingInstruction">
        <el-input v-model.trim="form.bookingInstruction" clearable maxlength="500" placeholder="请输入订舱说明" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="loading" type="primary" @click="handleSubmit">确认创建订舱委托</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef, watch } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';

const props = defineProps<{
  shipmentOrderId?: number;
  shipmentOrder?: ShipmentOrderDto;
}>();

const emit = defineEmits<{
  success: [booking: ShipmentBookingDto];
  close: [];
}>();

const visible = ref(false);
const loading = ref(false);
const formRef = useTemplateRef<FormInstance>('formRef');
const form = ref({
  portOfLoading: undefined as string | undefined,
  portOfDestination: undefined as string | undefined,
  consignee: undefined as string | undefined,
  consigneeEn: undefined as string | undefined,
  consigneeAddress: undefined as string | undefined,
  notifier: undefined as string | undefined,
  containerType: undefined as string | undefined,
  containerQuantity: undefined as number | undefined,
  containerMode: undefined as string | undefined,
  bookingInstruction: '',
});

const rules: FormRules = {
  bookingInstruction: [{ required: true, message: '请输入订舱说明', trigger: 'blur' }],
};

const fillConsigneeDefaults = () => {
  if (!props.shipmentOrder) return;

  const order = props.shipmentOrder;
  if (order.consigneeType === 'CUSTOMER' && order.consigneeCustomerVo) {
    const customer = order.consigneeCustomerVo;
    form.value.consignee = customer.nameEn || customer.name || '';
    form.value.consigneeEn = customer.nameEn || '';
    form.value.consigneeAddress = customer.addressEn || customer.address || '';
  } else if (order.consigneeType === 'FACTORY' && order.consigneeFactoryVo) {
    const factory = order.consigneeFactoryVo;
    form.value.consignee = factory.nameEn || factory.name || '';
    form.value.consigneeEn = factory.nameEn || '';
    form.value.consigneeAddress = factory.addressEn || factory.address || '';
  }
};

const open = () => {
  form.value = {
    portOfLoading: undefined,
    portOfDestination: undefined,
    consignee: undefined,
    consigneeEn: undefined,
    consigneeAddress: undefined,
    notifier: undefined,
    containerType: undefined,
    containerQuantity: undefined,
    containerMode: undefined,
    bookingInstruction: '',
  };
  fillConsigneeDefaults();
  visible.value = true;
};

const handleClose = () => {
  visible.value = false;
  emit('close');
};

const handleSubmit = async () => {
  await formRef.value?.validate();

  try {
    loading.value = true;
    const result = await shipmentBookingApi.createFromShipmentOrder({
      shipmentOrderId: props.shipmentOrderId!,
      bookingInstruction: form.value.bookingInstruction,
      containerType: form.value.containerType,
      containerQuantity: form.value.containerQuantity,
      containerMode: form.value.containerMode,
      portOfLoading: form.value.portOfLoading,
      portOfDestination: form.value.portOfDestination,
      consignee: form.value.consignee,
      consigneeEn: form.value.consigneeEn,
      consigneeAddress: form.value.consigneeAddress,
      notifier: form.value.notifier,
    });
    Notifier.messageSuccess('创建订舱委托成功');
    emit('success', result);
    handleClose();
  } finally {
    loading.value = false;
  }
};

defineExpose({ open });
</script>
