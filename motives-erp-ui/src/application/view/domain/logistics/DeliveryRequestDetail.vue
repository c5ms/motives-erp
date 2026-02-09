<template>
  <app-page :is-loading="isLoading">
    <div v-if="detail" class="space-y-1">
      <app-panel title="出运申请信息">
        <template #buttons>
          <el-button :icon="Back" type="primary" @click="handleBack">返回</el-button>
        </template>
        <div class="px-2 py-2 compact-form">
          <el-form :model="detail" label-width="8em" class="pr-24">
            <div class="grid grid-cols-4 gap-x-4">
              <el-form-item label="ID">
                <span>{{ detail.id ?? '-' }}</span>
              </el-form-item>
              <el-form-item label="出运类型">
                <app-dict-render v-if="detail.deliveryType" :dictionary="SysDictionary.DeliveryType" :value="detail.deliveryType"/>
                <span v-else>-</span>
              </el-form-item>
              <el-form-item label="状态">
                <app-dict-render v-if="detail.status" :dictionary="SysDictionary.DeliveryRequestStatus" :value="detail.status"/>
                <span v-else>-</span>
              </el-form-item>
              <el-form-item label="大货出运单">
                <el-link v-if="detail.bulkShipmentId" type="primary" @click="openBulkShipment(detail.bulkShipmentId)">
                  {{ detail.bulkShipmentNo || detail.bulkShipmentId || '-' }}
                </el-link>
                <span v-else>-</span>
              </el-form-item>
              <el-form-item label="走货发票号">
                <span>{{ detail.invoiceNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="货运单">
                <el-link v-if="detail.deliveryOrderId" type="primary" @click="openDeliveryOrder(detail.deliveryOrderId)">
                  查看货运单
                </el-link>
                <span v-else>-</span>
              </el-form-item>
              <el-form-item label="创建时间">
                <span>{{ detail.createAt ? utils.formatter.date(detail.createAt, SystemFormats.datetime) : '-' }}</span>
              </el-form-item>
              <el-form-item label="更新时间">
                <span>{{ detail.updateAt ? utils.formatter.date(detail.updateAt, SystemFormats.datetime) : '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref, watch} from "vue";
import {useRouter} from "vue-router";
import {Back} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import deliveryRequestApi from "@/application/api/deliveryRequestApi.ts";
import type DeliveryRequestDto from "@/application/model/dto/DeliveryRequestDto.ts";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "back"): void }>();
const router = useRouter();

const isLoading = ref(false);
const detail = ref<DeliveryRequestDto>();

function displayNo(no: string | { value?: string } | undefined) {
  if (no == null) return "";
  return typeof no === "string" ? no : (no as { value?: string }).value ?? "";
}

async function load() {
  if (!props.id) return;
  try {
    isLoading.value = true;
    detail.value = await deliveryRequestApi.getById(props.id);
  } finally {
    isLoading.value = false;
  }
}

function handleBack() {
  emits("back");
}

function openBulkShipment(bulkShipmentId: number) {
  router.push({ path: "/BulkShipmentMgr", query: { id: String(bulkShipmentId) } });
}

function openDeliveryOrder(deliveryOrderId: number) {
  router.push({ path: "/DeliveryOrderMgr", query: { id: String(deliveryOrderId) } });
}

onMounted(load);
watch(() => props.id, load);
</script>

<style scoped>
.compact-form :deep(.el-form-item) {
  margin-bottom: 14px;
}
</style>
