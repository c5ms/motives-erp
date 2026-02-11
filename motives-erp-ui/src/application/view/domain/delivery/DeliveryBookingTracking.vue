<template>
  <app-panel title="订舱追踪">
    <div v-if="booking" class="tracking">
      <div class="tracking-row" :class="{ editing: canEditBooked }">
        <div class="tracking-step">1</div>
        <div class="tracking-label">订舱</div>
        <div class="tracking-content">
          <div class="tracking-fields">
            <el-date-picker v-model="bookedCmd.bookedAt" :disabled="!canEditBooked" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="日期" size="small" class="tracking-field"/>
            <el-input v-model="bookedCmd.bookingNo" :disabled="!canEditBooked" placeholder="订舱编号" size="small" clearable class="tracking-field"/>
            <el-input v-model="bookedCmd.remark" :disabled="!canEditBooked" placeholder="备注" size="small" clearable class="tracking-field"/>
          </div>
        </div>
        <div class="tracking-actions">
          <template v-if="booking.bookedAt && booking.status === 'BOOKED'">
            <el-button :loading="writing" size="small" type="danger" @click="cancel('booked', '订舱')">取消</el-button>
          </template>
          <template v-else-if="canEditBooked">
            <el-button :loading="writing" size="small" type="primary" @click="submitBooked">已订舱</el-button>
          </template>
        </div>
      </div>

      <div class="tracking-row" :class="{ editing: canEditCargoReady }">
        <div class="tracking-step">2</div>
        <div class="tracking-label">齐货</div>
        <div class="tracking-content">
          <div class="tracking-fields">
            <el-date-picker v-model="cargoReadyCmd.cargoReadyAt" :disabled="!canEditCargoReady" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="日期" size="small" class="tracking-field"/>
            <el-input v-model="cargoReadyCmd.remark" :disabled="!canEditCargoReady" placeholder="备注" size="small" clearable class="tracking-field"/>
          </div>
        </div>
        <div class="tracking-actions">
          <template v-if="booking.cargoReadyAt && booking.status === 'CARGO_READY'">
            <el-button :loading="writing" size="small" type="danger" @click="cancel('cargoReady', '齐货')">取消</el-button>
          </template>
          <template v-else-if="canEditCargoReady">
            <el-button :loading="writing" size="small" type="primary" @click="submitCargoReady">已齐货</el-button>
          </template>
        </div>
      </div>

      <div class="tracking-row" :class="{ editing: canEditShipped }">
        <div class="tracking-step">3</div>
        <div class="tracking-label">出运</div>
        <div class="tracking-content">
          <div class="tracking-fields">
            <el-date-picker v-model="shippedCmd.shippedAt" :disabled="!canEditShipped" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="日期" size="small" class="tracking-field"/>
            <el-input v-model="shippedCmd.remark" :disabled="!canEditShipped" placeholder="备注" size="small" clearable class="tracking-field"/>
          </div>
        </div>
        <div class="tracking-actions">
          <template v-if="booking.shippedAt && booking.status === 'SHIPPED'">
            <el-button :loading="writing" size="small" type="danger" @click="cancel('shipped', '出运')">取消</el-button>
          </template>
          <template v-else-if="canEditShipped">
            <el-button :loading="writing" size="small" type="primary" @click="submitShipped">已出运</el-button>
          </template>
        </div>
      </div>

      <div class="tracking-row" :class="{ editing: canEditDelivered }">
        <div class="tracking-step">4</div>
        <div class="tracking-label">送达</div>
        <div class="tracking-content">
          <div class="tracking-fields">
            <el-date-picker v-model="deliveredCmd.deliveredAt" :disabled="!canEditDelivered" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="日期" size="small" class="tracking-field"/>
            <el-input v-model="deliveredCmd.remark" :disabled="!canEditDelivered" placeholder="备注" size="small" clearable class="tracking-field"/>
          </div>
        </div>
        <div class="tracking-actions">
          <template v-if="booking.deliveredAt && booking.status === 'DELIVERED'">
            <el-button :loading="writing" size="small" type="danger" @click="cancel('delivered', '送达')">取消</el-button>
          </template>
          <template v-else-if="canEditDelivered">
            <el-button :loading="writing" size="small" type="primary" @click="submitDelivered">已送达</el-button>
          </template>
        </div>
      </div>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, reactive, ref, watch } from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type DeliveryBookingDto from "@/application/model/dto/DeliveryBookingDto.ts";
import deliveryBookingApi from "@/application/api/deliveryBookingApi.ts";
import Notifier from "@/framework/util/Notifier.ts";

const props = defineProps<{
  booking: DeliveryBookingDto | null;
  bookingId: number;
}>();

const emits = defineEmits<{ (e: "saved"): void }>();

const writing = ref(false);

const bookedCmd = reactive({ bookedAt: "", bookingNo: "", remark: "" });
const cargoReadyCmd = reactive({ cargoReadyAt: "", remark: "" });
const shippedCmd = reactive({ shippedAt: "", remark: "" });
const deliveredCmd = reactive({ deliveredAt: "", remark: "" });

const canEditBooked = computed(() => props.booking && !props.booking.bookedAt && props.booking.status === "EFFECTIVE");
const canEditCargoReady = computed(() => props.booking && !props.booking.cargoReadyAt && props.booking.status === "BOOKED");
const canEditShipped = computed(() => props.booking && !props.booking.shippedAt && props.booking.status === "CARGO_READY");
const canEditDelivered = computed(() => props.booking && !props.booking.deliveredAt && props.booking.status === "SHIPPED");

const today = () => {
  const n = new Date();
  return n.getFullYear() + "-" + String(n.getMonth() + 1).padStart(2, "0") + "-" + String(n.getDate()).padStart(2, "0");
};

function initCommands() {
  const b = props.booking;
  if (!b) return;
  const t = today();
  if (b.bookedAt) {
    bookedCmd.bookedAt = b.bookedAt;
    bookedCmd.bookingNo = b.bookingNo ?? "";
    bookedCmd.remark = b.bookingRemark ?? "";
  } else if (canEditBooked.value) {
    bookedCmd.bookedAt = t;
    bookedCmd.bookingNo = "";
    bookedCmd.remark = "";
  }
  if (b.cargoReadyAt) {
    cargoReadyCmd.cargoReadyAt = b.cargoReadyAt;
    cargoReadyCmd.remark = b.cargoReadyRemark ?? "";
  } else if (canEditCargoReady.value) {
    cargoReadyCmd.cargoReadyAt = t;
    cargoReadyCmd.remark = "";
  }
  if (b.shippedAt) {
    shippedCmd.shippedAt = b.shippedAt;
    shippedCmd.remark = b.shippedRemark ?? "";
  } else if (canEditShipped.value) {
    shippedCmd.shippedAt = t;
    shippedCmd.remark = "";
  }
  if (b.deliveredAt) {
    deliveredCmd.deliveredAt = b.deliveredAt;
    deliveredCmd.remark = b.deliveredRemark ?? "";
  } else if (canEditDelivered.value) {
    deliveredCmd.deliveredAt = t;
    deliveredCmd.remark = "";
  }
}

watch(() => props.booking, initCommands, { immediate: true });

async function submitBooked() {
  if (!props.bookingId) return;
  try {
    writing.value = true;
    await deliveryBookingApi.markBooked(props.bookingId, {
      bookedAt: bookedCmd.bookedAt || undefined,
      bookingNo: bookedCmd.bookingNo || undefined,
      remark: bookedCmd.remark || undefined,
    });
    Notifier.messageSuccess("已更新");
    emits("saved");
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "操作失败");
  } finally {
    writing.value = false;
  }
}

async function submitCargoReady() {
  if (!props.bookingId) return;
  try {
    writing.value = true;
    await deliveryBookingApi.markCargoReady(props.bookingId, { cargoReadyAt: cargoReadyCmd.cargoReadyAt || undefined, remark: cargoReadyCmd.remark || undefined });
    Notifier.messageSuccess("已更新");
    emits("saved");
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "操作失败");
  } finally {
    writing.value = false;
  }
}

async function submitShipped() {
  if (!props.bookingId) return;
  try {
    writing.value = true;
    await deliveryBookingApi.markShipped(props.bookingId, { shippedAt: shippedCmd.shippedAt || undefined, remark: shippedCmd.remark || undefined });
    Notifier.messageSuccess("已更新");
    emits("saved");
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "操作失败");
  } finally {
    writing.value = false;
  }
}

async function submitDelivered() {
  if (!props.bookingId) return;
  try {
    writing.value = true;
    await deliveryBookingApi.markDelivered(props.bookingId, { deliveredAt: deliveredCmd.deliveredAt || undefined, remark: deliveredCmd.remark || undefined });
    Notifier.messageSuccess("已更新");
    emits("saved");
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "操作失败");
  } finally {
    writing.value = false;
  }
}

async function cancel(key: "booked" | "cargoReady" | "shipped" | "delivered", label: string) {
  try {
    await Notifier.messageConfirm(`确定取消「${label}」吗？`);
  } catch {
    return;
  }
  if (!props.bookingId) return;
  try {
    writing.value = true;
    const id = props.bookingId;
    if (key === "booked") await deliveryBookingApi.cancelBooked(id);
    else if (key === "cargoReady") await deliveryBookingApi.cancelCargoReady(id);
    else if (key === "shipped") await deliveryBookingApi.cancelShipped(id);
    else await deliveryBookingApi.cancelDelivered(id);
    Notifier.messageSuccess("已取消");
    emits("saved");
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? "操作失败");
  } finally {
    writing.value = false;
  }
}
</script>

<style scoped>
.tracking {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.tracking-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 18px;
  border-radius: 8px;
  margin-bottom: 6px;
  background: var(--el-fill-color-lighter);
  transition: background 0.2s, box-shadow 0.2s;
}

.tracking-row:last-child {
  margin-bottom: 0;
}

.tracking-row.editing {
  background: var(--el-color-primary-light-9);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.12);
}

.tracking-step {
  flex-shrink: 0;
  width: 28px;
  height: 28px;
  line-height: 28px;
  text-align: center;
  font-weight: 700;
  font-size: 13px;
  color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
  border-radius: 50%;
}

.tracking-row.editing .tracking-step {
  background: var(--el-color-primary);
  color: #fff;
}

.tracking-label {
  flex-shrink: 0;
  width: 56px;
  font-weight: 700;
  font-size: 15px;
  color: var(--el-text-color-primary);
}

.tracking-content {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  font-size: 14px;
}

.tracking-fields {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.tracking-fields .tracking-field {
  flex-shrink: 0;
  width: 140px;
}

.tracking-field {
  width: 140px;
  flex-shrink: 0;
}

.tracking-actions {
  flex-shrink: 0;
  display: flex;
  gap: 8px;
}
</style>
