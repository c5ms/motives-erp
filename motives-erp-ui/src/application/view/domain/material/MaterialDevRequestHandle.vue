<template>
  <app-page :is-loading="detail.isLoading">
    <div v-if="!requestId" class="py-12 text-center text-gray-500">请从列表选择开发需求</div>
    <div v-else-if="detail.isReady" class="flex flex-col h-full">
      <div class="p-3">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="申请单号">{{ detail.data!.applyVo?.no || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ detail.data!.customer?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="款号">{{ detail.data!.styleNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物料类型">
            <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="detail.data!.category"/>
          </el-descriptions-item>
          <el-descriptions-item label="需求交期">{{ detail.data!.applyVo?.requiredDeliveryDate ? utils.formatter.date(detail.data!.applyVo.requiredDeliveryDate, SystemFormats.date) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <app-dict-render :dictionary="SysDictionary.MaterialDevRequestStatus" :value="detail.data!.status"/>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ detail.data!.developmentStartDate ? utils.formatter.date(detail.data!.developmentStartDate, SystemFormats.datetime) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ detail.data!.developmentCompletedDate ? utils.formatter.date(detail.data!.developmentCompletedDate, SystemFormats.datetime) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="需求描述" :span="2">{{ detail.data!.applyVo?.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请备注" :span="2">{{ detail.data!.applyVo?.remark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="需求备注" :span="2">{{ detail.data!.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="flex-1 overflow-auto px-4 py-4 border-t border-gray-100">
        <template v-if="MaterialDevRequestService.canComplete(detail.data!)">
          <material-cell v-model:material="detail.data!.completedMaterial"
                         v-model:material-id="completeMaterialId"
                         :filter-category="detail.data!.category"
                         :filter-customer-id="detail.data!.customerId"
                         :columns="2"
                         border
                         editable
                         show-main
                         show-others/>
        </template>
        <template v-else-if="MaterialDevRequestService.canRevoke(detail.data!)">
          <material-cell :material="detail.data!.completedMaterial"
                         border
                         :columns="2"
                         show-main
                         show-others/>
        </template>
      </div>

      <div class="flex items-center gap-2 border-t border-gray-200 px-4 py-3 bg-gray-50">
        <el-button :disabled="!MaterialDevRequestService.canStartDevelop(detail.data!)" :icon="Play" :loading="detail.isWriting" type="primary" @click="handleStartDevelop">开始开发</el-button>
        <el-button :disabled="!MaterialDevRequestService.canCancelDevelop(detail.data!)" :icon="Undo" :loading="detail.isWriting" type="warning" @click="handleCancelDevelop">取消开发</el-button>
        <el-button :disabled="!MaterialDevRequestService.canComplete(detail.data!) || !completeMaterialId" :icon="CheckOne" :loading="detail.isWriting" type="primary" @click="handleComplete">确认完成</el-button>
        <el-button :disabled="!MaterialDevRequestService.canRevoke(detail.data!)" :icon="Undo" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤回完成</el-button>
      </div>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {ref} from "vue";
import {CheckOne, Play, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import type MaterialDevRequestDto from "@/application/model/dto/MaterialDevRequestDto.ts";
import materialDevRequestApi from "@/application/api/materialDevRequestApi.ts";
import MaterialDevRequestService from "@/application/service/MaterialDevRequestService.ts";

const props = defineProps<{
  requestId: number | null;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const detail = useDataDetail<MaterialDevRequestDto>();
const completeMaterialId = ref<number | null>(null);

const loadDetail = async () => {
  if (!props.requestId) return;
  try {
    detail.startLoading();
    const data = await materialDevRequestApi.getById(props.requestId);
    if (data) detail.load(data);
    completeMaterialId.value = null;
  } finally {
    detail.finishLoading();
  }
};

const notifySaved = () => {
  emits("saved");
};

const handleStartDevelop = async () => {
  if (!detail.data?.id) return;
  try {
    detail.startWriting();
    await materialDevRequestApi.startDevelop(detail.data.id);
    await loadDetail();
  } catch (e) {
    console.error(e);
  } finally {
    detail.finishWriting();
  }
};

const handleCancelDevelop = async () => {
  if (!detail.data?.id) return;
  try {
    detail.startWriting();
    await materialDevRequestApi.cancelDevelop(detail.data.id);
    notifySaved();
    await loadDetail();
  } catch (e) {
    console.error(e);
  } finally {
    detail.finishWriting();
  }
};

const handleComplete = async () => {
  if (!detail.data?.id || !completeMaterialId.value) return;
  try {
    detail.startWriting();
    await materialDevRequestApi.complete(detail.data.id, completeMaterialId.value);
    notifySaved();
    await loadDetail();
  } catch (e) {
    console.error(e);
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  if (!detail.data?.id) return;
  try {
    detail.startWriting();
    await materialDevRequestApi.revoke(detail.data.id);
    notifySaved();
    await loadDetail();
  } catch (e) {
    console.error(e);
  } finally {
    detail.finishWriting();
  }
};

loadDetail()
</script>
