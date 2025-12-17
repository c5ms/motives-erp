<template>
  <app-page>
    <app-card title="开发测试工具">
      <el-form :model="formData" label-width="180px">
        <el-form-item label="随机满足物料">
          <div class="flex items-center gap-2">
            <el-input v-model="formData.materialPlanId" placeholder="请输入物料计划ID" clearable style="width: 300px"/>
            <el-button type="primary" :icon="Play" :loading="loading.randomFulfill" @click="handleRandomFulfill">执行</el-button>
          </div>
        </el-form-item>
        <el-form-item label="随机排产">
          <div class="flex items-center gap-2">
            <el-input v-model="formData.productionPlanId" placeholder="请输入生产计划ID" clearable style="width: 300px"/>
            <el-button type="primary" :icon="Play" :loading="loading.randomSchedule" @click="handleRandomSchedule">执行</el-button>
          </div>
        </el-form-item>
        <el-form-item label="随机报工">
          <div class="flex items-center gap-2">
            <el-input v-model="formData.reportPlanId" placeholder="请输入生产计划ID" clearable style="width: 300px"/>
            <el-button type="primary" :icon="Play" :loading="loading.randomReport" @click="handleRandomReport">执行</el-button>
          </div>
        </el-form-item>
        <el-form-item label="随机出货">
          <div class="flex items-center gap-2">
            <el-input v-model="formData.deliveryPlanId" placeholder="请输入出货计划ID" clearable style="width: 300px"/>
            <el-button type="primary" :icon="Play" :loading="loading.randomDeliverySchedule" @click="handleRandomDeliverySchedule">执行</el-button>
          </div>
        </el-form-item>
        <el-form-item label="随机创建大货订单">
          <div class="flex items-center gap-2">
            <el-input-number v-model="formData.createCount" :min="1" :max="100" placeholder="创建数量" clearable style="width: 300px"/>
            <el-button type="primary" :icon="Play" :loading="loading.randomCreateSalesOrders" @click="handleRandomCreateSalesOrders">执行</el-button>
          </div>
        </el-form-item>
      </el-form>
      <el-divider/>
      <div v-if="result">
        <div class="text-sm text-gray-500 mb-2">执行结果：</div>
        <el-input v-model="result" type="textarea" :rows="10" readonly/>
      </div>
    </app-card>
  </app-page>
</template>

<script setup lang="ts">
import {ref} from "vue";
import {Play} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppCard from "@/framework/component/AppCard.vue";
import devTestApi from "@/application/api/devTestApi.ts";
import Notifier from "@/framework/util/Notifier.ts";

const formData = ref({
  materialPlanId: "",
  productionPlanId: "",
  reportPlanId: "",
  deliveryPlanId: "",
  createCount: 5,
});

const loading = ref({
  randomFulfill: false,
  randomSchedule: false,
  randomReport: false,
  randomDeliverySchedule: false,
  randomCreateSalesOrders: false,
});

const result = ref<string>("");

const handleRandomFulfill = async () => {
  if (!formData.value.materialPlanId) {
    Notifier.messageWarning("请输入物料计划ID");
    return;
  }
  try {
    loading.value.randomFulfill = true;
    result.value = await devTestApi.randomFulfill(formData.value.materialPlanId);
    Notifier.messageSuccess("执行成功");
  } catch (e) {
    Notifier.messageError("执行失败");
  } finally {
    loading.value.randomFulfill = false;
  }
};

const handleRandomSchedule = async () => {
  if (!formData.value.productionPlanId) {
    Notifier.messageWarning("请输入生产计划ID");
    return;
  }
  try {
    loading.value.randomSchedule = true;
    result.value = await devTestApi.randomSchedule(formData.value.productionPlanId);
    Notifier.messageSuccess("执行成功");
  } catch (e) {
    Notifier.messageError("执行失败");
  } finally {
    loading.value.randomSchedule = false;
  }
};

const handleRandomReport = async () => {
  if (!formData.value.reportPlanId) {
    Notifier.messageWarning("请输入生产计划ID");
    return;
  }
  try {
    loading.value.randomReport = true;
    result.value = await devTestApi.randomReport(formData.value.reportPlanId);
    Notifier.messageSuccess("执行成功");
  } catch (e) {
    Notifier.messageError("执行失败");
  } finally {
    loading.value.randomReport = false;
  }
};

const handleRandomDeliverySchedule = async () => {
  if (!formData.value.deliveryPlanId) {
    Notifier.messageWarning("请输入出货计划ID");
    return;
  }
  try {
    loading.value.randomDeliverySchedule = true;
    result.value = await devTestApi.randomDeliverySchedule(formData.value.deliveryPlanId);
    Notifier.messageSuccess("执行成功");
  } catch (e) {
    Notifier.messageError("执行失败");
  } finally {
    loading.value.randomDeliverySchedule = false;
  }
};

const handleRandomCreateSalesOrders = async () => {
  if (!formData.value.createCount || formData.value.createCount < 1) {
    Notifier.messageWarning("请输入有效的创建数量");
    return;
  }
  try {
    loading.value.randomCreateSalesOrders = true;
    result.value = await devTestApi.randomCreateSalesOrders(formData.value.createCount);
    Notifier.messageSuccess("执行成功");
  } catch (e) {
    Notifier.messageError("执行失败");
  } finally {
    loading.value.randomCreateSalesOrders = false;
  }
};
</script>

